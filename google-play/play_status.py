#!/usr/bin/env python3
"""حالة التطبيق في Google Play كما يراها المتجر (Android Publisher API v3): إصدارات كل مسار وأرقامها وحالتها.
للقراءة فقط: يفتح تعديلاً (edit) ويقرأ المسارات ثم يحذفه دون تثبيت. لا يطبع أي سر.

    pip install google-auth requests
    PLAY_SERVICE_ACCOUNT_JSON='<json>' python3 google-play/play_status.py com.mizan.almuslim
"""
import json
import os
import sys

import requests
from google.auth.transport.requests import Request
from google.oauth2 import service_account

API = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/{pkg}"


def session():
    info = json.loads(os.environ["PLAY_SERVICE_ACCOUNT_JSON"])
    creds = service_account.Credentials.from_service_account_info(info, scopes=["https://www.googleapis.com/auth/androidpublisher"])
    creds.refresh(Request())
    s = requests.Session()
    s.headers["Authorization"] = f"Bearer {creds.token}"
    return s


def main():
    base = API.format(pkg=sys.argv[1])
    s = session()
    r = s.post(f"{base}/edits", json={})
    if r.status_code != 200:
        sys.exit(f"edit: HTTP {r.status_code}: {r.text[:600]}")
    edit = r.json()["id"]
    try:
        r = s.get(f"{base}/edits/{edit}/tracks")
        print(f"tracks: HTTP {r.status_code}")
        for t in r.json().get("tracks", []):
            for rel in t.get("releases", []):
                print(f"  {t['track']}: {rel.get('name')} codes={rel.get('versionCodes')} status={rel.get('status')} fraction={rel.get('userFraction')}")
        r = s.get(f"{base}/edits/{edit}/bundles")
        codes = [b["versionCode"] for b in r.json().get("bundles", [])]
        print(f"bundles: {codes[-12:]}")
    finally:
        s.delete(f"{base}/edits/{edit}")


if __name__ == "__main__":
    main()
