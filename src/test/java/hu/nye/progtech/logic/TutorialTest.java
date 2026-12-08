
package hu.nye.progtech.logic;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class TutorialTest {

    @Test
    void tutorialBemutatotKiirjaEsSikeresenVegrehajtja() {
        ByteArrayOutputStream kimenet = new ByteArrayOutputStream();

        PrintStream eredetiKimenet = System.out;
        System.setOut(new PrintStream(kimenet));

        Scanner scanner = new Scanner(
                new ByteArrayInputStream(
                        "\nB\n-1\n\n".getBytes(StandardCharsets.UTF_8)
                )
        );

        try {
            Tutorial tutorial = new Tutorial();

            assertDoesNotThrow(() -> tutorial.indit(scanner));

            String szoveg = kimenet.toString();

            assertTrue(szoveg.contains("RUSH HOUR TUTORIAL"));
            assertTrue(szoveg.contains("A JÁTÉK SZABÁLYAI"));
            assertTrue(szoveg.contains("Sikeres lépés!"));
            assertTrue(szoveg.contains("Sikeresen elvégezted az első lépésedet!"));
        } finally {
            System.setOut(eredetiKimenet);
            scanner.close();
        }
    }

    @Test
    void tutorialHibasElmozdulasUtanIsFolytathato() {
        ByteArrayOutputStream kimenet = new ByteArrayOutputStream();

        PrintStream eredetiKimenet = System.out;
        System.setOut(new PrintStream(kimenet));

        Scanner scanner = new Scanner(
                new ByteArrayInputStream(
                        "\nB\n3\nB\n-1\n\n".getBytes(StandardCharsets.UTF_8)
                )
        );

        try {
            Tutorial tutorial = new Tutorial();

            assertDoesNotThrow(() -> tutorial.indit(scanner));

            assertTrue(kimenet.toString().contains(
                    "Most a B járművet kell egy mezővel felfelé mozgatnod!"
            ));

            assertTrue(kimenet.toString().contains(
                    "Sikeres lépés!"
            ));
        } finally {
            System.setOut(eredetiKimenet);
            scanner.close();
        }
    }

    @Test
    void nullBemenetEsetenHibatDob() {
        Tutorial tutorial = new Tutorial();

        assertThrows(
                IllegalArgumentException.class,
                () -> tutorial.indit(null)
        );
    }
}
