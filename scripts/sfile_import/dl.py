#!/usr/bin/env python3
"""Download every file from an sfile.co profile, verified against the page SHA-256.

The site gates the CDN link on a per-file session cookie (_i<id>/_v<id>):
each worker keeps its own cookie jar and walks file page -> wait page -> CDN.

Input:  files.json (from scrape.py)
Output: zips/<short>.zip   verified archives
        meta/<short>.json  metadata per file (sha256, entry names, ...)
        state.json         progress
"""
import concurrent.futures as fut
import hashlib
import html
import http.cookiejar
import json
import os
import re
import sys
import threading
import time
import urllib.request
import zipfile

UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/139.0 Safari/537.36"
HERE = os.path.dirname(os.path.abspath(__file__))
ZIPS = os.path.join(HERE, "zips")
META = os.path.join(HERE, "meta")

DW = re.compile(r'data-dw-url="([^"]+)"')
CDN = re.compile(r'https:\\/\\/download\d+\.sfile\.co\\/downloadfile\\/[^"]+')
SHA = re.compile(r'"sha256":"([0-9a-f]{64})"')
NFILES = re.compile(r'Isi arsip:\s*(\d+) file')

lock = threading.Lock()
state: dict = {}


class Session:
    def __init__(self) -> None:
        self.jar = http.cookiejar.CookieJar()
        self.op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.jar))

    def get(self, url: str, referer: str | None = None) -> str:
        hdrs = {"User-Agent": UA}
        if referer:
            hdrs["Referer"] = referer
        with self.op.open(urllib.request.Request(url, headers=hdrs), timeout=180) as r:
            return r.read().decode("utf-8", "replace")


def one(short: str) -> None:
    zp = os.path.join(ZIPS, short + ".zip")
    mp = os.path.join(META, short + ".json")
    if os.path.exists(mp) and os.path.exists(zp):
        with lock:
            state[short] = "cached"
        return
    s = Session()
    last = ""
    for attempt in range(4):
        try:
            page = s.get(f"https://sfile.co/{short}")
            sha = SHA.search(page)
            m = DW.search(page)
            if not sha or not m:
                raise RuntimeError("page missing sha/dw-url")
            want = sha.group(1)
            wait = s.get(html.unescape(m.group(1)), referer=f"https://sfile.co/{short}")
            c = CDN.search(wait)
            if not c:
                last = "wait page: " + ("expired" if "Expired" in wait else "no cdn url")
                time.sleep(2 * (attempt + 1))
                continue
            cdn = c.group(0).replace("\\/", "/")
            req = urllib.request.Request(cdn, headers={"User-Agent": UA, "Referer": f"https://sfile.co/{short}"})
            with urllib.request.urlopen(req, timeout=300) as r:
                data = r.read()
            got = hashlib.sha256(data).hexdigest()
            if got != want:
                raise RuntimeError(f"sha mismatch {got[:12]} != {want[:12]}")
            with open(zp, "wb") as f:
                f.write(data)
            with zipfile.ZipFile(zp) as z:
                names = [i.filename for i in z.infolist() if not i.is_dir()]
                if not names:
                    raise RuntimeError("empty archive")
                big = max((i for i in z.infolist() if not i.is_dir()), key=lambda i: i.file_size)
                z.read(big)
            meta = {
                "short": short,
                "sha256": want,
                "size": len(data),
                "entries": len(names),
                "files_page": int(NFILES.search(page).group(1)) if NFILES.search(page) else None,
                "sample": names[:400],
            }
            json.dump(meta, open(mp + ".tmp", "w"))
            os.replace(mp + ".tmp", mp)
            with lock:
                state[short] = "done"
            return
        except Exception as e:  # noqa: BLE001 - retry then record
            last = f"{type(e).__name__}: {e}"
            time.sleep(2 * (attempt + 1))
    raise RuntimeError(last or "failed")


def save_state(sp: str) -> None:
    """State is a progress cache; a failed write must never kill the download run."""
    try:
        tmp = sp + ".tmp"
        with open(tmp, "w") as f:
            json.dump(state, f)
        os.replace(tmp, sp)
    except OSError as e:
        print("state write failed:", e, flush=True)


def main() -> int:
    global state
    os.makedirs(ZIPS, exist_ok=True)
    os.makedirs(META, exist_ok=True)
    files = json.load(open(os.path.join(HERE, "files.json")))
    shorts = [f["short"] for f in files]
    sp = os.path.join(HERE, "state.json")
    state = json.load(open(sp)) if os.path.exists(sp) else {}
    todo = [s for s in shorts if state.get(s) not in ("done", "cached")]
    print(f"{len(shorts)} files, {len(todo)} to fetch", flush=True)
    workers = int(sys.argv[1]) if len(sys.argv) > 1 else 5
    t0 = time.time()
    done = 0
    with fut.ThreadPoolExecutor(workers) as ex:
        futs = {ex.submit(one, s): s for s in todo}
        for f in fut.as_completed(futs):
            s = futs[f]
            try:
                f.result()
            except Exception as e:  # noqa: BLE001
                state[s] = f"error:{e}"
            done += 1
            if done % 10 == 0 or done == len(todo):
                rate = done / max(time.time() - t0, 0.1)
                print(f"{done}/{len(todo)}  {rate:.2f}/s  last={str(state.get(s))[:90]}", flush=True)
                save_state(sp)
    save_state(sp)
    ok = sum(1 for v in state.values() if v in ("done", "cached"))
    errs = {k: v for k, v in state.items() if str(v).startswith("error")}
    print(f"ok={ok} err={len(errs)}", flush=True)
    for k, v in list(errs.items())[:10]:
        print(k, v, flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
