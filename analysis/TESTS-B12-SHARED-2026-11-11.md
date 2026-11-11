# B-12: wspólne zegary minotaurów

Oryginalne globalne pola `0x4a624c` i `0x49e3e0` dotyczą tylko minotaurów. Port współdzieli je między aktorami typu10 w obrębie mapy, odlicza w kolejności ich aktualizacji i rozprowadza zmiany teleportu.

- PC: pełny test-all PASS, 880000 kroków/55 map. Nowe testy dwóch aktorów, wspólnego wygaśnięcia ataku/specjalnego zegara, resetu teleportem i działania mimo śmierci pierwszego. [Wynik](b12-shared-desktop.txt).
- Po dodaniu testów plików ponowiono kompilację i cały BossTest: PASS. Sprawdzono zapis v15 na dysku oraz normalizację starszych, różnych zegarów per aktor do pierwszego minotaura. [Wynik](b12-shared-checkpoint.txt). Kod silnika po pełnym test-all nie zmieniał się.
- ReachReport42/55. [Wynik](b12-shared-reach.txt).
- Huawei117 PASS /0 FAIL na nowym APK. Istniejący zestaw regresji/zapisu jednej instancji; współdzielenie kilku aktorów testowane na PC, bez ręcznej walki. [Wynik](huawei-037-b12-shared-device-tests.txt).
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b12-shared.apk`, manifest0.37.0. SHA256 `69432881D4D7D1AD73F0A3642C5C66390A616A88C19E75322B46C31BA9824EA2`; podpisy v1/v2/v3. Tylko manifest/dex/podpisy, bez oryginalnych zasobów.

Format pozostaje v15: kanoniczna para w istniejących polach pierwszego minotaura, pozostałe pola to kopie. Nie zmienia stanów animacji ani pending poszczególnych aktorów. Wybór pierwszej pary przy starszych niestandardowych zapisach jest decyzją migracyjną portu.

B-12 nadal otwarte: kolizje kabin wind, lokalne+0x32, dynamiczne obrażenia/kontakt, dokładna faza i kierunek na wejściu ataku oraz porównanie oryginału.
