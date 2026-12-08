
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MoveValidatorTest {

    private final MoveValidator ellenor = new MoveValidator();

    private Board alapTabla() {
        Vehicle celJarmu = new Vehicle(
                "A",
                VehicleColor.PIROS,
                2,
                VehicleOrientation.VIZSZINTES,
                new Position(2, 0)
        );

        Vehicle masikJarmu = new Vehicle(
                "B",
                VehicleColor.KEK,
                2,
                VehicleOrientation.FUGGOLEGES,
                new Position(0, 3)
        );

        return new Board(6, 6, List.of(celJarmu, masikJarmu));
    }

    @Test
    void nullTablaEsetenNemErvenyes() {
        assertFalse(ellenor.ervenyes(null, new Move("A", 1)));
    }

    @Test
    void nullLepesEsetenNemErvenyes() {
        assertFalse(ellenor.ervenyes(alapTabla(), null));
    }

    @Test
    void nemLetezoJarmuEsetenNemErvenyes() {
        assertFalse(ellenor.ervenyes(alapTabla(), new Move("X", 1)));
    }

    @Test
    void ismeretlenJarmuNemJuthatKiAzACeljarmuHelyett() {
        Board tabla = alapTabla();

        assertFalse(
                ellenor.ervenyes(tabla, new Move("X", 4))
        );
    }

    @Test
    void szabadMezoreTortenoMozgatasErvenyes() {
        assertTrue(ellenor.ervenyes(alapTabla(), new Move("A", 1)));
    }

    @Test
    void masikJarmuMozgatasaErvenyes() {
        assertTrue(ellenor.ervenyes(alapTabla(), new Move("B", 1)));
    }

    @Test
    void palyanKivuliMozgatasNemErvenyes() {
        assertFalse(ellenor.ervenyes(alapTabla(), new Move("A", -1)));
    }

    @Test
    void akadalybaUtkOzoMozgatasNemErvenyes() {
        Vehicle celJarmu = new Vehicle(
                "A", VehicleColor.PIROS, 2,
                VehicleOrientation.VIZSZINTES,
                new Position(2, 0)
        );

        Vehicle akadaly = new Vehicle(
                "B", VehicleColor.KEK, 2,
                VehicleOrientation.FUGGOLEGES,
                new Position(1, 2)
        );

        Board tabla = new Board(6, 6, List.of(celJarmu, akadaly));

        assertFalse(ellenor.ervenyes(tabla, new Move("A", 1)));
    }

    @Test
    void eredetiTablaNemValtozikAzEllenorzesSorAn() {
        Board tabla = alapTabla();

        int jarmuvekSzama = tabla.jarmuvek().size();
        Position eredetiPozicio = tabla.jarmuvek().get(0).kezdoPozicio();

        ellenor.ervenyes(tabla, new Move("A", 1));

        assertEquals(jarmuvekSzama, tabla.jarmuvek().size());
        assertEquals(eredetiPozicio, tabla.jarmuvek().get(0).kezdoPozicio());
    }

    @Test
    void nullaEltolasNemErvenyes() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Move("A", 0)
        );
    }
}
