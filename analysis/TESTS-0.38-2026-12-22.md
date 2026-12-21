# Bramka 0.38 (P-09), 2026-12-22

Zmiany od 0.37: W-04c (start z oryginalnego hasła), F-02..F-04 (bohater jako środek x i stopy y, zapis v28), F-24 (stan aktora z EXE), P-07 (powrót martwych przeciwników ze starych zapisów), P-08 (przeciwnicy na stopach z EXE i reguła podłoża `0x415ce0` — chodzący przeciwnicy na prawdziwych mapach wcześniej stali w miejscu).

- PC: `test-all.ps1` ALL DESKTOP TESTS PASSED, fuzz 880000 kroków, pocisk typu 3 znów widziany.
- Huawei (`$DEVICE`, VNS-L21, LineageOS): wszystkie linie PASS (307 różnych), brak FAIL; `huawei-038-device-tests.txt` (lokalny).
- Redmi Note 8 (`$DEVICE`): nieuruchomione — brak zaimportowanego Gnomes.dat w aplikacji, pierwszy warunek „original archive remains imported” nie spełniony. Plik skopiowany do Download; import przyciskiem WYBIERZ GNOMES.DAT jest [RĘCZNIE].
- Nie sprawdzono ręcznie grywalności po zmianie chodzenia przeciwników.
