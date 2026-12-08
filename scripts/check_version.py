#!/usr/bin/env python3
"""بررسی هم‌نسخه بودن: gradle.properties، docs/Manual.html، CHANGELOG.md، docs/PROJECT_STATE.md
(و در صورت دادن --tag، نام tag). اگر ناهماهنگی باشد با کد ۱ خارج می‌شود تا بیلد قرمز شود."""
import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent


def read(rel):
    p = ROOT / rel
    if not p.exists():
        return None
    return p.read_text(encoding="utf-8")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--tag", default="")
    args = ap.parse_args()
    errors = []

    props = read("gradle.properties") or ""
    mn = re.search(r"^APP_VERSION_NAME=(\S+)\s*$", props, re.M)
    mc = re.search(r"^APP_VERSION_CODE=(\d+)\s*$", props, re.M)
    if not mn or not mc:
        print("خطا: APP_VERSION_NAME یا APP_VERSION_CODE در gradle.properties نیست.")
        return 1
    name, code = mn.group(1), int(mc.group(1))

    m = re.fullmatch(r"(\d+)\.(\d+)\.(\d+)", name)
    if not m:
        errors.append(f"APP_VERSION_NAME باید MAJOR.MINOR.PATCH باشد، ولی «{name}» است.")
    else:
        want = int(m.group(1)) * 10000 + int(m.group(2)) * 100 + int(m.group(3))
        if code != want:
            errors.append(f"APP_VERSION_CODE باید {want} باشد، ولی {code} است.")

    manual = read("docs/Manual.html")
    if manual is None:
        errors.append("docs/Manual.html پیدا نشد.")
    else:
        mm = re.search(r'<meta name="app-version" content="([^"]+)"', manual)
        if not mm or mm.group(1) != name:
            errors.append(f"نسخه‌ی meta در docs/Manual.html «{mm.group(1) if mm else 'نیست'}» است، باید {name} باشد.")
        ms = re.search(r"نسخه‌ی پروژه (\d+\.\d+\.\d+)", manual)
        if not ms or ms.group(1) != name:
            errors.append(f"نسخه‌ی پایین سایدبار راهنما «{ms.group(1) if ms else 'نیست'}» است، باید {name} باشد.")

    ch = read("CHANGELOG.md")
    if ch is None:
        errors.append("CHANGELOG.md پیدا نشد.")
    else:
        mh = re.search(r"^## \[(\d+\.\d+\.\d+)\]", ch, re.M)
        if not mh or mh.group(1) != name:
            errors.append(f"اولین نسخه‌ی CHANGELOG.md «{mh.group(1) if mh else 'نیست'}» است، باید {name} باشد.")

    st = read("docs/PROJECT_STATE.md")
    if st is None:
        errors.append("docs/PROJECT_STATE.md پیدا نشد.")
    else:
        mv = re.search(r"^version:\s*(\S+)\s*$", st, re.M)
        if not mv or mv.group(1) != name:
            errors.append(f"version در PROJECT_STATE.md «{mv.group(1) if mv else 'نیست'}» است، باید {name} باشد.")


    # پلاگین تکراری در اسکریپت‌های Gradle (خطای «already requested» را همین‌جا و در چند ثانیه می‌گیریم)
    for rel in ("build.gradle.kts", "app/build.gradle.kts"):
        txt = read(rel)
        if txt is None:
            continue
        seen = {}
        for no, line in enumerate(txt.splitlines(), 1):
            m2 = re.match(r"\s*alias\(([^)]+)\)", line)
            if m2:
                key = m2.group(1).strip()
                if key in seen:
                    errors.append(f"{rel}: پلاگین {key} در خط {seen[key]} و {no} دو بار آمده است.")
                else:
                    seen[key] = no


    # تعریف تکراری class/object/interface در یک پکیج (خطای Redeclaration را همین‌جا می‌گیریم)
    decls = {}
    pat = re.compile(r"^(?:(?:public|internal|data|enum|sealed|abstract|open|annotation)\s+)*(?:class|interface|object)\s+([A-Za-z_][A-Za-z0-9_]*)", re.M)
    for kt in sorted((ROOT / "app" / "src").rglob("*.kt")):
        text = kt.read_text(encoding="utf-8")
        mp = re.search(r"^package\s+(\S+)", text, re.M)
        pkg = mp.group(1) if mp else ""
        scope = "test" if "/test/" in kt.as_posix() else "main"
        for md in pat.finditer(text):
            key = (scope, pkg, md.group(1))
            if key in decls:
                errors.append(f"{md.group(1)} در دو فایل تعریف شده: {decls[key]} و {kt.relative_to(ROOT).as_posix()}")
            else:
                decls[key] = kt.relative_to(ROOT).as_posix()

    if args.tag:
        if args.tag != f"v{name}":
            errors.append(f"tag «{args.tag}» با نسخه‌ی پروژه (v{name}) یکی نیست.")

    if errors:
        print("ناهماهنگی نسخه:")
        for e in errors:
            print(" -", e)
        print("راه‌حل: همه‌ی این‌ها را با نسخه‌ی gradle.properties یکی کن (بخش «به‌روزرسانی» در راهنما).")
        return 1
    print(f"همه‌چیز هم‌نسخه است: {name} (versionCode {code})")
    return 0


if __name__ == "__main__":
    sys.exit(main())
