package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AIPlayerTest {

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

    private Board celjarmuNelkulTabla() {
        List<Vehicle> jarmuvek = new ArrayList<>();

        jarmuvek.add(new Vehicle(
                "J1",
                VehicleColor.KEK,
                2,
                VehicleOrientation.VIZSZINTES,
                new Position(0, 0)
        ));

        return new Board(6, 12, jarmuvek);
    }

    private Object privatMetodusHivasa(
            AIPlayer gep,
            String metodusNev,
            Class<?>[] parameterTipusok,
            Object... parameterek
    ) throws ReflectiveOperationException {

        Method metodus = AIPlayer.class.getDeclaredMethod(
                metodusNev,
                parameterTipusok
        );

        metodus.setAccessible(true);

        return metodus.invoke(gep, parameterek);
    }

    @Test
    void nullNehezsegiSzintHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new AIPlayer(null)
        );
    }

    @Test
    void nullTablaHibatDob() {
        AIPlayer gep = new AIPlayer();

        assertThrows(
                IllegalArgumentException.class,
                () -> gep.valasztLepest(null)
        );
    }

    @Test
    void alapertelmezettGepKepesKijutni() {
        AIPlayer gep = new AIPlayer();
        Board tabla = nyitottTabla();

        Move lepes = gep.valasztLepest(tabla);

        assertNotNull(lepes);
        assertTrue(tabla.celjarmuKijuthat(lepes));
    }

    @Test
    void konnyuGepErvenyesLepestValaszt() {
        AIPlayer gep = new AIPlayer(AIDifficulty.KONNYU);
        Board tabla = blokkoltTabla();

        Move lepes = gep.valasztLepest(tabla);

        assertNotNull(lepes);
        assertTrue(new MoveValidator().ervenyes(tabla, lepes));
    }

    @Test
    void kozepesGepErvenyesLepestValaszt() {
        AIPlayer gep = new AIPlayer(AIDifficulty.KOZEPES);
        Board tabla = blokkoltTabla();

        Move lepes = gep.valasztLepest(tabla);

        assertNotNull(lepes);
        assertTrue(new MoveValidator().ervenyes(tabla, lepes));
    }

    @Test
    void nehezGepMegtalaljaAKijutashozSzuksegesLepest() {
        AIPlayer gep = new AIPlayer(AIDifficulty.NEHEZ);
        Board tabla = blokkoltTabla();

        Move lepes = gep.valasztLepest(tabla);

        assertNotNull(lepes);

        Board ujTabla = tabla.mozgat(lepes);

        assertTrue(
                ujTabla.celjarmuKijuthat(new Move("A", 12))
        );
    }

    @Test
    void aGepNemModositjaAzEredetiTablat() {
        AIPlayer gep = new AIPlayer(AIDifficulty.NEHEZ);
        Board tabla = blokkoltTabla();

        gep.valasztLepest(tabla);

        assertFalse(
                tabla.celjarmuKijuthat(new Move("A", 12))
        );
    }

    @Test
    void mindenNehezsegiSzintAzonnalKijuttatjaACeljarmuvet() {
        for (AIDifficulty nehezseg : AIDifficulty.values()) {
            AIPlayer gep = new AIPlayer(nehezseg);
            Board tabla = nyitottTabla();

            Move lepes = gep.valasztLepest(tabla);

            assertNotNull(lepes);
            assertTrue(tabla.celjarmuKijuthat(lepes));
        }
    }

    @Test
    void aGepUjTablanIsKepesErvenyesLepestValasztani() {
        AIPlayer gep = new AIPlayer(AIDifficulty.KONNYU);

        Board elsoTabla = blokkoltTabla();
        Board masodikTabla = blokkoltTabla();

        Move elsoLepes = gep.valasztLepest(elsoTabla);
        Move masodikLepes = gep.valasztLepest(masodikTabla);

        assertNotNull(elsoLepes);
        assertNotNull(masodikLepes);

        assertTrue(new MoveValidator().ervenyes(elsoTabla, elsoLepes));
        assertTrue(new MoveValidator().ervenyes(masodikTabla, masodikLepes));
    }

    @Test
    void kozepesGepHeurisztikusLepestValasztHaNincsKijutasiMegoldas() {
        AIPlayer gep = new AIPlayer(AIDifficulty.KOZEPES);
        Board tabla = celjarmuNelkulTabla();

        Move lepes = gep.valasztLepest(tabla);

        assertNotNull(lepes);
        assertTrue(new MoveValidator().ervenyes(tabla, lepes));
    }

    @Test
    void nehezGepHeurisztikusLepestValasztHaNincsKijutasiMegoldas() {
        AIPlayer gep = new AIPlayer(AIDifficulty.NEHEZ);
        Board tabla = celjarmuNelkulTabla();

        Move lepes = gep.valasztLepest(tabla);

        assertNotNull(lepes);
        assertTrue(new MoveValidator().ervenyes(tabla, lepes));
    }

    @Test
    void gepNullLepestAdHaNincsMozgathatoJarmu() {
        AIPlayer gep = new AIPlayer(AIDifficulty.KONNYU);
        Board tabla = new Board(6, 12, new ArrayList<>());

        assertNull(gep.valasztLepest(tabla));
    }

    @Test
    void jarmuAkadalyFelismeriAFuggolegesAkadalyokat()
            throws ReflectiveOperationException {

        AIPlayer gep = new AIPlayer();

        Vehicle jarmu = blokkoltTabla().jarmuvek().get(1);

        boolean eredmeny = (boolean) privatMetodusHivasa(
                gep,
                "jarmuAkadaly",
                new Class<?>[]{
                        Vehicle.class,
                        int.class,
                        int.class,
                        int.class
                },
                jarmu,
                2,
                2,
                12
        );

        assertTrue(eredmeny);
    }

    @Test
    void jarmuAkadalyFelismeriAVizszintesAkadalyokat()
            throws ReflectiveOperationException {

        AIPlayer gep = new AIPlayer();

        Vehicle jarmu = new Vehicle(
                "J2",
                VehicleColor.KEK,
                2,
                VehicleOrientation.VIZSZINTES,
                new Position(2, 3)
        );

        boolean eredmeny = (boolean) privatMetodusHivasa(
                gep,
                "jarmuAkadaly",
                new Class<?>[]{
                        Vehicle.class,
                        int.class,
                        int.class,
                        int.class
                },
                jarmu,
                2,
                2,
                12
        );

        assertTrue(eredmeny);
    }

    @Test
    void jarmuAkadalyNemJeloliAkadalynakAMasikSorbanLevoJarmuvet()
            throws ReflectiveOperationException {

        AIPlayer gep = new AIPlayer();

        Vehicle jarmu = new Vehicle(
                "J2",
                VehicleColor.KEK,
                2,
                VehicleOrientation.VIZSZINTES,
                new Position(1, 3)
        );

        boolean eredmeny = (boolean) privatMetodusHivasa(
                gep,
                "jarmuAkadaly",
                new Class<?>[]{
                        Vehicle.class,
                        int.class,
                        int.class,
                        int.class
                },
                jarmu,
                2,
                2,
                12
        );

        assertFalse(eredmeny);
    }

    @Test
    void akadalyokSzamaMegszamoljaACeljarmuUtatBlokkoloJarmuveket()
            throws ReflectiveOperationException {

        AIPlayer gep = new AIPlayer();

        int eredmeny = (int) privatMetodusHivasa(
                gep,
                "akadalyokSzama",
                new Class<?>[]{Board.class},
                blokkoltTabla()
        );

        assertEquals(1, eredmeny);
    }

    @Test
    void akadalyokSzamaNullaHaNincsCeljarmu()
            throws ReflectiveOperationException {

        AIPlayer gep = new AIPlayer();

        int eredmeny = (int) privatMetodusHivasa(
                gep,
                "akadalyokSzama",
                new Class<?>[]{Board.class},
                celjarmuNelkulTabla()
        );

        assertEquals(0, eredmeny);
    }

    @Test
    void akadalyokMozgastereMegszamoljaAzErvenyesAkadalyMozgasokat()
            throws ReflectiveOperationException {

        AIPlayer gep = new AIPlayer();

        int eredmeny = (int) privatMetodusHivasa(
                gep,
                "akadalyokMozgastere",
                new Class<?>[]{Board.class},
                blokkoltTabla()
        );

        assertTrue(eredmeny > 0);
    }

    @Test
    void akadalyokMozgastereNullaHaNincsCeljarmu()
            throws ReflectiveOperationException {

        AIPlayer gep = new AIPlayer();

        int eredmeny = (int) privatMetodusHivasa(
                gep,
                "akadalyokMozgastere",
                new Class<?>[]{Board.class},
                celjarmuNelkulTabla()
        );

        assertEquals(0, eredmeny);
    }

    @Test
    void veletlenLepesNullatAdUresListaEseten()
            throws ReflectiveOperationException {

        AIPlayer gep = new AIPlayer();

        Move eredmeny = (Move) privatMetodusHivasa(
                gep,
                "veletlenLepes",
                new Class<?>[]{List.class},
                new ArrayList<Move>()
        );

        assertNull(eredmeny);
    }

    @Test
    void veletlenLepesAzEgyetlenLehetosegetValasztja()
            throws ReflectiveOperationException {

        AIPlayer gep = new AIPlayer();
        Move vartLepes = new Move("J1", 1);

        Move eredmeny = (Move) privatMetodusHivasa(
                gep,
                "veletlenLepes",
                new Class<?>[]{List.class},
                List.of(vartLepes)
        );

        assertEquals(vartLepes, eredmeny);
    }

    @Test
    void allapotMegjegyzeseNemTaroljaElKetszerUgyanaztAzAllapotot()
            throws ReflectiveOperationException {

        AIPlayer gep = new AIPlayer();
        Board tabla = nyitottTabla();

        privatMetodusHivasa(
                gep,
                "allapotMegjegyzese",
                new Class<?>[]{Board.class},
                tabla
        );

        privatMetodusHivasa(
                gep,
                "allapotMegjegyzese",
                new Class<?>[]{Board.class},
                tabla
        );

        java.lang.reflect.Field allapotokMezo =
                AIPlayer.class.getDeclaredField("korabbiAllapotok");

        allapotokMezo.setAccessible(true);

        java.util.Set<?> allapotok =
                (java.util.Set<?>) allapotokMezo.get(gep);

        assertEquals(1, allapotok.size());
    }

    @Test
    void allapotMegjegyzeseLegfeljebbHarmincAllapototTarol()
            throws ReflectiveOperationException {

        AIPlayer gep = new AIPlayer();

        for (int i = 0; i < 31; i++) {
            Board tabla = new Board(
                    6 + i,
                    12,
                    new ArrayList<>()
            );

            privatMetodusHivasa(
                    gep,
                    "allapotMegjegyzese",
                    new Class<?>[]{Board.class},
                    tabla
            );
        }

        java.lang.reflect.Field allapotokMezo =
                AIPlayer.class.getDeclaredField("korabbiAllapotok");

        allapotokMezo.setAccessible(true);

        java.util.Set<?> allapotok =
                (java.util.Set<?>) allapotokMezo.get(gep);

        assertEquals(30, allapotok.size());
    }
}