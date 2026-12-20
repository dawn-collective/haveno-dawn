"""Offline Dawn wiring checks for a new upstream merge. Run with Python 3."""
import hashlib
from pathlib import Path
import plistlib
import re
import sys

root = Path(__file__).resolve().parents[1]
common = root / 'common/src/main/java/haveno/common/app'
core = root / 'core/src/main/java/haveno/core'
pkg = root / 'desktop/package'
errors = []


def check(ok, name):
    if not ok:
        errors.append(name)


def read(path):
    return path.read_text(encoding='utf-8')


def digest(items):
    return hashlib.sha256('\n'.join(sorted(items)).encode()).hexdigest()


def verify(path, *tokens):
    for token in tokens:
        check(token in read(path), f'{path.name} missing {token}')


version = re.search(r'String VERSION = "([0-9.]+)"', read(common / 'Version.java'))[1]
check(re.fullmatch(r'\d+\.\d+\.[1-9]\d*', version), 'network build number')
verify(common / 'Version.java', 'P2P_NETWORK_VERSION = DawnConfig.NETWORK')
verify(root / 'gradle/libs.versions.toml', f'haveno-desktop = "{version}-SNAPSHOT"')
verify(root / 'seednode/src/main/java/haveno/seednode/SeedNodeMain.java', f'VERSION = "{version}"')
with (pkg / 'macosx/Info.plist').open('rb') as stream:
    mac = plistlib.load(stream)
for name in ['CFBundleVersion', 'CFBundleShortVersionString']:
    check(mac[name] == version, name)
check(mac['CFBundleExecutable'] == 'Haveno-dawn', 'macOS executable')
verify(pkg / 'linux/exchange.haveno.Haveno-dawn.metainfo.xml', f'version="{version}"')
verify(pkg / 'package.gradle', "appNameAndVendor = 'Haveno-dawn'", '--baseCurrencyNetwork=XMR_MAINNET',
       '--linux-package-name haveno-dawn')
verify(core / 'app/HavenoExecutable.java', 'DEFAULT_APP_NAME = DawnConfig.APP_NAME')
cfg = common / 'DawnConfig.java'
verify(cfg, 'APP_NAME = "Haveno-dawn"', 'NETWORK = "D"', 'MAKER_FEE = 0.0;', 'TAKER_FEE = 0.004;',
       'MIN_TRADE_XMR = 0.02;', 'MIN_DEPOSIT_XMR = 0.02;', 'MIN_DEPOSIT_PCT = 0.05;')
for role, expected in [('ADMIN', 'f2e4961ce515c8693afc055905662a20ae2260b8f36cc3aebb9439321b1de910'), ('ARBITRATOR', 'e353b58f016ec7aacdb718129bb7ab15c6f7a6d021f2b962cd4e359ac273861f')]:
    block = read(cfg).split(role + '_KEYS = List.of(')[1].split(');')[0]
    check(digest(re.findall(r'"([a-f0-9]{66})"', block)) == expected, role + ' public keys')
for path in ['alert/AlertManager', 'alert/PrivateNotificationManager', 'filter/FilterManager',
             'support/dispute/arbitration/arbitrator/ArbitratorManager']:
    role = 'ARBITRATOR' if path.endswith('/ArbitratorManager') else 'ADMIN'
    verify(core / (path + '.java'), 'case XMR_MAINNET:\n            return DawnConfig.' + role + '_KEYS;')
nodes = read(root / 'core/src/main/resources/xmr_mainnet.seednodes')
check(digest(re.findall(r'^([a-z2-7]{56}\.onion:\d+)', nodes, re.M)) == '9b1fe16f600f24fbce57aa529afd645f9f5249452ec02e90d22b2f75297200e7', 'Dawn seeds')
verify(core / 'update/UpdateService.java', 'client.requireProxy()', 'isAutoCheckForUpdates()')
verify(root / 'p2p/src/main/java/haveno/network/p2p/network/Connection.java',
       'PERMITTED_MESSAGE_SIZE = 200 * 1024;')
if errors:
    sys.exit('\n'.join(errors))
print(f'Dawn {version} offline configuration checks passed')
