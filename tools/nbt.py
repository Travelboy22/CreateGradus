"""Tiny NBT reader/writer for ponder structures (gzipped, big-endian, unnamed-ish root)."""
import gzip
import struct

END, BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTE_ARRAY, STRING, LIST, COMPOUND, INT_ARRAY, LONG_ARRAY = range(13)


class Tag:
    """A typed value, for where the type can't be guessed from Python (bytes, shorts, longs...)."""

    def __init__(self, type_, value, elem=None):
        self.type, self.value, self.elem = type_, value, elem

    def __repr__(self):
        return f"Tag({self.type},{self.value!r})"


def _guess(v):
    if isinstance(v, Tag):
        return v.type
    if isinstance(v, bool):
        return BYTE
    if isinstance(v, int):
        return INT
    if isinstance(v, float):
        return DOUBLE
    if isinstance(v, str):
        return STRING
    if isinstance(v, dict):
        return COMPOUND
    if isinstance(v, list):
        return LIST
    raise TypeError(v)


def _write(out, t, v):
    if isinstance(v, Tag):
        elem, v = v.elem, v.value
    else:
        elem = None
    if t == BYTE:
        out += struct.pack(">b", int(v))
    elif t == SHORT:
        out += struct.pack(">h", v)
    elif t == INT:
        out += struct.pack(">i", v)
    elif t == LONG:
        out += struct.pack(">q", v)
    elif t == FLOAT:
        out += struct.pack(">f", v)
    elif t == DOUBLE:
        out += struct.pack(">d", v)
    elif t == STRING:
        b = v.encode("utf-8")
        out += struct.pack(">H", len(b)) + b
    elif t == LIST:
        et = elem if elem is not None else (_guess(v[0]) if v else END)
        out += struct.pack(">bi", et, len(v))
        for x in v:
            _write(out, et, x)
    elif t == COMPOUND:
        for k, x in v.items():
            xt = _guess(x)
            out += struct.pack(">b", xt)
            _write(out, STRING, k)
            _write(out, xt, x)
        out += b"\x00"
    elif t == INT_ARRAY:
        out += struct.pack(">i", len(v)) + b"".join(struct.pack(">i", x) for x in v)
    elif t == LONG_ARRAY:
        out += struct.pack(">i", len(v)) + b"".join(struct.pack(">q", x) for x in v)
    elif t == BYTE_ARRAY:
        out += struct.pack(">i", len(v)) + bytes(v)
    else:
        raise ValueError(t)


def write(path, root):
    out = bytearray()
    out += b"\x0a"
    _write(out, STRING, "")
    _write(out, COMPOUND, root)
    with gzip.open(path, "wb") as f:
        f.write(bytes(out))


def read(path):
    with gzip.open(path, "rb") as f:
        data = f.read()
    pos = [0]

    def take(fmt):
        r = struct.unpack_from(fmt, data, pos[0])
        pos[0] += struct.calcsize(fmt)
        return r[0]

    def rd(t):
        if t == BYTE: return take(">b")
        if t == SHORT: return take(">h")
        if t == INT: return take(">i")
        if t == LONG: return take(">q")
        if t == FLOAT: return take(">f")
        if t == DOUBLE: return take(">d")
        if t == STRING:
            n = take(">H"); s = data[pos[0]:pos[0] + n].decode("utf-8"); pos[0] += n; return s
        if t == LIST:
            et = take(">b"); n = take(">i"); return [rd(et) for _ in range(n)]
        if t == COMPOUND:
            d = {}
            while True:
                xt = take(">b")
                if xt == END: return d
                k = rd(STRING); d[k] = rd(xt)
        if t == INT_ARRAY:
            n = take(">i"); return [take(">i") for _ in range(n)]
        if t == LONG_ARRAY:
            n = take(">i"); return [take(">q") for _ in range(n)]
        if t == BYTE_ARRAY:
            n = take(">i"); b = data[pos[0]:pos[0] + n]; pos[0] += n; return list(b)
        raise ValueError(t)

    assert take(">b") == COMPOUND
    rd(STRING)
    return rd(COMPOUND)
