"""K-01: map of the local Gnomes.exe decompilation.

Reads analysis/local-assets/decomp/full/ (never committed) and writes
analysis/local-assets/decomp/map.tsv with one row per function:
address, name, body bytes, callees, globals read or written.
Only addresses and counts leave the decompilation; no pseudocode is copied.
"""
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FULL = os.path.join(ROOT, 'analysis', 'local-assets', 'decomp', 'full')
HEAD = re.compile(r'^// (\S+) @ ([0-9a-f]{8}) body (.*)$')
RANGE = re.compile(r'([0-9a-f]{8}), ([0-9a-f]{8})')
CALL = re.compile(r'\b(?:FUN|func_0x|thunk_FUN)_?([0-9a-f]{8})\s*\(')
GLOBAL = re.compile(r'\b(?:DAT|_DAT|PTR_DAT|PTR)_([0-9a-f]{8})\b')


def parse(path):
    with open(path, encoding='utf-8') as f:
        text = f.read()
    m = HEAD.match(text.split('\n', 1)[0])
    if not m:
        raise ValueError('bad header in ' + path)
    name, entry, body = m.groups()
    size = sum(int(b, 16) - int(a, 16) + 1 for a, b in RANGE.findall(body))
    code = text.split('\n', 1)[1]
    own = int(entry, 16)
    callees = sorted({int(x, 16) for x in CALL.findall(code)} - {own})
    globals_ = sorted({int(x, 16) for x in GLOBAL.findall(code)})
    return {'address': own, 'name': name, 'size': size, 'callees': callees, 'globals': globals_}


def load(full=FULL):
    rows = []
    for f in sorted(os.listdir(full)):
        if f.startswith('0x') and f.endswith('.c'):
            rows.append(parse(os.path.join(full, f)))
    return rows


def write(rows, path):
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        f.write('address\tname\tsize\tcallees\tglobals\n')
        for r in rows:
            f.write('0x%08x\t%s\t%d\t%s\t%s\n' % (
                r['address'], r['name'], r['size'],
                ','.join('0x%08x' % c for c in r['callees']),
                ','.join('0x%08x' % g for g in r['globals'])))


def self_test(rows):
    by = {r['address']: r for r in rows}
    assert len(rows) == 3969, len(rows)
    # Known EXE facts already used by the port (analysis/FORMAT.md):
    assert 0x40def0 in by, 'type 5 update 0x40def0 missing'
    assert 0x4b2438 in by[0x40def0]['globals'], 'type 5 update must read 0x4b2438'
    assert 0x416ac0 in by and 0x416ee0 in by, 'contact/level helpers missing'
    assert all(r['size'] > 0 for r in rows)
    assert sum(r['size'] for r in rows) == 546719, sum(r['size'] for r in rows)
    print('decomp_map self-test passed: %d functions' % len(rows))


if __name__ == '__main__':
    if not os.path.isdir(FULL):
        print('decompilation not present, skipping (%s)' % FULL)
        sys.exit(0)
    rows = load()
    self_test(rows)
    write(rows, os.path.join(os.path.dirname(FULL), 'map.tsv'))
