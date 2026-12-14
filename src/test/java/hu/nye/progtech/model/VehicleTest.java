package hu.nye.progtech.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VehicleTest {

    private Vehicle alapJarmu() {
        return new Vehicle(
                "A",
                VehicleColor.PIROS,
                2,
                VehicleOrientation.VIZSZINTES,
                new Position(2, 0)
        );
    }

    @Test
    void helyesAdatokkalLetrehozhato() {
        Vehicle jarmu = alapJarmu();

        assertEquals("A", jarmu.azonosito());
        assertEquals(VehicleColor.PIROS, jarmu.szin());
        assertEquals(2, jarmu.hossz());
        assertEquals(VehicleOrientation.VIZSZINTES, jarmu.tajolas());
        assertEquals(new Position(2, 0), jarmu.kezdoPozicio());
    }

    @Test
    void haromMezohosszuJarmuLetrehozhato() {
        Vehicle jarmu = new Vehicle(
                "B", VehicleColor.KEK, 3,
                VehicleOrientation.FUGGOLEGES,
                new Position(0, 2)
        );

        assertEquals(3, jarmu.hossz());
    }

    @Test
    void nullAzonositoEsetenHibatDob() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle(null, VehicleColor.PIROS, 2,
                        VehicleOrientation.VIZSZINTES, new Position(0, 0)));
    }

    @Test
    void uresAzonositoEsetenHibatDob() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle("", VehicleColor.PIROS, 2,
                        VehicleOrientation.VIZSZINTES, new Position(0, 0)));
    }

    @Test
    void ervenytelenHosszEsetenHibatDob() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle("A", VehicleColor.PIROS, 1,
                        VehicleOrientation.VIZSZINTES, new Position(0, 0)));

        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle("A", VehicleColor.PIROS, 4,
                        VehicleOrientation.VIZSZINTES, new Position(0, 0)));
    }

    @Test
    void nullSzinEsetenHibatDob() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle("A", null, 2,
                        VehicleOrientation.VIZSZINTES, new Position(0, 0)));
    }

    @Test
    void nullTajolasEsetenHibatDob() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle("A", VehicleColor.PIROS, 2,
                        null, new Position(0, 0)));
    }

    @Test
    void nullKezdoPozicioEsetenHibatDob() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle("A", VehicleColor.PIROS, 2,
                        VehicleOrientation.VIZSZINTES, null));
    }

    @Test
    void azonosAdatokkalLetrehozottJarmuvekEgyenloek() {
        Vehicle elso = alapJarmu();
        Vehicle masodik = alapJarmu();

        assertEquals(elso, masodik);
        assertEquals(elso.hashCode(), masodik.hashCode());
    }

    @Test
    void elteroPoziciojuJarmuvekNemEgyenloek() {
        Vehicle elso = alapJarmu();
        Vehicle masodik = new Vehicle(
                "A", VehicleColor.PIROS, 2,
                VehicleOrientation.VIZSZINTES, new Position(2, 1)
        );

        assertNotEquals(elso, masodik);
    }

    @Test
    void elteroAzonositojuJarmuvekNemEgyenloek() {
        assertNotEquals(alapJarmu(), new Vehicle(
                "B", VehicleColor.PIROS, 2,
                VehicleOrientation.VIZSZINTES, new Position(2, 0)
        ));
    }

    @Test
    void onmagavalEgyenlo() {
        Vehicle jarmu = alapJarmu();
        assertEquals(jarmu, jarmu);
    }

    @Test
    void nullErtekkelNemEgyenlo() {
        assertNotEquals(null, alapJarmu());
    }

    @Test
    void masTipusuObjektummalNemEgyenlo() {
        assertNotEquals("A", alapJarmu());
    }

    @Test
    void toStringTartalmazzaAJarmuAdatait() {
        Vehicle jarmu = alapJarmu();

        assertTrue(jarmu.toString().contains("A"));
        assertTrue(jarmu.toString().contains("PIROS"));
        assertTrue(jarmu.toString().contains("2"));
        assertTrue(jarmu.toString().contains("VIZSZINTES"));
    }

    @Test
    void csakSzokozokbolAlloAzonositoEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicle(
                        "   ",
                        VehicleColor.PIROS,
                        2,
                        VehicleOrientation.VIZSZINTES,
                        new Position(0, 0)
                )
        );
    }
}