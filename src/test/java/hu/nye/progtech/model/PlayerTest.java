
package hu.nye.progtech.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void helyesenLetrehozzaAzEmberiJatekost() {
        Player jatekos = new Player("Teszt Elek", false);

        assertEquals("Teszt Elek", jatekos.nev());
        assertFalse(jatekos.gepiJatekos());
    }

    @Test
    void helyesenLetrehozzaAGepiJatekost() {
        Player jatekos = new Player("Gép", true);

        assertEquals("Gép", jatekos.nev());
        assertTrue(jatekos.gepiJatekos());
    }

    @Test
    void nemEngedelyeziANullNevet() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Player(null, false)
        );
    }

    @Test
    void nemEngedelyeziAzUresNevet() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Player("", false)
        );
    }

    @Test
    void nemEngedelyeziACsakSzokozNevet() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Player("   ", false)
        );
    }

    @Test
    void azonosAdatokkalLetrehozottJatekosokEgyenloek() {
        Player elso = new Player("Teszt Elek", false);
        Player masodik = new Player("Teszt Elek", false);

        assertEquals(elso, masodik);
        assertEquals(elso.hashCode(), masodik.hashCode());
    }

    @Test
    void kulonbozoNevuJatekosokNemEgyenloek() {
        Player elso = new Player("Teszt Elek", false);
        Player masodik = new Player("Másik Játékos", false);

        assertNotEquals(elso, masodik);
    }

    @Test
    void emberiEsGepiJatekosNemEgyenlo() {
        Player ember = new Player("Teszt", false);
        Player gep = new Player("Teszt", true);

        assertNotEquals(ember, gep);
    }

    @Test
    void nemEgyenloNullErtekkel() {
        Player jatekos = new Player("Teszt", false);

        assertNotEquals(null, jatekos);
    }

    @Test
    void nemEgyenloMasTipusuObjektummal() {
        Player jatekos = new Player("Teszt", false);

        assertNotEquals("Teszt", jatekos);
    }
}
