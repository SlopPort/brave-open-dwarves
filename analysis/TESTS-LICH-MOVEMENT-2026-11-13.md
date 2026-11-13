# Licz: spadanie, patrol i sondy

EXE40801d/4080a9 wybiera stan3 bez ruchu pionowego;4082f6..408302 dodaje4 do stóp,408305..408320 sprawdza podłoże i ląduje przez415e20.407fc2/408051 sonduje bok,407fdd/40806c wywołuje helper po udanym kroku3px. Ściana odwraca kierunek bez zwłoki.407fee..408011 /40807c..4080a0 podejmuje losową decyzję przy krawędzi dopiero po kroku/helperze (random999<10).407d9c zwraca106 w trybie0 szerokości; żywe oryginalne klatki92x105.

Port: stałe4px/krok bez poziomego dryfu, wejście bez ruchu, patrol dopiero po lądowaniu, zatrzymanie zegarów w powietrzu, brak grawitacji podczas castu. Podparcie korzysta z dwóch punktów±106/8 (wystarcza jeden); bok3/8*106+3 i wysokość105. Kontakt licza także otrzymuje szerokość106. Patrol przy ścianie bez cooldown i losowy zwrot po kroku/helperze zamiast automatycznego unikania luki.

- Pełny PC PASS880000 kroków/55 map: [log](lich-movement-desktop.txt). Testy wejścia, pięciu kroków spadania/zegarów, capture/restore, lądowania/następnego patrolu, castu nad luką, dwóch losowych decyzji krawędzi i zejścia z niej, kolejnych ścian.
- Po rozszerzeniu próby pojedynczego podparcia na typ12 ponowiono cały BossTest: PASS. Silnik po pełnym zestawie bez zmian poza komentarzami. [Log](lich-movement-extra.txt).
- Huawei217 PASS bez FAIL/Exception: pięć nowych asercji spadania/zegarów, lądowania oraz dwóch ścian z szerokością106. [Log](huawei-037-lich-movement-device-tests.txt). Syntetyczne sceny, bez nowej ręcznej walki lub oceny obrazów.
- ReachReport42/55: [log](lich-movement-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-lich-movement.apk, manifest0.37.0/zapisv22. SHA256 `2B4CAC8EC5AF693A827D9D2A19447227B89348133C9BE63A6ADFDFF2ADC2CB12`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, brak oryginalnych zasobów. Starsze APK zachowano.

Nadal otwarte: wybrana natywna ANM licza (w oryginalnym ANM brak żądanych FallLeft/Right), wymiary na granicach śmierci/nieaktywności, pełne trafienia pociskami, efekty/audio i ręczne porównanie. Format zapisu bez zmiany; dodatni vy oznacza stan spadania i nie jest już integrowany przyspieszaną grawitacją. B-17/0.38 nie są ukończone.
