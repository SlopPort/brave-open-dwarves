# Brave Dwarves 2: plan do wydania 1.0

Stan na 2026-12-22. Inna gra na tym samym formacie archiwum: 12 krain złożonych z 1363 ekranów (Gold), sklep, mapa świata, 24 opisy postaci i stworów, 33 pliki broni.

## Zasady pracy

1. Zadania idą po kolei. Każde kończy się testem i commitem z numerem zadania.
2. Najpierw dowód z danych albo programu, potem kod. Zgadywanie oznaczamy jako PORT, a rzeczy bez dowodu jako nierozstrzygnięte.
3. Plików gry, obrazów z niej i zdekompilowanego kodu nie publikujemy. Gracz używa własnego pliku danych.
4. Brave Dwarves 1 musi działać cały czas: jej testy przechodzą przy każdej zmianie.
5. [RĘCZNIE] oznacza grę albo decyzję człowieka. Automat takich punktów nie odhacza.

## Etap 1: dane

- [x] T-01 `BD2.dat` wydobyty z instalatora bez uruchamiania go
- [x] T-02 Czytnik archiwum i ekranów, test na obu wydaniach (`Bd2RoomTest`)
- [x] T-03 Obrazy: BMP 8 i 24 bity, JPEG pod nazwą `.bmp`, maska z pliku z końcówką `a`
- [x] T-04 Czytnik `.ini` i `.anm`: powierzchnie, klatki, czasy, zdarzenia, skoki `GOTO`
- [x] T-05 453 elementy: grupa, kolejność rysowania, przeszkoda, woda, drabina, wrogość, ukryty klejnot
- [x] T-06 Przedmioty, bronie, zdrowie stworów, sklep i mapa świata z plików tekstowych
- [ ] T-07 Nieustalone pola ekranu: rodzaj migotania świateł, stwory (`0x100`, ostatnie pole), rekordy końcowe. Ustalone z programu: ekran ma dla zasad 800x544, a pole na pozycji 68 oznacza ekran końcowy krainy (w Gold dokładnie jeden na krainę; w polskim wydaniu ma go 6 z 7 krain)
- [x] T-08 Układ krain: kierunek osi, ekran startowy, połączenia, pliki `.txt` przy ekranach
- [x] T-09 Oba wydania mają ten sam format. Gold: 12 krain i 1363 ekrany. Polskie: 7 krain i 666 ekranów, a w krainie Winter nie ma kluczy. Obsługujemy oba

## Etap 2: skąd wziąć zasady

Program jest spakowany, więc to decyduje o dokładności portu.

- [x] T-10 Program jest spakowany (sekcje bez nazw, entropia 8,0) i bez rozpakowania nie da się odczytać kodu. Jawne są: siła, zasięg, prędkość i ruch broni, zdrowie stworów, przedmioty, sklep, windy, klucze. Ukryte są: ruch bohatera i zachowanie stworów
- [x] T-11 [RĘCZNIE] Decyzja właściciela z 2026-12-22: zasady odczytujemy z rozpakowanego programu, tylko na jego komputerze
- [ ] T-12 Porównanie z „Back for Treasures”: które zasady i formaty są wspólne
- [ ] T-13 [RĘCZNIE] Nagrania z oryginału: chodzenie, skok, spadanie, schody, broń, obrażenia
- [ ] T-14 Pomiary z nagrań zapisane jako tabela z dokładnością; każda wartość oznaczona źródłem

## Etap 3: podgląd na telefonie

- [x] T-15 Import `BD2.dat` i wybór gry (wspólne z X-10..X-12)
- [x] T-16 Rysowanie ekranu 800x600: tło, elementy, przedmioty, stwory
- [x] T-17 Światła i oświetlenie ekranu (sposób mieszania barw to wybór portu)
- [x] T-18 Przechodzenie między ekranami i wczytywanie sąsiadów bez przycięć
- [ ] T-19 Pamięć: limit grafik wczytanych naraz, pomiar na Huawei

## Etap 4: bohater i świat

- [x] T-20 Kolizje: siatka 50x35 pól po 16 pikseli z prostokątów elementów; maski nie biorą udziału. Schody to ukośne drabiny
- [x] T-21 Chodzenie, skok, spadanie, schody, woda (sama woda nie zmienia ruchu)
- [x] T-22 Obaj krasnale i ich animacje: z kosturem i z toporem (0.50.0)
- [ ] T-23 Monety, klejnoty, butelki, skrzynie, worki, klucze, worek z niespodzianką i klejnoty ukryte w skale (gotowe); zostają strzałki
- [x] T-24 Teleporty, windy, ukryte platformy, rozbijanie kamieni i sklep za przejściem
- [x] T-25 Sklep, ceny, pierścienie i automat do gry (tylko pieniądze z gry). Wybór portu: układ strony sklepu i równe szanse obrazków automatu
- [ ] T-26 Mapa krainy gotowa (0.50.0); zostaje mapa świata i przejścia między 12 krainami

## Etap 5: walka

- [x] T-27 Rodzaje ruchu pocisków: prosty, balistyczny, śledzący, toczący, burza, wokół postaci, młot i pozostałe
- [x] T-28 Wszystkie 33 pliki broni: siła, zasięg, prędkość, przeładowanie, efekty, pomocnicy i zmiana broni
- [x] T-29 Stwory chodzące, latające i pływające; zachowanie każdego typu
- [x] T-30 Bossowie: Golem, Golem2, Gribarus, Knight
- [x] T-31 Efekty trafień i cząsteczki

## Etap 6: dźwięk i ekrany

- [ ] T-32 Odtwarzacz MO3 (wspólny z X-29)
- [x] T-33 Dźwięki OGG i odgłosy otoczenia z ekranów
- [x] T-34 Menu, 16 epizodów z ustawień gry (krain w danych jest 12, różnicę trzeba wyjaśnić), pomoc, wyniki, napisy końcowe
- [x] T-35 Panel gry, wybór broni, podgląd mapy
- [x] T-36 Zapis odporny na przerwanie, wznowienie po ubiciu aplikacji
- [x] T-37 Bez rejestracji, reklam i łączenia z siecią

## Etap 7: jakość

- [x] T-38 Automat sprawdza, że z ekranu startowego da się dojść do końca każdej krainy. Gold: 12 z 12 krain. Polskie wydanie: 6 z 7, bo jego Winter ma tylko 17 ekranów i żadnego końcowego. Automat pomija stwory (`tests/reach`)
- [ ] T-39 Dotyk dla skoku, broni i sklepu oraz klawiatura (gotowe); zostaje sprawdzenie z prawdziwym padem
- [ ] T-40 Język polski i angielski interfejsu portu
- [ ] T-41 60 kl./s na Huawei na najbogatszych ekranach
- [ ] T-42 Dwie godziny automatycznej gry bez błędu i wzrostu pamięci
- [ ] T-43 Emulatory Androida 5 i 15, uszkodzone pliki, brak miejsca, przerwany import

## Etap 8: wydanie

- [ ] T-44 Pierwsza wersja testowa: jedna kraina od początku do końca
- [ ] T-45 [RĘCZNIE] Ocena fizyki i walki obok oryginału; poprawki
- [ ] T-46 Druga wersja testowa: wszystkie krainy
- [ ] T-47 [RĘCZNIE] Przejście wszystkich krain i 4 bossów
- [ ] T-48 [RĘCZNIE] Dotyk, muzyka, sklep
- [ ] T-49 Poprawki zgłoszeń z T-45..T-48
- [ ] T-50 README, lista różnic, historia zmian i przegląd zgodności
- [ ] T-51 [RĘCZNIE] Decyzja o wydaniu
- [ ] T-52 Podpisane APK, suma kontrolna i wydanie z pełną obsługą tej gry

## Gotowe, gdy

- człowiek przeszedł grę od początku do napisów końcowych,
- zasady dobrane z pomiarów, a nie z programu, są opisane jako przybliżone,
- część pierwsza i „Back for Treasures” działają tak jak wcześniej.

## Ryzyka

- Program jest odczytany, ale każdą zasadę trzeba przenieść osobno; do tego czasu walka i stwory nie działają.
- Gracz musi zainstalować grę na komputerze i skopiować `BD2.dat` na telefon.
- Dużo grafik: słabsze telefony mogą wymagać mniejszej liczby obrazów w pamięci.
