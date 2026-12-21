# W-09: flagi komórek (pole 5) na 55 mapach

Źródło: `OriginalLevel` na wszystkich mapach z Gnomes.dat; funkcje EXE z lokalnej dekompilacji (tylko kod gry < 0x441190), testy `x << n < 0` (bit 31−n) i `x & maska != 0`. Wygenerowane, liczby bez danych gry.

| bit | maska | komórki | mapy | funkcje EXE (gra) | użycia `cell[5]&maska` w porcie |
|---|---|---|---|---|---|
| 0 | 0x1 | 2 | 1 | — | 0 |
| 1 | 0x2 | 1 | 1 | — | 0 |
| 4 | 0x10 | 3136 | 55 | `0x40a5d0`, `0x40ab50`, `0x40c430`, `0x40ca00`, `0x41245b`, `0x412490`, `0x412c70` | 0 |
| 5 | 0x20 | 372 | 39 | `0x403210`, `0x405700`, `0x41245b`, `0x412490`, `0x415ce0` | 7 |
| 6 | 0x40 | 0 | 0 | `0x41245b`, `0x412490` | 0 |
| 7 | 0x80 | 2162 | 45 | `0x403210`, `0x40b6f0`, `0x41245b`, `0x412490` | 4 |
| 8 | 0x100 | 1243 | 54 | `0x41f1e0`, `0x41f210` | 0 |
| 9 | 0x200 | 2508 | 53 | `0x41245b`, `0x412490` | 0 |
| 10 | 0x400 | 464 | 32 | `0x40b6f0`, `0x41245b`, `0x412490`, `0x415ce0` | 2 |
| 11 | 0x800 | 220 | 55 | `0x41f1e0`, `0x41f210` | 0 |
| 12 | 0x1000 | 219 | 55 | — | 0 |
| 13 | 0x2000 | 212 | 55 | — | 0 |
| 14 | 0x4000 | 250 | 24 | `0x41245b`, `0x412490`, `0x414b40` | 1 |

Uwaga: port może czytać bit też innym wyrażeniem (np. `OriginalLevel.ladder`), więc zero w ostatniej kolumnie nie znaczy braku obsługi; to wejście do W-10.
