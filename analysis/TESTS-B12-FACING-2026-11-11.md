# B-12: kierunek minotaura w stanie ataku

EXE: `0x408a85..0x408aae` ustawia kierunek ku aktualnemu bohaterowi co krok stanu 9; przy równych środkach wybiera lewo. `0x408b49..0x408b62` wybiera stronę salwy.

- Dodano cztery asercje PC: obrót w lewo, powrót w prawo podczas tego samego ataku, równe środki oraz strona salwy.
- `test-all.ps1`: PASS, 880 000 kroków / 55 map. Wynik: [b12-facing-desktop.txt](b12-facing-desktop.txt).
- ReachReport: 42/55 bez zmiany. Wynik: [b12-facing-reach.txt](b12-facing-reach.txt).
- Huawei: 107 PASS, bez FAIL, po instalacji poprawionego APK. Wynik: [huawei-037-b12-facing-device-tests.txt](huawei-037-b12-facing-device-tests.txt). Nowe asercje kierunku są w BossTest na PC; runner telefonu pozostaje testem regresji, bez ręcznej walki.
- Zachowany APK: `dist/Brave-Open-Dwarves-0.37-b12-facing.apk`, SHA256 `47AA68BD7F6D4B7900F2CDAB7FE9C707D3CCD11DDBBFB722B0C75E9447ECA398`, podpisy v1/v2/v3. Manifest nadal 0.37.0.

Nadal otwarte: sondy ANM, ruch/spadanie, globalny licznik ataku kontra lokalny czas następnego działania (patrz FORMAT.md), efekty i ręczne porównanie. B-12 pozostaje częściowe.
