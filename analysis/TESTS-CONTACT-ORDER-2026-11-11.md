# C-32: kontakt przed zwykłym ruchem

EXE `0x40a3e3` / `0x40c201` sprawdza kontakt w aktualizacji bohatera przed logiką ruchu; ochrona odliczana później (`0x40a3e8..0x40a401`). Port rozdziela beginHeroStep i updateWorld. Trafienie może uruchomić odrzut w tym samym kroku.

- Pełny PC test-all PASS, 880000 kroków/55 map. SessionTest sprawdza wejście w zasięg bez trafienia w pierwszym kroku i trafienie/odrzut w następnym. [Wynik](contact-order-desktop.txt).
- Po dodaniu testu granicznego ochrony ponowiono cały CombatTest: PASS. Zaktualizowano stare oczekiwanie czasu ochrony do170/75-dt zgodnie z EXE. [Wynik](contact-order-boundaries.txt). Kod silnika po pełnym test-all bez zmian.
- ReachReport42/55. [Wynik](contact-order-reach.txt).
- Huawei144 PASS /0 FAIL. Dwa nowe sprawdzenia sesji: pierwszy krok x100->103 bez obrażeń, drugi kontakt i odrzut do98 z licznikiem19. Fixture w pamięci mapy, bez ręcznej walki. [Wynik](huawei-037-contact-order-device-tests.txt).
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-contact-order.apk`, manifest0.37.0; SHA256 `E410CFD4B3555816C2D6D9449F08BDA5459A9E810E5E1D9AD2A673F4A6BCC730`. Podpisy v1/v2/v3; ZIP tylko manifest/dex/podpisy bez oryginalnych danych. Zapis nadal v18.

Dodatkowa analiza U-11 potwierdziła ostatnią klatkę non-loop: bufor jest zerowany w401ed1..401efd, kod0 jest nieruchomym no-op w401fc0. Osobny AnimationTest PASS ([wynik](anm-zero-tail.txt)); zachowanie silnika nie wymagało zmiany.

Nadal otwarte: pełna kolejność pocisków/środowiska i slotów, lokalne+0x32 minotaura, pozostałe animacje i ręczne porównanie kampanii. Nie jest to ukończenie0.38 ani portu.
