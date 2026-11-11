# B-14: cykl śmierci/powrotu pająka — częściowo

EXE `0x409550..0x4095eb`: stan4 na0xaba950=11250000 kroków. `0x4090e8..0x40916d`: DeadSpider, odliczanie, pełne HP i losowy kierunek, stan6 na40 kroków; powrót w miejscu (bez415460). Stan6 bez ruchu/kontaktu.

- Pełny PC test-all PASS, 880000 kroków/55 map. Testy anulowanego strzału, oryginalnego opóźnienia, jednej sekundy po75 krokach, powrotu w miejscu, pełnego zdrowia i40 nieaktywnych kroków. [Wynik](b14-spider-return-desktop.txt).
- Po dodaniu testów pliku ponowiono cały BossTest: PASS; długi licznik/reszta precyzji przechodzą zapis,150001s odrzucone. [Wynik](b14-spider-return-checkpoint.txt).
- ReachReport42/55. [Wynik](b14-spider-return-reach.txt).
- Huawei149 PASS /0 FAIL: mapa30, śmierć, precyzja75 kroków, zapis oraz powrót w miejscu. [Wynik](huawei-037-b14-spider-return-device-tests.txt). Koniec licznika przyspieszony; bez oczekiwania150000s i bez ręcznej walki.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b14-spider-return.apk`, manifest0.37.0. SHA256 `A9091A7FA11DDA75A01C4EC46982808B5C128D2E8049F74ECA8FB36AC714179D`; podpisy v1/v2/v3; ZIP tylko manifest/dex/podpisy bez oryginalnych danych.

Format pozostaje v18. Typ8 używa istniejącego pola flapClock jako reszty mniejszej od ULP długiego licznika. Martwe stare zapisy z timer0 pozostają martwe. B-14 nadal częściowe: faza DeadSpider, cząstki/dźwięk, dokładny ostatni krok flagi kontaktu oraz porównanie wizualne. Nie ogłoszono0.38.
