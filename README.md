# Brave Open Dwarves (Android) 0.50

Nowy silnik gry Brave Dwarves na Androida. Do gry potrzebny jest własny plik `Gnomes.dat` z wersji dla Windows. Ani repozytorium, ani APK nie zawierają grafik, dźwięków, poziomów i programów oryginału.

> **SLOP PORT.** Kod powstał w całości z pomocą AI (Claude Code). To eksperyment, nie projekt oficjalny ani powiązany z twórcami Brave Dwarves. Kampania nie została jeszcze przegrana ręcznie od początku do końca.

## Instalacja i import danych

Wymagany jest Android 5.0 lub nowszy.

1. Pobierz APK ze strony [Releases](https://github.com/SlopPort/brave-open-dwarves/releases) i zainstaluj.
2. Skopiuj `Gnomes.dat` z folderu zainstalowanej gry na telefon, np. do Pobranych.
3. Uruchom aplikację, wybierz **WYBIERZ GNOMES.DAT** i wskaż plik.
4. Po sprawdzeniu pliku otworzy się ekran tytułowy.

Aplikacja kopiuje plik do swojej prywatnej pamięci. Nie używa internetu ani dostępu do całej pamięci telefonu. Kopię usuniesz w OPTIONS → **USUŃ ZAIMPORTOWANE PLIKI GRY**; zapis i wyniki zostaną.

Sprawdzone wydanie `Gnomes.dat` ma 4 562 788 bajtów i 244 zasoby. Inne mogą nie działać.

| Komunikat | Co zrobić |
|---|---|
| Nie można zaimportować tego pliku | Skopiuj `Gnomes.dat` jeszcze raz i sprawdź, czy pochodzi z pierwszej części gry |
| Za mało wolnego miejsca | Zwolnij miejsce i powtórz import |

## Sterowanie

Dotyk, pad albo klawiatura:

| Czynność | Pad | Klawiatura |
|---|---|---|
| Ruch | krzyżak, lewa gałka | strzałki |
| Skok | A | spacja |
| Atak | X, R1, R2 | Ctrl |
| Wybór broni | Y, L1 | Tab |
| Pauza | Start | Esc |
| W menu | A wybiera, B wraca | Enter wybiera, Esc wraca |

- Strzałki: ruch i drabiny. SKOK: dłuższe przytrzymanie daje wyższy skok. ATAK: czar albo broń.
- Kula w lewym górnym rogu otwiera wybór czaru. Przycisk pauzy jest po prawej u góry.
- Rozmiar, widoczność, kontrast i stronę przycisków oraz tempo gry ustawisz w OPTIONS → STEROWANIE.
- Język (polski albo angielski) zmienisz w OPTIONS.
- Gra zapisuje się sama przy wyjściu do menu i przejściu w tło.

## Co działa

- 50 map kampanii i 5 dodatkowych, obaj bohaterowie, wszystkie czary i ataki, zwykli wrogowie i pięciu bossów.
- Muzyka, dźwięki, efekty, menu, pomoc, wyniki, hasła i zakończenie.
- Automat przeszedł bez wrogów wszystkie 55 map.
- 60 kl./s na Huawei P9 Lite na czterech mapach z największą liczbą wrogów.

Różnice względem oryginału: [ROZNICE.md](ROZNICE.md). Zmiany: [CHANGELOG.md](CHANGELOG.md). Plan: [TODO-1.0.md](TODO-1.0.md).

## Budowanie i testy

Windows, Android SDK 35 z build-tools 35.0.0 i JDK z Android Studio. Budowanie niczego nie pobiera.

```powershell
.\build.ps1
```

Testy na komputerze wymagają JDK 8 i `Gnomes.dat` w folderze projektu:

```powershell
.\test-all.ps1
```

Testy na telefonie wymagają wcześniejszego importu danych:

```powershell
.\build-device-tests.ps1
adb install -r build\Brave-Open-Dwarves-tests.apk
adb shell am instrument -w org.braveopendwarves.tests/org.braveopendwarves.DeviceTestRunner
```

Nie przerywaj testu na telefonie, bo dopiero na końcu przywraca on zapis gry.

Pierwsze budowanie tworzy klucz podpisu w `build`. Możesz przenieść go poza projekt i wpisać jego ścieżkę do pliku `keystore.local`. Zrób kopię klucza: bez niego nie wydasz aktualizacji.

## Następne gry

Plany obsługi kolejnych części: [Back for Treasures](TODO-TREASURES.md) i [Brave Dwarves 2](TODO-BD2.md). Back for Treasures jest na etapie próbnym: aplikacja rozpoznaje jej `Gnomes.dat`, pokazuje mapy, bohaterów, stwory i bossów i ma dla niej osobny zapis. Ma też muzykę i ekrany w układzie oryginału. Nikt nie przeszedł jej jeszcze w całości. Brave Dwarves 2 jest na wcześniejszym etapie: można chodzić po jej krainach, walczyć, kupować w sklepie i wracać do zapisanej gry, ale nie ma jeszcze pomocy, tabeli wyników ani zakończenia. Nikt nie przeszedł jej jeszcze w całości.

## Pochodzenie i licencja

Nowy kod jest na licencji [MIT](LICENSE). Licencja nie obejmuje Brave Dwarves ani jej zasobów.

Zachowanie gry odtworzono przez analizę plików danych i programu dla Windows. Opis ustaleń jest w [analysis/FORMAT.md](analysis/FORMAT.md) i zawiera adresy oraz stałe, bez zdekompilowanego kodu. Czytnik archiwum napisano od nowa; punktem odniesienia był [BraveDwarves2.DATTool](https://github.com/ermaccer/BraveDwarves2.DATTool). Do analizy użyto [REA](https://github.com/morluto/rea).
