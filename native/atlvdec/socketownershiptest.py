#!/usr/bin/env python3
"""Check that duplicate helpers cannot steal an existing app's Unix sockets.
Uses the actual atlvdec helper with the upstream Linux stub build, no media.
"""
import os
import socket
import subprocess
import tempfile
import time
from sftest import build

def wait_socket(path, process):
    for _ in range(100):
        if process.poll() is not None:
            raise RuntimeError("helper exited before listening")
        if os.path.exists(path) and os.path.exists(path + ".a"):
            return
        time.sleep(0.03)
    raise RuntimeError("helper did not create both sockets")

def stop(p):
    if p.poll() is None:
        p.terminate()
        try:
            p.wait(6)
        except subprocess.TimeoutExpired:
            p.kill()
            p.wait()

def main():
    with tempfile.TemporaryDirectory(prefix="atl-owner-") as tmp:
        exe = tmp + "/atlvdec"
        build(exe)
        path = tmp + "/v"
        env = dict(os.environ, APPID="test.atl.socketownership", ATLVDEC_SDL="0", ATLVDEC_NOSS="1")
        with open(tmp + "/helper.log", "w") as log:
            def start():
                return subprocess.Popen([exe, path], env=env, stderr=log,
                                        stdout=subprocess.DEVNULL)
            first = start()
            second = None
            checks = []
            try:
                wait_socket(path, first)
                time.sleep(0.15)
                before = tuple(os.stat(p).st_ino for p in (path, path + ".a"))
                second = start()
                time.sleep(0.5)
                checks.append(("duplicate refused", second.poll() is not None and second.returncode != 0))
                checks.append(("original sockets preserved", all(os.path.exists(p) for p in (path,path+".a")) and tuple(os.stat(p).st_ino for p in (path,path+".a")) == before))
                stop(second)
                checks.append(("first alive after duplicate exit", first.poll() is None))
                for suffix in ("", ".a"):
                    with socket.socket(socket.AF_UNIX) as s:
                        try:
                            s.connect(path+suffix)
                            connected = True
                        except OSError:
                            connected = False
                        checks.append(("original reachable" + suffix, connected))
            finally:
                if second: stop(second)
                stop(first)
            # Killed owner leaves stale sockets; a fresh helper must recover them.
            stale = start()
            wait_socket(path, stale)
            stale.kill()
            stale.wait()
            recovered = start()
            try:
                wait_socket(path, recovered)
                time.sleep(0.15)
                checks.append(("restart after killed owner", recovered.poll() is None))
                for suffix in ("", ".a"):
                    with socket.socket(socket.AF_UNIX) as s:
                        try:
                            s.connect(path+suffix)
                            connected = True
                        except OSError:
                            connected = False
                        checks.append(("recovered reachable" + suffix, connected))
            finally:
                stop(recovered)
            for name, result in checks:
                print(("PASS" if result else "FAIL"), name)
            print(f"{sum(ok for _,ok in checks)}/{len(checks)} checks passed")
            return 0 if all(ok for _,ok in checks) else 1

if __name__ == "__main__":
    raise SystemExit(main())
