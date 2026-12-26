"""Drives the debug build on an emulator shaped like a Galaxy S23 and saves screenshots."""
import pathlib
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = "app.aside.thoughts.debug"
OUT = pathlib.Path("device-shots")
OUT.mkdir(exist_ok=True)


def adb(*args, binary=False):
    done = subprocess.run(["adb", *args], capture_output=True, timeout=60)
    return done.stdout if binary else done.stdout.decode(errors="replace")


def shot(name):
    time.sleep(1.2)
    (OUT / f"{name}.png").write_bytes(adb("exec-out", "screencap", "-p", binary=True))


def center_of(dump, label):
    for node in ET.fromstring(dump).iter("node"):
        if label in (node.get("text"), node.get("content-desc")):
            x1, y1, x2, y2 = map(int, re.findall(r"-?\d+", node.get("bounds")))
            return (x1 + x2) // 2, (y1 + y2) // 2
    return None


def find(label, tries=8):
    for _ in range(tries):
        adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
        dump = adb("shell", "cat", "/sdcard/ui.xml")
        if dump.startswith("<?xml"):
            spot = center_of(dump, label)
            if spot:
                return spot
        time.sleep(1)
    shot("FAILED-looking-for-" + re.sub(r"\W+", "-", label))
    sys.exit(f"Could not find '{label}' on screen")


def tap(label):
    x, y = find(label)
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(0.8)


def type_text(text):
    adb("shell", "input", "text", text.replace(" ", "%s"))
    time.sleep(0.6)


# The emulator's own launcher often stalls after boot, and its popup would cover the app.
adb("shell", "settings", "put", "global", "hide_error_dialogs", "1")
adb("shell", "wm", "size", "1080x2340")
adb("shell", "wm", "density", "480")
adb("install", "-r", "app/build/outputs/apk/debug/app-debug.apk")
adb("logcat", "-c")
adb("shell", "am", "start", "-W", "-n", f"{PKG}/app.aside.MainActivity")
shot("01-empty")

tap("Start thread")
type_text("Airports")
shot("02-new-thread")
adb("shell", "input", "keyevent", "61")  # Tab: topic field to text field
for number, line in enumerate(["why do I like airports", "nobody expects anything from you there"]):
    type_text(line)
    tap("Send")
shot("03-thread-keyboard-up")

adb("shell", "input", "keyevent", "4")
adb("shell", "input", "keyevent", "4")
shot("04-list")

x, y = find("Airports")
adb("shell", "input", "swipe", "900", str(y), "150", str(y), "250")
shot("05-archived-with-undo")
tap("Undo")
shot("06-undone")
find("Airports")

adb("shell", "cmd", "uimode", "night", "yes")
shot("07-list-dark")
tap("Airports")
shot("08-thread-dark")

# Half a sentence must survive the app being killed.
tap("Text message")
type_text("half a sentence")
adb("shell", "input", "keyevent", "3")
time.sleep(1)
adb("shell", "am", "force-stop", PKG)
adb("shell", "am", "start", "-W", "-n", f"{PKG}/app.aside.MainActivity")
find("Draft: half a sentence")
shot("09-draft-after-force-stop")

# Menus, search, and the back gesture, on the real system.
adb("shell", "cmd", "uimode", "night", "no")
tap("More options")
shot("10-menu")
tap("Settings")
find("Enter key sends")
shot("11-settings")
adb("shell", "input", "swipe", "2", "1200", "700", "1200", "200")  # back gesture from the left edge
tap("Search")
type_text("nobody")
find("Texts")
shot("12-search")

crashes = adb("logcat", "-d", "AndroidRuntime:E", "*:S")
(OUT / "crashes.txt").write_text(crashes)
if "FATAL EXCEPTION" in crashes:
    sys.exit(crashes)
if f"ANR in {PKG}" in adb("logcat", "-d", "ActivityManager:E", "*:S"):
    sys.exit("Aside stopped responding")
print("Device check passed")
