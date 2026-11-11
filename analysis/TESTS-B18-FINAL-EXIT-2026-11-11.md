# B-18: warunek ostatniego wyjścia

EXE416fe1..416ff1 dzieli NUMER MAPY4b046c przez10 i wymaga reszty0. Wcześniejszy opis „co10 aktualizacji” był błędny.417e50..417edf sumuje podpisane HP wyłącznie aktorów spełniających4167d0 (typy8/9/10/11/12).416ffe..417015 otwiera drzwi przy sumie<=0, inicjując licznik149. Zwykłe nietoperze nie blokują wyjścia; brak bossów również daje sumę0.

GameSession używa teraz numeru mapy i CombatWorld.bossHealth zamiast wymagania zabicia wszystkich przeciwników. Dotyczy każdej mapy podzielnej przez10, w tym50. Nie zmienia zwykłego warunku trzech kluczy.

Zapisv22 zachowuje podpisane HP zamiast zerowania wyniku śmiertelnego trafienia. Układ bajtów jakv21; starsze1..21 czytelne, ale wcześniejszego ujemnego HP utraconego przez clamp nie odtworzymy. Dolna granica-65535 jest walidacją PORT dla obrażeń, nie stałą odczytaną z EXE. Stary APK nie otworzyv22.

- Pełny PC PASS880000 kroków/55 map: [log](b18-final-exit-desktop.txt). SessionTest: map50 martwy licz+8 żywych nietoperzy otwiera, żywy licz+martwe nietoperze nie; zwykła mapa nie otwiera bez kluczy, mapa10 bez bossów otwiera. BossTest: suma podpisanych HP wielu bossów, pomijanie nietoperzy, plikv22, dolna granica, fixturev21 bez wymyślania utraconych obrażeń.
- Huawei207 PASS bez FAIL/Exception: zapisujemnego HP, otwarcie mimo8 nietoperzy, brak otwarcia przy żywym liczu. [Log](huawei-037-b18-final-exit-device-tests.txt). Wymuszone stany na oryginalnej mapie50, nie ręczne zwycięstwo.
- ReachReport42/55: [log](b18-final-exit-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-b18-final-exit.apk, manifest0.37.0/zapisv22. SHA256 `0130BD03088663EC49B4F89DE0CB92E4E236C0A7765305E2959BC4B5CA6E4DE1`. Podpisy v1/v2/v3 poprawne; ZIP tylko manifest/dex/trzy podpisy, bez oryginalnych zasobów. Poprzednie APK zachowano.

B-18 wykonano w zakresie warunku otwarcia. Pozostają inne zadania: ręczne przejście finału, pełne oryginalne zakończenie/audio/efekty oraz kolejność wszystkich faz silnika. Funkcji445340 nie używano jako dowodu drzwi; dowód pochodzi bezpośrednio z416fc0/417e50/4167d0.
