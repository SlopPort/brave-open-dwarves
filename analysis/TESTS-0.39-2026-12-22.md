# Testy 0.39 (2026-12-22)

- Komputer: `test-all.ps1` przechodzi. Nowy test w `SessionTest`: skok z windy pionowej na mapie 33 (motyw 4) działa, na mapie 21 (motyw 3) nie.
- Huawei VNS-L21: 312 linii PASS, 0 FAIL, brak FATAL EXCEPTION w logcat. Wszystkie linie z 0.38 obecne, doszły 3 rendery W-10a.
- Rendery `blink-theme3-a/b.png` (licznik 0 i 132): kafle 7 i 8 się zmieniają. `blink-theme1.png`: latarnie.
- Redmi Note 8: pominięte na tej bramce (użytkownik wskazał Huawei).

## Błąd znaleziony na renderze

`0x41f210` rysuje kafel tła `cell[1]` zawsze, także 0 (ściana jaskini); zero pomija tylko druga warstwa `cell[2]`. Port pomijał 0, więc w jaskiniach były czarne prostokąty. Poprawione w `OriginalGameView`.

Niesprawdzone: miganie obejrzane na dwóch klatkach, nie w ruchu; jednostka licznika nadal nieustalona.
