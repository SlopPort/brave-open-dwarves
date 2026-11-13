# W-05a: zapasowe życia, ekwipunek wejścia i trwała śmierć

## EXE i wykonany zakres

411f92 ustawia3 zapasowe życia.412d47..412d5a kopiuje51B stanu przy wejściu na mapę.4156eb odróżnia śmierć od przejścia;4156f4..4156fd zmniejsza licznik w kopii checkpointu4a6a78;415735..415748 przywraca kopię, zachowując bieżący wynik przez41572d/415749..41574c.41757a..417583 ustawia koniec gry, gdy licznik bieżącego stanu<=0. Zero zapasowych żyć pozwala dokończyć bieżącą próbę, ale nie rozpocząć kolejnej po śmierci.51->416338 zwiększa bieżący licznik+0 o1.

RetryState przechowuje obsługiwane pola kopii wejściowej: życia, postać, wybór ataku, cztery energie i poziomy umiejętności. GameSession.retry odtwarza świeżą mapę, zmniejsza licznik w kopii, przywraca te pola i zachowuje cały wynik w bankedScore, bez ponownego doliczania zabitych przeciwników. Przejście mapy przenosi życia i tworzy nową kopię po resecie rozdziału. Bez zapasu retry nie zmienia świata. Wybrana postać dostaje właściwy początkowy kanał energii; wcześniejszy load zawsze opierał się na magu.

Przedmiot51 jest teraz zbierany. Zmienia bieżący licznik; nie nadpisuje od razu starszej kopii wejściowej, zgodnie z osobnymi adresami w EXE. Test:wejście3,zebranie4,śmierć przywraca2 z pomniejszonej kopii3. Również przypadek kopia0/bieżące1 prowadzi do-1 i blokady następnego retry. Przy INT_MAX dodanie życia jest nasycane zamiast przepełnienia (PORT).

Ekran śmierci pokazuje pozostały zapas; PONÓW dostępne tylko przy dodatnim liczniku. Śmierć i wynik są automatycznie zapisywane raz, żeby restart aplikacji nie przywrócił ukończonej próby. Pozycja martwego bohatera jest przy zapisie ograniczana do mapy (PORT; punkt nie służy do dalszej gry). Kontrolowane obrazy obu ekranów z Huawei obejrzano: tekst i przyciski mieszczą się w panelu. Obrazy są lokalne/ignorowane, bez dołączania zasobów doGit.

## Zapisv26

Po polu zatrzymania czasu dopisano int32 długości0 albo33 i dane RetryState:bieżące życia int32,kopia żyć int32,wybór int32,postać bool,4*energia int32,4*umiejętność byte. Walidowane energie0..100, wybór/odblokowanie i liczniki>=-1. V26 pozwala zapisać HP0; wcześniejsze wersje zachowują wymóg żywej postaci. Save/read/restore zachowuje zarówno ekran śmierci, jak i zużyte życia.

V1–25 nie mają kopii wejściowej. Migracja daje3 zapasowe życia i używa odtworzonego bieżącego ekwipunku jako punktu powrotu (PORT: oryginalnych wartości początku mapy nie da się odzyskać). Stare testy układów odejmują nowy ogon; sprawdzono v25 z aktywnym zatrzymaniem czasu i v24 bez niego. Starsze APK nie odczytają v26.

## Weryfikacja

- [Pełny PC PASS880000/55 map](w05a-lives-desktop.txt), wraz z RetryTest i pięcioma zwycięstwami bossów.
- [RetryTest](w05a-lives-retry.txt):początkowe3, brak retry żywego bohatera, przeniesienie między mapami, odtwarzanie ekwipunku/wyniku, utrwalona śmierć/zużycie życia, kolejne powroty do0 i trwały koniec gry, realny przedmiot51, granica kopii0 i uszkodzona energia.
- [Dodatkowy test migracji zatrzymania czasu](w05a-lives-freeze-migration.txt), po pełnej bramce: jawne v25/v24 i v26; RetryTest ponowiono.
- [Huawei303 PASS](huawei-037-w05a-lives-device-tests.txt), bez FAIL/Exception. Sprawdzono trwałą śmierć, odtwarzanie ekwipunku/punktów, kolejne życia, koniec gry, rzeczywisty przedmiot51 mapy3 i obrazy obu ekranów. Opcjonalnego odczytu pliku dwarves.sav nie ponawiano: testowa kopia była usunięta po poprzednim etapie.
- Pierwszy przebieg Huawei zatrzymał starszy test orba56:wybierał maga PO inicjalizacji ekwipunku wojownika i oczekiwał poziomu1 zamiast2. Poprawiono przygotowanie:wybór maga PRZED load. [Wynik przed korektą testu](w05a-lives-device-fixture-before.txt). Kolejne pełne przebiegi zielone; nie zmieniono oczekiwanego działania orba.
- [ReachReport42/55](w05a-lives-reach.txt), model przybliżony.
- APK zachowany/zainstalowany:`dist/Brave-Open-Dwarves-0.37-w05a-lives.apk`, manifest0.37.0/zapisv26. SHA256:`D14B1DA4B8C1CD5571AE2FA22FAC18EE598DB908EE109A67590DC92C8108D919`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest,dex,trzy wpisy podpisu, bez zasobów gry i oryginalnych zapisów. Starsze APK zachowano.

## Nadal otwarte

Nie przeniesiono całych51B natywnej struktury:nieobsługiwane wyposażenie/pola pozostają osobnymi zadaniami. Automatyczna premia życia za wynik i znaczenie progu+8=50000 wymagają W-05b. Natywna animacja/opóźnienie śmierci i oryginalny HUD nie są odtworzone; PONÓW pozostaje ręcznym przyciskiem portu. W-05 nadal obejmuje brakujące52–54. Odtworzenie z hasła/UI i przedmiot34 pozostają do podłączenia; ta zmiana usuwa główną zależność modelu retry, ale nie kończy całego systemu zapisów ani kampanii.
