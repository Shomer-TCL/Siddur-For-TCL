#!/usr/bin/env python3
"""Exercise the built Android APK on a disposable emulator."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path


def adb(*args):
    return subprocess.check_output(["adb", *args], text=True, timeout=45).strip()


def eventually(description, get, expected, seconds=30):
    last = None
    deadline = time.monotonic() + seconds
    while time.monotonic() < deadline:
        try:
            last = get()
            if expected(last):
                return last
        except (subprocess.CalledProcessError, ET.ParseError):
            pass
        time.sleep(0.25)
    if isinstance(last, list):
        for n in last:
            print("screen:", n.get("resource-id", "").rsplit("/", 1)[-1], n.get("class", "").rsplit(".", 1)[-1],
                  repr(n.get("text", "")[:60]), repr(n.get("content-desc", "")[:40]), n.get("bounds"))
    try:
        print("resumed:", [l.strip() for l in adb("shell", "dumpsys", "activity", "activities").splitlines()
                           if "ResumedActivity" in l][:2])
    except Exception:
        pass
    raise AssertionError(f"Did not observe {description}")


def key(code):
    adb("shell", "input", "keyevent", code)


def tree():
    adb("shell", "uiautomator", "dump", "/sdcard/shomer-e2e.xml")
    return list(ET.fromstring(adb("shell", "cat", "/sdcard/shomer-e2e.xml")).iter("node"))


def has_text(nodes, text):
    return any(n.get("text") == text or n.get("content-desc") == text for n in nodes)


def wait_text(text):
    return eventually(text, tree, lambda nodes: has_text(nodes, text))


def active(component):
    return eventually(
        component,
        lambda: adb("shell", "dumpsys", "activity", "activities"),
        lambda state: any(component in line and "ResumedActivity" in line for line in state.splitlines()),
    )


def install(apk_root, package):
    apks = list(Path(apk_root).glob("*.apk"))
    if len(apks) != 1:
        raise AssertionError(f"Expected one emulator APK, found {apks}")
    assert "Success" in adb("install", "-t", str(apks[0]))
    assert "Success" in adb("shell", "pm", "clear", package)
    adb("shell", "wm", "dismiss-keyguard")
    adb("shell", "wm", "size", "240x320")
    adb("shell", "wm", "density", "160")


def tap_text(text):
    for node in wait_text(text):
        if node.get("text") != text and node.get("content-desc") != text:
            continue
        bounds = re.findall(r"\d+", node.get("bounds", ""))
        if len(bounds) != 4:
            continue
        x1, y1, x2, y2 = (int(v) for v in bounds)
        if x2 > x1 and y2 > y1:
            adb("shell", "input", "tap", str((x1+x2)//2), str((y1+y2)//2))
            return
    raise AssertionError(f"No visible bounds for {text}")


TIME_RANGE = re.compile(r"\d{1,2}:\d{2}[^–]*–[^0-9]*\d{1,2}:\d{2}")


def wait_for_time_range():
    eventually(
        "offline time range in the Home view",
        tree,
        lambda nodes: any(
            TIME_RANGE.search(n.get("text", ""))
            for n in nodes
        ),
    )


def main():
    package = "com.shomer.siddur"
    install("app/build/outputs/apk/debug", package)
    component = package + "/."
    output = adb("shell", "am", "start", "-W", "-n", component + "MainActivity")
    assert "Status: ok" in output, output
    active(component + "SetupActivity")
    wait_text("English")
    key("KEYCODE_1")
    wait_text("Which nusach?")
    key("KEYCODE_1")
    active(component + "HomeActivity")
    wait_text("Brooklyn")  # Bundled default city, not an emulator/personal fix.
    key("KEYCODE_1")
    active(component + "ReaderActivity")
    eventually(
        "reader position",
        tree,
        lambda nodes: any(re.fullmatch(r"\d+\s*/\s*\d+", n.get("text", "")) for n in nodes),
    )
    key("KEYCODE_DPAD_DOWN")
    active(component + "ReaderActivity")
    key("KEYCODE_BACK")
    active(component + "HomeActivity")
    key("KEYCODE_SOFT_LEFT")
    active(component + "SettingsActivity")
    tap_text("Layout")
    tap_text("Split")
    key("KEYCODE_BACK")
    active(component + "HomeActivity")
    # Home rows wrap around (Up on the first row goes to the last), so step up one row at a
    # time until a prayer card with a time range is focused; a full lap always reaches one.
    for _ in range(12):
        key("KEYCODE_DPAD_UP")
        time.sleep(0.5)
        try:
            if any(TIME_RANGE.search(n.get("text", "")) for n in tree()):
                break
        except (subprocess.CalledProcessError, ET.ParseError):
            pass
    wait_for_time_range()
    print("Siddur Android 11 fresh setup, reader, keypad, and offline times passed")


if __name__ == "__main__":
    main()
