# B-17: śmierć i powrót licza — częściowo

> Korekta B-08: wspólna inicjalizacja po powrocie wybiera WalkLeft; wcześniejszy opis Dead jako natywnej fazy powrotu jest nieaktualny. Wymuszony hidden+Dead sprawdza jedynie taki stan. Dowód i zakres: [raport B-08](TESTS-B08-RETURN-INIT-2026-11-13.md).
EXE40848f..4084ba: stan4 i licznik750000 kroków na mapach%10==0, inaczej750.407e88..407ef5: Dead, odliczenie,415460 przy zerze, losowy kierunek, stan6/licznik100 i skasowanie kontaktu.41547a..4154b7 przywraca pozycję startową i pełne HP.407f09..407f43 w stanie6 kasuje kontakt, odlicza i dopiero przy zerze przechodzi do0. Port odtwarza te fazy, przerywa poprzedni cast/pending teleport i zachowuje pełne100 kroków na wejściu.

Długi licznik10000s jest odliczany z resztą precyzji w istniejącym flapClock (dla typu12 wcześniej nieużywane).75 kroków to jedna sekunda, bez systematycznego błędu float. Zapis pozostajev21, walidacja limitu długiej śmierci rozszerzona tylko na potwierdzony typ12. Starszy zapis martwego licza z respawnTime0 nie zawiera czasu i nie pozwala go odzyskać.

- Pełny PC PASS880000 kroków/55 map: [log](b17-lich-return-desktop.txt). BossTest: oba numery map, anulowanie ataku, precyzja75 kroków, plik i reszta precyzji, limity, powrót/spawn/800HP, pełna nieaktywność100, brak ruchu/kontaktu i granica ostatniego kroku.
- Huawei204 PASS bez FAIL/Exception: zabicie na prawdziwej mapie50,1s odliczenia, zapis/odtworzenie, przyspieszony koniec licznika i powrót oraz granica kontaktu; dodatkowo zapis kontrolowanego obrazu. [Log](huawei-037-b17-lich-return-device-tests.txt). Pierwszą próbę przerwał poprawny walidator zapisu, bo scena miała sztuczną ochronę100s; poprawiono fixture na2s i ponowiono cały runner. Silnika z tego powodu nie zmieniano.
- ReachReport42/55: [log](b17-lich-return-reach.txt).
- W widoku nieaktywny licz zachowuje Dead zamiast Walk. Obejrzano kontrolowany obraz Huawei: brak dużego sprite'a żywego licza w fazie powrotu, HUD i otoczenie poprawne; prototypowy pasek pełnego HP pozostaje widoczny. PNG lokalny/ignorowany. To View/Canvas przydt0, nie ręczna walka.
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-b17-lich-return.apk, manifest0.37.0/zapisv21. SHA256 `D69517E1E42FC8ECC080C0B0DDB172809559803DC76108B80306E05F6CB40044`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, bez oryginalnych zasobów. Starsze APK zachowano.

B-17 nadal częściowe: dokładna wybrana ANM/licznik, efekty/cząsteczki/audio i ręczne porównanie. Wywołania445340 po śmierci nie uznano bez dowodu za otwarcie wyjścia; B-18 nadal otwarte. Obecna reguła drzwi w porcie nadal sprawdza wszystkich żywych przeciwników na mapie i wymaga osobnej weryfikacji.
