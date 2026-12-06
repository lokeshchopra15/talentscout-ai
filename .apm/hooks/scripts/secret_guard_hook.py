#!/usr/bin/env python3
"""Secret-guard hook for TalentSense (.apm/hooks).

Scans target project files for accidentally hardcoded API keys or tokens.
"""

from __future__ import annotations

import pathlib
import re
import sys

SECRET_PATTERNS = [
    ("OpenAI API key", re.compile(r"\bsk-[A-Za-z0-9_-]{20,}\b")),
    ("Google AI / Gemini key", re.compile(r"\bAIza[0-9A-Za-z_-]{30,}\b")),
    ("Google AQ token", re.compile(r"\bAQ\.[A-Za-z0-9_-]{25,}\b")),
    ("Generic hard-coded GEP_API_KEY", re.compile(r"GEP_API_KEY\s*=\s*['\"]?(?!<your|\$\{)[A-Za-z0-9._-]{16,}")),
]

IGNORE_PARTS = {".git", "target", ".m2", "__pycache__"}


def scan_path(root: pathlib.Path) -> list[str]:
    findings: list[str] = []
    for path in root.rglob("*"):
        if not path.is_file():
            continue
        if any(part in IGNORE_PARTS for part in path.parts):
            continue
        if path.suffix.lower() in {".jpg", ".png", ".jar", ".xlsx", ".class", ".zip"}:
            continue
        try:
            text = path.read_text(encoding="utf-8", errors="ignore")
        except OSError:
            continue
        for label, pattern in SECRET_PATTERNS:
            if pattern.search(text):
                findings.append(f"{label} detected in {path}")
    return findings


def main() -> int:
    target = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else pathlib.Path(".")
    findings = scan_path(target)
    if findings:
        for item in findings:
            print(f"[BLOCK] {item}", file=sys.stderr)
        return 1
    print("[OK] No hardcoded API keys or secrets detected.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
