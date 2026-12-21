# Pokrycie funkcji gry z Gnomes.exe w porcie

Wygenerowane przez `tools/port_coverage.py` (K-05). Tylko adresy i statusy, bez kodu z dekompilatu.
Status = najmocniejsze miejsce, gdzie adres funkcji (lub adres w jej ciele) jest cytowany:
testy → przetestowana, `android/src` → w porcie, notatki `analysis/*.md` → opisana.

| Podsystem | przetestowana | w porcie | opisana | nieznana | razem |
|---|---|---|---|---|---|
| actors | 2 | 36 | 42 | 37 | 117 |
| files | 0 | 0 | 0 | 50 | 50 |
| input | 0 | 0 | 0 | 3 | 3 |
| mixed:actors+render | 0 | 0 | 0 | 2 | 2 |
| mixed:actors+render+ui | 0 | 0 | 0 | 1 | 1 |
| mixed:input+platform | 0 | 0 | 0 | 4 | 4 |
| mixed:platform+sound | 0 | 0 | 1 | 0 | 1 |
| mixed:render+ui | 0 | 0 | 0 | 12 | 12 |
| platform | 0 | 0 | 0 | 8 | 8 |
| render | 2 | 8 | 8 | 68 | 86 |
| sound | 0 | 1 | 4 | 5 | 10 |
| ui | 0 | 0 | 0 | 2 | 2 |
| unknown | 2 | 3 | 18 | 1287 | 1310 |
| RAZEM | 6 | 48 | 73 | 1479 | 1606 |

## Funkcje z co najmniej opisem

Kolumna „notatki” (K-06) wskazuje pliki `analysis/`, które cytują adres funkcji lub adres z jej ciała.

| Adres | Podsystem | Status | Notatki |
|---|---|---|---|
| `0x4018f0` | unknown | opisana | FORMAT.md, TESTS-ANM-NATIVE-TIMING-2026-11-11.md |
| `0x401d80` | actors | opisana | FORMAT.md |
| `0x401e60` | actors | opisana | FORMAT.md |
| `0x401ea0` | unknown | opisana | FORMAT.md |
| `0x401f70` | unknown | opisana | FORMAT.md |
| `0x401fc0` | actors | opisana | FORMAT.md, TESTS-ANM-NATIVE-TIMING-2026-11-11.md |
| `0x402a30` | unknown | przetestowana | FORMAT.md |
| `0x403210` | render | przetestowana | FORMAT.md |
| `0x4054d0` | render | w porcie | FORMAT.md |
| `0x405700` | render | w porcie | FORMAT.md |
| `0x405830` | render | w porcie | FORMAT.md |
| `0x4058e0` | render | w porcie | FORMAT.md |
| `0x405a00` | render | opisana | FORMAT.md |
| `0x405a70` | unknown | w porcie | FORMAT.md |
| `0x405c20` | unknown | opisana | FORMAT.md |
| `0x4061a0` | unknown | opisana | FORMAT.md |
| `0x4061d0` | unknown | opisana | FORMAT.md |
| `0x406210` | unknown | w porcie | FORMAT.md |
| `0x406ec0` | actors | w porcie | FORMAT.md |
| `0x407170` | actors | w porcie | FORMAT.md |
| `0x407370` | actors | opisana | FORMAT.md |
| `0x4073f0` | actors | w porcie | FORMAT.md |
| `0x407570` | actors | opisana | FORMAT.md, TESTS-B15-SPECIAL-ORDER-2026-11-11.md |
| `0x407a80` | actors | w porcie | FORMAT.md |
| `0x407ba0` | actors | opisana | FORMAT.md |
| `0x407c00` | actors | opisana | FORMAT.md |
| `0x407c80` | actors | w porcie | FORMAT.md |
| `0x407e60` | actors | opisana | FORMAT.md |
| `0x408440` | actors | w porcie | — |
| `0x408710` | actors | opisana | FORMAT.md, TESTS-B12-ANM-2026-11-11.md, TESTS-B12-CONTACT-2026-11-11.md |
| `0x4087a0` | actors | opisana | FORMAT.md, TESTS-B12-ANM-2026-11-11.md, TESTS-B12-CONTACT-2026-11-11.md |
| `0x408820` | actors | w porcie | FORMAT.md, TESTS-B12-ANM-2026-11-11.md, TESTS-B12-FACING-2026-11-11.md, TESTS-B12-FALL-2026-11-11.md, TESTS-B12-LEDGE-2026-11-11.md, TESTS-B12-PATROL-TIMER-2026-11-11.md, TESTS-B12-SELECTED-ANM-2026-11-11.md, TESTS-B12-SPECIAL-ORDER-2026-11-11.md, TESTS-B12-TIMER-2026-11-11.md |
| `0x408e10` | actors | opisana | FORMAT.md |
| `0x408e70` | unknown | opisana | FORMAT.md, TESTS-B12-PATROL-TIMER-2026-11-11.md, TESTS-B12-SELECTED-ANM-2026-11-11.md, TESTS-B12-TIMER-2026-11-11.md |
| `0x408fc0` | actors | opisana | FORMAT.md, TESTS-B13-SPIDER-ANM-2026-11-11.md |
| `0x409040` | actors | opisana | FORMAT.md, TESTS-B13-SPIDER-ANM-2026-11-11.md |
| `0x4090c0` | actors | opisana | FORMAT.md, TESTS-B13-SPIDER-ATTACK-POSE-2026-11-11.md, TESTS-B13-SPIDER-PATROL-2026-11-11.md, TESTS-B13-SPIDER-WEB-RULES-2026-11-11.md, TESTS-B14-SPIDER-RETURN-2026-11-11.md |
| `0x409550` | actors | opisana | FORMAT.md, TESTS-B14-SPIDER-RETURN-2026-11-11.md |
| `0x409630` | actors | opisana | FORMAT.md |
| `0x4096b0` | actors | opisana | FORMAT.md |
| `0x409730` | actors | opisana | FORMAT.md |
| `0x409b10` | actors | opisana | FORMAT.md |
| `0x409b50` | actors | opisana | FORMAT.md |
| `0x409c30` | actors | opisana | FORMAT.md |
| `0x409cc0` | actors | w porcie | FORMAT.md |
| `0x40a020` | actors | w porcie | FORMAT.md |
| `0x40a260` | actors | opisana | FORMAT.md |
| `0x40a300` | actors | w porcie | FORMAT.md |
| `0x40a330` | actors | w porcie | FORMAT.md |
| `0x40a360` | actors | w porcie | FORMAT.md, TESTS-CONTACT-ORDER-2026-11-11.md |
| `0x40a5d0` | actors | w porcie | FORMAT.md |
| `0x40aa00` | actors | w porcie | FORMAT.md |
| `0x40ab50` | actors | przetestowana | FORMAT.md |
| `0x40adf0` | actors | w porcie | FORMAT.md |
| `0x40af10` | actors | w porcie | FORMAT.md |
| `0x40b490` | actors | w porcie | FORMAT.md |
| `0x40b5b0` | actors | opisana | FORMAT.md |
| `0x40b620` | actors | w porcie | FORMAT.md |
| `0x40b6f0` | actors | w porcie | FORMAT.md |
| `0x40b940` | actors | w porcie | FORMAT.md |
| `0x40c110` | actors | opisana | FORMAT.md |
| `0x40c140` | actors | opisana | FORMAT.md |
| `0x40c170` | actors | opisana | FORMAT.md, TESTS-CONTACT-ORDER-2026-11-11.md |
| `0x40c430` | actors | opisana | FORMAT.md |
| `0x40c8b0` | actors | w porcie | FORMAT.md |
| `0x40ca00` | actors | opisana | FORMAT.md |
| `0x40cca0` | actors | opisana | FORMAT.md |
| `0x40d610` | actors | opisana | FORMAT.md |
| `0x40d680` | actors | opisana | FORMAT.md |
| `0x40d760` | actors | przetestowana | FORMAT.md |
| `0x40dbc0` | actors | w porcie | FORMAT.md |
| `0x40def0` | actors | w porcie | FORMAT.md |
| `0x40e440` | actors | w porcie | FORMAT.md |
| `0x40e6f0` | actors | opisana | FORMAT.md |
| `0x40e7b0` | actors | w porcie | — |
| `0x40e810` | actors | w porcie | FORMAT.md |
| `0x40ebe0` | actors | w porcie | FORMAT.md |
| `0x40ee10` | actors | w porcie | FORMAT.md |
| `0x40efe0` | actors | w porcie | FORMAT.md |
| `0x40f160` | actors | w porcie | FORMAT.md |
| `0x40f320` | actors | opisana | FORMAT.md |
| `0x411d90` | unknown | opisana | FORMAT.md |
| `0x412c70` | sound | w porcie | FORMAT.md |
| `0x413d90` | unknown | opisana | FORMAT.md |
| `0x414990` | sound | opisana | FORMAT.md |
| `0x414b40` | render | opisana | FORMAT.md |
| `0x414fa0` | unknown | opisana | FORMAT.md, TESTS-B12-CONTACT-2026-11-11.md |
| `0x414ff0` | unknown | opisana | FORMAT.md, TESTS-B12-CONTACT-2026-11-11.md |
| `0x415040` | render | opisana | FORMAT.md |
| `0x415090` | unknown | opisana | FORMAT.md |
| `0x4150b0` | unknown | opisana | FORMAT.md |
| `0x4151b0` | unknown | opisana | FORMAT.md |
| `0x4152e0` | actors | opisana | FORMAT.md |
| `0x415460` | unknown | opisana | FORMAT.md |
| `0x415510` | render | w porcie | FORMAT.md |
| `0x415840` | render | opisana | FORMAT.md |
| `0x4158f0` | actors | opisana | FORMAT.md |
| `0x415980` | actors | w porcie | FORMAT.md |
| `0x415ae0` | actors | w porcie | FORMAT.md |
| `0x415c40` | actors | opisana | FORMAT.md |
| `0x415ce0` | actors | w porcie | FORMAT.md |
| `0x415e20` | actors | w porcie | FORMAT.md, TESTS-B12-FALL-2026-11-11.md |
| `0x415e60` | actors | w porcie | FORMAT.md |
| `0x416060` | actors | w porcie | FORMAT.md, TESTS-B12-CABIN-2026-11-11.md |
| `0x4162b0` | actors | opisana | FORMAT.md |
| `0x416790` | unknown | przetestowana | FORMAT.md |
| `0x4167d0` | unknown | opisana | FORMAT.md, TESTS-SHIELD-CONTACT-2026-11-11.md |
| `0x416830` | render | w porcie | FORMAT.md, TESTS-B12-PROJECTILE-2026-11-11.md, TESTS-DEFEAT-SCORE-2026-11-11.md |
| `0x416ac0` | actors | opisana | FORMAT.md, TESTS-B12-CONTACT-2026-11-11.md, TESTS-DEFEAT-SCORE-2026-11-11.md, TESTS-SHIELD-CONTACT-2026-11-11.md |
| `0x416ee0` | actors | opisana | FORMAT.md |
| `0x416fc0` | render | opisana | FORMAT.md |
| `0x417210` | actors | opisana | FORMAT.md |
| `0x4172c0` | unknown | w porcie | FORMAT.md |
| `0x4175a0` | actors | opisana | FORMAT.md |
| `0x417690` | render | w porcie | FORMAT.md |
| `0x417aa0` | render | opisana | FORMAT.md |
| `0x41eb40` | unknown | opisana | FORMAT.md |
| `0x41f210` | render | opisana | FORMAT.md |
| `0x420250` | render | opisana | FORMAT.md |
| `0x420810` | unknown | opisana | FORMAT.md |
| `0x420930` | render | w porcie | FORMAT.md |
| `0x420d70` | render | przetestowana | FORMAT.md |
| `0x422ad0` | mixed:platform+sound | opisana | FORMAT.md |
| `0x424190` | sound | opisana | FORMAT.md |
| `0x427b20` | sound | opisana | FORMAT.md |
| `0x42eba0` | actors | opisana | FORMAT.md |
| `0x42eca0` | sound | opisana | FORMAT.md |

## Adresy z notatek poza funkcjami gry

Adresy kodu cytowane w `analysis/*.md`, które nie leżą w żadnej funkcji gry. „library” = funkcja biblioteczna, „game-init” = inicjalizator statyczny, „data in .text (table)” = tablica skoków lub danych w sekcji kodu, którą notatka opisuje jako tabelę. Sprawdzone przy K-06: 0x40c0da, 0x40de56, 0x41360f to tabele; 0x4447d0 (odtwarzanie dźwięku) i 0x448794 (fcos) leżą w kodzie bibliotecznym.

| Adres | Gdzie trafia | Notatki |
|---|---|---|
| `0x40c0da` | data in .text (table) | FORMAT.md |
| `0x40de56` | data in .text (table) | FORMAT.md |
| `0x41360f` | data in .text (table) | FORMAT.md |
| `0x4447d0` | library | FORMAT.md |
| `0x448794` | library | FORMAT.md |
