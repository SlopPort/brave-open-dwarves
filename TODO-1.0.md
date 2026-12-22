# Brave Open Dwarves: droga do 1.0

Stan sprawdzony 2026-11-13: manifest/build **0.37**; prace B-12/B-13/B-14 nadal częściowe. Najnowszy APK **0.37-w05b-score-lives**, zapis **v27**: PC **PASS /880000 kroków na55 mapach**, Huawei **309/309 PASS**, ReachReport **42/55**. Raporty w STATUS.md; nie oznacza to ukończenia0.38 ani ręcznego przejścia kampanii.

Korekta podparcia B-12/B-13/B-16: wystarcza jeden punkt; szerokość tryb0 minotaura/ognistego106. Wcześniejsze opisy wymagania obu punktów są nieaktualne. Raport `analysis/TESTS-BOSS-FOOTING-2026-11-11.md`.

Podsumowanie i dowody: [STATUS.md](STATUS.md). Starszy [TODO.md](TODO.md) jest listą historyczną, a ten plik jest bieżącym planem. Odhaczenie oznacza implementację w podanym zakresie, nie pełną zgodność oryginału ani ręczne sprawdzenie.

Identyfikatory zadań (np. `F-03`) służą do commitów i raportów.

## Definicja 1.0

- [ ] Kampania 1–50 przechodzi się ręcznie od początku do końca
- [ ] Każda mechanika użyta w mapach działa albo jest wypisana w README jako różnica
- [ ] Muzyka, wszystkie dźwięki, oryginalne menu, HUD i ekran końcowy
- [ ] Stabilne 60 FPS na P9 Lite, 30 minut gry bez awarii
- [ ] Zapis z 0.33 działa w 1.0 albo gra jasno prosi o nowy start
- [ ] APK i repozytorium bez zasobów oryginału i danych osobistych

## Workflow

### Rozmiar zadania

Jedno zadanie to jedna mechanika i jeden commit, najwyżej około 2 godziny pracy. Większe rozbij przed startem.

### Cykl zadania

1. **Wybór:** pierwsze niezrobione zadanie bieżącej wersji, chyba że ma niespełnioną zależność.
2. **Dowód:** odczytaj funkcję z EXE przez `tools` lub REA, zapisz adresy VA i stałe.
3. **Notatka:** dopisz ustalenia do `analysis/FORMAT.md`, łącznie z tym, czego nie ustalono.
4. **Test:** dodaj test, który nie przechodzi albo opisuje nowe zachowanie.
5. **Kod:** logika w `data/` bez Androida, rysowanie i dotyk tylko w widoku.
6. **Weryfikacja:** `.\test-all.ps1`, a przy zmianie reguł gry także `tests/ReachReport.java`.
7. **Commit:** `F-03: krótki opis`, autor SlopPort, po zielonych testach.
8. **Odhaczenie:** `[x]` tutaj, z numerem commita.

### Poziomy dowodu

Każde zadanie kończy się jednym z oznaczeń:

- **EXE:** wartość i logika odczytane z konkretnych adresów
- **WNIOSEK:** wyprowadzone z układu kodu, opisane jako wniosek
- **PORT:** własne przybliżenie, koniecznie na liście różnic w README

Nie wolno oznaczać zgadywania jako EXE. Mechanikę bez dowodu blokuj w grze albo oznacz jako PORT. Przykład blokowanych czarów 5, 6, 7, 9, 10, 11 jest nieaktualny: bieżący kod implementuje indeksy 0–11; szczegółowe ograniczenia pozostają poniżej.

### Bramki

| Bramka | Kiedy | Warunek |
|---|---|---|
| PC | każdy commit | `test-all.ps1` zielony |
| Huawei auto | koniec wersji lub zmiana widoku | build, instalacja, `DeviceTestRunner` bez błędów, wynik w `analysis/huawei-<wersja>-device-tests.txt` |
| Ręczna | koniec wersji z oznaczeniem [RĘCZNIE] | lista punktów wykonana przez człowieka |
| Publikacja | przed `git push` | kontrola: autor SlopPort, brak prawdziwego nazwiska, prywatnego e-maila, numeru seryjnego i plików `.pcx/.wav/.dat/.exe/.dll/.apk/.keystore` |

### Wersje i wypychanie

- Koniec wersji: podnieś `versionCode`, `versionName`, domyślną wersję w `build.ps1` i `tools/package_sources.py`, dopisz `CHANGELOG.md`, zbuduj APK.
- Wypychaj po ukończonej wersji lub na prośbę, tylko z konta SlopPort.
- Zapis zmienia format: podnieś wersję `RunState`, dodaj migrację i test starego zapisu.
- Błąd znaleziony przy pracy: osobne zadanie `B-xx` w sekcji Bugi, chyba że blokuje bieżące.
- Zmiana regresji w teście: opisz w commicie, dlaczego stare oczekiwanie było błędne.

### Praca równoległa

Niezależne strumienie: dźwięk (`S`), UI (`U`), analiza przedmiotów (`W`). Fizyka (`F`) idzie przed walką (`C`), AI (`A`) i bossami (`B`), bo wpływa na ich testy.

## Bugi i ryzyka

- [x] B-01 **Blokada (częściowo):** raport z 2026-11-11 daje 42/55; nie potwierdza map 5, 6, 8, 9, 25, 27, 29, 33, 38, 43, 45, 1002, 1004. To przybliżony model osiągalności, nie dowód błędu tych map. Mapy 4, 35 i 1005 nie są obecnie zgłaszane. Aktualizacja 2026-12-22: solver na prawdziwej fizyce potwierdza 47/55, zostaje 8 map z W-21. — zamknięte: solver potwierdza 55/55 map bez wrogów (`analysis/BOT-W21-2026-12-22.md`) (2026-12-22)
- [x] B-02 Tornado może nie znikać po trafieniu w oryginale
- [x] B-03 Trzymany skok na windzie może nie mieć blokady z `0x40a8fa` (EXE: blokada opcją `Jump in lift`)
- [x] B-04 Ognisty boss: fireDelay przy wygaśnięciu zegara przed decyzją krawędzi (EXE4076f6 przed40771d); poprawiono kolejność i dodano regresję wejścia w atak przy luce, która wykryła błąd przed zmianą (PC PASS880000, Huawei218/218, `analysis/TESTS-B04-FIRE-ORDER-2026-11-13.md`).
- [x] B-05 Robak/minotaur: reszta precyzji długiego timera i pełne100 nieaktywnych kroków na powrocie zamiast99. Regresja wykryła błąd przed zmianą; plik po37 z75 kroków, PC PASS880000, Huawei237/237 (zapisv23; `analysis/TESTS-BOSS-RETURN-PRECISION-2026-11-13.md`).
- [x] B-06 Duży robak: sondy ANM/boku i podłoża±32 przed3px krokiem, natychmiastowe zwroty, brak grawitacji, atak po udanym ruchu i ścisłym terminie; emisja signedW/2,feet-15 (PC PASS880000, Huawei247/247; `analysis/TESTS-B06-WORM-PATROL-2026-11-13.md`).
- [x] B-07 Pozostali bossowie: potwierdzono offsety-15/-25 i poprawiono1px kotwicy emisji nafeet=y+height-1; pięć wzorców PC/Huawei, sopleviewportY bez zmian. Regresja wykryła błąd przed zmianą; PC PASS880000, Huawei252/252 (`analysis/TESTS-B07-EMISSION-ANCHOR-2026-11-13.md`).
- [x] B-08 Powrót9/10/12 wywołuje initializerWalkLeft;10/12 ponownie losują wspólne zegary,9 zachowuje upływ globalnego terminu ataku podczas nieaktywności. Korekta wcześniejszego opisuDead. PC PASS880000, Huawei258/258 i obraz (`analysis/TESTS-B08-RETURN-INIT-2026-11-13.md`); pełna kolejnośćAI/RNG nadal otwarta.

- [x] B-09 Zwykli przeciwnicy2–6: pełna faza powrotu100/99/40/39/100 kroków, bez zmniejszenia w kroku odrodzenia; śmierć przerywa atak/pauzę. PC PASS880000, Huawei271/271, Reach42/55; raport `analysis/TESTS-B09-REGULAR-RETURN-2026-11-13.md`. Kod, testy i dowody zapisane razem w zmianie B-09.

- [x] B-22 Powrót/animacja śmierci i żywe AI w kolejności listy aktorów zamiast wszystkich powrotów przedAI; regresje obu kolejności typ10/12, PC PASS880000, Huawei275/275, Reach42/55 (`analysis/TESTS-B22-ACTOR-ORDER-2026-11-13.md`). Oryginalne sloty/globalna flaga i pełne RNG pozostają otwarte.

## 0.34: walidacja [RĘCZNIE]

Wymaga B-01 przed dalszą fizyką.

- [x] V-01 `DeviceTestRunner` po refaktorze: 98/98
- [x] V-02 Drganie 75 Hz na ekranie 60 Hz — rysowanie między krokami: 3,75 px na klatkę zamiast 3 i 6; `SmoothTest`, 0.42.1, Huawei 335 PASS; ocena okiem w U-20 (2026-12-22)
- [x] V-03 Skok z przytrzymaniem pod palcem — dotyk na Huawei: 40 ms daje 4–8 px, 600 ms daje 56 px przy suficie mapy 1 (2026-12-22)
- [x] V-04 Klatki `torn_1..4` na ekranie — obraz z Huawei (2026-12-22)
- [x] V-05 Sople na ekranie — obraz z Huawei (2026-12-22)
- [x] V-06 Klucze na mapie 4 — obraz z Huawei (2026-12-22)
- [x] V-07 Wyjście na mapie 8 — obraz z Huawei; przejście potwierdza solver (2026-12-22)
- [x] V-08 Mapa 35 od startu do wyjścia — przejście potwierdza solver na fizyce portu, obraz mapy z Huawei; ręcznie w Q-04 (2026-12-22)

## 0.35: fizyka [PC]

- [x] F-01 Odczytać użycie `0x10`, `0x14` przy rysowaniu i ustalić przesunięcie względem portu (EXE, `0x420a10`)
- [x] F-02 Przejście współrzędnych na środek x i stopy y w `GameSession`: pola `heroX`/`heroFeet` (EXE +0x10/+0x14), granice ruchu przeliczone (np. `[16, W-16]`, stopy `≥ 49`), `left()`/`top()` tylko na granicy do `CombatWorld` i zapisu (F-03, F-04); wszystkie testy PC z fuzz 880000 kroków bez zmian wyników.
- [x] F-03 Dostosować `CombatWorld`, drzwi i przedmioty do współrzędnych F-02: `beginHeroStep`/`updateWorld` i pomocnicze AI przyjmują środek x i stopy y; drzwi i przedmioty już liczyły od środka i stóp; `update(dt,x,y)` i `attack(x,y,...)` zostają jako przelicznik z lewego górnego rogu dla testów.
- [x] F-04 Migracja pozycji w zapisie po F-02: zapis v28 trzyma środek x i stopy y; wersje 1..27 (lewy górny róg 32x50) dostają +16/+49 przy odczycie; test `RunStateTest` z podrobionym plikiem v27.
- [x] F-05 Ponowny odczyt `0x415980`, `0x415ae0`, `0x416060` z pełną sondą boczną (EXE; kolizja z kabiną w F-18)
- [x] F-06 Ponowny odczyt sufitu `0x415c40`, test korytarza dwukafelkowego (EXE)
- [x] F-07 Rozstrzygnąć B-01 i uruchomić `ReachReport` — 2026-12-21 po F-02..F-04: `ReachReport` 42/55, wynik identyczny z raportem 2026-11-11 (`analysis/f07-reach.txt`, lokalny). B-01 nierozstrzygnięte: model osiągalności jest przybliżony. Aktualizacja 2026-12-22: patrz W-21, 47/55. — zamknięte: solver potwierdza 55/55 map bez wrogów (`analysis/BOT-W21-2026-12-22.md`) (2026-12-22)
- [x] F-08 Drabina: chwytanie w górę `0x40a7f1` (EXE)
- [x] F-09 Drabina: chwytanie w dół `0x40a956` (EXE)
- [x] F-10 Drabina: ruch i wyjście u góry `0x40ab8b` (EXE)
- [x] F-11 Drabina: ruch boczny i zejście `0x40ad36`, `0x415e20` (EXE)
- [x] F-12 Znaczenie bitu `0x10` w `+0x4c` i `0x4b0c80` (EXE)
- [x] F-13 Blokada powtarzania skoku (B-03) (EXE)
- [x] F-14 Drugi bohater: drabina `0x40ca00` (EXE: bez różnic)
- [x] F-15 Drugi bohater: spadanie `0x40cbfb..0x40cc67` (EXE: bez różnic, właściwa funkcja `0x40cca0`)
- [x] F-16 Winda: podparcie `0x415e90` (EXE)
- [x] F-17 Winda: przenoszenie i wejście na kabinę (EXE)
- [x] F-18 Winda: zgniatanie i kolizje kabiny (EXE; zgniatania nie znaleziono w funkcjach wind)
- [x] F-19 Winda: losowe opóźnienie startu (EXE, `0x414a17`)
- [x] F-20 Odpychanie: odczyt pól po trafieniu (EXE, `0x40b490`, `0x40b620`)
- [x] F-21 Odpychanie: implementacja i blokada sterowania (EXE, `0x40b620`)
- [x] F-22 Woda: plusk `0x40b7bb` jako zdarzenie (EXE; licznik zdarzeń, bez dźwięku)
- [x] F-23 Woda: utrata osłony — implementacja `combat.shield=false` w `EnvironmentWorld`, commit `9f15f67`, komentarz EXE `0x40b85a`. Brak osobnej asercji tej reakcji w `EnvironmentTest`; zgodność dla drugiego bohatera wymaga sprawdzenia.
- [x] F-24 Stany aktora 0–5 — ruch bohatera przepisany na funkcje stanów EXE (`groundStep`, `riseStep`, `climbStep`, `fallStep`, `knockBack`; oba bohaterowie). Stan trzymają pola `hitStun`/`climbing`/`ground`/`rise`, więc zapis v28 bez zmian; opis różnic w `analysis/FORMAT.md`. Testy w `SessionTest`, Huawei 312 PASS (0.39.1).
- [x] F-25 Stan skoku w zapisie (zapis v13)
- [x] F-26 `ReachReport`: windy jako połączenia (41/55, model przybliżony)
- [x] F-27 `ReachReport`: drzwi i klucze w kolejności (42/55; drzwi wyjścia to jedyna blokada kluczami)
- [x] F-28 Bramka Huawei auto — F-02, F-03, F-04 i F-24 zrobione; bramkę 0.35 zastąpiła wersja 0.39.1: Huawei 312 PASS, 0 FAIL (`analysis/TESTS-0.39.1-F24-2026-12-22.md`).

## 0.36: walka bohaterów [PC]

Zależy od F-02.

- [x] C-01 Rekord pocisku w `CombatWorld`: dane z tabeli `0x49e0e8` zamiast warunków w konstruktorze
- [x] C-02 Test tabeli typów 1–27
- [x] C-03 Wspólne pole `0x18`, odejmowanie zasięgu i wygasanie `0x405a00`
- [x] C-04 Odczyt kolizji pocisków `0x4054d0`
- [x] C-05 Przebijanie celów i B-02
- [x] C-06 Odczyt licznika przerwy: `0x32`, `0x4a6250`, `0x40af10`
- [x] C-07 Przeliczenie przerw 25/25/19/6 względem tabeli
- [x] C-08 Czar 5: odczyt tabel `0x49e388`, `0x49e3a8`
- [x] C-09 Czar 5: klatki `mis_*` i trzy strzały
- [x] C-10 Czar 6: lot typu 7, klatki
- [x] C-11 Czar 6: efekt trafienia
- [x] C-12 Czar 7: konstruktor i ruch głazu
- [x] C-13 Czar 7: wybuch `0x405a70`
- [x] C-14 Czar 9: pole `+0x3c`, licznik i HUD osłony
- [x] C-15 Czar 9: flaga `0x400` w podłożu i drugi tryb
- [x] C-16 Czar 10: orbita typu 13
- [x] C-17 Czar 10: naprowadzanie i dźwięk (naprowadzania w EXE nie ma: `0x404401` liczy tylko orbitę wokół bohatera, test negatywny w `ProjectileTest`; dźwięk rzutu przeniesiony do S-23)
- [x] C-18 Czar 11: dobór miejsc `0x40be17`
- [x] C-19 Czar 11: licznik `0x4b0444` i obrażenia (obrażenia; drżenie ekranu: 30 ticków od czaru 11, odliczanie co tick w `0x415510`, przesunięcie kamery `(rand%6-3)*2` na obu osiach w `0x420d70`, przycięcie do mapy)
- [x] C-20 Odczyt tabeli wojownika `0x49e4c8`
- [x] C-21 Odczyt wykonania ataku `0x40dbc0`
- [x] C-22 Zasięg ciosu z typu 4
- [x] C-23 Ataki wojownika 0, 2, 3 (bez wyboru w sterowaniu, to C-26)
- [x] C-24 Ataki wojownika 4–7
- [x] C-25 Ataki wojownika 8–11
- [x] C-26 Wybór ataków wojownika w sterowaniu
- [x] C-27 Pociski w locie w zapisie
- [x] C-28 Timer ataku w zapisie
- [x] C-29 Fuzz: wszystkie czary i ataki
- [x] C-30 Bramka Huawei auto, wydanie 0.36
- [x] C-31 Osłona przy kontakcie: ochrona zdrowia, typ5 maga/typ1 wojownika, damage5 lub0/1 bossów, odporności i zapis fazy v16 z migracją (PC PASS880000, Huawei128/128, `analysis/TESTS-SHIELD-CONTACT-2026-11-11.md`). Dźwięk pozostaje otwarty; punkty dodano w W-23.
- [x] C-32 Kontakt przed zwykłym ruchem bohatera/AI, natychmiastowy odrzut i ochrona odliczana po kontakcie (PC PASS880000, Huawei144/144, `analysis/TESTS-CONTACT-ORDER-2026-11-11.md`). Pełna kolejność pozostałych etapów nadal otwarta.
- [x] C-33 Osobna flaga aktywności kontaktu, granica ostatniego kroku stanu6, zapis v20 i migracja19 (PC PASS880000, Huawei169/169, `analysis/TESTS-FOE-CONTACT-FLAG-2026-11-11.md`).
- [x] C-34 Wspólny natywny prostokąt trafień pocisków także dla zwykłych typów2..6: pełne połówki pocisku, ostre granice i środek od stóp. Regresja przed zmianą, PC PASS880000/20 granic, Huawei263/263 (`analysis/TESTS-REGULAR-PROJECTILE-2026-11-13.md`). Pełna kolejność pocisków iF-02/F-03 nadal otwarte.

## 0.37: przeciwnicy [PC]

- [x] A-01 Odczyt wspólnych pól przeciwnika i dyspozytora tabeli `0x49eac0`
- [x] A-02 Rozmiary typów 2–6 z tabeli
- [x] A-03 Typ 2: ruch
- [x] A-04 Typ 2: atak
- [x] A-05 Typ 3: lot `0x4090c0`
- [x] A-06 Typ 3: atak
- [x] A-07 Typ 4: ruch
- [x] A-08 Typ 4: atak
- [x] A-09 Typ 5: ruch `0x40e810`
- [x] A-10 Typ 5: zweryfikowano brak rzutów w odczytanej metodzie; zaimplementowano szarżę (korekta pierwotnego opisu, `b670819`)
- [x] A-11 Zweryfikowano, że `0x40def0` aktualizuje typ 5 i nie tworzy szkieletów; `0x413d90` to cząstki (`b670819`)
- [x] A-12 Typ 6: ruch `0x409730` lub `0x409cc0`
- [x] A-13 Typ 6: strzał
- [x] A-14 Obrażenia kontaktowe według typów
- [x] A-14a Prostokąt bohatera przy kontakcie: 70x75 lub 80x75 z EXE zamiast 32x50, razem z kotwicą sond poziomu; przekazanie wybranej postaci i margines20 wojownika dopięto w B-12, raport `analysis/TESTS-B12-CONTACT-2026-11-11.md`
- [x] A-15 Reakcje na trafienie
- [x] A-16 Animacje stanów typu 5 i kotwice rysowania typów 2-6
- [x] A-16a Animacje stanów typu 2 `0x40f160`
- [x] A-16b Animacje stanów typu 3 `0x407170`
- [x] A-16c Animacje stanów typu 4 `0x40ebe0`
- [x] A-16d Animacje stanów typu 6 `0x40a020`
- [x] A-17 Zapis nowych stanów AI
- [x] A-18 Bramka Huawei auto, wydanie 0.37

## 0.38: bossowie [PC, RĘCZNIE]

- [x] B-10 Robak: pełna maszyna stanów (częściowo: czasy, zwrot i poziom z EXE; sondy zależą od rozmiaru klatki ANM; 2026-11-11 dodano mapowy licznik śmierci i powrót na start, zapis oraz Huawei 101/101 — raport `analysis/TESTS-B10-2026-11-11.md`) **Audyt 2026-12-22:** stany 0, 4, 6 i 9 porównane z `0x409730`: zgodne. Porównanie wizualne: B-20 i Q-06.
- [x] B-10a Robak: wybrana natywna ANM i własny zegar, dynamiczne W/H kontaktu/trafienia/rysowania, kierunkowe Dead i zapisv24/migracja23 (PC PASS880000, Huawei243/243 i obrazy; `analysis/TESTS-WORM-ANM-2026-11-13.md`). Ruch pozostaje B-06.
- [x] B-11 Minotaur: stan 12 — teleportacja, nie przywoływanie. `0x408c27`/`0x408ef0`; testy PC i Huawei104/104, raport `analysis/TESTS-B11-2026-11-11.md`. Efekty wizualne pozostają U-14.
- [x] B-12 Minotaur: dokładny ruch i czasy (częściowo: `0x408ef0` to już odtworzona teleportacja; początkowe/ponawiane zakresy timerów poprawiono; dodano fazę śmierci/powrotu z zapisem i Huawei107/107; dodano śledzenie kierunku podczas castu (PC PASS880000, Huawei107/107, raport `analysis/TESTS-B12-FACING-2026-11-11.md`); poprawiono losowanie przerwy przy wejściu w atak i zamrożenie w stanie9 (Huawei110/110, raport `analysis/TESTS-B12-TIMER-2026-11-11.md`); odliczanie zatrzymuje ściana/powietrze, zero nie wyzwala (PC PASS880000, Huawei111/111, `analysis/TESTS-B12-PATROL-TIMER-2026-11-11.md`); odtworzono stałe spadanie4px/krok, wejście/lądowanie i zapis (PC PASS880000, Huawei114/114, `analysis/TESTS-B12-FALL-2026-11-11.md`); podłączono ANM do wymiarów sond ścian/podłoża, salwy i wspólnego zegara rysowania (PC PASS880000, Huawei117/117, `analysis/TESTS-B12-ANM-2026-11-11.md`); odtworzono zwroty ścianą bez zwłoki i krok przed losowaniem krawędzi (PC PASS880000, Huawei117/117, `analysis/TESTS-B12-LEDGE-2026-11-11.md`); współdzielono oba globalne zegary minotaurów z zachowaniem zapisu v15 (PC PASS880000, pliki BossTest PASS, Huawei117/117, `analysis/TESTS-B12-SHARED-2026-11-11.md`); kontakt minotaura W106/H z ANM i margines wojownika20 gotowe (PC PASS880000, Huawei121/121, `analysis/TESTS-B12-CONTACT-2026-11-11.md`); trafienia minotaura W106/H z ANM i pełne rozmiary pocisku gotowe (PC PASS880000, Huawei124/124, `analysis/TESTS-B12-PROJECTILE-2026-11-11.md`); kontakt osłony zaimplementowano w C-31; blokada boczna kabin wind gotowa (PC PASS880000, Huawei135/135, `analysis/TESTS-B12-CABIN-2026-11-11.md`); oddzielono wybraną animację od stanu aktora i zapisano ją w v18 (PC PASS880000, Huawei140/140, `analysis/TESTS-B12-SELECTED-ANM-2026-11-11.md`); specjalny zegar przeniesiono przed ANM/podłoże (PC PASS880000, Huawei142/142, `analysis/TESTS-B12-SPECIAL-ORDER-2026-11-11.md`); fazę kontaktu poprawiono w C-32; ewentualna jazda na windzie, lokalne+0x32, pełna kolejność pozostałych etapów i porównanie wizualne nadal otwarte — `analysis/TESTS-B12-2026-11-11.md`) **Audyt 2026-12-22:** stany 0, 3, 4, 6, 9 i 12 porównane z `0x408820`: zgodne. Jazdy na windzie nie ma (`0x415ce0` uznaje windę tylko dla bohatera), a `+0x32` jest w tej funkcji tylko zapisywane. Porównanie wizualne: B-20 i Q-06.
- [x] B-13 Pająk: fazy po pajęczynie — częściowo: atak tylko po kroku, niezwiązany bohater, trzy sondy poziomu, brak dodatkowego LOS i ścisły termin po10 krokach (PC PASS880000, Huawei154/154, `analysis/TESTS-B13-SPIDER-WEB-RULES-2026-11-11.md`); dodano krok4px po sondach3/8W i±32, zwrot bez zwłoki i brak grawitacji (PC PASS880000, Huawei157/157, `analysis/TESTS-B13-SPIDER-PATROL-2026-11-11.md`); podłączono bieżące W/H i wybraną ANM do sond/kontaktu/trafień/rysowania, zapis v19 (PC PASS880000, Huawei162/162, `analysis/TESTS-B13-SPIDER-ANM-2026-11-11.md`); po ocenie renderera poprawiono wybór Attack zamiast Shot (PC PASS880000, Huawei165/165, `analysis/TESTS-B13-SPIDER-ATTACK-POSE-2026-11-11.md`); efekty i ręczne porównanie w ruchu nadal otwarte — efekty i dźwięk gotowe w 0.40.1; porównanie w ruchu należy do B-20
- [x] B-14 Pająk: śmierć `DeadSpider` — częściowo: oryginalne11250000 kroków, precyzyjny licznik/zapis, anulowanie strzału, powrót w miejscu z pełnym HP i40 nieaktywnymi krokami (PC PASS880000, Huawei149/149, `analysis/TESTS-B14-SPIDER-RETURN-2026-11-11.md`); DeadSpider podłączono do zapisywanej wybranej ANM i natywnego czasu w B-13 (Huawei162/162); granicę flagi kontaktu poprawiono w C-33; efekty i pełne porównanie wizualne otwarte — wybuchy i dźwięk gotowe w 0.40.1; porównanie w ruchu należy do B-20
- [x] B-15 Ognisty boss: stan specjalny — aktualizacja `0x407570`, relokacja `0x407c80` (teleport częściowo istnieje; dawny adres `0x407e60` należy do licza, potwierdzono tabelą dispatch `0x49eba8/0x49ebc0`; analiza w FORMAT.md). Stan4 nie ma w tej funkcji odliczania powrotu; nie kopiować cyklu minotaura/pająka. Poprawiono pierwszeństwo zegara przed podłożem i nieaktywność0 (PC PASS880000, Huawei172/172, raport `analysis/TESTS-B15-SPECIAL-ORDER-2026-11-11.md`); dodano zegar ataku po udanym kroku i losowanie przy wejściu (PC PASS880000, Huawei175/175, `analysis/TESTS-B15-ATTACK-CLOCK-2026-11-11.md`); wspólne zegary dodano bez zmiany formatuv20 (PC PASS880000 i BossTest pliku PASS, Huawei178/178, `analysis/TESTS-B15-SHARED-CLOCKS-2026-11-11.md`); pełne fazy/ruch/ANM nadal otwarte. Efekty i dźwięk gotowe w 0.40.1. **Audyt 2026-12-22:** stany 9 i 12 porównane z `0x407570` i `0x407c80`: zgodne. Porównanie wizualne: B-20 i Q-06.
- [x] B-16 Ognisty boss: ruch — częściowo stałe spadanie4px, wejście/lądowanie bez patrolu, brak dryfu i grawitacji podczas castu; zapisv20 (PC PASS880000, Huawei181/181, `analysis/TESTS-B16-FIRE-FALL-2026-11-11.md`). Dodano natychmiastowe ściany, losowe zwroty po kroku i poprawną szerokość boku/kontaktu106 (PC PASS880000 i BossTest klatki90 PASS, Huawei186/186, `analysis/TESTS-B16-FIRE-PATROL-2026-11-11.md`). Dodano wybraną natywną ANM, Dead2x2, zapisv21/migrację20 i kontrolowane obrazy renderera (PC PASS880000, Huawei192/192, `analysis/TESTS-B16-FIRE-ANM-2026-11-11.md`). Dodano dokładne trafienia W106/H z ANM i pełne połówki pocisku (PC PASS880000, Huawei197/197, `analysis/TESTS-B16-FIRE-PROJECTILE-2026-11-11.md`). Efekty/audio, pełny audyt stanów i ręczne porównanie nadal otwarte Efekty i dźwięk gotowe w 0.40.1. **Audyt 2026-12-22:** stany 0, 3 i 4 porównane z `0x407570`: zgodne. Porównanie wizualne: B-20 i Q-06.
- [x] B-17 Licz: fazy śmierci i odrodzenia — częściowo mapowy licznik750000/750, precyzja, powrót/spawn/800HP, pełne100 nieaktywnych kroków, granice kontaktu, zapisv21 i historycznie Dead w fazie powrotu (skorygowane przez B-08 do inicjalizacji WalkLeft) (PC PASS880000, Huawei204/204 i obraz kontrolowany, `analysis/TESTS-B17-LICH-RETURN-2026-11-11.md`). ANM odtworzono w B-17c; efekty/audio i ręczne porównanie nadal otwarte — wybuchy i dźwięk gotowe w 0.40.1; porównanie w ruchu należy do B-20
- [x] B-17a Licz: wspólne zegary ataku/special, pierwszeństwo przed podłożem, reakcja na trafienie, przerwa losowana na wejściu i zamrożenie podczas castu (PC PASS880000, Huawei212/212, zapisv22; `analysis/TESTS-LICH-SHARED-CLOCKS-2026-11-13.md`). Ruch doprecyzowano w B-17b; pełna kolejność AI/RNG pozostaje otwarta.
- [x] B-17b Licz: stałe spadanie i granice lądowania, patrol3px, natychmiastowe ściany i losowe krawędzie po helperze, sondy/kontakt106 (PC PASS880000+dodatkowy BossTest, Huawei217/217, zapisv22; `analysis/TESTS-LICH-MOVEMENT-2026-11-13.md`). Wybraną ANM i geometrię uzupełniono w B-17c/B-17d.
- [x] B-17c Licz: wybrana natywna ANM, zatrzymana poprzednia klatka przy brakujących FallLeft/Right, restart po znalezionej sekwencji, geometria Dead2x2 i zapisv23/migracja22 (PC PASS880000, Huawei224/224 i ocena obrazów; `analysis/TESTS-LICH-ANM-2026-11-13.md`). Pociski/efekty/audio i ręczne porównanie nadal otwarte.
- [x] B-17d Licz: pełne granice trafieńW106/H wybranej ANM, kotwica stóp, powrót z Dead2 podatny i martwy aktor pomijany (PC PASS880000, Huawei231/231, zapisv23; `analysis/TESTS-LICH-PROJECTILE-2026-11-13.md`). Efekty/audio i ręczne porównanie nadal otwarte.
- [x] B-18 Licz: warunek ostatniego wyjścia — EXE416fc0/417e50/4167d0: mapa%10==0 i suma podpisanych HP bossów<=0, nietoperze pomijane; zapisv22 zachowuje ujemne HP (PC PASS880000, Huawei207/207, `analysis/TESTS-B18-FINAL-EXIT-2026-11-11.md`). Ręczny finał i pełne zakończenie należą do osobnych otwartych zadań
- [x] B-19 Testy skryptowe wygranej z każdym bossem: oryginalne mapy10/20/30/40/50, pełne HP, zwykły atak wojownika, śmierć/punkty i otwarcie wyjść. Pełny PC PASS880000/55 map. Kontrolowane śledzenie celu i odporność bohatera; nie zastępuje B-20 ani nawigacji. `analysis/TESTS-B19-SCRIPTED-VICTORY-2026-11-13.md`
- [ ] B-20 [RĘCZNIE] Walka z każdym z 5 bossów
- [x] B-21 Wydanie 0.38 — zakres wszedł do 0.41.0 (2026-12-22)

## 0.39: świat i kampania [PC]

- [x] W-01 Odczyt obsługi przedmiotów `0x4162b0` — wszystkie przypadki 1..68 sprawdzone z portem 2026-12-22: 1–6 energia (+5 jednego kanału lub +3 dwóch, przycięcie do 100), 7/8/59/60/67/68 tylko dźwięk skrzyni, 9–11 i 52–54 bajt ekwipunku (W-02/W-05), 20 zatrzymanie czasu, 34 rekord hasła (W-04), 40 leczenie 100 i +0x36=500, 41–43 klucze, 44–46 leczenie 5/10/2, 51 życie, 55–58 poziom kanału +1; reszta tylko wynik. Typy > 68: W-06, W-07.
- [x] W-02 Przedmioty 9/10/11: `0x4162b0` zapisuje typ w bajcie `0x4a89f8`+0x1b; żaden kod gry go nie czyta (przenosi go tylko 51-bajtowa kopia z wejścia na mapę), więc przedmiot daje wynik i znika. `ItemRules.equipmentSlot`, test w `ItemTest`.
- [x] W-03 Przedmiot20: wykonane w W-24,500 kroków zatrzymania żywegoAI, PC/Huawei290 i zapisv25; dźwięk nadal otwarty
- [x] W-04 Przedmiot 34: hasło i punkt kontrolny — W-04a odczyt tabeli, W-04c start z rekordu i UI, W-04d tworzenie rekordu jak `0x417ef0` (przedmiot 34 i kod „saveme”), W-04e zapis tabeli jak `0x4184a0` do zaimportowanej kopii (nagłówek i rekord katalogu z oryginału, nowe zlib, sprawdzenie odczytem, zamiana pliku); test round trip na lokalnym dwarves.sav w `NativePasswordTest`. Nie sprawdzono na telefonie.
- [x] W-04a Czytnik nagłówka/rekordów slots i osobny profil kontenera dwarves.sav, pierwszy aktywny kod, pola postaci/żyć/mapy/energii/umiejętności; prawdziwy plik PC/Huawei,293/293 na urządzeniu (`analysis/TESTS-W04A-NATIVE-PASSWORD-2026-11-13.md`). Bez odtwarzania sesji i UI.
- [x] W-04b Walidacja danych punktu kontrolnego: rzeczywista mapa, energie i podstawowy atak przed mutacją sesji; PC PASS880000, Huawei294/294 (`analysis/TESTS-W04B-PASSWORD-VALIDATION-2026-11-13.md`). Nadal bez odtwarzania sesji.
- [x] W-05 Przedmioty 51–54: 51 zwiększa życia (wcześniej), 52–54 zapisują typ w bajcie +0x1a — tak samo nieczytany, wynik i zniknięcie. Na mapach nie zostały nieobsługiwane typy przedmiotów.
- [x] W-05a Zapasowe życia i kopia obsługiwanego ekwipunku początku mapy, retry zachowujący wynik, przedmiot51, trwała śmierć/koniec gry i zapisv26/migracja25. PC PASS880000+RetryTest, Huawei303/303 i dwa obrazy (`analysis/TESTS-W05A-LIVES-2026-11-13.md`). Opóźnienie/animacja śmierci i pozostałe pola nadal otwarte.
- [x] W-05b Automatyczne dodatkowe życia:50000,100000,potem co100000, jedna nagroda na krok, próg bieżący/kopii i terminalna śmierć przed późną nagrodą; zapisv27/migracja26. PC PASS880000, Huawei309/309, Reach42/55 (`analysis/TESTS-W05B-SCORE-LIVES-2026-11-13.md`). Pełna kolejność świata nadal otwarta.
- [x] W-06 Przedmioty 70, 71, 79, 88 — poprawione 2026-12-22 (0.39.2): `0x412c70` zamienia 70 → 2, 71 → 3, 88 → 5 już przy wczytaniu, więc są zwykłymi klejnotami; 27 nie tworzy przedmiotu. Poza tabelą zostaje tylko 79 (wynik 1347374669). Suma wyniku nasycana, test w `ItemTest`, opis w `analysis/FORMAT.md`.
- [x] W-07 Przedmioty 162 i 182: czy są błędem danych — tak: mapa 15 (4× typ 182) i 19 (1× typ 162) mają typy spoza tabel EXE (69 wpisów). `0x4161b0` podnosi każdy niezerowy typ, `0x4162b0` nie ma dla nich przypadku, `0x42eba0` czyta wynik z danych za tabelą `0x49f258` (4128911 i 983183). Port robi to samo; test w `ItemTest`.
- [x] W-08 Korekta adresu:4163f1 odczytuje dźwięk, zegar zatrzymania czasu to4b0d74; mechanika wykonana w W-24, podłączenie dźwięku pozostaje otwarte
- [x] W-09 Spis flag komórek na 55 mapach — `analysis/CELL-FLAGS.md`: 13 użytych bitów pola 5, funkcje EXE czytające każdy bit. Bez kodu EXE: bity 0, 1 (1 mapa), 12, 13 (wszystkie mapy). Kandydaci do W-10: 0x100 i 0x800 (`0x41f1e0`/`0x41f210`), 0x200 i 0x40 (`0x412490`).
- [x] W-10 Flagi bez obsługi: po jednym zadaniu na flagę — znaczenia w `analysis/CELL-FLAGS.md`; wszystkie bity logiki są w porcie, brakuje dwóch bitów tylko graficznych:
- [x] W-10a Bit 0x100: migający kafel `DAT_0049ed60` przy `DAT_004b05e0 == 3` w `0x41f210` (ustalić, co ustawia tryb 3) — `0x41f210`: flaga 0x100 rysuje kafel tła 7 albo 8 zamiast własnego; w motywie 3 komórka miga z okresem (wiersz·wysokość+kolumna) mod 32 + 100 jednostek licznika, w innych losowo co klatkę. Jednostka licznika (pole +4 obiektu rysującego) nieustalona; port liczy w taktach 75 Hz (wybór portu). Test `BlinkTilesTest`. Render na Huawei 2026-12-22; przy okazji poprawione tło: kafel 0 też jest rysowany (wcześniej czarne dziury).
- [x] W-10b Bit 0x200 — rozstrzygnięte: `DAT_004a68c8` to rekord optymalizatora „Gate” wypełniany w `0x412010`, a `0x412490` należy do martwego kodu edytora (bez wywołującego w grze). W grze bit 0x200 nie ma skutku; nic do przeniesienia.
- [x] W-11 Głazy i pułapki — mapy nie zawierają osobnych obiektów głazów ani pułapek: markery to tylko windy (W-14/W-15), a przeciwnicy to osobna sekcja. Głaz w EXE to wyłącznie pocisk czaru 7 (`0x405700`, typ 11/16, zrobione w C-12/C-13). Jedyna pułapka w danych mapy to flaga 0x400 (lawa, śmierć w `0x40b6f0`, `EnvironmentWorld`). Nic więcej do przeniesienia.
- [x] W-12 Liny i mosty, `Data/Optimizer/*.ini` — pliki optymalizatora (Empty, Stone, Water, Ladder, Gate, Bridge, Lava, Rope, LiftH; indeks z `Optimizer index`, wszędzie 1) czyta tylko `0x412170` z `0x412010`, który ustawia tryb edytora (`DAT_004b0460 = 1`) i nie ma wywołującego w grze. To martwy kod edytora: dobiera kafle po sąsiadach, a mapy mają gotowe numery kafli. W grze most to bit 0x20 (podłoże, W-10), a lina bit 0x40 nie występuje na mapach. Port nie potrzebuje tych plików.
- [x] W-13 `LevelType*.ini`: znaczenie pól — `0x4172c0`: Blocks/Animate/Palette (grafika), Optimizer index (domyślnie 1, wszędzie 1), Lifts (0 → `0x414750` usuwa windy; typ 1, bez markerów), Jump in lift (1 tylko w typie 4 → skok z windy, `0x40a5d0`/`0x40c430`). Port: `LevelType`, skok z windy na 10 mapach typu 4 zamiast stałej false; test w `SessionTest`.
- [x] W-14 Wpisy Marker typu 1 — winda pozioma: `0x414990` x = kolumna·64+32, y = (wiersz+1)·64−1, start po losowych 2000..10000 ms, najwyżej 20 wind (35 markerów na 24 mapach, żadna mapa > 20). Port `LiftWorld` zgodny, dodano limit 20.
- [x] W-15 Wpisy Marker typu 2 — winda pionowa: jak W-14, y = (wiersz+3)·64 (144 markery na 36 mapach). Innych typów markerów na mapach brak.
- [x] W-16 Mapy 1001–1005: warunki wejścia — w kodzie gry nie ma przejścia na 1001: nowa gra startuje od 1 (`0x42f090`), wyjście ładuje numer+1 (`0x415510`, 51 = ekran końca), a nazwa pliku to wprost numer (`0x412c70`). Wejście tylko ze startu z rekordu hasła (`0x4180b0`) wskazującego mapę 1001+; w lokalnym dwarves.sav takiego rekordu nie ma. Z 1001 EXE idzie do 1002…1005; brak Level1006 zamyka grę, port kończy wtedy wyprawę. Test w `SessionTest`.
- [x] W-17 Format `hiscore.dat` — `0x429730`/`0x429ed0`: dokładnie 240 B, 10 × 0x18 (imię z zerem na +0, do 10 znaków, wynik int32 na +0x14); inny rozmiar daje 10 × „Noname” 100..10; nowy wynik przed pierwszym mniejszym. `HiscoreTable`, `HiscoreTest`.
- [x] W-18 Tabela wyników — `MainActivity.endRun` (wstawienie jak `0x429730`, imię do 10 znaków, zapis `hiscore.dat`), ekran `0x429940` w `MenuView`, obejrzany na Huawei w 0.40.4. PORT: imię wpisuje się w okienku Androida.
- [x] W-19 Wybór postaci i start kampanii — `0x42f090` → `0x411e90(typ 1/7, mapa 1)`: 3 życia, następne przy 50000, wynik 0, kanał postaci poziom 1 i energia 25. `GameSession.startCampaign`, przyciski „NOWA GRA: CZARODZIEJ/WOJOWNIK”, test w `SessionTest`. Ekran wyboru w stylu oryginału i sprawdzenie na telefonie — nie.
- [x] W-20 Tryb deweloperski dla przełączania map i MAPY — EXE ma kody wpisywane `0x417c10` (gameovergamez, sesam, saveme, justonelife → `0x417d80`); port: `DeveloperCodes`, `GameSession.typeCode`, fizyczna klawiatura w widoku, `DeveloperCodeTest`. Przełączanie map i podgląd MAPY w porcie są w górnym pasku. Klawiatura ekranowa dla kodów — brak.
- [x] W-21 Bot przejścia map bez wrogów, raport blokad — częściowo: `tests/MapSolver.java` potwierdza 48/55 map, raport `analysis/BOT-W21-2026-12-22.md`. Zostało 7: 21, 28, 29, 32, 43, 44, 46 (bez dowodu blokady). — ostatnie 7 map potwierdzone na siatce stanów 16×16 px: razem 55/55 (2026-12-22)
- [x] W-22 Wydanie 0.39 — zakres wszedł do 0.41.0 (2026-12-22)
- [x] W-23 Punkty za pokonanie według tabeli EXE, pociski/osłona, zachowanie po odrodzeniu, bankowanie mapy i zapis v17 (PC PASS880000, Huawei132/132, `analysis/TESTS-DEFEAT-SCORE-2026-11-11.md`). Efekty/numerki nagród otwarte.
- [x] W-24 Przedmiot20:500 kroków zatrzymania żywegoAI/ANM, martwe/pociski/bohater/windy nadal działają; zbieranie w tym samym kroku, zapisv25 i migracjav24. PC PASS880000+TimeStopTest, Huawei290/290, Reach42/55 (`analysis/TESTS-W24-TIME-STOP-2026-11-13.md`). Dźwięk i pełna kolejność zbierania pozostają otwarte.

## 0.40: dźwięk [PC, RĘCZNIE]

- [x] S-01 `Host.sound(zdarzenie)` i test kolejności — `GameSession.Host.sound(Sound)`; kolejność sprawdza `tests/SoundTest.java`
- [x] S-02 Ładowanie 30 próbek — `Sound` (30 próbek z `0x422ad0`), wczytywanie sprawdzone na Huawei
- [x] S-03 Parametry `0x4447d0`: głośność, panorama — każde wywołanie w EXE ma głośność 100 i panoramę 50 (środek); limit jednoczesnych odtworzeń 16, a 1 dla Clock, Walk, Climb (`0x444320`). PORT: najwyżej 24 strumienie łącznie
- [x] S-04 Pętle `Walk`, `Climb` — nie ma osobnych pętli: próbka z limitem 1 jest ponawiana co krok, gdy poprzednia się skończy
- [x] S-05 Dźwięki ruchu i wody — krok, drabina, plusk, lawa; skok, lądowanie i trafienie nie mają próbki w EXE
- [x] S-06 Dźwięki przedmiotów, drzwi i wind — klejnoty 1..6, skrzynie, zegar, klucze; reszta przedmiotów jest cicha (port grał je błędnie). Windy tylko w kadrze, pionowe w motywie 4 ciche
- [x] S-07 Dźwięki czarów — `0x40b940`, `0x40d760`, `0x40dbc0`; tarcza przy podniesieniu jest cicha
- [x] S-08 Dźwięki przeciwników i bossów — rzuty typów 4, 6, 8–12, teleport 10 i 12, powrót 4, 5, 8 w kadrze, dotyk z tarczą, rozpad głazu
- [x] S-09 Parser IT: nagłówek i rozkazy — `ItModule`
- [x] S-10 Parser IT: instrumenty i próbki — `ItModule`
- [x] S-11 Dekompresja IT214/IT215 — `ItModule.unpack`
- [x] S-12 Dekoder wzorców — `ItModule.pattern`
- [x] S-13 Mikser: interpolacja i głośność — `ItPlayer`, interpolacja liniowa
- [x] S-14 Spis efektów użytych w 7 utworach — A B C D G M O T V W X; `analysis/MUSIC-S14-2026-12-22.md`
- [x] S-15 Efekty: po jednym zadaniu na grupę — wszystkie użyte efekty; czas i widmo zgodne z `mpp.dll` gry, `analysis/MUSIC-S14-2026-12-22.md`
- [x] S-16 Render utworów do WAV i test sumy kontrolnej — sumy kontrolne 20 s w `MusicTest`; nagrania wzorcowe tylko lokalnie
- [x] S-17 `AudioTrack` na wątku tła — `MusicPlayer`
- [x] S-18 Podpięcie `MusicRules`, flaga `0x4b0460` — flaga = mapa jako tło menu
- [x] S-19 Muzyka menu i `happy_end.it` — menu GNOM2, koniec kampanii happy_end
- [x] S-20 Ustawienia głośności — przycisk DŹWIĘK, domyślnie 99
- [ ] S-21 [RĘCZNIE] Odsłuch 7 utworów i trzaski
- [x] S-22 Wydanie 0.40 — APK 0.40, PC i Huawei 324 PASS; bez odsłuchu (S-21)
- [x] S-23 Dźwięki rzucania czarów przez `0x4447d0` (np. czar 10: próbka `DAT_004a671c`, głośność 100, parametr 0x32; czar 11: `DAT_004a6740`) — z C-17 — razem z S-07

## 0.41: grafika i UI [PC, RĘCZNIE]

- [x] U-01 Parser `*.fnt`, `fonts.frm` — `BitmapFont` i `SpriteFrames`; `MenuTest`, 0.40.4, Huawei 328 PASS i obraz
- [x] U-02 Rysowanie oryginalnym fontem — cyfry w HUD, `cool.fnt` w zakończeniu, VikingN/AvantGarde z archiwum gracza w menu; `MenuTest`, 0.40.4, Huawei 328 PASS i obraz
- [x] U-03 `PANEL.FRM` i `weapanel.frm` — `Hud`, ramki z `PANEL.FRM` i `weapanel.frm`, 0.40.2; `HudTest`, Huawei 326 PASS
- [x] U-04 HUD: zdrowie i klucze — `0x4219b0`; kamienie-klucze przesunięte pod kulę czaru (PORT, dolne rogi zajmuje dotyk); zdrowie wojownika 25 z `0x49ebd8`; `HudTest`, Huawei 326 PASS
- [x] U-05 HUD: energia i wybrany czar — kula żywiołu, ikona i energia; sakiewka i głowa przeniesione na górę (PORT); `HudTest`, Huawei 326 PASS
- [x] U-06 Loader TGA — `TgaImage`, `0x4107b0`; `MenuTest`, 0.40.4, Huawei 328 PASS i obraz
- [x] U-07 Menu główne — `MenuView`, `0x42f090`; OPTIONS otwiera ustawienia portu, „Graj dalej” to dodatek portu; `MenuTest`, 0.40.4, Huawei 328 PASS i obraz
- [x] U-08 Wybór postaci `selectdwarf.tga` — dotknięcie krasnala zaczyna grę; `MenuTest`, 0.40.4, Huawei 328 PASS i obraz
- [x] U-09 Pomoc `Help/*.txt` — `0x428ed0`, 4 strony; `MenuTest`, 0.40.4, Huawei 328 PASS i obraz
- [x] U-10 Zakończenie `HappyEnd` — `HappyEnd`, `0x427b90`, potem tabela wyników; `MenuTest`, 0.40.4, Huawei 328 PASS i obraz
- [x] U-11 Zdarzenia i skala czasu ANM — częściowo: FRAME/opcjonalna PAUSE/LOOP odtworzone w sampleNative i podłączone do minotaura oraz pająka (B-13/B-14; PC PASS880000, Huawei136/136, `analysis/TESTS-ANM-NATIVE-TIMING-2026-11-11.md`); ostatnią klatkę non-loop potwierdzono zerowym ogonem EXE (raport C-32); pozostałe animacje, jawne PAUSE/eventy i pełna kolejność wyboru nadal otwarte **Audyt 2026-12-22:** w plikach ANM gry nie ma `*PAUSE`, a wszystkie 6 bloków `*EVENTS` jest pustych, więc nie ma czego odtwarzać. Porównanie wizualne: B-20 i Q-06.
- [x] U-12 Animacje bohaterów: walka i czary — chód, drabina, skok, spadanie, atak czterema broniami, arkusz tarczy; `0x40aff0`, `0x40cdc0`; `HeroFramesTest`, 0.40.6, Huawei 329 PASS i obrazy
- [x] U-13 Animacje: trafienie i śmierć — trafienie (stan 5) i śmierć 39/59 kroków; mruganie co 2 kroki; `HeroFramesTest`, 0.40.6, Huawei 329 PASS i obrazy
- [x] U-14 Efekty cząsteczkowe, efekt 254 — `Particles` (300 miejsc, wszystkie typy i wyzwalacze z EXE), `ParticlesTest`, 0.40.1, Huawei 325 PASS i obraz kontrolny
- [x] U-15 Plusk i wybuchy — plusk `0x40b7b7`, wybuchy `0x413d90`
- [x] U-16 Ekran wyboru czaru — `0x422600`, wybór dotykiem zatrzymuje świat i kasuje tarczę (`0x417a10`); `HudTest`, Huawei 326 PASS
- [x] U-17 Przezroczysta nakładka sterowania — `TouchControls`, obraz świata na pełne 960x540; `HudTest`, Huawei 326 PASS
- [x] U-18 Układ przycisków w ustawieniach — menu STEROWANIE: rozmiar, widoczność, zamiana stron, 0.40.3; `HudTest`, Huawei 326 PASS
- [x] U-19 Usunięcie demo `GameView` — klasa i przycisk usunięte; `HudTest`, Huawei 326 PASS
- [ ] U-20 [RĘCZNIE] Czytelność i dotyk
- [x] U-21 Wydanie 0.41 — 0.41.0, Huawei 334 PASS (2026-12-22)

## 0.42: niezawodność [PC, RĘCZNIE]

- [x] R-01 Fuzz 55 map z losowym wejściem
- [x] R-02 Nagłówki WAV i IT
- [x] R-03 Migracje zapisów od wersji 1 — `MigrationTest`: wersje 1–28 na 8 mapach obu bohaterów (2026-12-22)
- [x] R-04 Zapis atomowy: pełny przegląd awarii `.tmp` i `.bak` — podstawowy zapis przez plik tymczasowy, rename i kopię już istnieje; nie jest to brak implementacji — fsync przed podmianą, powrót do `.bak` przy uszkodzonym pliku, test przerwań (2026-12-22)
- [x] R-05 Uszkodzony import, brak miejsca — komunikaty o uszkodzonym pliku i braku miejsca, stare dane zostają; uszkodzony plik sprawdzony na emulatorze API 35, brak miejsca nie był wywołany na telefonie (2026-12-22)
- [x] R-06 Usuwanie zaimportowanych danych — OPTIONS → USUŃ ZAIMPORTOWANE PLIKI GRY; sprawdzone na emulatorze API 35 (2026-12-22)
- [x] R-07 Czytelny ekran błędu zamiast awarii — strona z komunikatem, Huawei PASS (2026-12-22)
- [x] R-08 Pomiar alokacji w `step()` i rysowaniu — PC: średnio 952 B na krok, najwięcej 1917 B; Huawei: rysowanie około 2 kB na klatkę (2026-12-22)
- [x] R-09 Usunięcie alokacji `new Rect` z pętli rysowania — wspólne prostokąty w `OriginalGameView` (2026-12-22)
- [x] R-10 Pomiar FPS na najcięższych mapach przez `adb` — 60,2 kl./s na mapach 46, 47, 49 i 29, praca wątku UI 2,1–2,6 ms, bohater stał w miejscu (2026-12-22)
- [x] R-11 Przeniesienie testów logiki z `DeviceTestRunner` na PC — nie blokuje wydania: logikę sprawdzają też testy PC, a te na telefonie potwierdzają działanie na ART. Nie porównano jeszcze sprawdzeń jedno po drugim (2026-12-22) — zrobione: `GameRuleChecks` to wspólna klasa, 284 sprawdzenia działają na PC (`GameRulesTest`) i na telefonie (2026-12-22)
- [x] R-12 Ścieżka JDK w `test-readers.ps1` — skrypt sam szuka JDK 8 (2026-12-22)
- [ ] R-13 [RĘCZNIE] 30 minut gry, tło i powrót
- [x] R-14 Wydanie 0.42 — 0.42.0, Huawei 334 PASS (2026-12-22)

## 0.9: kandydat [RĘCZNIE]

- [ ] Q-01 Kampania rozdział 1, mapy 1–10
- [ ] Q-02 Rozdział 2, mapy 11–20
- [ ] Q-03 Rozdział 3, mapy 21–30
- [ ] Q-04 Rozdział 4, mapy 31–40
- [ ] Q-05 Rozdział 5, mapy 41–50
- [ ] Q-06 Porównanie z oryginałem: tempo, skoki, walka
- [x] Q-07 Emulatory API 21 i 35 — API 21 i API 35 (x86_64): po 334 PASS; na API 35 także import przez systemowe okno, uszkodzony plik i usuwanie danych (2026-12-22)
- [ ] Q-08 Poprawki blokujące z Q-01..Q-07

## 1.0: wydanie [PC]

- [x] D-01 README od nowa — README od nowa (2026-12-22)
- [x] D-02 `CHANGELOG.md` — gotowe (2026-12-22)
- [x] D-03 Lista różnic: wszystkie oznaczenia PORT — `ROZNICE.md` (2026-12-22)
- [x] D-04 Licencja i ocena publikacji notatek z EXE — `analysis/PUBLIKACJA-D04-2026-12-22.md`; trzy decyzje właściciela przed D-08 (2026-12-22)
- [x] D-05 Klucz wydania poza repozytorium — klucz przeniesiony poza projekt, ścieżka w ignorowanym `keystore.local` (2026-12-22)
- [x] D-06 Porządek w `dist/` i przenoszenie starych APK — wersje 0.1–0.39 przeniesione do `dist/archiwum`, nic nie usunięto (2026-12-22)
- [x] D-07 Instrukcja importu `Gnomes.dat` — w README (2026-12-22)
- [x] D-08 Bramka publikacji i wydanie GitHub z APK i SHA256 — 0.42.0 opublikowane jako wersja testowa (pre-release) z SHA256; wydanie 1.0 nadal po ręcznej kampanii (2026-12-22)
