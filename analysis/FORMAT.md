# Brave Dwarves 1: zaobserwowane formaty danych

Stan 0.2, 25.10.2026. Opis dotyczy lokalnego Gnomes.dat o SHA-256
`f16ed28c04404a3232aebe1c79a35e4798230d6f786a0bafe33d7e0b1d12e61e`.
Nie gwarantuje zgodności ze wszystkimi wydaniami i drugą częścią gry.
Wszystkie liczby wielobajtowe są little-endian.

## Archiwum

Punktem odniesienia były definicje formatu w projekcie
https://github.com/ermaccer/BraveDwarves2.DATTool, `source/BD2.DATTool.cpp`.
Nowy czytnik Java napisano osobno i sprawdzono na całym archiwum pierwszej części.
Nie włączono kodu ani binariów tego narzędzia do APK.

Nagłówek ma 256 bajtów:

| Offset | Typ | Obserwacja |
| --- | --- | --- |
| 0 | char[32] | `GaveOverGames' Resource File`, zakończone NUL |
| 32 | byte[6] | `03 00 00 01 00 00` |
| 38 | uint32 | Liczba wpisów: 244 |
| 42 | char[214] | Tytuł `Brave Dwarves' Adventure` |

Wpisy są zapisane sekwencyjnie, od offsetu 256:

| Offset we wpisie | Typ | Obserwacja |
| --- | --- | --- |
| 0 | uint32 | Offset nazwy: pozycja wpisu + 22 |
| 4 | uint32 | `0x001420a0` we wszystkich wpisach; znaczenie nieustalone |
| 8 | uint32 | Offset następnego wpisu / końca archiwum |
| 12 | uint32 | Rozmiar po dekompresji |
| 16 | uint32 | Rozmiar spakowanego strumienia |
| 20 | uint16 | Pole zachowane jako zarezerwowane |
| 22 | char[] | Nazwa CP1252 z NUL, separator Windows |
| po nazwie | byte[] | Strumień zlib |
| po strumieniu | byte | Końcowe zero |

Wszystkie 244 strumienie rozpakowano z kontrolą końca zlib i zgodności długości.
Suma rozmiarów po dekompresji: 10282171 bajtów. Następny offset po ostatnim wpisie
jest równy rozmiarowi archiwum: 4562788 bajtów.

## Obrazy PCX

114 obrazów: 109 z paletą 256 kolorów i 5 w 24-bitowym RGB z trzema płaszczyznami.
Wszystkie używają ośmiu bitów na płaszczyznę i RLE. Szerokość wiersza w nagłówku
uwzględnia dopełnienie, którego nie wolno wyświetlać jako pikseli.

Surowe piksele dekodera Java zgadzają się z Pillow dla wszystkich 114 obrazów.
Tryb przezroczystości wybiera najczęściej używany kolor magenta w danym arkuszu.
To reguła nowego renderera, a nie ustalony algorytm oryginalnego silnika.
W paletach występują m.in. tła RGB (255,0,255) i (252,4,252).

Arkusze Blocks/Animate mają kafelki 64×64 i dziesięć kolumn; Items ma
komórki 32×32 i dwadzieścia kolumn; użyte arkusze postaci mają komórki 80×80.

## Poziomy

W archiwum jest 50 plików Level0001–Level0050 oraz 5 plików Level1001–Level1005.
Nie ustalono jeszcze semantyki dodatkowej serii 1001.

| Offset | Typ | Interpretacja używana w 0.2 |
| --- | --- | --- |
| 0, 4 | uint32 | Szerokość i wysokość siatki |
| 8 | uint32 | Pole tekstowe/licznik, nieinterpretowane |
| 12–331 | byte[] | Dane tekstowe, zachowane w pliku źródłowym |
| 332, 336 | uint32 | Początkowa kolumna i wiersz postaci |
| 340 | uint32 | Liczba wpisów przedmiotów |
| 344, 348 | uint32 | Kolumna i wiersz wyjścia |
| 352 | uint32 | Nieustalone |
| 356 | uint32 | Liczba wpisów przeciwników |
| 360 | uint32 | Motyw graficzny 1–5 |
| 364–2047 | byte[] | Nieinterpretowane |
| 2048 | cell[width×height] | Siatka w kolejności wierszy |

Komórka ma 24 bajty / sześć uint32: rodzaj 0/1, podstawowy kafelek Blocks,
nakładka Blocks, nakładka Animate, pole nieustalone, flagi. Indeksy kafelków
są zerowe; wartość zero traktowana jest jako brak warstwy. Rodzaj 1 jest używany
jako pełna kolizja; flaga `0x10` wskazuje drabiny. Inne flagi nie są jeszcze
zaimplementowane. Interpretację wizualną i drabiny sprawdzono na poziomie 1;
nie potwierdzono wszystkich zasad kolizji w oryginalnym programie.

Po siatce: `count` wpisów przedmiotów po 10 bajtów: uint16 typ, uint16 x,
uint16 y, uint32 nieustalone. Identyfikator grafiki przedmiotu jest używany jako
indeks od jedynki. Typy 41–43 odpowiadają dużym diamentom na arkuszu Items.

Dalej: wpisy przeciwników po 8 bajtów: uint16 typ, uint16 flagi, uint16 x,
uint16 y. W eksploratorze typ 2 pokazuje nieruchomą grafikę szkieletu.

W 37 z 55 map po tych sekcjach pozostają dodatkowe dane, długości podzielnej
przez 6. Czytnik zachowuje je w `trailer`; nie uznaje ich za znane obiekty.
Pełna semantyka wind, pułapek, ruchomych platform, wody i bram pozostaje otwarta.

## Granice zgodności

Odtworzony format i zgodne piksele nie oznaczają odtworzenia logiki oryginalnego
EXE. Prędkość, grawitacja, zasięg podnoszenia, przechodzenie po drabinach i
warunek przejścia są na razie własną implementacją eksploratora.
REA jest używane do analizy programu Windows; raporty instrukcji i zasobów
są oddzielone od nowego kodu. Nie wykonano jeszcze dowodowego powiązania
każdej interpretacji formatu z funkcjami EXE.

## Korekta formatu na podstawie instrukcji EXE — 0.4

Poprzedni opis danych końcowych został skorygowany. Instrukcje z raportu REA, funkcja w zakresie VA 0x412ee2–0x41320b, potwierdzają kolejność:

1. Nagłówek 0x800 bajtów: kopiowanie 0x200 dword przy 0x412f40.
2. Siatka width×height, krok 0x18 przy 0x412f9f.
3. Przedmioty, licznik pod adresem nagłówka +340 i krok 10 przy 0x41304e.
4. Wpisy specjalne, licznik nagłówka +352 i krok 6 przy 0x413154.
5. Przeciwnicy, licznik nagłówka +356 i krok 8 przy 0x4131b5.

Sześciobajtowe wpisy **nie są końcowym trailerem**. W wersji 0.3 i starszej na 37 mapach przesuwały odczyt przeciwników. Czytnik 0.4 odczytuje je osobno jako Marker(type,x,y) przed sekcją Enemy. W całym archiwum jest 179 takich wpisów: 35 typu 1 i 144 typu 2. Znaczenie funkcjonalne nie zostało jeszcze w pełni odtworzone. Nowy układ zużywa dokładnie wszystkie bajty każdego z 55 poziomów. Test dodatkowo wymaga zerowej długości pozostałych danych i pozycji przeciwników wewnątrz mapy.

Wybrany fragment dowodowy z zachowaniem identyfikatora źródła REA: level-loader-reference.json. Skrypt tools/native_probe.py znajduje odwołania do literałów w zachowanym raporcie, nie uruchamia oryginału.

## Tekstowe ramki FRM — 0.4

Pliki SHOTS.FRM, PANEL.FRM, weapanel.frm i fonts.frm zawierają sekcje Sprite, nazwy i prostokąty. Nowy czytnik SpriteFrames odczytuje rect jako lewy/górny/prawy/dolny brzeg, a rectsx jako x/y/szerokość/wysokość. Kontroluje zakres prostokąta względem arkusza. Pocisk maga w 0.4 korzysta z ramek bt_right/bt_left z oryginalnego SHOTS.FRM i Shots.pcx. Nie jest to jeszcze odtworzony kompletny system broni.

## Tabela typów przeciwników potwierdzona w EXE

Oryginalna funkcja inicjalizacji w VA 0x4152e0 odczytuje nazwę z tablicy przy 0x49ea70 (instrukcja przy 0x415397), indeksowanej typem wpisu przeciwnika. Tablica zawiera: 0 brak, 1 gnome1, 2 worm, 3 bat, 4 skel, 5 minoskel, 6 crawler, 7 gnome2_hm, 8 boss_spider, 9 boss_worm, 10 boss_mino, 11 fire_elemental, 12 lich. W 55 mapach jest 281 robaków, 635 nietoperzy, 237 szkieletów, 211 większych kościotrupów, 357 pełzaczy oraz po jednym wpisie typów 8–12.

Wersje 0.2–0.4 używały zastępczej grafiki szkieletu dla typu 2; nie był to potwierdzony identyfikator szkieleta. Od 0.5 skorygowano tę interpretację; 0.6 obsługuje pięć podstawowych typów. Model AI, obrażeń i rozmiarów kolizji nadal jest własnym prototypem, nie rekonstruowanym zachowaniem EXE. Arkusze podstawowych przeciwników mają różne wymiary klatek, m.in. Worm 64×25, Crawler 64×32, Bat 44×54, Minoskel 96×90 i Skel 90×105. Te wymiary wynikają z układu arkuszy, a nie ze wspólnego kafelka 80×80 postaci gracza.

## Animacje ANM — 0.7

Czytnik odczytuje sekcję ALL_FRAMES (nazwa, x,y,szerokość,wysokość), nazwane sekwencje ANIMATION, odwołania FRAME z czasem i LOOP. W archiwum są: boss_mino 21 klatek/13 sekwencji, boss_spider 14/8, boss_worm 10/6, fire_elemental 22/12, LICH 13/8, SPIDER 5/2. Brak czasu oznacza na potrzeby podglądu jeden krok. Przeliczenie kroków na czas rzeczywisty (domyślnie 20 na sekundę) jest robocze; oryginalny zegar nie został jeszcze potwierdzony. Zdarzenia ANM nie są wykonywane.

W oryginalnych danych LICH sekwencja kickright wskazuje nieistniejącą klatkę right_kick. SPIDER zawiera walk3 przy definicji wolk3 oraz born_1/born_2 przy definicjach born1/born2. Czytnik zgłasza nieistniejące odwołania; podgląd nie podmienia ich bez dowodu. Na Huawei pokazano oryginalną sekwencję WalkLeft boss_spider.

## Windy — 0.8

Znaczniki sześciobajtowe potwierdzono jako windy: typ 1 poziomy (35), typ 2 pionowy (144). Inicjalizacja VA 0x414990–0x414a9f używa struktur 0x26 bajtów: typ+0, kolumna+4, wiersz+8, x+12, y+16, poprzednie x/y+20/+24, kierunek u16+28, postój u16+30, faza u16+32, termin u32+34. Środek x=kolumna*64+32. Y poziomej=(wiersz+1)*64-1, pionowej=(wiersz+3)*64.

Aktualizacja VA 0x414b40–0x414f90: krok jednego piksela co 10 ms, kierunki 0=-1 i 1=+1, postój na końcu 2000 ms. Pozioma sprawdza flagę 0x4000 komórki na przednim końcu; pionowa wymaga typu komórki 0 i braku flagi 0x20. Oryginalny dodatkowy test 0x417aa0 chroniący przed kolizją z graczem nie jest jeszcze odtworzony. Kierunki pochodzą z tablic 0x49ed24 i 0x49ed0c. Blok silnika pionowej windy zmienia nakładkę według tablicy 0x49ed14: 42,41,40,43 (na razie nie stosowane w widoku). Początkowy termin jest losowany przez oryginał; nowy model stosuje stałe 2 s.

Renderowanie VA 0x4202a7–0x420740: pozioma ma prostokąty Animate (384,128)-(480,256) oraz (480,128)-(576,256), lewy górny punkt x-48,y-90; pionowa (256,256)-(320,368) oraz (352,256)-(416,368), punkt x-32,y-112. Lina pionowej pobierana z pasa x576..640,y128+faza i ciągnie się od (wiersz+1)*64 do y-102. Dwie warstwy otaczają postać w nowym widoku; dokładna kolejność innych obiektów pozostaje robocza.

Kolizja VA 0x415e90–0x416046: szerokość podparcia wynosi 96 lub 64, podłoga to odpowiednio y+32 lub y. Oryginał sprawdza bliskość stóp <4 px i przenosi postać poziomo o różnicę x. Własny model kolizji gracza używa tych płaszczyzn i przenosi także pionowo; pełna logika wnętrza kabiny wymaga dalszej analizy.

## Drzwi wyjściowe — 0.9

Funkcja 0x416fc0–0x4171e2 używa globalnego stanu 0x4b0474: 0 zamknięte, 2 otwieranie, 1 otwarte. Licznik 0x4b0470 zaczyna od 0x95=149 i maleje raz na wywołanie. Warunek normalnego otwarcia: trzy bajty kluczy w strukturze 0x4a89f8 +0x28..0x2a niezerowe, współrzędne gracza/64 w obszarze [exitX,exitX+2) x [exitY,exitY+2). Po otwarciu wyjście wymaga dodatkowo pola gracza+0x24 równego zero; nowy silnik interpretuje to jako wymaganie podparcia, bez pełnego dowodu semantyki pola. Oryginał zeruje flagi kluczy po animacji. Korekta B-18 (2026-11-11): odrębna ścieżka dotyczy NUMERU MAPY podzielnego przez10, a nie co dziesiątej aktualizacji.417e50 sumuje podpisane HP bossów8..12; suma<=0 otwiera drzwi. Obecny port implementuje ten warunek.

Renderowanie 0x41f411–0x41f4d7 sprawdza flagę komórki 0x800. Bity 12..13 wyznaczają ćwiartkę drzwi. Pomocnik 0x41eb40 dodaje do indeksu kafelka tablicę 0x49edfc: 0,1,10,11 i pobiera kwadrat 64x64 z Animate, 10 kolumn. Stan zamknięty: baza 0. Otwarte: baza 24 lub 42, przełączana co cztery kroki. Otwieranie: 19-floor(licznik*20/150) indeksuje 0x49ee10: 40,2,40,2,40,2,40,2,40,2,40,2,40,2,4,6,8,20,22,24.

Dźwięk Sound/ExitDoor.wav jest ładowany przy 0x422e54 do uchwytu 0x4a672c i uruchamiany przy rozpoczęciu otwierania (0x41701c,0x417101). Nowy silnik stosuje oryginalne prostokąty i tablicę, lecz roboczo 60 kroków/s. Postęp animacji zapisuje jako float w prywatnym formacie v3. Własny bohater ma inne współrzędne kolizji; próba wejścia używa x+16,y+49, ponieważ dotychczasowa fizyka ustawia dolną granicę postaci dokładnie na linii podłogi.

## Przedmioty i punktacja — 0.10

Funkcja zbierania 0x4162b0 wywołuje 0x42eba0, która zwraca wartość tablicy int32 przy VA0x49f258 indeksowaną typem przedmiotu; wynik jest dodawany do pola+4 struktury0x4a89f8. Tabela dla0..68 została przepisana do ItemRules. Dyspozytor efektów używa tablic przy0x416684 i0x416640 dla typów1..68. Typ31 prowadzi do domyślnej gałęzi0x4165c4, zatem daje1300 punktów i nie leczy. Wcześniejszy opis31 jako serca był błędny.

Typy44/45/46 przy0x416405 wybierają5/10/2 i wywołują0x416d80, która dodaje do pola zdrowia gracza+0x20 oraz ogranicza wynik tabelą maksymalnego zdrowia0x49ebd8. Typ40 dodaje100 i ustawia timer+0x36 na500. Port przelicza wartości leczenia na swoją roboczą skalę0..5 (2/3/1 i pełne zdrowie); efekt dodatkowej ochrony40 nie jest jeszcze zaimplementowany.

Typy1/3/5/6 dodają5 do jednego z czterech pól int16 energii+0x10..0x16,2/4 po3 do dwóch pól; każdy kanał ograniczany do100 w pętli0x4165c4. Typy7/8/59/60/67/68 uruchamiają GoldChest.wav (uchwyt0x4a670c);41..43 zapisują flagi kluczy i uruchamiają KeyPickup.wav. Typy9..11 zapisują wybór broni+0x1b;52..54 wybór+0x1a;55..58 inkrementują liczniki;51 zwiększa pole+0. Ich pełne działanie pozostaje do odtworzenia. Nowy port rozdziela potwierdzone skarby i leczenie od nadal nieobsługiwanych typów wyposażenia.

## Środowisko: woda i śmiertelne komórki — 0.11

Funkcja0x40b6f0 pobiera komórkę przy kolumnie actor.x/64 i wierszu(actor.y-1)/64. Bit7 flag komórki (0x80) zwiększa licznik aktora+0x40 raz na aktualizację. Gdy osiągnie interwał+0x44, licznik wraca do0, interwał maleje o8 (jeżeli nie jest zerowy), zdrowie+0x20 maleje o1. Poza wodą licznik=0 i interwał=128 (0x40b8cc). Gracz typu1 dodatkowo traci flagę osłony+0x3c w wodzie (0x40b84f). Kod sprawdza poprzednią komórkę gracza do efektu plusku; efektu tego port jeszcze nie odtwarza.

Bit10 flag komórki (0x400) przy0x40b8e6 ustawia zdrowie na-1 i uruchamia dźwięk uchwytu0x4a6758. Nie zależy to od chwilowej odporności po trafieniu. Przykładowe rzeczywiste dane: mapa11, komórki(8..11,20), typ komórki0 i flaga0x400; mapa2, komórki(1..4,4), typ0 i flaga0x80.

EnvironmentWorld stosuje te flagi i interwały, roboczo60 aktualizacji/s. Ponieważ port nadal używa pięciu punktów zdrowia, cztery jednostki obrażeń wody składają się na jeden punkt; reszta jest zapisywana. Śmiertelna flaga ustawia0, zgodnie z konwencją śmierci portu. Próbka położenia jest przeliczona z własnej geometrii postaci na x+16,y+49. Zapis prywatny4 przechowuje ułamkowy zegar, licznik, interwał i resztę obrażeń. Nie jest to jeszcze pełne odtworzenie fizyki wody lub pozostałych zagrożeń.

## Podstawowe klatki bohatera — 0.12

Gnome1.pcx ma640x480, komórki80x80 i po cztery kolumny dla kierunku. Funkcja0x40aff0 oblicza prostokąty renderowania. Przy0x40b150 odczytuje tablicę0x49e4b8:0,1,2,3; dla kierunku6 stosuje3-faza, a początkowe przesunięcie x=0x140=320 dodaje cztery kolumny. Wspinanie przy0x40b41e używa0x49e4a8:0,1,2,1, wiersza y=160 i komórek80x80. Stan1 wybiera bazową pozę1 (dla kierunku6:2); stan3 bazową2 (dla kierunku6:1), co odpowiada pozom wznoszenia i opadania widocznym w arkuszu. Zależnie od dodatkowego bitu1 flag+0x4c oryginał zmienia też wiersze0/80/240/320. Znaczenie tego wariantu nie zostało jeszcze odtworzone.

Nowy HeroFrames stosuje wiersz0 dla podstawowego wariantu ruchu, właściwe grupy kierunków i wiersz2 dla drabiny. Własne stany ruchu portu nie odpowiadają jeszcze jeden-do-jednego oryginalnym stanom aktora. Zegar animacji jest teraz zatrzymany przez pauzę i podgląd mapy. Po zwolnieniu sterowania na drabinie postać zachowuje położenie; skok rozłącza ją z drabiną.

## Główna kampania i wynik — 0.13

Przejście w oryginale0x4156dc dodaje wartość0x4b0440 do bieżącego numeru0x4b046c. Porównanie z0x33=51 przy0x415752 kieruje do zakończenia zamiast ładowania kolejnej mapy. W głównej sekwencji jest50 map; bossowie występują w10/20/30/40/50. Oddzielne1001..1005 nie następują po50. Ich szczegółowe warunki wejścia nadal wymagają analizy.

W oryginalnej strukturze gracza wynik to pole+4 struktury0x4a89f8. Kopie stanu przy0x412d47 i odtwarzanie po śmierci0x415735–0x41574c obejmują zachowanie wyniku. Port przechowuje sumę skarbów z poprzednich map osobno od flag przedmiotów bieżącej mapy; zapis5 dodaje int32 wyniku wcześniejszych map oraz bool zakończenia. Starsze zapisy domyślnie mają0/false. To nie obejmuje jeszcze punktów za przeciwników i premii oraz oryginalnego systemu żyć.

## Boss robak — 0.14

Typ9 to boss_worm, rzeczywisty wpis mapy10 ma(type9,flags6,x992,y575). Tablica funkcji0x49eab8, krok24, wpis typu9:0x409b10,0x409730,0x409630,0x4096b0,0x409b50,0x409c30. Pomocniki409630/4096b0 zwracają szerokość/wysokość aktualnej ramki ANM przez401e60. Nowy port tymczasowo używa stałego prostokąta160x40.

Aktualizacja409730: stan0 patroluje o3px/wywołanie (przykład lewo40993b–409947). Gdy gracz z przodu jest w odległości>=128 i<384, przechodzi do stanu9 z licznikiem79 (40998d). Stan9 wybiera AttackLeft/Right, dekrementuje licznik i przy60 tworzy pocisk typu25 (409a2c–409a87) przy połowie aktualnej szerokości oraz y-15. Przy0 wraca do stanu0 i ustawia kolejną możliwość ataku na globalny czas+50+losowa wartość. Nazwy animacji Dead/Walk/Attack wynikają z literałów w tej funkcji oraz oryginalnego ANM. Stan4 i6 obejmują dodatkową fazę śmierci i repozycjonowania, której port jeszcze nie odtwarza.

Port odtwarza patrol, zasięg, przygotowanie i moment strzału przy roboczych60 krokach/s. Obrażenia, wytrzymałość i pocisk należą nadal do własnego modelu CombatWorld. Wymiary trafienia uwzględniają szerokość bossa w ataku wręcz i pociskach. Otwieranie drzwi bez kluczy następuje po pokonaniu wszystkich aktywnych przeciwników na mapie z robakiem, zgodnie z oddzielną ścieżką licznika przeciwników opisaną przy drzwiach.

## Pocisk robaka i klatka pokonania — 0.15

Tabela parametrów pocisków0x49e0e8 ma rekordy24 bajty. Typ25: pierwszy dword5 (obrażenia w dolnym int16), kolejny512 (budżet drogi w int16), float10 pod+8 (prędkość na aktualizację), flaga1 pod+12, pozostałe0. Konstruktor402a30 kopiuje te pola odpowiednio do+0x18,+2,+0x1a pocisku. Dyspozytor konstruktora40319c, wpis25 prowadzi do403106: vy=0, vx=±prędkość według kierunku2/6.

Aktualizacja403210 dodaje vx/vy do pozycji raz na wywołanie. Przy40333a–403358 zmniejsza budżet zasięgu o wartość prędkości (minimum1). Dyspozytor405457, wpis25 prowadzi do40347e; grafiki odczytuje z uchwytów4a60c0/c4. Te uchwyty ładowane są przy4028d8/4028ec z literałów48e6bc/48e6c8: zelman_r i zelman_l, ramki wSHOTS.FRM. Od0.15 port wybiera te grafiki i600px/s przy roboczych60Hz, z czasem życia512/600s.

Trafienie bossa409b50 odejmuje obrażenia pocisku od zdrowia bez dodatkowej reakcji nieśmiertelności. Gdy zdrowie<=0, ustawia stan4 i timer; funkcja aktualizacji409730 wybiera DeadLeft/Right. Port pokazuje teraz te klatki po pokonaniu, lecz nie rekonstruuje całego długiego timera ani odrodzenia na innych mapach.

## Minotaur — 0.16

Typ10 to boss_mino (mapa20). Tablica funkcji:408cf0,408820,408710,4087a0,408d30,408e10. Aktualizacja408820 w stanie0 przemieszcza postać o3px/wywołanie (40898b lub408a1a), stan3 wybiera Fall i przesuwa y o4px/wywołanie. Atak uruchamia pomocnik408e70 po odliczeniu globalnego timera4a624c; ustawia stan9 i licznik79, kolejny odstęp losuje100..500 kroków. Stan9 kieruje postać ku graczowi i wybiera KickLeft/Right. Przy liczniku60 pętla408b68–408ba6 tworzy8 pocisków typu27 pod kątami12+45*i, i=0..7, z pozycji przed postacią i y-15.

Typ27 w tabeli49e0e8 ma obrażenia3, zasięg512 i float prędkości4. Konstruktor402b69 wylicza vx/vy z kąta; port stosuje wektor cos/sin*240 przy roboczych60Hz. Dyspozytor aktualizacji405457 prowadzi dla27 do4033bf. Dwie klatki wybiera co16 kroków; uchwyty4a60a8/ac i4a60b0/b4 ładowane są jako skull_r1/r2 oraz skull_l1/l2 przy402914..402950. Nowy model renderuje je z oryginalnego SHOTS.FRM.

Stan12 oryginału obejmuje dodatkową sekwencję przywołania (408c27 i408ef0), niezaimplementowaną w porcie. Własny model stosuje uproszczoną grawitację i deterministyczne3s oczekiwania, kolizję90x118 oraz40HP. ANM dostarcza Walk, Kick, Fall i Dead. Otwieranie drzwi po pokonaniu rozszerzono na mapy z typem10.

## Korekta nominalnego zegara — 0.17

Wcześniejsze60Hz było założeniem, nie ustaleniem z EXE. Pętla4236e0 pobiera czas przez422a70, zapisuje go pod4b247c. Przy42370b–423721 porównuje czas od poprzedniej aktualizacji z1000/tablica49ef50[ustawienie4b2450]; tablica zawiera55,65,75,1000. Wartość ustawienia3 omija ograniczenie. Inicjalizacja4238da wpisuje domyślnie2, czyli75. Funkcja ekranowa41ecb0 wywołuje415510 (41ece5), która zwiększa licznik kroków4b2438 (415655..41565e).

Zatem aktualizacja oryginału jest powiązana z ograniczaniem klatek, a nie potwierdzonym stałym zegarem60Hz. Ponieważ dzielenie jest całkowitoliczbowe, dla75 próg wynosi13ms; wydajność i ustawienia mogą zmieniać rzeczywiste tempo. Nowy OriginalClock przyjmuje stabilne nominalne75Hz jako punkt odniesienia. Nie należy interpretować tego jako emulacji wszystkich wariantów zegara oryginału.

Od0.17 przeliczenia: bossy3px/krok=225px/s; robak10px/krok=750px/s; minotaur4px/krok=300px/s; przygotowanie79/75s, wystrzał po19/75s; drzwi149/75s; klatki czaszek zmieniają się co16 kroków, bohatera co8. Licznik oddechu także używa75 kroków/s. Zegar wind1px/10ms pozostaje niezależny. Pozostałe własne wartości fizyki i czasów oczekiwania nie zyskały przez tę korektę dowodu zgodności.

## Oryginalna skala zdrowia — 0.18

Tabela int32 przy49ebd8 dla typów0..12:0,20,5,10,50,75,15,25,1000,500,1000,750,800. VitalStats stosuje ją bez przeskalowania dla aktywnych aktorów. Gracz ma20HP. EnvironmentWorld usuwa jeden punkt przy każdym oryginalnym interwale wody, zamiast zbierać ćwiartki punktów. ItemRules leczy oryginalnymi wartościami5/10/2 oraz pełnym zdrowiem dla40.

Typ1 pocisku rysowany jest przy405014 przez uchwytybt_right/left; tabela49e0e8 daje obrażenia10, drogę256 i prędkość8/krok. Typ3 przy4050c1 używa uchwytów4a61ac/b0, załadowanych jako crawler_right/left; parametry4,512,10. Obie wartości zostały włączone do CombatWorld. Typy25/27 używają już obrażeń5/3 w oryginalnych jednostkach. Własne obrażenia kontaktowe4 i wręcz8 nie mają jeszcze dowodu zgodności.

Zapis6 zawiera ten sam układ pól co5, lecz liczby HP są w nowej skali. Wersje1..5 konwertowane są jednorazowo podczas walidacji: HP gracza*4-reszta wody, HP przeciwnika=ceil(stareHP*noweMax/stareMax). Stare maksima wynosiły2 dla podstawowych typów,4 dla minoskel,20 dla robaka i40 dla minotaura. Przed przeliczeniem sprawdzane są zakresy. Pozostałe pola, w tym flagi przedmiotów i wynik, nie są skalowane.

## Kontakt i przechwytywanie pocisków — 0.19

Gałąź416d04–416d23, przy braku osłony aktora+0x3c, przekazuje stałe5 do funkcji obrażeń40b5b0 (typ gracza1) lub40d610 (drugi bohater). Wbrew początkowemu przypuszczeniu podstawowe obrażenia kontaktowe tej ścieżki są wspólne, nie zależne od typu przeciwnika. Port poprawiono z4 na5. Pełna osłona i stan trafienia nie są jeszcze odtworzone.

Funkcja4054d0 porównuje prostokąty pocisków różnych stron na podstawie flagi bit1 pola+0x46. Przy4055e4..405626 zachowuje obie pierwotne siły int16(+0x18) i odejmuje je wzajemnie. Flaga bit2 może chronić jedną stronę przed odjęciem; aktywne w porcie typy1/3/25/27 nie mają tej flagi w tabeli. Pocisk o sile<0 jest niszczony (40562a i405673); równe siły mogą pozostawić dwa strzały0. Nowy model zachowuje ten warunek i nie zadaje obrażeń strzałem0.

CombatWorld najpierw przemieszcza pociski i usuwa ich ważność po ścianie, następnie porównuje pary przeciwnych stron, a potem rozpatruje aktorów. To adaptacja do podkroków portu, nie identyczna kolejność pierwotnej pętli. Pozostała siła jest używana przy trafieniu zamiast ponownego przyznawania pełnych10HP pociskowi maga.

## Ochrona i stan trafienia — 0.20

Kontakt40b5b0 ustawia stan gracza+0x24=5 i licznik+0x28=20. Aktualizacja40b620 dekrementuje go, a po wyzerowaniu ustawia stan3 oraz uint16+0x36=150 (40b646–40b659). Odpowiednik drugiego bohatera ma tę samą wartość przy40d573. Timer+0x36 maleje raz na aktualizację (40a3eb–40a401 oraz40c209–40c21f). Funkcja kontaktu416ac0 odrzuca kolizję dla stanu5, niezerowego+0x36 lub stanu4 (416ae5..416b04).

Przedmiot40 przy4163c8 dodaje100HP z ograniczeniem do maksimum i ustawia+0x36=500. To inny mechanizm niż energetyczna osłona+0x3c. Port stosuje 170 nominalnych kroków niewrażliwości po trafieniu jako sumę obu faz oraz500 kroków po przedmiocie40. Nie odtwarza jeszcze odpychania i ograniczeń sterowania fazy20 kroków. Wspólne pole CombatWorld.immunity opisuje pozostałe sekundy; zapis7 dodaje float tego stanu po polu zakończenia. Starsze zapisy domyślnie mają0 i nadal podlegają migracji zdrowia dla wersji<6.

## Pająk i pajęczyna — 0.21

Typ8, mapa30: funkcje409510,4090c0,408fc0,409040,409550,409600. Aktualizacja4090c0 patroluje o4px/wywołanie (40926e i40933c). Gdy cel jest przed postacią w odległości32..384 i jego pole+0x48 jest0, uruchamia stan9 z licznikiem29 (40939e). Przy liczniku1 tworzy pocisk26 (409436..409491), po0 wraca do patrolu i ustawia kolejną możliwość ataku za10 kroków. Stan9 wybiera ShotRight/Left; stan4 DeadSpider. Niepełne fazy odrodzenia są pominięte w porcie.

Pocisk26 ma w tabeli49e0e8 siłę1, drogę1280 i prędkość10/krok. Render403429 używa uchwytu4a60b8 załadowanego z nazwy Web (48e6d4), ramka120x106. Co drugi krok, o ile siła!=0, dodaje1.0 do vy (40343c..40345a). Port przybliża to przyspieszeniem0.5*75*75px/s². Trafienie40b4f0..40b540 ustawia licznik gracza+0x48=100, zeruje prędkość i siłę pajęczyny, przywiązuje jej położenie do gracza; nie odejmuje zatem1HP. Licznik gracza maleje przy40a408..40a41a, a warunki40a549,40a55c i40af2a blokują odpowiednie aktualizacje sterowania/akcji.

Nowy model przechowuje CombatWorld.webbed w sekundach, blokuje ruch, skok i atak, lecz aktualizuje pozostały świat. Ochrona przed trafieniami może zapobiec związaniu. Pocisk nie jest dalej aktualizowany jako osobna przywiązana instancja; efekt graficzny rysuje się na graczu przez czas licznika. Zapis8 dodaje pozostały czas po float ochrony; wersje1..7 domyślnie0.

## Fire elemental actor (0.22)
Type 11 update 0x407570, health 750, frame 80x80, patrol 3 pixels per tick. Port includes actor, original animation, damage, checkpoint and door unlock. Projectile and special state 12 remain unimplemented. Confirmed pending attack: 0x407c00 enters state 9 with 79 ticks, random delay 100..500. At remaining 60, creates three type-9 shots (indices 0,1,2), damage 5 halved to 2. Constructor 0x4030c1 uses tables 0x49e388/0x49e3a8, x=(0,1,1.4), y=(-1.4,-1,0), multiplied by speed 4. Range512. Special state12 calls0x407c80.

## Fire elemental cast (0.23)
Implemented original 79-tick cast, firing at remaining60, aim-facing during cast, three type9 shots from center x / feet-25. Constructor4030c1 uses indices0,1,2 with no facing transform: velocities (0,-5.6),(4,-4),(5.6,0) pixels per tick. Original 4a614c frame cache initialized4023c9 onward resolves mis_8(12x30),mis_9(25x23),mis_6(30x12). Original damage5 is halved to2 by4078fa..407909. Random cast delay100..500 based407bd4/407c4a (Java upper bound exclusive); original RNG sequence is not reproduced. Range512 is represented by lifetime512/(4*75), consistent with scalar-speed budget but not yet verified against original range update. Special state12, flame particles, sounds and exact patrol/falling remain incomplete. Attack timers/projectiles are not checkpointed, same as other bosses.

Pending teleport evidence: 0x407c80 selects random column in [1,width-1), floor row in [2,height-1), repeats until selected cell type1 and cell above type0; then original center x=col*64+32, feet y=(row-1)*64+63. 0x407ba0 initializes special delay random100..300. State12 resets special delay100..1300 and attack delay5. Port has not yet implemented teleport.

## Fire elemental teleport (0.24)
Implemented pending special state from407697..40769a, next update relocation per407c80..407d35. Uniformly selects col1..width-2,row2..height-2 with cell type1 and above type0; original center=col*64+32,feet=row*64-1. Reservoir selection gives same eligible-cell distribution as original rejection loop and terminates when custom maps have no candidate (original would loop). Initial cooldown100..299 patrol ticks from407bc0; reset100..1299 from4079d5; next cast cooldown4 ticks after reset5 and helper decrement. Timer is paused while casting/airborne; original state boundaries approximated by grounded check. Does not reproduce original RNG sequence, particles, sounds or exact physics. Timer/pending state not yet checkpointed; position is.

## Checkpoint version9 (0.25)
Appends six float32 values per existing enemy after version8 fields: vertical velocity, turn cooldown, nonnegative attack cooldown, attack time, teleport cooldown, teleport pending as0/1. Captures all supported enemy types. Version1..8 remain readable and keep constructor timing defaults; new saves restore exact captured timing and motion. Validates finite values and timing ranges before applying states. This is port checkpoint behavior, not an original game format. Active projectiles and hero motion/attack timers remain unsaved.

## Lich (0.26)
Type12 dispatch at49eab8+11*24: update407e60, frame geometry407d50/407de0; original ANM92x105 and health800. Patrol3 pixels per tick. Cast helper4085c0 uses79 ticks and random100..499 delay; fire at remaining60 per40815c. At firing4081a8 randomly chooses3 patterns: eight type27 skulls angle12+45*i, origin center +/-frame width/2,feet-15; three type9 missiles same fixed directions and halved damage2 as fire elemental; four type14 icicles from viewport top at random x in viewportX+10 ..viewportX+width-11, y=viewportY, horizontal speed0, downward7..10 pixels/tick. Constructor402e12..402e65, table14 damage15/range640/base speed7, frame cache4a6138 from4024cd string icicle, FRM15x36. Port uses current960-pixel viewport; range represented by scalar lifetime640/(7*75), original depletion still not fully traced.
Teleport408640 mirrors fire elemental floor selection; initial100..299 ticks and subsequent100..1299, quick next cast4 ticks after helper. Existing version9 checkpoint now permits type12 teleport fields. Old checkpoints for map50 with zero recorded foes are incompatible with newly instantiated boss and require restarting that map. Original lich ANM has missing right_kick frame, and EXE requests FallLeft/Right absent from ANM; port uses Walk during falls rather than inventing frames. Exact fall/patrol, respawn/death phase, particles/sounds and active projectile checkpoint remain incomplete.

Map50 contains one lich plus eight bats. Current prototype exit logic waits until all active foes in the boss arena are defeated, not just the lich. Original final-exit timing is not yet traced.

## Original boss hit handlers (0.27)
Lich408440 subtracts projectile damage, then40846f..40847f reduces special cooldown to5 ticks if larger. Repeated hits cannot postpone an earlier teleport. Fire elemental407a80 rejects projectile kinds9,22,5,20 (407aa1..407acf), doubles kind24 damage (407ae4..407aec), subtracts otherwise, and does NOT reduce teleport cooldown. Earlier general wording about hit-triggered boss teleports must not be read as applying to both bosses. Port now routes melee/projection damage through one hit handler; prototype melee retains damage8/kind0. Only supported projectile semantics are changed; unavailable weapons are not claimed playable. Death/respawn/particles and exact original melee remain incomplete.

## Four energy reserves and base wizard cost (0.28)
Original initializer411ed8 zeroes player structure;411fa2..411fbe gives wizard25 in channel0, selected spell0. Warrior initialization gives25 in channel1, spell1 (not yet a separate port inventory). Item dispatch416684 byte indices /416640 targets: item1->4164b2(+5 channel2),2->416573(+3 channels1/3),3->41647b(+5 channel1),4->416520(+3 channels0/2),5->4164ea(+5 channel3),6->416445(+5 channel0). Loop4165c4 caps each at100. Spell table49e400 records14 bytes; spell0 costs(1,0,0,0).40b98c checks all costs before subtracting40b9c2..40b9fc. Port implements base spell0 energy cost and pickups, HUD, campaign carry, checkpoint10 appended4 int32. Versions1..9 default to25,0,0,0; already collected old pickups are not re-awarded. Character toggle remains provisional shared inventory. Other spell costs/selection are not yet implemented. Melee remains provisional and does not consume energy. HUD channel order is internal original order; elemental names/colors not yet verified.

## Chapter energy reset (0.29), correction to0.28 carry
Loader412c70 checks unsigned levelNumber modulo10==1 at412ca2..412cb3, clears four ability-level bytes and energy words412cce..412ceb, sets wizard channel0 to25 and selected spell0 (412ced..412d09), or warrior channel1 to25 and selected spell1 (412d11..412d24). Therefore original energy does not carry unchanged from10->11,20->21,30->31,40->41. Port now applies this energy reset after copying campaign state for a new chapter; normal maps retain all reserves. Same numeric rule includes1001. Current port does not yet have ability-level bytes/selection or separate hero inventory, so only verified energy portion is implemented. Manual map preview still initializes trial state independently; checkpoint restore does not reset saved energy.
Spell-selection helper417690 checks ability level by channel and tier before selecting. Item34 handler417ef0 creates original password/checkpoint information, not a spell unlock. How normal progression grants ability levels remains unresolved; do not invent pickup unlocks. Original spell table49e400 has12 records of14 bytes; first4 costs(1,0,0,0),(0,2,0,0),(0,0,2,0),(0,0,0,1).

## Energy regeneration (0.30)
Wizard update40a382..40a3bb tests global actor tick4b2438 modulo128==0 and, when channel0<25, increments it by1. Warrior40c198..40c1d1 does the same for channel1. Port now accumulates nominal75Hz ticks while live game updates, regenerates active hero channel every128 ticks, caps automatic refill at25 without reducing pickups above25. Stops when dead and freezes under pause/overview/completion. Actor-global tick phase is approximated by per-map energy clock; renderer/init delay is not exactly reproduced. New checkpoint11 appends float32 phase[0,128), old versions default0. Regeneration phase resets with per-map trial world construction; campaign energy transfer retains amounts except original chapter resets.
Ability unlock research: no verified normal grant mechanism yet. Disassembly contains data decoded as instructions (for example40fe91 and42fe81 are stack-check metadata, not ability increment code); ignore those false positives. Initial level bytes, selection gating and password restoration are verified, but unlock pickups must not be inferred without further evidence.

## Power orbs and first additional spells (0.31), correction to earlier research
Original Help/help1.txt explicitly describes Power Orbs and three levels per orb. Item55..58 handler4163ae computes player+itemType-43, so increments byte offsets12..15: these are ability levels, NOT consumable counters. Earlier descriptions calling55..58 consumables were wrong. Port now collects all4 orbs, increments matching level as uint8, preserves levels/selection, and resets on original chapter boundary. Original selection417690 requires level[channel]>=tier+1. First3 supported spell indices0/1/2 select projectile1/5/8; costs from49e400 are1/2/2 in channels0/1/2. Unsupported spell indices3..11 are not offered yet even if level exists.
Projectile5: damage13,range384,speed8, constructor403106 horizontal; render404fa1 reads fbr_1..3/fbl_1..3 every4 ticks (original global tick, port age). Frame58x56 except right frame3 width57. Projectile8: damage12,range384,speed8, constructor403106; render404d3f uses3 frames per4 age ticks via4a61f8(right) /4a6228(left), nameslightning6_1..3/lightning4_1..3; original FRM rectangles identical62x30. Spawn offsets and cadence still use prototype player attack, not complete original casting state.
Checkpoint12 appends4 uint8 ability levels and int32 selected spell after phase. Older saves default initial known spell for saved character. Already-passed uncollected orbs remain in original maps; no retroactive awards. Shared character inventory, fourth channel attack, advanced tiers, original spell-selection grid and active projectile persistence remain incomplete. Footer CZAR cycles currently supported unlocked spells when tapped.

## Fourth basic wizard spell (0.32)
Spell index3 at40bb28..40bb72 creates one projectile6, horizontal constructor403106, x offset half actor frame width, y=feet-20-random(20); spell cost49e400 index3 is(0,0,0,1). Type6 table damage7,range448,speed10, flags1; callback405ce0 produces type254 visual effect, not extra damage. Port implements projectile, original randomized y offset relative to hero feet, damage/range/speed/cost, unlock via orb58 and selection. Spawn x retains prototype24 offset. Impact particles from413d90 are NOT yet implemented.
Render404f2c chooses original bte_right/bte_left then bte_r2/bte_l2 every4 ticks. Dimensions63x17 first,64x17 second right,64x16 second left. Original uses global tick; port uses projectile age.
Original wizard attack timer40af52..40afd5: idle requires timer>spell table delay, attack phase ends after timer>15. Spell2 sets timer6 at40baf1, spell3 sets12 at40bb2b. Nominal repeat periods implemented: spell0/1=25 ticks,spell2=19,spell3=6. Hero attack pose/state itself remains provisional. Checkpoint12 layout unchanged; app now accepts selected spell3. Advanced spell indices4..11 remain unavailable.

## Dźwięk i muzyka (ustalenia z EXE)

Ładowanie 30 próbek: VA 0x422d50..0x422fa1, uchwyty 0x4a66f8..0x4a676c. Tylko Walk i Climb mają drugi argument 1 (0x422f1a, 0x422f2e). Odtwarzanie przez 0x4447d0.

| Funkcja | Próbki |
|---|---|
| 0x4162b0 (przedmioty) | GoldChest, Clock, KeyPickup, DiamodPickup |
| 0x416fc0 (drzwi) | ExitDoor |
| 0x414b40 (windy) | LiftCreak, LiftCreakRev |
| 0x40b6f0 (woda) | WaterSplash, fireball |
| 0x40a5d0, 0x40c170 | Walk |
| 0x40ab50, 0x40ca00 | Climb |
| 0x40b940 | BoulderBlow/Start, charge, Icicle, StarShield, Tornado, bt_magic, fireball, waterarrow |
| 0x40d760 | FireSickle, Thunder, axe |
| 0x40dbc0 | Burn, Hammer, SeekStar, Whip, charge |
| 0x407e60, 0x408820 | Teleport, crawler_fire |
| 0x4090c0, 0x409730, 0x409cc0 | crawler_fire (0x4090c0 także skel_born) |
| 0x40def0, 0x40e810 | skel_born, skel_throw |

Powiązanie funkcji z dokładnym zdarzeniem wymaga analizy każdego miejsca; opisy w nawiasach pochodzą z wcześniejszych ustaleń.

Muzyka poziomu (0x413367): numer mapy podzielny przez 10 daje boss_theme.it, pozostałe wybierają przez tabelę 0x41360f według motywu z offsetu 360 (globalna 0x4b05e0, wartość 0 zastępowana 1): 1=GNOM3, 2=GNOM2, 3=GNOM7, 4=GNOM9, 5=GNOM8. Blok pomijany, gdy 0x4b0460 jest niezerowe; znaczenie tej flagi nieustalone. happy_end.it: 0x427b37; gnom2.it także przy 0x42ed11. Argument odtwarzacza ustawia częstotliwość 22050 Hz lub 44100 Hz (0x4241ab, 0x4241cf).
## Ruch bohatera (0x40a5d0..0x40af03)

Pola aktora: +0xc kierunek, +0x10 x środka, +0x14 y stóp, +0x24 stan (0 ziemia, 1 skok, 2 drabina, 3 spadanie, 4 śmierć), +0x28 pozostały budżet skoku, +0x40 licznik wody. Oryginał nie ma grawitacji ani przyspieszeń, ruch to stałe piksele na krok: chód 3, w wodzie 2 (0x40a6ed); wznoszenie 4, w wodzie 2, budżet 120 (0x40a916, 0x40aa56), puszczenie skoku przechodzi w spadanie (0x40ab30); spadanie 4, w wodzie 2 (0x40ae12); drabina 2, z wyrównaniem x do środka kolumny (0x40a87d). W powietrzu sterowanie jak na ziemi. Lądowanie ustawia stopy na row*64-1 (0x415e20). Prawo ma pierwszeństwo przed lewem. Port stosuje te prędkości; kolizje nadal używają własnego prostokąta portu zamiast szerokości z 0x414fa0/0x414ff0. Druga postać ma wspólne wartości 0x78 i wspinanie 2 (0x40c7a6, 0x40c818), lecz fragment 0x40c95e..0x40c9c4 nie jest jeszcze w pełni odczytany.
Rozmiar kolizji bohatera: szerokość 70, wysokość 75 (0x40a300, 0x40a330). Sonda boczna (0x415980/0x415ae0): kolumna środek + przesunięcie + 3/8 szerokości, wiersze stopy, połowa, głowa; każda komórka musi mieć typ 0. Sonda sufitu (0x415c40): środek, stopy - wysokość. Drugi bohater podczas wznoszenia porusza się w poziomie o 4 px na krok, w wodzie 3 (0x40c95e). Podłoże portu nadal używa własnej szerokości.

## Czary i ataki bohaterów (0x40b940, 0x40d760)

Tabela 0x49e400: 12 rekordów po 14 bajtów (koszty czterech kanałów, opóźnienie, flaga), tabela drugiego bohatera 0x49e4c8. Bloki 0x40b940 w kolejności kodu tworzą typy pocisków: 1, 5, 8, 6, 10, 9×3, 7, 11, 14×7, tarcza 500 kroków lub pocisk 9, 13×5 po okręgu, wstrząs. Kolejność przypadków wynika z układu kodu; tabela skoków 0x40c0da nie została odczytana. Koszty 4..11: (5,0,0,0), (0,3,0,0), (0,0,5,0), (0,0,0,5), (7,0,0,0), (0,3,0,0), (0,0,7,0), (0,0,0,7). Podstawowy atak drugiego bohatera (indeks 1, 0x40d928): bez kosztu energii, typ pocisku 4 (35 obrażeń, zasięg 16, tabela 0x49e0e8), przerwa 10 kroków, dźwięk axe. Port stosuje 35 obrażeń i 10 kroków; zasięg ciosu pozostaje własny.
Wybór czaru (0x417690): identyfikator = kanał + poziom*4; dostępny, gdy poziom kanału >= poziom+1 (0x417768). Tabela skoków 0x40c0da potwierdza kolejność czarów. Port ma czary 0..4; czar 4 to tornado (typ 10, koszt 5, obrażenia 1, zasięg 1920, prędkość 6, klatki torn_1..4). Czy tornado przebija cele, nie ustalono; przerwa powtórzenia przyjęta jak dla czaru 0, bo tabela podaje tę samą wartość 8.

Czar 8 (sople, 0x40bcaf, konstruktor typu 14 przy 0x402e12): 7 pocisków, x = lewa krawędź ekranu + 10 + losowo(szerokość - 20), y = góra ekranu, prędkość pionowa 7 + losowo(0..3), obrażenia 15, zasięg 640. Typ 13 krąży po promieniu, typ 9 używa tabel kierunków 0x49e388/0x49e3a8, a tarcza ustawia +0x3c=500; te czary nie są jeszcze w porcie.

Podłoże bohatera (0x415ce0): dwa punkty środek ± szerokość/8 przy stopy+1; komórka poza mapą, typ 1 lub flaga 0x20 podtrzymuje. Z tarczą także flaga 0x400. Trzymany skok startuje ponownie po wylądowaniu (0x40a8b0); blokada przy bicie 0x10 pola +0x4c i globalnej 0x4b0c80 nie jest jeszcze przeniesiona.

Raport tests/ReachReport.java jest przybliżony: nie modeluje wind, drzwi ani wszystkich mechanizmów map. Wyniki: 18/55 map dla postaci o wysokości dwóch wierszy, 28/55 dla jednego wiersza. Dziesięć map traci osiągalność tylko przez wysokość 75 px (4, 5, 8, 9, 21, 24, 26, 35, 1004, 1005), co wymaga sprawdzenia ręcznego. Nie jest to dowód blokady.

Zawartość map bez obsługi w ItemRules (id=liczba): 9=2, 10=17, 11=12, 20=32, 34=40, 51=31, 52=1, 53=5, 54=1, 70=1, 71=1, 79=3, 88=2, 162=1, 182=4. Typy przeciwników na mapach: 2, 3, 4, 5, 6 oraz bossowie 8..12; wszystkie mają model w CombatWorld.

Reakcja bohatera na trafienie (0x40b490 i 0x40b5b0): stan +0x24=5, licznik +0x28=20 kroków, kierunek zachowany, zdrowie maleje o obrażenia pocisku. Przy osłonie +0x3c obrażenia trafiają w energię +0x12 z dolnym limitem 1 (0x40b4c7), bez zmiany zdrowia. Pocisk typu 26 (pajęczyna): +0x48=100 i przypięcie do postaci. Stan 5 obsługuje 0x40b620: co krok licznik -1, przy 0 stan 3 i +0x36=150 kroków ochrony; ruch 5 px na krok przeciwnie do kierunku patrzenia, z sondą 0x415ae0 lub 0x415980, bez ruchu pionowego. Rysowania bohatera (F-01) nie ma pod wskaźnikiem 0x40b490.

## B-01: wysokość bohatera a osiągalność map (stan częściowy)

PORT: symulacja `GameSession` przechodzi przepaść na mapie 35 bohaterem 70×75 w dwuwierszowym korytarzu (test w `SessionTest`). Zgłoszona blokada tej mapy była fałszywym alarmem modelu komórkowego, który wymagał całego wolnego wiersza nad głową.
WNIOSEK: reguła `ReachReport` o przeskoku jednej pustej kolumny podnosi wynik z 18/55 do 21/55 (odpadają mapy 4, 35, 1005). Raport nadal jest przybliżony: nie symuluje drzwi, kluczy ani wind. Mapy 5, 8, 9, 21, 24, 26 i 1004 pozostają nierozstrzygnięte.

## F-01: pozycja klatki aktora przy rysowaniu

EXE `0x4209f0..0x420b13`: rozmiar klatki pobierany z `edx=1` (`0x414fa0`/`0x414ff0`, dla bohatera 80×80; `edx=0` daje kolizyjne 70×75). Lewa krawędź = `+0x10 - kamera_x(0x4b045c) - szer/2`, dół = `+0x14 - kamera_y(0x4b0458) - 5`, góra = dół - wys. Prostokąt źródłowy z wrappera `0x415040`, kopiowanie `Blt` z przycięciem `0x420810`.
EXE: rekord tabeli metod aktora ma 0x18 bajtów i zaczyna się od `0x49eab8` (`(typ-1)*0x18`), kolejność: prostokąt klatki, aktualizacja, szerokość, wysokość, reakcja na trafienie, kolejna metoda. `0x40f160` i `0x40efe0` należą więc do typu 2, nie 1.
WNIOSEK: stojąc na podłożu `+0x14` = ostatni wiersz nad kafelkiem, co odpowiada `y+49` w porcie. Rysowanie portu: `x-24`, `y-36` (wcześniej `y-28`).

## F-05, F-06: sondy boczne i sufit

EXE `0x415c40`: sufit to jeden punkt (środek, stopy - wysokość), komórka musi istnieć i mieć typ 0. EXE `0x411d90` zwraca NULL poza mapą, także dla wiersza < 0, więc sonda boczna i sufit blokują wtedy ruch.
EXE `0x415980`: trzy punkty na stopach, głowie i w połowie wysokości, przy środek + dx + 3/8 szerokości; wymaga też zera z `0x416060`, czyli braku kolizji z kabinami wind (typ 2 w `0x4a9e10`). Tej części port jeszcze nie ma (F-18).
PORT: usunięto starą kontrolę sufitu `x+2..x+29` poza drabiną; drabiny obejmie F-10.

## F-08, F-09: chwytanie drabiny

EXE `0x4158f0`: flaga 0x10 komórki w punkcie (środek, stopy + dy). Chwyt w górę `0x40a7f1`: drabina przy -64 i -2, stopy -2, kierunek 0. Chwyt w dół `0x40a956`: drabina przy +2 (sonda i odczyt), stopy +2, kierunek 4. Oba: stan 2, środek = kolumna*64 + 32.
WNIOSEK: wywołania sondy z chwytem leżą tylko w obsłudze stanu 0, więc w locie drabiny się nie chwyta. Pełny podział funkcji stanów odczyta F-24.

## F-10, F-11: stan drabiny

EXE `0x40ab6d`, kolejność przycisków: góra, dół, prawo, lewo; brak grawitacji i skoku. Góra: drabina przy stopy-2 przesuwa o 2 i wyrównuje kolumnę; inaczej stan 0, kierunek prawo i `0x415e20` (stopy = wiersz(stopy+1)*64-1). Dół: drabina przy stopy+2 przesuwa o 2; bez drabiny nic się nie dzieje. Bok: przy wolnej sondzie `0x415980`/`0x415ae0` krok 3 (woda 2) i stan 0. Dźwięk `0x4a6748` jeszcze nie jest podłączony.

## F-12, F-13: blokady startu skoku (B-03)

EXE: bit 0x10 pola +0x4c ustawia podparcie windą (`0x415ff1`), kasuje `0x415e7b`. `0x4b0c80` to opcja `Jump in lift` z `Gnomes.ini` (`0x417436`, wartość domyślna 0): na windzie skok działa tylko przy opcji różnej od zera (`0x40a8fa`). `0x40a8d9`: drabina przy stopy-64 wyłącza skok.
PORT: opcja jest stała i wyłączona.

## F-14, F-15: drugi bohater na drabinie i w locie

EXE: `0x40ca00` ma te same stałe, sondy i kolejność co `0x40ab6d`. Spadanie `0x40cca0` jest identyczne z `0x40adf0` poza wywołaniem ataku (`0x40d680` zamiast `0x40af10`). Adresy `0x40cbfb..0x40cc67` z dawnego opisu F-15 to boczne zejście z drabiny, nie spadanie. Kod portu jest wspólny dla obu bohaterów, różnica dotyczy tylko wznoszenia (`0x40c95e`).

## F-16: podparcie windą

EXE `0x415e60`: punkty środek ± szerokość/4 względem kabiny [x-hw, x+hw), hw 48 dla typu 1 i 32 dla typu 2; pokład typu 1 to y+32. Bez argumentu: |pokład - stopy| < 4 ustawia bit 0x10, stopy = pokład-1, a dla typu 1 przenosi x o przesunięcie kabiny i ustawia stan 0. Z argumentem 1: kabina typu 2 zatrzymuje wznoszenie przy 10 <= stopy-pokład < 80.

## F-17, F-18: przenoszenie i kolizje kabin

EXE `0x416002..0x416031`: stopy = pokład-1, kabina typu 1 dodaje do x swoją zmianę położenia, bez sondy ściany; stan 0.
EXE `0x416060` (z sond bocznych): tylko kabiny typu 2; blokada, gdy pokład y jest w [stopy-wysokość, stopy-5) i odległość w kierunku patrzenia (+0xc) mieści się w [0, szerokość/2+32).
WNIOSEK: w odczytanych funkcjach wind nie ma obrażeń od zgniecenia. Nie przeszukano całego kodu pod tym kątem.

## F-19: pierwsze opóźnienie windy

EXE `0x414a08..0x414a2b`: pole +0x22 = bieżący czas + `0x4061d0(2000, 10000)`, czyli 2000 + los z `0x4061a0(8000)` ms. Port losuje z `CombatWorld`, więc ziarno testów nadal daje powtarzalny przebieg.

## F-22, F-23: plusk i osłona

EXE `0x40b6f0`: komórka wody liczona przy stopy-1. `0x40b7b7`: poprzednia pozycja (+0x18, +0x1c) w komórce bez 0x80 i bieżąca w wodzie daje dźwięk `0x4a6718` i 10 cząstek. WNIOSEK: pola +0x18/+0x1c to pozycja z poprzedniego kroku. PORT: licznik `splashes`, dźwięk i cząstki podłączy warstwa prezentacji.
EXE: +0x3c to licznik czaru osłony, ustawiany na 500 w `0x40bd43` i `0x40da85`, zerowany w wodzie dla typu 1 (`0x40b85a`). Portu nie ma tego czaru, więc F-23 czeka na niego. Dla typu innego niż 1 niezerowe +0x3c wstrzymuje obrażenia od wody (`0x40b869`).

## F-25: stan ruchu w zapisie

PORT: wersja 13 zapisu dodaje `climbing`, `ground`, `rise` i `hitStun`. Starsze zapisy przywracają wspinaczkę z komórki, jak wcześniej.

## F-26: windy w raporcie osiągalności

PORT: `ReachReport` symuluje tor każdej kabiny logiką `LiftWorld` i łączy odwiedzone komórki pokładu; wejście liczy się w odległości do 2 kolumn i 1 wiersza. Wynik: 41/55 (bez wind 21/55; `-Dnolifts=true`). Model nadal jest przybliżony: warunek wejścia jest hojny, a klucze i drzwi nie są rozpatrywane w kolejności (F-27). Z pierwotnej listy B-01 raport nadal nie potwierdza map 5, 8, 9 i 1004.

## F-27: klucze w raporcie osiągalności

PORT: mapy mają tylko komórki typu 0 i 1, a jedyną blokadą kluczami są drzwi wyjścia (`keys == 7`), więc kolejność zbierania nie wpływa na osiągalność. Raport wymaga jednego klucza każdego koloru obecnego na mapie zamiast wszystkich przedmiotów-kluczy. Wynik: 42/55 (dochodzi mapa 7). Pozostałe 13 map jest nierozstrzygniętych przez model przybliżony.

## C-01: tabela pocisków 0x49e0e8 (EXE)

Rekordy 0x18 bajtów, indeks = typ 1–27: +0 obrażenia, +4 budżet drogi, +8 float prędkość. Port trzyma te wartości w `CombatWorld.BOLT_TABLE` i liczy czas życia jako droga/prędkość. Typ 4 ma prędkość 0, więc tego wzoru nie da się użyć (WNIOSEK: port nie tworzy tego typu). Pola +0x10 i +0x14 (callback) nie są jeszcze użyte. Tabela podaje dla typu 9 obrażenia 5; żywiołak ognia zmniejsza je do 2 w `0x4078fa..0x407909` (EXE), więc port ustawia to w miejscu tworzenia pocisku. Typ 24 ma 5 obrażeń, a żywiołak podwaja je do 10 (`0x407ae4`), nie do 20 jak w starym teście.

## C-03: zasięg i wygasanie (EXE)

`0x40330a..0x403380`: co tick po ruchu budżet +2 maleje o prędkość skalarną +0x1a, a gdy ta jest 0, o 1. Gdy budżet < 0, `0x405a00` woła callback z tabeli (+0x14) i zeruje typ. Liczba ticków życia to droga/prędkość + 1; typ 4 ma 17 ticków. Pocisk z obrażeniami < 0 znika w `0x4032c5` bez callbacku. Czas życia w porcie ma margines 0,25 ticka na błąd sumowania float (decyzja portu, nie EXE). Callbacki typów 6, 11, 16, 19, 22 nie są jeszcze podłączone (m.in. C-13).

## C-04: przechwytywanie pocisków (EXE)

`0x403257` wywołuje `0x4054d0` przed ruchem, tylko dla pocisków z bitem 1 pola +0x46 równym 0. Bit ustawia `0x416790` na podstawie właściciela (typ inny niż 0, 1, 7); port traktuje to jako pocisk wroga (WNIOSEK). Kolizja: |x(int) - x2| < w/2 + w2/2 i to samo dla y, z dzieleniem całkowitym. Wrogi pocisk zawsze traci obrażenia przyjaznego; przyjazny traci je tylko bez flagi tabeli +0x10 (bit 2). Wrogi przy obrażeniach < 0 wygasa przez `0x405a00`, a przyjazny przy < 0 kończy pętlę i znika na początku swojego ticka. Efekt `0x413d90` przy zniszczeniu nie jest jeszcze w porcie.

## C-05, B-02: przebijanie (EXE)

`0x416830`: pocisk gracza przegląda 60 aktorów i kończy po pierwszym trafionym. Bez flagi tabeli +0x10 znika (`0x416a67`, `0x405a00`), z flagą zostaje i może trafić znowu w następnym ticku; tornado (typ 10) więc nie znika po trafieniu. Pocisk wroga z flagą też nie znika (`0x4052fe`), ale port tworzy z takich tylko pajęczynę 26 i na razie zostawia jej dotychczasowe znikanie: reakcja bohatera na nią nie jest odczytana (nierozstrzygnięte). `0x405197..0x4051d3`: pocisk wroga pomija bohatera w stanach 4, 5 oraz przy niezerowych +0x36/+0x48 i wtedy leci dalej; port nadal usuwa go przy nietykalności.

## C-06, C-07: przerwa między czarami (EXE)

`0x40af10`: licznik +0x32 rośnie co tick. Bez flagi 0x4c bit 1: gdy licznik > `0x4a6250`, strzał ustawia flagę i zeruje licznik. Z flagą: gdy licznik > 15, flaga znika i licznik się zeruje. `0x4a6250` to pole +8 tabeli `0x49e400` (`0x40ba36`): 8,8,8,1,8,10,8,10,8,8,8,2. Przy trzymanym przycisku okres to 16 + opóźnienie + 1 ticków, czyli 25,25,25,18,25,27,25,27,25,25,25,19; stare 19 i 6 dla czarów 2 i 3 były błędne. Po puszczeniu przycisku `0x40afd5` ustawia licznik 0x309, więc następny strzał jest gotowy po 16 tickach pozy. Tego skrótu port nie ma, bo `CombatWorld` nie zna stanu przycisku. Kolejność zwiększania licznika względem tego wywołania to WNIOSEK z `0x40a4dc`.


## C-08, C-09: czar 5 (EXE)

Blok `0x40bbbb`: globalna przełączka `0x4a6254` wybiera kierunki {0,3,5} lub {1,4,7}, niezależnie od zwrotu bohatera; każdy pocisk typu 9 startuje ze środka x i stopy-25. Prędkość to 4 razy tabele `0x49e388`/`0x49e3a8` (`0x4030c1`): x 0,1,1.4,1,0,-1,-1.4,-1; y -1.4,-1,0,1,1.4,1,0,-1.4. Klatki z pamięci `0x4a614c` po kierunku: mis_8,9,6,3,2,1,4,7. Przełączki port nie zapisuje w stanie gry.


## C-10, C-11: czar 6, typ 7 (EXE)

Rzut `0x40bc50`: typ 7 z przesunięciem połowy szerokości bohatera (35) w kierunku zwrotu, stopy-25, prędkość ±4 (`0x403067`), pole +0x1e = 7. Aktualizacja `0x404d8d`: klatki jak typ 8 (`0x4a61e0` + kierunek, wiek/4 modulo 3). Gdy +0x1e != 0 i budżet == 28, pocisk kopiuje się do wolnego miejsca: kopia ma +0x1e o 1 mniejsze i pełny budżet, a oryginał zeruje +0x1e. Przesunięcie kopii przy szerokości klatki 62: w prawo +54, w lewo -58 (`0x404e33..0x404ee5`, obliczone z rozkazów). C-11: typ 7 ma flagę przebijania i nie ma callbacku, więc trafienie nie ma osobnego efektu poza wspólną obsługą. Kolejność: EXE wstawia kopię do pierwszego wolnego slotu i może ją przetworzyć w tym samym ticku; port dodaje ją po pętli, więc kopia zaczyna ruch ticku następnym (przybliżenie). Bit właściciela kopia ma wyzerowany.


## C-12, C-13: czar 7, głaz typu 11 (EXE)

Rzut `0x40bc7f`: ±35 od środka, stopy-35, prędkość ±5 (`0x402fa1`). Aktualizacja `0x404ae1`: sonda `0x405700` przy obu krawędziach klatki 57x59 (poza mapą = grunt, typ 1 lub flaga 0x20 = grunt ze snapem). Toczy się na ziemi; w powietrzu vx=0 i spada z prędkością 5; po lądowaniu wraca do ±5 według zapisanego kierunku. `0x405830`: komórka o 5 kroków przed nim musi istnieć i mieć typ 0, inaczej wybuch. Wybuch `0x405a70` (także przy wyczerpaniu budżetu): 5 pocisków typu 12 w x i y przesuniętych o to samo losowe -8..7, vx 3*(-5..4), vy -3*(2..5). Typ 12 (`0x404853`): klatka l_rock, vy+1 co drugi tick; ani typ 11, ani 12 nie używają wspólnego testu ściany portu. Dźwięk 0x4a6740, kurz i efekt `0x413d90` nie są jeszcze w porcie.


## C-14, C-15, F-23: czar 9 (EXE)

`0x40bd37`: gdy +0x3c == 0, ustawia je na 500 i zeruje +0x36; wartość 500 działa tylko jako flaga, bo nic jej nie odlicza. Gdy osłona już jest, ten sam czar strzela typem 9 w kierunku zwrotu (+0xc). `0x40a420..0x40a4d2`: przy osłonie cząstki, a co 12. tick globalny kanał 1 maleje o 1 i przy <= 0 osłona znika. Port liczy te 12 ticków od własnego zegara, więc faza jest przybliżona. Trafienie `0x40b4b7`: obrażenia pocisku idą w kanał 1 (minimum 1), bez utraty zdrowia i bez stanu trafienia; dotyczy to też pajęczyny. Woda: `0x40b85a` zdejmuje osłonę graczowi typu 1. C-15: flaga podłoża 0x400 (`0x40b8e0`) zabija bez względu na osłonę, co port już robił. HUD: nie znaleziono odczytu +0x3c w rysowaniu, jedyną oznaką są cząstki, których port jeszcze nie ma. Nierozstrzygnięte: czy cios wręcz wroga (port: 5 obrażeń) przechodzi przez tę obsługę; port na razie nie osłania przed nim. Osłona nie jest zapisywana w stanie gry.
Port ogranicza kanał do 0 przy wygasaniu osłony; EXE mógłby tu zejść na -1 (decyzja portu, złapana przez fuzz).


## C-16, C-17: czar 10, typ 13 (EXE)

`0x40bd87`: 5 pocisków z kątem 360*i/5 w +0x22. Aktualizacja `0x404401`: klatka star_1..4 = (kąt/8)&3 przed dodaniem, kąt += 3, x = środek bohatera + r*cos, y = stopy - 40 + r*sin (40 = połowa wysokości z `0x40a330` przy argumencie 1; 4060b0 to cos, 406100 to sin, co widać po fcos w 0x448794). Promień +0x1e: przy budżecie < 256 rośnie o 5 i kąt cofa się o 2, przy budżecie > 3136 równa się 3200 - budżet, inaczej 64. Typ 13 nie ma testu ściany ani naprowadzania. Dźwięk po rzucie (`0x4447d0`) nie jest podłączony.


## C-18, C-19: czar 11, typ 16 (EXE)

`0x40bdde`: `0x4b0444` = 30 (drżenie ekranu, nie przeniesione), potem 8 pocisków typu 16. Dobór `0x40be17`: kolumna = środek ekranu/64 + losowo -6..5, wiersz = stopy/64 + losowo -4..3; komórka musi być poza mapą lub mieć typ 1, a komórka niżej istnieć i nie mieć typu 1; do 100 prób, po nich strzał powstaje na ostatnim wylosowanym miejscu. Pocisk startuje w (kol*64, wiersz*64), kierunek losowo w lewo lub w prawo, prędkość 5, obrażenia 5. Aktualizacja `0x4048db` jest jak głaz (spada, toczy się), ale z klatką l_rock 27x25, a flaga 0x400 w komórce kończy go od razu. Callback `0x405c20` to tylko efekt, którego port nie ma.


## C-20, C-21: ataki wojownika (EXE)

Tabela `0x49e4c8`, rekordy 14 bajtów: 4 koszty kanałów (kanał = id%4), +8 opóźnienie 8,8,8,10,8,8,8,10,8,8,8,10, +0xa flaga 1,1,1,0,1,1,1,0,1,1,1,1. Gdy flaga = 0 i stan aktora != 0, atak jest odrzucany (`0x40d7a8`). Brak energii: `0x4b0430[kanał]` = 100 i brak ataku; argument 1 (atak 1) nie pobiera kosztu (`0x40d81f`). Atak zapisuje typ, przesunięcia i kierunek do zmiennych `0x4a6258..0x4a6268`, ustawia zamach +0x38 (domyślnie 19), a `0x40dbc0` tworzy pocisk, gdy zamach dojdzie do 0. Ataki (typ, y od stóp, zamach): 0:(24,-25,19), 1:(4,-32,10, x=0), 2:(21,-30,20), 3:(12,0,20), 4:(24,-25,19, argument 7), 5:(20,-35, od razu), 6:(17,-30,20), 7:(18,-3,19), 8: osłona jak czar 9, drugi rzut typ 1, 9:(22,-18,19), 10:(23, pozycja celu lub środek ekranu), 11:(19,0,19). X to połowa szerokości z `0x40c110` w kierunku zwrotu. Atak 0 podaje argument 2. Dla ataku 3 (`0x40dcb8`) pocisk dostaje vy -2*(4..4) i vx 3*5 w kierunku zwrotu oraz drżenie ekranu 5. Port ma na razie tylko dane; ataki to C-22..C-26.


## C-22: cios wręcz, typ 4 (EXE)

Tabela `0x40de56` odczytana jako dane: ataki 0..11 = 40dc88, 40de1d, 40dca0, 40dcb8, 40dc88, 40de1d, 40dd6e, 40dd86, 40de1d, 40ddcd, 40de1d, 40dde2, więc przypisanie `0x40dcb8` do ataku 3 z notatki C-20 jest potwierdzone. Atak 1 (40de1d) nie ma dźwięku ani efektu dodatkowego. Pocisk typu 4 powstaje po 10 tickach zamachu w środku bohatera, 32 px nad stopami, z pozycją z chwili utworzenia; konstruktor `0x403153` daje vy 0 i vx kierunek*0. Aktualizacja `0x40510b` ustawia stały prostokąt 100x90 i nie ma testu ściany; życie 17 ticków (budżet 16, krok 1). Kolizja `0x416830`: |x wroga - x pocisku| < pół szerokości wroga + 50 oraz |stopy wroga - pół wysokości - y| < pół wysokości wroga + 45, oba ściśle. Prostokąt jest wyśrodkowany, więc cios trafia też za plecami i przez ścianę, wbrew dawnemu modelowi portu (zasięg 86 w przód, test `clear`). Bit2 +0x46 = 0 dla typu 4, więc `0x405a00` kończy pocisk po pierwszym trafieniu. Ta sama kolizja dotyczy wszystkich pocisków gracza z ich rozmiarem klatki; pozostałe typy w porcie wciąż mają stałe marginesy 7 i 8 (nie zmieniono w tym zadaniu). Zamach nie jest zapisywany; opóźnienie z tabeli (8) czeka na wybór ataków C-26.


## C-23: ataki wojownika 0, 2, 3 (EXE)

Wspólny kod przed `switch` (`0x4032d7..0x4033b8`) to tylko ruch, wiek i budżet, więc test ściany istnieje wyłącznie w gałęziach typów; typy 4, 21 i 24 go nie mają, potwierdza to C-22. Przesunięcie x to połowa `0x40c110(0)` = 80/2 = 40 w kierunku zwrotu. Typ 24 (`0x402c52`, `0x40347e`): klatki zelman_r/l 65x34, prędkość 8 w kierunku zwrotu. Typ 21 (konstruktor domyślny `0x403106`, aktualizacja `0x403b19`): klatki star_1..4 = (wiek/4)&3, po wieku > 64/5 ticków co tick celuje w środek wroga z prędkością 5. Cel `0x4058e0`: najbliższy wróg mierzony do x i stóp, kwadrat odległości < kwadrat wartości z tabeli `0x49e0ec` (512 dla typu 21). Typ 12 w ataku 3: `0x40dcb8` nadpisuje prędkość konstruktora na vx = 15 w kierunku zwrotu i vy = -8 (`0x4061d0(4,5)` i `(5,6)` mają jedną wartość).
Nierozstrzygnięte lub pominięte: flaga aktora +0x4c bit 2, którą `0x4058e0` wymaga u celu, jest przełączana w stanach wrogów (`0x406ef0` i dalej), a port bierze każdego żywego wroga. Argument 2 ataku 0 trafia do +0x1e pocisku, ale jego użycia nie ustalono. Odrzucenie ataku 3 przy stanie aktora != 0 (`0x40d7a8`), dźwięki, cząstki `0x413d90` i drżenie ekranu nie są podłączone. Trafienia typów 21 i 24 używają w porcie marginesów 7 i 8, nie rozmiaru klatki.


## C-24: ataki wojownika 4-7 (EXE)

Atak 4 to typ 24 z danymi 7. Atak 5 tworzy typ 20 od razu (`0x40d9ea`, y -35). Typ 20 (`0x403c5c`): klatka flameaxe1..4 = min(wiek/5, 3), 99x65, a póki klatka < 3, ruch jest cofany. Typ 17 (`0x40408b`, atak 6): klatki star, 31x31, w parzyste ticki tworzy typ 8 z losowym z 8 kierunków; x i y rodzica plus offset z tabel (0,21,30,21,0,-21,-30,-21 oraz -30,-21,0,21,30,21,0,-21), prędkość rodzica plus offset/2, obrażenia rodzica, budżet 64, bit przebijania +0x46. Typ 18 (`0x403e2d`, atak 7, konstruktor `0x402d2f` z danymi 7 i vx 0): rock_finger 34x62. Gdy budżet = 0xb0 i dane != 0, kopia ma dane-1 i pełny budżet, a rodzic dane 0; kopia stoi o szerokość*3/2 dalej i przeżywa tylko, gdy komórka (x/64, (y+32)/64) istnieje i ma typ 1 lub flagę 0x20 (wtedy drżenie 5). Wysokość kolizji = 62*(256-budżet)/128 przy budżecie > 128, inaczej 62*budżet/128. Typy 17, 18, 20, 21, 24 i 4 używają w porcie rzeczywistego rozmiaru klatki w trafieniu; inne wciąż marginesów.
Niepodłączone: rysowanie wzrostu rock_finger (klatka jest zawsze pełna), drżenie, dźwięki, cząstki. Test ściany typu 8 nie był sprawdzany dla dzieci typu 17.


## C-25: ataki wojownika 8-11 (EXE)

Atak 8 (`0x40da79`): bez osłony ustawia +0x3c=500 i +0x36=0, z osłoną od razu typ 1 w środku, y -25. Atak 9: typ 22, dane 12, bez prędkości (`0x402ce3`). Aktualizacja `0x40387e`: fla_1r..3r 32x29, klatka (wiek/4)%3; komórka na (y+14-1) typu 1 lub z flagą 0x80 kończy pocisk; komórka na (y+14+1) typu 0 bez flagi 0x20 oznacza spadanie o 4; inaczej przy danych != 0 i budżecie < 250 kopia dane-1, pełny budżet, wiek 0, przesunięta o +30 lub -31. Atak 10 (`0x40dadc`): x = środek ekranu albo x celu z `0x4175a0` (najbliższy wróg w promieniu 768 do stóp), y = góra ekranu; przesunięcie względem bohatera liczone przy rzucie. Typ 23 (`0x4035f8`, dane 5): big_bolt1..3, szerokości 23, 35, 29, wysokość 122; przy budżecie <= 120 kopia dane-1 o 122 niżej, z zachowanym wiekiem, oraz iskra typu 8 w kierunku 3 lub 5 (po 50%), jak w typie 17. Typ 19 (`0x403ce1`, atak 11): v_rock10..1 wg budżet*9/6400, 27x25; x = środek bohatera ±64, a = wiek*7, r = a%40, v = r gdy a/40 nieparzyste, inaczej 40-r, y = stopy-(40-v).
Uproszczenia portu: `0x4175a0` wymaga jeszcze flagi +0x4c bit 2 i warunku `0x417210`, którego nie odczytano; port bierze każdego żywego wroga w promieniu. Typ 19 używa kierunku z chwili ataku, EXE bieżącego zwrotu bohatera. Dzieci kopiują się bez aktualizacji w tym samym ticku. Wysokość 40 wzięto z `0x40a330`, jak przy typie 13.


## C-26: wybór ataku wojownika (EXE)

`0x40d680` przekazuje do ataku `0x40d760` słowo `0x4a89f8+0x18`. To to samo pole, które ustawia wybór czaru `0x417690`, więc wojownik i mag dzielą jeden numer i te same warunki odblokowania. Sam atak nie sprawdza odblokowania, tylko koszt, więc w porcie wojownik używa `selectedSpell`, wybieranego tym samym przyciskiem. Odrzucenie ataków 3, 7 poza stanem 0 dalej nie jest przeniesione, a przerwa po ataku wojownika to nadal 10 ticków.

Atak jest też odrzucany, gdy zamach +0x38 trwa (`0x40d782`); port przenosi to w `attack`.


## C-27, C-28: pociski i liczniki ataku w zapisie (port)

To format portu, nie EXE: zapis v14 dopisuje flagę i 10 floatów liczników (przerwa, zamach, oczekujący atak, kierunek, osłona, jej zegar, przełączka czaru 5, cel ataku 10), potem licznik pocisków (najwyżej 2000) i po 16 floatów na pocisk. Starsze wersje wczytują się bez pocisków i bez liczników. `validate` odrzuca nieskończoności, zły typ i indeksy klatek poza tabelami. Oczekujący atak bez pocisku (8) przy trwającym zamachu jest odrzucany.


## A-01, A-02: tabela metod i rozmiary przeciwników (EXE)

Rekord `0x49eab8+(typ-1)*0x18`: prostokąt, aktualizacja, szerokość, wysokość, trafienie, ostatnia metoda. Typ 2: 40f160, 40efe0, 40ef80, 40efb0, 40f320, 40f3a0. Typ 3: 407170, 406ec0, 406e60, 406e90, 407370, 4073f0. Typ 4: 40ebe0, 40e810, 40e7b0, 40e7e0, 40ee10, 40ef60. Typ 5: 40e440, 40def0, 40de90, 40dec0, 40e6f0, 40e790. Typ 6: 40a020, 409cc0, 409c60, 409c90, 40a260, 40a2e0. Pętla po 60 slotach aktora co 0x54 od `0x4a8a60`; `0x416790` pomija typy 0, 1 i 7 (bohaterowie). Punkty za pokonanie: tabela `0x49ec0c` wg typu: 2:75, 3:50, 4:150, 5:200, 6:100, 8:10000, 9:10000, 10:20000, 11:20000, 12:100000; port ich jeszcze nie dolicza.
Metody rozmiaru zwracają stałe: typ 2 64x25, typ 3 44x54, typ 4 92x105, typ 5 96x90, typ 6 64x32. Pozycja aktora to środek x i stopy y, port trzyma lewy górny róg, więc odejmuje szerokość/2 i wysokość przy tworzeniu.


## A-03, A-04: typ 2 (EXE)

Aktualizacja `0x40efe0` ma stany 0, 4 i 6. Stan 0: 1 px na tick; idzie, gdy `0x415980`/`0x415ae0` (arg 1) i `0x415ce0` (arg +32/-32) pozwalają, inaczej zmienia kierunek. Sonda ciała: x środka +- (1 + szerokość*3/8 = 25), trzy wiersze: stopy, stopy-25, stopy-12; każda komórka musi istnieć i mieć typ 0, a `0x416060` (blokada, jeszcze nie odczytana w całości) zwrócić 0. Sonda gruntu: wiersz (stopy+1)/64, x +-32 +- 8; poza mapą, typ 1 lub flaga 0x20 = grunt. Typ 2 nie ma grawitacji. Stan 4 (po śmierci, `0x40f320`): 750 ticków, potem `0x415460` wraca do komórki startowej z pełnym HP i losowym kierunkiem; stan 6: 100 ticków bez ruchu i bez flagi celu, potem 0. A-04: typ 2 nie ma własnego ataku, zadaje tylko wspólne obrażenia kontaktowe 5. Port: w czasie stanu 6 pomija kontakt (decyzja portu, nieodczytane), nowych liczników nie zapisuje (A-17), a `kills` liczy obecnie martwych.


## A-05, A-06: typ 3 (EXE)

Uwaga: aktualizacja typu 3 to `0x406ec0`, a nie `0x4090c0` (to typ 8) z opisu zadania. `0x415460` po ustawieniu pozycji i kierunku (kolumna >= szerokość/2: lewo, inaczej prawo) woła ostatnią metodę tabeli przez `0x4150b0`, dla typu 3 jest to `0x4073f0`: stan 7, stopy = wiersz*64 + 54. Stan 7: gdy |x - x bohatera| < 256 i któryś z punktów bohatera (góra, środek, stopy) leży w [stopy-64, stopy+1) (`0x416ee0`), stan 0, kierunek wg parzystości zegara `0x4b2438`, stopy +32, licznik 20, bit 3 +0x4c zgaszony. Stan 0: licznik 20 przełącza bit 3; y -2 przy zapalonym, inaczej +2; x +-4 gdy sonda ciała z argumentem 64 (x +-80) wolna, inaczej zmiana kierunku. Śmierć `0x407370`: stan 4 na 1125 ticków, potem stan 6 na 99 ticków i znów `0x4073f0`. A-06: typ 3 nie ma własnego ataku, tylko kontakt.
Port: wysokość bohatera 49 zamiast `0x414ff0(0)`, kierunek po przebudzeniu losowy zamiast parzystości zegara, brak kontaktu w stanie 7 i 6 (nieodczytane), liczniki bez zapisu (A-17).


## A-07, A-08: typ 4 (EXE)

Aktualizacja `0x40e810`. Stan 0: 1 px na tick, gdy `0x415980`/`0x415ae0` (arg 1) i `0x415ce0` (+-32) pozwalają, inaczej zawraca. Po udanym kroku, gdy zegar > +0x32, bohater jest na poziomie (`0x416ee0`), a odległość w kierunku patrzenia mieści się w [64, 320): stan 9 na 29 ticków. Stan 9: przy liczniku 1 pocisk typu 2 (x +-23, y -52), przy 0 +0x32 = zegar + 100 + [-20, 20) i stan 0. Trafienie `0x40ee10`: przy HP <= 0 pięć pocisków typu 2 (x 0, y -32), vx = {-2,-1,0,1,2}*2 z `0x49e600`, vy = {0,-1,-2,-1,0}*2 z `0x49e5ec`; stan 4 na 1125 ticków. Stan 4 przywraca HP z `0x49ebd8` (`0x415090`) bez resetu pozycji, kierunek losowy, stan 6 na 40 ticków, potem 0. Brak grawitacji.
Port: pociski typu 4 traktuje jako wrogie, co wynika z właściciela, ale bit +0x46 nie został potwierdzony; dźwięki `0x4a6768`/`0x4a676c` i warunek `0x417210` pominięte; odłamki zabitego w pętli pocisków pojawiają się tick później; liczniki bez zapisu (A-17); wysokość bohatera 49 jak przy typie 3.


## A-09, A-10, A-11: typ 5 (EXE)

Uwaga: opisy zadań były błędne. `0x40e810` to typ 4; typ 5 to `0x40def0`. Metody aktualizacji `0x40def0` i trafienia `0x40e6f0` nie wołają `0x402a30` ani nie tworzą aktorów (`0x413d90` to cząstki), więc typ 5 nie rzuca i nie rodzi szkieletów tym kodem. Stan 0: 2 px na tick przy sondach (2, +-32); blokada: stan 11 na 75 ticków. Po kroku, gdy zegar > +0x32, bohater na poziomie i odległość w [64, 256): stan 10, licznik 192. Stan 10: licznik -4 na tick; <= 0: +0x32 = zegar + 35, stan 0; inaczej 4 px, a przy blokadzie zmiana kierunku i licznik 0. Stan 11: licznik do 0, stan 0 i zmiana kierunku. Śmierć: stan 4 na 1125 ticków, potem pełne HP w miejscu, losowy kierunek, stan 6 na 39 ticków.
Port: dźwięki, cząstki i klatki stanów pominięte; liczniki bez zapisu (A-17).


## A-12, A-13: typ 6 (EXE)

Aktualizacja `0x409cc0` (nie `0x409730`). Stan 0: 1 px na tick przy sondach (1, +-32), blokada zmienia kierunek. Po kroku, gdy zegar > +0x32, bohater na poziomie i odległość w [64, 256): stan 9 na 79 ticków. Stan 9: przy liczniku 1 pocisk typu 3 (x +-16, y -8), przy 0 +0x32 = zegar + 50 + [-20, 20). Śmierć `0x40a260`: stan 4 na 600 ticków, potem `0x415460` (powrót na start, pełne HP), losowy kierunek, stan 6 na 100 ticków. Brak grawitacji.
Port: dźwięk `0x4a6764` i cząstki pominięte, pocisk wrogi jak przy typie 4, liczniki bez zapisu (A-17).


## A-14: kontakt (EXE)

`0x416ac0` nie rozróżnia typów przeciwnika: bez osłony +0x3c przekazuje stałe 5 do `0x40b5b0` lub `0x40d610`. Odrzuca stany bohatera 4 i 5 oraz niezerowe +0x36. Dotyczy tylko aktorów z bitem 2 w +0x4c; bit jest kasowany w stanach 4 i 6, więc ukryty przeciwnik nie zadaje kontaktu (to potwierdza wcześniejszą decyzję portu). Nietoperz w stanie 7 ma bit ustawiony, ale w porcie każda pozycja kontaktu mieści się w jego strefie budzenia.
Prostokąt: |x wroga - x bohatera| < W wroga/2 + W bohatera/4, |środek y wroga - (stopy bohatera - H/2)| < H wroga/2 + H bohatera/4. Bohater 1: `0x40a300(0)` = 70, `0x40a330` = 75 lub 80; bohater 2: `0x40c110(0)` = 80, `0x40c140` = 75 lub 120 (argument wysokości nie został odczytany). Port używa nadal 13 i 24 wokół prostokąta 32x50: niezgodność otwarta jako A-14a.


## A-14a: prostokąt bohatera (EXE)

Oba wywołania `0x416ac0` podają `edx=0` przed metodą wysokości, więc bohater 1 ma 70x75, a bohater 2 ma 80x75 (`0x40c110(0)`, `0x40c140(0)`). Margines x to W/4 = 17 (bohater 2: 20), margines y to 75/4 = 18, środek y bohatera to stopy - 37; pętla kontaktu nie ma testu ścian. Port wylicza stopy jako y + 49, jak `GameSession.feetY`. `CombatWorld.update` nie wie, która postać jest aktywna, więc używa 17 dla obu: dla bohatera 2 margines jest o 3 px za mały. Sonda poziomu `0x416ee0` używa teraz wysokości 75 zamiast 49.


## A-15: reakcje na trafienie (EXE)

Metody trafienia typów 2 (`0x40f320`), 3 (`0x407370`), 4 (`0x40ee10`), 5 (`0x40e6f0`) i 6 (`0x40a260`) odejmują obrażenia od +0x20 i nic więcej, dopóki HP > 0: bez odrzutu, ogłuszenia i zmiany kierunku. Przy HP <= 0 ustawiają stan 4 z licznikiem odrodzenia (750, 1125, 1125, 1125, 600), cząstki `0x413d90`, a typ 4 dodatkowo pięć pocisków. Zwracają 1, co w `0x416ac0` dolicza punkty `0x49ec0c` do `0x4a89fc`.
Port: cząstki pominięte; punktów za pokonanie nadal nie dolicza (`GameSession.totalScore` liczy tylko przedmioty).


## A-16: klatki typu 5 (EXE)

`0x40e440`, komórka 96x90. Stan 4: kolumna 0, wiersz 3. Stan 0: t = `0x49e5c0[+0x30]` = {0,1,2,3}, klatka co 6 ticków; prawo: kolumna 5-t, wiersz 0, lewo: kolumna t, wiersz 1. Stan 10: t = 5 z `0x49e5b8`: prawo kolumna 0 wiersz 0, lewo kolumna 5 wiersz 1. Stan 11: +0x30 = bit 5 licznika, t = {3,2} z `0x49e5b0`; prawo kolumna 3-t, lewo t, wiersz 2. Stan 6: kolumna `0x49e590[8 - licznik*8/40]` = {0,1,0,1,0,1,2,3,3}, wiersz 3.
Port rysował typy 2-6 ze starymi przesunięciami sprzed A-02; teraz komórka leży dokładnie na prostokącie aktora (EXE rysuje przy środku x i stopach). Pozostałe typy mają nadal przybliżone cykle: A-16a..d. Rysowania nie sprawdzono na ekranie.


## A-16a, A-16d: klatki typów 2 i 6 (EXE)

`0x40f160` i `0x40a020`, szerokość komórki 64. Kolumna: prawo t, lewo 9-t (baza 0x280 = 10 komórek, a t staje się -t-1). Stan 0: t = {0,1,2,1} z `0x49e614` (typ 2, co 8 ticków) i `0x49e3e4` (typ 6, co 6 ticków), wiersz 0. Stan 6: kolumna 5 - licznik*5/100, wiersz 1. Stan 4: prostokąt pusty, nic nie jest rysowane. Typ 6, stan 9: t = `0x49e3f4[licznik*3/80]` = {4,3,0}, wiersz 0. Rysowania nie sprawdzono na ekranie.


## A-16b, A-16c: klatki typów 3 i 4 (EXE)

Typ 3 `0x407170`, komórka 44x54. Stan 4: pusto. Stan 7: x = 3W, y = 0. Stan 0: t = {0,2,0,2} z `0x49e3c8`, co 5 ticków; prawo x = tW, lewo x = 452 - (t+1)W, y = 0. Stan 6: n = 5 - licznik*5/100, x = nW, y = H dla n < 4, inaczej 0. Baza lewej strony 0x1c4 = 452 nie jest wielokrotnością 44: to wartość z kodu, nie uproszczenie.
Typ 4 `0x40ebe0`, komórka 92x105 (nie 90, jak zakładał port). Stan 0: t = {0,1,2,3} z `0x49e5d0`, co 8 ticków; prawo kolumna 5-t wiersz 0, lewo kolumna t wiersz 1. Stan 9: t = `0x49e5e0[licznik*3/30]` = {5,4,5}, te same wzory. Stan 4: kolumna 0, wiersz 3. Stan 6: kolumna 4 - licznik*3/40, wiersz 3. Rysowania nie sprawdzono na ekranie.


## A-17: zapis stanów AI

Zapis w wersji 15 dopisuje na końcu 8 liczb na przeciwnika: odrodzenie, ukrycie, flagi wiszenia, zawieszenia i wznoszenia, licznik trzepotu, pauzę oraz zegar animacji. To format portu, nie EXE. Zakresy walidacji wynikają z liczników EXE (1125, 100, 20, 75 ticków). Zapisy wersji <= 14 nie mają tych pól: przeciwnik martwy w takim zapisie nie ma licznika odrodzenia i pozostaje martwy do końca poziomu.


## A-18: bramka Huawei 0.37

Automatyczne testy na urządzeniu: 98/98 (`analysis/huawei-037-device-tests.txt`). Pierwsze uruchomienie zatrzymał test drabiny na mapie 0; po dodaniu nietykalności na czas testu przechodzi, co wskazuje na przeciwnika trafiającego bohatera przy większym zasięgu kontaktu z A-14a. Nie jest to zmiana zachowania drabiny. Testy nie oceniają wyglądu klatek przeciwników.


## B-10: robak `0x409730` (częściowo)

Stan 0: 3 px na tick przy sondach (3, +-32), blokada natychmiast zmienia kierunek. Po kroku, gdy zegar > +0x32, bohater na poziomie i odległość w [128, 384): stan 9 na 79 ticków. Stan 9: przy liczniku 60 pocisk typu 25 (x +-W/2, y -15), przy 0 +0x32 = zegar + 50 + [-20, 20). Port przejął przerwę, warunek poziomu (bez testu ścian), natychmiastowy zwrot i brak początkowego opóźnienia.
Nierozstrzygnięte: szerokość i wysokość `0x409630`/`0x4096b0` to prostokąt bieżącej klatki ANM (`0x401e60`), więc sondy ciała portu pozostają przybliżone (160x40). Śmierć `0x409b50`: stan 4, licznik 750000 gdy `0x4b046c % 10 == 0`, inaczej 750 ticków, potem powrót na start i stan 6 na 100. Znaczenie `0x4b046c` (zapis przy `0x412c9d`) nie zostało odczytane, więc port nie odradza robaka.

## B-10: death/return lifecycle, 2026-11-11 (EXE, partial)
Revalidated409b96..409bb7: global4b046c modulo10 chooses750000 ticks when zero, otherwise750. Its meaning is proven by loader412c9d writing requested level number, already used by campaign4156dc and documented chapter reset. GameSession now passes parsed level number into CombatWorld; old constructor defaults1 for synthetic tests.409782..4097d6 decrements death delay, calls415460 with original spawn coordinates, randomizes direction and enters state6 for100 ticks. Port reuses respawn/hidden fields; hidden worm skips movement/contact and retains Dead animation, as original state6 does not select a new animation. Save format15 unchanged; type9 validation permits original map-specific delay (10000 seconds on boss map), with stricter limits for ordinary foes. Existing pre-change dead saves with timer0 remain dead (no fabricated retroactive delay).
Still partial: dynamic ANM frame-sized body probes, exact falling and particles, full boss lifecycle comparison and manual battle remain unverified. Uniform nominal clock still differs from original hardware pacing. New BossTest covers both map-delay branches, return position/health, hidden inactivity/contact, long-timer save and excessive-timer rejection.

## B-11/B-12 minotaur special state correction (EXE, partial), 2026-11-11
408c27..408cb0 state12 calls408ef0: this selects random column1..width-2 and floor row2..height-2 until cell type1 with type0 above, then relocates actor center tocol*64+32 and feet torow*64-1. It does NOT summon actors;413d90 is visual particles. Earlier TODO descriptions of summoning were incorrect. State12 resets special timer100..1299 (408c87..408c96) and attack timer5 then calls helper once, leaving4 ticks. Initialization408e30..408e53 uses special100..299 and attack100..499.408e70 confirms79-tick cast and attack reset100..499. Port now shares verified teleport selector with other bosses and random cooldown range, instead of fixed3 seconds. Existing checkpoint15 supports minotaur special fields with no layout change. Exact original falling, frame-sized collision probes, effects and complete death/return remain open.

## B-12 minotaur death/return (EXE, partial), 2026-11-11
408d76..408d97 chooses750000 ticks when mapNumber modulo10==0, otherwise750, same as worm.40885a..4088ae decrements death counter, calls415460 to restore spawn/health, randomizes direction and enters state6 for100 ticks.4088c9..408903 has no motion/contact and retains Dead animation. Port extends existing lifecycle to type10, expands type-specific checkpoint15 counter validation and renders Dead during hidden phase. Entering state4 replaces state9/state12, so attackTime and pending special state are cleared for bosses9/10 when killed. No new save layout. Partial B-12: original fall/patrol and variable ANM collision geometry remain open; visual death particles not implemented.


### B-12: kierunek minotaura podczas ataku (2026-11-11)
EXE `0x408a85..0x408aae`: w każdym kroku stanu 9 pobierany jest bohater (`0x4151b0`), porównywane środki x i ustawiany kierunek. Przy x bohatera <= x bossa kierunek 6 (lewo), inaczej 2 (prawo). Nie jest to jednorazowy wybór przy wejściu do stanu. `0x408b49..0x408b62` używa tego kierunku do strony utworzenia salwy. Port poprawiono; BossTest sprawdza zmianę strony podczas jednego castu, równe środki i położenie salwy. Nadal otwarte: dokładne sondy ANM/spadanie oraz rozdzielenie globalnego timera ataku `0x4a624c` od lokalnego `+0x32` (ten drugi jest ustawiany przy końcu animacji na zegar+50+[-20,20), `0x408af3..0x408b0a`). Nie utożsamiać tych dwóch timerów.


### B-12: planowanie następnego ataku minotaura (2026-11-11)
EXE `0x408e8e..0x408ece`: pomocnik patrolu odejmuje globalny `0x4a624c`; przy wyzerowaniu ustawia stan9/licznik79 i od razu losuje następne100..499 kroków. Stan9 nie wywołuje tego pomocnika. Koniec animacji `0x408af3..0x408b0a` ustawia inne pole, lokalne+0x32, nie globalny licznik. Usunięto błędne ponowne losowanie globalnego czasu na końcu castu; losowanie następuje przy wejściu, czas jest zamrożony w trakcie. Zapis v15 już przechowuje attackCooldown, format bez zmian. Nadal PORT/częściowo: licznik reprezentowany per Foe (oryginał globalny), odliczanie przy zablokowanym ruchu nie jest jeszcze wierne. Lokalnego+0x32 nie odtwarzamy jako osobnego pola; jego dalsze użycie wymaga analizy. Nie uznawać B-12 za ukończone.


### B-12: timer ataku tylko po kroku patrolu (2026-11-11)
EXE `0x40896c..0x40899d` i `0x4089fb..0x408a2c`: najpierw podparcie, potem wolna sonda boczna, przesunięcie o3px i dopiero pomocnik `0x408e70`. Przy ścianie zawraca bez pomocnika; bez podparcia przechodzi w stan3 bez pomocnika. `0x408e8e..0x408ea4` nie zmienia licznika równego0; wyzwolenie wymaga dodatniego licznika, który właśnie wygasł. Port wiąże odliczanie/wyzwolenie z udanym krokiem przy podparciu. Nadal korzysta z uproszczonych sond i stanów ruchu, więc nie jest to pełne odtworzenie patrolu.
Regresja testu: wcześniejsze BossTest wymuszało start przez attackCooldown=0; EXE jawnie omija wtedy pomocnik. Fixture salwy ma teraz dodatnie .001s, wygasające w kroku .001s. Dodano osobny test bezczynnego zera, ściany, powietrza i dwóch kolejnych kroków do wyzwolenia.


### B-12: stan spadania minotaura (2026-11-11)
EXE `0x4089da..0x4089e4` / `0x408a69..0x408a73`: brak podparcia w stanie0 ustawia stan3 i kończy aktualizację, bez ruchu na wejściu. `0x408bc0..0x408c22`: stan3 wybiera FallLeft/Right, zwiększa stopy y o4, sprawdza `0x415ce0`, przy podparciu wraca do0 i wyrównuje stopy przez `0x415e20` do ((y+1)/64)*64-1. Bez przyspieszenia i ruchu bocznego. Stan9 nie wykonuje tej grawitacji.
Port: dodatnie vy=300 reprezentuje stan3 i korzysta z istniejącego zapisu v15; brak ruchu na wejściu, potem4px/krok75Hz. Przy lądowaniu vy=0, odrodzenie też zeruje marker spadania. Podparcie ma dwie sondy środka±width/8 i reguły footing (typ1/flaga0x20/poza mapą). Nadal używa stałej szerokości90 zamiast rozmiaru bieżącej klatki ANM. Stare zapisy z dodatnim vy minotaura są interpretowane jako stan3, prędkość następnego kroku jest normalizowana do4px; ich poprzednie przyspieszenie portu nie jest zachowywane. Nie zmieniono formatu zapisu.


### B-12: geometria bieżącej klatki ANM (2026-11-11)
EXE `0x408710..0x408763` (arg1): szerokość prostokąta bieżącej klatki z `0x401e60`, nie stała90. `0x4087a0` analogicznie wysokość. `0x408b29..0x408b62` pobiera szerokość(arg1), a `0x408b92..0x408b9c` używa jej połowy do miejsca salwy. Przy Kick114 daje57 zamiast45. Sondy wspólne `0x415980`/`0x415ae0` i `0x415ce0` używają geometrii klatki.
GameSession wczytuje ANM minotaura z archiwum użytkownika; wymiary arkusza waliduje dekoder PCX. Foe przechowuje referencję ANM, a bodyWidth/bodyHeight nie zmieniają stałej kotwicy x/y, by nie przesuwać postaci przy zmianie klatki. Sonda ściany: środek+dir*(3+width*3/8), stopy/głowa/połowa; podłoże środek±width/8. Rysowanie minotaura i sondy próbkują tę samą klatkę z zegara animClock (zapis v15) albo z postępu ataku. Reset zegara przy zmianie sekwencji jest implementacją portu, bez pełnego porównania kolejności `0x401d80`; dokładna faza animacji pozostaje do weryfikacji.
Nadal otwarte: blokada kabin wind w sondzie ściany, oryginalna losowa decyzja na krawędzi, globalny licznik zamiast per Foe, dynamiczne prostokąty kontaktu/trafień (te nadal stałe), pełna zgodność faz animacji. Fallback stałych wymiarów w testowych CombatWorld bez podpiętego ANM nie jest ścieżką produkcyjną GameSession.


### B-12: ściany i losowanie przy krawędzi (2026-11-11)
EXE prawa gałąź `0x40898b..0x4089d8`, lewa `0x408a1a..0x408a67`. Przy wolnej sondzie robi3px kroku, potem helper ataku; przy ścianie od razu ustawia przeciwny kierunek (bez timera zwrotu). Następnie sprawdza podparcie w przesunięciu±32 względem nowej pozycji i kierunku gałęzi wejściowej. Gdy brak podparcia, random(999)<10 ustawia kierunek przeciwny do gałęzi, niezależnie od wcześniejszego zwrotu ścianą. To nie blokuje kroku ani nie gwarantuje unikania urwiska.
Port ma osobną gałąź ruchu minotaura, bez turnCooldown i automatycznej blokady krawędzi. Sonda po ruchu zachowuje szerokość klatki patrolu sprzed wyzwolenia ataku. Losowanie krawędzi odbywa się po helperze ataku. Testy z ziarnami0 i14 pokrywają oba wyniki (Java RNG daje672 i2 z nextInt999), zejście z urwiska i dwa zwroty ścianą w kolejnych krokach. Sekwencja RNG nie jest zgodna bitowo z oryginalnym generatorem — odtworzono zakres i warunek.
Nadal do sprawdzenia: kierunek/faza na pierwszym kroku wejścia w stan9, blokada wind, wspólne globalne timery i lokalne+0x32, dynamiczne prostokąty obrażeń.


### B-12: wspólne zegary minotaurów (2026-11-11)
W pełnym odczycie wszystkie referencje do `0x4a624c` i `0x49e3e0` dotyczą minotaura: inicjalizacja `0x408e3f`/`0x408e53`, patrol `0x408924..0x40893c`, helper ataku `0x408e8e..0x408ec9`, teleport `0x408c96..0x408ca8`. To dwa globalne zegary współdzielone przez instancje tego typu, nie pola aktora ani wspólne zegary wszystkich bossów. Każdy kwalifikujący się aktor odejmuje zegar w kolejności aktualizacji; wyzerowanie specjalnego zegara tylko przy przejściu z wartości dodatniej. Teleport jednego resetuje obie wartości dla wszystkich. Ostatnia inicjalizowana instancja ustala początkowe zegary.
Port współdzieli zegary w obrębie CombatWorld. Ich kanoniczny zapis jest w istniejących polach pierwszego minotaura, nawet po jego śmierci; pola pozostałych są lustrzanymi kopiami. Nie dodano nowych danych, format pozostaje v15. Stary zapis z kilkoma różnymi parami przyjmuje parę pierwszego minotaura i synchronizuje na pierwszej aktualizacji; oryginalne55 map mają tylko jedną instancję typu10, więc ten wybór migracji dotyczy wyłącznie niestandardowych/testowych układów. Nie kopiujemy attackTime/pending — to stany poszczególnych aktorów.
Testy PC: wspólne wygaśnięcie na drugiej instancji, synchronizacja, specjalne wygaśnięcie/teleport, nieaktywny zegar0, martwy właściciel pamięci, zapis w pliku v15 i normalizacja dawnych wartości per instancja. Pełny test-all wykonano na końcowym kodzie silnika; po dodaniu asercji plików ponowiono kompilację i cały BossTest osobno. Pozostałe ograniczenia B-12: kabiny wind, lokalne+0x32, dynamiczne prostokąty obrażeń, dokładna faza/kierunek wejścia w atak i porównanie wizualne.


### B-12 / A-14a: kontakt to inne wymiary niż sondy ruchu (2026-11-11)
`0x416b93..0x416bb4` podaje edx=0 do szerokości/wysokości przeciwnika przez `0x414fa0`/`0x414ff0` (dispatch przekazuje argument bez zmiany). Minotaur `0x40874b..0x408763`: arg0 zwraca stałe106, arg1 szerokość ANM. `0x4087a0` zwraca wysokość ANM bez rozróżnienia argumentu. Kontakt używa zatem stałego W106 i zmiennego H klatki, nie90x118 ani zawsze wymiarów ANM. Środek pionowy = stopy - H/2. Warunki w `0x416bcc..0x416c00` są ostre (<), z marginesem bohatera W/4 i H/4.
Port dodaje osobne contactWidth/contactHeight. GameSession przekazuje wizard do CombatWorld.update; margines x maga17, wojownika20 według wcześniejszego odczytu70/80px. Stary overload3argumentowy pozostaje magiem dla testów/zgodności wywołań. Nie zmieniono zapisu.
PC i Huawei sprawdzają stałe106 mimo węższej klatki90, wysokość klatki117; PC ponadto kontakt przy wysokiej129 i brak przy niższej117 dla tej samej pozycji bohatera. Graniczna pozycja przy typie2 rozróżnia margines maga i wojownika. Prostokąt trafiania pociskami nadal stary — nie utożsamiamy go z kontaktem. Reakcja osłony przy kontakcie pozostaje niepełna względem gałęzi `0x416c06..0x416d02`.


### B-12: trafienie pocisku w minotaura (2026-11-11)
Friendly projectile wywołuje `0x416830` z `0x405347`. `0x4168b0..0x4168c7`: kwalifikacja typu przez `0x416790` (poza0/1/7), odrzucenie stanu4, bez testu bitu kontaktu ani stanu6. `0x4168cd..0x416903` pobiera W/H(arg0), połowy oraz środek stopy-H/2. `0x416906..0x41693a` porównuje ostro odległości integerowe z sumami połówek przeciwnika i pełnych wymiarów pocisku. Dla minotaura W106, H ANM; pocisk1 ma65x34, więc granica pozioma to53+32=85, a84 trafia.
Port dodaje osobną ścieżkę minotaura: W106/H z klatki, kotwica stóp i rozmiary pocisku dla wszystkich jego typów. Nie dodaje ochrony fazy6; Dead w tej fazie daje H73, ale W(arg0) pozostaje106. hp<=0 wyklucza stan śmierci. Pozostałe typy przeciwników nadal mają dotychczasową ścieżkę geometrii — ich oddzielne funkcje wymiarów wymagają sprawdzenia przed rozszerzeniem. Nie odtworzono jeszcze cząstek ani punktów za zabicie z dalszej części `0x416959..0x416a64`.


### C-31: osłona przy kontakcie i zapis v16 (2026-11-11)
EXE `0x416c06..0x416d02`: osłona omija obrażenia bohatera i wywołuje handler trafienia przeciwnika. Mag konstruuje typ5/damage5 (`0x416c40`), wojownik typ1/damage5 (`0x416c73`). `0x4167d0` rozpoznaje bossów8..12; dla nich `0x416c8b..0x416c99` zastępuje damage przez globalTick%2. Zwykły przeciwnik otrzymuje5 co kwalifikujący kontakt. Brak ustawiania ochrony bohatera w tej gałęzi; dotychczasowa odporność bohatera blokuje cały kontakt na wejściu funkcji. Typ5 maga jest odrzucany przez odporność ognistego bossa, typ1 wojownika nie.
Port prowadzi contactClock modulo4 w krokach75Hz, używa parzystości do bossów, a hitFoe obsługuje obrażenia/śmierć/odporności. Śmierć przerywa dalszą aktualizację aktora w tym kroku. Zegar jest lokalny dla mapy, nie odtworzono absolutnej fazy globalnego zegara EXE pomiędzy mapami; odtworzono naprzemienną regułę i zachowanie po zapisie. Dźwięk co4kroki i punkty za zabicie pozostają otwarte.
RunState v16 dopisuje jeden float contactClock za danymi AI. Odczyt1..15 daje0; v16 wymaga skończonego zakresu[0,4). Capture/restoreCombat zapisują fazę. v15/v14 sprawdzone osobnymi fixture plikowymi, starsze migracje nadal przechodzą. Stare APK czytające najwyżej15 nie odczytają nowego zapisu16. Bieżący runner telefonu zachowuje wcześniejszy checkpoint użytkownika.


### W-23: punkty za pokonanie i zapis v17 (2026-11-11)
Tabela int32 `0x49ec0c` odczytana z sekcji PE: [0,0,75,50,150,200,100,0,10000,10000,20000,20000,100000]. Indeks to typ aktora. `0x416963..0x416996` (pociski) i `0x416cc0..0x416cfc` (kontakt osłony) doliczają nagrodę, gdy handler trafienia zwróci zabicie. To osobny narastający wynik, nie liczba aktualnie martwych aktorów.
VitalStats.reward udostępnia tabelę; hitFoe dodaje punkty wyłącznie przy przejściu żywy->martwy. CombatWorld.defeatScore przeżywa odrodzenie; GameSession.totalScore dodaje go do skarbów i bankedScore. Advance bankuje całość i nowa mapa zaczyna z defeatScore0. PORT: limit100000000 utrzymuje przyjęty wcześniej zakres walidacji wyniku, nie jest odczytem limitu EXE.
RunState v17 dopisuje int defeatScore po contactClock v16. Odczyt1..16 daje0, bez wnioskowania nagród z kills (nie pozwala ustalić liczby wcześniejszych odrodzeń). v16 fixture potwierdza zachowaną fazę osłony i0 punktów, v17 round trip175 i odrzucenie wartości ujemnej/>100000000. V15 fixture BossTest dostosowane przez usunięcie obu nowych pól z końca pliku.
Pełny test-all PASS na końcowym kodzie silnika. Po dopisaniu dodatkowych asercji migracji/bankowania ponowiono kompilację RunStateTest i SessionTest oraz oba zestawy; SessionTest wymaga argumentu Gnomes.dat (pierwsza dodatkowa próba bez argumentu została poprawiona). Dowody poniżej i w raportach.


### B-12: kabiny wind w sondzie bocznej (2026-11-11)
EXE `0x41607b..0x416092` wywołuje W/H(arg0), więc dla minotaura W106, H bieżącego ANM. `0x41613e..0x416190`: tylko kabiny typu2, y>=stopy-H i y<stopy-5; kierunkowa odległość środka kabiny od środka aktora w[0,W/2+32). Dla minotaura górna granica to85. Pozycje poza tym przedziałem lub za plecami nie blokują. `0x415980`/`0x415ae0` sprawdzają tę funkcję po wolnych sondach kafelków.
Lift.blocksSide rozszerzono o W/H z zachowaniem dotychczasowego wywołania bohatera. CombatWorld otrzymuje referencję do LiftWorld sesji po jego utworzeniu; minoWall używa jej po testach kafelków. Nie ma drugiej symulacji ani nowych danych zapisu. Restore zmienia ten sam obiekt wind, więc ich odtworzone pozycje od razu wpływają na ruch. Testy PC: granice85/head/feet-5, tył, wysoka/niska klatka, ruch kabiny i jej odtworzenie. Nadal nie odtworzono pełnej jazdy minotaura na windzie, o ile osobna analiza potwierdzi takie wywołanie.


### U-11 / B-12: polecenia FRAME/PAUSE/LOOP (2026-11-11)
Kompilator ANM `0x401b0d..0x401b87`: FRAME emituje instrukcję1; obecny argument po przecinku emituje oddzielną instrukcję2(PAUSE). Bez argumentu nie ma PAUSE. Brakująca nazwa klatki omija FRAME i jego PAUSE (`0x401b04..0x401b0b`). LOOP emituje3 (`0x401bea..0x401bfe`). `0x401fc0` wykonuje dokładnie jedną instrukcję na wywołanie: FRAME wybiera klatkę i przesuwa IP; PAUSE najpierw ustawia licznik, następne wywołania dekrementują, IP przesuwa się przy0; LOOP ustawia IP0, ale nie zmienia wybranej klatki w tym samym kroku. `0x401dd5..0x401e00` resetuje IP/licznik przy zmianie sekwencji, nie przy ponownym wywołaniu tej samej.
FRAME z pauzą N utrzymuje klatkę przez N+2 wywołania do następnego FRAME; bez pauzy przez1. LOOP dodaje jedno wywołanie trzymające ostatnią klatkę. Walk minotaura: granice0,11,22,33 i powrót przy45, nie0,9,18,27/36. Kick: pierwsza klatka do32.
AnmAnimations.sampleNative odtwarza ten rozkład i pomija nierozwiązane FRAME jak kompilator. sample pozostaje historycznym modelem czasu dla pozostałych odbiorców, by nie sugerować ich przetestowania. Minotaur używa sampleNative w rysowaniu/sondach/trafieniach. Testy granic skorygowano zgodnie z nowym dowodem. Zapis v17 bez nowych pól: animClock pozostaje liczbą kroków przeliczoną na sekundy.
Nadal niepełne: port wyprowadza sekwencję minotaura ze stanu, więc wejście/wyjście ze stanu9 lub zmiana kierunku może wybierać animację o krok wcześniej niż kolejność EXE. Explicit PAUSE/eventy i pozostałe ANM nie są objęte tą poprawką. Non-loop po końcu utrzymuje ostatnią klatkę jako bezpieczna interpretacja portu; nie udowodniono wszystkich sentinelów oryginalnego strumienia.


### B-12 / U-11: wybrana sekwencja niezależna od stanu (2026-11-11)
`0x40898b..0x4089d8` wywołuje helper, a potem kończy gałąź0; helper `0x408ea6..0x408ec9` zmienia stan na9/licznik79, ale nie wybiera Kick ani kierunku bohatera. Dopiero następne wywołanie stanu9 `0x408a85..0x408ada` kieruje ku bohaterowi i wywołuje401d80. Analogicznie stan0->3 kończy się po ustawieniu stanu, a Fall wybierane jest przez następny stan3. Lądowanie w408c10 ustawia0 po wybraniu Fall, więc Walk dopiero w kolejnym kroku. Koniec9 ustawia0 po wyborze Kick i także zachowuje je przez ten krok. Śmierć wybiera Dead w aktualizacji stanu4 (`0x408848..0x408855`), nie w handlerze trafienia. Stan6 nie wybiera nowej animacji.
Foe.minotaurAnimation zachowuje wybraną sekwencję1..7 (WalkR/L, KickR/L, FallR/L, Dead);0 oznacza brak/legacy. Selekcja i przesunięcie zegara odbywają się przed sondami aktywnej gałęzi, zmiana późniejszego stanu/kierunku nie przełącza natychmiast klatki. Zniknęło wyprowadzanie aktywnego renderowania wyłącznie z attackTime/vy. Przy zmianie sekwencji zegar0; przy tej samej postępuje. Stany śmierci wybierają Dead podczas swojej aktualizacji, ukrycie zachowuje ostatni wybór.
RunState v18 dopisuje jeden bajt na aktora po defeatScore. Zakres0..7, dla typów innych niż10 tylko0; stare1..17 dają wybór0 i rekonstrukcję ze stanu przy pierwszej aktualizacji. Starsze zapisy nie mają dowodu dokładnej klatki przejścia, więc migracja jest przybliżona, nie deklarowana jako identyczna. W nowym zapisie zachowywana jest nawet para attackTime79 + wybraneWalk.
Nadal otwarte: selekcja/advance przy wygaśnięciu specjalnego zegara przed Walk (kolejność EXE), pełne sentinele non-loop, lokalne+0x32 i porównanie wizualne. Pełny test-all przeszedł na końcowym kodzie; po dodaniu asercji granic/migracji uruchomiono osobno cały BossTest i RunStateTest.


### B-12: specjalny zegar przed wyborem Walk/podparciem (2026-11-11)
EXE `0x408908..0x40894d`: gałąź0 ustawia flagę kontaktu, odlicza `0x49e3e0` i przy wygaśnięciu przechodzi do12/kończy aktualizację. Dopiero `0x40894d..0x408971` wybiera Walk i sprawdza podparcie. Nie wymaga aktualnego podparcia do odliczania specjalnego zegara; liczy się stan0, a nie wynik sondy. Stan3 nie wywołuje tej gałęzi.
Port przenosi wspólne odliczanie minotaura przed wybór/advance ANM i przed podłoże. Gdy wygasa, zachowuje wybraną sekwencję/zegar/pozycję oraz nie wchodzi w spadanie; przy następnym kroku wykonuje stan teleportacji z dotychczasową klatką. Zapis v18 już zachowuje pending i wybraną animację. Pozostałych bossów nie zmieniono, bo mają inne funkcje aktualizacji. Otwarte pozostają kolejność kontaktu względem całej pętli aktorów, lokalne+0x32 i ręczne porównanie.


### U-11: końcówka non-loop potwierdzona (2026-11-11)
`0x401ed1..0x401efd` alokuje i zeruje0x800 bajtów bufora instrukcji. `0x401f70` dopisuje kolejne rekordy8b, nie dopisuje LOOP dla sekwencji bez niego. Po ostatniej instrukcji następna ma kod0. W `0x401fc0..0x40208e` kod0 przechodzi gałąź domyślną bez zmiany IP ani bieżącej klatki. W zakresie odczytanych danych ANM oznacza to trwałe zachowanie ostatniej klatki — dotychczasowy fallback sampleNative jest potwierdzony tym odczytem, nie tylko decyzją portu. Dodano test dwuklatkowego non-loop z odległym czasem1000000.

### C-32: kontakt przed ruchem i aktualizacją przeciwników (2026-11-11)
`0x40a3c1..0x40a3e3` w aktualizacji maga i `0x40c201` wojownika wywołują416ac0 przed normalną logiką ruchu. `0x40a3e8..0x40a401` dekrementuje ochronę dopiero po kontakcie; osłona jest rozliczana dalej w40a4a0. Ogólna pętla `0x415840..0x4158d7` aktualizuje kolejne sloty aktorów przez tabelę. Dotychczasowy port badał kontakt po przemieszczeniu danego wroga.
CombatWorld.beginHeroStep wykonuje jeden wspólny test kontaktu ze stanem pozycji/wybranych klatek przed ich aktualizacją, potem odlicza ochronę i koszt osłony. GameSession woła go po obsłudze kabiny, przed normalnym ruchem; trafienie uruchamia startHitReaction i odrzut w tym samym kroku. updateWorld obsługuje późniejszą walkę/AI. Stary update(...) składa obie fazy dla samodzielnych testów. Regeneracja została ustawiona przed kontaktem zgodnie z40a382..40a3bb.
Test starego czasu ochrony zmieniono: po kontakcie w kroku dt nowa ochrona wynosi170/75-dt, nie170/75, bo EXE odlicza ją po kontakcie. Osobny test sprawdza brak trafienia w ostatnim chronionym kroku. PC/Huawei sprawdzają wejście bohatera w zasięg bez natychmiastowego kontaktu i odrzut w następnym kroku. Nadal nie deklarujemy pełnej zgodności całej kolejności pocisków, środowiska, globalnych slotów i początku kampanii; ta poprawka obejmuje fazę kontaktu względem ruchu.


### B-14: śmierć i powrót pająka (2026-11-11)
Handler `0x409550`: przy HP<=0 ustawia stan4 (`0x4095c1`) i licznik0xaba950=11250000 (`0x4095ce`), bez warunku numeru mapy. Aktualizacja `0x4090e8..0x40916d` wybiera DeadSpider i odlicza. Przy0 odtwarza HP przez415090, losuje kierunek, przechodzi w6 na40 kroków. Nie wywołuje415460 i nie zmienia pozycji; wraca w miejscu. Stan6 (`0x409181..0x4091bb`) nie porusza postaci i kasuje kontakt.
Port dodaje typ8 do cyklu śmierci/powrotu, zeruje attackTime, zachowuje pozycję, przywraca1000HP i40 pełnych nieaktywnych kroków. Ten sam krok powrotu nie zużywa pierwszego kroku40. Renderer wybiera DeadSpider również w fazie powrotu. Bez odtworzenia dokładnej fazy samej animacji — nadal historyczne sample/time dla pająka.
150000 sekund w float ma ULP0.015625, większe od1/75; naiwne odejmowanie przyspieszałoby licznik. Zapisane pole flapClock (nieużywane dotąd przez typ8) zachowuje pod-ULP resztę czasu; odejmowane są reprezentowalne wielokrotności ULP, a reszta przechodzi na następny krok/zapis. To numeryczna reprezentacja portu, nie struktura EXE. Test75 kroków potwierdza1 sekundę z tolerancją0.02. RunState v18 bez zmiany układu, walidacja typu8 pozwala na oryginalne150000s, większe wartości odrzuca. Stare martwe zapisy z timer0 nie dostają wymyślonego opóźnienia wstecz.
Pełny test-all PASS; po dodaniu dodatkowych asercji pliku ponowiono cały BossTest. Testy końca licznika wymuszają ostatni krok, nie czekają150000 sekund. Otwarte: dokładna animacja śmierci i jej faza, cząstki/dźwięk oraz bit aktywnego kontaktu w ostatnim kroku fazy6 względem pętli bohatera.


### B-13: warunki następnej pajęczyny (2026-11-11)
EXE `0x409244..0x40927a` i `0x40930f..0x409345`: udane sondy boku i podłoża±32 poprzedzają krok4px; tylko po kroku sprawdzany jest atak. `0x40928b..0x4092e0` / `0x409356..0x4093ab`: bohater istnieje, +0x48(webbed)==0, globalTick>lokalny+0x32, helper416ee0 (trzy punkty wysokości), kierunkowa odległość[32,384). Nie ma testu LOS od pająka do bohatera. Stan9 kończy się ustawieniem lokalnego czasu=globalTick+10 (`0x40941c..0x40942d`), więc nowy atak wymaga przekroczenia, a nie osiągnięcia tej granicy.
Port: rozpoczęcie ataku wymaga rzeczywistej zmiany x w kroku patrolu; helper wysokości używa stóp bohatera, połowy i głowy względem przedziału[stopyPająka-64,stopyPająka]. Usunięto dodatkowy LOS i środkowy margines90. Cooldown musi być ujemny (epsilon1e-6 zapobiega błędowi float przy dziesiątym kroku). Stan9/windup29 i strzał przy1 pozostają dotychczasowe. Nadal nie odtworzono dokładnych sond ANM/no-gravity i fazy wyboru animacji pająka, więc B-13 częściowe.
Pełny test-all PASS; po doprecyzowaniu fixture zablokowanego kroku (bohater z przodu po zwrocie, żeby test nie przechodził jedynie z powodu kierunku) ponowiono cały BossTest. Pięć nowych asercji Huawei używa kontrolowanego otoczenia w pamięci mapy30.


### B-13: patrol pająka bez grawitacji (2026-11-11)
`0x409244..0x40927a` / `0x40930f..0x409345`: wolny bok z argumentem4 i podparcie w przesunięciu±32 poprzedzają krok4px. Inaczej `0x4092ee`/`0x4093b9` ustawia przeciwny kierunek bez turnCooldown. W odczytanej funkcji4090c0 nie ma stanu spadania ani pionowego przemieszczania pająka. Stan9 stoi w miejscu.
Port wydziela ruch typu8 od ogólnej gałęzi bossów. Trzy sondy boku używają środek+dir*(4+3/8W), stopy/głowę/połowę i wspólnej blokady kabin; podłoże środek±32±W/8 z typem1/flagą0x20/poza mapą. Zawraca bez zwłoki, nie stosuje prototypowej grawitacji i zeruje stare vy. Funkcje sond współdzielone z minotaurem mają teraz ogólne nazwy bossWall/bossFooting. Nadal W/H typu8 są stałe186x122, a nie aktualne ANM — to jawna nieukończona geometria.
Fixture zablokowanego strzału poprawiono z kolumny6 na5, bo oryginalna sonda3/8W różni się od starej krawędzi pełnego prostokąta. Pełny test-all PASS; po samej zmianie prywatnej nazwy helpera przekompilowano data i ponowiono cały BossTest oraz ReachReport. Nie zmieniano po tej bramce reguł ruchu.


### B-13/B-14: geometria i wybrana ANM pająka, zapis v19 (2026-11-11)
Funkcje wymiarów `0x408fc0`/`0x409040` zawsze pobierają prostokąt bieżącej klatki przez401e60, bez rozróżnienia arg0/arg1. W/H pająka są więc dynamiczne także przy kontakcie i pociskach. boss_spider.anm: Walk186x122/126, Shot174x121 potem186x122, DeadSpider184x88.
GameSession ładuje ANM/PCX z archiwum użytkownika i podpina pająka. bodyWidth/Height, contactWidth/Height, sondy boku/podłoża/kabin, pozycja pajęczyny i obszar trafienia pocisków używają klatki. Rysowanie próbkuje tę samą klatkę przez sampleNative, z kotwicą stałego środka/stóp. Wybrana sekwencja jest oddzielna od późniejszej zmiany stanu/kierunku. Stan0 wybiera Walk,9 Shot,4 DeadSpider;6 nie zmienia wyboru. Atak zaczęty na końcu patrolu zachowuje Walk do następnego kroku.
Zapis v19 rozszerza znaczenie istniejącego bajtu wybranej ANM z typu10 na8 (kody1/2 WalkR/L,3/4 ShotR/L,7 DeadSpider;5/6 niedozwolone dla8). Układ binarny taki jak18, ale starszy walidator18 odrzucał niezerowy bajt8, stąd numer19. Pole publiczne minotaurAnimation zachowano dla zgodności istniejących testów/refleksji, helper prywatny nazwano advanceBossAnimation. V18 pająk z bajtem0 odtwarza animację ze stanu; dokładna faza starej globalnej animacji jest nieodzyskiwalna.
Pełny test-all PASS. Po samej zmianie prywatnej nazwy helpera i dodaniu asercji plików przekompilowano data/BossTest i ponowiono cały BossTest oraz ReachReport. Test v19 sprawdza zachowaną Shot, odrzuca Fall dla pająka i odczytuje fixture18 z zerowym wyborem. Testy Huawei potwierdzają122/126,174x121, zapisShot i184x88. Nadal brak cząstek/dźwięków i pełnego ręcznego porównania klatek/bitew; B-13/B-14 nie zamknięte.


### B-13: korekta AttackRight/Left po ocenie renderera (2026-11-11)
Kontrolowane klatki z realnego View/Canvas na Huawei ujawniły, że użyte dotąd ShotRight wygląda w przeciwną stronę. Odczyt literali: `0x48e8e0` WalkRight, `0x48e8ec` WalkLeft, `0x48e8f8` AttackRight, `0x48e904` AttackLeft. Wywołania stanu9 `0x4093de..0x4093ff` wybierają Attack, nie Shot. Wcześniejsza interpretacja była błędna, mimo zielonych testów opartych na tej interpretacji.
Mapowanie kodów3/4 zmieniono na AttackRight/Left. Pierwsza prawa klatka ma180x117, lewa180x121; to inne ramki niż Shot174x121. Przy kolizji pocisku1 prawa granica to90+32=122 (121 trafia,122 nie). Native ANM czas, sondy i zapis korzystają z poprawnej sekwencji bez dalszych zmian układu v19. Testy geometrii/pocisków i migracji poprawiono; dołożono oddzielny test lewej klatki.
DeviceTestRunner zapisuje trzy kontrolowane renderowania przez rzeczywisty game.draw(Canvas) przy dt0 (bez nakładki pauzy); bohater jest przestawiony wyłącznie dla kamery. To klatki renderera telefonu, nie ręczne przejście ani zrzut z bieżącego okna systemowego. Sprawdzono wzrokowo przezroczystość, wspólną kotwicę stóp i widoczność HUD. Po poprawce prawa poza jest zwrócona w prawo. PNG zawierają oryginalną grafikę, są lokalne/ignorowane przez Git i nie trafiają do APK ani paczki źródeł.


### C-33: zachowana flaga kontaktu po stanie6, zapis v20 (2026-11-11)
416ac0 sprawdza bit2 w+0x4c, a nie tylko stan/licznik. Pająk40918a..4091bb i minotaur4088d2..408903 kasują flagę w stanie6 przed odliczeniem; przy0 ustawiają stan0, ale nie bit kontaktu. Kolejne aktywne wywołanie ustawia go (pająk409216..409222, minotaur408915..408921). Bohater sprawdza kontakt przed tą aktualizacją, zatem zero licznika nie oznacza jeszcze aktywnego kontaktu. Analogiczne kasowanie w stanie6 nietoperza406ffc..407008, przejście przez407026 do inicjalizacji stanu7 i późniejsza aktualizacja aktywna. Pozostałe typy korzystają z tej samej opisanej wcześniej reguły stanów4/6.
Foe.contactActive jest oddzielne od hiddenTime: śmierć i powrót kasują, aktualizacja nieaktywna pozostawia false także przy zejściu licznika do0, dopiero aktywna aktualizacja ustawia true. BeginHeroStep wymaga flagi, HP>0 i nieaktywnego licznika0. Projektyle nadal nie używają tej flagi, zgodnie z odrębnym filtrem416830 (stan6 może być trafiany). Początkowa flaga nowego aktora pozostaje true jak w dotychczasowym porcie; nie deklarujemy pełnej zgodności pierwszego slotu/spawnu.
RunState v20 dopisuje bajt0/1 na aktora. Capture/restore zachowują flagę niezależnie od timerów; walidacja odrzuca2. Starsze1..19 odtwarzają ją jako HP>0 i hiddenTime<=0; dokładnej granicy nie da się odzyskać z niezanotowanego bitu. Dostosowano fixture formatów1..19 do nowego ogona. Pełny test-all PASS, po dodaniu asercji pliku ponowiono cały RunStateTest.

## B-15 — korekta przypisania funkcji i śmierć ognistego bossa (2026-11-11)

EXE: tabela dispatch `0x49eab8`, rekord 24 bajty, indeks type-1. Rekord typu11 pod `0x49eba8`: `407a40,407570,407460,4074f0,407a80,407ba0`. Rekord typu12 pod `0x49ebc0`: `408400,407e60,407d50,407de0,408440,408560`. Dawny adres B-15 `0x407e60` jest aktualizacją licza, nie ognistego bossa. Aktualizacja ognistego: `0x407570`, relokacja: `0x407c80`; teleport już częściowo istnieje w porcie.

Handler ognistego `0x407a80..0x407b85`: odrzuca typy9/22/5/20, podwaja obrażenia24; po HP<=0 ustawia stan4 i kasuje bit2 aktywnego kontaktu. Wywołuje trzy efekty `0x413d90` w pozycjach (centerX-32,feetY), (centerX+32,feetY), (centerX,feetY-64). Nie wpisuje licznika powrotu w tej funkcji.

Aktualizacja `0x407602..0x40761d`: stan4 wybiera sekwencję pod `0x48e7c0` i przechodzi bezpośrednio do końcówki `0x407a05`; brak odliczania i powrotu jak u minotaura/pająka. Wniosek ograniczony do tej funkcji: nie należy dodawać ognistemu bossowi ich cyklu odrodzenia. Wspólne aktualizacje i efekty wymagają dalszej analizy. Stan6 `0x407622..0x40765c` kasuje bit kontaktu, zmniejsza licznik i przy zerze przechodzi do stanu0; kontakt dopiero w kolejnej aktywnej aktualizacji.

To analiza, bez nowej zmiany silnika/APK i bez nowych testów urządzenia. Nie zamyka B-15/B-16 ani wizualnej zgodności śmierci.

### B-15 — zegar stanu0 przed podłożem
`0x40767d..0x4076a1` pomija zerowy zegar, zmniejsza dodatni i tylko przy wygaśnięciu wybiera stan12, pomijając dalszy ruch. Port poprawiono analogicznie do B-12: przed sprawdzeniem podparcia, bez ataku i bez aktywnego spadania. Nie zmienia to nadal przybliżonego ruchu ognistego bossa. PC PASS880000; Huawei172/172; raport TESTS-B15-SPECIAL-ORDER-2026-11-11.md.

### B-15 — zegar ataku po udanym kroku
EXE `0x4076e4..0x4076f6` i `0x407773..0x407785` przesuwa aktora3px i dopiero wywołuje `0x407c00`. Helper `0x407c1e..0x407c65` omija0, zmniejsza dodatni globalny zegar4a6244, przy wygaśnięciu ustawia stan9/licznik79 i natychmiast losuje100..499. Port poprawiono: odliczanie po udanym podpartym kroku, zamrożenie w ataku, brak ponownego losowania na końcu. Geometria/ruch i współdzielenie zegarów nadal niepełne. PC PASS880000, dodatkowy BossTest PASS, Huawei175/175; raport TESTS-B15-ATTACK-CLOCK-2026-11-11.md.

### B-15 — globalne zegary typu11
Inicjalizacja `0x407bcf` zapisuje49e3d8, `0x407be3` zapisuje4a6244. Stan0 `0x40767d..0x40768f` i helper `0x407c1e..0x407c59` używają tych samych globali; teleport `0x4079e4..0x4079e9` resetuje je. Port współdzieli parę między typami11, oddzielnie od minotaurów. Kanoniczny pierwszy aktor (również martwy), lustra pozostałych i ostatnia inicjalizacja zachowują formatv20. Starsze rozbieżne pary normalizują się przy aktualizacji. PC PASS880000 + BossTest pliku PASS, Huawei178/178; TESTS-B15-SHARED-CLOCKS-2026-11-11.md.

### B-16 — spadanie ognistego bossa
EXE `0x407733`/`0x4077c2` wchodzi w stan3 bez przesunięcia. `0x40795a..0x407966` dodaje4 do stóp, `0x407969..0x407984` sonduje podłoże i po sukcesie wybiera stan0 oraz415e20. Brak ruchu poziomego i odliczania ataku/special w tej gałęzi. Port: stałe4px/krok, wejście bez ruchu, brak dryfu, wznowienie patrolu po lądowaniu; zachowany zapisv20 przez dodatnievy jako znacznik stanu. Pełne wymiary ANM/sondy nadal częściowe. PC PASS880000, Huawei181/181; TESTS-B16-FIRE-FALL-2026-11-11.md.

## Korekta wspólnej sondy podparcia bossów — 2026-11-11
Wcześniejsze wymaganie OBU punktów było błędne. EXE415d09 używa szerokości tryb0,415d13..415d1c dzieli ją przez8;415d98..415dc8 akceptuje LEWY LUB PRAWY punkt (typ1 lub bit0x20).415d85..415d96 akceptuje brak komórki. Ognisty4074ac zwraca106 dla trybu0, minotaur408710 również106; pająk408fc0 ma bieżącą szerokość klatki. Poprawiono wspólny bossFooting8/10/11 oraz nieaktualne oczekiwania testów krawędzi. Ta korekta ma pierwszeństwo przed wcześniejszymi opisami podparcia w tym pliku. PC PASS880000, Huawei183/183, Reach42/55; TESTS-BOSS-FOOTING-2026-11-11.md. Nie zmienia jeszcze uproszczonych sond ścian/patrolu ognistego.

## B-16 — patrol ognistego i korekta szerokości boku
4076c5..407707 /407754..407796: krok3 po sondach, helper tylko po ruchu, ściana odwraca bez zwłoki.407707..40772a /407796..4077b9: po kroku/helperze brak podłoża±32 i random999<10 ustawia przeciwny kierunek gałęzi. Odtworzono w porcie.
Korekta:4159ac..4159b1 używa width(mode0),4159c6..4159d5 liczy3/8W+step. Dlatego minotaur i ognisty używają106 także w bocznej sondzie, a nie szerokości klatki. bossWall poprawiono dla obu; kontakt ognistego106. Żywe klatki fire_elemental.anm80x80, Dead2x2 wymaga kolejnego zadania. Wcześniejsze opisy zmiennej szerokości boku minotaura są nieaktualne. PC PASS880000 i dodatkowy BossTest PASS, Huawei186/186; TESTS-B16-FIRE-PATROL-2026-11-11.md.

## B-16 — wybrana ANM ognistego bossa, zapisv21
EXE40760b:Dead/48e7c0;4076b3/407742:WalkRight/Left48e7c8/48e7d4;40780a..40782f:CastLeft/Right48e7e0/48e7ec po ustawieniu strony bohatera4077de..407807 (równość w lewo);407930..407955:FallLeft/Right48e7f8/48e804. Wybór przed dalszymi zmianami stanu. Oryginalne żywe klatki80x80, Dead2x2. Port wiąże ANM w sesji i używa wybranego ID/animClock dla geometrii i rendererowania; czas sampleNative. Zapisv21 rozszerza semantykę bajtu animacji na11, bez nowych bajtów względemv20; stare11/ID0 wyprowadzają sekwencję ze stanu. PC PASS880000 (plik21/fixture20/walidacja), Huawei192/192 plus ocena trzech kontrolowanych obrazów; TESTS-B16-FIRE-ANM-2026-11-11.md. Efekty i pociski nadal niepełne.

## B-16 — trafienia pocisków
4168cd..41693a: width/height(arg0), środek feet-H/2, ostre porównanie sum połówek z pełnymi wymiarami pocisku. Dodano typ11 do geometrii8/10: W106 z4074ac, H bieżącej ANM, martwy pomijany. Testy kind1: offsetx84/85, offsety56/57 względem środka215; typ5 odporny nadal pochłania zwykły pocisk. PC PASS880000, Huawei197/197, Reach42/55; TESTS-B16-FIRE-PROJECTILE-2026-11-11.md. Inne typy prostokątów/efekty/kolejność całego systemu nadal częściowe.

## B-17 — śmierć/powrót licza
40848f..4084ba wybiera stan4 i750000 kroków na mapach%10==0, inaczej750.407e88..407ef5 wybiera Dead, odlicza i przy zerze wywołuje415460, losuje kierunek, ustawia stan6/licznik100 i kasuje bit kontaktu.41547a..4154b7 przywraca start i HP.407f09..407f43 kasuje kontakt i dopiero po100 krokach przechodzi do0. Port odtwarza cykl i przerywa poprzedni atak/pending; reszta precyzji w flapClock zapobiega błędowi odliczania10000s. Walidacja rozszerzona na12 bez zmiany formatv21. Nieaktywna faza rysuje Dead. PC PASS880000, Huawei204/204 i obraz kontrolowany, Reach42/55; TESTS-B17-LICH-RETURN-2026-11-11.md.445340 wywołane40853b nie zostało utożsamione z wyjściem — B-18 wymaga dalszej analizy.

## B-18 — ostatnie wyjście i podpisane HP
416fe1..416ff1 wymaga mapNumber%10==0.417e50 iteruje60 slotów i dla4167d0(typ8..12) sumuje podpisane HP;416ffe..417015 otwiera przy sumie<=0 i ustawia149. Zwykłe nietoperze nie są liczone. GameSession poprawiono dla wszystkich map podzielnych przez10. Zapisv22 przechowuje podpisane HP, bez clamp0; walidacja dolnej granicy-65535 jest PORT. Układ jakv21, starsze zapisy czytelne bez możliwości odzyskania dawnego overshootu. PC PASS880000 (SessionTest i plik22/fixture21), Huawei207/207, Reach42/55; TESTS-B18-FINAL-EXIT-2026-11-11.md. To zastępuje wcześniejsze przybliżenie „wszyscy przeciwnicy na arenie”. Ręczne zakończenie kampanii nadal niepotwierdzone.

## Licz — wspólne zegary, 2026-11-13
40858f/4085a3: globale49e3dc/4a6248.407f64..407f88: dodatni special stanu0 przed podłożem;0 nie wyzwala.4085de..408619: dodatni zegar ataku, stan9/79 i natychmiastowa przerwa100..499; wywołania407fdd/40806c po udanym kroku.40846f..40847f: trafienie skraca globalny special do5. Port współdzieli niezależną parę typów12, także przy martwym właścicielu, zamraża atak podczas castu, resetuje przez teleport i hit oraz zachowuje w istniejących lustrach zapisuv22. Starsze rozbieżne pary normalizują się do pierwszego aktora. PC PASS880000, Huawei212/212, Reach42/55; TESTS-LICH-SHARED-CLOCKS-2026-11-13.md. Patrol/spadanie/ANM/geometria licza nadal częściowe.

## Licz — stałe spadanie i patrol, 2026-11-13
40801d/4080a9: wejście w stan3 bez ruchu;4082f6..408320:4px i sonda/lądowanie415e20.407fc2/408051: bok;407fdd/40806c: helper po udanym kroku3px.407fee..408011 /40807c..4080a0: brak podłoża±32 i random999<10 po kroku/helperze.407d9c: tryb0 szerokości106, żywe klatki92x105. Port usuwa przyspieszaną grawitację/dryf/zwłokę ściany/automatyczne unikanie luk, używa106 w podłożu/boku/kontakcie. PC PASS880000+dodatkowy BossTest pojedynczego podparcia, Huawei217/217, Reach42/55; TESTS-LICH-MOVEMENT-2026-11-13.md. Wybrana ANM/missing Fall i geometria stanów nadal otwarte.

Przy przeglądzie zauważono osobny błąd ognistego (B-04):4076f6 wywołuje helper z losowaniem przerwy przy wejściu PRZED40771d (krawędź); obecny port sprawdza krawędź przed blokiem fireAttackReady/fireDelay. Nie zmieniono tego w zadaniu ruchu licza; wymaga regresji wspólnego wygaśnięcia zegara przy krawędzi.

## B-04 — kolejność losowań ognistego, 2026-11-13
4076f6 wywołuje helper407c00 (losowanie przerwy407c4a..407c59) przed decyzją krawędzi407707..40772a; lewa gałąź407785 przed4077ac. Port poprawiono przez przeniesienie losowania krawędzi za blok ataku. Regresja wejścia w atak przy luce z seed164 generatora PORT wykrywała błąd przed zmianą i przechodzi po niej (przerwa309, potem krawędź2<10). PC PASS880000, Huawei218/218, Reach42/55; TESTS-B04-FIRE-ORDER-2026-11-13.md. To rozwiązuje wcześniej zanotowany B-04, nie odtwarza oryginalnej sekwencji globalnego RNG.

## Licz — ANM i brakujące Fall, 2026-11-13
401d9a..401dbb: brak sekwencji zeruje+2c, nie modyfikuje prostokąta klatki+1c..28.401de0..401df1: następny istniejący wybór resetuje interpreter.4082d5/4082de żąda nieobecnych FallLeft/Right. Port teraz zatrzymuje konkretną klatkę/czas i restartuje późniejszy Walk; nie wybiera zastępczego chodzenia co krok spadania. CastRight jest poprawny/right_cast; brakujący right_kick to KickRight i nie jest użyty w tym stanie. Wiązanie ANM w sesji, wspólne źródło geometrii/rysowania, Dead2x2, FRAME15=17 wywołań. Zapisv23: typ12/ID1..7, bit128 zatrzymanej klatki (129..135), identyczny układ jakv22. Starsze brakujące wybory mają udokumentowany fallback. PC PASS880000 (plik23/fixture22/walidacja), Huawei224/224 i ocena trzech obrazów, Reach42/55; TESTS-LICH-ANM-2026-11-13.md. Pociski/efekty/audio nadal otwarte.

## Licz — dokładne trafienia pociskami, 2026-11-13
4168cd..41693a: width/height(mode0), środek feet-H/2, ostre porównanie sum połówek. LiczW106(407d9c), H wybranej ANM105/2Dead. Dodano12 do helpera8/10/11. Stan4 pomijany, stan6 podatny według małej klatkiDead. PC granice kind1:x84/85,y68/69,Dead17/18 i brak pochłonięcia martwego; pełny PASS880000. Huawei231/231, Reach42/55; TESTS-LICH-PROJECTILE-2026-11-13.md. Formatv23 bez zmian; efekty/audio i pełna kolejność pocisków nadal otwarte.

## B-05 — precyzja czasu i granica powrotu typów9/10, 2026-11-13
Robak409782..4097d6 i minotaur40885a..4088ae odliczają całkowite kroki. Po stanie4 nowy stan6/licznik100 kończy aktualizację (4097ec/4088c4), nie odlicza do99 tego samego kroku. Port poprawiono: reszta poniżej ULP w istniejącym flapClock9/10 (jak8/12), reset przy śmierci/powrocie, returnedThisStep dla pełnych100. Wcześniejsze odejmowanie dt od10000s miało dryf float, a stan6 zaczynał od99. Regresja przed zmianą wykryła problem; PC PASS880000 z plikiem po37 z75 kroków, Huawei237/237 na mapach10/20, Reach42/55; TESTS-BOSS-RETURN-PRECISION-2026-11-13.md. Formatv23 bez zmiany; dawnego dryfu ze starego zapisu nie odzyskamy.

## B-10a — natywna ANM robaka, 2026-11-13
409630/4096b0 zwraca W/H bieżącego prostokąta.40975b..40977d:DeadLeft/Right (48e91c/48e928);40985b/409909:WalkRight/Left(48e934/48e940);4099c4..4099e9:AttackLeft/Right(48e94c/48e958). Wybór przed dalszą zmianą stanu. Wiązanie ANM w sesji, sampleNative i wybrana sekwencja/animClock sterują geometrią kontaktu/trafienia i rendererem. Zapisv24: typ9/ID1..4,7DeadRight,8DeadLeft;0legacy,5/6invalid. Układjakv23; stare wybory nie odzyskają niezapisanego kierunku Dead. PC PASS880000, Huawei243/243 i ocena trzech kontrolowanych obrazów, Reach42/55; TESTS-WORM-ANM-2026-11-13.md.
B-06 otwarte:40986b..40988b sprawdza bok i podłoże+32 przed krokiem3px,4098f8 zawraca; analogicznie lewa gałąź. Pełna aktualizacja ma stany4/6/0/9 i nie stosuje pionowej grawitacji. Port nadal używa starszych sond160x40 i grawitacji oraz może rozpocząć atak bez udanego kroku. Punkt emisji strzału także wymaga osobnego potwierdzenia.

## B-06 — patrol i emisja robaka, 2026-11-13
40986b..409899 /409919..409947: bok3 i podłoże±32 przed3px ruchem, natychmiastowy zwrot po blokadzie;40989f..4098a7: ścisły termin globalTick>deadline, atak po udanym kroku. Brak stanu pionowej grawitacji. Odtworzono sondy ANM/brak grawitacji/zwłoki i warunek ruchu przed atakiem.409a35..409a87 pobiera signedW/2 i offset-15;402a77..402a9e dodaje je do środka/stóp. Emisja robaka skorygowana z85 naW/2 i pion dofeet-15 (stopy255→240), przed przesunięciem10px. Finalny PC PASS880000, Huawei247/247, Reach42/55; TESTS-B06-WORM-PATROL-2026-11-13.md. Fuzz nie widział25 po zmianie; dedykowane PC/device potwierdzają ten strzał. B-07: sprawdzić analogiczne kotwice pionowe pozostałych bossów, bo ich portowe y+height-offset może różnić się odfeet-offset o1px.

## B-07 — pionowa kotwica emisji, 2026-11-13
402a8c..402a9e dodaje offset do stóp+14. Pająk409482/409491:-15, minotaur408b92/408ba1:-15, ognisty4078e5/4078ec:-25, licz408200/40820f:-15 i40823f/408246:-25. Port poprawiony nafeet=y+height-1 przed offsetem. Sople viewportY bez zmian; robak wcześniejB-06. Nowa regresja wykryła1px błąd przed zmianą; pełny PC PASS880000 i pięć wzorców, Huawei252/252, Reach42/55; TESTS-B07-EMISSION-ANCHOR-2026-11-13.md. Formatv24 bez zmiany; pełna kolejność i efekty/audio nadal otwarte.

## B-08 — korekta inicjalizacji powrotu, 2026-11-13
415460->4150b0->dispatch+20(4150cf). Init9=409c30/WalkLeft48e964; init10=408e10/WalkLeft48e8c8; init12=408560/WalkLeft48e86c.10/12 resetują globalne special100..299 i atak100..499; potem ścieżka powrotu losuje kierunek i ustawia6/100. Zatem wcześniejsze „Dead podczas powrotu” dla9/10/12 było błędne: nowy powrót wybieraWalkLeft. Port poprawiono, także synchronizację zegarów.9 nie zeruje+32; globalny termin40989f..4098a7 starzeje się podczas śmierci/hidden/castu. PC PASS880000, Huawei258/258 i ocena poprawionego obrazu, Reach42/55; TESTS-B08-RETURN-INIT-2026-11-13.md. StarszehiddenDead zachowane jako zapisano; pełna kolejność grupowanych fazAI i RNG nadal nieukończone.

## C-34 — prostokąty pocisków zwykłych typów2..6, 2026-11-13
Wspólny4168cd..41693a używa width/height(mode0), środka feet-H/2 i ostrych granic sum połówek. Gettery:2=64x25(40ef80/40efb0),3=44x54(406e60/406e90),4=92x105(40e7b0/40e7e0),5=96x90(40de90/40dec0),6=64x32(409c60/409c90). Usunięto przybliżenie7/8px i odmienny środek dla tych typów; wszystkie obsługiwane aktory używają wspólnego helpera. Regresja przed zmianą wykryła błąd; PC PASS880000+20 granic, Huawei263/263, Reach42/55; TESTS-REGULAR-PROJECTILE-2026-11-13.md. Nie zamyka pełnej kolejności aniF-02/F-03.

## B-09 — pełna faza powrotu typów2–6, 2026-11-13
EXE:40f04b/40f061 typ2 ustawia100 i kończy aktualizację;406fd8/406fee typ3 ustawia99;40e885/40e8ba typ4 ustawia40;40e192 typ5 ustawia39 i omija dalszą aktualizację fazy6;409d38/409d4e typ6 ustawia100. Port nie zmniejsza tych liczników w kroku powrotu. Śmierć przerywa przygotowany atak/pauzę, zgodnie z zastąpieniem stanu przez4. Regresja przed poprawką wykazała błąd. PC PASS880000/55 map, Huawei271/271, Reach42/55. Zapisv24 bez zmiany. Raport TESTS-B09-REGULAR-RETURN-2026-11-13.md.
Dodatkowa kontrola filtra416790..4167bf/4168b0..4168c7: wyklucza typy0/1/7 i stan4, nie stan6.416a64..416a7e kończy iterację po pierwszym trafieniu także pociskiem przebijającym. Nietoperz407370..4073e0 nie budzi się od nieśmiertelnego trafienia. Obecnych reguł nie zmieniano.

## B-22 — kolejność powrotów i żywego AI, 2026-11-13
EXE415840:sloty0..59 (415867), rozmiar0x54 (415870), puste typ0 pomijane (415873), lokalny licznik+2c inkrementowany (4158ae..4158b7), update49eabc+(type-1)*24 wywołany4158ca;4158d7 przechodzi do kolejnego slotu. Gałęzie śmierci/powrotu należą do update aktora, więc nie poprzedzają globalnie żywegoAI. Port połączył animację śmierci/powroty/AI w jedną pętlę listyfoes. Regresja wykazała przedwczesny reset wspólnego zegara wcześniejszego minotaura przez późniejszy powrót. Testy typ10/12 w obu kolejnościach; pełny PC PASS880000, Huawei275/275, Reach42/55; TESTS-B22-ACTOR-ORDER-2026-11-13.md. Zapisv24. Przydział oryginalnych slotów, flaga4b0d74, pełne RNG i kolejność pocisków nadal otwarte.

## W-24 — zatrzymanie AI przez przedmiot20, 2026-11-13
416684[19]=8;416640[8]=4163e3 ustawia4b0d74=500.4157b1..4157c3 dekrementuje przed pętlą415840;41588d..4158a9 pomija aktorów poza typ1/7(416760) i stan4.412e69 zeruje przy inicjalizacji.403210 pociski i413f20 windy poza filtrem.40a3c4/40c1e2 zbiera przedmioty w update bohatera. Port:typ20 obsługiwany,500 globalnych kroków, żywe AI/ANM/lokalne zegary zatrzymane, martwe nadal aktualizowane. Kontakt nadal rani, termin robaka starzeje się globalnie. Typ20 zbierany przedAI, pozostała dotychczasowa faza przedmiotów otwarta. Zapisv25 dopisuje4B float pofoeContact, v1–24 domyślnie0; walidacja0..500 finite. PC PASS880000+dodatkowy TimeStopTest, Huawei290/290, Reach42/55; TESTS-W24-TIME-STOP-2026-11-13.md. Dźwięk4a66f8 niepodłączony.

## Pozostałe przedmioty — dispatch i checkpoint, 2026-11-13
9/10/11->416392 zapis typu do4a89f8+1b;52/53/54->4163a0 do+1a;51->416338 zwiększa+0.34->41634c->417ef0 tworzy20B rekord z kopii4a6a78, cyframi numeru i stanem4b0464=2;418060 oczekuje wejścia po>75 krokach, nie przechodzi automatycznie mapy.4156f4 zmniejsza licznik checkpointu4a6a78;415735 kopiuje51B do bieżącej struktury zachowując wynik. Dalsze użycie wyposażenia,4184a0, warunek końca gry i synchronizacja kopii nadal otwarte. Szczegóły ITEM-DISPATCH-REMAINING-2026-11-13.md.4163f1 jest odczytem dźwięku, nie zegarem; W-03/W-08 skorygowane na wykonane mechanikąW-24. Bez zmiany kodu gry/APK/testów.

## W-04a — tabela natywnych haseł, 2026-11-13
4180b0 zamienia5 cyfr na liczbę,41812d..418153 szuka pierwszego aktywnego rekordu20B; słowo+12enabled,+14kod,+0życia&127/bit128mag,+2mapa,bajty+4..7energia,+8..11umiejętności.41821d kopiuje do checkpointu,418231 resetuje wybór0/1.418372 tworzy9999 rekordów,4183cd nadaje10000..19998,4183df..41845e wykonuje1000000 losowych zamian; header+18count9999,+16next1,+14kod0. Hasła zależą od lokalnej permutacji.4184a0 zapisuje dwarves.sav/tytułBrave Dwarves save games/zasóbslots w trybie2. Lokalny plik ma GameOverGames sygnaturę,tag0/mode2; Gnomes.dat ma GaveOverGames/tag1420a0. Dodano oddzielny profil czytnika, bez rozluźnienia importu danych. Prawdziwe199980B/67aktywnych/next67 przeszło PC i Huawei bez zmiany oryginału; urządzenie293/293. TESTS-W04A-NATIVE-PASSWORD-2026-11-13.md. UI, semantyczna walidacja przed zastosowaniem, restore sesji, generowanie/zapis i przedmiot34 nadal otwarte.

## W-04b — walidacja i semantyka odtworzenia, 2026-11-13
Dodano czystą walidację Slot.levelIndex: rzeczywista mapa,energie<=100,podstawowy poziom umiejętności (warunki portu/RunState, nie nowy filtrEXE). Lokalnie65/67 aktywnych spełnia warunki; surowe bajty nadal zachowane. PC PASS880000,Huawei294/294; TESTS-W04B-PASSWORD-VALIDATION-2026-11-13.md.411f92 ustawia3 zapasowe życia;411f9b pole+8=50000.412ca2..412d24 reset rozdziału,412d47 kopia51B do4a6a78. Śmierć4156f4 zmniejsza licznik kopii,415735 przywraca51B zachowując wynik41572d/415749.41757a koniec gry przy bieżącym liczniku<=0. Hasło41817c najpierw inicjalizuje postać/mapę, dopiero potem odtwarza energie/poziomy/życia4181a3..41821b i kopię41821d; nie resetować rozdziału po zastosowaniu rekordu. GameSession nadal nie ma tego modelu powrotu; W-05a dodane jako zależność W-04.

## W-05a — model retry i zapisv26, 2026-11-13
Wdrożono3 zapasowe życia(411f92), kopię obsługiwanych pól wejścia(412d47), dekrementację kopii/restore po śmierci(4156f4/415735) i zachowanie wyniku(41572d/415749). Przy0 bieżąca próba trwa, następna śmierć nie daje retry(41757a). Przedmiot51 zwiększa bieżące życie, nie kopię. RetryState33B:bieżące/copy lives,spell,bool wizard,energy4int,abilities4byte; RunStatev26 dopisuje długość+payload pofoeFreezeTicks, dopuszczaHP0 dla trwałej śmierci. Starsze wersje:3 życia+kopia bieżącego ekwipunku jako PORTfallback. GameSessionretry świeża mapa/pola/wynik, nowa kopia po advance; aktualizacjaUI i autosave raz po śmierci. PC PASS880000+RetryTest+dodatkowa migracjav25freeze/v24; Huawei303/303 i ocena dwóch obrazów; Reach42/55. TESTS-W05A-LIVES-2026-11-13.md. Oryginalne opóźnienie śmierci, automatyczne życie od progu50000, reszta51B/wyposażenie i UIhasła nadal otwarte.

## W-05b — progi dodatkowych żyć, 2026-11-13
4157e8..4157ee sprawdza score>=threshold poaktualizacjiaktorów/pocisków;4157f0..4157fb życie+1;415800..41580c ustawia100000 jeśli starypróg<100000,415815..415824 inaczej+100000. Jedna nagroda nawywołanie, bezwhile;initial50000 z411f9b. Próg wchodzi do kopii51B412d47 i powrotu415735. Port wdrożyłaktualny/entrypróg, nagrodępoświatowymkroku i carry/reset. terminalDeath zachowuje koniecgry41757a sprzed późnejnagrody; deathProcessed oddziela jednokrotnąlogikęod ponowień autosave. RunStatev27 payloadRetryState42B (33+2int+bool);v26czyta33B. Starszeprogi PORTfallbackpierwszyponadwynik bezretroprzyznania. PC PASS880000, Huawei309/309, Reach42/55; TESTS-W05B-SCORE-LIVES-2026-11-13.md. PełnakolejnośćGUI/wyjścia i hasła nadalotwarte.

C-19 drżenie ekranu: globalny licznik `0x4b0444` (ticki). Czar 11 (`0x40b940`, przypadek `0xb`) ustawia 30; osiłek typu 5 (`0x40dbc0`) i `0x403210` ustawiają 5 (cios z `0x40dbc0` podłączony w 0.39.3); `0x412c70` zeruje go przy starcie poziomu; `0x415510` zmniejsza o 1 na tick. Kamera (`0x420d70`): gdy licznik ≠ 0, do x i y widoku dodawane jest `0x406210(3)*2` = `(rand()%6-3)*2` ∈ {-6,-4,-2,0,2,4}, potem przycięcie do `[0, szerokość_mapy*64 - szerokość_widoku]`. Licznik nie jest zapisywany (zerowany przy starcie poziomu).

P-05 potwierdzenie bitu wrogości (EXE, nie wniosek): konstruktor pocisku `0x402a30` ustawia pole +0x46 (słowo `[0x23]`) tak: bit1 = `0x416790(właściciel)&1`, bit0 = `tabela[typ]+0x0c &1`, bit2 = `tabela[typ]+0x10 &1`, bit3 = 1; tabela typów pocisków `0x49e0e8` krok 0x18. `0x416790` zwraca 0 dla właściciela typu 0, 1 lub 7 i 1 dla każdego innego. Pociski wrogów są więc wrogie dokładnie z tego bitu; wcześniejsze „WNIOSEK” i „bit +0x46 nie został potwierdzony” są nieaktualne. Testy: `CombatTest` (czar bohatera przyjazny, rzut typu 4 wrogi).

F-24: aktualizacja bohatera `0x40a360` po `0x40b6f0` przełącza +0x24: 0 → `0x40a5d0`, 1 → `0x40aa00`, 2 → `0x40ab50`, 3 → `0x40adf0`, 5 → `0x40b620` (każdy tylko przy +0x48 == 0); stan 4 zeruje +0x3c i odlicza +0x28 do `0x417550(0)`. Port wylicza ten numer w `GameSession.actorState()`.

P-08: y przeciwnika z mapy to stopy EXE +0x14 (dla chodzących zawsze y%64 = 63). `0x415ce0` sprawdza wiersz (stopy+1)/64, czyli podłogę pod spodem; `0x415980` sprawdza bok w x + 3w/8 + krok przy stopach, stopy-h i stopy-h/2. Port ustawiał stopy na y-1, przez co sonda podłoża trafiała we własną pustą komórkę. `0x415ce0` przyjmuje podłoże, gdy wystarczy jeden z dwóch punktów (x ± w/8); port stosuje to od P-08 (`CombatWorld.ground`), robak zawraca przy środku 168 nad dziurą od 192.

W-07: tabela wyników `0x49f258` ma 69 wpisów (typy 0..68), dalej leży inny blok danych. Przedmioty 162 (mapa 19) i 182 (mapa 15) są poza wszystkimi tabelami. `0x4161b0` podnosi każdy niezerowy typ; `0x4162b0` dla typu > 68 pomija przełącznik, ale dolicza `0x42eba0(typ)` = dword pod 0x49f258+4·typ (162 → 4128911, 182 → 983183), przycina kanały do 100 i zeruje wpis. To błąd danych map, odtworzony wiernie.

W-17 `hiscore.dat`: `0x429730` wczytuje plik tylko przy rozmiarze 0xf0; inaczej 10 wpisów „Noname” (wskaźniki 0x490594..0x4905dc) z wynikami 100, 90, …, 10. Wpis 0x18 B: imię z zerem od +0, wynik int32 na +0x14 (w obiekcie +0x48). Wynik gracza (`DAT_004a89fc`) wchodzi przed pierwszy wpis o mniejszym wyniku, reszta przesuwa się, ostatni wypada; imię startuje puste. `0x429ed0`: Enter przechodzi dalej i zapisuje 0xf0 B, Backspace (8) kasuje, znaki > 0x1f dopisywane do 10.

W-16: `0x412c70(n)` ładuje `Levels\\Level%04d.dat` wprost z n. Wyjście `0x415510`: n + `DAT_004b0440` (`0x417550(1)` drzwi i klawisz deweloperski, `0x417550(0)` powtórka po śmierci); gdy wynik = 0x33 → ekran końca `0x4340d0`; błąd ładowania → „Error loading level”, `0x422a90` wysyła WM_DESTROY. Mapy 1001+ są osiągalne tylko z rekordu hasła (`0x4180b0`, słowo poziomu rekordu).

W-04d / W-20: `0x417ef0` (przedmiot 34 przez `0x4162b0` przypadek 0x22 oraz kod „saveme”): rekord nr słowo +0x10 tabeli; +0 życia z kopii wejścia (`DAT_004a6a78`) + 0x80 dla typu 1, +2 mapa, +4..+7 energie (`DAT_004a6a88..8e`, młodszy bajt), +8..+11 poziomy (`DAT_004a6a84..87`), +12 = 1; hasło +14 zostaje z pliku. Potem +0x10 += 1 (9999 → 1) i zapis `0x4184a0`. Kody wpisywane `0x417c10` (bufor 256 znaków, porównanie bez wielkości liter, gdy `DAT_004b0d68 == 0`): gameovergamez → wszystkie kanały poziom 3, energia 100; sesam → następna mapa; saveme → `0x417ef0`; justonelife → +1 życie.

## Winda pionowa nad bohaterem (`0x417aa0`)

`0x414b40` przed krokiem w dół woła `0x417aa0`: jeśli bohater (środek ± szerokość/4 w kabinie ± 32 px) ma stopy 0..69 px poniżej pokładu, winda zawraca i czeka 2000 ms. Krok w górę tego nie sprawdza. Port: `LiftWorld.update(dt, heroX, heroFeet)`, test w `LiftTest`.

## F-24: maszyna stanów bohatera (0.39.1)

`0x40a360` (pierwszy) i `0x40c170` (drugi bohater) wołają co takt jedną funkcję według +0x24; pajęczyna (+0x48) pomija ją całkowicie. Różnice usunięte w porcie:

- Ziemia (`0x40a5d0`, `0x40c430`): podparciem jest też drabina 1 px pod stopami. Zmiana kierunku zajmuje takt bez kroku. Takt skoku tylko zmienia stan (budżet 0x78).
- Wznoszenie (`0x40aa00`, `0x40c8b0`): puszczenie przycisku, sufit lub kabina tylko zmieniają stan na spadanie. Pozioma winda łapie stopy także przy wznoszeniu.
- Spadanie (`0x40adf0`, `0x40cca0`): takt lądowania bez ruchu w bok.
- Atak (`0x40af10`, `0x40d680`) tylko z ziemi, wznoszenia i spadania; nie na drabinie ani po trafieniu. Drugi bohater nie rusza się po ziemi, gdy trzyma atak.
- Trafienie: 20 taktów u pierwszego, 10 u drugiego bohatera; ostatni bez pchnięcia, potem 0x96 taktów nietykalności. Trafiony na drabinie patrzy w prawo.
- Winda przenosi bohatera tylko w stanach ziemia i spadanie, nie na drabinie ani po trafieniu.
- `0x415ce0`: tarcza pierwszego bohatera daje oparcie na polach 0x400. `0x40b6f0`: woda kończy tarczę tylko pierwszego; drugi z tarczą nie traci zdrowia, a jego skok w wodzie ma budżet ×3.

Nieprzeniesione: `0x40a5d0` sprawdza śmierć dopiero w stanie ziemi, port kończy próbę od razu przy zdrowiu 0.

## Przedmioty: nazwy z mapy, zasięg i rysowanie (0.39.2)

- `0x412c70` zamienia typ przed utworzeniem przedmiotu: 69..74 i 84..89 → 1..6, 75..78 i 95..98 → 55..58, 27 → brak przedmiotu (31 sztuk w mapach). Dotyczy to typów 70, 71 i 88, które wcześniej opisano błędnie jako „poza tabelą”; poza tabelą zostają 79, 162 i 182.
- Współrzędne przedmiotu to lewy górny róg, nie środek. `0x4161b0` podnosi, gdy |bohater x − (x+16)| < szerokość/2 − 4 oraz 0 ≤ stopy − (y+16) < wysokość + 6. Port traktował (x, y) jako środek, przez co klucz na mapie 3 był nieosiągalny.
- Rozmiar bohatera (argument 0): pierwszy 70×75 (`0x40a300`, `0x40a330`), drugi 80×75 (`0x40c110`, `0x40c140`). Port używał 70 dla obu.
- `0x41fe60` rysuje w (x, y−10) z arkusza po 20 komórek w wierszu. Kule 55..58 zmieniają wiersz co 8 jednostek licznika według 0,1,2,1 (`0x49ee68`); klucze 41..43 losują wiersz 0..2 przy każdym rysowaniu. Jednostka licznika nie jest potwierdzona; port używa taktów 75 Hz. Wariant dla typów 1..6 z polem +0x0c == 1 (`0x49ee60`) nie jest przeniesiony: przedmioty z mapy mają tam 0.

## Dźwięki: wyzwalacze (0.39.3)

`0x4447d0(uchwyt, głośność, panorama)`: 61 wywołań, wszystkie z 100 i 50. Panorama 50 daje 50·200−10000 = 0, czyli środek. Próbka nie rusza, gdy gra już tyle jej kopii, ile wynosi limit z `0x424120` (0 → 16; Clock, Walk, Climb → 1). Lista w `Sound.java`.

- Windy (`0x414b40`): LiftCreak na końcu postoju, LiftCreakRev przy zawracaniu windy pionowej; tylko gdy komórka windy jest w kadrze (`0x4174f0` → `0x413be0`). Winda pionowa w motywie 4 milczy.
- Drabina: Climb także wtedy, gdy bohater trzyma kierunek i ma drabinę 2 px dalej. Ziemia: Walk tylko przy udanym kroku, nie przy obrocie.
- Czary: próbka gra także wtedy, gdy pocisk nie powstał przez ścianę. Czar 9 gra dopiero przy podniesionej tarczy. Drugi bohater: AXE, FIRE_SICKLE i THUNDER na początku ciosu, reszta po zamachu.
- C-19: ciosy 3 i 7 drugiego bohatera ustawiają drżenie ekranu na 5 taktów (`0x40dbc0`); podłączone.
- Kadr portu ma 960×420 px mapy, inny niż okno EXE, więc granica słyszalności wind i odrodzeń różni się od oryginału.

## Cząsteczki i wybuchy (0.40.1)

Tabela `0x4ae108`: 300 miejsc po 30 bajtów (typ, tryb, klatka, x, y, vx, vy, życie, odliczanie, okres). `0x413cc0` tworzy wpis, `0x413d90` wybuch wyśrodkowany w punkcie, `0x413f20` przesuwa wszystkie raz na krok (także w pauzie, `0x415510`), `0x41f8d0` rysuje po aktorach i pociskach.

- Iskry z `Particles.pcx`: typy 1, 2, 3 i 8 w wierszach y 0, 5, 10, 32, typ 6 w y 27 (kratki 5x5), typ 7 w y 15 (7x7). Wybuchy z `explode.pcx`: 0xff 64x64, 0xfe 32x32, 0xfd 16x16, 48 kroków, klatka 5-(życie/8); w pierwszym kroku klatka wynosi -1 i nic nie widać.
- Pełna tabela: wybuch zabiera miejsce pierwszej iskrze.
- Śmierć wroga: 1 wybuch (typy 2, 3, 6), 2 (4, 5, 8), 3 (9, 10, 11), 4 (12). Teleport bossa i śmierć bohatera: 2.
- Trafienie wroga: 10 iskier (`0x416830`). Koniec pocisku typu 6, 11, 16, 19, 22: metoda z tabeli `0x49e0fc`. Smugi za pociskami: `0x421140`.
- Stałe źródła: woda i lawa (`0x41f5b0`), ognisty boss, obie tarcze, szarża typu 5, winda pionowa w motywie 4, wejście do wody.
- Wrogi pocisk (`0x405197..0x40533c`): pole bohatera 70x75 lub 80x75, nietykalny albo związany bohater jest pomijany i pocisk leci dalej. Pajęczyna zostaje na bohaterze (`0x40b490`); jeśli jej 129 kroków trwa dłużej niż 100 kroków związania, wiąże drugi raz.

PORT: osobny generator losowy dla efektów i brak ich w zapisie; smugi powstają w kroku symulacji, w EXE przy rysowaniu; kolejność względem drugiej warstwy kafelków nie jest odtworzona.

## HUD i panel czarów (0.40.3)

- `*.fnt`: nagłówek 34 bajty, potem 256 znaków po 16 bajtów, 8x16, 1 bit na piksel, najstarszy bit z lewej.
- `Data/fonts.frm` podaje tylko cyfrę 0; kolejne cyfry leżą w prawo w `Data/Fonts.pcx`. `0x422240` rysuje liczbę bez zer wiodących z odstępem szerokość+1.
- HUD `0x4219b0`: zdrowie to `f_heart` odsłaniane od dołu, wysokość 43*zdrowie/maksimum; maksimum z `0x49ebd8` (typ 1: 20, typ 7: 25). Co dziesiąta mapa pokazuje `Boss_Panel` i `Boss_Life`.
- Panel wyboru `0x422600`: 384x285 na środku, 12 ikon 40x40 co 96 i 60 pikseli od (31,109), kursor o (-7,-8) od ikony. Wybór czaru (`0x417a10`) kasuje tarczę.
- PORT: sakiewka, głowa z numerem mapy i kamienie-klucze stoją wyżej niż w oryginale, bo dolne rogi zajmują przyciski dotykowe. Rozmiar obrazu 960x540 też jest wyborem portu.

## Menu, pomoc, wyniki i zakończenie (0.40.4)

- Wszystkie ekrany mają 640x480 i stoją na środku. TGA (`0x4107b0`): 16 bitów 555 po 18 bajtach nagłówka, od dolnego wiersza.
- Menu `0x42f090`: krasnale w (110,221) i (286,226), napisy w (200,90), podświetlony wiersz to pas 250x50 z `menuitem.pcx`. Wybór postaci: napis (180,55), poświaty (85,190) i (350,200).
- Tekst TrueType (`0x446310`): y to linia bazowa, następny wiersz niżej o rozmiar+2. Fonty `VIKINGN.TTF` i `AVGARDM.TTF` leżą w archiwum gracza. Znacznik `<0xRRGGBB>` zmienia kolor.
- Fonty `*.fnt` (`0x43ee40`): wiersz 16 + dodatek z `0x43edf0`; proporcjonalne mierzą szerokość znaku (`0x43eb60`).
- Zakończenie `0x427b90`: co 50 kroków nowy krasnal (30 miejsc sortowanych po y), krok 8 px co 4–8 kroków, co 16 kroków 60 iskier, tekst w górę 1 px co 12 kroków w pasie y 20–250.
- PORT: tempo zakończenia przyjęto jak w grze (75 kroków/s); przycisk „Graj dalej”, dotyk i okno wpisywania imienia nie pochodzą z EXE. Po zapisaniu wyniku zakończona wyprawa jest usuwana.

## Klatki bohaterów (0.40.6)

- Czarodziej `0x40aff0`: komórki 80x80, lewa połowa arkusza od x=320. Wojownik `0x40cdc0`: komórki 120x120, lewa część od y=480, liczona od x=600 w lewo (bicz w ataku od 640).
- Arkusz wojownika zależy od żywiołu: bicz, topór, morgensztern, młot (`0x422380`). Tarcza: `Gnome1Fire` / `Gnome2Water`, śmierć: `Gnome1Die` / `Gnome2Die`.
- Klatka chodu trwa 8 kroków. Poza ataku trwa ponad 15 (czarodziej, `0x40af10`) lub 20 kroków (wojownik, `0x40d680`). Śmierć: 39 lub 59 kroków, 4 klatki szerokości 74.
- PORT: przy ataku w powietrzu w lewo EXE wylicza dla wojownika komórkę poza arkuszem; port używa komórek z ziemi. Świat stoi podczas animacji śmierci. Dodatkowe skrócenia pozy z `0x40b940` nie są odtworzone.

### Poprawka do C-20..C-22: pociski a ściany (2026-12-22)

Przypadki `switch` w `0x403210` i `0x402a30` mają numer o jeden mniejszy od rodzaju pocisku (przypadek 0x17 to rodzaj 24). Po ponownym odczycie: żaden zwykły pocisk nie sprawdza ścian, ani przy starcie, ani w ruchu, ani przy trafieniu. Własne zasady mają tylko 11, 16, 18 i 22. Wcześniejsze usuwanie pocisku na ścianie było pomyłką portu.

- 9 (przypadek 8, `0x4058e0`): gdy wiek dzieli się przez 8, a cel jest dalej niż 15 stopni od kierunku lotu, zmiana kierunku o 1/8 obrotu. Pociski wrogów szukają bohatera.
- 10 (przypadek 9): co 24 takty prędkość spada o 1 przeciw kierunkowi rzutu, więc tornado zawraca.
- 24 (`0x40347e`): prędkość pionowa rośnie o 0,1 na takt. Fala z zapasem pokoleń tworzy kopię o wysokość klatki wyżej, o 1 wolniejszą, z ruchem w górę o 1 szybszym. Kopia działa w tym samym takcie. Atak 0 ma 2 pokolenia, atak 4 ma 7 (`0x40dbc0`).
- Starty czarów (`0x40b940`): ±35 od środka; nad stopami 0: 21–30, 1, 2, 6: 25, 3: 20–39, 4: 45, 7: 35; czar 5 startuje ze środka.
