# U-11 / B-12: czas poleceń animacji

EXE `0x401b0d..0x401b87` kompiluje FRAME i opcjonalną PAUSE osobno. `0x401fc0..0x40208e` wykonuje jedno polecenie na wywołanie, z osobnym ustawieniem licznika pauzy i krokiem LOOP. Wprowadzono sampleNative i podłączono minotaura. Zwykły sample pozostaje dla niezweryfikowanych odbiorców.

- PC: pełny test-all PASS, 880000 kroków/55 map. Nowe testy: ustawienie/dekrementacja pauzy, krok LOOP, FRAME bez pauzy, brakująca klatka, niepoprawny czas/sekwencja, końcowa klatka. Testy minotaura zaktualizowane do granic11/22 zamiast9/18, zgodnie z dowodem. [Wynik](anm-native-timing-desktop.txt).
- ReachReport42/55. [Wynik](anm-native-timing-reach.txt).
- Huawei136 PASS /0 FAIL. Nowa asercja: pierwsza klatka nadal obowiązuje przy9 krokach; kolejna przy11; zapis i kolizje pozostają zielone. [Wynik](huawei-037-anm-native-timing-device-tests.txt). Brak ręcznego porównania wizualnego.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-anm-native-timing.apk`, manifest0.37.0. SHA256 `03F64FBF26E0A6A4FACED42DF33BD4B09180BB8072BFF9F3ACAA8F604D4C993B`; podpisy v1/v2/v3; manifest/dex/podpisy bez danych oryginału. Zapis nadal v17.

Otwarte: dokładna kolejność wyboru sekwencji przy zmianach stanu/kierunku, jawne PAUSE i eventy, migracja pozostałych odbiorców ANM. Utrzymanie końcowej klatki po końcu non-loop pozostaje bezpieczną interpretacją portu, nie pełnym odtworzeniem sentinelów. B-12/U-11 nadal częściowe.
