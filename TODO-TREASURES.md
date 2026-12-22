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
- [ ] X-07 Czcionki `.fnt`, teksty `str_eng.txt`, `LevelType` z nowymi polami `Lift animation frames` i `Light freq`
- [ ] X-08 Dekompilacja programu gotowa (2391 funkcji); zostaje tabela pokrycia funkcji, jak w części pierwszej
- [ ] X-09 Lista różnic zasad względem części pierwszej: tabele, przedmioty i mapy gotowe (`analysis/ROZNICE-TREASURES.md`); ruch, stwory i bossowie też; zostają mapy 1001–1005 i lista „Do ustalenia”

## Etap 2: jeden silnik, dwie gry

- [x] X-10 Rozpoznanie gry po plikach w archiwum przy imporcie (`GameKind.of`)
- [x] X-11 Osobny katalog danych, zapis i wyniki dla każdej gry; stare zapisy części pierwszej bez zmian
- [x] X-12 Wybór gry na starcie, gdy zaimportowano więcej niż jedną
- [x] X-13 Zasady zależne od gry w `GameKind`; testy części pierwszej bez zmian, `TreasuresSessionTest` na 105 mapach

## Etap 3: świat i bohater

- [ ] X-14 Mapy, tła, animowane kafle i windy z nowych grafik widać na telefonie; zostaje porównanie z oryginałem
- [ ] X-15 Migotanie świateł (`Light freq`)
- [x] X-16 Ruch, skok, drabiny, woda i oddech według programu tej gry
- [ ] X-17 Obaj bohaterowie i ich warianty `Gnome1Bonus` i `Gnome2Bonus`: kiedy się pojawiają i co zmieniają
- [ ] X-18 Przedmioty, klucze, drzwi, punkty i dodatkowe życia
- [ ] X-19 Runy i napisy na kamieniach

## Etap 4: walka

- [ ] X-20 Czary i bronie: tabela siły, zasięgu, prędkości i kosztu
- [ ] X-21 Zwykłe stwory: nietoperz, pełzacz, robak, szkielet, minoszkielet
- [ ] X-22 Boss robak
- [ ] X-23 Boss minotaur
- [ ] X-24 Boss pająk
- [ ] X-25 Żywiołak ognia
- [ ] X-26 Lisz
- [ ] X-27 Test każdego bossa skryptem: walka od pełnego zdrowia do otwarcia wyjścia

## Etap 5: dźwięk i ekrany

- [ ] X-28 Dźwięki OGG działają; zostaje odczyt `Sound.ini`
- [ ] X-29 Muzyka MO3: sprawdzić kompresję próbek, napisać odtwarzacz i test (wspólny z Brave Dwarves 2, T-32)
- [ ] X-30 Menu, wybór bohatera, pomoc, wyniki i zakończenie działają; zostaje układ napisów według programu i animacja zakończenia
- [ ] X-31 Panel gry i księga broni działają; zostaje porównanie panelu z oryginałem
- [ ] X-32 Zapis, hasła i wznowienie po ubiciu aplikacji
- [ ] X-33 Bez rejestracji, reklam i łączenia z siecią

## Etap 6: jakość

- [ ] X-34 Automat przechodzi wszystkie 105 map bez wrogów
- [ ] X-35 Dotyk, pad, klawiatura, język polski i angielski
- [ ] X-36 60 kl./s na Huawei na mapach z największą liczbą stworów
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

- Muzyka MO3 może mieć próbki w MP3; wtedy potrzebny jest dekoder. Android ma własny, ale trzeba sprawdzić jego użycie na wersjach od 5.0.
- Zmiana wspólnych zasad może zepsuć część pierwszą. Pilnuje tego 284 wspólnych sprawdzeń (X-13).
