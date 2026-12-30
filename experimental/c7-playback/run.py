# SPDX-License-Identifier: GPL-3.0-only
"""Compile the portable C7 code and run each check without a TV or Android SDK."""
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory

root = Path(__file__).resolve().parent
with TemporaryDirectory() as out:
    sources = sorted(root.glob("*.java"))
    run(["javac", "--release", "8", "-d", out, *sources], check=True)
    for check in sorted(root.glob("*Test.java")):
        run(["java", "-ea", "-cp", out, "org.webosatl.c7." + check.stem], check=True)
