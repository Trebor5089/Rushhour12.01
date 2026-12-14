package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardGeneratorTest {

    private final BoardGenerator generalo =
            new BoardGenerator(new Random(42L));

    @Test
    void nullVeletlenGeneratorEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new BoardGenerator(null)
        );
    }

    @Test
    void tulKevesSorEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> generalo.general(5, 12, 7)
        );
    }

    @Test
    void tulKevesOszlopEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> generalo.general(6, 11, 7)
        );
    }

    @Test
    void tulKevesJarmuEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> generalo.general(6, 12, 6)
        );
    }

    @Test
    void nullNehezsegEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> generalo.general(6, 12, 7, null)
        );
    }

    @Test
    void megfeleloParameterekkelPalyaGeneralhato() {
        Board tabla = generalo.general(6, 12, 7);

        assertNotNull(tabla);
        assertEquals(6, tabla.sorokSzama());
        assertEquals(12, tabla.oszlopokSzama());
        assertEquals(7, tabla.jarmuvek().size());
    }

    @Test
    void mindenJarmunekEgyediAzonositojaVan() {
        Board tabla = generalo.general(6, 12, 7);

        Set<String> azonositoK = new HashSet<>();

        for (Vehicle jarmu : tabla.jarmuvek()) {
            azonositoK.add(jarmu.azonosito());
        }

        assertEquals(
                tabla.jarmuvek().size(),
                azonositoK.size()
        );
    }

    @Test
    void mindenJarmuAPalyaTeruletenBelulVan() {
        Board tabla = generalo.general(6, 12, 7);

        for (Vehicle jarmu : tabla.jarmuvek()) {
            assertTrue(
                    tabla.jarmuPalyanBelul(jarmu),
                    "A jármű kilóg a pályáról: " + jarmu.azonosito()
            );
        }
    }

    @Test
    void mindenGeneraltPalyanVanCeljarmu() {
        Board tabla = generalo.general(6, 12, 7);

        boolean celJarmuMegtalalhato = tabla.jarmuvek()
                .stream()
                .anyMatch(jarmu -> jarmu.azonosito().equals("A"));

        assertTrue(celJarmuMegtalalhato);
    }

    @Test
    void aJarmuvekNemFedhetikEgymast() {
        Board tabla = generalo.general(6, 12, 7);

        boolean[][] foglaltMezok = new boolean[
                tabla.sorokSzama()
                ][tabla.oszlopokSzama()];

        for (Vehicle jarmu : tabla.jarmuvek()) {

            int sor = jarmu.kezdoPozicio().sor();
            int oszlop = jarmu.kezdoPozicio().oszlop();

            for (int i = 0; i < jarmu.hossz(); i++) {

                int vizsgaltSor = sor;
                int vizsgaltOszlop = oszlop;

                if (jarmu.tajolas() == VehicleOrientation.VIZSZINTES) {
                    vizsgaltOszlop += i;
                } else {
                    vizsgaltSor += i;
                }

                assertFalse(
                        foglaltMezok[vizsgaltSor][vizsgaltOszlop],
                        "Két jármű ugyanazt a mezőt foglalja el!"
                );

                foglaltMezok[vizsgaltSor][vizsgaltOszlop] = true;
            }
        }
    }

    @Test
    void aCeljarmuKijaratanakKezdetbenBlokkoltnakKellLennie() {
        Board tabla = generalo.general(6, 12, 7);

        assertFalse(
                tabla.celjarmuKijuthat(
                        new Move("A", tabla.oszlopokSzama())
                ),
                "A céljármű kijáratának kezdetben blokkoltnak kell lennie!"
        );
    }

    @Test
    void nullTablaEsetenNemFelelMegANehezsegnek() {
        assertFalse(
                generalo.megfelelNehezsegnek(
                        null,
                        AIDifficulty.KONNYU
                )
        );
    }

    @Test
    void nullNehezsegEsetenNemFelelMegANehezsegnek() {
        Board tabla = konnyuPalyaLetrehozasa();

        assertFalse(
                generalo.megfelelNehezsegnek(tabla, null)
        );
    }

    @Test
    void konnyuMegoldhatoPalyaMegfelel() {
        Board tabla = konnyuPalyaLetrehozasa();

        assertTrue(
                generalo.megfelelNehezsegnek(
                        tabla,
                        AIDifficulty.KONNYU
                )
        );
    }

    @Test
    void kozepesMegoldhatoPalyaMegfelel() {
        Board tabla = kozepesPalyaLetrehozasa();

        assertTrue(
                generalo.megfelelNehezsegnek(
                        tabla,
                        AIDifficulty.KOZEPES
                )
        );
    }

    @Test
    void nehezPalyaElutasitasraKerulHaNemElegOsszetett() {
        Board tabla = nehezsegiKovetelmenyeketNemTeljesitoPalya();

        assertFalse(
                generalo.megfelelNehezsegnek(
                        tabla,
                        AIDifficulty.NEHEZ
                )
        );
    }

    @Test
    void celjarmuNelkulNemFogadhatoElAPalya() {
        Board tabla = new Board(
                6,
                12,
                List.of()
        );

        assertFalse(
                generalo.megfelelNehezsegnek(
                        tabla,
                        AIDifficulty.KONNYU
                )
        );
    }

    @Test
    void tartalekPalyaGeneralasaMegfeleloMeretuTablatAd() {
        Board tabla = generalo.tartalekPalyaGeneralasa(6, 12, 12);

        assertNotNull(tabla);
        assertEquals(6, tabla.sorokSzama());
        assertEquals(12, tabla.oszlopokSzama());
    }

    @Test
    void tartalekPalyaNegyAkadalytTartalmazACelJarmuUtjaban() {
        Board tabla = generalo.tartalekPalyaGeneralasa(6, 12, 12);

        Vehicle celJarmu = tabla.jarmuvek()
                .stream()
                .filter(jarmu -> jarmu.azonosito().equals("A"))
                .findFirst()
                .orElseThrow();

        int celSor = celJarmu.kezdoPozicio().sor();

        for (int i = 1; i <= 4; i++) {
            String azonosito = "J" + i;

            Vehicle akadaly = tabla.jarmuvek()
                    .stream()
                    .filter(jarmu ->
                            jarmu.azonosito().equals(azonosito))
                    .findFirst()
                    .orElseThrow();

            assertEquals(
                    VehicleOrientation.FUGGOLEGES,
                    akadaly.tajolas()
            );

            assertEquals(
                    celSor,
                    akadaly.kezdoPozicio().sor()
            );
        }
    }

    @Test
    void tartalekPalyaCeljarmuveKijuttathato() {
        for (int seed = 0; seed < 50; seed++) {
            BoardGenerator determinisztikusGeneral =
                    new BoardGenerator(new Random(seed));

            Board tabla = determinisztikusGeneral
                    .tartalekPalyaGeneralasa(6, 12, 12);

            for (int i = 1; i <= 4; i++) {
                tabla = tabla.mozgat(
                        new Move("J" + i, 1)
                );
            }

            assertTrue(
                    tabla.celjarmuKijuthat(
                            new Move("A", tabla.oszlopokSzama())
                    ),
                    "A négy akadály elmozdítása után a céljárműnek ki kell jutnia!"
            );
        }
    }

    private Board konnyuPalyaLetrehozasa() {
        return new Board(
                6,
                12,
                List.of(
                        jarmu(
                                "A",
                                VehicleColor.PIROS,
                                VehicleOrientation.VIZSZINTES,
                                0,
                                0
                        ),
                        jarmu(
                                "J1",
                                VehicleColor.KEK,
                                VehicleOrientation.FUGGOLEGES,
                                0,
                                2
                        )
                )
        );
    }

    private Board kozepesPalyaLetrehozasa() {
        return new Board(
                6,
                12,
                List.of(
                        jarmu(
                                "A",
                                VehicleColor.PIROS,
                                VehicleOrientation.VIZSZINTES,
                                0,
                                0
                        ),
                        jarmu(
                                "J1",
                                VehicleColor.KEK,
                                VehicleOrientation.FUGGOLEGES,
                                0,
                                2
                        ),
                        jarmu(
                                "J2",
                                VehicleColor.ZOLD,
                                VehicleOrientation.FUGGOLEGES,
                                0,
                                4
                        )
                )
        );
    }

    private Board nehezsegiKovetelmenyeketNemTeljesitoPalya() {
        return new Board(
                6,
                12,
                List.of(
                        jarmu(
                                "A",
                                VehicleColor.PIROS,
                                VehicleOrientation.VIZSZINTES,
                                0,
                                0
                        ),
                        jarmu(
                                "J1",
                                VehicleColor.KEK,
                                VehicleOrientation.FUGGOLEGES,
                                0,
                                2
                        ),
                        jarmu(
                                "J2",
                                VehicleColor.ZOLD,
                                VehicleOrientation.FUGGOLEGES,
                                0,
                                4
                        ),
                        jarmu(
                                "J3",
                                VehicleColor.SARGA,
                                VehicleOrientation.FUGGOLEGES,
                                0,
                                6
                        )
                )
        );
    }

    private Vehicle jarmu(
            String azonosito,
            VehicleColor szin,
            VehicleOrientation tajolas,
            int sor,
            int oszlop
    ) {
        return new Vehicle(
                azonosito,
                szin,
                2,
                tajolas,
                new Position(sor, oszlop)
        );
    }
}