# Brave Dwarves 2: plan

Stan na 2026-12-22. Druga część to inna gra na tym samym formacie archiwum: krainy z ekranów, sklep, bronie i stwory opisane w plikach tekstowych.

## Etap 1: dane

- [x] T-01 Wydobyć `BD2.dat` z instalatora bez uruchamiania go
- [x] T-02 Czytnik archiwum i ekranów, test na wszystkich ekranach (`Bd2RoomTest`)
- [ ] T-03 Grafiki BMP i JPEG z maską
- [ ] T-04 Pliki `.ini` i `.anm`: elementy, stwory, bronie, przedmioty
- [ ] T-05 Znaczenie nieustalonych pól ekranu

## Etap 2: podgląd na telefonie

- [ ] T-06 Import `BD2.dat` obok `Gnomes.dat`
- [ ] T-07 Rysowanie ekranów, światła i przechodzenie między nimi

## Etap 3: gra

- [ ] T-08 Bohater: chodzenie, skok, schody, drabiny, kolizje
- [ ] T-09 Przedmioty, klucze, punkty, sklep
- [ ] T-10 Bronie i stwory
- [ ] T-11 Bossowie, przejścia między krainami, zapis
- [ ] T-12 Muzyka MO3 i dźwięki OGG

## Ryzyka

- Program dwójki jest spakowany, więc jego kodu nie widać tak jak w części pierwszej. Bez niego fizykę trzeba dobierać przez porównanie z działającą grą.
- MO3 to inny format muzyki niż IT i wymaga osobnego odtwarzacza.
- Instalator `.exe` nie jest wygodny na telefonie: gracz musi najpierw zainstalować grę na komputerze i skopiować `BD2.dat`.

## Back for Treasures

Osobna gra na silniku zbliżonym do części pierwszej: 50 map w tym samym formacie i niespakowany program. Port byłby łatwiejszy niż dwójki.
