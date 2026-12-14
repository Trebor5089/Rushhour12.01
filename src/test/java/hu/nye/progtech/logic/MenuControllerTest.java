package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Player;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MenuControllerTest {

    @TempDir
    Path tempDir;

    private PlayerProfileManager profilKezeloElokeszitese() {
        PlayerProfileManager profil = new PlayerProfileManager();
        profil.nevMentese("Robi");
        profil.tutorialTeljesitesMentese();
        return profil;
    }

    private MenuController vezerloLetrehozasa(Path mentesFajl) {
        return new MenuController(
                new GameSaveManager(),
                profilKezeloElokeszitese(),
                new Tutorial(),
                new BoardGenerator(new Random(42L)),
                new LeaderboardRepository(tempDir.resolve("rushhour.db")),
                mentesFajl
        );
    }

    @Test
    void kilepesMenuPontMukodik() {
        MenuController menu = vezerloLetrehozasa(
                tempDir.resolve("mentes.txt")
        );
        Scanner scanner = new Scanner("6\n");

        assertDoesNotThrow(() -> menu.start(scanner));
    }

    @Test
    void ranglistaEsTutorialMenuPontokLefutnak() {
        MenuController menu = vezerloLetrehozasa(
                tempDir.resolve("mentes.txt")
        );
        Scanner scanner = new Scanner("3\n4\n\nB\n-1\n\n6\n");

        assertDoesNotThrow(() -> menu.start(scanner));
    }

    @Test
    void jatekosnevModositasMukodik() {
        PlayerProfileManager profil = profilKezeloElokeszitese();

        MenuController menu = new MenuController(
                new GameSaveManager(),
                profil,
                new Tutorial(),
                new BoardGenerator(new Random(42L)),
                new LeaderboardRepository(tempDir.resolve("rushhour.db")),
                tempDir.resolve("mentes.txt")
        );

        Scanner scanner = new Scanner("5\n\n5\nUjNev\n6\n");
        menu.start(scanner);

        assertEquals("UjNev", profil.nevBetoltese());
    }

    @Test
    void ujJatekInditasaEsKilepesMukodik() {
        MenuController menu = vezerloLetrehozasa(
                tempDir.resolve("mentes.txt")
        );
        // 1: Uj jatek -> 9 (ervenytelen), 1 (Konnyu) -> abc (hibas), 5 (tul kicsi), 7 (ervenyes) -> 0 (vissza a fomenube) -> 6 (kilepes)
        Scanner scanner = new Scanner("1\n9\n1\nabc\n5\n7\n0\n6\n");

        assertDoesNotThrow(() -> menu.start(scanner));
    }

    @Test
    void ervenytelenMenuValasztasEsHianyzoMentesKezelese() {
        MenuController menu = vezerloLetrehozasa(
                tempDir.resolve("nem_letezo_mentes.txt")
        );
        Scanner scanner = new Scanner("9\n2\n6\n");

        assertDoesNotThrow(() -> menu.start(scanner));
    }

    @Test
    void mentettJatekFolytatasaEsVisszateresMukodik() throws IOException {
        Path mentesFajl = tempDir.resolve("mentes.txt");
        GameSaveManager mentesKezelo = new GameSaveManager();

        Board tabla = new Board(
                6,
                12,
                List.of(
                        new Vehicle(
                                "A",
                                VehicleColor.PIROS,
                                2,
                                VehicleOrientation.VIZSZINTES,
                                new Position(2, 0)
                        ),
                        new Vehicle(
                                "J1",
                                VehicleColor.KEK,
                                2,
                                VehicleOrientation.FUGGOLEGES,
                                new Position(2, 3)
                        )
                )
        );

        CompetitionGame jatek = new CompetitionGame(
                tabla,
                new Player("Robi", false),
                new Player("Gép", true),
                AIDifficulty.KONNYU
        );
        mentesKezelo.mentes(jatek, AIDifficulty.KONNYU, mentesFajl);

        MenuController menu = vezerloLetrehozasa(mentesFajl);
        Scanner scanner = new Scanner("2\n0\n6\n");

        assertDoesNotThrow(() -> menu.start(scanner));
    }
}