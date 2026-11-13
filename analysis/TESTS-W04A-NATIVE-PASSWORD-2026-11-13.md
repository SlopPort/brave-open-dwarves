# W-04a: czytnik oryginalnych slotów haseł (część W-04)

## Ustalenia EXE

4180b0..418107 zamienia pięć cyfr na liczbę, następnie41812d..418153 skanuje9999 rekordów20B. Dopasowanie wymaga niezerowego słowa+12 i zgodności hasła w+14. Pierwszy pasujący rekord wygrywa.418159..41817c interpretuje bit0x80 słowa+0 jako postać1(mag); bez niego postać7(wojownik).41820f..41821b odtwarza życia z dolnych7 bitów. Słowo+2 oznacza mapę; bajty+4..7 energię, +8..11 poziomy umiejętności (4181a3..41820b).41821d..418230 tworzy kopię checkpointu; wybór ataku resetowany do0/1 w418231..418245.

418372..4183d9 tworzy tabelę199980B i numery10000..19998.4183df..41845e wykonuje1000000 zamian losowych par kodów.418460..41847d ustawia nagłówek:count9999 w+18,kod0 w+14,next1 w+16. Hasło jest zatem kluczem do lokalnej permutacji, nie uniwersalnym kodowaniem stanu. Przeniesienie samych cyfr bez tabeli nie odtwarza checkpointu.

4184a0 zapisuje `dwarves.sav`(ciąg49ea30), tytuł `Brave Dwarves save games`(48f734), zasób `slots`(49ea3c), długość20*header.count i tryb2(4184ca..4184e9). Formatowanie numeru417fcf używa `%d`(48f730); kody przypisane do rekordów mają pięć cyfr.

## Implementacja i prawdziwy plik

NativePasswordSlots odczytuje nagłówek i rekordy, wyszukuje pierwsze aktywne dopasowanie, zachowuje bajty nieznanych pól i zwraca kopie tablic. Sprawdza dokładny rozmiar199980, count9999 i next1..9998. Nie nadaje niezbadanym polom znaczenia i nie przywraca sesji.

Oryginalny lokalny `dwarves.sav`: kontener29854B, jeden zasób `slots`, rozpakowane199980B, next67,67 aktywnych rekordów. Odczyt i wyszukanie aktywnych kodów sprawdzono bez zapisywania kodów w raporcie ani zmiany oryginału. Plik nie trafia doGit/APK.

Kontener ma sygnaturę `GameOverGames' Resource File`, rekordtag0, pole+20=2 i wersję3,0,0,1,0,0. `Gnomes.dat` ma inną sygnaturę `GaveOverGames' Resource File` oraz tag0x1420a0. Dodano odrębny profil w GogArchive dostępny przez NativePasswordSlots.read(File): wymaga tytułu zapisu, jednego zasobu i właściwego tagu/trybu. Domyślny import danych gry nie akceptuje pliku zapisu. Oba profile zachowują sprawdzanie zakresów, nazw i zlib.

## Dowody testów

- NativePasswordTest: literalny rekord o ustalonych offsetach, flaga postaci/życia, cztery energie/poziomy, nieaktywne i powtórzone kody, pierwszeństwo, unsigned bajty, zależność kodu od lokalnej tabeli, zachowanie nieznanych bajtów i odrzucanie nieprawidłowego nagłówka/rozmiaru.
- [Prawdziwy plik na PC](w04a-native-password-local.txt): odczyt wszystkich aktywnych kodów, porównanie bajtów pliku przed/po i odrzucenie zapisu przez domyślny profil archiwum gry.
- [Huawei293 PASS](huawei-037-w04a-native-password-device-tests.txt), bez FAIL/Exception: trzy nowe grupy dotyczą rekordu, błędnego nagłówka/kodu oraz rzeczywistego kontenera. Kopia testowa na telefonie usunięta po teście. Prywatny checkpoint aplikacji chroniony przez runner.
- [Pełny zestaw PC](w04a-native-password-desktop.txt): PASS880000 kroków/55 map, testy archiwum (w tym19 odrzuconych danych), zapisu i bossów.
- [ReachReport42/55](w04a-native-password-reach.txt), model przybliżony bez zmiany reguł gry.
- APK:`dist/Brave-Open-Dwarves-0.37-w04a-password-reader.apk`, manifest0.37.0/zapisv25. SHA256:`B5F0C8EF94A4151BF28F9296B211CCC72EABD93ADA85695BFAC4F8EE3CB627F7`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest,dex,trzy wpisy podpisu. Brak oryginalnych zasobów i zapisu gry; wcześniejsze APK zachowane.

## Otwarte

W-04 nieukończone: UI/import pliku i wpisanie hasła, walidacja semantyczna danych przed ich zastosowaniem, odtworzenie checkpointu na początku mapy z odpowiednimi życiami/ekwipunkiem oraz tworzenie/zapis nowej tabeli i ekran przedmiotu34. Nowy czytnik jest warstwą danych; przedmiot34 nadal nie jest zbierany. Nie oznacza zgodności całego natywnego systemu zapisów ani ukończenia0.38.
