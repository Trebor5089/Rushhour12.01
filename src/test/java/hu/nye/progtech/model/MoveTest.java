
package hu.nye.progtech.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoveTest {

    @Test
    void helyesAdatokkalLetrehozhato() {
        Move lepes = new Move("A", 3);

        assertEquals("A", lepes.azonosito());
        assertEquals(3, lepes.eltoltas());
    }

    @Test
    void nullAzonositoEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Move(null, 2)
        );
    }

    @Test
    void uresAzonositoEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Move("", 2)
        );
    }

    @Test
    void csakSzokozokbolAlloAzonositoEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Move("   ", 2)
        );
    }

    @Test
    void nullaEltolasEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Move("A", 0)
        );
    }

    @Test
    void negativEltolasIsEngedelyezett() {
        Move lepes = new Move("A", -3);

        assertEquals(-3, lepes.eltoltas());
    }

    @Test
    void azonosAdatokkalLetrehozottLepesekEgyenloek() {
        Move elso = new Move("A", 3);
        Move masodik = new Move("A", 3);

        assertEquals(elso, masodik);
    }

    @Test
    void elteroAzonositoEsetenNemEgyenloek() {
        Move elso = new Move("A", 3);
        Move masodik = new Move("B", 3);

        assertNotEquals(elso, masodik);
    }

    @Test
    void elteroEltolasEsetenNemEgyenloek() {
        Move elso = new Move("A", 3);
        Move masodik = new Move("A", 2);

        assertNotEquals(elso, masodik);
    }

    @Test
    void onmagavalEgyenlo() {
        Move lepes = new Move("A", 3);

        assertEquals(lepes, lepes);
    }

    @Test
    void nullErtekkelNemEgyenlo() {
        Move lepes = new Move("A", 3);

        assertNotEquals(null, lepes);
    }

    @Test
    void masTipusuObjektummalNemEgyenlo() {
        Move lepes = new Move("A", 3);

        assertNotEquals("A", lepes);
    }

    @Test
    void egyenloObjektumokHashCodeErtekeAzonos() {
        Move elso = new Move("A", 3);
        Move masodik = new Move("A", 3);

        assertEquals(elso.hashCode(), masodik.hashCode());
    }

    @Test
    void toStringTartalmazzaAzAdatokat() {
        Move lepes = new Move("A", 3);

        assertTrue(lepes.toString().contains("A"));
        assertTrue(lepes.toString().contains("3"));
    }
    @Test
    void legkisebbIntegerErtekEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Move("A", Integer.MIN_VALUE)
        );
    }
}
