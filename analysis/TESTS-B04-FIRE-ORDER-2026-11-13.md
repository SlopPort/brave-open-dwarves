# B-04: kolejność losowań ognistego bossa

EXE4076f6 wywołuje407c00 po udanym kroku, helper przy wygaśnięciu zegara losuje następną przerwę407c4a..407c59. Dopiero potem407707..40772a sprawdza krawędź i losuje random999. Lewa gałąź ma analogiczną kolejność407785 przed4077ac.

Port miał krawędź przed blokiem fireAttackReady/fireDelay. Przeniesiono decyzję krawędzi za blok ataku, zachowując pierwotny kierunek gałęzi i wcześniej wybraną animację.

- Nowy BossTest przed zmianą wykrył błąd: [log oczekiwanej porażki](b04-fire-order-before.txt).
- Po zmianie pełny PC PASS880000 kroków/55 map: [log](b04-fire-order-desktop.txt). Scena: x259→262, atak79, seed164 w generatorze PORT daje najpierw przerwę309, potem krawędź2<10 i zwrot w lewo. Odwrócona kolejność daje inny wynik. To regresja kolejności wywołań, nie twierdzenie o oryginalnej sekwencji RNG.
- Huawei218 PASS bez FAIL/Exception, w tym ten sam przypadek wejścia w atak przy luce: [log](huawei-037-b04-fire-order-device-tests.txt). Scena syntetyczna, bez nowej ręcznej walki lub oceny wizualnej.
- ReachReport42/55: [log](b04-fire-order-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-b04-fire-order.apk, manifest0.37.0/zapisv22. SHA256 `323E26CAFD8DB1F6B419D74DE1880FF7DAA02CC7E78E10A29282938B37A50846`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, bez oryginalnych zasobów. Poprzednie APK zachowano.

B-04 zamknięto w zakresie kolejności tych dwóch zdarzeń. Globalna zgodność generatora RNG, efekty/audio oraz ręczne porównanie bossów pozostają otwarte; wydanie0.38 nieukończone.
