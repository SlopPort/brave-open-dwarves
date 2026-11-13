# Brave Open Dwarves — stan prac i testów

Sprawdzone: **2026-11-13**. Podstawa: bieżący kod i historia Git, nie tylko odhaczenia w TODO.

## Bieżący punkt

- Manifest i `build.ps1`: **0.37**; zapis portu: **v27**.
- Bieżący zakres: częściowe prace nad pięcioma bossami, punkty W-23, kontakt C-31–C-33, trafienia C-34 i odrodzenia B-09. Historia kodu i szczegółowe raporty poniżej.
- W repozytorium są nowsze prace niż wersja 0.32 opisana w starszym TODO i w historii rozmowy.
- Bieżący plan: [TODO-1.0.md](TODO-1.0.md). [TODO.md](TODO.md) zachowano jako starszą listę.
- Najnowszy zapisany wynik: APK **0.37-w05b-score-lives** (manifest0.37.0), PC **PASS /880000 kroków**, Huawei **309/309 PASS**, ReachReport **42/55**. [Raport W-05b](analysis/TESTS-W05B-SCORE-LIVES-2026-11-13.md).
- Ten przegląd dokumentacji sprawdza istniejące raporty i historię kodu; nie oznacza ponownego uruchomienia testów ani nowego wydania.

## Wykonane i objęte testami komputerowymi

| Obszar | Wykonany zakres | Istotne granice |
|---|---|---|
| Dane oryginału | Czytanie archiwum, PCX, 55 map, ANM i FRM; walidacja uszkodzonych danych | Obsługa danych nie dowodzi pełnej zgodności rozgrywki |
| Architektura | `GameSession` bez Androida, stały krok 75 Hz, powtarzalne wejścia i ziarno RNG, `test-all.ps1` | Część testów logiki nadal pozostaje w runnerze urządzenia |
| Ruch | Stałe prędkości, skok i spadanie według odczytów EXE; drabiny, sondy ścian/sufitu, blokada skoku, windy i losowy start, odpychanie i blokada sterowania | Migracja całej reprezentacji na środek x/stopy y oraz jawne stany aktora są niedokończone |
| Świat | Zbieranie obsługiwanych przedmiotów, punkty skarbów, leczenie, klucze, drzwi i animacja otwarcia, śmiertelne pola, tonięcie, przejścia i zakończenie po mapie 50 | Nie wszystkie przedmioty i flagi mają zachowanie; przejścia do map bonusowych nieodtworzone |
| Energia i umiejętności | Cztery zasoby, limity, regeneracja, kule mocy 55–58, poziomy umiejętności, wybór i reset rozdziału | Wspólny wybór postaci/ekwipunek nadal wymaga dopracowania |
| Walka bohaterów | Kod czarów maga o indeksach 0–11 i ataków wojownika 0–11, tabela pocisków 1–27, koszty, zasięg, przechwytywanie, przebijanie, osłona, głaz/odłamki, orbity i spadające pociski | Dźwięki, część efektów, drżenie ekranu i pełne animacje nie są ukończone. Implementacja nie oznacza ręcznej walidacji wszystkich ataków |
| AI 2–6 | Stany ruchu i ataku, ukrycia/odrodzenia, kontakt, reakcje na trafienie i klatki stanów z odczytów EXE | Typ 5 nie rzuca ani nie rodzi szkieletów w odczytanych metodach — wcześniejsze nazwy zadań były błędne. Wygląd animacji wymaga oceny na ekranie |
| Bossowie | Obecne wszystkie pięć postaci; dotychczasowe ataki, pajęczyna, teleportacje i odporności; B-10 poprawia część czasu/zwrotu robaka | Sondy/ruch i ANM doprecyzowano w raportach poniżej, warunek ostatniego wyjścia wykonano w B-18; pełna kolejność AI/RNG, efekty/audio i ręczne walki pozostają otwarte |
| Zapis | Pozycje, przedmioty, energia/umiejętności, kampania, windy, drzwi, środowisko, ruch i odrzut, pociski w locie, timery walki i stany AI; plik tymczasowy/rename/backup | Pełny przegląd migracji i awarii nadal wymagany; starszy zapis może nie mieć nowych liczników AI |
| Audio | Inwentaryzacja próbek i mapowanie utworów w `MusicRules`, kontrola nagłówków WAV/IT | Nie ma kompletnego odtwarzacza muzyki ani podłączenia wszystkich dźwięków |

## Testy ponowione 2026-11-11

Poniżej zachowano wyniki pierwszego audytu na `ffa4eb4`; nowsze wyniki B-10/B-11/B-12 są opisane na końcu i w bieżącym punkcie powyżej.

1. **Pełny `test-all.ps1`: PASS** na HEAD `ffa4eb4`.
   - Archiwum: 244 wpisy, 114 obrazów PCX, 55 map; 19 odrzuconych nieprawidłowych przypadków.
   - Przeszły zestawy: walka, zapis, animacje, windy, drzwi, przedmioty, środowisko, klatki bohatera, bossowie, pociski i sesja.
   - Sesja: powtarzalność na 55 mapach, zegar 75 Hz, wejścia, zapis i koniec kampanii.
   - Fuzz: **880 000 kroków na 55 mapach**, nagłówki mediów i punkty kontrolne; przechodzi sprawdzenie wymaganych typów pocisków.
   - Pełny wynik: [analysis/status-2026-11-11-desktop.txt](analysis/status-2026-11-11-desktop.txt).
2. **ReachReport: 42/55** w przybliżonym modelu osiągalności.
   - Model nie potwierdził: 5, 6, 8, 9, 25, 27, 29, 33, 38, 43, 45, 1002, 1004.
   - Nie jest to automatyczny dowód błędu map ani dowód grywalności pozostałych. Model nie zastępuje pełnej symulacji walki i ręcznego przejścia.
   - Pełny wynik: [analysis/status-2026-11-11-reach.txt](analysis/status-2026-11-11-reach.txt).
3. **Huawei — dowód historyczny: 98/98** dla bramki 0.37 przy `550f242`.
   - [analysis/huawei-037-device-tests.txt](analysis/huawei-037-device-tests.txt), bez wpisu FAIL.
   - Po tej bramce doszła zmiana B-10 w `ffa4eb4`; dzisiaj potwierdzono ją na PC, bez ponowienia testów urządzenia.
   - Zielona bramka nie ocenia wszystkich nowych czarów/AI wizualnie ani całej kampanii. Część nowych mechanik ma tylko testy PC.

## Co nowego lub nieaktualnego w TODO

- Nowszy plan obejmuje wydania 0.33–1.0; refaktor, dużą część fizyki, walkę 0.36 i AI 0.37 już wykonano.
- Stare wpisy o nieustalonej progresji umiejętności, braku zapisu pocisków i braku odpychania były nieaktualne — skorygowano je.
- Stwierdzenie, że czary 5/6/7/9/10/11 nadal są blokowane, było nieaktualne — obecny kod je implementuje.
- F-23 miało jednocześnie `[x]` i opis „nierozstrzygnięte”. Kod już wyłącza osłonę w wodzie (`73aaf71`, `EnvironmentWorld`), więc poprawiono opis wykonania. Brakuje osobnej asercji tej reguły w `EnvironmentTest` i potwierdzenia wariantu drugiego bohatera.
- A-10/A-11 mają teraz opis zgodny z analizą: szarża typu 5 oraz brak potwierdzonego rzucania/rodzenia szkieletów.
- B-01 uzupełniono o dzisiejszą pełną listę 13 map niepotwierdzonych przez ReachReport.
- `tools/package_sources.py` nadal ma domyślną wersję **0.33**, podczas gdy manifest/build wskazują **0.37**. Synchronizacja i ponowna kontrola paczki pozostają do wykonania.
- README dostał odnośnik do aktualnego stanu; jego stara historia nie została potraktowana jako opis obecnej wersji.

## Najbliższe otwarte prace

- Rozstrzygnąć B-01 i dokończyć F-02/F-03/F-04/F-24; nie zakrywać ograniczeń fizyki nowymi odhaczeniami.
- Dokończyć B-10, B-12–B-21; części B-13/B-14 są już zaimplementowane i opisane poniżej. B-11 wykonano w opisanym zakresie. Najnowsza bramka Huawei po B-09: 271/271; wcześniejsze liczby opisują historyczne etapy.
- Przedmioty bez obsługi według aktualnego fuzz: **9, 10, 11, 34, 52, 53, 54, 70, 71, 79, 88, 162, 182**.
- Punkty za przeciwników dodano w W-23; otwarte pozostają mapy bonusowe, końcowe ekrany i hasła; pełne audio, muzyka, oryginalny HUD/menu i efekty.
- Przegląd migracji zapisu/awarii, wydajność i temperatura na urządzeniu, ręczna walidacja dotyku/animacji oraz 30 minut stabilnej gry.
- Ręczne przejście kampanii 1–50 i porównanie z oryginałem nadal nie są wykonane. **Projekt nie jest ukończonym portem 1.0.**

## Dalszy postęp 2026-11-11 — B-10
Po powyższym audycie dodano śmierć/odrodzenie robaka zależne od numeru mapy i zapis długiego licznika. Pełny PC PASS (880000 kroków), Huawei101/101. Testowy APK0.37-b10 zachowuje manifest0.37.0, nie zastępuje ukończonego wydania0.38. Dowody i ograniczenia: [raport B-10](analysis/TESTS-B10-2026-11-11.md). Wcześniejsze informacje o braku ponowienia Huawei opisują stan sprzed tej poprawki.

## Dalszy postęp 2026-11-11 — B-11
Odtworzono teleportację minotaura w stanie12 i zakresy jego timerów. Oryginał w tych funkcjach nie przywołuje przeciwników; poprawiono błędny opis TODO. PC PASS880000 kroków, Huawei104/104. [Raport B-11](analysis/TESTS-B11-2026-11-11.md); testowy APK0.37-b11. B-12 i pozostałe fazy bossów nadal częściowe.

## Dalszy postęp 2026-11-11 — część B-12
Dodano cykl śmierci/powrotu minotaura oraz zapis długiego licznika. Śmierć robaka/minotaura przerywa przygotowany atak. PC PASS880000 kroków; ReachReport42/55 bez zmiany; Huawei107/107. [Raport B-12](analysis/TESTS-B12-2026-11-11.md), testowy APK0.37-b12. Dokładny ruch i sondy minotaura pozostają nieukończone.

## B-12 — kierunek podczas przygotowania ataku
Minotaur śledzi stronę bohatera w każdym kroku stanu 9, także przy przejściu za jego plecy. Nowe asercje PC oraz pełny PC PASS880000; Huawei107/107 na APK0.37-b12-facing. Szczegóły: [raport kierunku](analysis/TESTS-B12-FACING-2026-11-11.md). Globalny timer ataku wymaga osobnej korekty; B-12 nadal nieukończone.

## B-12 — planowanie przerwy ataku
Następna przerwa minotaura jest losowana przy rozpoczęciu ataku i zamrożona podczas animacji; jej koniec nie losuje czasu ponownie. PC PASS880000, Huawei110/110 (w tym zapis licznika), ReachReport42/55. APK0.37-b12-timer zachowany i zainstalowany. [Raport](analysis/TESTS-B12-TIMER-2026-11-11.md). Wspólny charakter licznika i odliczanie przy blokadzie patrolu pozostają otwarte, podobnie jak sondy i spadanie.

## B-12 — licznik po udanym kroku
Zatrzymano odliczanie i wyzwalanie ataku przy ścianie lub w powietrzu; zero pozostaje nieaktywne. PC PASS880000, Huawei111/111, ReachReport42/55. APK0.37-b12-patrol-timer zachowany i zainstalowany. [Raport](analysis/TESTS-B12-PATROL-TIMER-2026-11-11.md). Nadal uproszczone sondy i reprezentacja globalnego licznika per Foe.

## B-12 — stałe spadanie
Minotaur wchodzi w stan spadania bez przemieszczenia, potem opada4px/krok bez przyspieszenia i ruchu bocznego. Lądowanie wyrównuje stopy; odrodzenie zeruje stan. PC PASS880000, Huawei114/114, ReachReport42/55. APK0.37-b12-fall zachowany i zainstalowany. [Raport](analysis/TESTS-B12-FALL-2026-11-11.md). Sondy ANM/patrol i globalny licznik nadal częściowe.

## B-12 — sondy z ANM
Minotaur używa wymiarów bieżącej klatki ANM do sond ścian/podłoża i miejsca salwy. Rysowanie korzysta z tego samego zapisywanego zegara. PC PASS880000, Huawei117/117, ReachReport42/55. APK0.37-b12-anm zachowany i zainstalowany. [Raport](analysis/TESTS-B12-ANM-2026-11-11.md). Pozostają krawędzie, kabiny wind, globalny licznik, dynamiczne prostokąty obrażeń i porównanie faz animacji.

## B-12 — decyzje przy krawędzi
Minotaur wykonuje krok przed losowaniem zwrotu przy braku podłoża±32; ściana zawraca natychmiast, bez prototypowego cooldown. PC PASS880000, Huawei117/117, ReachReport42/55. APK0.37-b12-ledge zachowany i zainstalowany. [Raport](analysis/TESTS-B12-LEDGE-2026-11-11.md).

## B-12 — wspólne zegary
Minotaury współdzielą dwa zegary w obrębie mapy, także gdy pierwsza instancja zginie. Zachowany zapis v15; sprawdzono plik i normalizację starszych wartości per aktor. PC PASS880000 oraz dodatkowy BossTest plików PASS, Huawei117/117, ReachReport42/55. APK0.37-b12-shared zachowany i zainstalowany. [Raport](analysis/TESTS-B12-SHARED-2026-11-11.md).

## B-12 / A-14a — kontakt minotaura i margines wojownika
Kontakt minotaura używa W106 i wysokości bieżącej klatki, niezależnie od wymiarów sond. GameSession przekazuje postać do kontaktu: margines wojownika20, maga17. PC PASS880000, Huawei121/121, ReachReport42/55; APK0.37-b12-contact zachowany i zainstalowany. [Raport](analysis/TESTS-B12-CONTACT-2026-11-11.md). Trafienia pocisków i reakcja osłony nadal otwarte.

## B-12 — trafienia pociskami
Minotaur ma obszar trafienia W106/H z ANM i pełne połowy rozmiarów pocisku. Faza powrotu jest podatna, śmierć nie pochłania strzału. PC PASS880000, Huawei124/124, ReachReport42/55. APK0.37-b12-projectile zachowany i zainstalowany. [Raport](analysis/TESTS-B12-PROJECTILE-2026-11-11.md). Pozostałe typy wymagają osobnej weryfikacji geometrii.

## C-31 — kontakt osłony
Osłona chroni zdrowie i zadaje5 zwykłym przeciwnikom, a bossom0/1 według parzystości kroku, z odpornościami maga/wojownika. Faza w nowym zapisie v16; migracje v15/v14 i starsze sprawdzone. PC PASS880000 plus RunStateTest migracji PASS, Huawei128/128, ReachReport42/55. APK0.37-shield-contact zachowany i zainstalowany. [Raport](analysis/TESTS-SHIELD-CONTACT-2026-11-11.md). Dźwięk, punkty i absolutna faza pomiędzy mapami nadal otwarte.

## W-23 — punkty za pokonanie
Dodano całą tabelę nagród i osobny wynik bieżącej mapy, nieodejmowany po odrodzeniu. Wynik w HUD/końcu kampanii i bankowanie korzystają z GameSession.totalScore. Zapis v17, migracja starszych daje0 nagród historycznych. PC PASS880000 plus dodatkowe migracje/sesja PASS, Huawei132/132, ReachReport42/55. APK0.37-defeat-score zachowany i zainstalowany. [Raport](analysis/TESTS-DEFEAT-SCORE-2026-11-11.md). Efekty/numerki nagród pozostają otwarte.

## B-12 — kabiny wind
Sonda boczna minotaura korzysta ze wspólnego stanu wind sesji i wymiarów W106/H klatki. PC PASS880000, Huawei135/135, ReachReport42/55. APK0.37-b12-cabin zachowany i zainstalowany; zapis nadal v17. [Raport](analysis/TESTS-B12-CABIN-2026-11-11.md). Ewentualna jazda minotaura na windzie nie została potwierdzona.

## U-11 / B-12 — czas poleceń ANM
Minotaur używa wykonania FRAME/PAUSE/LOOP zgodnie z odczytem EXE; chód zmienia klatkę po11 wywołaniach i pętla trwa45. PC PASS880000, Huawei136/136, ReachReport42/55. APK0.37-anm-native-timing zachowany i zainstalowany, zapis v17. [Raport](analysis/TESTS-ANM-NATIVE-TIMING-2026-11-11.md). Kolejność wyboru sekwencji przy zmianie stanu nadal otwarta.

## B-12 / U-11 — wybór sekwencji a stan aktora
Wybrana animacja minotaura jest niezależna od zmiany stanu/kierunku w dalszej części kroku. Zapis v18 zachowuje ją, także na wejściu w atak. PC PASS880000 plus BossTest/RunStateTest granic PASS, Huawei140/140, ReachReport42/55. APK0.37-b12-selected-anm zachowany i zainstalowany. [Raport](analysis/TESTS-B12-SELECTED-ANM-2026-11-11.md). Kolejność specjalnego zegara i porównanie wizualne nadal otwarte.

## B-12 — specjalny zegar przed Walk/podłożem
Przeniesiono odliczanie przed wybór klatki chodu i sondę podparcia; wygaśnięcie zachowuje klatkę i ma pierwszeństwo przed wejściem w spadanie. PC PASS880000, Huawei142/142, ReachReport42/55; APK0.37-b12-special-order zachowany i zainstalowany, zapis v18. [Raport](analysis/TESTS-B12-SPECIAL-ORDER-2026-11-11.md).

## C-32 — faza kontaktu przed ruchem
Wydzielono kontakt przed zwykłym ruchem bohatera i aktualizacją AI; odrzut może ruszyć w tym samym kroku. PC PASS880000 plus dodatkowy CombatTest granicy ochrony PASS, Huawei144/144, ReachReport42/55. APK0.37-contact-order zachowany i zainstalowany, zapis v18. Potwierdzono też non-loop ANM zerowym ogonem (AnimationTest PASS). [Raport](analysis/TESTS-CONTACT-ORDER-2026-11-11.md).

## B-14 — śmierć i powrót pająka
Dodano długi stały licznik śmierci, przerwanie strzału, powrót w miejscu z pełnym HP i40 nieaktywnymi krokami. Reszta precyzji chroni odliczanie150000s przed błędem float. PC PASS880000 plus BossTest zapisu PASS, Huawei149/149, ReachReport42/55; APK0.37-b14-spider-return zachowany i zainstalowany, zapis v18. [Raport](analysis/TESTS-B14-SPIDER-RETURN-2026-11-11.md). Faza animacji śmierci nadal otwarta.

## B-13 — warunki kolejnej pajęczyny
Atak pająka wymaga udanego kroku, niezwiązanego bohatera, oryginalnych sond wysokości i przekroczenia przerwy; usunięto dodatkowy LOS. PC PASS880000 plus BossTest granic PASS, Huawei154/154, ReachReport42/55. APK0.37-b13-spider-web-rules zachowany i zainstalowany. [Raport](analysis/TESTS-B13-SPIDER-WEB-RULES-2026-11-11.md). Dokładny ruch/ANM nadal otwarty.

## B-13 — patrol pająka
Wydzielono krok4px, sondy boku3/8W i podłoża±32, natychmiastowe zwroty i brak grawitacji. PC PASS880000 plus BossTest po nazwie helpera PASS, Huawei157/157, ReachReport42/55. APK0.37-b13-spider-patrol zachowany i zainstalowany. [Raport](analysis/TESTS-B13-SPIDER-PATROL-2026-11-11.md). Dynamiczne W/H ANM i fazy animacji nadal otwarte.

## B-13/B-14 — ANM pająka
Sondy, kontakt, trafienia i rysowanie pająka używają bieżących wymiarów ANM; wybrana sekwencja zachowuje granice stanów. Zapis v19, migracja18 i walidacja sprawdzone. PC PASS880000 plus BossTest plików PASS, Huawei162/162, ReachReport42/55; APK0.37-b13-spider-anm zachowany i zainstalowany. [Raport](analysis/TESTS-B13-SPIDER-ANM-2026-11-11.md). Efekty i porównanie wizualne nadal otwarte.

## B-13 — korekta pozy po ocenie renderera
Kontrolowane klatki Huawei ujawniły błędny wybór Shot zamiast Attack. Potwierdzono literały EXE i poprawiono sekwencję, geometrię oraz testy. Obraz AttackRight sprawdzono ponownie: kierunek poprawny, stopy/przezroczystość/HUD widoczne. PC PASS880000 plus BossTest lewej pozy PASS, Huawei165/165, ReachReport42/55. APK0.37-b13-spider-attack-pose zachowany i zainstalowany. [Raport](analysis/TESTS-B13-SPIDER-ATTACK-POSE-2026-11-11.md). To kontrolowane renderowanie, nie ręczna walka.

## C-33 — flaga aktywnego kontaktu
Oddzielono contactActive od licznika nieaktywności, tak aby jego zero nie uruchamiało obrażeń przed aktualizacją aktora. Zapis v20 zachowuje flagę; migracja19 i walidacja sprawdzone. PC PASS880000 plus RunStateTest pliku PASS, Huawei169/169, ReachReport42/55; APK0.37-foe-contact-flag zachowany i zainstalowany. [Raport](analysis/TESTS-FOE-CONTACT-FLAG-2026-11-11.md).

## Przegląd TODO i dowodów — 2026-11-11, HEAD 258b3b2

Sprawdzono bieżący plan, ostatnie commity i zachowane logi. Nie uruchamiano ponownie gry ani testów; poniższe wyniki pochodzą z istniejących raportów. Brak nowszych zmian kodu w katalogu roboczym w chwili przeglądu.

- **Zrobione i przetestowane:** C-31 (kontakt osłony), C-32 (kontakt przed ruchem), C-33 (osobna flaga kontaktu i zapis v20), W-23 (punkty za przeciwników); B-11 (teleportacja minotaura).
- **Zrobione częściowo i przetestowane w opisanym zakresie:** ruch/sondy/zegary/ANM minotaura B-12; patrol, warunki pajęczyny i poprawna animacja Attack pająka B-13; śmierć, długi licznik i powrót pająka B-14. Pozostawiono nieodhaczone pełne zadania, bo efekty, zgodność wszystkich faz i ręczne porównanie nie są zamknięte.
- **Zweryfikowane logi:** pełny PC PASS, 880 000 kroków na 55 mapach; dodatkowy RunStateTest PASS; Huawei 169 wpisów PASS, brak FAIL/Exception; ReachReport 42/55. Źródła: [raport C-33](analysis/TESTS-FOE-CONTACT-FLAG-2026-11-11.md).
- **Zweryfikowany plik APK:** SHA256 zgodny z raportem: `7AA0879F9769E3FE23DF003A077558693775268DFA0EF9F85E86E0FCB7228133`. To testowy `0.37-foe-contact-flag`, nie ukończone wydanie 0.38.
- **Nadal otwarte:** 13 map niepotwierdzonych przez model, pełna migracja współrzędnych/fizyki, pozostałe fazy bossów (w tym ognisty boss i licz), 15 typów przedmiotów, bonusy, muzyka/audio, oryginalny interfejs oraz ręczne przejście kampanii i test 30 minut na telefonie.

W tym przeglądzie uaktualniono przestarzały skrót w historycznym TODO, opis bieżącego zakresu i listę najbliższych prac. Analiza ognistego bossa nie ma jeszcze nowej implementacji ani wyniku testów do odhaczenia.

## B-15 — zweryfikowane przypisanie EXE
Tabela dispatch potwierdza, że dawny adres B-15 `0x407e60` dotyczy licza. Poprawiono TODO na aktualizację ognistego `0x407570` i relokację `0x407c80`. Odczyt handlera śmierci i gałęzi stanu4 nie wykazuje odliczania powrotu jak u pająka/minotaura; nie dodano takiego zachowania. Adresy i ograniczenia zapisano w [FORMAT.md](analysis/FORMAT.md). To nowa analiza, bez zmiany silnika, nowego APK lub ponowienia testów. B-15/B-16 nadal otwarte.

## B-15 — specjalny zegar przed podłożem
Poprawiono pierwszeństwo teleportacji ognistego bossa nad wejściem w spadanie i nieaktywność zegara0. PC PASS880000, Huawei172/172 wraz z checkpointem, ReachReport42/55. APK0.37-b15-special-order zachowany i zainstalowany; zapis v20. [Raport](analysis/TESTS-B15-SPECIAL-ORDER-2026-11-11.md). B-15/B-16 nadal częściowe; to nie ukończona wersja0.38.

## B-15 — planowanie i odliczanie ataku
Zegar odlicza się po udanym podpartym kroku; zero nie wyzwala ataku. Przerwa losowana na wejściu pozostaje zamrożona podczas rzucania i nie jest zmieniana na końcu. PC PASS880000 i dodatkowy BossTest PASS, Huawei175/175 (także checkpoint), ReachReport42/55. APK0.37-b15-attack-clock zachowany i zainstalowany, zapisv20. [Raport](analysis/TESTS-B15-ATTACK-CLOCK-2026-11-11.md). Ruch/ANM i globalne zegary wielu instancji nadal niepełne.

## B-15 — współdzielone zegary
Wszystkie instancje typu11 używają jednej pary zegarów, oddzielnej od minotaurów; martwy pierwszy aktor nie zatrzymuje pozostałych. Zapisv20 zachowany, normalizacja starszych wartości i próba pliku sprawdzone. PC PASS880000 plus BossTest pliku PASS, Huawei178/178, ReachReport42/55. APK0.37-b15-shared-clocks zachowany i zainstalowany. [Raport](analysis/TESTS-B15-SHARED-CLOCKS-2026-11-11.md). Ruch/ANM, efekty i porównanie ręczne nadal otwarte.

## B-16 — stałe spadanie ognistego bossa
Usunięto przyspieszaną grawitację i poziomy dryf; wejście/lądowanie rozdzielone od patrolu, zegary stoją w powietrzu. PC PASS880000, także odtworzenie spadania po capture/restore; Huawei181/181, ReachReport42/55. APK0.37-b16-fire-fall zachowany i zainstalowany; zapisv20. [Raport](analysis/TESTS-B16-FIRE-FALL-2026-11-11.md). ANM/wymiary i dokładny patrol nadal otwarte.

## B-12/B-13/B-16 — korekta podparcia
Ponowny odczyt EXE wykazał, że wystarcza jeden z dwóch punktów podłoża, a szerokość sond minotaura/ognistego w tym trybie wynosi106. Poprawiono wspólną sondę i stare oczekiwania krawędzi w testach. Końcowy pełny PC PASS880000, Huawei183/183, ReachReport42/55. APK0.37-boss-footing zachowany i zainstalowany, zapisv20. [Raport i korekta wcześniejszych ustaleń](analysis/TESTS-BOSS-FOOTING-2026-11-11.md). Dokładny patrol/ANM ognistego pozostaje otwarty.

## B-16 — ściany i losowe zwroty przy krawędzi
Ognisty boss zawraca przy ścianie bez zwłoki, przy krawędzi wykonuje losowanie po kroku/helperze zamiast automatycznie zawracać. Boczną sondę minotaura/ognistego skorygowano na stałą106; kontakt ognistego także106. PC PASS880000 plus BossTest klatki90 PASS, Huawei186/186, ReachReport42/55. APK0.37-b16-fire-patrol zachowany i zainstalowany; zapisv20. [Raport](analysis/TESTS-B16-FIRE-PATROL-2026-11-11.md). ANM/śmierć, trafienia pociskami i efekty nadal otwarte.

## B-16 — wybrana ANM i ocena renderowania
Ognisty używa własnej wybranej ANM/animClock, z zachowaniem klatki na granicach stanów; Dead ma oryginalne2x2. Zapisv21, odczytv20 i walidacja sprawdzone. PC PASS880000, Huawei192/192, ReachReport42/55. Obejrzano kontrolowane klatki chodzenia/rzucania/śmierci z Huawei; bez nowej ręcznej walki. APK0.37-b16-fire-anm zachowany i zainstalowany. [Raport](analysis/TESTS-B16-FIRE-ANM-2026-11-11.md). Pociski/efekty/audio i pełne porównanie pozostają otwarte.

## B-16 — pełne granice trafień pociskami
Ognisty używa W106/H bieżącej ANM, środka od stóp i pełnych połówek pocisku; ostre granice i pominięcie martwego aktora sprawdzone. PC PASS880000, Huawei197/197, ReachReport42/55. APK0.37-b16-fire-projectile zachowany i zainstalowany; zapisv21. [Raport](analysis/TESTS-B16-FIRE-PROJECTILE-2026-11-11.md). Efekty/audio i ręczne porównanie nadal otwarte.

## B-17 — śmierć i odrodzenie licza
Dodano mapowy licznik śmierci z resztą precyzji i zapisemv21, powrót na start/800HP oraz pełne100 nieaktywnych kroków z prawidłową granicą kontaktu. Widok zachowuje Dead podczas nieaktywności. PC PASS880000, Huawei204/204 i ocena kontrolowanego obrazu, ReachReport42/55. APK0.37-b17-lich-return zachowany i zainstalowany. [Raport](analysis/TESTS-B17-LICH-RETURN-2026-11-11.md). B-17 częściowe; B-18/reguła ostatniego wyjścia nadal niepotwierdzone.

## B-18 — oryginalny warunek wyjścia
Na mapach podzielnych przez10 drzwi otwiera suma podpisanych HP bossów<=0; zwykłe nietoperze nie są liczone. Poprawiono warunek sesji i zapisv22 (ujemne HP), testy pliku/fixture21 oraz granice. PC PASS880000, Huawei207/207, ReachReport42/55. APK0.37-b18-final-exit zachowany i zainstalowany. [Raport](analysis/TESTS-B18-FINAL-EXIT-2026-11-11.md). B-18 wykonane w zakresie warunku; ręczne przejście finału i pełne zakończenie nadal otwarte.

## Licz — wspólne zegary, 2026-11-13
Dokończono przerwaną poprawkę: wspólne zegary typu12, atak po udanym kroku i przerwa na wejściu, zamrożenie podczas castu, special przed podłożem i wspólna reakcja na trafienie. Zapisv22 zachowany. Pełny PC ponowiony PASS880000, Huawei212/212, ReachReport42/55. APK0.37-lich-shared-clocks zachowany i zainstalowany. [Raport](analysis/TESTS-LICH-SHARED-CLOCKS-2026-11-13.md). Dokładny ruch/ANM/geometria licza i efekty nadal otwarte.

## Licz — spadanie i patrol, 2026-11-13
Odtworzono stałe4px spadania bez dryfu, wejście/lądowanie, przerwę zegarów, krok3px, natychmiastowe ściany i losowe krawędzie po helperze. Sondy/kontakt mają szerokość106. PC PASS880000+dodatkowy BossTest podparcia, Huawei217/217, ReachReport42/55. APK0.37-lich-movement zachowany i zainstalowany; zapisv22. [Raport](analysis/TESTS-LICH-MOVEMENT-2026-11-13.md). ANM/geometria stanów i pociski/efekty nadal otwarte; dopisano B-04 o kolejności losowań ognistego.

## B-04 — kolejność losowań, 2026-11-13
Naprawiono błąd zanotowany przy ruchu licza: ognisty losuje przerwę ataku przed decyzją krawędzi. Nowa regresja wykazała błąd przed zmianą. Pełny PC PASS880000, Huawei218/218, ReachReport42/55. APK0.37-b04-fire-order zachowany i zainstalowany; zapisv22 bez zmian. [Raport](analysis/TESTS-B04-FIRE-ORDER-2026-11-13.md). Oryginalny globalny RNG i pozostałe braki portu nadal otwarte.

## Licz — natywna ANM i zatrzymana klatka, 2026-11-13
Odtworzono zachowanie brakujących FallLeft/Right: ostatnia klatka/czas zostaje zatrzymana, istniejący Walk restartuje po powrocie. ANM aktora steruje geometrią i widokiem; Dead2x2. Zapisv23 przechowuje źródło zatrzymanej klatki, odczytv22 i walidacja sprawdzone. PC PASS880000, Huawei224/224 oraz ocena kontrolowanych obrazów, ReachReport42/55. APK0.37-lich-anm zachowany i zainstalowany. [Raport](analysis/TESTS-LICH-ANM-2026-11-13.md). Dokładne pociski/efekty/audio i ręczne porównanie nadal otwarte.

## Licz — trafienia pociskami, 2026-11-13
Dokładne graniceW106/H bieżącej ANM, kotwica stóp i pełne połówki pocisku; faza powrotu podatna wedługDead2, martwy aktor pomijany. PC PASS880000, Huawei231/231, ReachReport42/55. APK0.37-lich-projectile zachowany i zainstalowany; zapisv23 bez zmian. [Raport](analysis/TESTS-LICH-PROJECTILE-2026-11-13.md). Efekty/audio, pełna kolejność i ręczne porównanie nadal otwarte.

## B-05 — precyzja robaka/minotaura, 2026-11-13
Usunięto dryf float długiego licznika przez zachowanie reszty oraz skracanie nowej fazy powrotu100→99 w tym samym kroku. Regresja wykryła błąd przed zmianą; PC PASS880000 (75 kroków z plikiem po37), Huawei237/237, ReachReport42/55. APK0.37-boss-return-precision zachowany i zainstalowany; zapisv23 bez zmian. [Raport](analysis/TESTS-BOSS-RETURN-PRECISION-2026-11-13.md). Pozostała zgodność bossów i ręczna kampania nadal otwarte.

## B-10a — animacje robaka, 2026-11-13
Wybrana natywna ANM i własny zegar robaka sterują rysowaniem oraz wymiarami kontaktu/trafienia. Obie kierunkowe śmierci i ich zachowanie w powrocie zapisane wv24; fixturev23/walidacja sprawdzone. PC PASS880000, Huawei243/243 oraz ocena kontrolowanych obrazów, ReachReport42/55. APK0.37-worm-anm zachowany i zainstalowany. [Raport](analysis/TESTS-WORM-ANM-2026-11-13.md). Patrol/grawitacja/warunek ataku i emisja pocisku nadal otwarte (B-06).

## B-06 — patrol i strzał robaka, 2026-11-13
Odtworzono sondy ANM/bok i podłoże±32 przed3px ruchem, natychmiastowy zwrot, brak grawitacji i atak po udanym kroku. Emisja ma kierunkoweW/2 i pionfeet-15. Finalny PC PASS880000, Huawei247/247, ReachReport42/55. APK0.37-b06-worm-patrol zachowany i zainstalowany; zapisv24. [Raport](analysis/TESTS-B06-WORM-PATROL-2026-11-13.md). Fuzz nie widział25, ale dedykowane testy strzału PC/device przeszły; pełna ręczna walka nadal otwarta. B-07 zapisuje audyt kotwic innych bossów.

## B-07 — wysokość emisji pocisków, 2026-11-13
Usunięto1px przesunięcia u pająka/minotaura/ognistego/licza, licząc offset od stóp zamiast dolnej krawędzi prostokąta portu. Nowa regresja wykryła błąd przed zmianą; PC PASS880000, Huawei252/252, ReachReport42/55. APK0.37-b07-emission-anchor zachowany i zainstalowany; zapisv24 bez zmian. [Raport](analysis/TESTS-B07-EMISSION-ANCHOR-2026-11-13.md). Sople zviewportY bez zmian; ręczne porównanie i pozostałe braki nadal otwarte.

## B-08 — korekta wspólnej inicjalizacji, 2026-11-13
Ścieżka415460 wywołuje ponownie typowy initializer: robak/minotaur/licz wybieraWalkLeft, a10/12 resetują wspólne zegary. Robak zachowuje absolutny termin+32, więc czas upływa także podczas nieaktywności. To zastępuje wcześniejsze opisyDead jako nowej fazy powrotu; stare raporty oznaczono korektą. PC PASS880000, Huawei258/258 i poprawiony obraz powrotu licza, ReachReport42/55. APK0.37-b08-return-init zachowany i zainstalowany; zapisv24. [Raport](analysis/TESTS-B08-RETURN-INIT-2026-11-13.md). Pełna kolejnośćAI/RNG i pozostałe braki nadal otwarte.

## C-34 — trafienia w zwykłych przeciwników, 2026-11-13
Typy2..6 używają pełnych połówek pocisku, natywnych wymiarów i środka od stóp, jak bossowie; usunięto stary fallback7/8px. Regresja wykryła błąd przed zmianą. PC PASS880000 i20 granic, Huawei263/263, ReachReport42/55. APK0.37-regular-projectile zachowany i zainstalowany; zapisv24 bez zmian. [Raport](analysis/TESTS-REGULAR-PROJECTILE-2026-11-13.md). Pełna kolejność walki, fizyka map i ręczna kampania nadal otwarte.

## Przegląd TODO 2026-11-13 — B-09 i aktualne dowody

Dopisano brakującą poprawkę B-09: przeciwnicy2–6 zachowują pełny licznik fazy powrotu, a śmierć przerywa przygotowany atak/pauzę. Nowa regresja wykryła błąd przed poprawką. Pełny PC PASS880000 kroków/55 map, Huawei271/271 bez FAIL/Exception, ReachReport42/55. [Raport i logi](analysis/TESTS-B09-REGULAR-RETURN-2026-11-13.md). Kod, testy i dowody B-09 utrwalono razem.

Podczas tego przeglądu odczytano istniejące logi; nie uruchamiano ponownie całych testów. Ponownie sprawdzono podpisy v1/v2/v3 i zawartość najnowszego APK: manifest, dex i trzy wpisy podpisu, bez zasobów gry. Poprawiono nieaktualne podsumowania B-17 oraz odniesienia do ukończonego B-18. Wyniki historyczne zachowano.

Nadal otwarte: 13 map niepotwierdzonych przez przybliżony ReachReport, migracja współrzędnych F-02/F-03/F-04, brakujące przedmioty, mapy bonusowe, pełne audio/menu/HUD, ręczne walki z bossami (skryptowe zwycięstwa dodano później w B-19), kampania1–50 oraz30-minutowy test wydajności na Huawei. Brak podstaw do oznaczenia0.38 lub1.0 jako ukończonych.

## B-19 — skryptowe zwycięstwa, 2026-11-13
Dodano standardową bramkę integracyjną: pięć oryginalnych map bossów, pełne HP, wielokrotne zwykłe ataki wojownika, śmierć/nagroda i otwarcie wyjścia przez GameSession. Wszystkie pięć przypadków PASS; pełny PC PASS880000 kroków/55 map. [Zakres, wyniki i ograniczenia](analysis/TESTS-B19-SCRIPTED-VICTORY-2026-11-13.md). Bohater ma odporność i skryptowo podąża za celem, więc B-20/ręczna kampania pozostają otwarte. Tylko testy/dokumentacja: bez nowego APK ani ponowienia Huawei; ostatni Android B-09:271/271.

## B-22 — odradzanie w kolejności aktorów, 2026-11-13
Usunięto osobny przebieg wszystkich powrotów przed żywymAI. Powrót teraz resetuje wspólne zegary w miejscu danego aktora, zgodnie z pętlą415840. Regresja wykryła błąd przed zmianą; PC PASS880000/55 map (w tym B-19), Huawei275/275, Reach42/55. [Dowód, logi i ograniczenia](analysis/TESTS-B22-ACTOR-ORDER-2026-11-13.md). APK0.37-b22-actor-order zachowany/zainstalowany, podpisy i brak zasobów potwierdzone; zapisv24. Nie zamyka całej kolejności slotów/RNG/pocisków ani ręcznej kampanii.

## W-24 — zatrzymanie przeciwników, 2026-11-13
Przedmiot20 uruchamia500 globalnych kroków zatrzymania żywegoAI/ANM. Martwi wracają, pociski/bohater/windy działają, kontakt nadal może ranić. Efekt działa w kroku zebrania i zachowuje pozostały czas w zapisiev25; wcześniejsze zapisy wczytują się z0. Pełny PC PASS880000, dodatkowy test500 kroków/korupcji, Huawei290/290, Reach42/55. [Dowód EXE, logi i ograniczenia](analysis/TESTS-W24-TIME-STOP-2026-11-13.md). APK0.37-w24-time-stop zainstalowany/zachowany, podpis/brak zasobów potwierdzone. Dźwięk i pełna kolejność przedmiotów pozostają otwarte.

## Analiza pozostałych przedmiotów, 2026-11-13
Ustalono dyspozytor9–11/34/51–54, dwa pola ekwipunku i powiązanie licznika żyć z kopią checkpointu. Typ34 tworzy rekord i uruchamia osobny ekran; nie jest automatycznym przejściem mapy. [Adresy i niewyjaśnione zależności](analysis/ITEM-DISPATCH-REMAINING-2026-11-13.md). Skorygowano zaległe W-03/W-08: mechanika typu20 jest już wykonana jakoW-24. Ten etap zmienia analizę/TODO, bez nowego APK i bez ponowienia testów.

## W-04a — odczyt oryginalnych haseł, 2026-11-13
Dodano czytnik lokalnych rekordów slots z dwarves.sav i oddzielny profil kontenera. Odczyt prawdziwego pliku (9999 rekordów/67 aktywnych) działa na PC i Huawei bez zmiany oryginału. Hasło odwołuje się do lokalnej tabeli, nie koduje samodzielnie stanu. Pełny PC PASS880000/55 map, Huawei293/293, Reach42/55. [Dowód, logi i ograniczenia](analysis/TESTS-W04A-NATIVE-PASSWORD-2026-11-13.md). APK0.37-w04a-password-reader zachowany/zainstalowany, podpisy/brak zasobów i pliku zapisu potwierdzone; zapis portuv25. Brak jeszcze ekranu hasła, importu do sesji i tworzenia rekordów; W-04/przedmiot34 pozostają nieukończone.

## W-04b — walidacja i warunki odtworzenia, 2026-11-13
Czytnik sprawdza warunki portu przed przyszłym zastosowaniem rekordu: rzeczywistą mapę, energię i podstawowy poziom ataku.65/67 aktywnych rekordów lokalnego pliku spełnia te warunki; źródło pozostaje niezmienione. Pełny PC PASS880000, Huawei294/294. [Raport i nowe ustalenia EXE](analysis/TESTS-W04B-PASSWORD-VALIDATION-2026-11-13.md). APK0.37-w04b-password-validation zachowany/zainstalowany, zapisv25. Odtwarzanie wymaga jeszcze W-05a:3 zapasowych żyć, kopii ekwipunku z początku mapy i właściwego retry. UI i przedmiot34 pozostają otwarte; walidacja nie uruchamia jeszcze rozgrywki z hasła.

## W-05a — życia i trwały powrót po śmierci, 2026-11-13
Dodano3 zapasowe życia, odtworzenie obsługiwanego ekwipunku wejścia na mapę, zachowanie wyniku, zbieranie przedmiotu51 oraz koniec gry bez dalszego retry. Śmierć i zużyte życia są trwałe po restarcie aplikacji; zapisv26, v1–25 mają jawny fallback3/kopia bieżącego ekwipunku. Pełny PC PASS880000, dodatkowe RetryTest/migracje, Huawei303/303 i ocena obu ekranów, Reach42/55. [Dowody i ograniczenia](analysis/TESTS-W05A-LIVES-2026-11-13.md). APK0.37-w05a-lives zachowany/zainstalowany, podpisy i brak zasobów potwierdzone. Odtwarzanie z hasła/UI, automatyczne życia od punktów, oryginalna animacja/opóźnienie śmierci i nieobsługiwane wyposażenie pozostają otwarte.

## W-05b — dodatkowe życia od wyniku, 2026-11-13
Dodano progi50000/100000/co100000, jedną premię na krok, osobny próg wejściowej kopii oraz zachowanie terminalnej śmierci mimo późnej nagrody. Błąd autosave nie powtarza premii. Zapisv27 zachowuje progi i flagę;v1–26 mają opisany fallback bez zaległych nagród. Pełny PC PASS880000, Huawei309/309, Reach42/55. [Dowód i testy](analysis/TESTS-W05B-SCORE-LIVES-2026-11-13.md). APK0.37-w05b-score-lives zachowany/zainstalowany, podpis/brak zasobów potwierdzone. Import/odtworzenie z hasła, przedmiot34, brakujące wyposażenie i pełna kampania pozostają otwarte.
