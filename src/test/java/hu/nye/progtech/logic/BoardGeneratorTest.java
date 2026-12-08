
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleOrientation;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BoardGeneratorTest {

    private final BoardGenerator generalo = new BoardGenerator();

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
}
