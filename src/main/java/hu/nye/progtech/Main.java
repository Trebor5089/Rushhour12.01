
package hu.nye.progtech;

import hu.nye.progtech.logic.AIDifficulty;
import hu.nye.progtech.logic.BoardGenerator;
import hu.nye.progtech.logic.BoardLoader;
import hu.nye.progtech.logic.CompetitionGame;
import hu.nye.progtech.logic.GameController;
import hu.nye.progtech.logic.GameSaveManager;
import hu.nye.progtech.logic.LeaderboardRepository;
import hu.nye.progtech.logic.PlayerProfileManager;
import hu.nye.progtech.logic.Tutorial;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.LeaderboardEntry;
import hu.nye.progtech.model.Player;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Path MENTES_FAJL =
            Path.of("data", "mentes.txt");

    private static final PlayerProfileManager PROFIL =
            new PlayerProfileManager();

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("=== RUSH HOUR JÁTÉK ===");

        LeaderboardRepository ranglista =
                new LeaderboardRepository();

        String jatekosNev = PROFIL.nevBetoltese();

        if (jatekosNev == null) {
            jatekosNev = jatekosNevBekerese(scanner);
            PROFIL.nevMentese(jatekosNev);
        } else {
            System.out.println(
                    "Üdv újra, " + jatekosNev + "!"
            );
        }

        boolean kilepes = false;

        while (!kilepes) {

            System.out.println();
            System.out.println("=== FŐMENÜ ===");
            System.out.println("Játékos: " + jatekosNev);
            System.out.println("1 - Új játék");
            System.out.println("2 - Ranglista megtekintése");
            System.out.println("3 - Mentett játék folytatása");
            System.out.println("4 - Tutorial megtekintése");
            System.out.println("5 - Játékosváltás");
            System.out.println("0 - Kilépés");
            System.out.print("Választás: ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String valasztas = scanner.nextLine().trim();

            switch (valasztas) {
                case "1":
                    ujJatekInditasa(
                            scanner,
                            ranglista,
                            jatekosNev
                    );
                    break;

                case "2":
                    ranglistaKiirasa(ranglista);
                    break;

                case "3":
                    mentettJatekFolytatasa(
                            scanner,
                            ranglista
                    );
                    break;

                case "4":
                    tutorialInditasa(scanner);
                    break;

                case "5":
                    jatekosNev = jatekosNevBekerese(scanner);
                    PROFIL.nevMentese(jatekosNev);
                    break;

                case "0":
                    System.out.println(
                            "Köszönjük, hogy játszottál!"
                    );
                    kilepes = true;
                    break;

                default:
                    System.out.println(
                            "Érvénytelen választás! Próbáld újra."
                    );
                    break;
            }
        }
    }

    private static void ujJatekInditasa(
            Scanner scanner,
            LeaderboardRepository ranglista,
            String jatekosNev
    ) {

        if (!PROFIL.tutorialTeljesitve()) {
            tutorialInditasa(scanner);
        }

        AIDifficulty nehezseg =
                nehezsegValasztasa(scanner);

        Board alapTabla = ujVeletlenPalya(nehezseg);

        boolean jatekFolyamatban = true;

        while (jatekFolyamatban) {

            Player emberiJatekos =
                    new Player(jatekosNev, false);

            Player gepiJatekos =
                    new Player("Gép", true);

            CompetitionGame jatek =
                    new CompetitionGame(
                            alapTabla,
                            emberiJatekos,
                            gepiJatekos,
                            nehezseg
                    );

            GameController vezerlo =
                    new GameController(
                            jatek,
                            scanner,
                            ranglista
                    );

            vezerlo.indit();

            if (vezerlo.visszaAFomenube()) {
                return;
            }

            System.out.println();
            System.out.println("=== KÖVETKEZŐ LÉPÉS ===");
            System.out.println("1 - Újrajátszás ugyanazon a pályán");
            System.out.println("2 - Új játék, új pályával");
            System.out.println("3 - Vissza a főmenübe");
            System.out.print("Választás: ");

            if (!scanner.hasNextLine()) {
                return;
            }

            String valasztas = scanner.nextLine().trim();

            switch (valasztas) {
                case "1":
                    System.out.println(
                            "Ugyanaz a pálya indul újra."
                    );
                    break;

                case "2":
                    System.out.println(
                            "Új pálya generálása..."
                    );

                    alapTabla = ujVeletlenPalya(nehezseg);
                    break;

                case "3":
                    jatekFolyamatban = false;
                    break;

                default:
                    System.out.println(
                            "Érvénytelen választás. Visszatérés a főmenübe."
                    );
                    jatekFolyamatban = false;
                    break;
            }
        }
    }

    private static Board ujVeletlenPalya(
            AIDifficulty nehezseg
    ) {

        int jarmuDb = jarmuvekSzama(nehezseg);

        System.out.println(
                "Új pálya készítése: " + jarmuDb + " járművel."
        );

        BoardGenerator generalo = new BoardGenerator();

        return generalo.general(
                6,
                12,
                jarmuDb,
                nehezseg
        );
    }

    private static void mentettJatekFolytatasa(
            Scanner scanner,
            LeaderboardRepository ranglista
    ) {

        GameSaveManager mentesKezelo =
                new GameSaveManager();

        try {
            GameSaveManager.MentesAllapot mentes =
                    mentesKezelo.betolt(MENTES_FAJL);

            CompetitionGame jatek =
                    new CompetitionGame(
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

            System.out.println(
                    "A mentett játék sikeresen betöltve!"
            );

            GameController vezerlo =
                    new GameController(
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
            LeaderboardRepository ranglista
    ) {

        System.out.println();
        System.out.println("=== RANGLISTA ===");

        List<LeaderboardEntry> eredmenyek =
                ranglista.ranglistaLekerdezese(10);

        if (eredmenyek.isEmpty()) {
            System.out.println("A ranglista jelenleg üres.");
            return;
        }

        System.out.printf(
                "%-5s %-30s %s%n",
                "Helyezés",
                "Játékos",
                "Győzelmek"
        );

        System.out.println(
                "-----------------------------------------------"
        );

        for (int i = 0; i < eredmenyek.size(); i++) {

            LeaderboardEntry eredmeny =
                    eredmenyek.get(i);

            System.out.printf(
                    "%-5d %-30s %d%n",
                    i + 1,
                    eredmeny.nev(),
                    eredmeny.gyozelmek()
            );
        }
    }

    private static Board palyaBetoltese(
            AIDifficulty nehezseg
    ) {

        Path fajl = palyaFajlKivalasztasa(nehezseg);

        BoardLoader betolto = new BoardLoader();
        BoardGenerator generalo = new BoardGenerator();

        if (Files.exists(fajl)) {
            try {
                Board tabla = betolto.betolt(fajl);

                if (generalo.megfelelNehezsegnek(
                        tabla,
                        nehezseg
                )) {
                    System.out.println(
                            "A megfelelő nehézségű pálya betöltve: "
                                    + fajl
                    );

                    return tabla;
                }

                System.out.println(
                        "A fájlban található pálya túl egyszerű "
                                + "ehhez a nehézségi szinthez."
                );

            } catch (IOException | IllegalArgumentException hiba) {
                System.out.println(
                        "Nem sikerült betölteni a pályát: "
                                + hiba.getMessage()
                );
            }
        }

        return ujVeletlenPalya(nehezseg);
    }

    private static Path palyaFajlKivalasztasa(
            AIDifficulty nehezseg
    ) {

        Path nehezsegiFajl = switch (nehezseg) {
            case KONNYU -> Path.of(
                    "data", "palya_konnyu.txt"
            );
            case KOZEPES -> Path.of(
                    "data", "palya_kozepes.txt"
            );
            case NEHEZ -> Path.of(
                    "data", "palya_nehez.txt"
            );
        };

        if (Files.exists(nehezsegiFajl)) {
            return nehezsegiFajl;
        }

        if (nehezseg == AIDifficulty.KONNYU) {
            return Path.of("data", "palya.txt");
        }

        return nehezsegiFajl;
    }

    private static int jarmuvekSzama(
            AIDifficulty nehezseg
    ) {

        return switch (nehezseg) {
            case KONNYU -> 8;
            case KOZEPES -> 10;
            case NEHEZ -> 12;
        };
    }

    private static String jatekosNevBekerese(
            Scanner scanner
    ) {

        while (true) {
            System.out.print("Add meg a játékosnevedet: ");

            String nev = scanner.nextLine().trim();

            if (!nev.isEmpty()) {
                System.out.println("Üdvözöllek, " + nev + "!");
                return nev;
            }

            System.out.println(
                    "A név nem lehet üres! Próbáld újra.\n"
            );
        }
    }

    private static AIDifficulty nehezsegValasztasa(
            Scanner scanner
    ) {

        while (true) {
            System.out.println();
            System.out.println(
                    "=== GÉP NEHÉZSÉGÉNEK KIVÁLASZTÁSA ==="
            );
            System.out.println("1 - Könnyű (8 jármű)");
            System.out.println("2 - Közepes (10 jármű)");
            System.out.println("3 - Nehéz (12 jármű)");
            System.out.print("Választás: ");

            String valasztas = scanner.nextLine().trim();

            switch (valasztas) {
                case "1":
                    return AIDifficulty.KONNYU;
                case "2":
                    return AIDifficulty.KOZEPES;
                case "3":
                    return AIDifficulty.NEHEZ;
                default:
                    System.out.println(
                            "Érvénytelen választás! Próbáld újra."
                    );
            }
        }
    }

    private static void tutorialInditasa(
            Scanner scanner
    ) {

        Tutorial tutorial = new Tutorial();
        tutorial.indit(scanner);

        PROFIL.tutorialTeljesitesMentese();
    }
}
