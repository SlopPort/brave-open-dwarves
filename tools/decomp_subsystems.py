"""K-04: assign game functions of the local decompilation to subsystems.

Seeds come from evidence inside each function (imported API it calls, string
literals it uses, the actor method table at 0x49eab8 in the EXE). Labels then
spread down the call graph: a function inherits a subsystem only when every
labelled caller agrees. Everything else stays 'unknown'.
Writes analysis/local-assets/decomp/subsystems.tsv (never committed).
"""
import os
import re
import struct
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import decomp_map  # noqa: E402

ROOT = decomp_map.ROOT
EXE = os.path.join(ROOT, 'Gnomes.exe')
ACTOR_TABLE = 0x49eab8   # 6 method pointers per actor type (FORMAT.md)
ACTOR_TYPES = 12   # rows 1..12; row 13 onwards is a different table (EXE dump)

API = {
    'platform': ('CreateWindowExA', 'RegisterClassExA', 'GetMessageA', 'PeekMessageA', 'DefWindowProcA',
                 'RegOpenKeyA', 'RegQueryValueExA', 'RegSetValueExA', 'RegCreateKeyA', 'MessageBoxA',
                 'CreateMutexA', 'SetThreadExecutionState', 'PostQuitMessage', 'DispatchMessageA'),
    'render': ('DirectDrawCreateEx', 'BitBlt', 'BeginPaint'),
    'input': ('DirectInputCreateEx',),
    'files': ('CreateFileA', 'ReadFile', 'WriteFile', 'SetFilePointer', 'GetFileSize', 'DeleteFileA'),
}
STRINGS = [
    ('render', re.compile(r'DX|[Ss]urface|\.pcx|font_|Sprite|screen%')),
    ('input', re.compile(r'Keyboard|Joystick|Mouse')),
    ('sound', re.compile(r'\.it\b|music\\|sound|\.wav|Sample')),
    ('actors', re.compile(r'^(Walk|Cast|Fall|Attack)(Left|Right)$|^Dead$|Creatures\\')),
    ('ui', re.compile(r'menu\\|Push FIRE|HappyEnd|_bubble|Boss_Panel|Boss_Life|Money|Head[12]')),
    ('files', re.compile(r'config|Can.t load file')),
]
CALL_RE = re.compile(r'\b([A-Za-z_]\w+)\s*\(')
STR_RE = re.compile(r'"([^"\n]{2,80})"')


def actor_methods():
    b = open(EXE, 'rb').read()
    pe = struct.unpack_from('<I', b, 0x3c)[0]
    nsec = struct.unpack_from('<H', b, pe + 6)[0]
    opt = struct.unpack_from('<H', b, pe + 20)[0]
    for i in range(nsec):
        o = pe + 24 + opt + i * 40
        va, raw_size, raw = struct.unpack_from('<III', b, o + 12)
        va += 0x400000
        if va <= ACTOR_TABLE < va + raw_size:
            off = raw + ACTOR_TABLE - va
            return list(struct.unpack_from('<%dI' % (ACTOR_TYPES * 6), b, off))
    raise ValueError('actor table not in any section')


def seed(rows):
    imports = set()
    with open(os.path.join(decomp_map.FULL, 'index.tsv'), encoding='utf-8') as f:
        for line in f:
            p = line.rstrip('\n').split('\t')
            if len(p) > 2 and p[1] == 'external':
                imports.add(p[2].split('::')[-1])
    methods = set(actor_methods())
    labels = {}
    for r in rows:
        if r['region'] != 'game':
            continue
        with open(os.path.join(decomp_map.FULL, '0x%08x.c' % r['address']), encoding='utf-8') as f:
            text = f.read()
        votes = set()
        if r['address'] in methods:
            votes.add('actors')
        called = {m for m in CALL_RE.findall(text) if m in imports}
        for sub, names in API.items():
            if called & set(names):
                votes.add(sub)
        for s in STR_RE.findall(text):
            for sub, rx in STRINGS:
                if rx.search(s):
                    votes.add(sub)
        if len(votes) == 1:
            labels[r['address']] = (votes.pop(), 'seed')
        elif votes:
            labels[r['address']] = ('mixed:' + '+'.join(sorted(votes)), 'seed')
    return labels, methods


def propagate(rows, labels, callers):
    game = {r['address'] for r in rows if r['region'] == 'game'}
    changed = True
    while changed:
        changed = False
        for a in sorted(game):
            if a in labels:
                continue
            got = {labels[c][0] for c in callers[a] if c in labels and not labels[c][0].startswith('mixed')}
            if len(got) == 1 and all(c in labels for c in callers[a] if c in game):
                labels[a] = (got.pop(), 'callers')
                changed = True
    return labels


def run():
    rows = decomp_map.load()
    decomp_map.classify(rows)
    callers = decomp_map.callgraph(rows)
    labels, methods = seed(rows)
    labels = propagate(rows, labels, callers)
    game = [r for r in rows if r['region'] == 'game']
    for r in game:
        r['subsystem'], r['evidence'] = labels.get(r['address'], ('unknown', ''))
    return game, methods


def self_test(game, methods):
    by = {r['address']: r for r in game}
    assert len(actor_methods()) == ACTOR_TYPES * 6 and all(0x401000 <= m < 0x441190 for m in methods)
    assert 0x40def0 in methods and 0x409cc0 in methods, 'actor updates missing from method table'
    assert by[0x40def0]['subsystem'] == 'actors'
    known = sum(1 for r in game if r['subsystem'] != 'unknown')
    counts = {}
    for r in game:
        counts[r['subsystem']] = counts.get(r['subsystem'], 0) + 1
    assert known >= 200, known
    print('subsystems self-test passed: %d of %d game functions labelled; %s' % (
        known, len(game), ', '.join('%s=%d' % kv for kv in sorted(counts.items(), key=lambda kv: -kv[1]))))


if __name__ == '__main__':
    if not os.path.isdir(decomp_map.FULL) or not os.path.exists(EXE):
        print('decompilation or Gnomes.exe not present, skipping')
        sys.exit(0)
    game, methods = run()
    self_test(game, methods)
    with open(os.path.join(os.path.dirname(decomp_map.FULL), 'subsystems.tsv'), 'w', encoding='utf-8', newline='\n') as f:
        f.write('address\tsubsystem\tevidence\n')
        for r in game:
            f.write('0x%08x\t%s\t%s\n' % (r['address'], r['subsystem'], r['evidence']))
