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

## Ruch bohaterów

Obaj bohaterowie mają 40×60 pikseli (w części pierwszej 70×75 i 80×75). Wzory są te same: ściana 3/8 szerokości od środka, podłoga 1/8, zetknięcie 1/4 szerokości i 1/4 wysokości.

| Co | Część pierwsza | Ta gra | Adres |
|---|---|---|---|
| W górę i w dół, pierwszy bohater | 4, w wodzie 2 | zawsze 5 | `0x41e030`, `0x41e120` |
| W górę i w dół, drugi bohater | 4, w wodzie 2 | 5, w wodzie 3 | `0x41f220`, `0x41f320` |
| W bok podczas wznoszenia, pierwszy bohater | 3, w wodzie 2 | 4, w wodzie 3; ścianę sprawdza o piksel bliżej | `0x41e030` |
| Atak zatrzymuje chód | tylko drugiego bohatera, póki trzyma przycisk | obu: 15 i 25 taktów | `0x41db90`, `0x41eb20` |
| Zamach drugiego bohatera | 19 taktów | 24 takty | `0x41e7b0` |
| Początek czaru | różne miejsca | 20 pikseli od środka, wysokość według czaru | `0x41d630`, `0x41e7b0` |

Chód, drabiny, długość skoku, topienie się, tarcza, odrzut i ochrona po trafieniu są takie same.

## Stwory i bossowie

Czasy w taktach (75 na sekundę).

| Stwór | Część pierwsza | Ta gra |
|---|---|---|
| Robak | wraca po 750 | wraca po 900 |
| Nietoperz | wraca po 1125 | wraca po 1350 |
| Szkielet | 92×105, wraca po 1125 | 76×105, wraca po 1350 |
| Minoszkielet | 96×90, stoi przy ścianie 75, wraca po 1125 | 68×110, stoi 150, wraca po 1350 |
| Pełzacz | atak 79, wraca po 600 | atak 29, wraca po 750 |
| Pająk | chodzi 4 | chodzi 2 |
| Boss robak | atak 79, strzela pociskiem 25 | atak 29, rzuca głazem (pocisk 11); ciało 140×130 |
| Bossowie 10–12 | zetknięcie o szerokości 106 | zetknięcie o szerokości ciała |

Minotaur, żywiołak i lisz walczą tak samo. Rozmiar pocisku to rozmiar jego obrazu (`0x4032c0`, `0x402560`). Energia zeruje się na mapach 1, 21, 41, 61 i 81 (`0x40af30`), pasek bossa jest na mapach co 20 (`0x4106b0`).

## Nowe wartości w mapach

- Bity 26 i 28 w polu 4 komórki nic nie znaczą: program zeruje to pole przy wczytywaniu (`0x40af30`).
- Przedmioty 12, 14, 17, 18 i 19 mają punkty w tabeli i nie mają innego działania.
- Przedmioty 143, 174 i 188 występują po jednym razie (mapy 82, 14 i 16) i dają 0 punktów.

## Do ustalenia

- Rodzaje kafli 6 i 54: czy to tylko grafika.
- Skąd gra uruchamia mapy 1001–1005 i jaką rolę mają w nich bohaterowie „bonus”.
- Dokładny czas wyrastania robaka z ziemi (wpisane 80 taktów bez ponownego odczytu).
- Rozmiar pocisku 4 (bez obrazu; przyjęty z części pierwszej) i liczba pokoleń fali (pocisk 24).
- Ruch pocisków 28–31 i to, kto ich używa.
- Układ menu, pomocy i wyników: obrazy są z gry, a położenie napisów jest wyborem portu.
