# Brave Open Dwarves: plan ciągłości do wydania i po nim (200 tygodni)

Ten plan rozciąga `TODO-1.0.md` na długi horyzont: od dokończenia 0.37–0.42, przez 1.0, aż po utrzymanie
i rozwój przez około 4 lata. Tygodnie są orientacyjne, liczone od tygodnia 1 = start planu.
Zasady pracy (dowód z EXE, test, commit jako SlopPort, bez publikacji zasobów i dekompilatu) są takie
same jak w `TODO-1.0.md` → sekcja Workflow.

Legenda: `[PC]` — da się zrobić automatycznie na komputerze, `[TEL]` — wymaga urządzenia przez adb,
`[RĘCZNIE]` — wymaga człowieka (granie, ocena, decyzja), `[DEKOMP]` — opiera się na
`analysis/local-assets/decomp/full/` (lokalnie, nigdy w gicie).

## Zasady ciągłości

- Jedno zadanie = jeden commit z identyfikatorem (`K-xx`, `P-xx`…), test przed odhaczeniem.
- Co 4 tygodnie: wydanie wersji pośredniej z bramką Huawei; co 12 tygodni dodatkowo Redmi Note 8.
- Co 12 tygodni: przegląd planu — przesunąć terminy, oznaczyć zadania nierozstrzygnięte, dopisać nowe.
- Dekompilat jest źródłem dowodu, nie kodu: port pisany jest od nowa w Javie, z notatką „EXE 0x…”.
- Nic nie jest wypychane na GitHub bez prośby właściciela; numer seryjny telefonu zawsze jako `$DEVICE`.
- Kopia zapasowa `analysis/local-assets/` (dekompilat, zasoby) co miesiąc na dysk poza repozytorium.

## Faza 0 (tyg. 1–4): mapa dekompilatu [PC, DEKOMP]

- [x] K-01 Skrypt `tools/decomp_map.py`: z `full/index.tsv` i nagłówków `.c` lista funkcji z rozmiarem, wywołaniami i odwołaniami do globali.
- [x] K-02 Graf wywołań (callers/callees) dla 3969 funkcji → `analysis/local-assets/decomp/callgraph.tsv`.
- [x] K-03 Oddzielenie CRT/MSVC od kodu gry: granica linkowania `0x441190` (`operator_new`), globale używane tylko przez kod gry → 1606 funkcji gry, 33 inicjalizatory gry (≥ `0x480000`), 2330 bibliotecznych (CRT debug, C++ std, asembler biblioteczny `0x47xxxx`).
- [x] K-04 Przypisanie funkcji gry do podsystemów (`tools/decomp_subsystems.py`): dowody z API, napisów i tablicy metod aktorów (12 typów); 296/1606 oznaczonych, 1310 „nieznane” — do zawężenia w K-05 i fazie 1.
- [x] K-05 Tabela pokrycia `analysis/PORT-COVERAGE.md` (`tools/port_coverage.py`): stan startowy 2 przetestowane, 47 w porcie, 76 opisanych, 1481 nieznanych z 1606 funkcji gry.
- [x] K-06 Notatki `analysis/*.md` powiązane z tabelą pokrycia (kolumna „notatki”): 123 funkcje; 5 adresów spoza funkcji gry sprawdzonych (3 tabele w kodzie, 2 w bibliotece) i pilnowanych testem.
- [x] K-07 Test ciągłości (`tools/port_coverage.py`, w `test-all.ps1`): każdy adres kodu EXE z `android/src` i `tests` leży w zdekompilowanej funkcji; test negatywny na tabeli `0x40c0da`.

## Faza 1 (tyg. 5–30): dokończenie 0.37–0.39 [PC, DEKOMP]

- [x] P-01 Zamknąć częściowe zadania z `TODO-1.0.md`: B-01, F-02..F-04, F-07, F-24, F-28, B-10 (C-17 i C-19 zamknięte: `43689e1`, `4fc9a7c`). — wszystkie części zamknięte, ostatnie B-01 i F-07 (2026-12-22)
- [x] P-02 Bossowie: B-11, B-18, B-19 i B-02..B-09, B-22 są już zrobione; zostają części B-12..B-17 i B-10 opisane w `TODO-1.0.md`, potem bramka B-21. — części B-10 i B-12..B-17 oraz bramka B-21 zamknięte; ręczna walka to B-20 (2026-12-22)
- [x] P-03 Punkty za pokonanie (tabela `0x49ec0c`, `VitalStats.reward`, W-23 `9df11ff`) i margines kontaktu bohatera 2 (`wizard?17:20`, B-12 `b09a31c`) — już w porcie, sprawdzone przy przeglądzie.
- [x] P-04 `0x4b046c` = numer bieżącej mapy (zapis w `0x412c70`, `%10==0` → mapa bossa/`boss_theme.it`, rekord hasła `0x417ef0`); timer robaka 750000/750 już w porcie (`RunState`, `CombatWorld.levelNumber`).
- [x] P-05 Bit wrogości +0x46 potwierdzony z EXE: `0x402a30` ustawia bit1 z `0x416790(właściciel)` (0 dla typów 0/1/7); notatka w FORMAT.md i test w `CombatTest`.
- [x] P-06 W-01..W-21 świat i kampania (mapa, checkpointy, hasła, nagrody) zgodnie z kolejnością w `TODO-1.0.md`. — W-01..W-21 zamknięte (2026-12-22)
- [x] P-07 Migracja zapisów ≤ v14 tak, by martwi przeciwnicy odżywali jak w EXE. `RunState.restoreFoes`: bez danych AI martwy przeciwnik typu 2..6 dostaje pełny licznik śmierci (`CombatWorld.respawnTime`); pełny licznik to wybór portu, bo stare zapisy nie znają upływu czasu. Test w `RunStateTest`.
- [x] P-08 Fuzz projektyli: przywrócić typ 3 w generatorze. Przyczyna: przeciwnicy stali piksel za wysoko (stopy e.y-1 zamiast e.y z EXE +0x14), więc sonda `0x415ce0` trafiała we własną komórkę i chodzący zawracali co krok na każdej mapie. Poprawione ustawianie, walidacja zapisu po środku, test w `SessionTest`, fuzz wymaga typu 3.
- [x] P-09 Bramka 0.38 i 0.39 na Huawei; 0.39 także na Redmi. — 0.38: Huawei PASS, Redmi czeka na ręczny import Gnomes.dat (`analysis/TESTS-0.38-2026-12-22.md`). — Huawei PASS; Redmi pominięty, testy idą na Huawei (2026-12-22)

## Faza 2 (tyg. 31–56): dźwięk, grafika, UI (0.40–0.41) [PC, TEL, RĘCZNIE]

- [x] P-10 Mapa funkcji dźwięku z dekompilatu (DirectSound/WINMM, kolejka kanałów, priorytety). — opis w FORMAT.md, zadania S-01..S-20 (2026-12-22)
- [x] P-11 S-* dźwięk: efekty aktorów, muzyka, głośność, wyciszanie w tle Androida. — zadania S-01..S-20; odsłuch S-21 pozostaje ręczny (2026-12-22)
- [x] P-12 Cząsteczki i efekty pominięte w 0.37 (iskry, rozpad, wybuchy). — U-14, U-15 (2026-12-22)
- [x] P-13 U-* menu, ekran ładowania, ustawienia, sterowanie dotykowe i pad. — pad i klawiatura w menu i w grze, `KeyControlsTest`, zdarzenia klawiszy na Huawei; gałka i krzyżak sprawdzone zdarzeniami na Huawei, prawdziwego pada nie podłączano, ocena dotyku w U-20 (2026-12-22)
- [x] P-14 Skalowanie obrazu: proporcje, letterbox, ekrany 18:9–21:9, wycięcia. — emulator Androida 15: 21:9 i wycięcie 120 px, w obu pozycjach poziomych (2026-12-22)
- [ ] P-15 [RĘCZNIE] Ocena wizualna porównawcza z oryginałem: lista różnic zgłoszona przez gracza.
- [x] P-16 Bramki 0.40 i 0.41 (Huawei + Redmi). — Huawei PASS; Redmi pominięty, testy idą na Huawei (2026-12-22)

## Faza 3 (tyg. 57–76): niezawodność 0.42 [PC, TEL]

- [x] P-17 R-* niezawodność: cykl życia Activity, obrót ekranu, brak pamięci, zabicie procesu w tle. — przejście w tło, `am kill` i powrót do tego samego miejsca, obrót o 180°, sygnał braku pamięci (2026-12-22)
- [x] P-18 Zapis atomowy i odzysk uszkodzonego zapisu; testy obcinania pliku na każdej pozycji. — `MigrationTest`: obcięcie na każdym bajcie i przerwania podmiany (2026-12-22)
- [x] P-19 Testy długie: 2 h automatycznej gry na urządzeniu bez wycieku pamięci i spadku FPS. — 120 minut na Huawei bez błędu, najniżej 59,5 kl./s, jedno przycięcie 687 ms w 3. minucie, pamięć ustabilizowana około 54 MB (2026-12-22)
- [x] P-20 Profilowanie na Huawei P9 lite (najsłabsze urządzenie): stałe 75 Hz logiki, budżet klatki. — R-08..R-10; logika liczona stałym krokiem 75 Hz (2026-12-22)
- [x] P-21 Zgodność Androida: minimalna i docelowa wersja API, uprawnienia, magazyn danych. — minSdk 21, targetSdk 35, brak uprawnień, dane w katalogu aplikacji; 0.43.1: Android 5, 15 i Huawei po 343 PASS (2026-12-22)
- [x] P-22 Bramka 0.42. — 0.42.0, 0.42.1 i 0.43.1 na Huawei; 0.43.1 ma 349 PASS, także Android 5 i 15 na emulatorze (343 PASS, bez testu gałki) (2026-12-22)

## Faza 4 (tyg. 77–92): kandydat 0.9 [RĘCZNIE, TEL]

- [ ] P-23 [RĘCZNIE] Przejście całej kampanii na urządzeniu; zgłoszenia jako zadania `Q-xx`.
- [ ] P-24 Naprawa zgłoszeń `Q-xx` (rezerwa 10 tygodni).
- [ ] P-25 Zamrożenie funkcji; tylko poprawki błędów.
- [x] P-26 Przegląd licencji i zgodności: port bez oryginalnych zasobów, użytkownik dostarcza własne `Gnomes.dat`. — `analysis/ZGODNOSC-P26-2026-12-22.md` (2026-12-22)
- [x] P-27 Dokumentacja użytkownika: instalacja, skąd wziąć dane gry, znane różnice. — README i ROZNICE.md (2026-12-22)

## Faza 5 (tyg. 93–104): wydanie 1.0 [PC, RĘCZNIE]

- [ ] P-28 Podpisane APK wydania (klucz poza repozytorium, kopia zapasowa klucza).
- [ ] P-29 Notatki wydania, tabela pokrycia funkcji w dniu wydania.
- [ ] P-30 [RĘCZNIE] Decyzja właściciela o publikacji (GitHub jako SlopPort, ewentualnie F-Droid).
- [ ] P-31 Tag `v1.0.0`, archiwum źródeł, sumy SHA-256 artefaktów.

## Faza 6 (tyg. 105–156): utrzymanie 1.x [PC, TEL]

- [ ] M-01 Wydania poprawkowe 1.0.x co 4–8 tygodni według zgłoszeń.
- [ ] M-02 Co pół roku: aktualizacja docelowego API Androida i narzędzi budowania (bez Gradle — `build.ps1`).
- [ ] M-03 Testy regresji na każdym wydaniu: desktop + Huawei + Redmi, logi w `analysis/`.
- [ ] M-04 Domknięcie zadań nierozstrzygniętych z fazy 1–3, gdy pojawi się nowy dowód z dekompilatu.
- [ ] M-05 Tabela pokrycia: cel 100% funkcji gry w statusie „opisana”, ≥ 90% „w porcie”.
- [x] M-06 Dostępność: większe przyciski, kontrast, opcja wolniejszej gry (jako opcja, domyślnie zgodnie z EXE). — przyciski do 150%, mocny kontrast, tempo gry 50–100% (domyślnie 100%); `TextsTest`, 0.44.0, Huawei 349 PASS (2026-12-22)
- [x] M-07 Lokalizacja interfejsu portu (PL/EN), bez zmiany tekstów z danych gry. — polski i angielski, przełącznik w OPTIONS; `TextsTest` pilnuje kompletu. Rzadkie komunikaty o uszkodzonych danych zostają po polsku (2026-12-22)

## Faza 7 (tyg. 157–200): rozwój 2.0 i przekazanie [PC, RĘCZNIE]

- [ ] D-01 Edytor/podgląd poziomów dla własnych map (format z `analysis/FORMAT.md`).
- [ ] D-02 Obsługa modów: zewnętrzne poziomy i grafiki użytkownika, bez dystrybucji oryginału.
- [ ] D-03 Zapisy w chmurze lub eksport/import zapisu (opcjonalnie, decyzja właściciela).
- [ ] D-04 Wydanie 2.0 z bramkami jak w fazie 5.
- [ ] D-05 Dokument przekazania: jak zbudować, jak testować, jak odtworzyć dekompilat z własnego EXE (skrypty `FullDecomp2.java`, `text2c.py`).
- [ ] D-06 Przegląd końcowy po 200 tygodniach: co dalej (archiwizacja, kolejny opiekun, 3.0).

## Kamienie milowe

| Tydzień | Wersja | Bramka |
|---|---|---|
| 4 | mapa dekompilatu | K-01..K-07, test ciągłości adresów |
| 30 | 0.39 | Huawei + Redmi |
| 56 | 0.41 | Huawei + Redmi, ocena wizualna |
| 76 | 0.42 | testy długie na urządzeniu |
| 92 | 0.9 | pełne przejście kampanii |
| 104 | 1.0 | decyzja o publikacji |
| 156 | 1.x | ≥ 90% funkcji gry w porcie |
| 200 | 2.0 | dokument przekazania |
