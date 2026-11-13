# W-04b: walidacja natywnego startu i zależności odtwarzania

NativePasswordSlots.Slot.levelIndex(List) sprawdza dane przed użyciem w sesji: energie<=100, odblokowanie podstawowego ataku postaci i obecność właściwej mapy w rzeczywistej liście. Zwraca indeks według numeru/nazwy, nie zakłada numerMapy-1. Uwzględnia wielkość liter i separatory Windows. Nie zmienia sesji ani pliku. Nieprawidłowych wartości nie przycina.

Limity energii i odblokowania są warunkami bieżącego portu (zgodnymi z RunState), nie nowym odkryciem walidacji w EXE. Surowy czytnik nadal zachowuje unsigned bajty i wszystkie rekordy; dane niepasujące do portu można odczytać, ale nie zakwalifikować do uruchomienia. Nie jest to jeszcze odtwarzanie sesji ani UI hasła.

- [Prawdziwy plik PC](w04b-password-validation-local.txt):67 aktywnych rekordów,65 spełnia warunki portu. Przy oddzielnym sprawdzeniu odrzucono jeden za energię>100 i jeden za brak podstawowego poziomu umiejętności; w danych występuje też rekord mapy0. Nie oznaczamy tych rekordów automatycznie jako uszkodzonych w oryginale. Nie zapisano kodów haseł w raporcie. Bajty źródła przed/po identyczne.
- Testy syntetyczne: poprawne rozpoznanie mapy30 na indeksie1 niestandardowej listy, odrzucenie nieistniejącej mapy, energii255 i zerowego poziomu podstawowego ataku. Dotychczasowe testy układu rekordów pozostają zielone.
- [Pełny PC PASS880000 kroków/55 map](w04b-password-validation-desktop.txt).
- [Huawei294 PASS](huawei-037-w04b-password-validation-device-tests.txt), bez FAIL/Exception. Nowa grupa sprawdza właściwy indeks mapy i odrzucenie pustej listy. Ponowiono odczyt rzeczywistej kopii dwarves.sav; kopia testowa usunięta po teście.
- Reguły rozgrywki bez zmiany; ostatni ReachReport42/55 z W-04a, nie ponawiano go w tym etapie.
- APK zachowany/zainstalowany:`dist/Brave-Open-Dwarves-0.37-w04b-password-validation.apk`, manifest0.37.0/zapisv25. SHA256:`730D9AA7BCBE418BD2450E22BD68BC7C1807131D2FFF2188DAB02D18A6915942`. Podpisy v1/v2/v3 poprawne; ZIP tylko manifest,dex,trzy wpisy podpisu, bez oryginalnych zasobów i zapisu. Wcześniejsze APK zachowane.

## Nowe ustalenia dla odtwarzania

EXE411f92 inicjalizuje licznik zapasowych żyć na3;411f9b ustawia inne pole+8 na50000 (próg/rola w punktacji wymaga dalszej analizy).411fab..411fbe inicjalizuje maga:podstawowa umiejętność1,energia25,wybór0;411fc9..411fd9 wojownika:kanał1/25/wybór1.

412ca2..412d24 resetuje energie/poziomy i wybór na mapach o numerze%10==1.412d47..412d5a kopiuje51B bieżącego stanu do osobnego checkpointu4a6a78. Śmierć przy braku przejścia mapy4156eb:4156f4..4156fd zmniejsza licznik w KOPII checkpointu,415735..415748 przywraca51B do bieżącej struktury;41572d/415749..41574c zachowuje aktualny wynik.41757a..417583 ustawia koniec gry, gdy bieżący licznik<=0. Zatem0 zapasowych żyć nie jest samym zerowym HP: bieżąca próba może nadal trwać; kolejna śmierć nie daje dalszego powrotu.

Odtwarzanie hasła41817c wywołuje inicjalizację postaci i mapy411e90, a dopiero potem4181a3..41821b nadpisuje energie/poziomy/życia z rekordu.41821d..418230 kopiuje odtworzony stan do checkpointu. Nie wolno wykonać resetu rozdziału po zastosowaniu wartości z hasła.

## Nadal otwarte

Przed podłączeniem hasła do GameSession należy wdrożyć zapasowe życia, osobny początkowy checkpoint ekwipunku i właściwy powrót po śmierci, wraz z nową wersją zapisu portu. Aktualny PONÓW ładuje mapę od nowa bez tego modelu. Sam import mapy i energii z pominięciem tych pól byłby niepełnym odtworzeniem. W-04 i W-05 pozostają otwarte; W-04b zamyka tylko walidację. UI importu/wpisania hasła, generowanie/zapis rekordów i działanie przedmiotu34 również pozostają otwarte.
