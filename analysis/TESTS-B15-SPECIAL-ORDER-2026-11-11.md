# B-15: pierwszeństwo specjalnego zegara ognistego bossa

EXE `0x40767d..0x4076a1`: w stanie0 dodatni zegar zmniejsza się przed sondami podłoża; przejście do zera wybiera stan12 i kończy aktualizację. Zegar równy0 nie wyzwala zdarzenia. Port odlicza go teraz przed podłożem, tylko poza atakiem i stanem spadania (vy>0). Pełna reprezentacja stanów/ruchu pozostaje częściowa.

- Pełny PC: ALL DESKTOP TESTS PASSED, 880000 kroków na55 mapach. BossTest sprawdza pierwszeństwo nad wejściem w spadanie, nieaktywny zegar0 i zamrożenie w spadaniu. [Log](b15-special-order-desktop.txt).
- ReachReport42/55, bez poprawy osiągalności. [Log](b15-special-order-reach.txt).
- Huawei172 PASS, bez FAIL/Exception: trzy nowe sprawdzenia pierwszeństwa, checkpointu pending i zera. [Log](huawei-037-b15-special-order-device-tests.txt). Automatyczne testy nie zastępują ręcznej walki.
- Zbudowany i zainstalowany APK `dist/Brave-Open-Dwarves-0.37-b15-special-order.apk`, manifest0.37.0, zapis nadalv20. SHA256 `1D6DF5410E8A0561A58E87DDCCECE3D1110955503C1E257D41FAED24FEF4273B`. Zweryfikowane podpisy v1/v2/v3. ZIP zawiera wyłącznie manifest, dex i trzy wpisy podpisu; brak oryginalnych zasobów.

B-15/B-16 pozostają otwarte: dokładny ruch/ANM, wspólne zegary wielu instancji, pełna kolejność stanów, efekty/audio i porównanie z oryginałem. Licza nie zmieniono w tym zadaniu. Zachowano poprzedni działający APK.
