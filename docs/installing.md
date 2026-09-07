# Build and run Dawnswap

These are the steps to build and run Dawnswap.

## Install dependencies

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
sdk install java 21.0.9.fx-librca
```

Restart the terminal for the changes to take effect.

## Install dependencies using Nix

Alternatively, dependencies can be installed automatically using [NixOS](https://nixos.org) or [Nix](https://nixos.org/download) on any platform:

```
git clone https://github.com/haveno-dex/haveno.git
cd haveno
nix-shell
```

*Using Nix, there is no need to install Java dependencies, because they are managed by the shell.nix file. Build and run haveno in nix-shell terminal.*

## Build Dawnswap

If it's the first time you are building Haveno, run the following commands to download the repository, the needed dependencies, and build the latest release:

```
git clone https://github.com/dawn-collective/haveno-dawn.git
cd haveno
git checkout v1.2.2
make
```

*If you only want to quickly build the binaries, use `make skip-tests` instead of `make`. It will skip the tests and increase the build speed drastically.*

If you are updating from a previous version, run from the root of the repository:

```
git checkout v1.2.3
git pull
make clean && make
```

## Run Dawnswap

> [!note]
> When you run haveno-dawn, your application folder will be installed to:
> * Linux: `~/.local/share/Haveno-dawn/`
> * macOS: `~/Library/Application\ Support/Haveno-dawn/`
> * Windows: `~\AppData\Roaming\Haveno-dawn\`
