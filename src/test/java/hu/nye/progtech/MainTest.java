
package hu.nye.progtech;

import hu.nye.progtech.logic.AIDifficulty;
import hu.nye.progtech.model.Board;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    private final InputStream eredetiBemenet = System.in;

    @AfterEach
    void visszaallitjaABemenetet() {
        System.setIn(eredetiBemenet);
    }

    private Scanner scannerLetrehozasa(String bemenet) {
        return new Scanner(
                new ByteArrayInputStream(
                        bemenet.getBytes(StandardCharsets.UTF_8)
                )
        );
    }

    private AIDifficulty nehezsegValasztasa(String bemenet)
            throws ReflectiveOperationException {

        Scanner scanner = scannerLetrehozasa(bemenet);

        Method metodus = Main.class.getDeclaredMethod(
                "nehezsegValasztasa",
                Scanner.class
        );

        metodus.setAccessible(true);

        return (AIDifficulty) metodus.invoke(null, scanner);
    }

    private String jatekosNevBekerese(String bemenet)
            throws ReflectiveOperationException {

        Scanner scanner = scannerLetrehozasa(bemenet);

        Method metodus = Main.class.getDeclaredMethod(
                "jatekosNevBekerese",
                Scanner.class
        );

        metodus.setAccessible(true);

        return (String) metodus.invoke(null, scanner);
    }

    @Test
    void mainObjektumLetrehozhato() {
        assertDoesNotThrow(Main::new);
    }

    @Test
    void egyesValasztasKonnyuNehezsegetAd()
            throws ReflectiveOperationException {

        assertEquals(
                AIDifficulty.KONNYU,
                nehezsegValasztasa("1\n")
        );
    }

    @Test
    void kettesValasztasKozepesNehezsegetAd()
            throws ReflectiveOperationException {

        assertEquals(
                AIDifficulty.KOZEPES,
                nehezsegValasztasa("2\n")
        );
    }

    @Test
    void harmasValasztasNehezNehezsegetAd()
            throws ReflectiveOperationException {

        assertEquals(
                AIDifficulty.NEHEZ,
                nehezsegValasztasa("3\n")
        );
    }

    @Test
    void hibasValasztasUtanIsElfogadjaAHelyesValaszt()
            throws ReflectiveOperationException {

        assertEquals(
                AIDifficulty.KOZEPES,
                nehezsegValasztasa("4\nabc\n2\n")
        );
    }

    @Test
    void ervenyesJatekosnevetElfogadja()
            throws ReflectiveOperationException {

        assertEquals(
                "Robi",
                jatekosNevBekerese("Robi\n")
        );
    }

    @Test
    void uresNevUtanElfogadjaAzErvenyesNevet()
            throws ReflectiveOperationException {

        assertEquals(
                "Robi",
                jatekosNevBekerese("\n   \nRobi\n")
        );
    }

    @Test
    void palyaBetolteseSikeresHaAFajlLetezik()
            throws ReflectiveOperationException {

        Path palyaFajl = Path.of("data", "palya.txt");

        assertTrue(
                Files.exists(palyaFajl),
                "A data/palya.txt fájlnak léteznie kell!"
        );

        Method metodus = Main.class.getDeclaredMethod(
                "palyaBetoltese"
        );

        metodus.setAccessible(true);

        Board tabla = (Board) metodus.invoke(null);

        assertNotNull(tabla);
        assertEquals(6, tabla.sorokSzama());
        assertEquals(12, tabla.oszlopokSzama());
        assertTrue(tabla.jarmuvek().size() >= 7);
    }
}
