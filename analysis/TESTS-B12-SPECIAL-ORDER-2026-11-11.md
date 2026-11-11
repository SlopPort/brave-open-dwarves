# B-12: kolejność specjalnego zegara

EXE `0x408908..0x40894d`: specjalny zegar odlicza w stanie0 przed wyborem Walk i sondą podparcia. Wygaśnięcie przechodzi do12 i pomija dalszą gałąź. Stan spadania3 nie odlicza tego zegara.

- PC: pełny test-all PASS, 880000 kroków/55 map. Nowe asercje wygaśnięcia przed wejściem w spadanie, zachowania sekwencji/zegara, zachowania klatki w stanie teleportu oraz zamrożenia zegara w faktycznym stanie3. [Wynik](b12-special-order-desktop.txt).
- ReachReport42/55. [Wynik](b12-special-order-reach.txt).
- Huawei142 PASS /0 FAIL, w tym pierwszeństwo specjalnego wygaśnięcia i zapis jego zamrożonej animacji. [Wynik](huawei-037-b12-special-order-device-tests.txt). Brak ręcznego porównania.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b12-special-order.apk`, manifest0.37.0. SHA256 `16C83FACC40FD33CB6BA666BFE8E6CDB65E9F9756EA7C6B1A963E1E50593BF1C`; podpisy v1/v2/v3. ZIP tylko manifest/dex/podpisy, bez oryginalnych danych. Format zapisu nadal v18.

B-12 nadal częściowe: kolejność kontaktu względem pętli aktorów, lokalne+0x32, pełna końcówka strumieni ANM i ręczna walka/porównanie. Ewentualna jazda na windzie niepotwierdzona, bez dopisywania zachowania.
