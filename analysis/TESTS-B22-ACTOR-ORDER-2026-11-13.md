# B-22: powrót i AI w kolejności aktorów

EXE415840 przechodzi sloty0..59:415867 porównuje indeks z60,415870 mnoży przez0x54,415873 pomija pusty typ0.4158ae..4158b7 zwiększa lokalny licznik,4158bf..4158ca wywołuje update z tabeli49eabc+(type-1)*24. Potem4158d7 wraca do następnego slotu. Śmierć i odrodzenie są gałęziami aktualizacji danego aktora (np.40885a..4088c4 minotaura), nie osobnym przebiegiem przed wszystkimi żywymi.

Port wcześniej wykonywał wszystkie powroty, a dopiero potem wszystkie żywe AI. Późniejszy powracający minotaur/licz resetował przez to wspólne zegary przed aktualizacją wcześniejszego żywego aktora. Teraz animacja śmierci, powrót i żywe AI przebiegają w jednej pętli w kolejności listy foes. Inicjalizacja powrotu resetuje wspólne zegary w miejscu aktora. Przygotowanie ciosu bohatera poprzedza tę pętlę. Globalne starzenie terminu robaka pozostaje osobno, bo reprezentuje upływ globalnego czasu.

- [Regresja przed zmianą](b22-actor-order-before.txt): wcześniejszy minotaur nie przechodził do teleportacji mimo wygasającego zegara.
- Nowe testy PC: typ10 i12, powracający aktor przed/po aktywnym. Sprawdzają kolejność resetu zegara oraz pełne100 kroków fazy powrotu.
- [Pełny PC PASS](b22-actor-order-desktop.txt):880000 kroków/55 map, także pięć skryptowych zwycięstw B-19.
- [Huawei275 PASS](huawei-037-b22-actor-order-device-tests.txt), bez FAIL/Exception; cztery nowe grupy sprawdzają obie kolejności typów10/12. Kontrolowane sceny z płaskim podłożem; bez nowej ręcznej walki/oceny obrazów.
- [ReachReport42/55](b22-actor-order-reach.txt), model przybliżony, bez zmiany listy niepotwierdzonych map.
- Zachowany i zainstalowany APK:`dist/Brave-Open-Dwarves-0.37-b22-actor-order.apk`. Manifest0.37.0, zapisv24 bez zmiany. SHA256:`A1EC799E1952C7BA21C81B140E6DF1F99D9589FE143EFDEE94FBB9CDBDD43119`. Podpisy v1/v2/v3 poprawne. ZIP:manifest,dex,trzy wpisy podpisu; bez zasobów oryginału. Starsze APK zachowano.

Zakres: kolejność powrotów względem istniejącej listy aktorów i wspólnych zegarów. Nie dowodzi pełnego odwzorowania przydziału60 slotów oryginału, kolejności hero/innych obiektów w tej tablicy, wszystkich losowań RNG/efektów ani kolejności pocisków. Tryb pomijania aktorów przy globalnej fladze4b0d74(41588d..4158a9) pozostaje do zidentyfikowania. B-20 ręczne walki, kampania1–50 i wydanie0.38 nadal otwarte.
