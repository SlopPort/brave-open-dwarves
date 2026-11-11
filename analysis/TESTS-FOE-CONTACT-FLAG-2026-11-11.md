# C-33: flaga aktywnego kontaktu przeciwników

EXE416ac0 wymaga bitu2+0x4c. Stan6 kasuje bit, nawet gdy licznik w tym kroku dojdzie do0; dopiero kolejna aktywna aktualizacja go ustawia (pająk40918a..409222, minotaur4088d2..408921). Port zachowuje teraz contactActive oddzielnie od hiddenTime.

- Pełny PC test-all PASS, 880000 kroków/55 map. BossTest sprawdza końcową granicę nieaktywności i ponowne włączenie kontaktu dla typów2/3/4/5/6/8/9/10. [Wynik](foe-contact-flag-desktop.txt).
- Po dodaniu testów pliku ponowiono cały RunStateTest: PASS. Zapis v20 zachowuje false przy hiddenTime0; fixture v19 wyprowadza brakującą flagę ze stanu; wartość2 odrzucona. [Wynik](foe-contact-flag-migrations.txt). Kod silnika po pełnym test-all bez zmian.
- ReachReport42/55. [Wynik](foe-contact-flag-reach.txt).
- Huawei169 PASS /0 FAIL: cztery nowe sprawdzenia pająka — ostatni nieaktywny krok, zapis flagi, pominięcie kontaktu przed aktualizacją aktora i kontakt po reaktywacji. [Wynik](huawei-037-foe-contact-flag-device-tests.txt). Zestaw zawiera również trzy zapisy kontrolowanych klatek renderera, bez nowej ręcznej walki.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-foe-contact-flag.apk`, manifest0.37.0. SHA256 `7AA0879F9769E3FE23DF003A077558693775268DFA0EF9F85E86E0FCB7228133`; podpisy v1/v2/v3. ZIP tylko manifest/dex/podpisy bez oryginalnych danych.

Zapis v20 dodaje bajt na aktora. Starsze1..19 rekonstruują flagę z HP/hiddenTime, więc nie odzyskają dokładnie niezanotowanej granicy. Stary APK nie otworzy v20. Początkowa flaga nowych aktorów pozostaje dotychczasowym domyślnym true; pełna inicjalizacja slotów i kolejność innych etapów nadal wymagają porównania.
