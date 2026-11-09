# Brave Open Dwarves: droga do 1.0

Stan: 0.33, commit `009a1f6`, wypchniÄ™ty jako SlopPort. Testy desktopowe i fuzz (880 000 krokĂłw) przechodzÄ…, Huawei 98/98.
Identyfikatory zadaĹ„ (np. `F-03`) sĹ‚uĹĽÄ… do commitĂłw i raportĂłw.

## Definicja 1.0

- [ ] Kampania 1â€“50 przechodzi siÄ™ rÄ™cznie od poczÄ…tku do koĹ„ca
- [ ] KaĹĽda mechanika uĹĽyta w mapach dziaĹ‚a albo jest wypisana w README jako rĂłĹĽnica
- [ ] Muzyka, wszystkie dĹşwiÄ™ki, oryginalne menu, HUD i ekran koĹ„cowy
- [ ] Stabilne 60 FPS na P9 Lite, 30 minut gry bez awarii
- [ ] Zapis z 0.33 dziaĹ‚a w 1.0 albo gra jasno prosi o nowy start
- [ ] APK i repozytorium bez zasobĂłw oryginaĹ‚u i danych osobistych

## Workflow

### Rozmiar zadania

Jedno zadanie to jedna mechanika i jeden commit, najwyĹĽej okoĹ‚o 2 godziny pracy. WiÄ™ksze rozbij przed startem.

### Cykl zadania

1. **WybĂłr:** pierwsze niezrobione zadanie bieĹĽÄ…cej wersji, chyba ĹĽe ma niespeĹ‚nionÄ… zaleĹĽnoĹ›Ä‡.
2. **DowĂłd:** odczytaj funkcjÄ™ z EXE przez `tools` lub REA, zapisz adresy VA i staĹ‚e.
3. **Notatka:** dopisz ustalenia do `analysis/FORMAT.md`, Ĺ‚Ä…cznie z tym, czego nie ustalono.
4. **Test:** dodaj test, ktĂłry nie przechodzi albo opisuje nowe zachowanie.
5. **Kod:** logika w `data/` bez Androida, rysowanie i dotyk tylko w widoku.
6. **Weryfikacja:** `.\test-all.ps1`, a przy zmianie reguĹ‚ gry takĹĽe `tests/ReachReport.java`.
7. **Commit:** `F-03: krĂłtki opis`, autor SlopPort, po zielonych testach.
8. **Odhaczenie:** `[x]` tutaj, z numerem commita.

### Poziomy dowodu

KaĹĽde zadanie koĹ„czy siÄ™ jednym z oznaczeĹ„:

- **EXE:** wartoĹ›Ä‡ i logika odczytane z konkretnych adresĂłw
- **WNIOSEK:** wyprowadzone z ukĹ‚adu kodu, opisane jako wniosek
- **PORT:** wĹ‚asne przybliĹĽenie, koniecznie na liĹ›cie rĂłĹĽnic w README

Nie wolno oznaczaÄ‡ zgadywania jako EXE. MechanikÄ™ bez dowodu blokuj w grze, jak czary 5, 6, 7, 9, 10, 11, albo oznacz jako PORT.

### Bramki

| Bramka | Kiedy | Warunek |
|---|---|---|
| PC | kaĹĽdy commit | `test-all.ps1` zielony |
| Huawei auto | koniec wersji lub zmiana widoku | build, instalacja, `DeviceTestRunner` bez bĹ‚Ä™dĂłw, wynik w `analysis/huawei-<wersja>-device-tests.txt` |
| RÄ™czna | koniec wersji z oznaczeniem [RÄCZNIE] | lista punktĂłw wykonana przez czĹ‚owieka |
| Publikacja | przed `git push` | kontrola: autor SlopPort, brak prawdziwego nazwiska, gmaila, numeru seryjnego i plikĂłw `.pcx/.wav/.dat/.exe/.dll/.apk/.keystore` |

### Wersje i wypychanie

- Koniec wersji: podnieĹ› `versionCode`, `versionName`, domyĹ›lnÄ… wersjÄ™ w `build.ps1` i `tools/package_sources.py`, dopisz `CHANGELOG.md`, zbuduj APK.
- Wypychaj po ukoĹ„czonej wersji lub na proĹ›bÄ™, tylko z konta SlopPort.
- Zapis zmienia format: podnieĹ› wersjÄ™ `RunState`, dodaj migracjÄ™ i test starego zapisu.
- BĹ‚Ä…d znaleziony przy pracy: osobne zadanie `B-xx` w sekcji Bugi, chyba ĹĽe blokuje bieĹĽÄ…ce.
- Zmiana regresji w teĹ›cie: opisz w commicie, dlaczego stare oczekiwanie byĹ‚o bĹ‚Ä™dne.

### Praca rĂłwnolegĹ‚a

NiezaleĹĽne strumienie: dĹşwiÄ™k (`S`), UI (`U`), analiza przedmiotĂłw (`W`). Fizyka (`F`) idzie przed walkÄ… (`C`), AI (`A`) i bossami (`B`), bo wpĹ‚ywa na ich testy.

## Bugi i ryzyka

- [ ] B-01 **Blokada (czÄ™Ĺ›ciowo):** mapa 35 to faĹ‚szywy alarm, mapy 4 i 1005 odpadĹ‚y w raporcie; nierozstrzygniÄ™te 5, 8, 9, 1004
- [x] B-02 Tornado moĹĽe nie znikaÄ‡ po trafieniu w oryginale
- [x] B-03 Trzymany skok na windzie moĹĽe nie mieÄ‡ blokady z `0x40a8fa` (EXE: blokada opcjÄ… `Jump in lift`)

## 0.34: walidacja [RÄCZNIE]

Wymaga B-01 przed dalszÄ… fizykÄ….

- [x] V-01 `DeviceTestRunner` po refaktorze: 98/98
- [ ] V-02 Drganie 75 Hz na ekranie 60 Hz
- [ ] V-03 Skok z przytrzymaniem pod palcem
- [ ] V-04 Klatki `torn_1..4` na ekranie
- [ ] V-05 Sople na ekranie
- [ ] V-06 Klucze na mapie 4
- [ ] V-07 WyjĹ›cie na mapie 8
- [ ] V-08 Mapa 35 od startu do wyjĹ›cia

## 0.35: fizyka [PC]

- [x] F-01 OdczytaÄ‡ uĹĽycie `0x10`, `0x14` przy rysowaniu i ustaliÄ‡ przesuniÄ™cie wzglÄ™dem portu (EXE, `0x420a10`)
- [ ] F-02 PrzejĹ›cie wspĂłĹ‚rzÄ™dnych na Ĺ›rodek x i stopy y w `GameSession` (czÄ™Ĺ›ciowo: przeliczenia `centerX`, `feetY`; pola i zapis jeszcze w starym ukĹ‚adzie)
- [ ] F-03 DostosowaÄ‡ `CombatWorld`, drzwi i przedmioty do wspĂłĹ‚rzÄ™dnych F-02
- [ ] F-04 Migracja pozycji w zapisie po F-02
- [x] F-05 Ponowny odczyt `0x415980`, `0x415ae0`, `0x416060` z peĹ‚nÄ… sondÄ… bocznÄ… (EXE; kolizja z kabinÄ… w F-18)
- [x] F-06 Ponowny odczyt sufitu `0x415c40`, test korytarza dwukafelkowego (EXE)
- [ ] F-07 RozstrzygnÄ…Ä‡ B-01 i uruchomiÄ‡ `ReachReport`
- [x] F-08 Drabina: chwytanie w gĂłrÄ™ `0x40a7f1` (EXE)
- [x] F-09 Drabina: chwytanie w dĂłĹ‚ `0x40a956` (EXE)
- [x] F-10 Drabina: ruch i wyjĹ›cie u gĂłry `0x40ab8b` (EXE)
- [x] F-11 Drabina: ruch boczny i zejĹ›cie `0x40ad36`, `0x415e20` (EXE)
- [x] F-12 Znaczenie bitu `0x10` w `+0x4c` i `0x4b0c80` (EXE)
- [x] F-13 Blokada powtarzania skoku (B-03) (EXE)
- [x] F-14 Drugi bohater: drabina `0x40ca00` (EXE: bez rĂłĹĽnic)
- [x] F-15 Drugi bohater: spadanie `0x40cbfb..0x40cc67` (EXE: bez rĂłĹĽnic, wĹ‚aĹ›ciwa funkcja `0x40cca0`)
- [x] F-16 Winda: podparcie `0x415e90` (EXE)
- [x] F-17 Winda: przenoszenie i wejĹ›cie na kabinÄ™ (EXE)
- [x] F-18 Winda: zgniatanie i kolizje kabiny (EXE; zgniatania nie znaleziono w funkcjach wind)
- [x] F-19 Winda: losowe opĂłĹşnienie startu (EXE, `0x414a17`)
- [x] F-20 Odpychanie: odczyt pĂłl po trafieniu (EXE, `0x40b490`, `0x40b620`)
- [x] F-21 Odpychanie: implementacja i blokada sterowania (EXE, `0x40b620`)
- [x] F-22 Woda: plusk `0x40b7bb` jako zdarzenie (EXE; licznik zdarzeĹ„, bez dĹşwiÄ™ku)
- [ ] F-23 Woda: utrata osĹ‚ony `0x40b84f` (nierozstrzygniÄ™te: czeka na czar osĹ‚ony `+0x3c`)
- [ ] F-24 Stany aktora 0â€“4 w `GameSession` zamiast `climbing` i `rise`
- [x] F-25 Stan skoku w zapisie (zapis v13)
- [x] F-26 `ReachReport`: windy jako poĹ‚Ä…czenia (41/55, model przybliĹĽony)
- [x] F-27 `ReachReport`: drzwi i klucze w kolejnoĹ›ci (42/55; drzwi wyjĹ›cia to jedyna blokada kluczami)
- [ ] F-28 Bramka Huawei auto, wydanie 0.35 (czÄ™Ĺ›ciowo: testy urzÄ…dzenia 98/98 po F-27; wydanie czeka na F-02, F-03, F-04, F-24)

## 0.36: walka bohaterĂłw [PC]

ZaleĹĽy od F-02.

- [x] C-01 Rekord pocisku w `CombatWorld`: dane z tabeli `0x49e0e8` zamiast warunkĂłw w konstruktorze
- [x] C-02 Test tabeli typĂłw 1â€“27
- [x] C-03 WspĂłlne pole `0x18`, odejmowanie zasiÄ™gu i wygasanie `0x405a00`
- [x] C-04 Odczyt kolizji pociskĂłw `0x4054d0`
- [x] C-05 Przebijanie celĂłw i B-02
- [x] C-06 Odczyt licznika przerwy: `0x32`, `0x4a6250`, `0x40af10`
- [x] C-07 Przeliczenie przerw 25/25/19/6 wzglÄ™dem tabeli
- [ ] C-08 Czar 5: odczyt tabel `0x49e388`, `0x49e3a8`
- [ ] C-09 Czar 5: klatki `mis_*` i trzy strzaĹ‚y
- [ ] C-10 Czar 6: lot typu 7, klatki
- [ ] C-11 Czar 6: efekt trafienia
- [ ] C-12 Czar 7: konstruktor i ruch gĹ‚azu
- [ ] C-13 Czar 7: wybuch `0x405a70`
- [ ] C-14 Czar 9: pole `+0x3c`, licznik i HUD osĹ‚ony
- [ ] C-15 Czar 9: flaga `0x400` w podĹ‚oĹĽu i drugi tryb
- [ ] C-16 Czar 10: orbita typu 13
- [ ] C-17 Czar 10: naprowadzanie i dĹşwiÄ™k
- [ ] C-18 Czar 11: dobĂłr miejsc `0x40be17`
- [ ] C-19 Czar 11: licznik `0x4b0444` i obraĹĽenia
- [ ] C-20 Odczyt tabeli wojownika `0x49e4c8`
- [ ] C-21 Odczyt wykonania ataku `0x40dbc0`
- [ ] C-22 ZasiÄ™g ciosu z typu 4
- [ ] C-23 Ataki wojownika 0, 2, 3
- [ ] C-24 Ataki wojownika 4â€“7
- [ ] C-25 Ataki wojownika 8â€“11
- [ ] C-26 WybĂłr atakĂłw wojownika w sterowaniu
- [ ] C-27 Pociski w locie w zapisie
- [ ] C-28 Timer ataku w zapisie
- [ ] C-29 Fuzz: wszystkie czary i ataki
- [ ] C-30 Bramka Huawei auto, wydanie 0.36

## 0.37: przeciwnicy [PC]

- [ ] A-01 Odczyt wspĂłlnych pĂłl przeciwnika i dyspozytora tabeli `0x49eac0`
- [ ] A-02 Rozmiary typĂłw 2â€“6 z tabeli
- [ ] A-03 Typ 2: ruch
- [ ] A-04 Typ 2: atak
- [ ] A-05 Typ 3: lot `0x4090c0`
- [ ] A-06 Typ 3: atak
- [ ] A-07 Typ 4: ruch
- [ ] A-08 Typ 4: atak
- [ ] A-09 Typ 5: ruch `0x40e810`
- [ ] A-10 Typ 5: rzuty `skel_throw`
- [ ] A-11 Rodzenie szkieletĂłw `0x40def0`
- [ ] A-12 Typ 6: ruch `0x409730` lub `0x409cc0`
- [ ] A-13 Typ 6: strzaĹ‚
- [ ] A-14 ObraĹĽenia kontaktowe wedĹ‚ug typĂłw
- [ ] A-15 Reakcje na trafienie
- [ ] A-16 Animacje stanĂłw
- [ ] A-17 Zapis nowych stanĂłw AI
- [ ] A-18 Bramka Huawei auto, wydanie 0.37

## 0.38: bossowie [PC, RÄCZNIE]

- [ ] B-10 Robak: peĹ‚na maszyna stanĂłw
- [ ] B-11 Minotaur: stan 12 i przywoĹ‚ywanie `0x408c27`
- [ ] B-12 Minotaur: `0x408ef0`, ruch i czasy
- [ ] B-13 PajÄ…k: fazy po pajÄ™czynie
- [ ] B-14 PajÄ…k: Ĺ›mierÄ‡ `DeadSpider`
- [ ] B-15 Ognisty boss: stan specjalny `0x407e60`
- [ ] B-16 Ognisty boss: ruch
- [ ] B-17 Licz: fazy Ĺ›mierci i odrodzenia
- [ ] B-18 Licz: warunek ostatniego wyjĹ›cia
- [ ] B-19 Testy skryptowe wygranej z kaĹĽdym bossem
- [ ] B-20 [RÄCZNIE] Walka z kaĹĽdym z 5 bossĂłw
- [ ] B-21 Wydanie 0.38

## 0.39: Ĺ›wiat i kampania [PC]

- [ ] W-01 Odczyt obsĹ‚ugi przedmiotĂłw `0x4162b0`
- [ ] W-02 Przedmioty 9, 10, 11
- [ ] W-03 Przedmiot 20
- [ ] W-04 Przedmiot 34: hasĹ‚o i punkt kontrolny
- [ ] W-05 Przedmioty 51â€“54
- [ ] W-06 Przedmioty 70, 71, 79, 88
- [ ] W-07 Przedmioty 162 i 182: czy sÄ… bĹ‚Ä™dem danych
- [ ] W-08 Zegar `0x4163f1`
- [ ] W-09 Spis flag komĂłrek na 55 mapach
- [ ] W-10 Flagi bez obsĹ‚ugi: po jednym zadaniu na flagÄ™
- [ ] W-11 GĹ‚azy i puĹ‚apki
- [ ] W-12 Liny i mosty, `Data/Optimizer/*.ini`
- [ ] W-13 `LevelType*.ini`: znaczenie pĂłl
- [ ] W-14 Wpisy Marker typu 1
- [ ] W-15 Wpisy Marker typu 2
- [ ] W-16 Mapy 1001â€“1005: warunki wejĹ›cia
- [ ] W-17 Format `hiscore.dat`
- [ ] W-18 Tabela wynikĂłw
- [ ] W-19 WybĂłr postaci i start kampanii
- [ ] W-20 Tryb deweloperski dla przeĹ‚Ä…czania map i MAPY
- [ ] W-21 Bot przejĹ›cia map bez wrogĂłw, raport blokad
- [ ] W-22 Wydanie 0.39

## 0.40: dĹşwiÄ™k [PC, RÄCZNIE]

- [ ] S-01 `Host.sound(zdarzenie)` i test kolejnoĹ›ci
- [ ] S-02 Ĺadowanie 30 prĂłbek
- [ ] S-03 Parametry `0x4447d0`: gĹ‚oĹ›noĹ›Ä‡, panorama
- [ ] S-04 PÄ™tle `Walk`, `Climb`
- [ ] S-05 DĹşwiÄ™ki ruchu i wody
- [ ] S-06 DĹşwiÄ™ki przedmiotĂłw, drzwi i wind
- [ ] S-07 DĹşwiÄ™ki czarĂłw
- [ ] S-08 DĹşwiÄ™ki przeciwnikĂłw i bossĂłw
- [ ] S-09 Parser IT: nagĹ‚Ăłwek i rozkazy
- [ ] S-10 Parser IT: instrumenty i prĂłbki
- [ ] S-11 Dekompresja IT214/IT215
- [ ] S-12 Dekoder wzorcĂłw
- [ ] S-13 Mikser: interpolacja i gĹ‚oĹ›noĹ›Ä‡
- [ ] S-14 Spis efektĂłw uĹĽytych w 7 utworach
- [ ] S-15 Efekty: po jednym zadaniu na grupÄ™
- [ ] S-16 Render utworĂłw do WAV i test sumy kontrolnej
- [ ] S-17 `AudioTrack` na wÄ…tku tĹ‚a
- [ ] S-18 PodpiÄ™cie `MusicRules`, flaga `0x4b0460`
- [ ] S-19 Muzyka menu i `happy_end.it`
- [ ] S-20 Ustawienia gĹ‚oĹ›noĹ›ci
- [ ] S-21 [RÄCZNIE] OdsĹ‚uch 7 utworĂłw i trzaski
- [ ] S-22 Wydanie 0.40

## 0.41: grafika i UI [PC, RÄCZNIE]

- [ ] U-01 Parser `*.fnt`, `fonts.frm`
- [ ] U-02 Rysowanie oryginalnym fontem
- [ ] U-03 `PANEL.FRM` i `weapanel.frm`
- [ ] U-04 HUD: zdrowie i klucze
- [ ] U-05 HUD: energia i wybrany czar
- [ ] U-06 Loader TGA
- [ ] U-07 Menu gĹ‚Ăłwne
- [ ] U-08 WybĂłr postaci `selectdwarf.tga`
- [ ] U-09 Pomoc `Help/*.txt`
- [ ] U-10 ZakoĹ„czenie `HappyEnd`
- [ ] U-11 Zdarzenia i skala czasu ANM
- [ ] U-12 Animacje bohaterĂłw: walka i czary
- [ ] U-13 Animacje: trafienie i Ĺ›mierÄ‡
- [ ] U-14 Efekty czÄ…steczkowe, efekt 254
- [ ] U-15 Plusk i wybuchy
- [ ] U-16 Ekran wyboru czaru
- [ ] U-17 Przezroczysta nakĹ‚adka sterowania
- [ ] U-18 UkĹ‚ad przyciskĂłw w ustawieniach
- [ ] U-19 UsuniÄ™cie demo `GameView`
- [ ] U-20 [RÄCZNIE] CzytelnoĹ›Ä‡ i dotyk
- [ ] U-21 Wydanie 0.41

## 0.42: niezawodnoĹ›Ä‡ [PC, RÄCZNIE]

- [x] R-01 Fuzz 55 map z losowym wejĹ›ciem
- [x] R-02 NagĹ‚Ăłwki WAV i IT
- [ ] R-03 Migracje zapisĂłw od wersji 1
- [ ] R-04 Zapis atomowy: przeglÄ…d `.tmp` i `.bak`
- [ ] R-05 Uszkodzony import, brak miejsca
- [ ] R-06 Usuwanie zaimportowanych danych
- [ ] R-07 Czytelny ekran bĹ‚Ä™du zamiast awarii
- [ ] R-08 Pomiar alokacji w `step()` i rysowaniu
- [ ] R-09 UsuniÄ™cie alokacji `new Rect` z pÄ™tli rysowania
- [ ] R-10 Pomiar FPS na najciÄ™ĹĽszych mapach przez `adb`
- [ ] R-11 Przeniesienie testĂłw logiki z `DeviceTestRunner` na PC
- [ ] R-12 ĹšcieĹĽka JDK w `test-readers.ps1`
- [ ] R-13 [RÄCZNIE] 30 minut gry, tĹ‚o i powrĂłt
- [ ] R-14 Wydanie 0.42

## 0.9: kandydat [RÄCZNIE]

- [ ] Q-01 Kampania rozdziaĹ‚ 1, mapy 1â€“10
- [ ] Q-02 RozdziaĹ‚ 2, mapy 11â€“20
- [ ] Q-03 RozdziaĹ‚ 3, mapy 21â€“30
- [ ] Q-04 RozdziaĹ‚ 4, mapy 31â€“40
- [ ] Q-05 RozdziaĹ‚ 5, mapy 41â€“50
- [ ] Q-06 PorĂłwnanie z oryginaĹ‚em: tempo, skoki, walka
- [ ] Q-07 Emulatory API 21 i 35
- [ ] Q-08 Poprawki blokujÄ…ce z Q-01..Q-07

## 1.0: wydanie [PC]

- [ ] D-01 README od nowa
- [ ] D-02 `CHANGELOG.md`
- [ ] D-03 Lista rĂłĹĽnic: wszystkie oznaczenia PORT
- [ ] D-04 Licencja i ocena publikacji notatek z EXE
- [ ] D-05 Klucz wydania poza repozytorium
- [ ] D-06 PorzÄ…dek w `dist/` i przenoszenie starych APK
- [ ] D-07 Instrukcja importu `Gnomes.dat`
- [ ] D-08 Bramka publikacji i wydanie GitHub z APK i SHA256
