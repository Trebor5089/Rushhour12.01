package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.LeaderboardEntry;
import hu.nye.progtech.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class MenuController {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(MenuController.class);

    private static final Path MENTESI_UTVONAL =
            Path.of("data", "mentes.txt");
    private static final Path RANGLISTA_UTVONAL =
            Path.of("data", "rushhour.db");
    private static final int RANGLISTA_MERETE = 10;

    private final GameSaveManager mentesKezelo;
    private final PlayerProfileManager profilKezelo;
    private final Tutorial tutorial;
    private final BoardGenerator palyaGeneralo;
    private final LeaderboardRepository ranglistaTarolo;
    private final Path mentesFajl;

    public MenuController() {
        this(
                new GameSaveManager(),
                new PlayerProfileManager(),
                new Tutorial(),
                new BoardGenerator(),
                new LeaderboardRepository(RANGLISTA_UTVONAL),
                MENTESI_UTVONAL
        );
    }

    public MenuController(
            GameSaveManager mentesKezelo,
            PlayerProfileManager profilKezelo,
            Tutorial tutorial,
            BoardGenerator palyaGeneralo,
            LeaderboardRepository ranglistaTarolo,
            Path mentesFajl
    ) {
        this.mentesKezelo = mentesKezelo;
        this.profilKezelo = profilKezelo;
        this.tutorial = tutorial;
        this.palyaGeneralo = palyaGeneralo;
        this.ranglistaTarolo = ranglistaTarolo;
        this.mentesFajl = mentesFajl;
    }

    public void start(Scanner scanner) {
        LOGGER.info("Rush Hour alkalmazás elindult.");

        String jatekosNev = jatekosNevLekereseVagyBekeres(scanner);
        if (jatekosNev == null) {
            return;
        }
        Player jatekos = new Player(jatekosNev, false);

        if (!profilKezelo.tutorialTeljesitve()) {
            tutorial.indit(scanner);
            profilKezelo.tutorialTeljesitesMentese();
        }

        boolean fut = true;

        while (fut) {
            fomenuKiirasa(jatekos);

            if (!scanner.hasNextLine()) {
                break;
            }

            String valasztas = scanner.nextLine().trim();

            switch (valasztas) {
                case "1" -> ujJatekInditasa(jatekos, scanner);
                case "2" -> mentettJatekFolytatasa(scanner);
                case "3" -> ranglistaMegjelenitese();
                case "4" -> tutorial.indit(scanner);
                case "5" -> jatekos = jatekosNevModositasa(jatekos, scanner);
                case "6" -> {
                    System.out.println("Kilépés a játékból...");
                    fut = false;
                }
                default -> System.out.println(
                        "Érvénytelen választás! Adj meg 1 és 6 közötti számot."
                );
            }
        }

        LOGGER.info("Rush Hour alkalmazás leállt.");
    }

    private String jatekosNevLekereseVagyBekeres(Scanner scanner) {
        String mentettNev = profilKezelo.nevBetoltese();
        if (mentettNev != null) {
            return mentettNev;
        }

        while (true) {
            System.out.print("Add meg a játékosnevedet: ");
            if (!scanner.hasNextLine()) {
                return null;
            }
            String nev = scanner.nextLine().trim();
            if (!nev.isEmpty()) {
                profilKezelo.nevMentese(nev);
                return nev;
            }
            System.out.println("A játékos neve nem lehet üres!");
        }
    }

    private void fomenuKiirasa(Player jatekos) {
        System.out.println();
        System.out.println("==================================");
        System.out.println("        RUSH HOUR FŐMENÜ");
        System.out.println("==================================");
        System.out.println("Aktív játékos: " + jatekos.nev());
        System.out.println("1 - Új játék indítása");
        System.out.println("2 - Mentett játék folytatása");
        System.out.println("3 - Ranglista megtekintése");
        System.out.println("4 - Tutorial megtekintése");
        System.out.println("5 - Játékosnév módosítása");
        System.out.println("6 - Kilépés");
        System.out.print("Választás: ");
    }

    private Player jatekosNevModositasa(Player aktualisJatekos, Scanner scanner) {
        System.out.print("Add meg az új játékosnevet: ");
        if (!scanner.hasNextLine()) {
            return aktualisJatekos;
        }
        String ujNev = scanner.nextLine().trim();
        if (ujNev.isEmpty()) {
            System.out.println("A név nem lehet üres, maradt a régi név.");
            return aktualisJatekos;
        }
        profilKezelo.nevMentese(ujNev);
        System.out.println("Játékosnév frissítve: " + ujNev);
        return new Player(ujNev, false);
    }

    private void ujJatekInditasa(Player jatekos, Scanner scanner) {
        AIDifficulty nehezseg = nehezsegBekeres(scanner);
        if (nehezseg == null) {
            return;
        }

        int jarmuDb = jarmuDarabszamBekeres(scanner);
        if (jarmuDb < 0) {
            return;
        }

        Board tabla = ujVeletlenPalya(nehezseg, jarmuDb);
        jatekCiklusFuttatasa(tabla, jatekos, nehezseg, jarmuDb, scanner);
    }

    private void jatekCiklusFuttatasa(
            Board kezdoTabla,
            Player jatekos,
            AIDifficulty nehezseg,
            int jarmuDb,
            Scanner scanner
    ) {
        Board tabla = kezdoTabla;
        boolean jatszik = true;

        while (jatszik) {
            CompetitionGame jatek = new CompetitionGame(
                    tabla,
                    jatekos,
                    new Player("Gép", true),
                    nehezseg
            );

            GameController vezerlo = new GameController(
                    jatek,
                    scanner,
                    ranglistaTarolo
            );

            vezerlo.indit();

            if (vezerlo.visszaAFomenube()) {
                return;
            }

            String kov = kovetkezoAkcioBekeres(scanner);
            if ("1".equals(kov)) {
                tabla = ujVeletlenPalya(nehezseg, jarmuDb);
            } else if (!"2".equals(kov)) {
                jatszik = false;
            }
        }
    }

    private String kovetkezoAkcioBekeres(Scanner scanner) {
        System.out.println();
        System.out.println("Mit szeretnél tenni?");
        System.out.println("1 - Új pálya generálása");
        System.out.println("2 - Visszavágó ugyanazon a pályán");
        System.out.println("3 - Vissza a főmenübe");
        System.out.print("Választás: ");

        if (!scanner.hasNextLine()) {
            return "3";
        }
        return scanner.nextLine().trim();
    }

    private void mentettJatekFolytatasa(Scanner scanner) {
        if (mentesFajl == null || !Files.exists(mentesFajl)) {
            System.out.println("Nincs elmentett játék!");
            return;
        }

        try {
            GameSaveManager.MentesAllapot allapot =
                    mentesKezelo.betolt(mentesFajl);

            LOGGER.info(
                    "Mentett játék betöltve: {}",
                    allapot.emberiJatekos().nev()
            );

            CompetitionGame jatek = new CompetitionGame(
                    allapot.emberiTabla(),
                    allapot.gepiTabla(),
                    allapot.emberiJatekos(),
                    allapot.gepiJatekos(),
                    allapot.nehezseg(),
                    allapot.emberiLepesek(),
                    allapot.gepiLepesek(),
                    allapot.emberBefejezte(),
                    allapot.gepBefejezte(),
                    allapot.gepFeladta()
            );

            GameController vezerlo = new GameController(
                    jatek,
                    scanner,
                    ranglistaTarolo
            );

            vezerlo.indit();

        } catch (IOException hiba) {
            LOGGER.warn("Nem sikerült betölteni a mentett játékot.", hiba);
            System.out.println(
                    "A mentés betöltése sikertelen: " + hiba.getMessage()
            );
        }
    }

    private void ranglistaMegjelenitese() {
        List<LeaderboardEntry> bejegyzesek =
                ranglistaTarolo.ranglistaLekerdezese(RANGLISTA_MERETE);

        System.out.println();
        System.out.println("==================================");
        System.out.println("            RANGLISTA");
        System.out.println("==================================");

        if (bejegyzesek.isEmpty()) {
            System.out.println("Még nincs mentett eredmény a ranglistán.");
            return;
        }

        for (int i = 0; i < bejegyzesek.size(); i++) {
            LeaderboardEntry bejegyzes = bejegyzesek.get(i);
            System.out.println(
                    (i + 1) + ". "
                            + bejegyzes.nev()
                            + " - "
                            + bejegyzes.gyozelmek()
                            + " győzelem"
            );
        }
    }

    private AIDifficulty nehezsegBekeres(Scanner scanner) {
        while (true) {
            System.out.println();
            System.out.println("Válassz nehézségi szintet:");
            System.out.println("1 - Könnyű");
            System.out.println("2 - Közepes");
            System.out.println("3 - Nehéz");
            System.out.print("Választás: ");

            if (!scanner.hasNextLine()) {
                return null;
            }

            String valasztas = scanner.nextLine().trim();

            switch (valasztas) {
                case "1" -> {
                    return AIDifficulty.KONNYU;
                }
                case "2" -> {
                    return AIDifficulty.KOZEPES;
                }
                case "3" -> {
                    return AIDifficulty.NEHEZ;
                }
                default -> System.out.println(
                        "Érvénytelen választás! Adj meg 1 és 3 közötti számot."
                );
            }
        }
    }

    private int jarmuDarabszamBekeres(Scanner scanner) {
        while (true) {
            System.out.print("Járművek száma (7-12): ");

            if (!scanner.hasNextLine()) {
                return -1;
            }

            try {
                int jarmuDb = Integer.parseInt(scanner.nextLine().trim());
                if (jarmuDb >= 7 && jarmuDb <= 12) {
                    return jarmuDb;
                }
                System.out.println("A járművek száma 7 és 12 között lehet!");
            } catch (NumberFormatException hiba) {
                System.out.println("Hibás számot adtál meg!");
            }
        }
    }

    private Board ujVeletlenPalya(AIDifficulty nehezseg, int jarmuDb) {
        return palyaGeneralo.general(6, 12, jarmuDb, nehezseg);
    }
}