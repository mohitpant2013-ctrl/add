#!/usr/bin/env python3
"""Apply narrowly-scoped Minecraft 1.16.5 / Forge 36.2.42 compile fixes."""
from pathlib import Path
import sys

root = Path(sys.argv[1] if len(sys.argv) > 1 else "DEFTKEYS")
screen = root / "src/main/java/com/fyredeft/deftkeys/DeftKeysScreen.java"
hud = root / "src/main/java/com/fyredeft/deftkeys/DeftHud.java"

def replace_once(path: Path, old: str, new: str) -> None:
    source = path.read_text(encoding="utf-8")
    count = source.count(old)
    if count != 1:
        raise SystemExit(f"{path}: expected exactly one occurrence of {old!r}, found {count}")
    path.write_text(source.replace(old, new, 1), encoding="utf-8")

replace_once(screen, "clearWidgets();", "this.children.clear(); this.buttons.clear();")
for old, new in [
    ("180*DeftConfig.data.keys.scale,150*DeftConfig.data.keys.scale",
     "(int)(180*DeftConfig.data.keys.scale),(int)(150*DeftConfig.data.keys.scale)"),
    ("230*DeftConfig.data.stats.scale,40*DeftConfig.data.stats.scale",
     "(int)(230*DeftConfig.data.stats.scale),(int)(40*DeftConfig.data.stats.scale)"),
    ("150*DeftConfig.data.combo.scale,40*DeftConfig.data.combo.scale",
     "(int)(150*DeftConfig.data.combo.scale),(int)(40*DeftConfig.data.combo.scale)"),
]:
    replace_once(screen, old, new)

replace_once(hud, "mc.getFps()", "mc.fpsString.split(\" \")[0]")
print("Applied 5 source compatibility fixes.")
