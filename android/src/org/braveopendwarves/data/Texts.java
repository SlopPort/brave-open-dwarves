package org.braveopendwarves.data;

import java.util.*;

/** M-07: Polish texts of the port and their English versions. Texts inside the game data are never changed. */
public final class Texts {
    public static boolean english;
    private static final Map<String,String> ENGLISH = new HashMap<String,String>();
    private static void add(String polish, String text) { ENGLISH.put(polish, text); }
    static {
        add("Dotknij kuli w rogu, aby wybrać broń", "Touch the orb in the corner to choose a weapon");
        add("Wybierz własny plik Gnomes.dat z Brave Dwarves albo Back for Treasures, albo BD2.dat z Brave Dwarves 2.", "Choose your own Gnomes.dat from Brave Dwarves or Back for Treasures, or BD2.dat from Brave Dwarves 2.");
        add("Na razie podgląd ekranów gry. Dotknij krawędzi albo przesuń palcem, aby iść dalej.", "Only the screens can be viewed so far. Tap an edge or swipe to go on."); add("Wczytywanie…", "Loading…");
        add(" zasoby", " resources");
        add("Pliki gry są przechowywane osobno. APK zawiera tylko nowy kod silnika.", "Game files are kept separately. The APK contains only new engine code.");
        add("WYBIERZ PLIK GRY", "CHOOSE A GAME FILE");
        add("MENU GŁÓWNE", "MAIN MENU"); add("Wybierz grę", "Choose a game"); add("OPCJE", "OPTIONS"); add("ZMIEŃ GRĘ", "CHANGE GAME"); add("PAUZA", "PAUSE"); add("KONIEC GRY", "GAME OVER");
        add("DŹWIĘK", "SOUND");
        add("STEROWANIE", "CONTROLS");
        add("EKSPLORUJ ORYGINALNE POZIOMY", "EXPLORE THE ORIGINAL LEVELS");
        add("PRZEGLĄDAJ ORYGINALNE GRAFIKI", "BROWSE THE ORIGINAL PICTURES");
        add("PRZEGLĄDAJ ORYGINALNE ANIMACJE", "BROWSE THE ORIGINAL ANIMATIONS");
        add("USUŃ ZAIMPORTOWANE PLIKI GRY", "REMOVE IMPORTED GAME FILES");
        add("Etap: oryginalne mapy i walka, dźwięk i muzyka odtworzone z gry. Prace trwają.", "Status: original maps and combat, sound and music recreated from the game. Work in progress.");
        add("Gra zatrzymała się przez błąd. Ostatni zapis został zachowany.\n\n", "The game stopped because of an error. Your last save was kept.\n\n");
        add("Usunąć pliki gry?", "Remove the game files?");
        add("Aplikacja usunie swoją kopię pliku tej gry. Zapis gry i wyniki zostaną. Aby grać dalej, trzeba będzie ponownie wybrać plik.", "The app will delete its copy of Gnomes.dat. Your save and scores stay. To play again you will have to choose the file again.");
        add("USUŃ", "REMOVE");
        add("ANULUJ", "CANCEL");
        add("Nie można usunąć pliku gry", "The game file cannot be removed");
        add("Za mało wolnego miejsca w telefonie. Zwolnij miejsce i spróbuj ponownie.", "Not enough free space on the phone. Free some space and try again.");
        add("Nie można zaimportować tego pliku: ", "This file cannot be imported: ");
        add("plik jest uszkodzony", "the file is damaged");
        add("Zamień strony", "Swap sides");
        add("Rozmiar: ", "Size: ");
        add("Widoczność: ", "Visibility: ");
        add("Sterowanie", "Controls");
        add("Muzyka", "Music");
        add("Efekty", "Effects");
        add("Dźwięk", "Sound");
        add("Wybierz zapis oryginalnej gry", "Choose a save of the original game");
        add("WYBIERZ PLIK", "CHOOSE FILE");
        add("Pięciocyfrowe hasło", "Five-digit password");
        add("Oryginalne hasło", "Original password");
        add("Wpisz hasło zapisane w wybranym pliku dwarves.sav.", "Enter a password stored in the chosen dwarves.sav file.");
        add("WCZYTAJ", "LOAD");
        add("ZMIEŃ PLIK", "CHANGE FILE");
        add("Wpisz pięć cyfr", "Enter five digits");
        add("Nie ma takiego hasła w tym pliku", "This file has no such password");
        add("Sprawdzanie zapisu oryginalnej gry…", "Checking the save of the original game…");
        add("Nie można otworzyć wybranego pliku", "The chosen file cannot be opened");
        add("Plik jest za duży", "The file is too large");
        add("Nie można zapisać kopii pliku", "A copy of the file cannot be saved");
        add("Imię", "Name");
        add("Nowy wynik: ", "New score: ");
        add("Miejsce ", "Place ");
        add(". Wpisz imię.", ". Enter your name.");
        add("ZAPISZ", "SAVE");
        add("Nie udało się odczytać danych", "The data could not be read");
        add("Grafiki z Twojego Gnomes.dat", "Pictures from your Gnomes.dat");
        add("ZAMKNIJ", "CLOSE");
        add("WRÓĆ", "BACK");
        add("Animacje z Twojego Gnomes.dat", "Animations from your Gnomes.dat");
        add("Sprawdzanie archiwum, obrazów i poziomów…", "Checking the archive, pictures and levels…");
        add("Brak wymaganych zasobów Brave Dwarves", "Required Brave Dwarves resources are missing");
        add("Nie można zapisać zaimportowanego pliku", "The imported file cannot be saved");
        add(" — dotknij, aby wrócić", " — touch to go back");
        add("HASŁO %05d", "PASSWORD %05d");
        add("GRAJ DALEJ", "RESUME");
        add("MAPA", "MAP");
        add("MAG", "WIZARD");
        add("WOJOWNIK", "WARRIOR");
        add("UTRATA ŻYCIA", "LIFE LOST");
        add("ZAPASOWE ŻYCIA: ", "SPARE LIVES: ");
        add("PONÓW", "RETRY");
        add("SKOK", "JUMP");
        add("Wersja w budowie: działa chodzenie, windy, przejścia i zbieranie. Nie ma jeszcze walki.", "Work in progress: walking, lifts, gates and collecting work. There is no fighting yet.");
        add("PRZEGLĄDAJ EKRANY", "BROWSE SCREENS"); add("GRAJ", "PLAY"); add("Wynik ", "Score "); add("Klucze ", "Keys "); add("Zdrowie ", "Health ");
        add("Dotknij, aby spróbować ponownie.", "Tap to try again."); add("Koniec gry. Dotknij, aby wrócić.", "Game over. Tap to go back."); add("Kraina ukończona. Dotknij, aby wrócić.", "Land finished. Tap to go back.");
        add("ATAK", "FIRE");
        add("Graj", "Resume");
        add("dalej", "game");
        add("Ta sekwencja wskazuje brakujaca klatke w danych gry.", "This sequence names a frame missing from the game data.");
        add("< POPRZEDNIA", "< PREVIOUS");
        add("> NASTEPNA", "> NEXT");
        add("WZNOW", "RESUME");
        add("PAUZA", "PAUSE");
        add("TEMPO x", "SPEED x");
        add("JĘZYK: POLSKI", "LANGUAGE: ENGLISH");
        add("Mocny kontrast", "High contrast");
        add("Tempo gry: ", "Game speed: ");
        add(" (jak w oryginale)", " (as in the original)");
        add("Nieprawidlowy rozmiar archiwum", "Wrong archive size");
        add("To nie jest archiwum Gnomes.dat", "This is not a Gnomes.dat archive");
        add("Nieobslugiwana wersja archiwum", "Unsupported archive version");
        add("Nieprawidlowa liczba zasobow", "Wrong number of resources");
        add("Archiwum nie zawiera poziomow", "The archive contains no levels");
        add("Zapis pochodzi z innej mapy lub wersji danych", "The save comes from another map or data version");
        add("Nieobslugiwany zapis", "Unsupported save");
        add("Brak zapisanej mapy", "The saved map is missing");
        add("Nie udalo sie zapisac: ", "Saving failed: ");
        add("Nie znaleziono hasla w wybranym pliku", "The password is not in the chosen file");
        add("Nieprawidlowy rozmiar tabeli oryginalnych hasel", "Wrong size of the original password table");
        add("To nie jest oryginalna tabela hasel", "This is not an original password table");
        add("Nie mozna zapisac punktu kontrolnego", "The checkpoint cannot be saved");
    }
    public static boolean known(String polish) { return ENGLISH.containsKey(polish); }
    public static String of(String polish) {
        if (!english) return polish;
        String text = ENGLISH.get(polish);
        return text == null ? polish : text;
    }
    /** Messages of the readers may carry a name at the end; details without a translation stay as they are. */
    public static String error(String message) {
        if (!english || message == null) return message;
        String whole = ENGLISH.get(message);
        if (whole != null) return whole;
        for (Map.Entry<String,String> e : ENGLISH.entrySet())
            if (e.getKey().endsWith(": ") && message.startsWith(e.getKey())) return e.getValue() + error(message.substring(e.getKey().length()));
        return message;
    }
}
