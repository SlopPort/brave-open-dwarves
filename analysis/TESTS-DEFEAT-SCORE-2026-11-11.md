# W-23: nagrody za przeciwników

EXE: tabela `0x49ec0c`, doliczanie po handlerze zabicia w `0x416963..0x416996` i `0x416cc0..0x416cfc`. Typy2/3/4/5/6 dają75/50/150/200/100, bossowie8/9/10/11/12 dają10000/10000/20000/20000/100000.

- Pełny PC test-all PASS, 880000 kroków/55 map. CombatTest sprawdza całą tabelę, zabicie osłoną, brak podwójnej nagrody martwego aktora, zachowanie punktów po odrodzeniu i ponowną nagrodę za kolejne pokonanie pociskiem. [Wynik](defeat-score-desktop.txt).
- Dodatkowe RunStateTest/SessionTest po kompilacji nowych asercji: PASS. Zapis v17 zachowuje nagrody; v16 daje0 przy zachowaniu fazy osłony; zakres punktów walidowany. Sesja pokazuje wynik, przywraca go i bankuje raz na kolejnej mapie. [Migracje](defeat-score-migrations.txt), [sesja](defeat-score-session.txt). Kod silnika po pełnym test-all bez zmian.
- ReachReport42/55. [Wynik](defeat-score-reach.txt).
- Huawei132 PASS /0 FAIL, cztery nowe asercje20000 za minotaura, zapisu, odrodzenia i przejścia mapy bez podwójnego naliczania. [Wynik](huawei-037-defeat-score-device-tests.txt).
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-defeat-score.apk`, manifest0.37.0. SHA256 `4FF81384357178233489D57B81D472FF8556F4634CF6F81AB93D0E4FC62C3814`; podpisy v1/v2/v3; ZIP tylko manifest/dex/podpisy, bez oryginalnych danych.

Zapis v17 dopisuje jeden int. Starsze1..16 nie otrzymują nagród wstecz; oryginalnej liczby wcześniejszych pokonań nie da się odtworzyć z kills. Starszy APK nie odczyta nowego formatu. Limit wyniku100000000 jest regułą walidacji portu, nie ustalonym limitem EXE. Cząstki/numerki nagród i dźwięki pozostają otwarte.
