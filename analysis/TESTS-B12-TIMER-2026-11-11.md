# B-12: kolejność licznika ataku minotaura

Odtworzono planowanie kolejnej przerwy przy rozpoczęciu ataku (`0x408e8e..0x408ece`) i zamrożenie jej podczas stanu9. Koniec animacji aktualizuje inne pole (`0x408af3..0x408b0a`); nie losuje globalnej przerwy od nowa.

- PC: pełny test-all PASS, 880000 kroków / 55 map; nowe asercje momentu losowania, zamrożenia i końca castu. [Wynik](b12-timer-desktop.txt).
- ReachReport: 42/55. [Wynik](b12-timer-reach.txt).
- Huawei: 110 PASS / 0 FAIL; trzy nowe sprawdzenia zamrożenia, zapisu/odczytu i końca castu na mapie20. [Wynik](huawei-037-b12-timer-device-tests.txt). Nie jest to ręczna walka.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b12-timer.apk`, manifest0.37.0. SHA256 `C5F24AA3A77FA4FA25E11A2E8A41E19C270D029F28E278FF642B87CF1BBA877E`; podpisy v1/v2/v3 poprawne. Zawartość ZIP: tylko manifest, classes.dex i trzy wpisy podpisu; bez danych oryginału.
- Zapis pozostaje v15: pole attackCooldown już istnieje.

Ograniczenia: nadal licznik per przeciwnik zamiast wspólnego globalnego; krokowanie podczas zablokowanego patrolu, lokalne+0x32, sondy ANM i spadanie wymagają dalszej pracy. B-12 nadal częściowe; brak wydania0.38.
