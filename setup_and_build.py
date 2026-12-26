#!/usr/bin/env python3
import os
import re
import secrets
import subprocess
import sys
from getpass import getpass
from pathlib import Path

ROOT = Path(__file__).resolve().parent
WORKER = ROOT / "worker"


def run(args, **kwargs):
    print("$", " ".join(args))
    return subprocess.run(args, cwd=WORKER, text=True, **kwargs)


def main():
    if not (WORKER / "wrangler.toml").exists():
        sys.exit("worker/wrangler.toml পাওয়া যায়নি।")

    api_key = os.environ.get("GEMINI_API_KEY", "").strip()
    if not api_key:
        api_key = getpass("Gemini API key: ").strip()
    if not api_key:
        sys.exit("Gemini API key দরকার।")

    app_token = os.environ.get("APP_TOKEN", "").strip()
    if not app_token:
        app_token = secrets.token_hex(32)

    who = run(["npx", "wrangler", "whoami"], capture_output=True)
    if who.returncode != 0:
        print("Cloudflare-এ লগইন করা হচ্ছে…")
        if run(["npx", "wrangler", "login"]).returncode != 0:
            sys.exit("Cloudflare লগইন ব্যর্থ হয়েছে।")

    for name, value in (
        ("GEMINI_API_KEY", api_key),
        ("APP_TOKEN", app_token),
    ):
        result = run(
            ["npx", "wrangler", "secret", "put", name],
            input=value + "\n",
            capture_output=True,
        )
        if result.returncode != 0:
            print(result.stdout)
            print(result.stderr)
            sys.exit(f"{name} সেট করা যায়নি।")

    deploy = run(["npx", "wrangler", "deploy"], capture_output=True)
    output = deploy.stdout + "\n" + deploy.stderr
    if deploy.returncode != 0:
        print(output)
        sys.exit("Worker ডিপ্লয় ব্যর্থ হয়েছে।")

    urls = re.findall(r"https://[A-Za-z0-9.-]+\.workers\.dev", output)
    if not urls:
        sys.exit("ডিপ্লয় আউটপুটে Worker URL পাওয়া যায়নি।")

    proxy_url = urls[-1].rstrip("/")
    print(f"\nWorker URL: {proxy_url}")
    print("App token তৈরি হয়েছে এবং APK-তে বসবে।")

    gradlew = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
    build = subprocess.run(
        [
            str(gradlew),
            "assembleRelease",
            f"-PPROXY_URL={proxy_url}",
            f"-PPROXY_TOKEN={app_token}",
        ],
        cwd=ROOT,
    )

    apk = ROOT / "app/build/outputs/apk/release/app-release.apk"
    if build.returncode == 0 and apk.exists():
        print(f"\nAPK তৈরি হয়েছে: {apk}")
        print("এটি ইনস্টল করলে শুধু মাইক পারমিশন দিলেই চলবে।")
    else:
        sys.exit("APK বিল্ড ব্যর্থ হয়েছে।")


if __name__ == "__main__":
    main()
