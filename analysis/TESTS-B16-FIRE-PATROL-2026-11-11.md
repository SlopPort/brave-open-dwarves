# B-16: patrol ognistego bossa i szerokość bocznych sond

EXE4076c5..407707 /407754..407796: podparcie, sonda boku o kroku3, udany ruch3px i helper ataku; blokada od razu zmienia kierunek, bez zwłoki.407707..40772a /407796..4077b9: dopiero potem podłoże±32 i random(999)<10 ustawiają kierunek przeciwny do kierunku gałęzi. Port usuwa automatyczny zwrot przed każdą luką i cooldown po odbiciu; zachowuje kolejność krok/helper/losowanie.

Korekta wspólnej bocznej sondy:4159ac..4159b1 pobiera width(mode0),4159c6..4159d5 liczy3/8W+step. Ognisty4074ac i minotaur408710 zwracają106 w tym trybie; wcześniejsze użycie szerokości klatki było błędne. bossWall używa teraz contactWidth (106 dla10/11, bieżąca klatka dla8), wysokość nadal z klatki. Ognisty ma żywe klatki80x80; jego kontakt także poprawiono na106. Sekwencja Dead jest2x2 i nie została jeszcze podłączona do dynamicznej geometrii.

- Pełny PC PASS880000 kroków/55 map: [log](b16-fire-patrol-desktop.txt). Testy dwóch decyzji krawędzi, zejścia w spadanie, ścian po obu stronach bez zwłoki i kontaktu106.
- Po dodaniu regresji minotaura z klatką90px uruchomiono cały BossTest: PASS. Silnik od pełnego zestawu bez zmian. Test wykrywa użycie90 zamiast106 w bocznej sondzie. [Log](b16-fire-patrol-extra.txt).
- Huawei186 PASS bez FAIL/Exception: trzy nowe asercje zwrotu, kolejnej ściany i kontaktu106. [Log](huawei-037-b16-fire-patrol-device-tests.txt). Syntetyczne sceny, nie ręczna walka.
- ReachReport42/55: [log](b16-fire-patrol-reach.txt).
- APK zachowany/zainstalowany: dist/Brave-Open-Dwarves-0.37-b16-fire-patrol.apk, manifest0.37.0/zapisv20. SHA256 `A1682B35CF9F44935C8B2972505697D8019C7AE3CCDCC67EBD7735621EB7BAD2`. Podpisy v1/v2/v3 poprawne; ZIP tylko manifest/dex/trzy podpisy, brak oryginalnych zasobów. Poprzednie APK zachowano.

B-16 nadal częściowe: wybrana ANM/czas, śmierć2x2 i geometria jej granic, pełne trafienia pociskami, efekty/audio i porównanie wizualne. RNG portu nie odtwarza sekwencji oryginału. Opisy wcześniejszych raportów o zmiennej szerokości bocznej sondy minotaura są zastąpione powyższą korektą.
