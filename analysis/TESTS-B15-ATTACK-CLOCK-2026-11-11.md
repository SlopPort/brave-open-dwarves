# B-15: zegar ataku ognistego bossa

EXE4076f6/407785 wywołuje407c00 po udanym kroku patrolu. Helper407c1e..407c65 pomija0, zmniejsza dodatni zegar, przy wygaśnięciu wybiera stan9/licznik79 i losuje następną przerwę100..499. Port zatrzymuje odliczanie podczas ataku, blokady i braku podparcia, nie uruchamia ataku z0, losuje przerwę przy wejściu zamiast na końcu. Pozostaje przybliżona geometria ruchu i lokalne zegary per instancja (EXE ma globalne).

- Pełny PC PASS, 880000 kroków/55 map: [log](b15-attack-clock-desktop.txt).
- Po dodaniu dwóch dodatkowych asercji uruchomiono ponownie cały BossTest: PASS; silnik po pełnym zestawie bez zmian. Testy sprawdzają granice0, ścianę, powietrze, losowanie na wejściu i zachowanie przerwy podczas/na końcu ataku. [Log dodatkowy](b15-attack-clock-extra.txt).
- ReachReport42/55: [log](b15-attack-clock-reach.txt).
- Huawei175 PASS, brak FAIL/Exception: trzy nowe asercje zamrożenia, końca ataku i checkpointu. [Log](huawei-037-b15-attack-clock-device-tests.txt). Brak nowej ręcznej walki.
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-b15-attack-clock.apk, manifest0.37.0, zapisv20. SHA256 `8F58DF24421816711985C75AF80ED87837DC218CC15CDA660798640F55657EA4`. Podpisy v1/v2/v3 poprawne. ZIP: manifest,dex,trzy wpisy podpisu; brak oryginalnych zasobów. Starsze APK zachowano.

Stare oczekiwanie w BossTest uruchamiało atak z0 i wymagało losowania na końcu — poprawione na podstawie helpera EXE. B-15/B-16 pozostają częściowe: wspólne zegary, dokładne sondy/patrol/spadanie, ANM, efekty/audio i porównanie z oryginałem.
