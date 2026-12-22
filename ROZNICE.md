# Różnice względem oryginału

Oryginał to `Gnomes.exe` dla Windows. Lista obejmuje świadome wybory portu. Nie wyklucza różnic, których jeszcze nikt nie zauważył: nie było porównania obok siebie z oryginałem.

## Obraz i sterowanie

- Widok ma 960x540 zamiast 640x480, więc widać większą część mapy. Mechanizmy zależne od widoku (np. ruch wind i sople licza) używają tego rozmiaru.
- Sakiewka, głowa z numerem mapy i kamienie-klucze są u góry, bo dolne rogi zajmują przyciski.
- Sterowanie dotykowe, jego ustawienia i okno wpisywania imienia należą do portu.
- Obsługa pada, układ klawiszy, wolniejsze tempo gry i wybór języka należą do portu. Teksty z danych gry zostają bez zmian.
- Menu ma dodatkowe pozycje: „Graj dalej” i stronę OPTIONS z importem, dźwiękiem, sterowaniem, eksploracją map i przeglądarką grafik.
- Postacie, pociski, windy i kamera są rysowane między dwoma ostatnimi krokami gry, najwyżej o jeden krok (13 ms) później. Oryginał pokazuje same kroki.

## Zapis

- Oryginał zapisuje tylko hasła. Port dodatkowo zapisuje pełny stan gry przy wyjściu, przejściu w tło i zmianie mapy.
- Zapis w wersji 1 na mapie z windami jest odrzucany z prośbą o rozpoczęcie mapy od nowa.
- W zapisach w wersjach 1–14 martwy zwykły wróg wraca po pełnym czasie odrodzenia.

## Rozgrywka i tempo

- Logika działa ze stałą częstotliwością 75 kroków na sekundę. W oryginale tempo zależało też od ustawień i komputera.
- Podczas animacji śmierci bohatera świat stoi.
- Port sprawdza śmierć w każdym stanie bohatera, a EXE tylko na ziemi.
- Losowość pochodzi z innego generatora, więc te same sytuacje potoczą się inaczej.

## Grafika i dźwięk

- Wojownik atakujący w powietrzu w lewo ma klatki z ataku na ziemi. EXE wylicza wtedy fragment poza arkuszem.
- Skrócone pozy niektórych czarów (`0x40b940`) nie są odtworzone.
- Smugi cząsteczek powstają w kroku gry, a nie przy rysowaniu, i nie są zapisywane.
- Jednocześnie gra najwyżej 24 dźwięki łącznie. Oryginał ma tylko limity na próbkę.
- Muzykę IT odtwarza własny kod, nie `mpp.dll`.
- Tempo ekranu zakończenia przyjęto takie jak w grze.

## Niepotwierdzone

- Przejście map sprawdził automat bez wrogów. Walki po drodze nie są w tym dowodzie.
- Kampania nie została przegrana ręcznie od początku do końca.
