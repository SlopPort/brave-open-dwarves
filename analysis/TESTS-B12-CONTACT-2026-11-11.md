# B-12 / A-14a: wymiary kontaktu

EXE `0x416b93..0x416c00` wywołuje wymiary przeciwnika z argumentem0. Minotaur zwraca szerokość106 (`0x40874b..0x408763`) oraz wysokość bieżącego ANM (`0x4087a0`). Dispatch `0x414fa0`/`0x414ff0` przekazuje argument. Port rozróżnia teraz wymiary kontaktu od sond ruchu. GameSession przekazuje postać, aby margines W/4 wynosił17 dla maga i20 dla wojownika.

- PC: pełny test-all PASS, 880000 kroków/55 map. Testy wysokości klatek129/117 dla tej samej pozycji, stałej szerokości106 mimo klatki90 oraz marginesów obu bohaterów. [Wynik](b12-contact-desktop.txt).
- ReachReport42/55. [Wynik](b12-contact-reach.txt).
- Huawei121 PASS /0 FAIL, w tym cztery nowe asercje szerokości, wysokości i rzeczywistego kontaktu obu bohaterów. [Wynik](huawei-037-b12-contact-device-tests.txt). Brak ręcznej walki/porównania.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b12-contact.apk`, manifest0.37.0. SHA256 `2201BEE6233B2D102FDA595C79697666CD40B444D81305B89569F1B7CED02405`; podpisy v1/v2/v3. ZIP tylko manifest/dex/podpisy, bez oryginalnych danych. Format zapisu v15 bez zmian.

Nadal otwarte: obszary trafienia pocisków, kontakt z aktywną osłoną, kolizje kabin wind, lokalne+0x32, fazy i kierunek na wejściu w stan ataku. B-12 nadal częściowe.
