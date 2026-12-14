#!/usr/bin/env python3
"""Apply MRAPRGUILD branding to a checked-out upstream Termux tree."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET

root = Path(".")
res = root / "app/src/main/res"
ns = "http://schemas.android.com/apk/res/android"
ET.register_namespace("android", ns)
manifest = root / "app/src/main/AndroidManifest.xml"
tree = ET.parse(manifest)
app = tree.getroot().find("application")
app.set("{"+ns+"}label", "MRAPRGUILD Termux Pro")
app.set("{"+ns+"}icon", "@drawable/mraprguild_launcher")
app.set("{"+ns+"}roundIcon", "@drawable/mraprguild_launcher")
tree.write(manifest, encoding="utf-8", xml_declaration=True)
drawable = res / "drawable"
drawable.mkdir(exist_ok=True)
(drawable / "mraprguild_launcher.xml").write_text("""<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
<path android:fillColor="#100608" android:pathData="M0,0H108V108H0Z"/>
<path android:fillColor="#EF202F" android:pathData="M12,84L24,24L54,52L86,24L96,84L77,84L71,52L54,70L36,52L30,84Z"/>
<path android:fillColor="#E5E7EB" android:pathData="M24,24L54,52L86,24L80,44L54,68L30,44Z"/>
</vector>""")
print("Applied launcher branding; upstream package identity retained.")

# Integrate native UI without replacing the upstream terminal engine.
import shutil
java_dir = root / "app/src/main/java/com/termux/app"
shutil.copyfile(Path(__file__).resolve().parent.parent / "native/PremiumUi.java", java_dir / "PremiumUi.java")
shutil.copyfile(Path(__file__).resolve().parent.parent / "native/SetupAddon.java", java_dir / "SetupAddon.java")
# Keep the original shell setup complete and accessible offline from within the APK.
addon_source = Path(__file__).resolve().parent.parent / "addons/termux-full-setup-theme"
addon_target = root / "app/src/main/assets/mraprguild-setup"
shutil.copytree(addon_source, addon_target, dirs_exist_ok=True)

activity = java_dir / "TermuxActivity.java"
source = activity.read_text()
anchor = "        registerForContextMenu(mTerminalView);"
assert source.count(anchor) == 1, "Upstream activity changed"
source = source.replace(anchor, anchor + "\n        PremiumUi.install(this, savedInstanceState == null);")
activity.write_text(source)
