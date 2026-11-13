# B-07: pionowa kotwica emisji bossów

Konstruktor402a8c..402a9e dodaje argument pionowy do pola stóp aktora+14. Oryginalne wywołania: pająk409482/409491 ma-15, minotaur408b92/408ba1 ma-15, ognisty4078e5/4078ec ma-25, licz czaszki408200/40820f ma-15 i pociski40823f/408246 mają-25. Port używał y+height-offset zamiast feet=y+height-1, co dawało1px za nisko. Robak został poprawiony osobno wB-06.

Poprawiono pajęczynę, minotaura, ogniste pociski oraz obie odpowiednie ścieżki licza. Sople licza od górnej krawędzi widoku bez zmian.

- Nowy BossTest wykrywał błąd przed poprawką: [oczekiwana porażka](b07-emission-anchor-before.txt).
- Po zmianie pełny PC PASS880000 kroków/55 map: [log](b07-emission-anchor-desktop.txt). Pięć scen: pająk, minotaur, ognisty, licz/czaszki, licz/pociski. Test odejmuje ruch pionowy wykonany po emisji i wymaga origin240 lub230 przy stopach255; także liczy pociski. Dotychczasowy test sopli odviewportY również przeszedł.
- Huawei252 PASS bez FAIL/Exception: pięć nowych scen, oryginalne ANM związane z aktorami, wymuszony moment strzału i weryfikacja wszystkich pocisków wzorca. [Log](huawei-037-b07-emission-anchor-device-tests.txt). Bez nowej ręcznej walki lub oceny obrazów.
- ReachReport42/55: [log](b07-emission-anchor-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-b07-emission-anchor.apk, manifest0.37.0/zapisv24. SHA256 `FB8ED455B7E50D88E1FD937AC588FAABE9B888940B81525631C91EA6867475EE`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, brak oryginalnych zasobów. Starsze APK zachowano.

B-07 zamknięto w zakresie tych punktów emisji. Pełna kolejność pocisków, efekty/audio i ręczne porównanie bossów pozostają otwarte; wersja0.38 nieukończona. Bieżący losowy fuzz nie potwierdza wszystkich typów — momenty emisji sprawdzają dedykowane sceny.
