# B-05: precyzja powrotu robaka/minotaura i pełna faza100

Oryginał odlicza całkowite kroki: robak409782..4097d6, minotaur40885a..4088ae; po końcu ustawia stan6/licznik100 i skacze do końca aktualizacji (4097ec/4088c4), bez odliczenia nowej fazy w tym samym kroku. Port odejmował mały dt bezpośrednio od dużego float10000s, przyspieszając timer; ponadto w kroku powrotu od razu skracał100 do99.

Rozszerzono istniejące zachowanie pająka/licza: flapClock typów9/10 przechowuje resztę mniejszą niż ULP, timer zmniejsza się o reprezentowalne kwanty. Reszta zerowana po zabiciu i powrocie. returnedThisStep zachowuje pełne100 kroków na wejściu w stan6. Format nadalv23; użyte pole wcześniej nie było wykorzystywane przez9/10. Starsze zapisy mają zwykle0 reszty — nie da się odzyskać wcześniejszego dryfu, lecz dalsze odliczanie jest poprawione.

- Nowa regresja wykryła błąd przed zmianą: [oczekiwana porażka](boss-return-precision-before.txt).
- Po zmianie pełny PC PASS880000 kroków/55 map: [log](boss-return-precision-desktop.txt). Dla9/10:37 kroków, plik/walidacja/odtworzenie czasu i reszty,38 kolejnych kroków — razem1s w tolerancji2ms reprezentacji float; przyspieszony koniec, pełne100 nieaktywnych kroków, wyzerowana reszta i brak kontaktu.
- Huawei237 PASS bez FAIL/Exception: po trzy nowe asercje dla oryginalnych map10/20: plik/reszta,75 kroków i pełne100. [Log](huawei-037-boss-return-precision-device-tests.txt). Test nie czeka10000 sekund i nie jest ręczną walką.
- ReachReport42/55: [log](boss-return-precision-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-boss-return-precision.apk, manifest0.37.0/zapisv23. SHA256 `859850E5B98E6F26BF921CA3355CB1079D1D41D6203DA82C718A9CA0DA63CB98`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, brak oryginalnych zasobów. Starsze APK zachowane.

B-05 zamknięte w zakresie odliczania i granicy fazy. Pełny cykl robaka/minotaura nadal wymaga dalszego audytu ANM/stanów, efektów/audio i porównania ręcznego. Nie oceniano nowych obrazów ani pełnej kampanii.
