
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Player;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameSaveManagerTest {

    @TempDir
    Path ideiglenesMappa;

    private GameSaveManager mentesKezelo;
    private CompetitionGame jatek;
    private Path mentesFajl;

    @BeforeEach
    void setUp() {

        mentesKezelo = new GameSaveManager();
        mentesFajl = ideiglenesMappa.resolve("mentes.txt");

        Board tabla = tesztTabla();

        Player ember = new Player("Teszt Játékos", false);
        Player gep = new Player("Gép", true);

        jatek = new CompetitionGame(
                tabla,
                ember,
                gep,
                AIDifficulty.KONNYU
        );
    }

    @Test
    void sikeresenElmentiEsVisszatoltiAJatekAllast() throws IOException {

        mentesKezelo.mentes(
                jatek,
                AIDifficulty.KONNYU,
                mentesFajl
        );

        assertTrue(Files.exists(mentesFajl));

        GameSaveManager.MentesAllapot betoltott =
                mentesKezelo.betolt(mentesFajl);

        assertEquals(
                jatek.emberiJatekos().nev(),
                betoltott.emberiJatekos().nev()
        );

        assertEquals(
                jatek.gepiJatekos().nev(),
                betoltott.gepiJatekos().nev()
        );

        assertEquals(
                AIDifficulty.KONNYU,
                betoltott.nehezseg()
        );

        assertEquals(
                jatek.emberiLepesek(),
                betoltott.emberiLepesek()
        );

        assertEquals(
                jatek.gepiLepesek(),
                betoltott.gepiLepesek()
        );

        assertEquals(
                jatek.emberiTabla().jarmuvek().size(),
                betoltott.emberiTabla().jarmuvek().size()
        );

        assertEquals(
                jatek.gepiTabla().jarmuvek().size(),
                betoltott.gepiTabla().jarmuvek().size()
        );
    }

    @Test
    void elmentiAMegvaltozottJarmuPoziciokat() throws IOException {

        Move lepes = new Move("J1", 1);

        assertTrue(jatek.emberiLepes(lepes));

        mentesKezelo.mentes(
                jatek,
                AIDifficulty.KONNYU,
                mentesFajl
        );

        GameSaveManager.MentesAllapot betoltott =
                mentesKezelo.betolt(mentesFajl);

        Vehicle eredetiJarmu = jatek.emberiTabla()
                .jarmuvek()
                .stream()
                .filter(jarmu -> jarmu.azonosito().equals("J1"))
                .findFirst()
                .orElseThrow();

        Vehicle betoltottJarmu = betoltott.emberiTabla()
                .jarmuvek()
                .stream()
                .filter(jarmu -> jarmu.azonosito().equals("J1"))
                .findFirst()
                .orElseThrow();

        assertEquals(
                eredetiJarmu.kezdoPozicio(),
                betoltottJarmu.kezdoPozicio()
        );

        assertEquals(1, betoltott.emberiLepesek());
        assertEquals(0, betoltott.gepiLepesek());
    }

    @Test
    void elmentiAMindketTablaKulonAllapotat() throws IOException {

        assertTrue(jatek.emberiLepes(new Move("J1", 1)));

        mentesKezelo.mentes(
                jatek,
                AIDifficulty.KONNYU,
                mentesFajl
        );

        GameSaveManager.MentesAllapot betoltott =
                mentesKezelo.betolt(mentesFajl);

        Vehicle emberiJarmu = jarmuKeresese(
                betoltott.emberiTabla(),
                "J1"
        );

        Vehicle gepiJarmu = jarmuKeresese(
                betoltott.gepiTabla(),
                "J1"
        );

        assertEquals(1, emberiJarmu.kezdoPozicio().sor());
        assertEquals(0, gepiJarmu.kezdoPozicio().sor());
    }

    @Test
    void hibatDobHaANullJatekotMentene() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mentesKezelo.mentes(
                        null,
                        AIDifficulty.KONNYU,
                        mentesFajl
                )
        );
    }

    @Test
    void hibatDobHaANullNehezsegetMentene() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mentesKezelo.mentes(
                        jatek,
                        null,
                        mentesFajl
                )
        );
    }

    @Test
    void hibatDobHaANullFajlbaMentene() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mentesKezelo.mentes(
                        jatek,
                        AIDifficulty.KONNYU,
                        null
                )
        );
    }

    @Test
    void hibatDobHaANullUtvonalrolTolteneBe() {

        assertThrows(
                IOException.class,
                () -> mentesKezelo.betolt(null)
        );
    }

    @Test
    void hibatDobHaANemLetezikAMentesiFajl() {

        Path nemLetezoFajl = ideiglenesMappa.resolve("nincs.txt");

        assertThrows(
                IOException.class,
                () -> mentesKezelo.betolt(nemLetezoFajl)
        );
    }

    @Test
    void hibatDobHaHibasAMentesiFajlFejlece() throws IOException {

        Files.writeString(
                mentesFajl,
                "HIBAS_MENTES"
        );

        assertThrows(
                IOException.class,
                () -> mentesKezelo.betolt(mentesFajl)
        );
    }

    @Test
    void hibatDobHaHianyzikEgyKotelezoAdat() throws IOException {

        Files.writeString(
                mentesFajl,
                "RUSHHOUR_MENTES;1\n"
        );

        assertThrows(
                IOException.class,
                () -> mentesKezelo.betolt(mentesFajl)
        );
    }

    @Test
    void hibatDobHaHibasAMentesTartalma() throws IOException {

        Files.writeString(
                mentesFajl,
                """
                RUSHHOUR_MENTES;1
                NEHEZSEG;NEMLETEZO
                """
        );

        assertThrows(
                IOException.class,
                () -> mentesKezelo.betolt(mentesFajl)
        );
    }

    private Vehicle jarmuKeresese(Board tabla, String azonosito) {

        return tabla.jarmuvek()
                .stream()
                .filter(jarmu -> jarmu.azonosito().equals(azonosito))
                .findFirst()
                .orElseThrow();
    }

    private Board tesztTabla() {

        List<Vehicle> jarmuvek = List.of(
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
                        new Position(0, 3)
                ),
                new Vehicle(
                        "J2",
                        VehicleColor.ZOLD,
                        3,
                        VehicleOrientation.VIZSZINTES,
                        new Position(0, 5)
                ),
                new Vehicle(
                        "J3",
                        VehicleColor.SARGA,
                        2,
                        VehicleOrientation.FUGGOLEGES,
                        new Position(1, 8)
                ),
                new Vehicle(
                        "J4",
                        VehicleColor.KEK,
                        3,
                        VehicleOrientation.FUGGOLEGES,
                        new Position(3, 2)
                ),
                new Vehicle(
                        "J5",
                        VehicleColor.ZOLD,
                        2,
                        VehicleOrientation.VIZSZINTES,
                        new Position(4, 5)
                ),
                new Vehicle(
                        "J6",
                        VehicleColor.SARGA,
                        2,
                        VehicleOrientation.FUGGOLEGES,
                        new Position(3, 10)
                )
        );

        return new Board(6, 12, jarmuvek);
    }
}
