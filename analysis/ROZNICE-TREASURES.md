# Back for Treasures: różnice względem części pierwszej

Pierwszy przegląd, 2026-12-22. Źródło: `Gnomes.exe` tej gry (SHA-256 zaczyna się od `6e89e88a`), dekompilacja lokalna: 2391 funkcji bez błędów. Adresy dotyczą tego programu, chyba że napisano inaczej. Kodu nie publikujemy.

## Takie same (tabele porównane bajt po bajcie)

| Co | Część pierwsza | Ta gra |
|---|---|---|
| Koszty i opóźnienia czarów pierwszego bohatera | `0x49e400` | `0x4ba588` |
| Koszty i opóźnienia czarów drugiego bohatera | `0x49e4c8` | `0x4ba630` |
| Zdrowie postaci 1–12 | `0x49ebd8` | `0x4b87f8` |
| Kafle drzwi | `0x49edfc` | `0x4b8904` |
| Obrażenia, zasięg i prędkość pocisków 0–27 | `0x49e0e8` | `0x4b80c8` |
| Punkty za przedmioty, poza typem 39 | `0x49f258` | `0x4b8c98` |

Nazwy i numery postaci 1–12 też są te same. Energia z kryształów, leczenie 5/10/2 i zamrożenie na 500 taktów są takie same (`0x40ba60`). Zmiana nazw przedmiotów przy wczytywaniu mapy jest taka sama (`0x40af30`).

## Inne

| Co | Część pierwsza | Ta gra | Adres |
|---|---|---|---|
| Liczba map | 50, koniec przy 51 | 100, koniec przy 101 | `0x40b680` |
| Mapy z bossem | co 10 | co 20: robak 20, pająk 40, minotaur 60, żywiołak 80, lisz 100 | `0x40a350`, dane map |
| Przedmiot 39 | 1 punkt | 10 punktów | `0x4b8c98` |
| Przedmiot 51 (życie) | dodaje życie | dodaje życie i leczy do pełna | `0x40ba60` |
| Pociski 28–31 | brak | cztery nowe, obrażenia 12, 12, 3, 10 | `0x4b80c8` |
| Postacie 13–15 | brak | dwaj bohaterowie „bonus” i bałwan-boss; bałwana nie ma na żadnej mapie ani w plikach | `0x4b85f8` |

## Nowe wartości w mapach

- Bity 26 i 28 w polu 4 komórki nic nie znaczą: program zeruje to pole przy wczytywaniu (`0x40af30`).
- Przedmioty 12, 14, 17, 18 i 19 mają punkty w tabeli i nie mają innego działania.
- Przedmioty 143, 174 i 188 występują po jednym razie (mapy 82, 14 i 16) i dają 0 punktów.

## Do ustalenia

- Rodzaje kafli 6 i 54: czy to tylko grafika.
- Skąd gra uruchamia mapy 1001–1005 i jaką rolę mają w nich bohaterowie „bonus”.
- Zachowanie stworów i bossów, ruch, skok, woda, windy: funkcje są inaczej skompilowane, więc trzeba je porównać pojedynczo.
- Ruch pocisków 28–31 i to, kto ich używa.
