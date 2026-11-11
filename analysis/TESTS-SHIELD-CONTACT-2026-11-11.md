# C-31: kontakt aktywnej osłony

EXE `0x416c06..0x416d02`, `0x4167d0`: osłona chroni zdrowie i trafia przeciwnika typem5 (mag) lub1 (wojownik). Obrażenia5 dla zwykłych, tick%2 dla bossów8..12. Użyto istniejących handlerów odporności i śmierci.

- Pełny PC test-all PASS, 880000 kroków/55 map. Testy ochrony zdrowia, obrażeń5, naprzemiennych0/1, odporności ognistego bossa i przerwania aktualizacji zabitego aktora. [Wynik](shield-contact-desktop.txt).
- Zapis v16: faza modulo4 w dodatkowym float; sprawdzono round trip, NaN i granicę4. Starsze1..15 odczytywane z fazą0. Po dodaniu osobnej asercji v14 ponowiono cały RunStateTest: PASS; fixture v15/v14 i wcześniejsze migracje. [Wynik](shield-contact-migrations.txt). Kod silnika nie zmienił się po pełnym test-all.
- ReachReport42/55. [Wynik](shield-contact-reach.txt).
- Huawei128 PASS /0 FAIL; cztery nowe sprawdzenia ochrony/zabicia, nieparzystych obrażeń bossa, zapisu fazy i zerowych obrażeń w następnym parzystym kroku. [Wynik](huawei-037-shield-contact-device-tests.txt). Bez ręcznej walki.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-shield-contact.apk`, manifest0.37.0. SHA256 `32CA8A675F36C90AA4150CFFF56C560A8CDCFDA8EFA27C15ACB2DB64CE4DF894`; podpisy v1/v2/v3. ZIP tylko manifest/dex/podpisy, bez danych oryginału.

Ograniczenia: lokalna faza zegara na mapę zamiast absolutnego globalTick EXE, brak dźwięku kontaktu i punktów za zabicie. Starszy APK obsługujący najwyżejv15 nie otworzy nowego zapisu16; nowy czyta starsze formaty. B-12 nadal częściowe (windy, lokalne+0x32, fazy animacji).
