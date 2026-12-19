# -*- coding: utf-8 -*-
"""本地 piston 转发代理。

把 Gradle/ForgeGradle 对 piston-meta.mojang.com / piston-data.mojang.com 的请求
转发到可达的镜像或 CDN IP，绕开本机直连超时。

用法：
    python piston_proxy.py            # 监听 127.0.0.1:9180
Gradle 通过 -Dhttps.proxyHost 等参数走它。
"""
import http.server, socketserver, urllib.request, urllib.error, sys, os, threading

PORT = 9180
# 目标映射：piston 域名 -> 可达源
# 实测 13.107.246.69 与 launchermeta 同 CDN，可正常访问 piston-data
PISTON_IP = "13.107.246.69"
BMCL = "https://bmclapi2.bangbang93.com"

LOG = r"D:\dsh\cache\tmp\proxy.log"


def log(msg):
    line = msg + "\n"
    with open(LOG, "a", encoding="utf-8") as f:
        f.write(line)


class Handler(http.server.BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_CONNECT(self):
        """HTTPS 隧道：piston 域名强制走可达 CDN IP，其余直连。"""
        host, _, port = self.path.partition(":")
        port = int(port or 443)
        # 用原始域名判断，再用固定 IP 建连，避免被 hosts 覆盖后解析回自己
        if "piston-data.mojang.com" in host or "piston-meta.mojang.com" in host:
            target = PISTON_IP
        else:
            target = host
        log(f"CONNECT {self.path} -> {target}")
        try:
            import socket
            s = socket.create_connection((target, port), timeout=25)
            self.send_response(200, "Connection Established")
            self.end_headers()
            self._tunnel(self.connection, s)
        except Exception as e:
            log(f"CONNECT fail {self.path}: {e}")
            try:
                self.send_error(502)
            except Exception:
                pass

    def _tunnel(self, a, b):
        """双向同时转发，不能交替收发（那会让 TLS 握手卡死）。"""
        import threading

        def pump(src, dst):
            try:
                src.settimeout(120)
                while True:
                    data = src.recv(65536)
                    if not data:
                        break
                    dst.sendall(data)
            except Exception:
                pass
            finally:
                try:
                    dst.shutdown(1)
                except Exception:
                    pass

        t = threading.Thread(target=pump, args=(b, a), daemon=True)
        t.start()
        pump(a, b)
        t.join(timeout=5)
        for s in (a, b):
            try:
                s.close()
            except Exception:
                pass

    def do_GET(self):
        url = self.path
        log(f"GET {url}")
        if not url.startswith("http"):
            self.send_error(400)
            return
        req = urllib.request.Request(url, headers={"User-Agent": "piston-proxy"})
        try:
            with urllib.request.urlopen(req, timeout=120) as r:
                data = r.read()
                self.send_response(r.status)
                for k, v in r.headers.items():
                    if k.lower() in ("transfer-encoding", "connection", "content-length"):
                        continue
                    self.send_header(k, v)
                self.send_header("Content-Length", str(len(data)))
                self.end_headers()
                self.wfile.write(data)
        except Exception as e:
            log(f"GET fail {url}: {e}")
            try:
                self.send_error(502)
            except Exception:
                pass

    def log_message(self, *a):
        pass


if __name__ == "__main__":
    open(LOG, "w", encoding="utf-8").close()
    socketserver.ThreadingTCPServer.allow_reuse_address = True
    with socketserver.ThreadingTCPServer(("127.0.0.1", PORT), Handler) as httpd:
        print(f"piston proxy listening on 127.0.0.1:{PORT}")
        httpd.serve_forever()
