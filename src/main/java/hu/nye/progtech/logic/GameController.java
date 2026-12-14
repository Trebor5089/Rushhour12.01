package hu.nye.progtech.logic;

import hu.nye.progtech.model.LeaderboardEntry;
import hu.nye.progtech.model.Move;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class GameController {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(GameController.class);

    private static final int MAXIMALIS_GEP_LEPES = 1000;
    private static final int RANGLISTA_MERETE = 10;

    private static final Path MENTES_FAJL = Path.of(
            "data",
            "mentes.txt"
    );

    private final CompetitionGame jatek;
    private final BoardPrinter megjelenito;
    private final Scanner scanner;
    private final LeaderboardRepository ranglistaTarolo;
    private final GameSaveManager mentesKezelo;
    private final CoordinateParser koordinataErtelmezo;

    private boolean gyozelemElmentve;
    private boolean visszaAFomenube;

    public GameController(CompetitionGame jatek) {
        this(jatek, new Scanner(System.in));
    }

    public GameController(CompetitionGame jatek, Scanner scanner) {
        this(jatek, scanner, new LeaderboardRepository());
    }

    public GameController(
            CompetitionGame jatek,
            Scanner scanner,
            LeaderboardRepository ranglistaTarolo) {

        if (jatek == null || scanner == null || ranglistaTarolo == null) {
            throw new IllegalArgumentException(
                    "A játék, a bemenet és a ranglistatároló nem lehet null!"
            );
        }

        this.jatek = jatek;
        this.scanner = scanner;
        this.ranglistaTarolo = ranglistaTarolo;
        this.megjelenito = new BoardPrinter();
        this.mentesKezelo = new GameSaveManager();
        this.koordinataErtelmezo = new CoordinateParser();
        this.gyozelemElmentve = false;
        this.visszaAFomenube = false;
    }

    public boolean visszaAFomenube() {
        return visszaAFomenube;
    }

    public void indit() {

        LOGGER.info(
                "Verseny indítása: játékos={}, nehézség={}",
                jatek.emberiJatekos().nev(),
                jatek.nehezseg()
        );

        System.out.println("=== RUSH HOUR VERSENY ===");
        System.out.println("Játékos: " + jatek.emberiJatekos().nev());
        System.out.println("Ellenfél: " + jatek.gepiJatekos().nev());

        while (!jatek.emberBefejezte()) {

            System.out.println("\n=== SAJÁT PÁLYÁD ===");
            megjelenito.megjelenit(jatek.emberiTabla());

            System.out.println(
                    "Lépéseid száma: " + jatek.emberiLepesek()
            );

            jatekMenuKiirasa();

            System.out.print("Választás vagy járműazonosító: ");

            if (!scanner.hasNextLine()) {
                return;
            }

            String azonosito = scanner.nextLine().trim();

            if (azonosito.equalsIgnoreCase("M")
                    || azonosito.equalsIgnoreCase("MENTES")) {

                jatekMentese();
                continue;
            }

            if (azonosito.equalsIgnoreCase("F")) {
                jatekMentese();

                System.out.println(
                        "Visszatérés a főmenübe..."
                );

                visszaAFomenube = true;
                return;
            }

            if (azonosito.equals("0")) {
                System.out.println(
                        "Visszatérés a főmenübe mentés nélkül..."
                );

                visszaAFomenube = true;
                return;
            }

            if (azonosito.isEmpty()) {
                System.out.println(
                        "Nem adtál meg járműazonosítót!"
                );
                continue;
            }

            System.out.print(
                    "Elmozdulás (pl. 2, -1) vagy célkoordináta (pl. f3, c4): "
            );

            if (!scanner.hasNextLine()) {
                return;
            }

            String celBemenet = scanner.nextLine().trim();

            try {
                Move lepes = lepesErtelmezese(azonosito, celBemenet);

                if (jatek.emberiLepes(lepes)) {

                    LOGGER.debug(
                            "Sikeres játékoslépés: {} -> {}",
                            lepes.azonosito(),
                            lepes.eltoltas()
                    );
                    System.out.println("Sikeres lépés!");

                    if (!jatek.gepBefejezte()
                            && !jatek.gepFeladta()) {
                        gepLepesMegjelenitese();
                    }

                } else {
                    System.out.println("Érvénytelen lépés!");
                }

            } catch (IllegalArgumentException hiba) {
                System.out.println(hiba.getMessage());
            }
        }

        System.out.println("\nKijuttattad a céljárművet!");
        LOGGER.info("A játékos kijuttatta a céljárművet.");

        int gepiProbalkozasok = 0;

        while (!jatek.gepBefejezte()
                && !jatek.gepFeladta()
                && gepiProbalkozasok < MAXIMALIS_GEP_LEPES) {

            boolean sikeres = jatek.gepAutomatikusLepes();

            if (!sikeres) {
                System.out.println(
                        "A gép nem tudott további lépést tenni."
                );
                break;
            }

            gepiProbalkozasok++;

            gepAllapotMegjelenitese();
        }

        if (!jatek.gepBefejezte()
                && !jatek.gepFeladta()
                && gepiProbalkozasok >= MAXIMALIS_GEP_LEPES) {

            LOGGER.warn("A gép elérte a maximális lépéskorlátot.");
            System.out.println(
                    "A gép elérte az 1000 további lépéses korlátot."
            );

            jatek.gepFelad();
        }

        eredmenyMegjelenitese();
        ranglistaMegjelenitese();
    }

    private Move lepesErtelmezese(String azonosito, String celBemenet) {
        if (celBemenet == null || celBemenet.isBlank()) {
            throw new IllegalArgumentException(
                    "Hibás bevitel! Adj meg eltolást (pl. 2, -1) vagy célkoordinátát (pl. f3, c4)!"
            );
        }

        try {
            int eltoltas = Integer.parseInt(celBemenet);
            return new Move(azonosito, eltoltas);
        } catch (NumberFormatException ignored) {
            return koordinataErtelmezo.lepestKiszamol(
                    jatek.emberiTabla(),
                    azonosito,
                    celBemenet
            );
        }
    }

    private void jatekMenuKiirasa() {

        System.out.println();
        System.out.println("=== JÁTÉK MENÜ ===");
        System.out.println("M - Játékállás mentése és folytatás");
        System.out.println("F - Mentés és visszatérés a főmenübe");
        System.out.println("0 - Visszatérés a főmenübe mentés nélkül");
        System.out.println("Vagy add meg a mozgatandó jármű azonosítóját.");
    }

    private void jatekMentese() {

        try {
            mentesKezelo.mentes(
                    jatek,
                    jatek.nehezseg(),
                    MENTES_FAJL
            );

            LOGGER.info("Játékállás elmentve: {}", MENTES_FAJL);

            System.out.println(
                    "A játékállás sikeresen elmentve ide: "
                            + MENTES_FAJL
            );

        } catch (IOException | IllegalArgumentException hiba) {
            LOGGER.error("Hiba a játékállás mentésekor.", hiba);
            System.out.println(
                    "Nem sikerült elmenteni a játékot: "
                            + hiba.getMessage()
            );
        }
    }

    private void gepLepesMegjelenitese() {

        if (jatek.gepAutomatikusLepes()) {
            gepAllapotMegjelenitese();
        } else {
            System.out.println(
                    "A gép nem tudott további lépést tenni."
            );
        }
    }

    private void gepAllapotMegjelenitese() {

        System.out.println("\n=== A GÉP LÉPETT ===");

        System.out.println(
                "Gép lépéseinek száma: " + jatek.gepiLepesek()
        );

        megjelenito.megjelenit(jatek.gepiTabla());
    }

    private void eredmenyMegjelenitese() {

        System.out.println("\n=== VERSENY EREDMÉNYE ===");

        System.out.println(
                jatek.emberiJatekos().nev()
                        + " lépéseinek száma: "
                        + jatek.emberiLepesek()
        );

        System.out.println(
                jatek.gepiJatekos().nev()
                        + " lépéseinek száma: "
                        + jatek.gepiLepesek()
        );

        if (jatek.jatekVege()) {

            System.out.println(jatek.eredmeny());
            LOGGER.info("Verseny vége: {}", jatek.eredmeny());

            if (jatek.emberNyert() && !gyozelemElmentve) {

                ranglistaTarolo.gyozelemRogzitese(
                        jatek.emberiJatekos().nev()
                );

                gyozelemElmentve = true;

                System.out.println(
                        "A győzelmedet elmentettük a ranglistába!"
                );
            }

        } else {
            System.out.println(
                    "A verseny nem fejeződött be teljesen."
            );
        }
    }

    private void ranglistaMegjelenitese() {

        System.out.println("\n=== TOP 10 RANGLISTA ===");

        List<LeaderboardEntry> ranglista =
                ranglistaTarolo.ranglistaLekerdezese(
                        RANGLISTA_MERETE
                );

        if (ranglista.isEmpty()) {
            System.out.println("A ranglista jelenleg üres.");
            return;
        }

        for (int i = 0; i < ranglista.size(); i++) {

            LeaderboardEntry bejegyzes = ranglista.get(i);

            System.out.println(
                    (i + 1) + ". "
                            + bejegyzes.nev()
                            + " - "
                            + bejegyzes.gyozelmek()
                            + " győzelem"
            );
        }
    }
}