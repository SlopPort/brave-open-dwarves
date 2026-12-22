# Brave Dwarves 2: format danych

Ustalone z plików wydania Gold (EN) i polskiego, 2026-12-22. Bez uruchamiania gry i bez kodu programu. Liczby little-endian.

## Archiwum BD2.dat

Ten sam kontener co w części pierwszej (`FORMAT.md`). W wydaniu Gold znacznik rekordu to `0x149820`, w polskim `0x1420a0`. Gold ma 3553 pliki, polskie 2669.

## Ekran `Data/Levels/<kraina>/Level_AAA_BBB`

Ekran obrazu ma 800x600. Gra przełącza całe ekrany. AAA rośnie w prawo (ściany na styku zgadzają się w 93%), BBB rośnie w dół (podłogi zgadzają się w 76%). Dolne ok. 70 pikseli zasłania panel.

| Pozycja | Znaczenie |
|---|---|
| 0 | `LVL\0` |
| 4 | liczba świateł |
| 8 | kolor otoczenia, 0xAARRGGBB |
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

## Ustalone później (2026-12-22)

**Element.** Pole po x, y to bity, a po nich stoi kolejność rysowania (100 najdalej). Kolejne trzy pola są zawsze zerem.

| Bit | Znaczenie | Dowód |
|---|---|---|
| 0x01 | przeszkoda | grupy z `OBTACLE 1` |
| 0x02 | rysowany | |
| 0x08 | najwyższy stopień schodów | tylko na schodach, zawsze na końcu ciągu |
| 0x10 | odbity w poziomie | 502 pary symetryczne przeciw 20 |
| 0x20 | do rozbicia | podpowiedzi „This stone is breakable” i „Try to shoot it” |
| 0x40 | ukryta platforma, pojawia się po skoku | podpowiedź „Jump to find a way”, strzałki `ArrowJump` |

**Stwór.** Dolny bajt typu to numer wiersza `Monsters.ini` liczony od 1. Czwarte pole to zdrowie, zgodne z `CreaturesHP.ini`; bossowie mają od 10000 do 30000. Bit 0x100 i ostatnie pole są nieustalone.

**Światło.** Kolor, x, y, promień, rodzaj (0–6), pole 0 albo -1. Ekran wygląda wiarygodnie, gdy pomnoży się go przez kolor otoczenia plus światła malejące liniowo; udział otoczenia 0,75 to wybór portu.

**Dźwięk otoczenia.** Nazwa (64 bajty), x, y, głośność, najkrótsza i najdłuższa przerwa w milisekundach.

**`episode.ini`.** Ekran i miejsce startu, granice mapy, liczba kluczy głównych, obrazki bramy oraz windy z przystankami. Przystanki podają bezwzględne numery ekranów. 42 z 1511 wskazują nieistniejące ekrany: to resztki po autorach.

**Literówki w plikach.** `OBTACLE` to prawdziwa nazwa polecenia. `FAME`, `OVE_EFFECT` i `MVE_EFFECT` wyglądają na polecenia wyłączone przez autorów. W `Winter machineries.ini` brakuje jednego nawiasu. `COLORKEY 0` oznacza czarne tło zamiast różowego.
