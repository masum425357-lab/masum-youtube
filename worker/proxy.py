import datetime
import json
import os
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib import error, parse, request

GEMINI_API_KEY = os.environ.get("GEMINI_API_KEY", "").strip()
APP_TOKEN = os.environ.get("APP_TOKEN", "").strip()
PORT = int(os.environ.get("PORT", "8080"))

GEMINI_MODEL = os.environ.get("GEMINI_MODEL", "gemini-2.5-flash")
GEMINI_URL = (
    "https://generativelanguage.googleapis.com/v1beta/models/"
    + GEMINI_MODEL
    + ":generateContent"
)
TOKEN_URL = "https://generativelanguage.googleapis.com/v1beta/auth_tokens"


def _post_json(url, body, headers):
    data = json.dumps(body).encode("utf-8")
    req = request.Request(url, data=data, method="POST", headers=headers)
    try:
        with request.urlopen(req, timeout=60) as resp:
            return resp.status, resp.read().decode("utf-8")
    except error.HTTPError as exc:
        return exc.code, exc.read().decode("utf-8")


def gemini_generate(prompt):
    if not GEMINI_API_KEY:
        raise RuntimeError("GEMINI_API_KEY is not configured")
    url = GEMINI_URL + "?" + parse.urlencode({"key": GEMINI_API_KEY})
    status, raw = _post_json(
        url,
        {"contents": [{"parts": [{"text": prompt}]}]},
        {"Content-Type": "application/json; charset=UTF-8"},
    )
    if status < 200 or status >= 300:
        try:
            message = json.loads(raw).get("error", {}).get("message")
        except Exception:
            message = None
        raise RuntimeError(message or "Gemini HTTP %s" % status)
    data = json.loads(raw) if raw else {}
    candidates = data.get("candidates") or []
    parts = candidates[0].get("content", {}).get("parts", []) if candidates else []
    reply = "".join(part.get("text", "") for part in parts).strip()
    return reply or "Gemini থেকে কোনো উত্তর পাওয়া যায়নি।"


def create_live_token():
    if not GEMINI_API_KEY:
        raise RuntimeError("GEMINI_API_KEY is not configured")
    expire = (datetime.datetime.utcnow() + datetime.timedelta(minutes=30))
    expire_str = expire.strftime("%Y-%m-%dT%H:%M:%SZ")
    status, raw = _post_json(
        TOKEN_URL,
        {"uses": 1, "expireTime": expire_str},
        {"Content-Type": "application/json", "x-goog-api-key": GEMINI_API_KEY},
    )
    if status < 200 or status >= 300:
        try:
            message = json.loads(raw).get("error", {}).get("message")
        except Exception:
            message = None
        raise RuntimeError(message or "Token HTTP %s" % status)
    data = json.loads(raw) if raw else {}
    name = data.get("name")
    if not name:
        raise RuntimeError("Ephemeral token was not returned")
    return name


class Handler(BaseHTTPRequestHandler):
    def _send(self, payload, status=200):
        body = json.dumps(payload).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=UTF-8")
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header("Access-Control-Allow-Headers", "Content-Type, X-App-Token")
        self.send_header("Access-Control-Allow-Methods", "POST, OPTIONS")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def _authorized(self):
        if not APP_TOKEN:
            return False
        return self.headers.get("X-App-Token") == APP_TOKEN

    def do_OPTIONS(self):
        self._send({"ok": True})

    def do_POST(self):
        if not self._authorized():
            self._send({"error": "Unauthorized"}, 401)
            return
        path = parse.urlparse(self.path).path
        if path.endswith("/token"):
            try:
                self._send({"token": create_live_token()})
            except Exception as exc:
                self._send({"error": str(exc)}, 500)
            return
        try:
            length = int(self.headers.get("Content-Length", "0"))
            body = self.rfile.read(length) if length else b"{}"
            prompt = str(json.loads(body or b"{}").get("prompt", "")).strip()
        except Exception:
            self._send({"error": "Invalid JSON body"}, 400)
            return
        if not prompt:
            self._send({"error": "Prompt is required"}, 400)
            return
        try:
            self._send({"reply": gemini_generate(prompt)})
        except Exception as exc:
            self._send({"error": str(exc)}, 502)

    def log_message(self, fmt, *args):
        pass


if __name__ == "__main__":
    if not GEMINI_API_KEY:
        print("WARNING: GEMINI_API_KEY is not set. Requests will fail until you set it.")
    server = ThreadingHTTPServer(("0.0.0.0", PORT), Handler)
    print("Masum Voice proxy listening on http://0.0.0.0:%d" % PORT)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        server.shutdown()
