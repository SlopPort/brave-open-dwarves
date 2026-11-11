# B-13: właściwa sekwencja ataku i kontrola renderera

Oględziny kontrolowanych klatek Huawei ujawniły błędne użycie ShotRight/Left. EXE stan9 (`0x4093de..0x4093ff`) wskazuje literały `0x48e8f8`=AttackRight, `0x48e904`=AttackLeft. Poprawiono mapowanie kodów3/4, geometrię i testy. Wcześniejszy raport ANM jest historyczny i opierał się na błędnej nazwie sekwencji.

- PC: pełny test-all PASS, 880000 kroków/55 map. Prawa klatka180x117; granica pocisku121/122. [Wynik](b13-spider-attack-pose-desktop.txt).
- Po dodaniu osobnej asercji AttackLeft180x121/attack_left ponowiono cały BossTest: PASS. [Wynik](b13-spider-attack-pose-left.txt). Kod silnika po pełnym test-all bez zmian.
- ReachReport42/55. [Wynik](b13-spider-attack-pose-reach.txt).
- Huawei165 PASS /0 FAIL, w tym trzy zapisane kontrolowane klatki renderera. [Wynik](huawei-037-b13-spider-attack-pose-device-tests.txt). Wcześniejszy przebieg przed poprawką miał również165 PASS ([historyczny wynik](huawei-037-spider-render-device-tests.txt)); sam zielony zestaw nie dowodził właściwej sekwencji.
- Obejrzano lokalne PNG: chód, poprzednia poza strzału, śmierć i poprawiona poza AttackRight. Przezroczystość, kotwica stóp i czytelność HUD widoczne; poprawiona prawa poza jest zwrócona w prawo. Renderowane przez realny View/Canvas przy dt0, z kontrolowaną kamerą/pozycją bohatera. To nie ręczna walka ani porównanie filmu z oryginałem.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b13-spider-attack-pose.apk`, manifest0.37.0; SHA256 `A7F398894A4192266E77EC0B1555AE68A4FAB01A46FCC453B7DBAEEFC6034E23`. Podpisy v1/v2/v3. ZIP tylko manifest/dex/podpisy, bez oryginalnych danych. Zapis nadal v19.

PNG w analysis są ignorowane przez Git i nie dystrybuowane. Nadal otwarte: efekty/dźwięki, dokładne flagi aktywności na granicach, porównanie w ruchu i ręczna walka; B-13/B-14 nie zamknięte.
