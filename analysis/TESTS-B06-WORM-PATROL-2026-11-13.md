# B-06: patrol robaka, brak grawitacji i emisja pocisku

EXE40986b..409899: sonda boku(step3), podłoża+32, następnie ruch3px;4098f8 odwraca kierunek po blokadzie bez zwłoki. Lewa gałąź409919..409947 analogicznie. Atak jest rozpatrywany dopiero po ruchu; globalTick>deadline w40989f..4098a7 (ścisła granica). Aktualizacja4/6/0/9 nie ma stanu pionowego spadania.

Port korzysta z bossWall/bossFooting i bieżącego W/H ANM; nie unika luk po przybliżonym froncie160px, nie stosuje grawitacji ani cooldownu odbicia. Atak wymaga udanego kroku i przekroczenia przerwy, więc obrót ku bohaterowi bez ruchu nie rozpoczyna castu.

EXE409a35..409a87: szerokość bieżącej klatki/2 ze znakiem kierunku, offset pionowy-15. Konstruktor402a77..402a9e dodaje offsety do środka/stóp aktora. Usunięto stałe85 i skorygowano o1px pionową kotwicę robaka: przy stopach255 pocisk zaczyna na240. Typ25 przesuwa się potem10px na krok.

- Końcowy pełny PC PASS880000 kroków/55 map: [log](b06-worm-patrol-desktop.txt). Nowe testy: brak podłoża przez20 kroków bez dryfu/spadania, brak ataku po zablokowaniu i obrocie, szeroka174/ciasna138 klatka przy tej samej ścianie, oba kierunki emisji (połówki84/83) i pion240. Po doprecyzowaniu pionu ponowiono cały zestaw.
- Huawei247 PASS bez FAIL/Exception: cztery nowe asercje blokady/ataku, wąskiej klatki, braku grawitacji i x414/y240 po ruchu pocisku. [Log](huawei-037-b06-worm-patrol-device-tests.txt). Finalny runner ponowiono po korekcie pionu. Bez nowej ręcznej walki/oceny obrazów.
- Fuzz po zmianie nie odnotował typu25 w losowych przebiegach. Emisję25 potwierdzają oddzielne wymuszone BossTest i test urządzenia; zielony fuzz nie jest dowodem wszystkich ataków ani kampanii.
- ReachReport42/55: [log](b06-worm-patrol-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-b06-worm-patrol.apk, manifest0.37.0/zapisv24. SHA256 `1B0C90B3E39876176061056A5C6F1B195457BE17FD784B883D931FF23A35EF58`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, brak oryginalnych zasobów. Poprzednie APK zachowano.

B-06 wykonane w opisanym zakresie. B-10 nadal częściowe: osobne regresje granic trafień, pełny audyt zegarów/stanów, efekty/audio i ręczne porównanie. Pozostałe bossy wymagają audytu analogicznej pionowej kotwicy emisji (B-07); nie uznano ich za poprawione tym zadaniem.
