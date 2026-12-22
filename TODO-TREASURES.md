# Brave Dwarves: Back for Treasures, plan do wydania 1.0

Stan na 2026-12-22. Gra bliska części pierwszej: 100 map i 5 dodatkowych w tym samym formacie, dwaj bohaterowie, ci sami bossowie. Nowe są grafiki w osobnych plikach, animacje w `.ini`, muzyka MO3 i dźwięki OGG. Program nie wygląda na spakowany, więc zasady da się odczytać.

## Zasady pracy

1. Zadania idą po kolei. Każde kończy się testem i commitem z numerem zadania.
2. Najpierw dowód z danych albo programu, potem kod. Zgadywanie oznaczamy jako PORT, a rzeczy bez dowodu jako nierozstrzygnięte.
3. Plików gry, obrazów z niej i zdekompilowanego kodu nie publikujemy. Gracz używa własnego pliku danych.
4. Brave Dwarves 1 musi działać cały czas: jej testy przechodzą przy każdej zmianie.
5. [RĘCZNIE] oznacza grę albo decyzję człowieka. Automat takich punktów nie odhacza.

## Etap 1: dane i dowody

- [x] X-01 Archiwum otwiera się obecnym czytnikiem, 724 pliki
- [x] X-02 Wszystkie 105 map czyta `OriginalLevel` bez zmian (sprawdzone jednorazowo)
- [x] X-03 Stały test: wszystkie mapy, grafiki BMP i PCX oraz opisy animacji (`TreasuresDataTest`)
- [x] X-04 Porównanie map z częścią pierwszą: te same stwory, motywy i znaczniki. Nowe: rodzaje kafli 6 i 54, bity 26 i 28 w polu 4 komórki, przedmioty 12, 14, 17, 18, 19, 143, 174, 188. Znaczenie do ustalenia w X-09
- [x] X-05 Obrazy: BMP z przezroczystością (`BmpImage`), JPG na telefonie, odbicie w poziomie
- [x] X-06 Czytnik `creature.ini`, 27 plików `Bullets/*.ini` i `Items/*.anm`: klatki, czasy, rozmiary (`SpriteScript`). `bt_boss_worm.ini` i `bt_flamethrower.ini` wskazują nieistniejące obrazy, ale program nie wymienia tych plików
- [x] X-07 Czcionki (`tahoma.TTF` do menu i wyników, `zepplin.ttf` do pomocy), teksty `str_eng.txt`, `LevelType` z nowymi polami
- [ ] X-08 Dekompilacja programu gotowa (2391 funkcji); zostaje tabela pokrycia funkcji, jak w części pierwszej
- [ ] X-09 Lista różnic zasad względem części pierwszej: `analysis/ROZNICE-TREASURES.md`; zostaje krótka lista „Do ustalenia”

## Etap 2: jeden silnik, dwie gry

- [x] X-10 Rozpoznanie gry po plikach w archiwum przy imporcie (`GameKind.of`)
- [x] X-11 Osobny katalog danych, zapis i wyniki dla każdej gry; stare zapisy części pierwszej bez zmian
- [x] X-12 Wybór gry na starcie, gdy zaimportowano więcej niż jedną
- [x] X-13 Zasady zależne od gry w `GameKind`; testy części pierwszej bez zmian, `TreasuresSessionTest` na 105 mapach

## Etap 3: świat i bohater

- [ ] X-14 Mapy, tła, animowane kafle i windy z nowych grafik widać na telefonie; zostaje porównanie z oryginałem
- [x] X-15 Migotanie lamp (`Light freq`) i błyski na przedmiotach
- [x] X-16 Ruch, skok, drabiny, woda i oddech według programu tej gry
- [x] X-17 Obaj bohaterowie. Warianty „bonus” nie występują na żadnej mapie i program ich nie tworzy
- [ ] X-18 Przedmioty, klucze, drzwi, punkty i dodatkowe życia
- [x] X-19 Program nie rysuje napisów na znakach. Jest tylko podpowiedź o wyborze broni po zebraniu kuli

## Etap 4: walka

- [x] X-20 Czary i bronie: tabela siły, zasięgu, prędkości i kosztu (ruch pocisków w `ROZNICE-TREASURES.md`)
- [ ] X-21 Zwykłe stwory: nietoperz, pełzacz, robak, szkielet, minoszkielet
- [ ] X-22 Boss robak
- [ ] X-23 Boss minotaur
- [ ] X-24 Boss pająk
- [ ] X-25 Żywiołak ognia
- [ ] X-26 Lisz
- [x] X-27 Test każdego bossa skryptem: walka od pełnego zdrowia do otwarcia wyjścia

## Etap 5: dźwięk i ekrany

- [x] X-28 Dźwięki OGG i limity z `Sound.ini`
- [x] X-29 Muzyka MO3: własny odtwarzacz i test wszystkich 24 plików (`Mo3Test`)
- [x] X-30 Menu, wybór bohatera, pomoc, wyniki, obrazki rozdziałów i zakończenie w układzie z programu
- [ ] X-31 Panel gry i księga broni działają; zostaje porównanie panelu z oryginałem
- [ ] X-32 Zapis, hasła i wznowienie po ubiciu aplikacji
- [x] X-33 Bez rejestracji, reklam i łączenia z siecią

## Etap 6: jakość

- [ ] X-34 Automat przechodzi wszystkie 105 map bez wrogów
- [ ] X-35 Dotyk, pad, klawiatura, język polski i angielski
- [x] X-36 60 kl./s na Huawei na mapach z największą liczbą stworów
- [ ] X-37 Dwie godziny automatycznej gry bez błędu i wzrostu pamięci
- [ ] X-38 Emulatory Androida 5 i 15, uszkodzone pliki, brak miejsca, przerwany import

## Etap 7: wydanie

- [ ] X-39 Wersja testowa na GitHubie po decyzji właściciela
- [ ] X-40 [RĘCZNIE] Kampania, mapy 1–50
- [ ] X-41 [RĘCZNIE] Kampania, mapy 51–100 i 5 dodatkowych
- [ ] X-42 [RĘCZNIE] Pięciu bossów, dotyk, muzyka, porównanie z oryginałem
- [ ] X-43 Poprawki zgłoszeń z X-40..X-42
- [ ] X-44 README, lista różnic, historia zmian i przegląd zgodności
- [ ] X-45 [RĘCZNIE] Decyzja o wydaniu
- [ ] X-46 Podpisane APK, suma kontrolna i wydanie z pełną obsługą tej gry

## Gotowe, gdy

- całą kampanię przeszedł człowiek,
- każda różnica względem oryginału jest poprawiona albo opisana,
- część pierwsza działa tak jak wcześniej.

## Ryzyka

- Muzyka MO3 ma próbki w MP3. Port ma własny dekoder, więc nie zależy od wersji Androida.
- Zmiana wspólnych zasad może zepsuć część pierwszą. Pilnuje tego 284 wspólnych sprawdzeń (X-13).
