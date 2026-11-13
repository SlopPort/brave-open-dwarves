# Licz: wspólne zegary ataku i teleportacji

EXE40858f/4085a3 zapisuje49e3dc (specjalny) i4a6248 (atak).407f64..407f88 odlicza dodatni special w stanie0 przed podłożem; zero nie wyzwala.4085de..408619 odlicza dodatni atak, przy wygaśnięciu wybiera stan9/licznik79 i natychmiast losuje100..499. Helper wywoływany po udanym kroku (407fdd/40806c).40846f..40847f skraca globalny special do5 po trafieniu.

Port współdzieli parę wśród aktorów typu12, oddzielnie od minotaura/ognistego. Pierwszy (także martwy) jest kanonicznym magazynem, pozostałe pola lustrami dla zapisuv22. Ostatnia inicjalizacja ustala parę startową. Atak odlicza się po udanym podpartym kroku, zamraża podczas rzucania; następna przerwa losowana na wejściu, nie na końcu. Teleport i trafienie aktualizują wspólną parę. Zapis nie zmienia formatu; starsze rozbieżne wartości są normalizowane przy aktualizacji do pierwszego aktora.

- Pełny PC ponowiony2026-11-13: PASS880000 kroków/55 map. [Log](lich-shared-clocks-desktop.txt). BossTest: atak drugiej instancji po wspólnym odliczeniu, zakres przerwy, zamrożenie/koniec castu, trafienie drugiej instancji, capture/restore, special drugiej instancji/reset teleportem, martwy właściciel, pierwszeństwo nad spadaniem i nieaktywne0.
- Huawei212 PASS bez FAIL/Exception: pięć nowych asercji zamrożenia/końca castu/zapisu, współdzielonego ataku i trafienia drugiej instancji. [Log](huawei-037-lich-shared-clocks-device-tests.txt). Sceny wymuszane/syntetyczne, nie ręczna walka.
- ReachReport42/55: [log](lich-shared-clocks-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-lich-shared-clocks.apk, manifest0.37.0/zapisv22. SHA256 `2A3364DBD378D379EB30505001D615747962D868316C425C56C19C672F43A92F`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, brak oryginalnych zasobów. Poprzednie APK zachowane.

Prace rozpoczęto2026-11-11; test urządzenia dokończono2026-11-13 po przerwaniu budowy runnera przez limit użycia. Ocenę PC ponowiono na obecnym kodzie. Brak nowej ręcznej oceny obrazów — obrazy renderera w runnerze sprawdzają tylko zapis PNG.

Nadal otwarte: dokładny patrol/spadanie/sondy licza, wybrana natywna ANM i geometria stanów, efekty/audio, pełna kolejność aktualizacji i porównanie ręczne. Kryterium udanego kroku korzysta nadal z przybliżonego ruchu typu12. Nie odtworzono globalnej sekwencji oryginalnego RNG. B-17 i wydanie0.38 nie są ukończone.
