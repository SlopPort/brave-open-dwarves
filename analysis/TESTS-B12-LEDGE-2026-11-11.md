# B-12: decyzje patrolu przy krawędzi i ścianie

EXE `0x40898b..0x4089d8`, `0x408a1a..0x408a67`: krok3px i pomocnik ataku albo natychmiastowy zwrot ścianą; potem sonda podłoża±32 i warunkowy zwrot przy random(999)<10. Port usuwa automatyczne unikanie urwiska i zwłokę zwrotu minotaura.

- PC: pełny test-all PASS, 880000 kroków/55 map. Nowe testy obu wyników losowania, kroku przed losowaniem, zejścia z urwiska/spadania oraz kolejnych zwrotów ścianą bez cooldown. [Wynik](b12-ledge-desktop.txt).
- ReachReport42/55 bez zmiany. [Wynik](b12-ledge-reach.txt).
- Huawei117 PASS /0 FAIL. To istniejący zestaw regresji na nowym APK; nowe przypadki decyzji krawędzi są testowane na PC, bez ręcznej walki. [Wynik](huawei-037-b12-ledge-device-tests.txt).
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b12-ledge.apk`, manifest0.37.0. SHA256 `2B935B706986074D38C949CE879B37542DC9813E152701246F43CEFA134AB4AF`; podpisy v1/v2/v3; ZIP tylko manifest/dex/podpisy, bez oryginalnych zasobów.

B-12 nadal częściowe: blokady wind, wspólne timery, lokalne+0x32, dynamiczne obrażenia i dokładna faza/kierunek przy wejściu w atak wymagają dalszej pracy. Generator RNG portu nie odtwarza bitowo oryginału.
