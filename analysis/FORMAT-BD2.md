# Brave Dwarves 2: format danych

Ustalone z plików wydania Gold (EN) i polskiego, 2026-12-22. Bez uruchamiania gry i bez kodu programu. Liczby little-endian.

## Archiwum BD2.dat

Ten sam kontener co w części pierwszej (`FORMAT.md`). W wydaniu Gold znacznik rekordu to `0x149820`, w polskim `0x1420a0`. Gold ma 3553 pliki, polskie 2669.

## Ekran `Data/Levels/<kraina>/Level_AAA_BBB`

Ekran obrazu ma 800x600. Kraina to siatka ekranów o numerach AAA i BBB; kierunek osi trzeba jeszcze sprawdzić.

| Pozycja | Znaczenie |
|---|---|
| 0 | `LVL\0` |
| 4 | liczba świateł |
| 8 | prawdopodobnie kolor oświetlenia |
| 16 | liczba stworów |
| 20 | liczba elementów |
| 24 | nazwa tła, 32 bajty |
| 56 | liczba przedmiotów |
| 60 | liczba dźwięków otoczenia |
| 64 | liczba rekordów końcowych, znaczenie nieustalone |

Po nagłówku (88 bajtów) kolejno: światła po 24 bajty, elementy po 60 (nazwa 32, x, y, nieustalone, kolejność rysowania, trzy nieustalone), stwory po 10 (typ, x, y, dwie nieustalone), przedmioty po 26 (nazwa 20, x, y, wartość), dźwięki po 78, rekordy końcowe po 4.

Podział zgadza się co do bajtu na wszystkich 1363 ekranach Gold (`Bd2RoomTest`).

## Pliki tekstowe

Postacie, bronie, przedmioty, elementy i animacje są opisane w plikach `.ini` i `.anm`: prędkość, zasięg, siła, rodzaj ruchu, klatki i ich czas. Grafiki to BMP, część ma w środku JPEG. Maska przezroczystości leży w pliku z dopiskiem `a` na końcu nazwy.
