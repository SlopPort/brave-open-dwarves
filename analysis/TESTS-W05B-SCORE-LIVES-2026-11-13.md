# W-05b: dodatkowe życia za punkty

EXE4157e2..4157ee porównuje wynik+4 z progiem+8 po aktualizacji aktorów i pocisków.4157f0..4157fb dodaje1 życie. Jeśli poprzedni próg<100000,415809..41580c ustawia100000; w przeciwnym razie415815..415824 dodaje100000. Nie ma pętli nadrabiania w tym samym kroku. Z411f9b wynika próg początkowy50000. Oryginalna kopia51B checkpointu obejmuje próg+8, więc jego wartość także wraca przy śmierci.

RetryState.awardScoreLife implementuje progi50000,100000,200000,... i najwyżej jedną nagrodę na krok. GameSession wywołuje go po walce/zbieraniu przedmiotów; przejście mapy przenosi aktualny próg do nowej kopii, retry przywraca starszy próg wraz z ekwipunkiem. Zachowany wynik może ponownie przekroczyć przywrócony próg, zgodnie z oddzielną kopią w oryginale.

Dodano osobną flagę terminalDeath:41757a ustala koniec gry przed późniejszą nagrodą punktową4157f0, więc życie zdobyte w tym samym kroku nie cofa już końca gry. Flaga trwa przez zapis/restore. Przetwarzanie śmierci jest oddzielone od prób autosave: błąd zapisu nie nalicza nagrody ponownie ani nie zmienia terminalnej śmierci.

## Zapisv27

Payload RetryState rośnie33->42B: dotychczasowy prefiks, int32 aktualnego progu,int32 progu kopii,bool terminalDeath. RunStatev27 wymaga długości0 lub42;v26 nadal0 lub33. Walidacja progu:50000 albo wielokrotność100000 w zakresie do100100000 (bieżący limit wyniku portu100000000). Kopia wejścia i bieżący próg są zapisane osobno.

V1–26 nie mają tych progów. Migracja ustawia obie wartości na pierwszy próg powyżej bieżącego wyniku, zachowując zapisane życia (PORT: nie przyznaje zaległych nagród za stary wynik, nie odzyskuje nieistniejącej historii progu). Wcześniejsze zasady fallbacku kopii/żyć pozostają. Starsze APK nie czytająv27.

## Testy

- [Pełny PC PASS880000 kroków/55 map](w05b-score-lives-desktop.txt).
- ScoreLifeTest:49999/50000/99999/100000, skok do350000 nagradzany przez kolejne kroki, brak ponownej nagrody po restore, próg przenoszony do następnej mapy, powrót do starszej kopii, migracjav26, błędny próg, terminalna śmierć z późniejszą nagrodą i wymuszony błąd autosave bez powtarzania nagród.
- [Huawei309 PASS](huawei-037-w05b-score-lives-device-tests.txt), bez FAIL/Exception. Sześć nowych grup: brak nagrody poniżej progu, pierwsza nagroda, zapis proguv27, jedna nagroda po dużym skoku, przeniesienie mapy, terminalność po nagrodzie i restore. Testy kontrolowane; brak nowej ręcznej walki i oceny obrazów.
- Pierwszy przebieg urządzenia zatrzymał test49999, bo skarb przy spawnie zwiększył rzeczywisty wynik. Scena teraz oznacza przedmioty jako zebrane i odejmuje ich znaną sumę od bankedScore, uzyskując dokładny totalScore. [Dowód pierwotnego przygotowania](w05b-score-lives-device-fixture-before.txt). Nie zmieniano działania skarbów ani granicy nagrody.
- [ReachReport42/55](w05b-score-lives-reach.txt), model przybliżony.
- APK zachowany/zainstalowany:`dist/Brave-Open-Dwarves-0.37-w05b-score-lives.apk`, manifest0.37.0/zapisv27. SHA256:`013F56994D4E8B97B61E4EF6AA854E17593EFB6B16BDD61E11FB668C5CE83028`. Podpisy v1/v2/v3 poprawne; ZIP tylko manifest,dex,trzy wpisy podpisu, brak oryginalnych zasobów i zapisów. Starsze APK zachowane.

Pełna kolejność hero/świata/wyjścia nie jest jeszcze identyczna z oryginałem. Natywne opóźnienie śmierci, pozostałe pola ekwipunku, UI/import hasła i tworzenie rekordów przedmiotu34 nadal otwarte. Ta zmiana nie kończy kampanii ani wydania0.38.
