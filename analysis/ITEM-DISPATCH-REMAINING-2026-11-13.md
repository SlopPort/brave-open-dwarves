# Pozostałe przedmioty: dyspozytor i zależności

Analiza lokalnego Gnomes.exe i istniejącego odczytu REA. Nie dodano obsługi nieustalonych efektów ani nie ponawiano bramek PC/Huawei.

Typ1..68:41630e..416331 oblicza typ-1, odczytuje bajt416684 i adres416640. Przed efektem4162da wywołuje42eba0;42ebb1 odczytuje punkty49f258[type],4162e2..4162ee dodaje je do struktury4a89f8+4. Na końcu4165fb..4165fe zeruje typ zebranego obiektu.

| Typy | Cel | Potwierdzona operacja EXE | Zależność portu |
|---|---|---|---|
|9,10,11|416392|Zapisuje sam typ jako bajt do4a89f8+1b|Wspólny ekwipunek i użycie pola; nie ustalono pełnej semantyki|
|20|4163e3|Ustawia4b0d74=500|Wykonane W-24, zapisv25|
|34|41634c|Wywołuje417ef0|Oryginalne rekordy/hasła i ekran potwierdzenia|
|51|416338|Zwiększa int32 przy4a89f8+0 o1|System żyć, powrotu po śmierci i checkpointu|
|52,53,54|4163a0|Zapisuje sam typ jako bajt do4a89f8+1a|Drugie pole wspólnego ekwipunku i jego użycie|

Nie wolno uznać samych zapisów bajtów za pełną obsługę przedmiotów. Ta analiza nie dowodzi ich wpływu na obrażenia/ruch; nazwy wyposażenia wymagają osobnego potwierdzenia.

## Typ34

417f07 ustawia globalny stan4b0464=2.417f18..417f30 indeksuje rekord20B za nagłówkiem4b0c7c przez słowo+10.417f33..417fc4 zapisuje pola rekordu z bufora4a6a78 (kopii stanu), bieżący numer mapy4b046c i informację o postaci4b0468.417fc7..41800f formatuje numer rekordu do4b0d50 i zamienia pięć cyfr ASCII na wartości0..9.418011..41803f zwiększa licznik, zawija9999 do1;418045 wywołuje4184a0. Pełny format rekordu i funkcja4184a0 nadal do analizy.

4155e4..4155ed kieruje stan2 do418060. Ta funkcja aktualizuje windy413f20, odlicza czas4b10d8 i czeka na wejście42e9c0;418083 wymaga czasu>75 przed powrotem do stanu0.422442 filtruje osobne rysowanie dla stanu2. Zatem typ34 nie jest zwykłą punktową znajdźką ani dowodem natychmiastowego przejścia mapy. Nie zastępować tej mechaniki samym autosave bieżącej sesji.

## Licznik typu51 a śmierć

4156eb sprawdza brak przejścia mapy4b0440; w tej ścieżce4156f4..4156fd zmniejsza licznik przy4a6a78, czyli kopii checkpointu.415735..415748 kopiuje51B z4a6a78 do4a89f8, a41572d/415749..41574c zachowuje bieżący wynik. Samo dodanie pola lives i odjęcie przy dowolnym retry nie odtworzy tych reguł. Należy jeszcze ustalić synchronizację dodatkowego życia z checkpointem, inicjalizację i warunek końca gry.

## Korekta TODO

W-03 (typ20) został wykonany jako W-24. W-08 błędnie nazywa4163f1 zegarem: pod tym adresem jest odczyt uchwytu dźwięku4a66f8 w gałęzi zatrzymania czasu. Właściwy zegar to4b0d74 i został zaimplementowany w W-24; dźwięk pozostaje otwarty.

Najbliższy krok dla wyposażenia: prześledzić użycie pól+1a/+1b i ich serializację do rekordów/odtwarzanie; dla34:4184a0 i pełny format rekordu; dla51: inicjalizacja/koniec gry oraz synchronizacja obu kopii stanu. Ostatni sprawdzony APK pozostaje0.37-w24-time-stop, PC880000 PASS, Huawei290/290, Reach42/55. Te wyniki należą do poprzedniej zmiany i nie są nowym testem tej analizy.
