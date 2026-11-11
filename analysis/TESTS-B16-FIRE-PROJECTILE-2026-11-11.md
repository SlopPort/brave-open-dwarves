# B-16: dokładne granice trafień ognistego bossa

EXE4168cd..41693a: width/height(mode0), środek pionowy feet-H/2, ostre porównanie odległości z sumą połówek prostokątów. Ognisty4074ac zwraca W106, wysokość bieżącej ANM. Dodano typ11 do wcześniej odtworzonej geometrii8/10 zamiast przybliżenia80px i małych marginesów pocisków. Martwy aktor nadal pomijany zgodnie z filtrem stanu4 z416830.

- Pełny PC PASS880000 kroków/55 map: [log](b16-fire-projectile-desktop.txt). Nowe testy: type1 szerokość65/height34, offset84 trafia/85 nie; pionowy środek215 dla stóp255 iH80, offset56 trafia/57 nie. Każdy sprawdza także pochłonięcie pocisku. Martwy boss nie pochłania ani nie nalicza kolejnego pokonania. Odporny żywy boss pochłania nieprzebijający typ5 przy pełnych wymiarach mimo braku utraty HP.
- Huawei197 PASS bez FAIL/Exception: cztery granice osi i pomijanie martwego aktora. [Log](huawei-037-b16-fire-projectile-device-tests.txt). Sceny syntetyczne; nie jest to ręczne pokonanie bossa.
- ReachReport42/55: [log](b16-fire-projectile-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-b16-fire-projectile.apk, manifest0.37.0/zapisv21. SHA256 `14280CB9435D4A40F11800C411CB6463E856050C1A9E95CC28567C4B1EEE602A`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, bez oryginalnych zasobów. Poprzednie APK zachowane.

B-16 nadal częściowe: efekty/cząsteczki/audio, pełny audyt stanów i ręczne porównanie z oryginałem. Pozostałe nieobjęte wcześniej typy przeciwników nadal mają przybliżone prostokąty trafień. Nie zmieniono kolejności całego systemu pocisków ani formatu zapisu.
