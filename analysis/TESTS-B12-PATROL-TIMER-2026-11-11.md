# B-12: odliczanie ataku po udanym kroku patrolu

EXE: `0x40896c..0x40899d`, `0x4089fb..0x408a2c`, `0x408e8e..0x408ea4`. Wywołanie licznika następuje po kroku przy podparciu i wolnej sondzie bocznej. Ściana lub brak podparcia pomijają licznik. Zero pozostaje nieaktywne; dodatni licznik wyzwala atak przy wygaśnięciu.

Nowe testy PC: ściana zatrzymuje licznik, powietrze nie uruchamia ataku, udany krok odlicza, wygaśnięcie uruchamia atak, zero nie uruchamia. Skorygowano fixture starszego testu salwy z0 na dodatni czas wygasający w kroku; wyjaśnienie w FORMAT.md.

Huawei: 111 PASS / 0 FAIL, w tym nowe sprawdzenie zatrzymania licznika w powietrzu na mapie20. [Wynik](huawei-037-b12-patrol-timer-device-tests.txt). To testy automatyczne, bez ręcznej walki.

APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b12-patrol-timer.apk`; manifest0.37.0. SHA256 `891A9D146895E1312F43AF16096918A9A49891F89DB93F0DDF6FDAB7AEF1ABCE`; podpisy v1/v2/v3. ZIP zawiera manifest, classes.dex i trzy wpisy podpisu, bez oryginalnych zasobów.

Nadal nieukończone: dokładne sondy ANM, ruch/spadanie, wspólny globalny licznik zamiast per Foe, lokalne+0x32, wizualne porównanie i efekty. B-12 pozostaje częściowe.

Pełny PC: test-all.ps1 PASS, 880000 kroków /55 map ([wynik](b12-patrol-timer-desktop.txt)). ReachReport42/55 bez zmiany ([wynik](b12-patrol-timer-reach.txt)).
