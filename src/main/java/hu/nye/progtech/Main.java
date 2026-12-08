
package hu.nye.progtech;

import hu.nye.progtech.logic.AIDifficulty;
import hu.nye.progtech.logic.BoardGenerator;
import hu.nye.progtech.logic.BoardLoader;
import hu.nye.progtech.logic.CompetitionGame;
import hu.nye.progtech.logic.GameController;
import hu.nye.progtech.logic.GameSaveManager;
import hu.nye.progtech.logic.LeaderboardRepository;
import hu.nye.progtech.logic.Tutorial;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.LeaderboardEntry;
import hu.nye.progtech.model.Player;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Path PALYA_FAJL = Path.of(
            "data",
            "palya.txt"
    );

    private static final Path MENTES_FAJL = Path.of(
            "data",
            "mentes.txt"
    );

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("=== RUSH HOUR JÁTÉK ===");

        LeaderboardRepository ranglista = new LeaderboardRepository();

        boolean kilepes = false;

        while (!kilepes) {

            System.out.println();
            System.out.println("=== FŐMENÜ ===");
            System.out.println("1 - Új játék");
            System.out.println("2 - Ranglista megtekintése");
            System.out.println("3 - Mentett játék folytatása");
            System.out.println("0 - Kilépés");
            System.out.print("Választás: ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String valasztas = scanner.nextLine().trim();

            switch (valasztas) {
                case "1":
                    ujJatekInditasa(scanner, ranglista);
                    break;

                case "2":
                    ranglistaKiirasa(ranglista);
                    break;

                case "3":
                    mentettJatekFolytatasa(scanner, ranglista);
                    break;

                case "0":
                    System.out.println("Köszönjük, hogy játszottál!");
                    kilepes = true;
                    break;

                default:
                    System.out.println("Érvénytelen választás! Próbáld újra.");
                    break;
            }
        }
    }

    private static void ujJatekInditasa(
            Scanner scanner,
            LeaderboardRepository ranglista) {

        String jatekosNev = jatekosNevBekerese(scanner);

        Tutorial tutorial = new Tutorial();
        tutorial.indit(scanner);

        AIDifficulty nehezseg = nehezsegValasztasa(scanner);

        Board alapTabla = palyaBetoltese();

        Player emberiJatekos = new Player(jatekosNev, false);
        Player gepiJatekos = new Player("Gép", true);

        CompetitionGame jatek = new CompetitionGame(
                alapTabla,
                emberiJatekos,
                gepiJatekos,
                nehezseg
        );

        GameController vezerlo = new GameController(
                jatek,
                scanner,
                ranglista
        );

        vezerlo.indit();
    }

    private static void mentettJatekFolytatasa(
            Scanner scanner,
            LeaderboardRepository ranglista) {

        GameSaveManager mentesKezelo = new GameSaveManager();

        try {
            GameSaveManager.MentesAllapot mentes =
                    mentesKezelo.betolt(MENTES_FAJL);

            CompetitionGame jatek = new CompetitionGame(
                    mentes.emberiTabla(),
                    mentes.gepiTabla(),
                    mentes.emberiJatekos(),
                    mentes.gepiJatekos(),
                    mentes.nehezseg(),
                    mentes.emberiLepesek(),
                    mentes.gepiLepesek(),
                    mentes.emberBefejezte(),
                    mentes.gepBefejezte(),
                    mentes.gepFeladta()
            );

            System.out.println("A mentett játék sikeresen betöltve!");

            GameController vezerlo = new GameController(
                    jatek,
                    scanner,
                    ranglista
            );

            vezerlo.indit();

        } catch (IOException | IllegalArgumentException hiba) {
            System.out.println(
                    "Nem sikerült betölteni a mentést: "
                            + hiba.getMessage()
            );
        }
    }

    private static void ranglistaKiirasa(
            LeaderboardRepository ranglista) {

        System.out.println();
        System.out.println("=== RANGLISTA ===");

        List<LeaderboardEntry> eredmenyek =
                ranglista.ranglistaLekerdezese(10);

        if (eredmenyek.isEmpty()) {
            System.out.println("A ranglista jelenleg üres.");
            return;
        }

        System.out.printf("%-5s %-30s %s%n",
                "Helyezés", "Játékos", "Győzelmek");

        System.out.println("-----------------------------------------------");

        for (int i = 0; i < eredmenyek.size(); i++) {

            LeaderboardEntry eredmeny = eredmenyek.get(i);

            System.out.printf(
                    "%-5d %-30s %d%n",
                    i + 1,
                    eredmeny.nev(),
                    eredmeny.gyozelmek()
            );
        }
    }

    private static Board palyaBetoltese() {

        BoardLoader betolto = new BoardLoader();

        try {
            Board tabla = betolto.betolt(PALYA_FAJL);

            System.out.println(
                    "A pálya sikeresen betöltve a következő fájlból: "
                            + PALYA_FAJL
            );

            return tabla;

        } catch (IOException | IllegalArgumentException hiba) {

            System.out.println(
                    "Nem sikerült betölteni a pályát: "
                            + hiba.getMessage()
            );

            System.out.println(
                    "Alapértelmezett pálya generálása..."
            );

            BoardGenerator generalo = new BoardGenerator();

            return generalo.general(6, 12, 12);
        }
    }

    private static String jatekosNevBekerese(Scanner scanner) {

        while (true) {
            System.out.print("Add meg a játékosnevedet: ");

            String nev = scanner.nextLine().trim();

            if (!nev.isEmpty()) {
                System.out.println("Üdvözöllek, " + nev + "!");
                return nev;
            }

            System.out.println("A név nem lehet üres! Próbáld újra.\n");
        }
    }

    private static AIDifficulty nehezsegValasztasa(Scanner scanner) {

        while (true) {
            System.out.println("=== GÉP NEHÉZSÉGÉNEK KIVÁLASZTÁSA ===");
            System.out.println("1 - Könnyű");
            System.out.println("2 - Közepes");
            System.out.println("3 - Nehéz");
            System.out.print("Választás: ");

            String valasztas = scanner.nextLine().trim();

            switch (valasztas) {
                case "1":
                    System.out.println("Könnyű nehézség kiválasztva.");
                    return AIDifficulty.KONNYU;

                case "2":
                    System.out.println("Közepes nehézség kiválasztva.");
                    return AIDifficulty.KOZEPES;

                case "3":
                    System.out.println("Nehéz nehézség kiválasztva.");
                    return AIDifficulty.NEHEZ;

                default:
                    System.out.println("Érvénytelen választás! Próbáld újra.\n");
            }
        }
    }
}
