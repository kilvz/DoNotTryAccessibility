#!/usr/bin/env python3
"""Fail when Chinese text appears where this fork must be English.

The product source of this fork is English-only: README, build files, the
manifest, layouts, Kotlin sources and the default ``res/values`` resources.
Chinese is allowed only as localization data under
``app/src/main/res/values-zh-rCN/``.

Run from anywhere: ``python3 tools/english/check.py``.
"""

from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
HAN = re.compile(r"[\u3400-\u4dbf\u4e00-\u9fff\uf900-\ufaff]")
SKIP_DIRS = {".git", ".gradle", ".kotlin", ".idea", "build", "__pycache__"}
ALLOWED_PREFIXES = ("app/src/main/res/values-zh-rCN/", "tools/english/")


def iter_files():
    for path in sorted(ROOT.rglob("*")):
        if not path.is_file():
            continue
        rel_parts = path.relative_to(ROOT).parts
        if any(part in SKIP_DIRS for part in rel_parts):
            continue
        yield path, "/".join(rel_parts)


def main() -> int:
    violations: list[str] = []
    checked = 0
    for path, rel in iter_files():
        if rel.startswith(ALLOWED_PREFIXES):
            continue
        try:
            data = path.read_bytes()
        except OSError:
            continue
        if b"\x00" in data[:4096]:
            continue
        try:
            text = data.decode("utf-8")
        except UnicodeDecodeError:
            continue
        checked += 1
        for number, line in enumerate(text.splitlines(), 1):
            if HAN.search(line):
                violations.append(f"{rel}:{number}: {line.strip()}")

    if violations:
        print("Chinese text found outside the Chinese localization:")
        for violation in violations:
            print("  " + violation)
        return 1
    print(f"English check passed ({checked} files scanned).")
    return 0


if __name__ == "__main__":
    sys.exit(main())
