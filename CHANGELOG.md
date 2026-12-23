# Historia zmian

Wersje 0.1–0.6 to początkowy prototyp: czytnik `Gnomes.dat`, mapy, ruch, pierwsze walki i zapis.

## 0.51.0 (niewydana)

Brave Dwarves 2 ma początek i koniec. Krainy otwierają się po kolei, po każdej jest strona z podsumowaniem i tabela dziesięciu najlepszych wyników, a po ostatniej zakończenie. Doszły pomoc, twórcy oryginału, wybuchy, iskry, dym, bąbelki i punkty wylatujące nad krasnala.

- Krainy mają nazwy zamiast nazw folderów i kolejność z plików gry. Zmieniona kolejność ujawniła błąd: numery stworów brano z pierwszej krainy, a jej lista jest o jeden krótsza. Teraz liczy się najdłuższa lista.
- Automat używa prawdziwej fizyki krasnala i szuka drogi od startu krainy do ekranu z bossem. Pomija stwory, a kamienie uznaje za rozbite.
- Krainy można też otworzyć wszystkie naraz, przyciskiem na ich liście.

## 0.50.0 (niewydana)

W Brave Dwarves 2 działa sklep, pas z sześcioma miejscami, wszystkie bronie i przedmioty krasnala, automat do gry (tylko za pieniądze z gry), mapa krainy, dźwięki i zapis. Można grać krasnalem z kosturem albo z toporem. Pociski, które odkrywają skarby, wyrzucają klejnoty ukryte w skale. Panel na dole ekranu jest taki jak w oryginale: zdrowie, życia, okolica, pas i wynik.

- Kraina zaczyna się z jednym zapasowym życiem, jak w programie, a nie z trzema.
- Zapis powstaje przy wyjściu, przejściu aplikacji w tło i co jakiś czas po drodze. Jest jeden, a nowa kraina go zastępuje.
- Nie ma jeszcze pomocy, tabeli wyników, zakończenia ani cząsteczek.

## 0.49.0 (niewydana)

W Brave Dwarves 2 zaczyna się walka. Krasnal strzela, a stwory chodzą, latają, pływają, skaczą, atakują i giną. Czterech bossów ma własne zachowanie: Golem ciska głazami, Golem 2 przywołuje sople i spowalniającą burzę, Gribarus trzyma pociski wokół siebie, a Rycerz skacze na krasnala i zasłania się tarczą. Kamienie pękają po pięciu trafieniach, po ciosie krasnal jest przez sekundę nietykalny, a kraina kończy się po pokonaniu wszystkich na ostatnim ekranie. Zasady odczytano z programu. Nie ma jeszcze sklepu, zmiany broni, dźwięków i zapisu.

## 0.48.0 (niewydana)

Brave Dwarves 2 dostaje bohatera. Krasnal chodzi, skacze, spada, wchodzi po schodach, jeździ windami, przechodzi między ekranami i przez przejścia, odkrywa ukryte platformy oraz zbiera monety, klejnoty, mikstury i klucze. Zasady ruchu odczytano z programu. Stwory jeszcze stoją, a broni, sklepu i zapisu nie ma.

## 0.47.0 (niewydana)

Początek Brave Dwarves 2: po wybraniu własnego pliku `BD2.dat` można oglądać wszystkie ekrany jej krain, ze światłami, przedmiotami, stworami i muzyką. Gry jeszcze nie ma.

Broń w obu grach poprawiona według programów oryginału:

- Zwykłe pociski przelatują przez skałę. Ściany zatrzymują tylko głazy, płomienie i skalne palce, które mają własne zasady.
- Ogniste pociski skręcają do celu, także te wystrzelone przez wrogów w bohatera.
- Tornado zwalnia i wraca.
- Fale wojownika otwierają się w wachlarz: trzy fale w pierwszym ataku, osiem w mocniejszym.
- Czary startują z tych miejsc co w oryginale.
- W Back for Treasures piorun stoi od razu na całej wysokości, a gwiazda skręca według zasad tej gry.

## 0.46.0 (niewydana)

- Muzyka w Back for Treasures: wszystkie utwory z plików MO3.
- Menu, pomoc, wyniki i zakończenie Back for Treasures wyglądają jak w oryginale. Nowe krainy zaczynają się obrazkiem mapy świata.
- Migoczące lampy, więcej dźwięków i podpowiedź o wyborze broni w Back for Treasures.
- W obu grach poprawione elementy, które powinny zasłaniać bohatera, i dodane błyski na przedmiotach.

## 0.45.0 (niewydana)

- Próbna obsługa gry Back for Treasures: import jej pliku, wybór gry na starcie, 100 map, obaj bohaterowie, stwory, bossowie, dźwięki, menu i osobny zapis. Bez muzyki.
- Usunięte pojedyncze różowe piksele na brzegach animowanych kafli w motywach 2–5.

## 0.44.0 (2026-12-22)

- Interfejs po polsku i angielsku. Język wybiera się sam według telefonu, można go zmienić w OPTIONS.
- Tempo gry od 50% do 100%. Domyślne 100% to tempo oryginału.
- Mocny kontrast przycisków i rozmiar do 150%.

## 0.43.1 (2026-12-22)

- Sterowanie padem i klawiaturą w grze i w menu.
- Ekran obraca się, gdy odwrócisz telefon poziomo na drugą stronę (jeśli obracanie jest włączone).
- „Graj dalej” i strona opcji omijają otwór na aparat.
- Podłączenie klawiatury lub zmiana ustawień systemu nie przerywa gry.
- Automat potwierdził przejście wszystkich 55 map, bez wrogów.
- 284 sprawdzenia zasad gry działają na telefonie i na PC.

## 0.42.1 (2026-12-22)

- Płynniejszy ruch: obraz jest rysowany między krokami gry, więc postać nie przeskakuje na ekranach 60 Hz. Zasady gry bez zmian.

## 0.42.0 (2026-12-22)

Pierwsze publiczne APK, wersja testowa.

- Klucz podpisu może leżeć poza projektem (`keystore.local`).
- Silnik bez zmian względem 0.41.0. Automatyczna gra przez 120 minut na Huawei P9 Lite przeszła bez błędu, 59,5–60 kl./s.

## 0.41.0 (2026-12-22)

- Zapis jest utrwalany na dysku przed podmianą pliku, a uszkodzony plik zastępuje kopia, jeśli istnieje. Test odtwarza zapisy wszystkich 28 wersji formatu.
- Eksploracja poziomów nie nadpisuje już zapisu kampanii.
- Błąd w trakcie gry kończy się czytelną stroną zamiast zamknięcia aplikacji.
- Czytelne komunikaty przy uszkodzonym pliku i braku miejsca, usuwanie zaimportowanych plików w OPTIONS.
- Mniej alokacji podczas rysowania. Pomiar na Huawei P9 Lite: 60 kl./s na czterech mapach z największą liczbą wrogów.
- Audyt pięciu bossów: robak, minotaur i ognisty boss zgodni ze stanami z EXE.

## 0.40.0–0.40.6 (2026-12)

- Muzyka i dźwięki, cząsteczki i wybuchy.
- Oryginalny HUD, wybór czaru, menu, pomoc, tabela wyników i zakończenie.
- Animacje obu bohaterów, broń wojownika zależna od żywiołu, zdrowie wojownika 25.
- Przezroczyste przyciski dotykowe z ustawieniem rozmiaru, widoczności i strony.
- Usunięte demo 0.1.

## 0.33–0.39

- `GameSession` bez Androida i stały krok 75 Hz, fizyka z EXE, wszystkie czary i ataki, bossowie, hasła, życia, punkty i specjalne przedmioty. Szczegóły: `STATUS.md` i raporty `analysis/TESTS-*`.

---

Poniżej zachowane bez zmian opisy z dawnego README. Ograniczenia wymienione przy starych wersjach mogły już zostać usunięte.

## Aktualizacja 0.7

Bieżący instalator: dist/Brave-Open-Dwarves-0.7.apk. Gra ma teraz targetSdk 35. Dodano czytnik sześciu oryginalnych definicji animacji ANM i podgląd animacji z menu (klatki, pętle, pauza, zmiana tempa). Nie oznacza to jeszcze implementacji AI bossów. Zdarzenia ANM i oryginalna skala czasu pozostają nieustalone. Nieistniejące odwołania w oryginalnych plikach LICH/SPIDER są ujawniane, nie zastępowane zgadywanymi klatkami. Aktualizacja przeszła ponownie dziewięć testów integracyjnych na Huawei.

## Aktualizacja 0.8

Instalator: dist/Brave-Open-Dwarves-0.8.apk. Dodano 179 oryginalnych wind obu typów, ruch według torów i ograniczeń odczytanych z EXE, przenoszenie gracza i zapis stanu platform. Na Huawei przeszło 13 testów integracyjnych. Raport: analysis/TESTS-0.8.md. Oryginalne dane nadal importuje użytkownik; nie ma ich w APK ani paczce źródeł. To nadal rozwijany port, z niepełną zgodnością fizyki, walki i bossów.

## Aktualizacja 0.9

Instalator: dist/Brave-Open-Dwarves-0.9.apk. Drzwi mają oryginalną grafikę, sekwencję otwierania i dźwięk, dokładniejszy obszar wejścia oraz zapis postępu animacji. Na Huawei przeszło 16 testów integracyjnych. Szczegóły i ograniczenia: analysis/TESTS-0.9.md. Zegar animacji i zachowanie drzwi na poziomach bossów nadal wymagają pracy.

## Aktualizacja 0.10

Instalator: dist/Brave-Open-Dwarves-0.10.apk. Dodano oryginalną punktację skarbów na bieżącej mapie, zbieranie większej liczby kosztowności i dźwięk skrzyń. Poprawiono błędną interpretację przedmiotu31 oraz identyfikatory i działanie przedmiotów leczących. 20 testów integracyjnych przeszło na Huawei. Raport i ograniczenia: analysis/TESTS-0.10.md. APK i źródła nie zawierają oryginalnych zasobów.

## Aktualizacja 0.11

Instalator: dist/Brave-Open-Dwarves-0.11.apk. Oryginalne flagi poziomów uruchamiają śmiertelne obszary i tonięcie w wodzie. Zapis zachowuje licznik oddechu i częściowe obrażenia. Na Huawei przeszły23 testy integracyjne. Raport: analysis/TESTS-0.11.md. Pozostałe pułapki, pełna fizyka wody, bossowie i bronie są nadal w budowie.

## Aktualizacja 0.12

Instalator: dist/Brave-Open-Dwarves-0.12.apk. Poprawiono dobór klatek kierunku, skoku i wspinania. Postać utrzymuje pozycję na drabinie po zwolnieniu przycisku i może od niej odskoczyć. Pauza zatrzymuje animacje świata. Przeszło27 testów na Huawei. Raport: analysis/TESTS-0.12.md. Pełne animacje walki i śmierci oraz zgodność fizyki nadal wymagają pracy.

## Aktualizacja 0.13

Instalator: dist/Brave-Open-Dwarves-0.13.apk. Przejścia zachowują punkty skarbów i zdrowie. Główna kampania kończy się po50, a nie po dodatkowych mapach1001..1005; stan zakończenia i wynik są zapisywane. Na Huawei przeszło31 kontroli. Raport: analysis/TESTS-0.13.md. Nie jest to jeszcze grywalna od początku do końca kampania: obsługa bossów nadal wymaga pracy.

## Aktualizacja 0.14

Instalator: dist/Brave-Open-Dwarves-0.14.apk. Pierwszy boss (duży robak, mapa10) patroluje, przygotowuje atak i strzela, używając oryginalnych animacji ANM. Można zadawać mu obrażenia; jego pokonanie uruchamia otwieranie wyjścia. Na Huawei przeszły34 kontrole. Raport i istotne uproszczenia walki: analysis/TESTS-0.14.md. Pozostali bossowie nadal wymagają implementacji.

## Aktualizacja 0.15

Instalator: dist/Brave-Open-Dwarves-0.15.apk. Pocisk robaka używa właściwych oryginalnych ramek oraz potwierdzonej prędkości i zasięgu, przeliczonych na roboczy zegar portu. Pokonany boss pozostaje w oryginalnej klatce śmierci. Ponownie przeszły34 kontrole Huawei. Raport: analysis/TESTS-0.15.md. Obrażenia i pełne zachowanie bossów nadal wymagają pracy.

## Aktualizacja 0.16

Instalator: dist/Brave-Open-Dwarves-0.16.apk. Dodano minotaura z mapy20: patrol, oryginalne animacje i salwę ośmiu animowanych czaszek. Pociski poruszają się teraz także pionowo. Pokonanie bossa odblokowuje wyjście. Przeszło37 kontroli Huawei. Raport i ograniczenia: analysis/TESTS-0.16.md. Przywoływanie przeciwników i pozostali bossowie nadal wymagają pracy.

## Aktualizacja 0.17

Instalator: dist/Brave-Open-Dwarves-0.17.apk. Skorygowano wspólny zegar odtworzonych mechanizmów z roboczych60 do nominalnych75 kroków/s, zgodnie z domyślnym limitem oryginału. Na Huawei przeszło38 kontroli. Raport: analysis/TESTS-0.17.md. Tempo oryginału zależało również od ustawień i wydajności; port nie ma jeszcze pełnej zgodności fizyki, broni i bossów.

## Aktualizacja 0.18

Instalator: dist/Brave-Open-Dwarves-0.18.apk. Zdrowie aktorów, leczenie i obrażenia odtworzonych pocisków korzystają teraz z oryginalnych jednostek: bohater20HP, robak500, minotaur1000. Dodano migrację wcześniejszych zapisów. 38 kontroli Huawei przeszło. Raport: analysis/TESTS-0.18.md. Walka wręcz, obrażenia kontaktowe, pełne bronie i pozostali bossowie nadal wymagają pracy.

## Aktualizacja 0.19

Instalator: dist/Brave-Open-Dwarves-0.19.apk. Dodano wzajemne osłabianie i niszczenie przeciwnych pocisków oraz potwierdzone5HP obrażeń kontaktowych. Pozostała siła przechwyconego strzału wpływa na kolejne trafienie. Na Huawei przeszło40 kontroli. Raport: analysis/TESTS-0.19.md. Pełne bronie, osłony i pozostali bossowie nadal wymagają pracy.

## Aktualizacja 0.20

Instalator: dist/Brave-Open-Dwarves-0.20.apk. Czas niewrażliwości po trafieniu i ochrona przedmiotu40 wynikają teraz z oryginalnych liczników. Zapis zachowuje pozostałą ochronę. Na Huawei przeszły42 kontrole. Raport: analysis/TESTS-0.20.md. Odpychanie, pełne animacje trafienia, energetyczne osłony i pozostali bossowie nadal wymagają pracy.

## Aktualizacja 0.21

Instalator: dist/Brave-Open-Dwarves-0.21.apk. Dodano pająka z mapy30 i opadającą pajęczynę, która czasowo unieruchamia bohatera. Działają oryginalne animacje i zapis czasu związania. Na Huawei przeszło46 kontroli. Raport: analysis/TESTS-0.21.md. Pozostałe fazy pająka oraz bossowie40/50 nadal wymagają pracy.

### 0.22
Fire elemental actor on map 40: original animations, 750 health, basic patrol, defeat and exit unlock. Projectile attack and special state remain pending. Original game data must be supplied separately.

### 0.23
Fire elemental now casts three original missiles after nineteen ticks, with original directional frames and two damage points. Cast uses original nominal timing and random delay range. Special behavior and full movement fidelity remain pending.

### 0.24
Fire elemental teleports to original eligible floor cells, with original delay ranges and quick follow-up cast. Teleported position survives checkpoint restore. Particle effects, sounds, exact physics and boss timer persistence remain pending.

### 0.25
Checkpoint now preserves enemy vertical movement, turn delay, prepared attacks and fire elemental teleport countdown/pending state. Older checkpoints remain readable. Active projectiles and hero attack timing are still not saved.

## Wersja 0.26 — poprzedni punkt przerwania pracy

Dodano licza z poziomu50: oryginalne animacje i800 punktow zdrowia, trzy losowane ataki (osiem czaszek, trzy pociski kierunkowe lub cztery sople znad ekranu), teleportacje oraz zapis stanu. Po pokonaniu przeciwnikow na arenie otwiera sie ostatnie wyjscie (aktualizacja B-18: potwierdzono mape podzielna przez10 i sume HP bossow<=0; zwykle nietoperze nie blokuja wyjscia, szczegoly w STATUS.md). APK wymaga osobno dostarczonych oryginalnych plikow gry.

Port pozostaje nieukonczony. Dokladna fizyka i fazy bossow, czesc broni/przedmiotow, efekty i pelna zgodnosc kampanii wymagaja dalszej pracy. Starszy zapis poziomu50 sprzed dodania licza wymaga ponownego rozpoczecia tej mapy. Przerwa po0.26 zostala zakonczona na prosbe uzytkownika; rozwoj wznowiono.

## Wersja0.27 — wznowienie
Supaplex zostal wylaczony na Huawei. Dodano oryginalna reakcje licza na trafienie (przyspieszenie teleportacji) oraz odpornosci i podatnosc ognistego bossa na typy pociskow. Nie oznacza to jeszcze obslugi wszystkich broni oryginalu.

## Wersja0.28
Dodano cztery zasoby energii: zbieranie przedmiotow1..6, limit100, koszt podstawowego strzalu maga, licznik MANA oraz zachowanie energii w zapisie i miedzy poziomami. Mag zaczyna z25 jednostkami pierwszego zasobu. Pozostale czary i osobne wyposazenie bohaterow nadal wymagaja pracy.

## Wersja0.29
Poprawiono energie przy przejsciu do nowego rozdzialu: oryginal zeruje zasoby na mapach11/21/31/41 i przywraca25 jednostek poczatkowego kanalu bohatera. Zwykle przejscia zachowuja energie. Wczesniejsze przenoszenie wszystkich zasobow przez te granice w0.28 bylo niezgodne z oryginalem.

## Wersja0.30
Dodano automatyczne odnawianie podstawowej energii bohatera: jedna jednostka co128 nominalnych krokow gry, do25. Nadwyzka z przedmiotow pozostaje zachowana. Zapis pamieta czas do kolejnego odnowienia; pauza zatrzymuje licznik. Pozostale czary i ich odblokowywanie nadal wymagaja analizy.

## Wersja0.31
Kule mocy55..58 zwiekszaja teraz poziomy umiejetnosci. Mag moze odblokowac kule ognia i blyskawice; dotkniecie napisu CZAR w prawym dolnym rogu zmienia dostepny czar. Zapis i zwykle przejscia zachowuja poziomy oraz wybor, a nowy rozdzial je resetuje. Czwarty podstawowy czar i wyzsze poziomy nadal wymagaja odtworzenia.

## Wersja0.32
Dodano czwarty podstawowy czar maga, odblokowywany kula58: oryginalny pocisk, koszt energii i dwie klatki animacji. Wybor CZAR obejmuje teraz cztery podstawowe czary. Poprawiono czestotliwosc ich strzalow wedlug licznikow oryginalu. Wyzsze poziomy czarow i efekty trafienia nadal wymagaja pracy.
