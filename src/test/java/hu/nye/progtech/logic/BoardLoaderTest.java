
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class BoardLoaderTest {

    @TempDir
    Path ideiglenesMappa;

    private final BoardLoader betolto = new BoardLoader();

    private Path palyaFajlLetrehozasa(String tartalom)
            throws IOException {

        Path fajl = ideiglenesMappa.resolve("palya.txt");

        Files.writeString(fajl, tartalom);

        return fajl;
    }

    private String ervenyesPalya() {
        return """
                # Pályaméret
                6;12

                # azonosító;szín;hossz;tájolás;sor;oszlop
                A;PIROS;2;VIZSZINTES;2;0
                J1;KEK;2;FUGGOLEGES;0;3
                J2;ZOLD;3;VIZSZINTES;0;5
                J3;SARGA;2;FUGGOLEGES;1;8
                J4;KEK;3;FUGGOLEGES;3;2
                J5;ZOLD;2;VIZSZINTES;4;5
                J6;SARGA;2;FUGGOLEGES;3;10
                """;
    }

    @Test
    void ervenyesPalyaBetolteseSikeres() throws IOException {

        Path fajl = palyaFajlLetrehozasa(ervenyesPalya());

        Board tabla = betolto.betolt(fajl);

        assertEquals(6, tabla.sorokSzama());
        assertEquals(12, tabla.oszlopokSzama());
        assertEquals(7, tabla.jarmuvek().size());
    }

    @Test
    void hianyzoFajlEsletenIOExceptionDob() {

        Path fajl = ideiglenesMappa.resolve("nemletezik.txt");

        assertThrows(
                IOException.class,
                () -> betolto.betolt(fajl)
        );
    }

    @Test
    void nullFajlUtvonalEsletenKiveteltDob() {

        assertThrows(
                IllegalArgumentException.class,
                () -> betolto.betolt(null)
        );
    }

    @Test
    void uresFajlEsletenKiveteltDob() throws IOException {

        Path fajl = palyaFajlLetrehozasa("");

        assertThrows(
                IllegalArgumentException.class,
                () -> betolto.betolt(fajl)
        );
    }

    @Test
    void hibasPalyaMeretEsletenKiveteltDob() throws IOException {

        Path fajl = palyaFajlLetrehozasa("""
                hat;12
                """);

        assertThrows(
                IllegalArgumentException.class,
                () -> betolto.betolt(fajl)
        );
    }

    @Test
    void tulKicsiPalyaEsletenKiveteltDob() throws IOException {

        Path fajl = palyaFajlLetrehozasa("""
                5;10
                """);

        assertThrows(
                IllegalArgumentException.class,
                () -> betolto.betolt(fajl)
        );
    }

    @Test
    void hianyzoCeljarmuEsletenKiveteltDob() throws IOException {

        String palya = """
                6;12
                J1;KEK;2;FUGGOLEGES;0;3
                J2;ZOLD;3;VIZSZINTES;0;5
                J3;SARGA;2;FUGGOLEGES;1;8
                J4;KEK;3;FUGGOLEGES;3;2
                J5;ZOLD;2;VIZSZINTES;4;5
                J6;SARGA;2;FUGGOLEGES;3;10
                J7;KEK;2;VIZSZINTES;5;7
                """;

        Path fajl = palyaFajlLetrehozasa(palya);

        assertThrows(
                IllegalArgumentException.class,
                () -> betolto.betolt(fajl)
        );
    }

    @Test
    void tulKevesJarmuEsletenKiveteltDob() throws IOException {

        Path fajl = palyaFajlLetrehozasa("""
                6;12
                A;PIROS;2;VIZSZINTES;2;0
                J1;KEK;2;FUGGOLEGES;0;3
                J2;ZOLD;3;VIZSZINTES;0;5
                """);

        assertThrows(
                IllegalArgumentException.class,
                () -> betolto.betolt(fajl)
        );
    }

    @Test
    void hianyosJarmuAdatokEsletenKiveteltDob()
            throws IOException {

        Path fajl = palyaFajlLetrehozasa("""
                6;12
                A;PIROS;2;VIZSZINTES;2
                """);

        assertThrows(
                IllegalArgumentException.class,
                () -> betolto.betolt(fajl)
        );
    }

    @Test
    void utkozoJarmuvekEsletenKiveteltDob() throws IOException {

        String palya = """
                6;12
                A;PIROS;2;VIZSZINTES;2;0
                J1;KEK;2;FUGGOLEGES;0;3
                J2;ZOLD;3;VIZSZINTES;0;5
                J3;SARGA;2;FUGGOLEGES;1;8
                J4;KEK;3;FUGGOLEGES;3;2
                J5;ZOLD;2;VIZSZINTES;4;5
                J6;SARGA;2;FUGGOLEGES;3;5
                """;

        Path fajl = palyaFajlLetrehozasa(palya);

        assertThrows(
                IllegalArgumentException.class,
                () -> betolto.betolt(fajl)
        );
    }
}
