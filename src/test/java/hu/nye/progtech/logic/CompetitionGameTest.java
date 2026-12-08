
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Player;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CompetitionGameTest {

    private Player ember() {
        return new Player("Játékos", false);
    }

    private Player gep() {
        return new Player("Gép", true);
    }

    private Board nyitottTabla() {
        List<Vehicle> jarmuvek = new ArrayList<>();

        jarmuvek.add(new Vehicle(
                "A",
                VehicleColor.PIROS,
                2,
                VehicleOrientation.VIZSZINTES,
                new Position(2, 0)
        ));

        return new Board(6, 12, jarmuvek);
    }

    private Board blokkoltTabla() {
        List<Vehicle> jarmuvek = new ArrayList<>();

        jarmuvek.add(new Vehicle(
                "A",
                VehicleColor.PIROS,
                2,
                VehicleOrientation.VIZSZINTES,
                new Position(2, 0)
        ));

        jarmuvek.add(new Vehicle(
                "J1",
                VehicleColor.KEK,
                2,
                VehicleOrientation.FUGGOLEGES,
                new Position(1, 3)
        ));

        return new Board(6, 12, jarmuvek);
    }

    private Board tablaEgySzabadJarmuvel() {
        List<Vehicle> jarmuvek = new ArrayList<>();

        jarmuvek.add(new Vehicle(
                "A",
                VehicleColor.PIROS,
                2,
                VehicleOrientation.VIZSZINTES,
                new Position(2, 0)
        ));

        jarmuvek.add(new Vehicle(
                "J1",
                VehicleColor.KEK,
                2,
                VehicleOrientation.FUGGOLEGES,
                new Position(3, 5)
        ));

        return new Board(6, 12, jarmuvek);
    }

    private Board tablaMozgasNelkul() {
        List<Vehicle> jarmuvek = new ArrayList<>();

        jarmuvek.add(new Vehicle(
                "A",
                VehicleColor.PIROS,
                2,
                VehicleOrientation.VIZSZINTES,
                new Position(2, 0)
        ));

        jarmuvek.add(new Vehicle(
                "J1",
                VehicleColor.KEK,
                2,
                VehicleOrientation.FUGGOLEGES,
                new Position(2, 2)
        ));

        jarmuvek.add(new Vehicle(
                "J2",
                VehicleColor.ZOLD,
                2,
                VehicleOrientation.FUGGOLEGES,
                new Position(0, 2)
        ));

        jarmuvek.add(new Vehicle(
                "J3",
                VehicleColor.SARGA,
                2,
                VehicleOrientation.FUGGOLEGES,
                new Position(4, 2)
        ));

        return new Board(6, 12, jarmuvek);
    }

    private CompetitionGame ujJatek(Board tabla) {
        return new CompetitionGame(tabla, ember(), gep());
    }

    @Test
    void nullAlapTablaHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(null, ember(), gep())
        );
    }

    @Test
    void nullEmberiJatekosHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(nyitottTabla(), null, gep())
        );
    }

    @Test
    void nullGepiJatekosHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(nyitottTabla(), ember(), null)
        );
    }

    @Test
    void nullNehezsegiSzintHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(
                        nyitottTabla(),
                        ember(),
                        gep(),
                        null
                )
        );
    }

    @Test
    void rosszEmberiJatekostipusHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(
                        nyitottTabla(),
                        gep(),
                        gep()
                )
        );
    }

    @Test
    void rosszGepiJatekostipusHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(
                        nyitottTabla(),
                        ember(),
                        ember()
                )
        );
    }

    @Test
    void ketKulonTablatHozLetre() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertNotSame(jatek.emberiTabla(), jatek.gepiTabla());
        assertEquals(
                jatek.emberiTabla().jarmuvek(),
                jatek.gepiTabla().jarmuvek()
        );
    }

    @Test
    void kezdetbenNullaALepesszam() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertEquals(0, jatek.emberiLepesek());
        assertEquals(0, jatek.gepiLepesek());
    }

    @Test
    void alapertelmezettNehezsegKonnyu() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertEquals(AIDifficulty.KONNYU, jatek.nehezseg());
    }

    @Test
    void beallitottNehezsegetMegorzi() {
        CompetitionGame jatek = new CompetitionGame(
                nyitottTabla(),
                ember(),
                gep(),
                AIDifficulty.NEHEZ
        );

        assertEquals(AIDifficulty.NEHEZ, jatek.nehezseg());
    }

    @Test
    void ervenytelenEmberiLepesNemValtoztatjaMegALepesszamot() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertFalse(jatek.emberiLepes(new Move("NINCS", 1)));
        assertEquals(0, jatek.emberiLepesek());
    }

    @Test
    void nullEmberiLepesErvenytelen() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertFalse(jatek.emberiLepes(null));
    }

    @Test
    void ervenyesEmberiLepesNoveliALepesszamot() {
        CompetitionGame jatek = ujJatek(blokkoltTabla());

        assertTrue(jatek.emberiLepes(new Move("J1", 2)));

        assertEquals(1, jatek.emberiLepesek());
        assertFalse(jatek.emberBefejezte());
    }

    @Test
    void emberiKijutasBefejeziAJatekot() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertTrue(jatek.emberiLepes(new Move("A", 12)));

        assertTrue(jatek.emberBefejezte());
        assertEquals(1, jatek.emberiLepesek());
        assertTrue(jatek.emberiTabla().jarmuvek().isEmpty());
    }

    @Test
    void befejezettEmberNemLephetTobbet() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        jatek.emberiLepes(new Move("A", 12));

        assertFalse(jatek.emberiLepes(new Move("A", 1)));
        assertEquals(1, jatek.emberiLepesek());
    }

    @Test
    void ervenyesGepiLepesNoveliALepesszamot() {
        CompetitionGame jatek = ujJatek(blokkoltTabla());

        assertTrue(jatek.gepiLepes(new Move("J1", 2)));

        assertEquals(1, jatek.gepiLepesek());
        assertFalse(jatek.gepBefejezte());
    }

    @Test
    void ervenytelenGepiLepesNemValtoztatjaMegALepesszamot() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertFalse(jatek.gepiLepes(new Move("NINCS", 1)));
        assertEquals(0, jatek.gepiLepesek());
    }

    @Test
    void nullGepiLepesErvenytelen() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertFalse(jatek.gepiLepes(null));
        assertEquals(0, jatek.gepiLepesek());
    }

    @Test
    void gepiKijutasBefejeziAJatekot() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertTrue(jatek.gepiLepes(new Move("A", 12)));

        assertTrue(jatek.gepBefejezte());
        assertEquals(1, jatek.gepiLepesek());
        assertTrue(jatek.gepiTabla().jarmuvek().isEmpty());
    }

    @Test
    void befejezettGepNemLephetTobbet() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertTrue(jatek.gepiLepes(new Move("A", 12)));

        assertFalse(jatek.gepiLepes(new Move("A", 1)));
        assertEquals(1, jatek.gepiLepesek());
    }

    @Test
    void befejezettGepNemVegezhetAutomatikusLepest() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertTrue(jatek.gepiLepes(new Move("A", 12)));

        assertFalse(jatek.gepAutomatikusLepes());
    }

    @Test
    void automatikusGepiLepesSikeresenKijuttatjaAGepet() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertTrue(jatek.gepAutomatikusLepes());

        assertTrue(jatek.gepBefejezte());
        assertEquals(1, jatek.gepiLepesek());
    }

    @Test
    void automatikusGepiLepesFeladastEredmenyezHaNincsSzabalyosLepes() {
        CompetitionGame jatek = ujJatek(tablaMozgasNelkul());

        assertFalse(jatek.gepAutomatikusLepes());

        assertTrue(jatek.gepFeladta());
        assertEquals(0, jatek.gepiLepesek());
    }

    @Test
    void gepFeladasaBefejezettJatekbanNemValtoztatjaMegAzAllapotot() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        jatek.gepiLepes(new Move("A", 12));
        jatek.gepFelad();

        assertTrue(jatek.gepBefejezte());
        assertFalse(jatek.gepFeladta());
    }

    @Test
    void gepFeladasaJelziAFeladast() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        jatek.gepFelad();

        assertTrue(jatek.gepFeladta());
        assertFalse(jatek.gepBefejezte());
    }

    @Test
    void gepFeladasaUtanNemLephetTobbet() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        jatek.gepFelad();

        assertFalse(jatek.gepiLepes(new Move("A", 12)));
        assertFalse(jatek.gepAutomatikusLepes());
        assertEquals(0, jatek.gepiLepesek());
    }

    @Test
    void jatekVegeCsakMindketJatekosBefejezeseVagyGepiFeladasEseten() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertFalse(jatek.jatekVege());

        jatek.emberiLepes(new Move("A", 12));

        assertFalse(jatek.jatekVege());

        jatek.gepFelad();

        assertTrue(jatek.jatekVege());
    }

    @Test
    void emberNyeriAVersenytHaAGepFeladja() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        jatek.emberiLepes(new Move("A", 12));
        jatek.gepFelad();

        assertEquals(
                "Gép feladta. Játékos nyert!",
                jatek.eredmeny()
        );
    }

    @Test
    void dontetlenEredmenytAdHaAzonosALepesszam() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        jatek.emberiLepes(new Move("A", 12));
        jatek.gepiLepes(new Move("A", 12));

        assertTrue(jatek.jatekVege());
        assertEquals("Döntetlen!", jatek.eredmeny());
    }

    @Test
    void jatekVegeElottNemAdVegeredmenyt() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertEquals(
                "A verseny még nem ért véget!",
                jatek.eredmeny()
        );
    }

    @Test
    void gepNyeriAVersenytHaKevesebbLepesbolJutKi() {
        CompetitionGame jatek = ujJatek(tablaEgySzabadJarmuvel());

        assertTrue(jatek.emberiLepes(new Move("J1", 1)));
        assertTrue(jatek.emberiLepes(new Move("A", 12)));

        assertTrue(jatek.gepiLepes(new Move("A", 12)));

        assertTrue(jatek.jatekVege());
        assertFalse(jatek.emberNyert());
        assertEquals("Gép nyert!", jatek.eredmeny());
    }

    @Test
    void gepElobbJutKiMintAzEmber() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertTrue(jatek.gepiLepes(new Move("A", 12)));
        assertTrue(jatek.gepBefejezte());
        assertFalse(jatek.jatekVege());

        assertTrue(jatek.emberiLepes(new Move("A", 12)));
        assertTrue(jatek.jatekVege());
    }

    @Test
    void gepFeladasaUtanAzEmberMegBefejezhetiAJatekot() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        jatek.gepFelad();

        assertFalse(jatek.jatekVege());
        assertTrue(jatek.emberiLepes(new Move("A", 12)));

        assertTrue(jatek.jatekVege());
        assertEquals("Gép feladta. Játékos nyert!", jatek.eredmeny());
    }

    @Test
    void emberNyertHamisHaAJatekMegNemFejezodottBe() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        assertFalse(jatek.emberNyert());
    }

    @Test
    void emberNyertIgazHaAzEmberKevesebbLepesbolJutKi() {
        CompetitionGame jatek = ujJatek(tablaEgySzabadJarmuvel());

        assertTrue(jatek.emberiLepes(new Move("A", 12)));

        assertTrue(jatek.gepiLepes(new Move("J1", 1)));
        assertTrue(jatek.gepiLepes(new Move("A", 12)));

        assertTrue(jatek.jatekVege());
        assertTrue(jatek.emberNyert());
    }

    @Test
    void emberNyertHamisDontetlenEseten() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        jatek.emberiLepes(new Move("A", 12));
        jatek.gepiLepes(new Move("A", 12));

        assertTrue(jatek.jatekVege());
        assertFalse(jatek.emberNyert());
    }

    @Test
    void emberNyertIgazHaAGepFeladja() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        jatek.emberiLepes(new Move("A", 12));
        jatek.gepFelad();

        assertTrue(jatek.jatekVege());
        assertTrue(jatek.emberNyert());
    }

    @Test
    void emberNyertHamisHaAGepFeladDeAzEmberMegNemVegzett() {
        CompetitionGame jatek = ujJatek(nyitottTabla());

        jatek.gepFelad();

        assertFalse(jatek.jatekVege());
        assertFalse(jatek.emberNyert());
    }

    @Test
    void visszaallitottJatekMegorziAzAllapotat() {
        Board emberiTabla = nyitottTabla();
        Board gepiTabla = blokkoltTabla();

        CompetitionGame jatek = new CompetitionGame(
                emberiTabla,
                gepiTabla,
                ember(),
                gep(),
                AIDifficulty.KONNYU,
                3,
                5,
                false,
                false,
                false
        );

        assertEquals(3, jatek.emberiLepesek());
        assertEquals(5, jatek.gepiLepesek());
        assertEquals(AIDifficulty.KONNYU, jatek.nehezseg());

        assertEquals(emberiTabla, jatek.emberiTabla());
        assertEquals(gepiTabla, jatek.gepiTabla());

        assertFalse(jatek.emberBefejezte());
        assertFalse(jatek.gepBefejezte());
        assertFalse(jatek.gepFeladta());
    }

    @Test
    void visszaallitottJatekMegorziABefejezettAllapotokat() {
        CompetitionGame jatek = new CompetitionGame(
                nyitottTabla(),
                nyitottTabla(),
                ember(),
                gep(),
                AIDifficulty.KONNYU,
                2,
                4,
                true,
                true,
                false
        );

        assertTrue(jatek.emberBefejezte());
        assertTrue(jatek.gepBefejezte());
        assertFalse(jatek.gepFeladta());
        assertTrue(jatek.jatekVege());
    }

    @Test
    void visszaallitottJatekMegorziAGepFeladasat() {
        CompetitionGame jatek = new CompetitionGame(
                nyitottTabla(),
                nyitottTabla(),
                ember(),
                gep(),
                AIDifficulty.KONNYU,
                2,
                0,
                true,
                false,
                true
        );

        assertTrue(jatek.emberBefejezte());
        assertFalse(jatek.gepBefejezte());
        assertTrue(jatek.gepFeladta());
        assertTrue(jatek.jatekVege());
        assertTrue(jatek.emberNyert());
    }

    @Test
    void visszaallitoKonstruktorNullEmberiTablaraHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(
                        null,
                        nyitottTabla(),
                        ember(),
                        gep(),
                        AIDifficulty.KONNYU,
                        0,
                        0,
                        false,
                        false,
                        false
                )
        );
    }

    @Test
    void visszaallitoKonstruktorNullGepiTablaraHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(
                        nyitottTabla(),
                        null,
                        ember(),
                        gep(),
                        AIDifficulty.KONNYU,
                        0,
                        0,
                        false,
                        false,
                        false
                )
        );
    }

    @Test
    void visszaallitoKonstruktorNullEmberiJatekosraHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(
                        nyitottTabla(),
                        nyitottTabla(),
                        null,
                        gep(),
                        AIDifficulty.KONNYU,
                        0,
                        0,
                        false,
                        false,
                        false
                )
        );
    }

    @Test
    void visszaallitoKonstruktorNullGepiJatekosraHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(
                        nyitottTabla(),
                        nyitottTabla(),
                        ember(),
                        null,
                        AIDifficulty.KONNYU,
                        0,
                        0,
                        false,
                        false,
                        false
                )
        );
    }

    @Test
    void visszaallitoKonstruktorNullNehezsegreHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(
                        nyitottTabla(),
                        nyitottTabla(),
                        ember(),
                        gep(),
                        null,
                        0,
                        0,
                        false,
                        false,
                        false
                )
        );
    }

    @Test
    void visszaallitoKonstruktorNegativEmberiLepesszamraHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(
                        nyitottTabla(),
                        nyitottTabla(),
                        ember(),
                        gep(),
                        AIDifficulty.KONNYU,
                        -1,
                        0,
                        false,
                        false,
                        false
                )
        );
    }

    @Test
    void visszaallitoKonstruktorNegativGepiLepesszamraHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(
                        nyitottTabla(),
                        nyitottTabla(),
                        ember(),
                        gep(),
                        AIDifficulty.KONNYU,
                        0,
                        -1,
                        false,
                        false,
                        false
                )
        );
    }

    @Test
    void visszaallitoKonstruktorHibasJatekostipusraHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompetitionGame(
                        nyitottTabla(),
                        nyitottTabla(),
                        gep(),
                        ember(),
                        AIDifficulty.KONNYU,
                        0,
                        0,
                        false,
                        false,
                        false
                )
        );
    }
}
