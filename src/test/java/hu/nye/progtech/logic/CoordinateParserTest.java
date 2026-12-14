package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CoordinateParserTest {

    private CoordinateParser parser;

    @BeforeEach
    void setUp() {
        parser = new CoordinateParser();
    }

    @Test
    void givenValidLowercaseCoordinate_whenPoziciovaAlakit_thenReturnsZeroBasedPosition() {
        // Given
        String koordinata = "c4";

        // When
        Position eredmeny = parser.poziciovaAlakit(koordinata);

        // Then
        assertEquals(new Position(3, 2), eredmeny);
    }

    @Test
    void givenValidUppercaseCoordinateWithSpaces_whenPoziciovaAlakit_thenReturnsZeroBasedPosition() {
        // Given
        String koordinata = "  A1  ";

        // When
        Position eredmeny = parser.poziciovaAlakit(koordinata);

        // Then
        assertEquals(new Position(0, 0), eredmeny);
    }

    @Test
    void givenMultiDigitRowCoordinate_whenPoziciovaAlakit_thenReturnsCorrectPosition() {
        // Given
        String koordinata = "l12";

        // When
        Position eredmeny = parser.poziciovaAlakit(koordinata);

        // Then
        assertEquals(new Position(11, 11), eredmeny);
    }

    @Test
    void givenNullOrBlankCoordinate_whenPoziciovaAlakit_thenThrowsIllegalArgumentException() {
        // Given
        String ures = "   ";

        // When & Then
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.poziciovaAlakit(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.poziciovaAlakit(ures)
        );
    }

    @Test
    void givenInvalidFormatCoordinate_whenPoziciovaAlakit_thenThrowsIllegalArgumentException() {
        // Given & When & Then
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.poziciovaAlakit("c")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.poziciovaAlakit("4c")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.poziciovaAlakit("c0")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.poziciovaAlakit("c-2")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.poziciovaAlakit("cabc")
        );
    }

    @Test
    void givenHorizontalVehicleAndTargetToRight_whenLepestKiszamol_thenReturnsPositiveMove() {
        // Given
        Board tabla = tesztTabla();

        // When
        Move lepes = parser.lepestKiszamol(tabla, "A", "f3");

        // Then
        assertEquals("A", lepes.azonosito());
        assertEquals(3, lepes.eltoltas());
    }

    @Test
    void givenHorizontalVehicleAndTargetToLeft_whenLepestKiszamol_thenReturnsNegativeMove() {
        // Given
        Board tabla = tesztTabla();

        // When
        Move lepes = parser.lepestKiszamol(tabla, "A", "a3");

        // Then
        assertEquals("A", lepes.azonosito());
        assertEquals(-1, lepes.eltoltas());
    }

    @Test
    void givenVerticalVehicleAndTargetDown_whenLepestKiszamol_thenReturnsPositiveMove() {
        // Given
        Board tabla = tesztTabla();

        // When
        Move lepes = parser.lepestKiszamol(tabla, "B", "e5");

        // Then
        assertEquals("B", lepes.azonosito());
        assertEquals(2, lepes.eltoltas());
    }

    @Test
    void givenVerticalVehicleAndTargetUp_whenLepestKiszamol_thenReturnsNegativeMove() {
        // Given
        Board tabla = tesztTabla();

        // When
        Move lepes = parser.lepestKiszamol(tabla, "B", "e1");

        // Then
        assertEquals("B", lepes.azonosito());
        assertEquals(-1, lepes.eltoltas());
    }

    @Test
    void givenTargetInWrongRowOrColumn_whenLepestKiszamol_thenThrowsIllegalArgumentException() {
        // Given
        Board tabla = tesztTabla();

        // When & Then
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.lepestKiszamol(tabla, "A", "f1")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.lepestKiszamol(tabla, "B", "a3")
        );
    }

    @Test
    void givenOccupiedCellOrOutOfBoundsOrUnknownVehicle_whenLepestKiszamol_thenThrowsIllegalArgumentException() {
        // Given
        Board tabla = tesztTabla();

        // When & Then
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.lepestKiszamol(tabla, "A", "b3")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.lepestKiszamol(tabla, "A", "z9")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.lepestKiszamol(tabla, "NEM_LETEZIK", "f3")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.lepestKiszamol(null, "A", "f3")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.lepestKiszamol(tabla, " ", "f3")
        );
    }

    private Board tesztTabla() {
        // 'A' vízszintes: 3. sor (index 2), oszlopok: b-c (index 1-2)
        // 'B' függőleges: 'e' oszlop (index 4), sorok: 2-3 (index 1-2)
        return new Board(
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
                                new Position(1, 4)
                        )
                )
        );
    }
}