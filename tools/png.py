"""外部ライブラリなしで RGBA の PNG を読み書きする最小限のモジュール。"""

import struct
import zlib


def _chunk(kind: bytes, data: bytes) -> bytes:
    return (struct.pack(">I", len(data)) + kind + data
            + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF))


def encode_rgba(width: int, height: int, rows) -> bytes:
    """rows: height 行 × width 個の (r, g, b, a) タプル。"""
    raw = bytearray()
    for row in rows:
        raw.append(0)  # フィルタなし
        for r, g, b, a in row:
            raw += bytes((r, g, b, a))
    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    return (b"\x89PNG\r\n\x1a\n" + _chunk(b"IHDR", ihdr)
            + _chunk(b"IDAT", zlib.compress(bytes(raw), 9)) + _chunk(b"IEND", b""))


def write_rgba(path, width, height, rows) -> None:
    with open(path, "wb") as f:
        f.write(encode_rgba(width, height, rows))
