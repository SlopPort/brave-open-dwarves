# Korekta podparcia bossów: wystarcza jeden punkt

Ponowny odczyt EXE415ce0 wykazał błąd dotychczasowego helpera.415d09..415d1c pobiera szerokość w trybie0 i dzieli przez8;415d98..415dc8 zwraca true, gdy LEWY LUB PRAWY punkt ma typ1/flagę0x20. Brak komórki także zwraca true (415d85..415d96). Ognisty4074ac i minotaur408710 w trybie0 zwracają106; pająk408fc0 bieżącą szerokość ANM. Port wymagał obu punktów i stosował zmienną szerokość minotaura/80 ognistego — to było błędne.

Poprawiono wspólny bossFooting dla8/10/11. Dotyczy podparcia/spadania minotaura i ognistego oraz sond przesuniętych±32 używanych przy krawędziach. Pełny patrol ognistego nie został w tym zadaniu zmieniony.

- Pełny końcowy test-all PASS880000 kroków/55 map: [log](boss-footing-desktop.txt).
- Nowe PC: lewy/prawy pojedynczy punkt, stała106 ognistego, jeden i brak obu punktów sondy przed pająkiem. Skorygowano fixture krawędzi minotaura i czas dojścia za nią: stare oczekiwania utrwalały zbyt wczesną utratę podparcia. Wstępne próby ujawniły te nieaktualne oczekiwania; końcowy pełny zestaw uruchomiono po ich korekcie.
- Huawei183 PASS, brak FAIL/Exception: stała106 ognistego, jeden podparty punkt i brak obu przed pająkiem. [Log](huawei-037-boss-footing-device-tests.txt). Brak nowej ręcznej walki.
- ReachReport42/55: [log](boss-footing-reach.txt); model osiągalności nie zastępuje symulacji bossów.
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-boss-footing.apk, manifest0.37.0/zapisv20. SHA256 `18EADA1708C25B1E72C97E3C333E00693423878183253C06C7CCBC00CC830FBF`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy wpisy podpisu, bez zasobów oryginału. Starsze APK zachowane.

Ta analiza zastępuje wcześniejsze opisy wymagania obu punktów podparcia w raportach B-12/B-13/B-16. Nie zamyka pełnych zadań bossów: ognisty nadal wymaga dokładnych ścian/patrolu/ANM, wszyscy porównania wizualnego i efektów/audio.
