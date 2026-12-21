#!/usr/bin/env python3
"""Coin Rush Gauntlet.

Runs the installed Coin Rush app on a running Android emulator: taps through the
main menu and every menu screen, enters World I level 1, runs/jumps/attacks,
opens pause, quits back to the map, screenshots every step into gauntlet/ and
reports crashes found in logcat. Exits non-zero if the app crashed or the
emulator dropped out.

Resilient: a tap that does nothing visible never stops the run; the script
keeps going and screenshots anyway.
"""
import os
import re
import struct
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = "com.ace.coinrush"
ACTIVITY = PKG + "/.MainActivity"
ADB = os.environ.get("ADB", "adb")
OUT = "gauntlet"

W, H, U = 1920, 1080, 2.625
_shot_no = 0
_log = []
_problems = []


class DeviceLost(Exception):
    pass


def log(msg):
    line = "[gauntlet] " + msg
    print(line, flush=True)
    _log.append(line)


def adb(*args, timeout=90, binary=False, quiet=False):
    try:
        r = subprocess.run([ADB, *args], capture_output=True, timeout=timeout)
    except subprocess.TimeoutExpired:
        log("adb timeout: " + " ".join(args[:3]))
        return b"" if binary else ""
    err = r.stderr.decode(errors="replace").strip()
    if r.returncode != 0 and (("device '" in err and "not found" in err) or "no devices/emulators found" in err or "device offline" in err):
        raise DeviceLost(err[:160])
    if r.returncode != 0 and not quiet:
        if err:
            log("adb rc=%d (%s): %s" % (r.returncode, " ".join(args[:2]), err[:160]))
    return r.stdout if binary else r.stdout.decode(errors="replace")


def sh(cmd, timeout=90):
    return adb("shell", cmd, timeout=timeout)


def png_size(path):
    try:
        with open(path, "rb") as f:
            head = f.read(24)
    except OSError:
        return 0, 0
    if len(head) < 24 or head[:8] != b"\x89PNG\r\n\x1a\n":
        return 0, 0
    w, h = struct.unpack(">II", head[16:24])
    return w, h


def screenshot(name):
    global _shot_no
    _shot_no += 1
    slug = re.sub(r"[^a-z0-9]+", "_", name.lower()).strip("_") or "shot"
    path = os.path.join(OUT, "%02d_%s.png" % (_shot_no, slug))
    for _ in range(2):
        data = adb("exec-out", "screencap", "-p", timeout=45, binary=True)
        if len(data) > 1000 and data[:8] == b"\x89PNG\r\n\x1a\n":
            with open(path, "wb") as f:
                f.write(data)
            log("screenshot " + path)
            return path
        time.sleep(1.0)
    log("screenshot FAILED: " + name)
    return ""


def dump_nodes():
    """Return UI nodes with text, or None when the dump itself failed."""
    for _ in range(2):
        sh("uiautomator dump /sdcard/gauntlet_ui.xml >/dev/null 2>&1", timeout=25)
        xml = sh("cat /sdcard/gauntlet_ui.xml", timeout=20)
        if "<hierarchy" in xml:
            try:
                root = ET.fromstring(xml)
            except ET.ParseError:
                time.sleep(0.4)
                continue
            nodes = []
            for n in root.iter("node"):
                txt = (n.attrib.get("text") or "").strip()
                desc = (n.attrib.get("content-desc") or "").strip()
                m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n.attrib.get("bounds", ""))
                if m and (txt or desc):
                    x1, y1, x2, y2 = (int(v) for v in m.groups())
                    nodes.append({
                        "text": txt,
                        "desc": desc,
                        "cx": (x1 + x2) // 2,
                        "cy": (y1 + y2) // 2,
                        "x1": x1,
                        "y1": y1,
                        "x2": x2,
                        "y2": y2,
                    })
            return nodes
        time.sleep(0.4)
    return None


def norm(s):
    return re.sub(r"\s+", " ", s or "").strip().upper()


def find_node(targets, nodes):
    if not nodes:
        return None
    tset = [norm(t) for t in targets]
    for t in tset:
        for n in nodes:
            if norm(n["text"]) == t or norm(n["desc"]) == t:
                return n
    for t in tset:
        for n in nodes:
            if t in norm(n["text"]) or t in norm(n["desc"]):
                return n
    return None


def px(dx, dy):
    return int(round(dx * U)), int(round(dy * U))


def tap_xy(x, y, label=""):
    log("tap %s at (%d, %d)" % (label, int(x), int(y)))
    sh("input tap %d %d" % (int(x), int(y)), timeout=30)


def tap_text(targets, timeout=8.0, fallback=None, label=None):
    end = time.time() + timeout
    while time.time() < end:
        nodes = dump_nodes()
        n = find_node(targets, nodes)
        if n:
            tap_xy(n["cx"], n["cy"], label or ("text %r" % (n["text"] or n["desc"])))
            return True
        time.sleep(0.5)
    if fallback is not None:
        tap_xy(fallback[0], fallback[1], (label or str(targets)) + " [fixed fallback]")
        return False
    log("not found on screen: %r" % (targets,))
    return False


def menu_fallback(label):
    wd, hd = W / U, H / U
    inner_w = wd - 56.0
    right_x0 = 28.0 + inner_w * 0.56
    right_w = inner_w * 0.44
    cx = right_x0 + right_w / 2.0
    base = 14.0 + ((hd - 28.0) - 197.0) / 2.0
    row_w = right_w * 0.92
    x0 = right_x0 + (right_w - row_w) / 2.0
    cell2 = (row_w - 6.0) / 2.0
    cell3 = (row_w - 12.0) / 3.0
    cell3b = (row_w - 10.0) / 3.0
    y_play = base + 20.0
    y_r1 = base + 39.6 + 6.0 + 15.6
    y_r2 = base + 39.6 + 6.0 + 31.2 + 5.0 + 15.6
    y_r3 = base + 39.6 + 6.0 + 31.2 + 5.0 + 31.2 + 5.0 + 15.0
    y_r4 = base + 39.6 + 6.0 + 31.2 + 5.0 + 31.2 + 5.0 + 30.0 + 5.0 + 14.5
    if label in ("PLAY", "START", "DAILY DONE"):
        return px(cx, y_play)
    if label == "QUEST HUB":
        return px(x0 + cell2 / 2.0, y_r1)
    if label == "SHOP":
        return px(x0 + cell2 + 6.0 + cell2 / 2.0, y_r1)
    if label == "INVENTORY":
        return px(x0 + cell2 / 2.0, y_r2)
    if label == "HERO":
        return px(x0 + cell2 + 6.0 + cell2 / 2.0, y_r2)
    if label == "DAILY":
        return px(x0 + cell3 / 2.0, y_r3)
    if label == "RECORDS":
        return px(x0 + cell3 + 6.0 + cell3 / 2.0, y_r3)
    if label == "SETTINGS":
        return px(x0 + 2.0 * (cell3 + 6.0) + cell3 / 2.0, y_r3)
    if label == "LORE":
        return px(x0 + cell3b / 2.0, y_r4)
    if label == "BESTIARY":
        return px(x0 + cell3b + 5.0 + cell3b / 2.0, y_r4)
    if label == "AWARDS":
        return px(x0 + 2.0 * (cell3b + 5.0) + cell3b / 2.0, y_r4)
    return px(cx, hd / 2.0)


def control_pos(name):
    wd, hd = W / U, H / U
    if name == "left":
        return px(45.0, hd - 34.0)
    if name == "right":
        return px(115.0, hd - 34.0)
    if name == "sprint":
        # 2.19: the ART button now sits between SPRINT and JUMP in the act row
        return px(wd - 244.0, hd - 29.0)
    if name == "jump":
        return px(wd - 119.0, hd - 34.0)
    if name == "attack":
        return px(wd - 48.0, hd - 37.0)
    if name == "pause":
        return px(wd - 32.0, 30.0)
    if name == "star":
        return px(wd - 82.0, 34.0)
    return px(wd / 2.0, hd / 2.0)


def control_node(name, nodes):
    """2.19: the touch controls carry their name as content-desc (left, right, sprint,
    ART, jump, attack), so read the live button position instead of trusting old coords."""
    if not nodes:
        return None
    t = norm(name)
    for n in nodes:
        if norm(n["desc"]) == t:
            return n
    return None


def hold_control(name, ms):
    x, y = control_pos(name)
    n = control_node(name, dump_nodes())
    if n:
        x, y = n["cx"], n["cy"]
    log("hold %s for %dms at (%d, %d)" % (name, ms, x, y))
    sh("input swipe %d %d %d %d %d" % (x, y, x, y, ms), timeout=60)


def tap_control(name):
    x, y = control_pos(name)
    n = control_node(name, dump_nodes())
    if n:
        x, y = n["cx"], n["cy"]
    tap_xy(x, y, "control " + name)


def dismiss_system_prompt():
    """Android's first-run 'Viewing full screen' prompt sits over the app."""
    for _ in range(8):
        nodes = dump_nodes()
        n = find_node(["Got it"], nodes)
        if n:
            tap_xy(n["cx"], n["cy"], "system 'Got it' prompt")
            time.sleep(1.2)
            return True
        time.sleep(0.7)
    return False


def launch_app(wait=5.0, dismiss_dialog=False, extras=""):
    sh("am force-stop " + PKG, timeout=30)
    time.sleep(0.8)
    sh("am start -n " + ACTIVITY + ((" " + extras) if extras else ""), timeout=60)
    time.sleep(wait)
    if dismiss_dialog:
        dismiss_system_prompt()
        time.sleep(1.0)


def force_landscape():
    sh("settings put system accelerometer_rotation 0")
    sh("settings put system user_rotation 1")
    sh("settings put global stay_on_while_plugged_in 3")
    sh("wm dismiss-keyguard")
    sh("input keyevent KEYCODE_WAKEUP")


def ensure_menu():
    for _ in range(3):
        nodes = dump_nodes()
        if nodes is None:
            launch_app(wait=5.0)
            return
        if find_node(["QUEST HUB", "START"], nodes):
            return
        t = find_node(["BACK", "MAP"], nodes)
        if t:
            tap_xy(t["cx"], t["cy"], "back toward menu")
            time.sleep(1.3)
            continue
        launch_app()
        return
    launch_app()


def return_to_menu():
    for _ in range(4):
        nodes = dump_nodes()
        if nodes is not None and find_node(["QUEST HUB"], nodes):
            return
        if nodes:
            t = find_node(["BACK", "MAP"], nodes)
            if t:
                tap_xy(t["cx"], t["cy"], "back")
                time.sleep(1.3)
                continue
        break
    log("relaunching app to get back to the menu")
    launch_app(wait=5.0)


def back_to_arabic_menu():
    """2.8: in Arabic the menu buttons are mirrored, so walk back by the translated labels
    instead of fixed coordinates; the phone's Back key is the last resort."""
    for _ in range(7):
        nodes = dump_nodes()
        if nodes is None:
            break
        if find_node(["الإعدادات"], nodes) and find_node(["العب", "ابدأ"], nodes):
            return
        moved = False
        for label in ("رجوع", "القائمة", "إغلاق"):
            t = find_node([label], nodes)
            if t:
                tap_xy(t["cx"], t["cy"], "arabic back '%s'" % label)
                time.sleep(1.4)
                moved = True
                break
        if not moved:
            log("press system BACK (arabic)")
            sh("input keyevent 4")
            time.sleep(1.4)
    log("arabic: back to menu loop ended")


def find_crashes(logcat):
    lines = (logcat or "").splitlines()
    hits = []
    for i, line in enumerate(lines):
        if "FATAL EXCEPTION" in line or "Fatal signal" in line:
            block = "\n".join(lines[i:i + 45])
            if PKG in block:
                hits.append(block)
    return hits


def check(name, ok, detail=""):
    if ok:
        log("CHECK OK: " + name)
    else:
        _problems.append(name + ((" (" + detail + ")") if detail else ""))
        log("CHECK FAILED: " + name + ((" - " + detail) if detail else ""))


def rects_overlap(a, b):
    return a["x1"] < b["x2"] and b["x1"] < a["x2"] and a["y1"] < b["y2"] and b["y1"] < a["y2"]


def finish(crashes, alive, reason=""):
    with open(os.path.join(OUT, "gauntlet_log.txt"), "w") as f:
        f.write("\n".join(_log) + "\n")
    if crashes:
        with open(os.path.join(OUT, "crash.txt"), "w") as f:
            f.write("\n\n----\n\n".join(crashes))
        log("CRASH DETECTED in " + PKG)
        sys.exit(1)
    if _problems:
        with open(os.path.join(OUT, "problems.txt"), "w") as f:
            f.write("\n".join(_problems) + "\n")
        log("FAILED CHECKS: " + "; ".join(_problems))
        sys.exit(1)
    if not alive:
        log("app process is not running at the end" + ((": " + reason) if reason else ""))
        sys.exit(1)
    log("GAUNTLET OK")
    sys.exit(0)


def run():
    global W, H, U
    log("starting the Gauntlet")
    adb("wait-for-device")
    booted = False
    for _ in range(150):
        if "1" in sh("getprop sys.boot_completed"):
            booted = True
            break
        time.sleep(2)
    if not booted:
        log("emulator did not finish booting")
        finish([], False, "no boot")

    force_landscape()
    time.sleep(1)
    launch_app(wait=7.0, dismiss_dialog=True)
    first = screenshot("main_menu")
    if first:
        w, h = png_size(first)
        if w and h:
            W, H = w, h
    den = re.findall(r"\d+", sh("wm density"))
    if den:
        U = int(den[-1]) / 160.0
    log("screen %dx%d, density scale %.3f (%.1f x %.1f dp)" % (W, H, U, W / U, H / U))

    if H > W:
        log("screen is portrait; forcing landscape and relaunching")
        force_landscape()
        time.sleep(1)
        launch_app()
        first = screenshot("main_menu_landscape")
        if first:
            w, h = png_size(first)
            if w and h:
                W, H = w, h
        log("screen now %dx%d" % (W, H))

    nodes = dump_nodes()
    if nodes:
        log("visible texts: " + ", ".join((n["text"] or n["desc"])[:24] for n in nodes[:20]))
    else:
        log("UI dump shows no text on the menu (will use fixed coordinates)")

    # 2.15: switch Assist mode on from the main menu's Settings before the run, so the
    # pause menu shows ASSIST ON, then come back to the menu.
    if tap_text(["SETTINGS"], timeout=5.0, fallback=menu_fallback("SETTINGS")):
        time.sleep(1.6)
        if tap_text(["ASSIST MODE"], timeout=5.0, fallback=None):
            time.sleep(1.0)
            screenshot("settings_assist_on_start")
        tap_text(["BACK"], timeout=5.0, fallback=px(43.0, 449.0))
        time.sleep(1.6)
        screenshot("main_menu_assist_on")

    # 1) Main menu -> START -> hero select -> BEGIN -> world map
    tap_text(["START", "PLAY"], timeout=6.0, fallback=menu_fallback("PLAY"))
    time.sleep(2.0)
    screenshot("character_select")
    tap_text(["BEGIN"], timeout=6.0, fallback=px(W / U - 90.0, H / U - 30.0))
    time.sleep(2.5)
    screenshot("world_map")

    # 1b) 2.6/2.16: tap the Gate Key slots (second header row), screenshot the panel, close it
    tap_text(["KEYS 0/5", "KEYS"], timeout=4.0, fallback=px(205.0, 52.0))
    time.sleep(1.5)
    screenshot("gate_keys")
    tap_text(["CLOSE"], timeout=4.0, fallback=px((W / U) / 2.0, (H / U) * 0.68))
    time.sleep(1.2)

    # 2) World I -> its path -> level 1 -> preview -> PLAY
    tap_text(["ASHEN GATE", "WORLD I"], timeout=6.0, fallback=px((W / U) / 2.0, 132.0))
    time.sleep(2.5)
    screenshot("world_1_path")
    tx, ty = px((W / U) / 2.0, 96.0)
    tap_xy(tx, ty, "world 1 level 1 node")
    time.sleep(2.0)
    screenshot("level1_preview")
    # 2.18: the preview names the blade in hand and its element
    nodes = dump_nodes() or []
    check("level preview shows your equipped blade and element", find_node(["YOUR BLADE"], nodes) is not None)
    tap_text(["PLAY"], timeout=6.0, fallback=px((W / U) / 2.0, (H / U) * 0.62))
    time.sleep(2.0)
    screenshot("level1_story")

    # 3) Skip the story and opening cutscenes (world intro, blade)
    for i in range(5):
        nodes = dump_nodes()
        if nodes is None:
            tap_xy(*px(W / U - 39.0, 26.0), label="SKIP (blind fallback)")
            time.sleep(1.8)
            screenshot("level1_cutscene_%d" % (i + 1))
            continue
        n = find_node(["SKIP"], nodes)
        if n is None:
            c = find_node(["CONTINUE"], nodes)
            if c is None:
                break
            tap_xy(c["cx"], c["cy"], "CONTINUE")
            time.sleep(1.5)
            screenshot("level1_cutscene_%d" % (i + 1))
            continue
        tap_xy(n["cx"], n["cy"], "SKIP")
        time.sleep(1.8)
        screenshot("level1_cutscene_%d" % (i + 1))
    time.sleep(2.5)
    screenshot("level1_game_start")

    # 2.19: the touch controls are named for accessibility, so the Sword Art button can be found
    nodes = dump_nodes() or []
    check("Sword Art button is on the touch controls", find_node(["ART"], nodes) is not None)
    # tap it once while the gauge is still charging: nothing should happen and nothing should crash
    tap_text(["ART"], timeout=2.0, fallback=None)
    time.sleep(0.5)

    # 3b) 2.5: open pause and resume right away, before the run to the right can get the hero killed
    tap_control("pause")
    time.sleep(1.4)
    screenshot("pause_menu_early")
    screenshot("pause_menu_assist")
    if tap_text(["RESUME"], timeout=5.0, fallback=None):
        time.sleep(1.2)
        screenshot("game_resumed_early")

    # 3c) 2.17: Settings opens over a paused run from the pause menu, and its RESUME button
    # comes straight back to that same paused run instead of the main menu.
    tap_control("pause")
    time.sleep(1.3)
    if tap_text(["SETTINGS"], timeout=5.0, fallback=None):
        time.sleep(1.5)
        screenshot("pause_settings")
        nodes = dump_nodes() or []
        check("pause menu SETTINGS opens the settings screen", find_node(["SOUND EFFECTS"], nodes) is not None)
        if tap_text(["RESUME"], timeout=5.0, fallback=None):
            time.sleep(1.4)
            nodes = dump_nodes() or []
            check("settings RESUME returns to the paused run", find_node(["PAUSED"], nodes) is not None)
            screenshot("pause_settings_resumed")
            tap_text(["RESUME"], timeout=5.0, fallback=None)
            time.sleep(1.2)
    else:
        check("pause menu has a SETTINGS button", False)
        if tap_text(["RESUME"], timeout=4.0, fallback=None):
            time.sleep(1.0)

    # 4) Play: run right, jump, attack, run further
    hold_control("right", 2500)
    screenshot("game_run_right")
    tap_control("jump")
    time.sleep(0.7)
    screenshot("game_jump")
    hold_control("right", 1500)
    hold_control("attack", 1800)
    screenshot("game_attack")
    hold_control("right", 2500)
    screenshot("game_run_further")
    hold_control("attack", 900)
    tap_control("jump")
    time.sleep(0.6)
    screenshot("game_action")

    nodes = dump_nodes() or []
    if find_node(["YOU DIED"], nodes):
        n = find_node(["RETRY FROM CHECKPOINT"], nodes)
        if n:
            tap_xy(n["cx"], n["cy"], "RETRY FROM CHECKPOINT")
            time.sleep(1.8)
            screenshot("game_respawned")
    # 2.18: the tutorial is five steps now; step 4 is SPRINT and pressing it reveals the
    # ELEMENTS & THE FORGE card with GOT IT.
    # 2.19c: a respawn can leave the tutorial card mid-way, so walk it up to step 4/5
    # (SPRINT) with a quick move-jump-attack before pressing SPRINT.
    for attempt in range(4):
        nodes = dump_nodes() or []
        if find_node(["YOU DIED"], nodes) is not None:
            n = find_node(["RETRY FROM CHECKPOINT"], nodes)
            if n:
                tap_xy(n["cx"], n["cy"], "RETRY FROM CHECKPOINT")
                time.sleep(1.8)
                continue
        if find_node(["4/5"], nodes) is not None:
            break
        hold_control("right", 700)
        tap_control("jump")
        time.sleep(0.4)
        hold_control("attack", 700)
        time.sleep(0.5)
    nodes = dump_nodes() or []
    if find_node(["4/5"], nodes) is not None:
        check("tutorial teaches SPRINT as step 4 of 5", find_node(["SPRINT"], nodes) is not None)
        hold_control("sprint", 800)
        time.sleep(0.6)
        screenshot("game_sprint")
        nodes = dump_nodes() or []
        check("pressing SPRINT advances the tutorial to the last step", find_node(["5/5"], nodes) is not None)
    else:
        check("tutorial reaches the SPRINT step", False, "no 4/5 card on screen")
    if tap_text(["GOT IT"], timeout=2.5, fallback=None):
        time.sleep(1.0)
        screenshot("game_tutorial_done")

    # 5) Pause, resume, pause again, quit to world map
    tap_control("pause")
    time.sleep(1.5)
    screenshot("pause_menu")
    tap_text(["RESUME"], timeout=5.0, fallback=None)
    time.sleep(1.2)
    screenshot("game_resumed")
    tap_control("pause")
    time.sleep(1.2)
    tap_text(["QUIT"], timeout=5.0, fallback=None)
    time.sleep(1.2)
    screenshot("quit_confirm")
    tap_text(["QUIT"], timeout=5.0, fallback=None)
    time.sleep(2.0)
    screenshot("after_quit_world_map")

    # 6) World map -> back to main menu (now with PLAY)
    tap_text(["BACK"], timeout=5.0, fallback=px(43.0, 24.0))
    time.sleep(1.8)
    screenshot("main_menu_after_play")

    # 7) Tour every menu button, screenshot, come back
    tour = [
        ("QUEST HUB", "quest_hub"),
        ("SHOP", "shop"),
        ("INVENTORY", "inventory"),
        ("HERO", "hero"),
        ("DAILY", "daily"),
        ("RECORDS", "records"),
        ("SETTINGS", "settings"),
        ("LORE", "lore"),
        ("BESTIARY", "bestiary"),
        ("AWARDS", "awards"),
        ("PLAY", "world_map_again"),
    ]
    for label, slug in tour:
        ensure_menu()
        tap_text([label], timeout=6.0, fallback=menu_fallback(label))
        time.sleep(1.8)
        screenshot("menu_" + slug)
        if slug == "records":
            nodes = dump_nodes() or []
            check("Records shows SHARE RECORDS", find_node(["SHARE RECORDS"], nodes) is not None)
            # 2.20: the OVERALL card now counts lifetime play time and deaths
            check("Records OVERALL card shows TIME PLAYED and DEATHS",
                  find_node(["TIME PLAYED"], nodes) is not None and find_node(["DEATHS"], nodes) is not None)
        if slug == "awards":
            # 2.19: the award list grew past the original nine (18 total). The new entries
            # sit below the first screen, so check the total in the header, then scroll the
            # list and require all nine 2.19 achievements to appear.
            nodes = dump_nodes() or []
            check("Awards shows the 18-achievement total", find_node(["/18"], nodes) is not None)
            # 2.21: every award card shows the coins it pays on unlock (FIRST BLOOD pays 100)
            check("Awards shows coin rewards on the cards", find_node(["+100"], nodes) is not None)
            new_awards = [
                "RELIC HUNTER", "GATE WALKER", "GOLDEN EDGE", "SECOND CYCLE", "ECOLOGIST",
                "ARCHIVIST", "DEPTH TWENTY", "THIRTY DAYS", "SLAYER",
            ]
            found = set()
            for page in range(8):
                nodes = dump_nodes() or []
                for a in new_awards:
                    if a not in found and find_node([a], nodes) is not None:
                        found.add(a)
                if page == 1:
                    screenshot("menu_awards_scrolled")
                if len(found) == len(new_awards):
                    break
                sh("input swipe 640 560 640 160 450")
                time.sleep(0.9)
            missing = [a for a in new_awards if a not in found]
            check("Awards lists the new 2.19 achievements", not missing, "missing: " + ", ".join(missing))
        if slug == "settings":
            # 2.12: scroll the left column down to show the save slots backups
            # 2.13: swipe to the very bottom so the whole SHARE/COPY/PASTE row and its hint show
            sh("input swipe 300 600 300 180 500")
            time.sleep(0.8)
            sh("input swipe 300 600 300 180 500")
            time.sleep(1.0)
            screenshot("menu_settings_scrolled")
            # 2.12/2.15: Assist mode is ON from the pre-run switch; flip it off, back on, then off again
            if tap_text(["ASSIST MODE"], timeout=4.0, fallback=None):
                time.sleep(1.0)
                screenshot("settings_assist_off")
                if tap_text(["ASSIST MODE"], timeout=4.0, fallback=None):
                    time.sleep(1.0)
                    screenshot("settings_assist_on")
                    if tap_text(["ASSIST MODE"], timeout=4.0, fallback=None):
                        time.sleep(0.8)
            # 2.14: PASTE asks before it overwrites the slot
            if tap_text(["PASTE"], timeout=4.0, fallback=None):
                time.sleep(1.0)
                screenshot("settings_paste_confirm")
                if tap_text(["CANCEL"], timeout=4.0, fallback=None):
                    time.sleep(0.8)
                    screenshot("settings_paste_cancelled")
            # cancelling a confirm dialog returns to the top of Settings; scroll down again for IMPORT
            sh("input swipe 300 600 300 180 500")
            time.sleep(0.8)
            sh("input swipe 300 600 300 180 500")
            time.sleep(1.0)
            # 2.15: IMPORT asks before it overwrites the slot too
            if tap_text(["IMPORT"], timeout=4.0, fallback=None):
                time.sleep(1.0)
                screenshot("settings_import_confirm")
                if tap_text(["CANCEL"], timeout=4.0, fallback=None):
                    time.sleep(0.8)
                    screenshot("settings_import_cancelled")
        if slug == "quest_hub":
            # 2.13: scroll the VESPER panel down to show the Weekly Hunt and the totals row
            sh("input swipe 700 600 700 200 500")
            time.sleep(1.0)
            screenshot("menu_quest_hub_scrolled")
        return_to_menu()
    # 7b) 2.5: the phone's Back button closes a sub-screen instead of the app
    ensure_menu()
    tap_text(["SETTINGS"], timeout=6.0, fallback=menu_fallback("SETTINGS"))
    time.sleep(1.8)
    log("press system BACK from Settings")
    sh("input keyevent 4")
    time.sleep(1.6)
    nodes = dump_nodes()
    if nodes is not None and find_node(["QUEST HUB"], nodes):
        log("BACK returned to the main menu")
    else:
        log("BACK did not return to the menu; relaunching")
        launch_app(wait=5.0)
    screenshot("back_button_to_menu")
    screenshot("main_menu_final")

    # 7c) 2.7: Arabic pass - switch the language in Settings, then screenshot the
    # world map, the Gate Keys panel, the world path and the level preview so the
    # translated counts, lock line, key panel and stage-kind line are on record.
    ensure_menu()
    tap_text(["SETTINGS"], timeout=6.0, fallback=menu_fallback("SETTINGS"))
    time.sleep(1.8)
    if tap_text(["العربية"], timeout=5.0, fallback=None):
        time.sleep(1.8)
        screenshot("settings_arabic")
        sh("input swipe 980 600 980 180 500")
        time.sleep(0.8)
        sh("input swipe 980 600 980 180 500")
        time.sleep(1.0)
        screenshot("settings_arabic_scrolled")
        tap_text(["رجوع", "BACK"], timeout=5.0, fallback=px(W / U - 45.0, H / U - 26.0))
        time.sleep(1.8)
        screenshot("main_menu_arabic")
        tap_text(["العب", "PLAY"], timeout=5.0, fallback=px((W / U) * 0.28, H / U / 2.0))
        time.sleep(2.2)
        screenshot("world_map_arabic")
        tap_text(["المفاتيح", "KEYS"], timeout=4.0, fallback=None)
        time.sleep(1.5)
        screenshot("gate_keys_arabic")
        tap_text(["إغلاق", "CLOSE"], timeout=4.0, fallback=px((W / U) / 2.0, (H / U) * 0.68))
        time.sleep(1.2)
        tap_text(["ASHEN GATE", "العالم I", "البوابة الرمادية"], timeout=6.0, fallback=px((W / U) / 2.0, 132.0))
        time.sleep(2.5)
        screenshot("world_1_path_arabic")
        tx, ty = px((W / U) / 2.0, 96.0)
        tap_xy(tx, ty, "world 1 level 1 node arabic")
        time.sleep(2.0)
        screenshot("level1_preview_arabic")

        # 2.8: close the preview, walk back to the menu and tour every menu screen in Arabic
        tap_text(["إغلاق", "CLOSE"], timeout=4.0, fallback=None)
        time.sleep(1.2)
        back_to_arabic_menu()
        screenshot("main_menu_arabic_again")
        tour_ar = [
            ("مركز المهام", "hub_arabic"),
            ("المتجر", "shop_arabic"),
            ("الحقيبة", "inventory_arabic"),
            ("الأرقام القياسية", "records_arabic"),
            ("القصة", "lore_arabic"),
            ("الوحوش", "bestiary_arabic"),
            ("الجوائز", "awards_arabic"),
        ]
        for label, slug in tour_ar:
            back_to_arabic_menu()
            if tap_text([label], timeout=6.0, fallback=None):
                time.sleep(1.8)
                screenshot("menu_" + slug)
                if slug == "hub_arabic":
                    # 2.13: scroll the VESPER panel down to show the Weekly Hunt row in Arabic
                    sh("input swipe 400 600 400 200 500")
                    time.sleep(1.0)
                    screenshot("menu_quest_hub_scrolled_arabic")
                if slug == "records_arabic":
                    nodes = dump_nodes() or []
                    check("Arabic Records shows TIME PLAYED and DEATHS",
                          find_node(["وقت اللعب"], nodes) is not None and find_node(["الوفيات"], nodes) is not None)
            else:
                log("arabic tour: could not open %r" % (label,))
        back_to_arabic_menu()
        screenshot("main_menu_arabic_end")
    else:
        log("could not find the Arabic language button in Settings")

    # 7d) 2.16: seeded end-game state matching Ace's phone: NG+ Impossible, 5/5 keys,
    # 22285 coins, every world cleared. The World Map body must show its banners under the
    # header, header texts must not overlap, and the Gate Keys sheet's all-five line and
    # CLOSE must sit on screen (English first, then Arabic for the longest labels).
    log("seeding NG+ Impossible, 5/5 keys, 22285 coins (seed_ngplus_full)")
    launch_app(wait=7.0, dismiss_dialog=True, extras="--ez seed_ngplus_full true")
    screenshot("ngplus_full_main_menu")
    tap_text(["PLAY", "START"], timeout=6.0, fallback=menu_fallback("PLAY"))
    time.sleep(2.5)
    screenshot("world_map_ngplus_full")
    nodes = dump_nodes() or []
    check("seeded NG+ Impossible map shows world banners",
          find_node(["ASHEN GATE"], nodes) is not None and find_node(["WORLD I"], nodes) is not None,
          "no ASHEN GATE / WORLD I text found under the header")
    hdr = {}
    for n in nodes:
        nt = norm(n["text"])
        if "KEYS 5/5" in nt:
            hdr["keys"] = n
        if "NEW GAME+" in nt:
            hdr["ng"] = n
        if "COINS 22285" in nt:
            hdr["coins"] = n
    check("seeded map header shows KEYS 5/5, NEW GAME+ and Coins 22285",
          all(k in hdr for k in ("keys", "ng", "coins")),
          "found: " + ",".join(sorted(hdr.keys())))
    overlaps = []
    keys_in_hdr = list(hdr.items())
    for i in range(len(keys_in_hdr)):
        for j in range(i + 1, len(keys_in_hdr)):
            if rects_overlap(keys_in_hdr[i][1], keys_in_hdr[j][1]):
                overlaps.append(keys_in_hdr[i][0] + "/" + keys_in_hdr[j][0])
    check("seeded map header texts do not overlap", len(overlaps) == 0, ",".join(overlaps))
    tap_text(["KEYS 5/5", "KEYS"], timeout=4.0, fallback=px(205.0, 52.0))
    time.sleep(1.5)
    screenshot("gate_keys_ngplus_full")
    nodes = dump_nodes() or []
    all_line = find_node(["All five keys held"], nodes)
    check("Gate Keys panel shows the all-five-keys line", all_line is not None)
    if all_line is not None:
        check("Gate Keys all-five-keys line is on screen",
              all_line["y1"] >= 0 and all_line["y2"] <= H,
              "y=%d..%d H=%d" % (all_line["y1"], all_line["y2"], H))
    close_n = find_node(["CLOSE"], nodes)
    check("Gate Keys CLOSE is on screen in the all-five state",
          close_n is not None and close_n["y1"] >= 0 and close_n["y2"] <= H,
          "CLOSE missing or outside 0..%d" % H)
    tap_text(["CLOSE"], timeout=4.0, fallback=px((W / U) / 2.0, (H / U) * 0.68))
    time.sleep(1.2)

    # Arabic in the same end-game state (longest header and sheet strings)
    tap_text(["BACK"], timeout=5.0, fallback=px(43.0, 24.0))
    time.sleep(1.8)
    tap_text(["SETTINGS"], timeout=6.0, fallback=menu_fallback("SETTINGS"))
    time.sleep(1.8)
    if tap_text(["العربية"], timeout=5.0, fallback=None):
        time.sleep(1.6)
        tap_text(["رجوع", "BACK"], timeout=5.0, fallback=px(W / U - 45.0, H / U - 26.0))
        time.sleep(1.8)
        screenshot("ngplus_full_main_menu_arabic")
        tap_text(["العب", "PLAY"], timeout=5.0, fallback=px((W / U) * 0.28, H / U / 2.0))
        time.sleep(2.4)
        screenshot("world_map_arabic_ngplus_full")
        nodes = dump_nodes() or []
        check("Arabic NG+ Impossible map shows world banners",
              find_node(["البوابة الرمادية", "ASHEN GATE"], nodes) is not None)
        tap_text(["المفاتيح", "KEYS"], timeout=4.0, fallback=px(205.0, 52.0))
        time.sleep(1.5)
        screenshot("gate_keys_arabic_ngplus_full")
        nodes = dump_nodes() or []
        ar_all = find_node(["كل المفاتيح"], nodes)
        check("Arabic Gate Keys panel shows the all-five-keys line", ar_all is not None)
        if ar_all is not None:
            check("Arabic Gate Keys all-five-keys line is on screen",
                  ar_all["y1"] >= 0 and ar_all["y2"] <= H,
                  "y=%d..%d H=%d" % (ar_all["y1"], ar_all["y2"], H))

    # 7e) 2.19: New Game+ really restarts the story. Seed a save that cleared the story but has
    # not started NG+ yet (1234 coins, all five blades, final gate cleared), open the Hub, start
    # New Game+, confirm, and check the map is back at World I with no keys while coins are kept.
    log("seeding a story-cleared save for the New Game+ restart check (seed_ngplus_ready)")
    launch_app(wait=7.0, dismiss_dialog=True, extras="--ez seed_ngplus_ready true")
    screenshot("ngplus_ready_main_menu")
    if tap_text(["QUEST HUB"], timeout=6.0, fallback=menu_fallback("QUEST HUB")):
        time.sleep(2.0)
        screenshot("ngplus_ready_hub")
        # the START NEW GAME+ row sits low in the scrollable Hub panel; scroll it into view
        sh("input swipe 700 600 700 200 500")
        time.sleep(0.8)
        sh("input swipe 700 600 700 200 500")
        time.sleep(1.0)
        screenshot("ngplus_ready_hub_scrolled")
        if tap_text(["START NEW GAME+"], timeout=6.0, fallback=None):
            time.sleep(1.5)
            screenshot("ngplus_difficulty_sheet")
            if tap_text(["START NG+"], timeout=5.0, fallback=None):
                time.sleep(1.2)
                screenshot("ngplus_confirm")
                nodes = dump_nodes() or []
                check("New Game+ asks before restarting the story",
                      find_node(["BEGIN NEW GAME+"], nodes) is not None)
                if tap_text(["START"], timeout=4.0, fallback=None):
                    time.sleep(2.4)
                    screenshot("ngplus_restarted_world_map")
                    nodes = dump_nodes() or []
                    check("New Game+ restarts the story at World I with no keys",
                          find_node(["KEYS 0/5"], nodes) is not None and find_node(["ASHEN GATE"], nodes) is not None,
                          "map header or banners missing")
                    check("New Game+ header shows the difficulty tag and kept coins",
                          find_node(["NEW GAME+ NORMAL"], nodes) is not None and find_node(["Coins 1234"], nodes) is not None)
                    check("New Game+ resets World I progress to 0/10",
                          find_node(["0/10"], nodes) is not None)
                else:
                    check("New Game+ confirm START button answered", False)
            else:
                check("New Game+ sheet has START NG+", False)
        else:
            check("Hub shows START NEW GAME+ after the story ends", False)
    else:
        check("Quest Hub opens in the story-cleared seed", False)

    # 7f) 2.20: lifetime play time and deaths. Seed a save with 1h 30m played and 7 deaths,
    # open Records and check the OVERALL card shows both numbers.
    log("seeding a save for the play time and deaths check (seed_records)")
    launch_app(wait=7.0, dismiss_dialog=True, extras="--ez seed_records true")
    screenshot("records_seed_main_menu")
    if tap_text(["RECORDS"], timeout=6.0, fallback=menu_fallback("RECORDS")):
        time.sleep(1.8)
        screenshot("records_playtime_deaths")
        nodes = dump_nodes() or []
        check("Records OVERALL card shows TIME PLAYED", find_node(["TIME PLAYED"], nodes) is not None)
        check("Records OVERALL card shows DEATHS", find_node(["DEATHS"], nodes) is not None)
        check("Records shows the seeded play time 1h 30m", find_node(["1h 30m"], nodes) is not None)
        check("Records shows the seeded death count 7", find_node(["DEATHS 7"], nodes) is not None)
    else:
        check("Records opens in the seeded save", False)

    # 7g) 2.21: the menu NEXT line is a tap shortcut into that stage's world path preview,
    # and the save-slot lines carry hero, progress, play time, coins and the real NG+ state.
    log("seeding a save for the NEXT shortcut and slot summary checks (seed_221)")
    launch_app(wait=7.0, dismiss_dialog=True, extras="--ez seed_221 true")
    screenshot("next_seed_main_menu")
    nodes = dump_nodes() or []
    check("menu NEXT line names World I level 3",
          find_node(["NEXT:"], nodes) is not None and find_node(["BROKEN AQUEDUCT"], nodes) is not None)
    if tap_text(["BROKEN AQUEDUCT"], timeout=6.0, fallback=None):
        time.sleep(2.4)
        screenshot("next_tap_world_path_preview")
        nodes = dump_nodes() or []
        check("tapping NEXT opens the stage preview on the world path",
              find_node(["BROKEN AQUEDUCT"], nodes) is not None and find_node(["CLOSE"], nodes) is not None,
              "preview card not found after tapping NEXT")
        tap_text(["CLOSE"], timeout=5.0, fallback=None)
        time.sleep(1.2)
        screenshot("next_preview_closed_world_path")
        tap_text(["BACK"], timeout=5.0, fallback=None)
        time.sleep(1.4)
        tap_text(["BACK"], timeout=5.0, fallback=None)
        time.sleep(1.6)
    else:
        check("menu NEXT line is tappable", False)
    if tap_text(["SETTINGS"], timeout=6.0, fallback=menu_fallback("SETTINGS")):
        time.sleep(1.8)
        # bring the SAVE SLOTS card into view without scrolling it past the top
        sh("input swipe 300 520 300 300 500")
        time.sleep(1.0)
        nodes = dump_nodes() or []
        if find_node(["RANGER"], nodes) is None:
            sh("input swipe 300 520 300 360 500")
            time.sleep(1.0)
            nodes = dump_nodes() or []
        screenshot("settings_slot_summaries_221")
        check("save slot lines show the hero name",
              find_node(["SHADOW SWORDSMAN"], nodes) is not None and find_node(["RANGER"], nodes) is not None)
        check("save slot lines show progress out of 50",
              find_node(["2/50"], nodes) is not None and find_node(["7/50"], nodes) is not None)
        check("save slot lines show play time", find_node(["1H 30M"], nodes) is not None)
        check("save slot line shows NG+ and its difficulty on the NG+ save",
              find_node(["NEW GAME+ HARD"], nodes) is not None)
    else:
        check("Settings opens in the seed_221 save", False)

    # 7h) 2.21: a save that cleared World III before the betrayal trigger moved (35 -> 25) gets
    # the scene queued on load; the Hub offers VESPER TURNS and shows the traitor state after.
    log("seeding a post-World-III save for the betrayal fallback check (seed_221_betray)")
    launch_app(wait=7.0, dismiss_dialog=True, extras="--ez seed_221_betray true")
    screenshot("betray_seed_main_menu")
    if tap_text(["QUEST HUB"], timeout=6.0, fallback=menu_fallback("QUEST HUB")):
        time.sleep(2.0)
        screenshot("betray_pending_hub")
        nodes = dump_nodes() or []
        check("old save past World III gets the queued betrayal in the Hub",
              find_node(["VESPER TURNS"], nodes) is not None)
        if tap_text(["VESPER TURNS"], timeout=5.0, fallback=None):
            time.sleep(2.0)
            screenshot("betray_scene")
            tap_text(["SKIP"], timeout=5.0, fallback=px(W / U - 39.0, 26.0))
            time.sleep(2.0)
            screenshot("betray_traitor_hub")
            nodes = dump_nodes() or []
            check("watching the queued betrayal turns the Hub to the traitor state",
                  find_node(["VESPER - TRAITOR"], nodes) is not None)
        else:
            check("Hub VESPER TURNS button answers", False)
    else:
        check("Quest Hub opens in the seed_221_betray save", False)

    # 8) Crash check from the live logcat file and the app process
    logcat = ""
    try:
        if os.path.exists(os.path.join(OUT, "logcat.txt")):
            with open(os.path.join(OUT, "logcat.txt"), errors="replace") as f:
                logcat = f.read()
    except OSError:
        pass
    crashes = find_crashes(logcat)
    alive = sh("pidof " + PKG).strip() != ""
    log("app alive at end: %s" % alive)
    if crashes:
        log("crashes found in logcat: %d" % len(crashes))
    finish(crashes, alive, "process gone")


def main():
    try:
        run()
    except DeviceLost as e:
        log("EMULATOR DISCONNECTED: " + str(e))
        finish([], False, "emulator lost")


if __name__ == "__main__":
    main()
