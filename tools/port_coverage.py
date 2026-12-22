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
    """Address -> set of repository-relative files citing it."""
    found = {}
    base = os.path.join(ROOT, folder)
    for dirpath, _, files in os.walk(base):
        if 'local-assets' in dirpath:
            continue
        for f in files:
            path = os.path.join(dirpath, f)
            if f.endswith(exts) and path != OUT and 'TREASURES' not in f:  # addresses of another program; Java marks them T0x
                rel = os.path.relpath(path, ROOT).replace(os.sep, '/')
                with open(path, encoding='utf-8', errors='replace') as fh:
                    for m in ADDR.findall(fh.read()):
                        found.setdefault(int(m, 16), set()).add(rel)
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
    notes = {a: set() for a in gameset}
    region = {r['address']: r.get('region') for r in rows}
    decomp_map.classify(rows)
    region = {r['address']: r['region'] for r in rows}
    stray = {}
    for st, folder, exts in PLACES:
        for x, files in cited(folder, exts).items():
            f = find(x)
            if f in gameset:
                if RANK[st] > RANK[status[f]]:
                    status[f] = st
                if st == 'described':
                    notes[f] |= files
            elif st == 'described':
                # K-06: a note cites a code address that is not inside any game function.
                stray[x] = (region.get(f) if f else 'data in .text (table)', files)
    build.notes, build.stray = notes, stray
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
    lines += ['', '## Funkcje z co najmniej opisem', '',
              'Kolumna „notatki” (K-06) wskazuje pliki `analysis/`, które cytują adres funkcji lub adres z jej ciała.', '',
              '| Adres | Podsystem | Status | Notatki |', '|---|---|---|---|']
    notes = getattr(build, 'notes', {})
    for r in sorted(game, key=lambda r: r['address']):
        st = status[r['address']]
        if st != 'unknown':
            ns = ', '.join(sorted(n.split('/')[-1] for n in notes.get(r['address'], ())))
            lines.append('| `0x%06x` | %s | %s | %s |' % (r['address'], r['subsystem'], NAMES[st], ns or '—'))
    stray = getattr(build, 'stray', {})
    lines += ['', '## Adresy z notatek poza funkcjami gry', '',
              'Adresy kodu cytowane w `analysis/*.md`, które nie leżą w żadnej funkcji gry. „library” = funkcja biblioteczna, '
              '„game-init” = inicjalizator statyczny, „data in .text (table)” = tablica skoków lub danych w sekcji kodu, '
              'którą notatka opisuje jako tabelę. Sprawdzone przy K-06: 0x40c0da, 0x40de56, 0x41360f to tabele; '
              '0x4447d0 (odtwarzanie dźwięku) i 0x448794 (fcos) leżą w kodzie bibliotecznym.', '',
              '| Adres | Gdzie trafia | Notatki |', '|---|---|---|']
    for x in sorted(stray):
        where, files = stray[x]
        lines.append('| `0x%06x` | %s | %s |' % (x, where, ', '.join(sorted(f.split('/')[-1] for f in files))))
    return '\n'.join(lines) + '\n'


def self_test(game, status):
    by = {r['address']: r for r in game}
    # 0x40def0 (type 5 update) is cited in CombatWorld.java comments and FORMAT.md.
    assert RANK[status[0x40def0]] >= RANK['ported'], status[0x40def0]
    n = {k: sum(1 for v in status.values() if v == k) for k in RANK}
    assert n['ported'] + n['tested'] > 0 and n['described'] > 0, n
    assert len(by) == 1606
    notes = build.notes
    assert any('FORMAT.md' in n for n in notes[0x40def0]), 'FORMAT.md cites type 5 update 0x40def0'
    tables = {0x40c0da, 0x40de56, 0x41360f}
    for x, (where, _) in build.stray.items():
        assert where == 'library' or (where.startswith('data') and x in tables), \
            'note address 0x%x lands in %s: check the note' % (x, where)
    linked = sum(1 for v in notes.values() if v)
    assert linked == n['described'] + sum(1 for a, v in status.items() if v in ('ported', 'tested') and notes[a]), linked
    print('notes linked to %d functions; %d note addresses outside game functions' % (linked, len(build.stray)))
    print('port coverage self-test passed: %s' % ', '.join('%s=%d' % (NAMES[k], n[k]) for k in RANK))


def address_continuity():
    """K-07: every code address cited by the port or its tests lies in a decompiled function."""
    rows = decomp_map.load()
    find = containing(rows)
    bad = {}
    for folder, exts in (('android/src', ('.java',)), ('tests', ('.java', '.ps1', '.py'))):
        for x, files in cited(folder.replace('/', os.sep), exts).items():
            if find(x) is None:
                bad[x] = files
    for x in sorted(bad):
        print('  0x%06x cited in %s is not inside any decompiled function' % (x, ', '.join(sorted(bad[x]))))
    return bad


if __name__ == '__main__':
    if not os.path.isdir(decomp_map.FULL) or not os.path.exists(decomp_subsystems.EXE):
        print('decompilation or Gnomes.exe not present, skipping')
        sys.exit(0)
    game, status = build()
    self_test(game, status)
    assert containing(decomp_map.load())(0x40c0da) is None, 'continuity check must reject a table address'
    bad = address_continuity()
    assert not bad, '%d EXE addresses in port/tests are not inside decompiled functions' % len(bad)
    print('address continuity passed: every EXE code address in android/src and tests is a decompiled function')
    text = render(game, status)
    with open(OUT, 'w', encoding='utf-8', newline='\n') as f:
        f.write(text)
