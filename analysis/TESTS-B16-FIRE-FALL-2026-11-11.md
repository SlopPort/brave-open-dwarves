# B-16: stałe spadanie ognistego bossa

EXE407733/4077c2 wybiera stan3 bez ruchu pionowego;40795a..407966 dodaje4 do stóp,407969..407984 sprawdza podłoże i ląduje przez415e20. Gałąź nie przesuwa w poziomie ani nie wywołuje helpera ataku. Port zastępuje przyspieszaną grawitację stałym4px/krok, bez poziomego dryfu, ruchem dopiero po wejściu i patrolowaniem dopiero po kroku lądowania. Cast nie stosuje grawitacji.

- Pełny PC PASS880000 kroków/55 map: [log](b16-fire-fall-desktop.txt). BossTest: wejście bez przemieszczenia, pięć kolejnych kroków4px, zatrzymanie zegarów, capture/restore w powietrzu, lądowanie/snap, następny patrol i cast nad luką.
- ReachReport42/55: [log](b16-fire-fall-reach.txt).
- Huawei181 PASS, brak FAIL/Exception: trzy nowe sprawdzenia wejścia, stałego spadania/zegarów i lądowania. [Log](huawei-037-b16-fire-fall-device-tests.txt). Syntetyczna geometria, nie ręczna walka.
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-b16-fire-fall.apk, manifest0.37.0, zapisv20. SHA256 `9D7EF58D7386C0E8CBB033B6473F6BCDDDA92A50D79F0A2211FB3BFF3DAEB33B`. Podpisy v1/v2/v3 poprawne; ZIP tylko manifest/dex/trzy wpisy podpisu, bez oryginalnych danych. Poprzednie APK zachowane.

B-16 pozostaje częściowe. Sonda podparcia korzysta z istniejącego bossFooting i bieżących wymiarów portu80x80; dokładne ANM/wymiary, patrol przy ścianie/krawędzi, efekty/audio oraz porównanie wizualne nadal otwarte. Stary dodatni vy z zapisu jest interpretowany jako stan spadania, prędkość nie jest już integrowana grawitacją. Brak nowej wersji zapisu.
