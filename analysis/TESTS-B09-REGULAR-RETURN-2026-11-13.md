# B-09: pełna faza powrotu zwykłych przeciwników

Odradzanie typów2–6 zachowuje pełne100/99/40/39/100 kroków nieaktywności; odliczanie zaczyna się w następnym kroku. Śmierć zeruje przygotowany atak i pauzę. Zapis pozostajev24, manifest0.37.0. Kod, testy i dowody należą do zmiany B-09.

Dowód EXE: typ2 ustawia100 w40f04b i kończy aktualizację przez40f061; typ3 ustawia99 w406fd8 i kończy przez406fee; typ4 ustawia40 w40e885 i kończy przez40e8ba; typ5 ustawia39 w40e192, a gałąź śmierci omija aktualizację fazy6; typ6 ustawia100 w409d38 i kończy przez409d4e. Stan4 zastępuje wcześniejszy stan ataku/pauzy.

- Regresja przed zmianą: [oczekiwana porażka](b09-regular-return-before.txt).
- Pełny PC: [PASS880000 kroków/55 map](b09-regular-return-desktop.txt). Sprawdza pełne liczniki, kolejny krok i przerwanie ataku/pauzy.
- Huawei: [271 PASS, bez FAIL/Exception](huawei-037-b09-regular-return-device-tests.txt); osiem nowych grup: pięć typów odrodzenia i trzy przerwane stany ataku/pauzy. Testy automatyczne, bez nowej ręcznej walki ani oceny obrazów.
- Osiągalność: [42/55](b09-regular-return-reach.txt), model przybliżony.
- APK: `dist/Brave-Open-Dwarves-0.37-b09-regular-return.apk`, SHA256 `304D0E1F92158BB756B9B239221029F49AA43F0F4A50543A66CA40D6A48A987D`. Podpisy v1/v2/v3 poprawne. ZIP zawiera tylko manifest, dex i trzy wpisy podpisu; bez plików oryginalnej gry.

Przegląd dokumentacji ponownie sprawdził logi, hash, podpisy i ZIP; nie ponawiał pełnej symulacji ani testów urządzenia. Pełna kolejność aktorów/RNG, kampania i wydanie0.38 pozostają otwarte.
