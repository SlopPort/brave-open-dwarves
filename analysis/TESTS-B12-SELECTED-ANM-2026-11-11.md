# B-12 / U-11: niezależna wybrana animacja

Minotaur zachowuje wybraną sekwencję po zmianie stanu w tym samym kroku. EXE: helper wejścia9 nie wybiera Kick/kierunku (`0x408ea6..0x408ec9`); stan9 robi to dopiero przy swojej aktualizacji (`0x408a85..0x408ada`). Wejście w spadanie/lądowanie i zakończenie ataku mają analogiczną kolejność. Dead wybierane w aktualizacji stanu4, nie przy trafieniu.

- Pełny PC test-all PASS, 880000 kroków/55 map. [Wynik](b12-selected-anm-desktop.txt).
- Dodatkowe pełne BossTest i RunStateTest PASS po dodaniu asercji: granice wejścia/wyjścia ataku, zwrot ku bohaterowi, start/reset zegara, wejście w spadanie/lądowanie, zapis na granicy, migracja v17 i walidacja ID. [Granice](b12-selected-anm-boundaries.txt), [migracje](b12-selected-anm-migrations.txt). Kod silnika po pełnym test-all bez zmian.
- ReachReport42/55. [Wynik](b12-selected-anm-reach.txt).
- Huawei140 PASS /0 FAIL, cztery nowe sprawdzenia zachowanego Walk/kierunku na wejściu9, zapisu tej pary, wyboru Kick w następnym kroku i utrzymania Kick przy zakończeniu. [Wynik](huawei-037-b12-selected-anm-device-tests.txt).
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b12-selected-anm.apk`, manifest0.37.0. SHA256 `20E2B03F60BA9A2436E9F7863D4F1E7B1598A8D1BEB8F8EF33D76B9E13B44A56`; podpisy v1/v2/v3. Tylko manifest/dex/podpisy bez oryginalnych danych.

Zapis v18 dopisuje bajt wybranej sekwencji dla każdego aktora (pozostałe typy0). Starsze1..17 używają rekonstrukcji ze stanu, która nie odtworzy dokładnie niezanotowanej klatki przejścia. Stary APK nie odczyta v18. Nadal otwarte: kolejność wygasania specjalnego zegara względem wyboru Walk, pełna końcówka non-loop, lokalne+0x32 i porównanie wizualne; B-12/U-11 pozostają częściowe.
