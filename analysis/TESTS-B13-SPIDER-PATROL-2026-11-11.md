# B-13: patrol pająka bez prototypowej grawitacji

EXE `0x409244..0x40927a`, `0x40930f..0x409345`: krok4px po sondzie boku(arg4) i parze podłoża±32; inaczej natychmiastowy zwrot. Funkcja nie ma pionowego spadania/stanu3.

- PC: pełny test-all PASS, 880000 kroków/55 map. Testy braku grawitacji, pary sond wykrywającej lukę, flagi platformy, położenia sondy3/8W i kolejnych zwrotów bez zwłoki. [Wynik](b13-spider-patrol-desktop.txt).
- Po samej zmianie prywatnej nazwy helpera przekompilowano data i ponowiono cały BossTest: PASS. [Wynik](b13-spider-patrol-boundaries.txt). Reguły nie zmieniały się po pełnym test-all.
- ReachReport42/55. [Wynik](b13-spider-patrol-reach.txt).
- Huawei157 PASS /0 FAIL, trzy nowe sprawdzenia luki, flagi platformy i stałego y mimo braku podłoża. [Wynik](huawei-037-b13-spider-patrol-device-tests.txt). Fixture kontroluje komórki w pamięci mapy30; bez ręcznej walki.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b13-spider-patrol.apk`, manifest0.37.0. SHA256 `D031DEA01D7D8772F6AD526A4179A8150981D6EA3D0A89BD678A0458377B755F`; podpisy v1/v2/v3; ZIP tylko manifest/dex/podpisy bez oryginalnych danych. Zapis nadal v18.

B-13 nadal częściowe: stałe W/H186x122 wymagają zastąpienia klatkami ANM, fazy wyboru/wystrzału i efekty pozostają do odtworzenia. Brak ręcznego porównania.
