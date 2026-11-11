# B-15: wspólne zegary ognistego bossa

EXE407bcf/407be3 inicjalizuje globalne49e3d8 (specjalny) i4a6244 (atak). Aktualizacja40767d/40768f i helper407c1e..407c59 czytają/modyfikują te same adresy, nie pola aktora. Teleport4079e4/4079e9 ponownie zapisuje globalną parę.

Port przechowuje kanoniczną parę w pierwszym aktorze typu11, także martwym; pozostałe pola są lustrami dla zapisuv20. Ostatnia inicjalizacja typu11 wyznacza początkową parę. Aktualizacje, losowanie ataku i teleport synchronizują wartości. Minotaur ma oddzielną parę. Starsze rozbieżne wartości per aktor normalizują się do pierwszego przy aktualizacji; nie można odzyskać niezanotowanego oryginalnego globalnego zegara.

- Pełny PC PASS880000 kroków/55 map: [log](b15-shared-clocks-desktop.txt). BossTest obejmuje dwa kroki jednego zegara, start ataku drugiej instancji, wspólny special i reset teleportem, martwego właściciela, normalizację oraz capture/restore.
- Po dodaniu próby pliku uruchomiono cały BossTest ponownie: PASS. Kod silnika po pełnym zestawie bez zmian. Plik zapisu zapisany/odczytany/walidowany i odtworzony: [log](b15-shared-clocks-extra.txt).
- ReachReport42/55: [log](b15-shared-clocks-reach.txt).
- Huawei178 PASS, brak FAIL/Exception; trzy nowe sprawdzenia wspólnego ataku, zgodności luster i martwego właściciela. [Log](huawei-037-b15-shared-clocks-device-tests.txt). Syntetyczne dwie instancje, nie ręczna walka kampanii.
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-b15-shared-clocks.apk, manifest0.37.0/zapisv20. SHA256 `B609AFB5F738262A8ECD20B51E219C2A92E31EC66E3534D455F0333674D63396`. Podpisy v1/v2/v3 poprawne; ZIP tylko manifest/dex/trzy wpisy podpisu, brak oryginalnych zasobów. Poprzednie APK zachowane.

B-15/B-16 nadal częściowe: dokładne sondy/patrol/spadanie, wybrana ANM i jej czas, efekty/audio, pełna kolejność stanów i ręczne porównanie. Nie odtworzono sekwencji oryginalnego RNG.
