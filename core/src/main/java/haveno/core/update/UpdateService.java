/*
 * This file is part of Haveno.
 *
 * Haveno is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or (at
 * your option) any later version.
 *
 * Haveno is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the GNU Affero General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with Haveno. If not, see <http://www.gnu.org/licenses/>.
 */

package haveno.core.update;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.inject.Inject;
import haveno.common.ThreadUtils;
import haveno.common.UserThread;
import haveno.common.app.DawnConfig;
import haveno.common.app.Version;
import haveno.core.user.Preferences;
import haveno.network.Socks5ProxyProvider;
import haveno.network.http.HttpClientImpl;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Consumer;

@Slf4j
public final class UpdateService {
    private final Preferences preferences;
    private final Socks5ProxyProvider proxyProvider;

    @Inject
    public UpdateService(Preferences preferences, Socks5ProxyProvider proxyProvider) {
        this.preferences = preferences;
        this.proxyProvider = proxyProvider;
    }

    public void check(Consumer<String> onUpdate) {
        if (!preferences.isAutoCheckForUpdates()) return;
        ThreadUtils.submitToPool(() -> {
            HttpClientImpl client = new HttpClientImpl(proxyProvider);
            try {
                client.requireProxy();
                client.setBaseUrl(DawnConfig.RELEASES);
                String latest = latestStable(client.get("", "Accept", "application/vnd.github+json"));
                if (latest != null && Version.isNewVersion(latest))
                    UserThread.execute(() -> {
                        if (preferences.isAutoCheckForUpdates()) onUpdate.accept(latest);
                    });
            } catch (Exception e) {
                log.warn("Dawn release check skipped ({})", e.getClass().getSimpleName());
            } finally {
                client.shutDown();
            }
        });
    }

    static String latestStable(String response) {
        String best = null;
        for (JsonElement element : JsonParser.parseString(response).getAsJsonArray()) {
            JsonObject release = element.getAsJsonObject();
            if (release.get("draft").getAsBoolean() || release.get("prerelease").getAsBoolean()) continue;
            String tag = release.get("tag_name").getAsString().replaceFirst("^v", "");
            if (tag.matches("[0-9]{1,6}[.][0-9]{1,6}[.][0-9]{1,6}") &&
                    (best == null || Version.isNewVersion(tag, best))) best = tag;
        }
        return best;
    }
}
