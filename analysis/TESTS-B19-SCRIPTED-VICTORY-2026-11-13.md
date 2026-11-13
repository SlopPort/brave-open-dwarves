# B-19: skryptowe zwycięstwa nad pięcioma bossami

Dodano `tests/BossVictoryTest.java` do standardowego `test-all.ps1` przez `test-readers.ps1`. Test ładuje oryginalne mapy10/20/30/40/50 przez GameSession (wraz z natywnymi ANM), zachowuje pełne początkowe HP i wszystkich przeciwników. Bohater używa zwykłego ataku wojownika1 przez CombatWorld.attack; stały krok1/75s prowadzi przez cooldown, przygotowanie, emisję, trafienie, śmierć i punkty. Nie wstawia pocisków ani nie zeruje HP. Następnie GameSession.step sprawdza otwarcie rzeczywistego wyjścia i brak ponownego naliczenia nagrody.

| Mapa | Typ | Kroki walki | Przyjęte ataki | HP po zwycięstwie | Punkty |
|---|---|---|---|---|---|
|10|9 robak|150|15|-25|10000|
|20|10 minotaur|300|30|-26|20000|
|30|8 pająk|290|29|-15|10000|
|40|11 ognisty|220|22|-20|20000|
|50|12 licz|230|23|-5|100000|

[Wynik dedykowany](b19-scripted-victory.txt). [Pełna bramka PC](b19-scripted-victory-desktop.txt).

To test integracji walki/śmierci/nagrody/wyjścia, nie dowód ukończenia map przez gracza: skrypt przestawia pozycję bohatera w pobliże celu co krok i daje mu odporność1000s. Wznowienie sesji odbywa się z niezmienionej pozycji startowej. Nie sprawdza nawigacji, unikania ataków, naturalnego doboru pozycji, zbierania kluczy ani wejścia w otwarte drzwi. B-20 ręczne walki, pełna kampania i B-21 wydanie0.38 pozostają otwarte.

Zmiana dotyczy tylko testów i dokumentacji. Nie przebudowywano ani nie instalowano nowego APK i nie powtarzano Huawei. Ostatnia bramka Androida pozostaje B-09:271/271; zachowany APK0.37-b09-regular-return, zapisv24. Ten test nie dodaje nowych ustaleń EXE; używa implementacji udokumentowanej w B-10–B-18.
