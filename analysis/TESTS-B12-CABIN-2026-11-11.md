# B-12: blokada boczna kabiny windy

EXE `0x416060`: wymiary aktora z arg0, tylko kabina typu2 przed postacią, pionowo od głowy włącznie do stopy-5 wyłącznie. Odległość pozioma w[0,W/2+32). Minotaur: W106, H aktualnej klatki.

Lift.blocksSide przyjmuje W/H. CombatWorld korzysta z tego samego LiftWorld co GameSession; minoWall sprawdza kabiny po kafelkach. Bez nowego formatu zapisu, nadal v17.

- PC: pełny test-all PASS, 880000 kroków/55 map. Testy granic85px/głowy/stopy-5 i tyłu, wysokiej/niższej klatki, przesunięcia kabiny i odtworzenia jej zapisu. [Wynik](b12-cabin-desktop.txt).
- ReachReport42/55 bez zmiany. [Wynik](b12-cabin-reach.txt).
- Huawei135 PASS /0 FAIL: trzy nowe sprawdzenia wspólnej referencji wind, blokowania wysokiej klatki i przejścia niższej pod tą samą kabiną. Test syntetycznie ustawia kabinę i otoczenie w pamięci mapy; bez ręcznej walki. [Wynik](huawei-037-b12-cabin-device-tests.txt).
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b12-cabin.apk`, manifest0.37.0. SHA256 `3C91300B64594F9D09B225A48D4F52E8C6A7AB1AD90A7852A45AB39BE07578C8`; podpisy v1/v2/v3, ZIP tylko manifest/dex/podpisy, bez danych oryginału.

Nadal otwarte: ewentualna jazda minotaura na windzie wymaga potwierdzenia wywołań EXE, lokalne+0x32, dokładna faza/kierunek wejścia w atak i porównanie wizualne. Nie jest to ukończenie B-12 ani0.38.
