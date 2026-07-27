#!/usr/bin/env python3
import base64
import hashlib
import hmac
import json
import sys
import time

DEFAULT_SECRET_B64 = "c29tZS12ZXJ5LXNlY3VyZS1zZWNyZXQta2V5LWZvci1qd3Qtc2lnbmluZy1wdXJwb3Nlcy0yMDI0LW9yZGVyLXBsYXRmb3Jt"


def b64url(data: bytes) -> str:
    return base64.urlsafe_b64encode(data).rstrip(b"=").decode()


def generate_token(scopes: str, secret_b64: str, ttl_seconds: int) -> str:
    secret = base64.b64decode(secret_b64)
    now = int(time.time())

    header = {"alg": "HS256", "typ": "JWT"}
    payload = {
        "sub": "manual-test-client",
        "scope": scopes,
        "iat": now,
        "exp": now + ttl_seconds,
    }

    signing_input = f"{b64url(json.dumps(header).encode())}.{b64url(json.dumps(payload).encode())}"
    signature = hmac.new(secret, signing_input.encode(), hashlib.sha256).digest()
    return f"{signing_input}.{b64url(signature)}"


if __name__ == "__main__":
    scopes = sys.argv[1] if len(sys.argv) > 1 else "orders:write"
    secret = sys.argv[2] if len(sys.argv) > 2 else DEFAULT_SECRET_B64
    print(generate_token(scopes, secret, ttl_seconds=3600))
