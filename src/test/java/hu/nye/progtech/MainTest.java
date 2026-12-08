
package hu.nye.progtech;

import hu.nye.progtech.logic.AIDifficulty;
import hu.nye.progtech.logic.LeaderboardRepository;
import hu.nye.progtech.model.Board;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    private final InputStream eredetiBemenet = System.in;
    private final PrintStream eredetiKimenet = System.out;

    @TempDir
    Path ideiglenesMappa;

    @AfterEach
    void visszaallitjaABemenetetEsKimenetet() {
        System.setIn(eredetiBemenet);
        System.setOut(eredetiKimenet);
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

    private int jarmuvekSzama(AIDifficulty nehezseg)
            throws ReflectiveOperationException {

        Method metodus = Main.class.getDeclaredMethod(
                "jarmuvekSzama",
                AIDifficulty.class
        );

        metodus.setAccessible(true);

        return (int) metodus.invoke(null, nehezseg);
    }

    private Path palyaFajlKivalasztasa(AIDifficulty nehezseg)
            throws ReflectiveOperationException {

        Method metodus = Main.class.getDeclaredMethod(
                "palyaFajlKivalasztasa",
                AIDifficulty.class
        );

        metodus.setAccessible(true);

        return (Path) metodus.invoke(null, nehezseg);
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
    void konnyuNehezseghezNyolcJarmuvetAd()
            throws ReflectiveOperationException {

        assertEquals(
                8,
                jarmuvekSzama(AIDifficulty.KONNYU)
        );
    }

    @Test
    void kozepesNehezseghezTizJarmuvetAd()
            throws ReflectiveOperationException {

        assertEquals(
                10,
                jarmuvekSzama(AIDifficulty.KOZEPES)
        );
    }

    @Test
    void nehezNehezseghezTizenkettőJarmuvetAd()
            throws ReflectiveOperationException {

        assertEquals(
                12,
                jarmuvekSzama(AIDifficulty.NEHEZ)
        );
    }

    @Test
    void konnyuNehezseghezMegfeleloPalyaFajltValaszt()
            throws ReflectiveOperationException {

        Path konnyuFajl = Path.of(
                "data",
                "palya_konnyu.txt"
        );

        Path alapFajl = Path.of(
                "data",
                "palya.txt"
        );

        Path vartFajl = Files.exists(konnyuFajl)
                ? konnyuFajl
                : alapFajl;

        assertEquals(
                vartFajl,
                palyaFajlKivalasztasa(AIDifficulty.KONNYU)
        );
    }

    @Test
    void kozepesNehezseghezMegfeleloPalyaFajltValaszt()
            throws ReflectiveOperationException {

        assertEquals(
                Path.of("data", "palya_kozepes.txt"),
                palyaFajlKivalasztasa(AIDifficulty.KOZEPES)
        );
    }

    @Test
    void nehezNehezseghezMegfeleloPalyaFajltValaszt()
            throws ReflectiveOperationException {

        assertEquals(
                Path.of("data", "palya_nehez.txt"),
                palyaFajlKivalasztasa(AIDifficulty.NEHEZ)
        );
    }

    @Test
    void palyaBetolteseSikeresHaAKonnyuPalyaFajlLetezik()
            throws ReflectiveOperationException {

        Path palyaFajl = Path.of("data", "palya.txt");
        Path konnyuPalyaFajl = Path.of(
                "data",
                "palya_konnyu.txt"
        );

        assertTrue(
                Files.exists(palyaFajl)
                        || Files.exists(konnyuPalyaFajl),
                "A könnyű pálya fájljának léteznie kell!"
        );

        Method metodus = Main.class.getDeclaredMethod(
                "palyaBetoltese",
                AIDifficulty.class
        );

        metodus.setAccessible(true);

        Board tabla = (Board) metodus.invoke(
                null,
                AIDifficulty.KONNYU
        );

        assertNotNull(tabla);
        assertEquals(6, tabla.sorokSzama());
        assertEquals(12, tabla.oszlopokSzama());
        assertTrue(tabla.jarmuvek().size() >= 7);
    }

    @Test
    void ranglistaKiirjaACimetAJatekosNevetEsAGyozelmeket()
            throws ReflectiveOperationException {

        Path adatbazis = ideiglenesMappa.resolve("ranglista.db");

        LeaderboardRepository ranglista =
                new LeaderboardRepository(adatbazis);

        ranglista.gyozelemRogzitese("Teszt Játékos");

        ByteArrayOutputStream kimenet =
                new ByteArrayOutputStream();

        System.setOut(
                new PrintStream(
                        kimenet,
                        true,
                        StandardCharsets.UTF_8
                )
        );

        Method metodus = Main.class.getDeclaredMethod(
                "ranglistaKiirasa",
                LeaderboardRepository.class
        );

        metodus.setAccessible(true);
        metodus.invoke(null, ranglista);

        String szoveg = kimenet.toString(StandardCharsets.UTF_8);

        assertTrue(szoveg.contains("RANGLISTA"));
        assertTrue(szoveg.contains("Teszt Játékos"));
        assertTrue(szoveg.contains("Győzelmek"));
        assertTrue(szoveg.contains("1"));
    }
}
