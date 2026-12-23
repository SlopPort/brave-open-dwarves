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

## Zasady z programu (2026-12-22)

Odczytane z programu wydania Gold należącego do właściciela, na jego komputerze. Program rozpakowano w emulatorze procesora, bez uruchamiania gry. Adresy mają przedrostek `B0x`. Rozpakowanego programu ani jego kodu nie publikujemy.

| Zasada | Wartość | Adres |
|---|---|---|
| Krok gry | 16 ms | `B0x429090` |
| Wielkość ekranu dla zasad | 800x544, świat to siatka ekranów | `B0x413350`, `B0x40be10` |
| Siatka kolizji | 50x35 pól po 16 pikseli: przeszkoda 1, schody 2, najwyższy stopień 4, do tego woda i ból | `B0x409730` |
| Krasnal | 20x60, chodzi 3 piksele na krok, po schodach 2 | `B0x416f70`, `B0x417010` |
| Spadanie | stałe 5 pikseli na krok | `B0x415180` |
| Skok | siła 288, co krok mniejsza o 8; w kroku w górę o 8·siła/288, z obcięciem do całości | `B0x415180` |
| Głowa | ściany i sufit na wysokości głowy działają tylko w krainach z `check head = 1` | `B0x413e70`, `B0x414140` |
| Winda | 128x32, 2 piksele na krok, prosto do następnego przystanku, bez postoju | `B0x40c2b0`, `B0x40c680` |
| Przejście | pole 64x64, 5 sekund przerwy; rodzaj 0 klawisz w dół, 1 od razu, 2 sklep, 3 wszystkie klucze | `B0x425db0` |
| Ukryta platforma | pojawia się, gdy stopy znajdą się w jej górnej połowie | `B0x40a900` |
| Przedmioty | łapane całym obrazem krasnala 96x80, środkiem przedmiotu | `B0x40b210` |
| Koniec krainy | 600 kroków po śmierci ostatniego stwora na ekranie końcowym | `B0x425db0` |
| Pocisk | dwa półkroki na krok, prędkość `SPEED`/2 w każdym; żyje `RANGE`/`SPEED` kroków; najwyżej 100 naraz | `B0x410e10`, `B0x411960` |
| Pocisk w miejscu | gdy `SPEED` równa się `RANGE`, pocisk stoi (kły, pałki, topory, wybuch) | `B0x410e10` |
| Trafienie | pole celu to 80% obrazu; pocisk bez `SOLID` znika po trafieniu | `B0x411240` |
| Krasnal po ciosie | 1000 ms nietykalny; `SLOW` przez 1000 ms zwalnia chód o połowę, z obcięciem | `B0x417420`, `B0x411240` |
| Kamień | pęka po 5 trafieniach krasnala | `B0x40a080` |
| Zasięg ataku stwora | 80% `RANGE` jego broni i widoczny krasnal; strzał przy zdarzeniu `StrikeHit` animacji | `B0x417610` |
| Zmiana zamiaru stwora | co 3–7 s, razem z następną bronią; zwrot najwyżej co 500 ms | `B0x417610` |
| Śmierć stwora | punkty to połowa pełnego zdrowia; wraca po 180 s, gdy krasnal jest gdzie indziej | `B0x4157b0`, `B0x417610` |
| Nietoperz i pszczoła | widzą krasnala z 200 pikseli i budzą resztę swojego rodzaju | `B0x415be0`, `B0x415e40`, `B0x412d90` |
| Burza | niewidoczny środek goni cel, nad nim krąży 30 kawałków | `B0x40fe30`, `B0x40ec20` |
| Początek krainy | wynik 0 i jedno zapasowe życie | `B0x425960` |
| Sklep | 6 różnych losowych towarów dla tego krasnala, bez posiadanej mapy, kompasu i młota dróg; pieniędzmi jest wynik; zakup leczy do pełna | `B0x423d80`, `B0x4245c0` |
| Pas | 6 miejsc: broń liczy strzały, rzecz liczy kroki (`TIME`·60); ta sama rzecz odnawia czas | `B0x4245c0`, `B0x425db0` |
| Rzeczy | misa +1 zdrowia co 64 kroki; pierścienie: 1 nietykalność, 2 skarby +20%, 3 bez ran od wody i kolców, 4 zdrowie do 200, 5 stale krążące gwiazdy; szpila wyłącza nawoływanie się stworów | `B0x425db0`, `B0x412d90` |
| Młot | leci do ściany lub krawędzi, wraca skręcając po 10 stopni; do tego czasu nie ma następnego rzutu | `B0x40ed60` |
| Pomocnicy | nietoperz 5–15 s, maszyna 25–35 s; gonią najbliższego wroga | `B0x40f6d0`, `B0x409f30` |
| Klejnot w skale | jeden w każdej widocznej przeszkodzie grupy `GEM_INSIDE` większej niż 16x16; wyrzuca go pocisk z `SHOW_HIDDEN_ITEMS`; leży 30 s | `B0x408d90`, `B0x40ad00`, `B0x40bbf0`, `B0x4086a0` |
| Automat | bez obrazka 0: trójka 1–5 płaci 5, 8, 10, 12, 20 stawek; obrazek 0 raz, dwa lub trzy razy płaci 1, 2 lub 4 stawki | `B0x41f970` |
| Dźwięk | `Grupa.Nazwa` z `Sound/<Grupa>.ini`; gdy gra już `MAX_SOURCES` kopii, następna się nie zaczyna; położenie x daje stronę | `B0x419380`, `B0x4193b0` |
| Cząsteczki | najwyżej 300; wybuch to 170 czerwonych punktów; ślady pocisków `RED`, `BLUE`, `GREEN` i `WHITE_PARTICLES`; dym po śmierci stwora; 4 obłoki przy odkrytym lub rozbitym bloku; bąbelki z wody co 4 kroki; gwiazdki na przedmiotach według `shine` | `B0x402f40`–`B0x403090`, `B0x410260`, `B0x40f110`–`B0x40f370`, `B0x41cb00` |
| Punkty nad krasnalem | cyfry `digits1`; odjęte punkty są czerwone | `B0x40de30`, `B0x40dee0`, `B0x40df50` |
| Kolejność krain | z `Levels.txt`; kraina otwiera się po ukończeniu poprzedniej | `B0x41bcb0` |
| Podsumowanie krainy | czas podróży, przedmioty bez kluczy, sekretne klejnoty, automat, wynik; potem tabela wyników | `B0x41ab20` |
| Zakończenie | program pokazuje je po krainie o numerze 15, a wydanie Gold ma ich 12; „16 epizodów” to tylko 16 miejsc w pliku ustawień | `B0x41ab20` |
| Mapa | odwiedzone ekrany, wszystkie z mapą, klucze z kompasem, przejścia z młotem dróg | `B0x41cdf0` |

Numery stworów pochodzą z kolejności wpisów w `Monsters.ini`. Liczby wpisów różnią się między krainami (22 lub 23), ale początek jest wszędzie ten sam.

Wybory portu, nie z programu: zakończenie po ostatniej krainie wydania, czas podróży jako czas samej gry, lokalna tabela wyników, pomoc własnymi słowami, cząsteczki rysowane po świetle, układ stron sklepu, automatu i mapy, liczby na pasie rysowane zwykłą czcionką, równe szanse obrazków automatu, głośność strony dźwięku. Format zapisu jest własny; w odróżnieniu od programu trzyma też rozbite kamienie i odkryte platformy. Stwory ruszają się tylko na ekranie krasnala, a na innych liczy się sam czas; brakujący ekran jest ścianą, a upadek w niego oddaje krasnala na ostatni grunt; wybuch to okrąg zamiast cząsteczek; pasek zdrowia bossa i miganie krasnala. Nieustalone: czy program rusza też stwory na sąsiednich, zapamiętanych ekranach.

Prędkość `WALK_SPEED` z plików postaci nie jest używana do ruchu krasnala. Bez sąsiedniego ekranu gra tworzy pusty; port traktuje brak ekranu jak ścianę (PORT).
