# Licz: dokładne trafienia pociskami i mała klatka powrotu

> Korekta B-08: wspólna inicjalizacja po powrocie wybiera WalkLeft; wcześniejszy opis Dead jako natywnej fazy powrotu jest nieaktualny. Wymuszony hidden+Dead sprawdza jedynie taki stan. Dowód i zakres: [raport B-08](TESTS-B08-RETURN-INIT-2026-11-13.md).
EXE4168cd..41693a pobiera width/height(mode0), środek feet-H/2 i porównuje ostro odległość z sumą połówek przeciwnika/pocisku. Licz407d9c maW106; H bieżącej wybranej ANM to105 podczas życia lub2 przy Dead.416830 pomija stan4, ale nie stan6 powrotu.

Dodano typ12 do istniejącego dokładnego helpera8/10/11. Usunięto dla licza przybliżenie92x105 z małymi marginesami pocisków i niewłaściwym środkiem pionowym.

- Pełny PC PASS880000 kroków/55 map: [log](lich-projectile-desktop.txt). BossTest: type1(65x34), offsetx84 trafia/85 nie, offsety68 trafia/69 nie względem środka203 (stopy255,H105). Faza powrotu z Dead2 ma środek254: offset17 trafia/18 nie. Każdy przypadek sprawdza HP i pochłonięcie pocisku. Martwy licz nie pochłania i nie nalicza kolejnego pokonania.
- Huawei231 PASS bez FAIL/Exception: cztery granice osi, dwie granice Dead2 w nieaktywnej fazie oraz pomijanie martwego aktora. Testowe instancje są związane z oryginalnym ANM. [Log](huawei-037-lich-projectile-device-tests.txt). Bez nowej ręcznej walki i bez nowej oceny obrazów.
- ReachReport42/55: [log](lich-projectile-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-lich-projectile.apk, manifest0.37.0/zapisv23. SHA256 `E57CFFD16BE23F43A325447DC3D12705F02EA126E283C660F6C637D9B7D6F485`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, brak oryginalnych zasobów. Poprzednie APK zachowano.

Nadal otwarte: efekty/cząsteczki/audio, pełna kolejność systemu pocisków i ręczne porównanie. Nie zmieniono formatu zapisu ani geometrii pozostałych typów z przybliżonymi helperami. B-17 i wydanie0.38 nadal częściowe.
