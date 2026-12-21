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
    ranges = [(int(a, 16), int(b, 16)) for a, b in RANGE.findall(body)]
    return {'address': own, 'name': name, 'size': size, 'ranges': ranges, 'callees': callees, 'globals': globals_}


def load(full=FULL):
    rows = []
    for f in sorted(os.listdir(full)):
        if f.startswith('0x') and f.endswith('.c'):
            rows.append(parse(os.path.join(full, f)))
    return rows


def write(rows, path):
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        f.write('address\tname\tregion\tsize\tcallees\tglobals\n')
        for r in rows:
            f.write('0x%08x\t%s\t%s\t%d\t%s\t%s\n' % (
                r['address'], r['name'], r.get('region', ''), r['size'],
                ','.join('0x%08x' % c for c in r['callees']),
                ','.join('0x%08x' % g for g in r['globals'])))


LIBRARY_START = 0x441190  # operator_new: first Function ID library match, MSVC links game objects first


def classify(rows):
    """K-03: game / game-init / library, from link order and global usage.

    Below LIBRARY_START is game code. Above it is CRT, C++ library and hand
    written library assembly; none of it touches globals that only game code
    uses, except static initializers near the end of .text, which are the
    compiler-generated constructors of game globals (game-init).
    """
    game_globals = {g for r in rows if r['address'] < LIBRARY_START for g in r['globals']}
    lib_globals = {g for r in rows if LIBRARY_START <= r['address'] < 0x480000 for g in r['globals']}
    only_game = game_globals - lib_globals
    for r in rows:
        if r['address'] < LIBRARY_START:
            r['region'] = 'game'
        elif set(r['globals']) & only_game:
            r['region'] = 'game-init'
        else:
            r['region'] = 'library'
    return only_game


def test_classify(rows, only_game):
    by = {r['address']: r for r in rows}
    for a in (0x40def0, 0x416ac0, 0x416ee0, 0x409cc0):
        assert by[a]['region'] == 'game', hex(a)
    assert by[0x44dbf0]['region'] == 'library', 'PE entry point is CRT'
    init = [r['address'] for r in rows if r['region'] == 'game-init']
    assert init and min(init) >= 0x480000, 'game globals touched inside CRT range'
    counts = {k: sum(1 for r in rows if r['region'] == k) for k in ('game', 'game-init', 'library')}
    print('classify self-test passed: %s' % counts)


def callgraph(rows):
    """K-02: callers and callees per function, restricted to decompiled functions."""
    known = {r['address'] for r in rows}
    callers = {a: set() for a in known}
    for r in rows:
        for c in r['callees']:
            if c in known:
                callers[c].add(r['address'])
    return callers


def write_callgraph(rows, callers, path):
    known = {r['address'] for r in rows}
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        f.write('address\tcallers\tcallees\n')
        for r in rows:
            f.write('0x%08x\t%s\t%s\n' % (
                r['address'],
                ','.join('0x%08x' % c for c in sorted(callers[r['address']])),
                ','.join('0x%08x' % c for c in r['callees'] if c in known)))


def test_callgraph(rows, callers):
    # Contact helper 0x416ac0 and level helper 0x416ee0 are called by actor updates.
    assert callers[0x416ac0], 'contact helper has no callers'
    assert callers[0x416ee0], 'level helper has no callers'
    edges = sum(len(v) for v in callers.values())
    roots = sum(1 for v in callers.values() if not v)
    assert edges > 4000, edges
    # Actor updates are dispatched through the method table 0x49eab8, not by direct calls.
    assert not callers[0x40def0], 'type 5 update should only be reached through the method table'
    print('callgraph self-test passed: %d edges, %d functions without direct callers' % (edges, roots))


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
    test_classify(rows, classify(rows))
    write(rows, os.path.join(os.path.dirname(FULL), 'map.tsv'))
    callers = callgraph(rows)
    test_callgraph(rows, callers)
    write_callgraph(rows, callers, os.path.join(os.path.dirname(FULL), 'callgraph.tsv'))
