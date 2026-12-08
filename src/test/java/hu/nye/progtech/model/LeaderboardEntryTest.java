
package hu.nye.progtech.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardEntryTest {

    @Test
    void helyesenLetrehozzaABejegyzest() {
        LeaderboardEntry bejegyzes =
                new LeaderboardEntry("Teszt Elek", 25);

        assertEquals("Teszt Elek", bejegyzes.nev());
        assertEquals(25, bejegyzes.gyozelmek());
    }

    @Test
    void nullaGyozelemIsLehetseges() {
        LeaderboardEntry bejegyzes =
                new LeaderboardEntry("Teszt Elek", 0);

        assertEquals(0, bejegyzes.gyozelmek());
    }

    @Test
    void nemEngedelyeziANullNevet() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardEntry(null, 10)
        );
    }

    @Test
    void nemEngedelyeziAzUresNevet() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardEntry("", 10)
        );
    }

    @Test
    void nemEngedelyeziANegativGyozelmeket() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardEntry("Teszt Elek", -1)
        );
    }

    @Test
    void azonosAdatokkalLetrehozottBejegyzesekEgyenloek() {
        LeaderboardEntry elso =
                new LeaderboardEntry("Teszt Elek", 25);

        LeaderboardEntry masodik =
                new LeaderboardEntry("Teszt Elek", 25);

        assertEquals(elso, masodik);
        assertEquals(elso.hashCode(), masodik.hashCode());
    }

    @Test
    void kulonbozoGyozelmuBejegyzesekNemEgyenloek() {
        LeaderboardEntry elso =
                new LeaderboardEntry("Teszt Elek", 25);

        LeaderboardEntry masodik =
                new LeaderboardEntry("Teszt Elek", 30);

        assertNotEquals(elso, masodik);
    }

    @Test
    void kulonbozoNevuBejegyzesekNemEgyenloek() {
        LeaderboardEntry elso =
                new LeaderboardEntry("Teszt Elek", 25);

        LeaderboardEntry masodik =
                new LeaderboardEntry("Másik Játékos", 25);

        assertNotEquals(elso, masodik);
    }

    @Test
    void nemEgyenloNullErtekkel() {
        LeaderboardEntry bejegyzes =
                new LeaderboardEntry("Teszt Elek", 25);

        assertNotEquals(null, bejegyzes);
    }

    @Test
    void nemEgyenloMasTipusuObjektummal() {
        LeaderboardEntry bejegyzes =
                new LeaderboardEntry("Teszt Elek", 25);

        assertNotEquals("Teszt Elek", bejegyzes);
    }
}
