# D-04: licencja i ocena publikacji (2026-12-22)

To przegląd techniczny, nie porada prawna.

- Nowy kod: MIT (`LICENSE`). Licencja nie obejmuje Brave Dwarves, jej nazwy ani zasobów.
- W śledzonych plikach i w historii Git nie ma plików gry (`.pcx`, `.wav`, `.it`, `.dat`, `.exe`, `.dll`), APK ani kluczy.
- W śledzonych plikach nie ma zdekompilowanych funkcji. Notatki podają adresy, stałe i opis zachowania własnymi słowami. Pełny dekompilat leży w ignorowanym `analysis/local-assets`.
- `analysis/level-loader-reference.json` zawierał wyciąg instrukcji z EXE. Usunięto go ze śledzonych plików; kopia lokalna zostaje.
- Numer seryjny telefonu i prywatny e-mail nie występują w plikach ani w historii.

Do decyzji właściciela przed publikacją:

1. Oczyszczenie lokalnych, niewypchniętych commitów, w których stare TODO zawierało prywatne dane.
2. Czy usunąć wspomniany plik JSON także z historii opublikowanej wcześniej.
3. Utworzenie klucza wydania (D-05).
