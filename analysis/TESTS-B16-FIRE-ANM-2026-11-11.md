# B-16: oryginalna ANM ognistego bossa i zapisv21

EXE:40760b wybiera Dead (48e7c0),4076b3/407742 WalkRight/Left (48e7c8/48e7d4);4077de..407807 kieruje atak ku bohaterowi, przy równości w lewo.40780a..40782f wybiera CastLeft/Right (48e7e0/48e7ec);407930..407955 FallLeft/Right (48e7f8/48e804). Wybór poprzedza dalsze zmiany stanu. Żywe klatki fire_elemental.anm80x80, Dead2x2. FRAME5 trwa7 wywołań zgodnie z wcześniej odtworzonym interpreterem ANM.

GameSession wiąże oryginalne ANM z aktorem; renderer i geometria korzystają z jednej wybranej sekwencji oraz animClock. Walk pozostaje na wejściu w atak/spadanie, Cast/Fall wybierane w kolejnym kroku, Cast pozostaje do końca kroku zakończenia ataku. Dead wybierany przy aktualizacji martwego aktora. Specjalny stan zachowuje wcześniejszą animację. Poprawiono kierunek przy równości pozycji bohatera.

Zapisv21 ma identyczny układ bajtów jakv20; rozszerza znaczenie istniejącego bajtu wybranej animacji na typ11. Starsze1..20 pozostają czytelne; dla typu11 z wartością0 sekwencja wyprowadzana ze stanu, bez możliwości odzyskania niezapisanego wyboru granicznego. Stary APK nie otworzy v21.

- Pełny PC PASS880000 kroków/55 map: [log](b16-fire-anm-desktop.txt). BossTest obejmuje wejścia/wyjścia stanów, kierunek przy równości, natywny czas, Dead2x2, plikv21, fixturev20 i odrzucenie nieprawidłowego ID8.
- ReachReport42/55: [log](b16-fire-anm-reach.txt).
- Huawei192 PASS, brak FAIL/Exception: odtworzenie natywnej klatki po zapisie, CastLeft i wysokość Dead oraz trzy zapisy obrazów renderera. [Log](huawei-037-b16-fire-anm-device-tests.txt). Trzy ostatnie asercje potwierdzają zapis PNG, nie zgodność pikseli.
- Obejrzano lokalne kontrolowane klatki Huawei chodzenia/rzucania/śmierci: właściwe różne pozy, przezroczyste tło, zachowana kotwica stóp i HUD; po śmierci postać/pasek znikają, bez rozciągnięcia Dead2x2. To renderowanie View/Canvas przy dt0, nie ręczna walka. PNG pozostają lokalne/ignorowane jako zawierające oryginalne zasoby.
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-b16-fire-anm.apk, manifest0.37.0/zapisv21. SHA256 `6783AA394DE048D9360BAC4DCF329C026A1FAEDCC6014EFA214AACA8024D728A`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, bez oryginalnych zasobów. Starsze APK zachowano.

Pierwsza budowa testów zgłosiła błąd dostępu kompilatora do android.jar; ponowiona budowa zakończyła się bez tego błędu przed instalacją i testem. B-16 nadal częściowe: trafienia pociskami, efekty/cząsteczki/audio, pełne stany i ręczne porównanie z oryginałem. Nie odtworzono globalnego oryginalnego RNG ani pełnego zegara całej gry.
