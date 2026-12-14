# Full Setup Add-on Integration

Vendored and adapted from [Mraprguild/termux-full-setup-theme](https://github.com/Mraprguild/termux-full-setup-theme), MIT-licensed, copyright 2026 Mraprguild; upstream source remains unchanged. The large screenshot remains in the source repository and is not bundled into the APK.

## Compatibility changes
- Installer preserves existing `~/.termux/colors.properties` so the native 30-theme selector keeps its palette.
- Installer preserves `~/.termux/termux.properties`, adding extra-key configuration only when missing.
- Installer preserves previous welcome configuration on repeat installations.
- `setup-manager.sh --toggle` works in noninteractive mode.
- `welcome.sh` supports `tw preview` without an interactive Bash process.

The app stages the bundled scripts to `~/mraprguild-full-setup/` when Full Setup is chosen. Users must explicitly approve running the package-installing `setup.sh` script. The Bash welcome theme collection has seven presets and remains independent of the app's 30 native color themes.

Run `tw`, `tw theme`, `tw preview`, `tw config` after installing. For packages, network connectivity is required.
