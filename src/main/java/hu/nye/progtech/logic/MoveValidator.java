
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Vehicle;

public class MoveValidator {

    public boolean ervenyes(Board tabla, Move lepes) {

        if (tabla == null || lepes == null) {
            return false;
        }

        // Nulla eltolás nem számít valódi lépésnek.
        if (lepes.eltoltas() == 0) {
            return false;
        }

        Vehicle mozgatottJarmu = null;

        for (Vehicle jarmu : tabla.jarmuvek()) {
            if (jarmu.azonosito().equals(lepes.azonosito())) {
                mozgatottJarmu = jarmu;
                break;
            }
        }

        // Nem létező jármű nem mozgatható.
        if (mozgatottJarmu == null) {
            return false;
        }

        // A céljármű kijutása is érvényes lépés.
        if (mozgatottJarmu.azonosito().equals("A")
                && tabla.celjarmuKijuthat(lepes)) {
            return true;
        }

        // Minden más esetben a normál mozgást ellenőrizzük.
        try {
            tabla.mozgat(lepes);
            return true;
        } catch (IllegalArgumentException hiba) {
            return false;
        }
    }
}
