# B-12: obszar trafienia minotaura pociskiem

EXE `0x416830`: filtr stanu4, wymiary przeciwnika z argumentem0, kotwica stóp i ostre porównanie z sumą połówek obu prostokątów (`0x4168cd..0x41693a`). Minotaur: W106, H bieżącego ANM. Stan6 po odrodzeniu nie jest wykluczony.

- PC: pełny test-all PASS, 880000 kroków/55 map. Nowe testy zależnej od klatki wysokości, pełnego rozmiaru pocisku, granicy84/85px oraz trafienia fazy powrotu. [Wynik](b12-projectile-desktop.txt).
- ReachReport42/55. [Wynik](b12-projectile-reach.txt).
- Huawei124 PASS /0 FAIL; trzy nowe sprawdzenia marginalnego trafienia fazy powrotu, ostrej granicy85px i braku pochłaniania pocisku przez martwego minotaura. [Wynik](huawei-037-b12-projectile-device-tests.txt). Bez ręcznej walki.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b12-projectile.apk`, manifest0.37.0. SHA256 `A0FBF33F40EFDFF33020E98B591F1287EEAAC6D3FBDF4907110A294668F95C87`; podpisy v1/v2/v3; ZIP tylko manifest/dex/podpisy, bez danych oryginału. Zapis v15 bez zmian.

Nadal otwarte: weryfikacja geometrii pocisków wobec pozostałych typów, punkty/cząstki trafień, kontakt osłony, kabiny wind, lokalne+0x32 i dokładne fazy animacji. B-12 nadal częściowe.
