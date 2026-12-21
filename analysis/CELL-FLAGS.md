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

## W-10: znaczenie bitów

| maska | znaczenie (EXE) | port |
|---|---|---|
| 0x1, 0x2 | brak odczytu w kodzie gry; 1 mapa | nic (zgodnie z EXE) |
| 0x10 | drabina: ruch `0x40a5d0`/`0x40ab50` (i drugi bohater `0x40c430`/`0x40ca00`), grafika `0x412490` | `OriginalLevel.ladder` |
| 0x20 | podłoże do stania (`0x415ce0`), głazy `0x405700`, pociski `0x403210` | `CombatWorld.footing` i inne |
| 0x40 | lina w edytorze `0x412490`; nie występuje na mapach | nic |
| 0x80 | woda: `0x40b6f0` (licznik, plusk), grafika | `EnvironmentWorld` |
| 0x100 | tylko rysowanie mapy `0x41f210`: przy `DAT_004b05e0 == 3` kafel `DAT_0049ed60` miga z okresem zależnym od pozycji | `BlinkTiles` (W-10a) |
| 0x200 | tylko `0x412490`, czyli edytor (dobór kafli „Gate”); w grze bez skutku | nic (W-10b) |
| 0x400 | śmierć w komórce `0x40b6f0`; grafika `DAT_004a6974` | `EnvironmentWorld` |
| 0x800 + bity 12–13 | drzwi: `0x41f210` rysuje `0x41eb40` z wariantem `(flagi >> 12) & 3` | `OriginalGameView` / `door.tile` |
| 0x4000 | tor windy `0x414b40` | `LiftWorld` |

Bity 12 i 13 nie są osobnymi flagami, tylko dwubitowym polem wariantu drzwi; dlatego spis bitów nie znalazł dla nich testu.

`0x412490`/`0x41245b` to dobór kafli edytora: z flag wybiera rekord optymalizatora (0x80 Water, 0x400 Lava, 0x10 Ladder, 0x4000 LiftH, 0x200 Gate, 0x20 Bridge, 0x40 Rope) wczytany w `0x412010` z `Data/Optimizer/*.ini`. Ta ścieżka nie ma wywołującego w kodzie gry.
