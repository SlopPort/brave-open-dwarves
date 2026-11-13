# B-10a: wybrana natywna ANM dużego robaka

> Korekta B-08: wspólna inicjalizacja po powrocie wybiera WalkLeft; wcześniejszy opis Dead jako natywnej fazy powrotu jest nieaktualny. Wymuszony hidden+Dead sprawdza jedynie taki stan. Dowód i zakres: [raport B-08](TESTS-B08-RETURN-INIT-2026-11-13.md).
EXE409630/4096b0 pobiera W/H z bieżącego prostokąta ANM (bez stałej trybu0).40975b..40977d wybiera DeadLeft/Right (48e91c/48e928),40985b/409909 WalkRight/Left (48e934/48e940),4099c4..4099e9 AttackLeft/Right (48e94c/48e958). Wybór następuje przed dalszymi zmianami stanu/kierunku. Oryginalne boss_worm.anm ma m.in.174x40/170x40/138x47 w chodzie,168x56 w ataku,172x32/172x29 w śmierci.

GameSession wiąże ANM z aktorem; wybrana sekwencja i własny animClock sterują sampleNative, geometrią kontaktu/trafienia i rendererem. Stałe160x40 pozostają tylko kotwicą pozycji portu. Walk zachowany na wejściu w atak, Attack do końca kroku zakończenia; nieaktywna faza powrotu zachowuje wcześniejszy kierunek Dead mimo wylosowania nowego kierunku aktora.

Zapisv24 rozszerza istniejący bajt animacji na typ9:1/2Walk,3/4Attack,7DeadRight,8DeadLeft;0 oznacza starszy niezapisany wybór,5/6 są odrzucane. Układ jakv23. Starsze1..23 czytelne; legacy0 wyprowadza sekwencję ze stanu/kierunku, więc nie odzyska dawnego kierunku śmierci podczas powrotu. Stare APK nie otworzyv24.

- Pełny PC PASS880000 kroków/55 map: [log](worm-anm-desktop.txt). BossTest: granice ataku, native FRAME15→17 wywołań, wymiary chodu/ataku, obie śmierci, zachowanie kierunku Dead w powrocie, plikv24/fixturev23 i walidacja5.
- Huawei243 PASS bez FAIL/Exception: klatka138x47, odtworzenie natywnej klatki z zapisu, DeadLeft29 i trzy nowe zapisy PNG. [Log](huawei-037-worm-anm-device-tests.txt). PNG-write nie jest asercją zgodności pikseli.
- Obejrzano kontrolowane obrazy Huawei: różne pozy chodu/ataku/śmierci, przezroczyste tło i zachowana kotwica stóp. To wymuszone stany View/Canvas przydt0, nie ręczna walka. PNG lokalne/ignorowane, bez commitowania oryginalnych zasobów.
- ReachReport42/55: [log](worm-anm-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-worm-anm.apk, manifest0.37.0/zapisv24. SHA256 `43A4F72E06767F3E147F55B74C984617C794974AD61DE143488387EF401578BE`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, brak oryginalnych zasobów. Poprzednie APK zachowano.

Nadal otwarte: dokładny patrol/proby zależne od ANM i brak grawitacji, warunek ataku po udanym kroku, punkt emisji pocisku, osobne graniczne regresje trafień, efekty/audio i ręczne porównanie. B-06 zapisuje różnicę ruchu:40986b..40988b wymaga boku i podłoża+32 przed krokiem, a4098f8 zawraca; port nadal ma starszy model. B-10/0.38 nieukończone.
