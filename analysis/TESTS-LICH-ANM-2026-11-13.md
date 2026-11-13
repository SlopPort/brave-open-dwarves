# Licz: natywna ANM i brakujące sekwencje spadania

> Korekta B-08: initializer wywołany po powrocie wybiera WalkLeft i ponownie ustawia wspólne zegary. Wcześniejsze twierdzenie o zachowaniu Dead w nowej fazie powrotu jest nieaktualne. [Dowody i testy](TESTS-B08-RETURN-INIT-2026-11-13.md).
EXE401d9a..401dbb: jeżeli401380 nie znajduje sekwencji (-1), zeruje wskaźnik wybranej animacji+2c i wraca bez zmiany prostokąta bieżącej klatki+1c..28.401de0..401df1 przy ponownym wyborze istniejącej sekwencji resetuje jej interpreter. Licz4082d5/4082de żąda FallLeft/Right, których nie ma w oryginalnym lich.anm. Poprawne zachowanie to zachowanie ostatniej klatki bez dalszego odliczania jej animacji, następnie restart znalezionej sekwencji. Brakujący right_kick dotyczy KickRight, nie poprawnego CastRight/right_cast; aktualizacja licza wybiera CastRight/Left.

GameSession wiąże oryginalne ANM z aktorem; renderer i geometria używają wybranej sekwencji/animClock. Czas sampleNative: FRAME15 zmienia klatkę po17 wywołaniach. Walk pozostaje na wejściu w cast, Cast do końca kroku zakończenia; równa pozycja bohatera kieruje w lewo. Missing Fall zachowuje źródło poprzedniej klatki i jej czas, także przy zmianie kierunku i lądowaniu. Martwy licz wybiera Dead2x2; faza nieaktywna zachowuje ją.

Zapisv23 rozszerza semantykę istniejącego bajtu animacji na typ12.0 to stary niezanotowany wybór,1..7 podstawowe sekwencje; bit128 oznacza zatrzymane źródło klatki,129..135 są dozwolone tylko dla12. Układ bajtów jakv22. Starsze1..22 pozostają czytelne; bez dawnego wyboru klatki przy brakującym Fall stosowany jest jawny fallback Walk według kierunku, nie można odzyskać niezapisanej klatki. Stare APK nie otworzyv23.

- Pełny PC PASS880000 kroków/55 map: [log](lich-anm-desktop.txt). BossTest: granice castu/kierunek równości, native FRAME15, oba missing Fall i zamrożenie czasu, plikv23, fixturev22, odrzucenie flagi128 bez źródła, lądowanie/restartWalk i Dead2x2.
- Huawei224 PASS bez FAIL/Exception: natywna klatka chodu, zatrzymanie missing Fall, checkpointv23 oraz trzy nowe zapisy obrazów. [Log](huawei-037-lich-anm-device-tests.txt). Zapisy PNG nie są asercjami zgodności pikseli.
- Obejrzano kontrolowane obrazy View/Canvas z Huawei: chód/poza rzucania poprawne, przezroczyste tło i kotwica stóp; klatka w wymuszonym spadaniu zachowuje obraz chodu zamiast znikać. To dt0 i wymuszone stany, nie ręczna walka. PNG pozostają lokalne/ignorowane jako zawierające oryginalne zasoby.
- ReachReport42/55: [log](lich-anm-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-lich-anm.apk, manifest0.37.0/zapisv23. SHA256 `714CD79259331D7B56E0F33B41858C902504037181B44A8454E40B80281252C5`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, bez oryginalnych zasobów. Starsze APK zachowano.

Nadal otwarte: dokładne trafienia pociskami licza, efekty/cząsteczki/audio, pełna kolejność aktualizacji i ręczne porównanie. B-17 i wydanie0.38 pozostają częściowe. To zastępuje dawny opis portu „Walk podczas spadania”: teraz zachowana jest konkretna poprzednia klatka i zatrzymany czas, zgodnie z EXE.
