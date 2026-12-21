"""K-05: port coverage of game functions from the EXE.

For every game function (decomp_map region 'game') the status is the
strongest place its address (or an address inside its body) is cited:
  tested      - cited in tests/
  ported      - cited in android/src/
  described   - cited in analysis/*.md notes
  unknown     - not cited anywhere
Writes analysis/PORT-COVERAGE.md. It holds only addresses, subsystems and
statuses, never decompiled code, so it is safe to commit.
"""
import bisect
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import decomp_map  # noqa: E402
import decomp_subsystems  # noqa: E402

ROOT = decomp_map.ROOT
OUT = os.path.join(ROOT, 'analysis', 'PORT-COVERAGE.md')
ADDR = re.compile(r'\b0x(4[0-4][0-9a-fA-F]{4})\b')
PLACES = [('tested', 'tests', ('.java', '.ps1', '.py')),
          ('ported', os.path.join('android', 'src'), ('.java',)),
          ('described', 'analysis', ('.md',))]
RANK = {'tested': 3, 'ported': 2, 'described': 1, 'unknown': 0}
NAMES = {'tested': 'przetestowana', 'ported': 'w porcie', 'described': 'opisana', 'unknown': 'nieznana'}


def cited(folder, exts):
    found = set()
    base = os.path.join(ROOT, folder)
    for dirpath, _, files in os.walk(base):
        if 'local-assets' in dirpath:
            continue
        for f in files:
            if f.endswith(exts) and os.path.join(dirpath, f) != OUT:
                with open(os.path.join(dirpath, f), encoding='utf-8', errors='replace') as fh:
                    found.update(int(m, 16) for m in ADDR.findall(fh.read()))
    return found


def containing(rows):
    spans = sorted((a, b, r['address']) for r in rows for a, b in r['ranges'])
    starts = [s[0] for s in spans]

    def find(x):
        i = bisect.bisect_right(starts, x) - 1
        while i >= 0 and spans[i][0] <= x:
            if x <= spans[i][1]:
                return spans[i][2]
            i -= 1
        return None
    return find


def build():
    game, _ = decomp_subsystems.run()
    rows = decomp_map.load()
    find = containing(rows)
    gameset = {r['address'] for r in game}
    status = {a: 'unknown' for a in gameset}
    for st, folder, exts in PLACES:
        for x in cited(folder, exts):
            f = find(x)
            if f in gameset and RANK[st] > RANK[status[f]]:
                status[f] = st
    return game, status


def render(game, status):
    subs = sorted({r['subsystem'] for r in game})
    order = ['tested', 'ported', 'described', 'unknown']
    lines = ['# Pokrycie funkcji gry z Gnomes.exe w porcie', '',
             'Wygenerowane przez `tools/port_coverage.py` (K-05). Tylko adresy i statusy, bez kodu z dekompilatu.',
             'Status = najmocniejsze miejsce, gdzie adres funkcji (lub adres w jej ciele) jest cytowany:',
             'testy → przetestowana, `android/src` → w porcie, notatki `analysis/*.md` → opisana.', '',
             '| Podsystem | ' + ' | '.join(NAMES[o] for o in order) + ' | razem |',
             '|---|' + '---|' * (len(order) + 1)]
    for s in subs + ['RAZEM']:
        rs = [r for r in game if s == 'RAZEM' or r['subsystem'] == s]
        c = [sum(1 for r in rs if status[r['address']] == o) for o in order]
        lines.append('| %s | %s | %d |' % (s, ' | '.join(map(str, c)), len(rs)))
    lines += ['', '## Funkcje z co najmniej opisem', '', '| Adres | Podsystem | Status |', '|---|---|---|']
    for r in sorted(game, key=lambda r: r['address']):
        st = status[r['address']]
        if st != 'unknown':
            lines.append('| `0x%06x` | %s | %s |' % (r['address'], r['subsystem'], NAMES[st]))
    return '\n'.join(lines) + '\n'


def self_test(game, status):
    by = {r['address']: r for r in game}
    # 0x40def0 (type 5 update) is cited in CombatWorld.java comments and FORMAT.md.
    assert RANK[status[0x40def0]] >= RANK['ported'], status[0x40def0]
    n = {k: sum(1 for v in status.values() if v == k) for k in RANK}
    assert n['ported'] + n['tested'] > 0 and n['described'] > 0, n
    assert len(by) == 1606
    print('port coverage self-test passed: %s' % ', '.join('%s=%d' % (NAMES[k], n[k]) for k in RANK))


if __name__ == '__main__':
    if not os.path.isdir(decomp_map.FULL) or not os.path.exists(decomp_subsystems.EXE):
        print('decompilation or Gnomes.exe not present, skipping')
        sys.exit(0)
    game, status = build()
    self_test(game, status)
    text = render(game, status)
    with open(OUT, 'w', encoding='utf-8', newline='\n') as f:
        f.write(text)
