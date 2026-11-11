# B-13/B-14: klatki ANM pająka

> Korekta: późniejsza ocena renderera i literałów EXE wykazała, że stan9 używa AttackRight/Left, nie ShotRight/Left. Ten raport opisuje wcześniejszy zakres; aktualne wymiary/testy: [korekta pozy](TESTS-B13-SPIDER-ATTACK-POSE-2026-11-11.md).

EXE `0x408fc0`/`0x409040` zwraca bieżące W/H niezależnie od argumentu. Oryginalne ANM użytkownika podłączono do sond, kontaktu, trafień, pozycji pajęczyny i rysowania. Wybrana sekwencja pozostaje niezależna od zmiany stanu w dalszej części kroku.

- PC: pełny test-all PASS, 880000 kroków/55 map. Testy wysokości chodu122/126, kontaktu zależnego od klatki, strzału174x121, granicy trafienia118/119, wybranej Walk->Shot i śmierci184x88. [Wynik](b13-spider-anm-desktop.txt).
- Po samej zmianie prywatnej nazwy helpera i dodaniu asercji pliku przekompilowano data/BossTest i ponowiono cały BossTest: PASS. Sprawdzono zapis v19 wybranej Shot, niedozwolony Fall i odczyt v18 z zerowym wyborem. [Wynik](b13-spider-anm-checkpoint.txt).
- ReachReport42/55. [Wynik](b13-spider-anm-reach.txt).
- Huawei162 PASS /0 FAIL, pięć nowych asercji klatek i ich zapisu. [Wynik](huawei-037-b13-spider-anm-device-tests.txt). Pierwsze wywołanie runnera miało błędną nazwę komponentu; po poprawieniu uruchomiono zestaw w całości, bez zmiany APK.
- APK zachowany i zainstalowany: `dist/Brave-Open-Dwarves-0.37-b13-spider-anm.apk`, manifest0.37.0. SHA256 `85B3E29C2715EA022FEF762A1F359D09B3CF17BDC8F14A97624C0742898848AF`; podpisy v1/v2/v3. ZIP tylko manifest/dex/podpisy bez oryginalnych danych.

Zapis v19 ma układ18, ale rozszerza walidowane znaczenie bajtu ANM na typ8. Starszy APK odrzuci nową wersję. Starsze zapisy pająka rekonstruują wybór ze stanu, bez odzyskiwania dawnej globalnej fazy. B-13/B-14 nadal częściowe: efekty/dźwięk, dokładne flagi kontaktu na granicach i ręczne porównanie animacji/walki.
