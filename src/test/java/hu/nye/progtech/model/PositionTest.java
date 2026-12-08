
package hu.nye.progtech.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    @Test
    void helyesKoordinatakkalLetrehozhato() {
        Position pozicio = new Position(2, 4);

        assertEquals(2, pozicio.sor());
        assertEquals(4, pozicio.oszlop());
    }

    @Test
    void nullaKoordinatakkalLetrehozhato() {
        Position pozicio = new Position(0, 0);

        assertEquals(0, pozicio.sor());
        assertEquals(0, pozicio.oszlop());
    }

    @Test
    void negativSorEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Position(-1, 2)
        );
    }

    @Test
    void negativOszlopEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Position(2, -1)
        );
    }

    @Test
    void mindketNegativKoordinataEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Position(-1, -1)
        );
    }

    @Test
    void azonosKoordinatakEsetenEgyenlo() {
        Position elso = new Position(2, 4);
        Position masodik = new Position(2, 4);

        assertEquals(elso, masodik);
    }

    @Test
    void elteroSorEsetenNemEgyenlo() {
        Position elso = new Position(2, 4);
        Position masodik = new Position(3, 4);

        assertNotEquals(elso, masodik);
    }

    @Test
    void elteroOszlopEsetenNemEgyenlo() {
        Position elso = new Position(2, 4);
        Position masodik = new Position(2, 5);

        assertNotEquals(elso, masodik);
    }

    @Test
    void onmagavalEgyenlo() {
        Position pozicio = new Position(2, 4);

        assertEquals(pozicio, pozicio);
    }

    @Test
    void nullErtekkelNemEgyenlo() {
        Position pozicio = new Position(2, 4);

        assertNotEquals(null, pozicio);
    }

    @Test
    void masTipusuObjektummalNemEgyenlo() {
        Position pozicio = new Position(2, 4);

        assertNotEquals("pozicio", pozicio);
    }

    @Test
    void egyenloObjektumokHashCodeErtekeAzonos() {
        Position elso = new Position(2, 4);
        Position masodik = new Position(2, 4);

        assertEquals(elso.hashCode(), masodik.hashCode());
    }

    @Test
    void toStringTartalmazzaAKoordinatakat() {
        Position pozicio = new Position(2, 4);

        assertTrue(pozicio.toString().contains("2"));
        assertTrue(pozicio.toString().contains("4"));
    }
}
