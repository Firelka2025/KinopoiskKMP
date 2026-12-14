"""Offline UI checks on a fresh CI emulator. No changes to application code."""
import json
from pathlib import Path
import re
import sqlite3
import subprocess
import tempfile
import time
import xml.etree.ElementTree as ET

APP = "com.firelka.kinopoisk"
OUT = Path("android-results")
OUT.mkdir(exist_ok=True)


def adb(*args, data=None):
    return subprocess.check_output(["adb", *map(str, args)], input=data, timeout=40)


def shell(*args):
    return adb("shell", *args).decode().strip()


def shot(name):
    time.sleep(0.6)
    (OUT / (name + ".png")).write_bytes(adb("exec-out", "screencap", "-p"))
    print("Screenshot:", name)


def start():
    print(shell("am", "start", "-W", "-n", APP + "/cinema.android.MainActivity"))


def find(label):
    deadline = time.monotonic() + 32
    while time.monotonic() < deadline:
        time.sleep(0.45)
        if "dumped" not in shell("uiautomator", "dump", "/sdcard/screen.xml"):
            continue
        raw = adb("exec-out", "cat", "/sdcard/screen.xml")
        (OUT / "screen.xml").write_bytes(raw)
        nodes = list(ET.fromstring(raw).iter("node"))
        for node in nodes:
            attr = node.attrib
            if label == "theme-switch" and attr.get("checkable") == "true":
                return attr
            if any(word in (attr["text"] + " " + attr["content-desc"] + " " + attr["class"]) for word in label.split("|")):
                return attr
    print("Visible:", [(n.get("text"), n.get("class")) for n in nodes if n.get("text") or n.get("checkable") == "true"])
    raise AssertionError("Missing UI element: " + label)


def tap(label):
    node = find(label)
    x, y, right, bottom = map(int, re.findall(r"\d+", node["bounds"]))
    print("Tap", label)
    shell("input", "tap", (x + right) // 2, (y + bottom) // 2)


def seed():
    # Room validates this schema on first open and creates its identity record.
    schema = json.loads(Path("core/db/schemas/cinema.db.FilmDatabase/2.json").read_text())
    sql = schema["database"]["entities"][0]["createSql"].replace("${TABLE_NAME}", "films")
    with tempfile.TemporaryDirectory() as folder:
        file = Path(folder) / "films.db"
        db = sqlite3.connect(file)
        db.execute(sql)
        db.execute("PRAGMA user_version=2")
        db.executemany("INSERT INTO films(id,title,year,description,rating,favorite) VALUES(?,?,?,?,?,1)",
                       [(i, f"Demo {i:02}", 2020, "Offline synopsis", 8.0) for i in range(1, 38)])
        db.commit()
        db.close()
        shell("run-as", APP, "mkdir", "-p", "databases")
        adb("push", file, "/data/local/tmp/films.db")
        shell("run-as", APP, "sh", "-c", "'cat > databases/films.db'", "<", "/data/local/tmp/films.db")
        print("Database:", shell("run-as", APP, "ls", "-l", "databases"))


def test():
    print(adb("install", "androidApp/build/outputs/apk/debug/androidApp-debug.apk").decode())
    shell("svc", "wifi", "disable")
    shell("svc", "data", "disable")
    seed()
    start()
    find("KP_API_KEY")
    find("Подборка фильмов")
    shot("01-catalog")
    tap("Избранное|Favorites")
    find("Demo 37")
    shot("02-favorites")
    tap("Demo 37")
    find("Убрать из избранного|Remove from favorites")
    shot("03-details")
    tap("Убрать из избранного|Remove from favorites")
    find("В избранное|Save film")
    shot("04-removed")
    tap("В избранное|Save film")
    find("Убрать из избранного|Remove from favorites")
    tap("Назад|Back")
    find("Demo 37")
    width, height = map(int, shell("wm", "size").split()[-1].split("x"))
    for _ in range(16):
        shell("input", "swipe", width // 2, height * 85 // 100, width // 2, height // 3, 330)
        time.sleep(0.35)
    find("Demo 01")
    shot("05-last-page")
    tap("Настройки|Settings")
    shot("06-initial-settings")
    tap("English")
    find("Dark theme")
    shot("06-settings")
    tap("theme-switch")
    assert find("theme-switch")["checked"] == "false"
    tap("Done")
    find("My library")
    shot("07-light")
    time.sleep(1)
    shell("am", "force-stop", APP)
    start()
    tap("Favorites")
    find("Demo 37")
    shot("08-restart")
    tap("Settings")
    assert find("theme-switch")["checked"] == "false"
    shot("09-persisted")
    print("PASS: offline favorites, 37 rows, detail, remove/add, theme, restart")
    tap("Русский")
    shot("10-russian")
    find("Тёмная тема")
    tap("Готово")
    find("Личная коллекция")
    shot("11-localized")
    time.sleep(1)
    shell("am", "force-stop", APP)
    start()
    find("Подборка фильмов")
    tap("Избранное")
    find("Личная коллекция")
    shot("12-russian-restart")
    print("PASS: RU to EN to RU, both locales persisted across restarts")


try:
    test()
except Exception:
    shot("failure")
    raise
finally:
    crash = shell("logcat", "-b", "crash", "-d")
    (OUT / "crash.txt").write_text(crash)
    print(crash[-2000:])
    assert "Process: " + APP not in crash
