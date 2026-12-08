
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleOrientation;

public class BoardPrinter {

    public void megjelenit(Board tabla) {

        if (tabla == null) {
            throw new IllegalArgumentException("A pálya nem lehet null!");
        }

        int sorok = tabla.sorokSzama();
        int oszlopok = tabla.oszlopokSzama();

        String[][] racs = new String[sorok][oszlopok];

        // A pálya üres mezőinek beállítása.
        for (int sor = 0; sor < sorok; sor++) {
            for (int oszlop = 0; oszlop < oszlopok; oszlop++) {
                racs[sor][oszlop] = ".";
            }
        }

        // A járművek elhelyezése a megjelenítendő rácson.
        for (Vehicle jarmu : tabla.jarmuvek()) {

            Position pozicio = jarmu.kezdoPozicio();

            for (int i = 0; i < jarmu.hossz(); i++) {

                int sor = pozicio.sor();
                int oszlop = pozicio.oszlop();

                if (jarmu.tajolas() == VehicleOrientation.VIZSZINTES) {
                    oszlop += i;
                } else {
                    sor += i;
                }

                racs[sor][oszlop] = jarmu.azonosito();
            }
        }

        // Oszlopok számozása.
        System.out.print("    ");

        for (int oszlop = 0; oszlop < oszlopok; oszlop++) {
            System.out.printf("%4d", oszlop + 1);
        }

        System.out.println();

        // A pálya sorainak megjelenítése.
        for (int sor = 0; sor < sorok; sor++) {

            System.out.printf("%3d ", sor + 1);

            for (int oszlop = 0; oszlop < oszlopok; oszlop++) {
                System.out.printf("%4s", racs[sor][oszlop]);
            }

            System.out.println();
        }

        System.out.println("Kijárat: a jobb oldalon");
    }
}
