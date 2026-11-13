# W-24: przedmiot20 zatrzymuje żywe AI

Dowód EXE:41630e..416331 mapuje typ-1 przez416684 do tabeli416640. Dla typu20 bajt[19]=8, adres[8]=4163e3; ta gałąź ustawia4b0d74=500, potem wywołuje dźwięk z4a66f8.412e69 zeruje licznik przy inicjalizacji.4157b1..4157c3 zmniejsza dodatni licznik raz na globalny krok przed aktualizacją aktorów415840.41588d..4158a9 pomija update przy aktywnym liczniku, poza bohaterami(416760:typ1/7) i stanem4(martwy). Pociski403210 i windy413f20 pozostają poza tym filtrem. Typ20 daje20 punktów z49f258.

Implementacja: ItemRules obsługuje20, przypisuje500 kroków. CombatWorld.foeFreezeTicks maleje w beginHeroStep, przed zebraniem nowego przedmiotu; updateWorld pomija żywe AI, animację i lokalne zegary, ale aktualizuje martwe/odradzające się. Termin robaka pozostaje globalny i upływa. Pociski, bohater i windy działają dalej; kontakt nadal może ranić. Kolejny przedmiot resetuje czas do500, nie dodaje czasu. Nowa mapa zaczyna od0.

Tylko zbieranie typu20 przeniesiono przed AI, żeby efekt działał już w kroku zebrania. Wywołania zbierania w oryginalnym update bohaterów:40a3c4/40c1e2. Pozostałe przedmioty zachowują dotychczasową fazę portu po AI/środowisku; pełna zgodność kolejności bohatera/zbierania/kontaktu pozostaje otwarta.

Zapisv25 dopisuje float pozostałych kroków po tablicyfoeContact. Odczytv1–24 domyślnie0. Walidacja odrzuca NaN/infinity/ujemne/>500. Migracyjne testy starszych wersji najpierw usuwają nowy ogon4B, potem tworzą dotychczasowe historyczne układy. Starsze APK nie odczytająv25; wcześniejsze APK i raporty zachowano.

- [Regresja przed implementacją](w24-time-stop-before.txt): typ20 nie był obsługiwany.
- [Pełny PC PASS880000/55 map](w24-time-stop-desktop.txt), w tym pięć zwycięstw B-19. Fuzz nie zgłasza już20 jako nieobsługiwanego.
- [Dodatkowy TimeStopTest](w24-time-stop-test.txt):dziesięć typów żywych aktorów, globalny termin robaka, śmierć/powrót podczas efektu, zamrożenie fazy po powrocie, ruch pocisku, kontakt i dokładne500 kroków. Oryginalny przedmiot mapy3, pełne500 w kroku zebrania,499 w następnym, zapis/restorev25 i migracjav24; cztery nieprawidłowe wartości i ucięty ogonv25. Ostatnie asercje pełnych500/korupcji ponowiono dedykowanym testem po pełnej bramce.
- [Huawei290 PASS](huawei-037-w24-time-stop-device-tests.txt), bez FAIL/Exception.15 nowych sprawdzeń:10 typów, martwy powrót/pocisk, wznowienie przy0, realny przedmiot mapy3, następny krok i zapis/restorev25. Kontrolowane testy, bez nowej ręcznej sesji ani oceny obrazów.
- [ReachReport42/55](w24-time-stop-reach.txt), model przybliżony.
- APK zachowany/zainstalowany:`dist/Brave-Open-Dwarves-0.37-w24-time-stop.apk`. Manifest0.37.0, zapisv25. SHA256:`2AFD14CC853BCD8D5B9525AEA7E51E5500902EB381793FCF42DEABBF8B267DB6`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest,dex,trzy wpisy podpisu; brak oryginalnych zasobów.

Nieukończone: natywny dźwięk zebrania, pełne efekty/HUD i cała kolejność obiektów; naturalna rozgrywka/ręczne walki i kampania. Wydanie0.38/1.0 nadal nieukończone.
