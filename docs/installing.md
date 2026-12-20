# Build Haveno-dawn

Follow [the Dawn instructions](dawn-sync.md) for this branch. Start from the checked-out integration tree. The upstream dependency and local test steps are retained below.

## Install dependencies manually

On Ubuntu: `sudo apt install make wget git`

On Windows, first install MSYS2:
  1. Install [MSYS2](https://www.msys2.org/).
  2. Start MSYS2 MINGW64 or MSYS MINGW32 depending on your system. Use MSYS2 for all commands throughout this document.
  4. Update pacman: `pacman -Syy`
  5. Install dependencies. During installation, use default=all by leaving the input blank and pressing enter.

      64-bit: `pacman -S mingw-w64-x86_64-toolchain make mingw-w64-x86_64-cmake git zip unzip`

      32-bit: `pacman -S mingw-w64-i686-toolchain make mingw-w64-i686-cmake git zip unzip`

On all platforms, install Java JDK 21:

```
curl -s "https://get.sdkman.io" | bash
sdk install java 21.0.13.1+5-librca
```

Restart the terminal for the changes to take effect.

## Build from this worktree

```bash
python3 scripts/check_dawn.py
make
```

The packaged application uses mainnet. Use an isolated local test network during validation.

### Run a local test network

If you are a developer who wants to test Haveno in a more controlled way, follow the next steps to build a local test environment.

#### Run a local XMR regtest network

1. In a new terminal window run `make monerod1-local`.
2. In a new terminal window run `make monerod2-local`.

The local network is a standard Monero regtest network. The latest protocol is active from height 1, and wallets use mainnet address encoding. Each node keeps its chain under `.localnet/xmr_local/node*/fake` across restarts.

#### Deploy

If you are a *screen* user, simply run `make deploy-screen`. This command will open all needed Haveno instances (seednode, user1, user2, arbitrator) using *screen*.

If you are a *tmux* user, simply run `make deploy-tmux`. This command will open all needed Haveno instances (seednode, user1, user2, arbitrator) using *tmux* and attach them to splitted view.

If you don't use *screen* or *tmux*, open 4 terminal windows and run in each one of them:

  1. `make seednode-local`
  2. `make user1-desktop-local` or if you want to run user1 as a daemon: `make user1-daemon-local`
  3. `make user2-desktop-local` or if you want to run user2 as a daemon: `make user2-daemon-local`
  4. `make arbitrator-desktop-local` or if you want to run arbitrator as a daemon: `make arbitrator-daemon-local`
  5. Optionally run a [local price node](https://github.com/haveno-dex/haveno-pricenode/blob/main/README.md)

If this is the first time launching the arbitrator desktop application, register the arbitrator after the interface opens. Go to the *Account* tab and press `cmd+r`. Confirm the registration of the arbitrator.

#### Fund your wallets

When running user1 and user2, you'll see a Monero address prompted in the terminal. Send test XMR to the addresses of both user1 and user2 to be able to initiate a trade.

You can fund the two wallets by mining some test XMR coins to those addresses. To do so, open a new terminal window and run: `make miner-local ADDRESS=<address>`.

This mines local regtest blocks at random intervals averaging one second, like mined blocks, until stopped with `ctrl+c`. Replace `<address>` with the address of user1 first, and then user2's. Coinbase rewards become spendable after 60 blocks.

#### Start testing

You are all set. Now that everything is running and your wallets are funded, you can create test trades between user1 and user2. Remember to mine a few blocks after opening and accepting the test trade so the transaction will be confirmed.
