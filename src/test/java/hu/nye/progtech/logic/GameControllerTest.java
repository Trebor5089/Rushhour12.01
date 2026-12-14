package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.LeaderboardEntry;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Player;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GameControllerTest {

    @TempDir
    Path ideiglenesMappa;

    private InputStream eredetiBemenet;
    private PrintStream eredetiKimenet;
    private ByteArrayOutputStream kimenet;

    private CompetitionGame jatek;
    private Board tabla;
    private Player emberiJatekos;
    private Player gepiJatekos;

    private LeaderboardRepository ranglistaTarolo;

    @BeforeEach
    void beallitas() {
        eredetiBemenet = System.in;
        eredetiKimenet = System.out;

        kimenet = new ByteArrayOutputStream();
        System.setOut(new PrintStream(kimenet));

        jatek = mock(CompetitionGame.class);
        tabla = mock(Board.class);

        emberiJatekos = mock(Player.class);
        gepiJatekos = mock(Player.class);

        ranglistaTarolo = new LeaderboardRepository(
                ideiglenesMappa.resolve("teszt-ranglista.db")
        );

        when(tabla.sorokSzama()).thenReturn(6);
        when(tabla.oszlopokSzama()).thenReturn(12);
        when(tabla.jarmuvek()).thenReturn(List.of());

        when(jatek.emberiTabla()).thenReturn(tabla);
        when(jatek.gepiTabla()).thenReturn(tabla);

        when(jatek.emberiJatekos()).thenReturn(emberiJatekos);
        when(jatek.gepiJatekos()).thenReturn(gepiJatekos);

        when(emberiJatekos.nev()).thenReturn("Játékos");
        when(gepiJatekos.nev()).thenReturn("Gép");

        when(jatek.gepBefejezte()).thenReturn(true);
        when(jatek.jatekVege()).thenReturn(true);
        when(jatek.eredmeny()).thenReturn("Teszt eredmény");
    }

    @AfterEach
    void visszaallitas() {
        System.setIn(eredetiBemenet);
        System.setOut(eredetiKimenet);
    }

    private GameController vezerloLetrehozasa(String bemenet) {

        Scanner scanner = new Scanner(
                new ByteArrayInputStream(
                        bemenet.getBytes(StandardCharsets.UTF_8)
                )
        );

        return new GameController(
                jatek,
                scanner,
                ranglistaTarolo
        );
    }

    private LeaderboardEntry jatekosBejegyzesKeresese() {
        return ranglistaTarolo.ranglistaLekerdezese(20)
                .stream()
                .filter(bejegyzes ->
                        bejegyzes.nev().equals("Játékos"))
                .findFirst()
                .orElse(null);
    }

    @Test
    void konstruktorNullJatekEsletenKiveteltDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameController(null)
        );
    }

    @Test
    void konstruktorNullScannerEsletenKiveteltDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameController(jatek, null, ranglistaTarolo)
        );
    }

    @Test
    void konstruktorNullRanglistaTaroloEsletenKiveteltDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameController(
                        jatek,
                        new Scanner(""),
                        null
                )
        );
    }

    @Test
    void hibasSzambevitelEsletenNemHajtVegreLepest() {
        when(jatek.emberBefejezte()).thenReturn(false, true);

        GameController vezerlo =
                vezerloLetrehozasa("A\nnem_szam\n");

        vezerlo.indit();

        verify(jatek, never()).emberiLepes(any(Move.class));

        assertTrue(kimenet.toString().contains(
                "A koordináta második része csak pozitív egész sorszám lehet (pl. c4)!"
        ));
    }

    @Test
    void ervenyesLepesEsletenTovabbitjaALepest() {
        when(jatek.emberBefejezte()).thenReturn(false, true);
        when(jatek.emberiLepes(any(Move.class))).thenReturn(true);

        GameController vezerlo =
                vezerloLetrehozasa("A\n1\n");

        vezerlo.indit();

        verify(jatek, times(1)).emberiLepes(any(Move.class));

        assertTrue(kimenet.toString().contains("Sikeres lépés!"));
    }

    @Test
    void koordinatasLepesEsletenKiszamoljaEsTovabbitjaALepest() {
        Board valosTabla = new Board(
                6,
                12,
                List.of(
                        new Vehicle(
                                "A",
                                VehicleColor.PIROS,
                                2,
                                VehicleOrientation.VIZSZINTES,
                                new Position(2, 1)
                        ),
                        new Vehicle(
                                "B",
                                VehicleColor.KEK,
                                2,
                                VehicleOrientation.FUGGOLEGES,
                                new Position(0, 8)
                        )
                )
        );

        when(jatek.emberiTabla()).thenReturn(valosTabla);
        when(jatek.emberBefejezte()).thenReturn(false, true);
        when(jatek.emberiLepes(any(Move.class))).thenReturn(true);

        GameController vezerlo =
                vezerloLetrehozasa("A\nf3\n");

        vezerlo.indit();

        verify(jatek, times(1)).emberiLepes(new Move("A", 3));
        assertTrue(kimenet.toString().contains("Sikeres lépés!"));
    }

    @Test
    void ervenytelenLepesEsletenHibauzenetetIrKi() {
        when(jatek.emberBefejezte()).thenReturn(false, true);
        when(jatek.emberiLepes(any(Move.class))).thenReturn(false);

        GameController vezerlo =
                vezerloLetrehozasa("A\n1\n");

        vezerlo.indit();

        assertTrue(kimenet.toString().contains("Érvénytelen lépés!"));
    }

    @Test
    void illegalArgumentExceptionEsletenKiirjaAHibauzenetet() {
        when(jatek.emberBefejezte()).thenReturn(false, true);

        when(jatek.emberiLepes(any(Move.class)))
                .thenThrow(new IllegalArgumentException("Teszt hiba"));

        GameController vezerlo =
                vezerloLetrehozasa("A\n1\n");

        vezerlo.indit();

        assertTrue(kimenet.toString().contains("Teszt hiba"));
    }

    @Test
    void sikeresEmberiLepesUtanAGepIsLep() {
        when(jatek.emberBefejezte()).thenReturn(false, true);
        when(jatek.gepBefejezte()).thenReturn(false, true);
        when(jatek.emberiLepes(any(Move.class))).thenReturn(true);
        when(jatek.gepAutomatikusLepes()).thenReturn(true);

        GameController vezerlo =
                vezerloLetrehozasa("A\n1\n");

        vezerlo.indit();

        verify(jatek, times(1)).gepAutomatikusLepes();

        assertTrue(kimenet.toString().contains("A GÉP LÉPETT"));
    }

    @Test
    void sikertelenGepiLepesUtanNemJelenitMegGepiAllapotot() {
        when(jatek.emberBefejezte()).thenReturn(false, true);
        when(jatek.gepBefejezte()).thenReturn(false);
        when(jatek.emberiLepes(any(Move.class))).thenReturn(true);
        when(jatek.gepAutomatikusLepes()).thenReturn(false);

        GameController vezerlo =
                vezerloLetrehozasa("A\n1\n");

        vezerlo.indit();

        verify(jatek, times(2)).gepAutomatikusLepes();

        assertTrue(kimenet.toString().contains(
                "A gép nem tudott további lépést tenni."
        ));

        assertFalse(kimenet.toString().contains("A GÉP LÉPETT"));
    }

    @Test
    void gepFeladasaEsletenNemInditUjabbGepiLepest() {
        when(jatek.emberBefejezte()).thenReturn(false, true);
        when(jatek.gepFeladta()).thenReturn(true);
        when(jatek.emberiLepes(any(Move.class))).thenReturn(true);

        GameController vezerlo =
                vezerloLetrehozasa("A\n1\n");

        vezerlo.indit();

        verify(jatek, never()).gepAutomatikusLepes();
    }

    @Test
    void emberiGyozelemEsletenElmentiAGyozelmet() {
        when(jatek.emberBefejezte()).thenReturn(true);
        when(jatek.emberNyert()).thenReturn(true);

        GameController vezerlo =
                vezerloLetrehozasa("");

        vezerlo.indit();

        LeaderboardEntry bejegyzes = jatekosBejegyzesKeresese();

        assertNotNull(bejegyzes);
        assertEquals(1, bejegyzes.gyozelmek());
    }

    @Test
    void ugyanannakAGyozelemnekAzIsmeteltMegjeleniteseNemDuplaz() {
        when(jatek.emberBefejezte()).thenReturn(true);
        when(jatek.emberNyert()).thenReturn(true);

        GameController vezerlo =
                vezerloLetrehozasa("");

        vezerlo.indit();
        vezerlo.indit();

        LeaderboardEntry bejegyzes = jatekosBejegyzesKeresese();

        assertNotNull(bejegyzes);
        assertEquals(1, bejegyzes.gyozelmek());
    }

    @Test
    void emberiVeresegEsletenNemMentGyozelmet() {
        when(jatek.emberBefejezte()).thenReturn(true);
        when(jatek.emberNyert()).thenReturn(false);

        GameController vezerlo =
                vezerloLetrehozasa("");

        vezerlo.indit();

        assertNull(jatekosBejegyzesKeresese());
    }

    @Test
    void dontetlenEsletenNemMentGyozelmet() {
        when(jatek.emberBefejezte()).thenReturn(true);
        when(jatek.emberNyert()).thenReturn(false);
        when(jatek.eredmeny()).thenReturn("Döntetlen!");

        GameController vezerlo =
                vezerloLetrehozasa("");

        vezerlo.indit();

        assertNull(jatekosBejegyzesKeresese());
    }
}