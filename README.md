# MRAPRGUILD Terminal Pro

A branded Android terminal app based on [Termux v0.118.3](https://github.com/termux/termux-app). Features a native red/black toolbar, animated splash and **30 native terminal color themes**.

## Preview

![MRAPRGUILD Full Setup Theme welcome dashboard](https://raw.githubusercontent.com/Mraprguild/termux-full-setup-theme/main/assets/screenshot.png)

*Preview from the original Full Setup Theme project, not a screenshot of the new Android APK.*

## Integrated MRAPRGUILD Full Setup Theme

The independent [termux-full-setup-theme](https://github.com/Mraprguild/termux-full-setup-theme) project is included as an optional offline-bundled add-on at [addons/termux-full-setup-theme/](addons/termux-full-setup-theme/).

This supplies:
- Seven additional **welcome-dashboard themes** (separate from the 30 terminal color themes).
- System dashboard with Android/device/kernel, memory, storage, uptime, package count, time and battery where API support is available.
- `tw` setup manager, welcome preview, configurable prompt, extra keys and safe removal.
- Configuration backup on initial installation.

### Install from the Android app

1. Open MRAPRGUILD Terminal Pro and allow the Termux bootstrap to finish.
2. Tap **Setup** in the top native toolbar.
3. Review the package and Bash configuration changes and tap **Install**.
4. A new terminal session runs the bundled `setup.sh`. An internet connection is required to install packages.
5. Once complete, run `source ~/.bashrc` to activate the welcome dashboard (or reopen the app).
6. Use `tw`, `tw theme`, `tw preview`, `tw config`, and `tw uninstall`.

The source files are copied from APK assets to `~/mraprguild-full-setup/` before execution. This is **opt-in**, not automatically run on app launch. The integration preserves existing Termux color and keyboard settings so the native 30-theme picker remains independent. Shell-specific theme changes through `tw theme` affect only the Bash welcome dashboard.

### Run manually

```bash
bash ~/mraprguild-full-setup/setup.sh
source ~/.bashrc
tw
```

If the on-device installer was not staged, use the original repository separately:

```bash
pkg install -y git
git clone https://github.com/Mraprguild/termux-full-setup-theme.git
cd termux-full-setup-theme
bash setup.sh
```

## GitHub Actions build and test

See [Android build workflow](.github/workflows/android.yml). It checks out original Termux, copies the native UI and bundled add-on into the Android source tree, checks Bash syntax, builds an APK, runs the Android emulator installation tests, and publishes a public **development prerelease only when the tests pass**. Current physical-device testing and production signing are not certified.

## Sources and licenses

The Termux Android engine is GPL-3.0; preserve its notices and license when redistributing binaries. The vendored welcome add-on is MIT-licensed, copyright 2026 Mraprguild, with its original [license](addons/termux-full-setup-theme/LICENSE) and integration changes [documented](addons/termux-full-setup-theme/INTEGRATION.md). The screenshot remains at the original add-on repository rather than included as an APK runtime asset.

No Gemini JARVIS or Linux desktop runtime is included.
