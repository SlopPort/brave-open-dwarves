# B-08: ponowna inicjalizacja bossów po powrocie

Korekta wcześniejszej analizy:415460 kończy się wywołaniem4150b0, a4150cf wywołuje szóstą pozycję dispatch (49eacc+24*(type-1)). Typ9 ma initializer409c30, typ10 ma408e10, typ12 ma408560. Wszystkie wybierają WalkLeft (48e964/48e8c8/48e86c). Minotaur408e30..408e53 i licz408580..4085a3 ponownie losują globalny special100..299, potem atak100..499. Dopiero po wspólnej inicjalizacji ścieżka powrotu losuje kierunek i wchodzi w stan6/100.

Port wywołuje teraz odpowiednią inicjalizację przy powrocie: wybranaWalkLeft/clock0, reset i synchronizacja pary minotaura/licza przed losowaniem kierunku. Robak nie resetuje terminu ataku w409c30 — pole+32 jest absolutnym terminem porównywanym z globalTick(40989f..4098a7), więc jego portowy względny licznik starzeje się także podczas śmierci/ukrycia/castu.

To zastępuje wcześniejsze twierdzenie, że nowo odrodzony robak/minotaur/licz pozostaje wDead. Testy ręcznie ustawiające hidden+Dead nadal sprawdzają taki zapisany stan, ale NIE dowodzą, że jest to natywny początek fazy powrotu. Pająka nie zmieniono w tym zadaniu.

- Pełny końcowy PC PASS880000 kroków/55 map: [log](b08-return-init-desktop.txt). Nowe testy trzech inicjalizacjiWalkLeft/100, zakresów i luster globalnych zegarów przy innej żywej instancji oraz wygaśnięcia terminu robaka w śmierci i ukryciu. Wstępny pełny przebieg wystartował przed zastosowaniem poprawki, dlatego po edycji uruchomiono pełny zestaw ponownie; log jest wynikiem końcowego kodu.
- Huawei258 PASS bez FAIL/Exception: WalkLeft po powrocie na mapach10/20/50, nowe zakresy zegarów minotaura/licza i termin robaka podczas śmierci. [Log](huawei-037-b08-return-init-device-tests.txt).
- Poprawiono kontrolowaną scenę rendererowania powrotu licza i obejrzano obraz: widoczny WalkLeft z zachowaną kotwicą stóp. To wymuszony stanView/Canvas przydt0, nie ręczna walka. PNG lokalny/ignorowany.
- ReachReport42/55: [log](b08-return-init-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-b08-return-init.apk, manifest0.37.0/zapisv24. SHA256 `DF3984D0547345305125A93466EB7080996507B76A5F8AA4DA4BFB9C1B4F01FB`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, brak oryginalnych zasobów. Starsze APK zachowano.

Format bez zmiany: wszystkie nowe stany mieszczą się wv24. Starszy checkpoint z ręcznie/portowo zachowanymDead whidden pozostaje odtwarzany jak zapisano; korekta inicjalizatora działa przy następnym rzeczywistym powrocie. Port nadal grupuje fazę powrotów przed ruchemAI wszystkich aktorów, więc pełna kolejność wielu instancji/losowań wymaga osobnego audytu. Nie odtworzono globalnej sekwencji RNG, efektów/audio ani ręcznej kampanii.
