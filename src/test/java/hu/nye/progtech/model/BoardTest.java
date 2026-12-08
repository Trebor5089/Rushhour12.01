
package hu.nye.progtech.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    private Vehicle jarmu(
            String azonosito,
            int sor,
            int oszlop,
            int hossz,
            VehicleOrientation tajolas
    ) {
        return new Vehicle(
                azonosito,
                VehicleColor.PIROS,
                hossz,
                tajolas,
                new Position(sor, oszlop)
        );
    }

    private Board alapTabla() {
        Vehicle celJarmu = jarmu(
                "A", 2, 0, 2, VehicleOrientation.VIZSZINTES
        );

        return new Board(
                6,
                12,
                List.of(celJarmu)
        );
    }

    @Test
    void helyesAdatokkalLetrehozhatoATabla() {
        Board tabla = alapTabla();

        assertEquals(6, tabla.sorokSzama());
        assertEquals(12, tabla.oszlopokSzama());
        assertEquals(1, tabla.jarmuvek().size());
    }

    @Test
    void ervenytelenMeretEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(0, 12, List.of())
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, 0, List.of())
        );
    }

    @Test
    void nullJarmulistaEsCompositionHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, 12, null)
        );
    }

    @Test
    void palyanKivuliJarmuNemHelyezhetoEl() {
        Vehicle kivuliJarmu = jarmu(
                "A", 2, 11, 2, VehicleOrientation.VIZSZINTES
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, 12, List.of(kivuliJarmu))
        );
    }

    @Test
    void egymasbaUtkOzoJarmuvekNemHelyezhetokEl() {
        Vehicle elso = jarmu(
                "A", 2, 0, 2, VehicleOrientation.VIZSZINTES
        );

        Vehicle masodik = jarmu(
                "B", 2, 1, 2, VehicleOrientation.VIZSZINTES
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, 12, List.of(elso, masodik))
        );
    }

    @Test
    void palyanBeluliPoziciotHelyesenEllenoriz() {
        Board tabla = alapTabla();

        assertTrue(tabla.palyanBelul(new Position(0, 0)));
        assertTrue(tabla.palyanBelul(new Position(5, 11)));

        assertFalse(tabla.palyanBelul(new Position(6, 0)));
        assertFalse(tabla.palyanBelul(new Position(0, 12)));
        assertFalse(tabla.palyanBelul(null));
    }

    @Test
    void jarmuPalyanBeluliElhelyezkedesetEllenorzi() {
        Board tabla = alapTabla();

        Vehicle joJarmu = jarmu(
                "B", 0, 0, 2, VehicleOrientation.FUGGOLEGES
        );

        Vehicle rosszJarmu = jarmu(
                "B", 5, 0, 2, VehicleOrientation.FUGGOLEGES
        );

        assertTrue(tabla.jarmuPalyanBelul(joJarmu));
        assertFalse(tabla.jarmuPalyanBelul(rosszJarmu));
        assertFalse(tabla.jarmuPalyanBelul(null));
    }

    @Test
    void szabadMezoreElhelyezhetoJarmu() {
        Board tabla = alapTabla();

        Vehicle ujJarmu = jarmu(
                "B", 0, 4, 2, VehicleOrientation.VIZSZINTES
        );

        assertTrue(tabla.elhelyezheto(ujJarmu));
    }

    @Test
    void foglaltMezoreNemHelyezhetoElJarmu() {
        Board tabla = alapTabla();

        Vehicle utkozoJarmu = jarmu(
                "B", 2, 0, 2, VehicleOrientation.VIZSZINTES
        );

        assertFalse(tabla.elhelyezheto(utkozoJarmu));
    }

    @Test
    void palyanKivuliJarmuElhelyezhetosegetEllenorzi() {
        Board tabla = alapTabla();

        Vehicle kivuliJarmu = jarmu(
                "B", 5, 0, 2, VehicleOrientation.FUGGOLEGES
        );

        assertFalse(tabla.elhelyezheto(kivuliJarmu));
    }

    @Test
    void vizszintesJarmuMozgathatoJobbra() {
        Board tabla = alapTabla();

        Board ujTabla = tabla.mozgat(new Move("A", 3));

        Vehicle mozgatott = ujTabla.jarmuvek().get(0);

        assertEquals(2, mozgatott.kezdoPozicio().sor());
        assertEquals(3, mozgatott.kezdoPozicio().oszlop());

        // Az eredeti tábla változatlan marad.
        assertEquals(0, tabla.jarmuvek().get(0)
                .kezdoPozicio().oszlop());
    }

    @Test
    void vizszintesJarmuMozgathatoBalra() {
        Vehicle celJarmu = jarmu(
                "A", 2, 3, 2, VehicleOrientation.VIZSZINTES
        );

        Board tabla = new Board(6, 12, List.of(celJarmu));

        Board ujTabla = tabla.mozgat(new Move("A", -2));

        assertEquals(
                1,
                ujTabla.jarmuvek().get(0).kezdoPozicio().oszlop()
        );
    }

    @Test
    void fuggolegesJarmuMozgathatoLefele() {
        Vehicle fuggoleges = jarmu(
                "B", 0, 4, 2, VehicleOrientation.FUGGOLEGES
        );

        Board tabla = new Board(6, 12, List.of(fuggoleges));

        Board ujTabla = tabla.mozgat(new Move("B", 2));

        assertEquals(
                2,
                ujTabla.jarmuvek().get(0).kezdoPozicio().sor()
        );
    }

    @Test
    void nemLetezoJarmuMozgatasaHibatDob() {
        Board tabla = alapTabla();

        assertThrows(
                IllegalArgumentException.class,
                () -> tabla.mozgat(new Move("X", 1))
        );
    }

    @Test
    void nullLepesMozgatasaHibatDob() {
        Board tabla = alapTabla();

        assertThrows(
                IllegalArgumentException.class,
                () -> tabla.mozgat(null)
        );
    }

    @Test
    void palyanKivulreNemLehetMozgatni() {
        Board tabla = alapTabla();

        assertThrows(
                IllegalArgumentException.class,
                () -> tabla.mozgat(new Move("A", -1))
        );
    }

    @Test
    void masikJarmunKeresztulNemLehetMozgatni() {
        Vehicle celJarmu = jarmu(
                "A", 2, 0, 2, VehicleOrientation.VIZSZINTES
        );

        Vehicle akadaly = jarmu(
                "B", 2, 4, 2, VehicleOrientation.FUGGOLEGES
        );

        Board tabla = new Board(
                6,
                12,
                List.of(celJarmu, akadaly)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> tabla.mozgat(new Move("A", 3))
        );
    }

    @Test
    void celJarmuUtanSzabadAzUtHaNincsAkadaly() {
        Board tabla = alapTabla();

        assertTrue(tabla.celJarmuUtanSzabadAzUt("A"));
    }

    @Test
    void celJarmuUtanNemSzabadAzUtHaVanAkadaly() {
        Vehicle celJarmu = jarmu(
                "A", 2, 0, 2, VehicleOrientation.VIZSZINTES
        );

        Vehicle akadaly = jarmu(
                "B", 2, 5, 2, VehicleOrientation.FUGGOLEGES
        );

        Board tabla = new Board(
                6,
                12,
                List.of(celJarmu, akadaly)
        );

        assertFalse(tabla.celJarmuUtanSzabadAzUt("A"));
    }

    @Test
    void nemLetezoCelJarmuEsetenNemSzabadAzUt() {
        Board tabla = alapTabla();

        assertFalse(tabla.celJarmuUtanSzabadAzUt("X"));
    }

    @Test
    void celJarmuKijuthatHaSzabadAzUt() {
        Board tabla = alapTabla();

        assertTrue(tabla.celjarmuKijuthat(new Move("A", 12)));
    }

    @Test
    void celJarmuNemJuthatKiHaAkadalyVanElotte() {
        Vehicle celJarmu = jarmu(
                "A", 2, 0, 2, VehicleOrientation.VIZSZINTES
        );

        Vehicle akadaly = jarmu(
                "B", 2, 5, 2, VehicleOrientation.FUGGOLEGES
        );

        Board tabla = new Board(
                6,
                12,
                List.of(celJarmu, akadaly)
        );

        assertFalse(tabla.celjarmuKijuthat(new Move("A", 12)));
    }

    @Test
    void masikJarmuNemHasznalhatjaACelKijaratot() {
        Board tabla = alapTabla();

        assertFalse(tabla.celjarmuKijuthat(new Move("B", 12)));
    }

    @Test
    void celJarmuNemJuthatKiNegativEltolassal() {
        Board tabla = alapTabla();

        assertFalse(tabla.celjarmuKijuthat(new Move("A", -1)));
    }

    @Test
    void celJarmuEltavolithato() {
        Board tabla = alapTabla();

        Board ujTabla = tabla.jarmuEltavolitasa("A");

        assertTrue(ujTabla.jarmuvek().isEmpty());

        // Az eredeti táblán továbbra is szerepel a céljármű.
        assertEquals(1, tabla.jarmuvek().size());
    }

    @Test
    void nemLetezoJarmuEltavolitasaHibatDob() {
        Board tabla = alapTabla();

        assertThrows(
                IllegalArgumentException.class,
                () -> tabla.jarmuEltavolitasa("X")
        );
    }

    @Test
    void uresAzonositojuJarmuEltavolitasaHibatDob() {
        Board tabla = alapTabla();

        assertThrows(
                IllegalArgumentException.class,
                () -> tabla.jarmuEltavolitasa("")
        );
    }

    @Test
    void aJarmulistaNemModosithatoKivulrol() {
        Board tabla = alapTabla();

        assertThrows(
                UnsupportedOperationException.class,
                () -> tabla.jarmuvek().add(
                        jarmu("B", 0, 4, 2,
                                VehicleOrientation.VIZSZINTES)
                )
        );
    }

    @Test
    void eredetiListaModositasaNemValtoztatjaMegATablat() {
        List<Vehicle> jarmuvek = new ArrayList<>();

        jarmuvek.add(jarmu(
                "A", 2, 0, 2, VehicleOrientation.VIZSZINTES
        ));

        Board tabla = new Board(6, 12, jarmuvek);

        jarmuvek.clear();

        assertEquals(1, tabla.jarmuvek().size());
    }

    @Test
    void azonosAzonositojuJarmuvekNemKerulhetnekATablara() {
        Vehicle elso = jarmu(
                "B", 0, 0, 2, VehicleOrientation.VIZSZINTES
        );

        Vehicle masodik = jarmu(
                "B", 3, 0, 2, VehicleOrientation.VIZSZINTES
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, 12, List.of(elso, masodik))
        );
    }

    @Test
    void nullElemetTartalmazoJarmulistaHibatDob() {
        List<Vehicle> jarmuvek = new ArrayList<>();
        jarmuvek.add(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, 12, jarmuvek)
        );
    }

    @Test
    void tulNagyMozgatasEsetenHibatDob() {
        Board tabla = alapTabla();

        assertThrows(
                IllegalArgumentException.class,
                () -> tabla.mozgat(
                        new Move("A", Integer.MAX_VALUE)
                )
        );
    }

}
