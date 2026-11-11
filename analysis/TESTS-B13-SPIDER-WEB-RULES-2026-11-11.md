# B-13: warunki ponownego strzału pająka — częściowo

EXE `0x409244..0x4092e0`, `0x40930f..0x4093ab`: atak sprawdzany tylko po udanym kroku4px, bohater niezwiązany, czas ściśle po terminie, trzy punkty wysokości i odległość[32,384). Brak odrębnego LOS. Koniec stanu9 ustawia termin+10 (`0x40941c..0x40942d`).

- PC: pełny test-all PASS, 880000 kroków/55 map. Nowe testy zablokowanego kroku, dalekiej ściany bez LOS, błędnej wysokości, webbed, dziesiątego i jedenastego kroku przerwy. [Wynik](b13-spider-web-rules-desktop.txt).
- Po doprecyzowaniu fixture zablokowanego kroku ponowiono cały BossTest: PASS. [Wynik](b13-spider-web-rules-boundaries.txt). Kod silnika po pełnym test-all bez zmian.
- ReachReport42/55. [Wynik](b13-spider-web-rules-reach.txt).
- Huawei154 PASS /0 FAIL, pięć nowych sprawdzeń na kontrolowanym otoczeniu mapy30: daleka ściana, związany bohater, ścisły termin10/11 i zablokowany patrol. [Wynik](huawei-037-b13-spider-web-rules-device-tests.txt). Bez ręcznej walki.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b13-spider-web-rules.apk`, manifest0.37.0. SHA256 `08DC5C68755FFDE8EE1A2144AD618A85B0C967108F0E34A9377962643273242E`; podpisy v1/v2/v3; ZIP tylko manifest/dex/podpisy bez oryginalnych danych. Zapis nadal v18.

B-13 nadal częściowe: dokładne sondy ruchu i brak grawitacji według EXE, geometria ANM i fazy animacji, dźwięk/efekty oraz porównanie wizualne.
