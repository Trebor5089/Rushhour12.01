package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleOrientation;

public class CoordinateParser {

    public Position poziciovaAlakit(String koordinata) {

        if (koordinata == null || koordinata.isBlank()) {
            throw new IllegalArgumentException(
                    "A koordináta nem lehet üres! (Pl. c4)"
            );
        }

        String tiszta = koordinata.trim().toLowerCase();

        if (tiszta.length() < 2) {
            throw new IllegalArgumentException(
                    "Érvénytelen koordináta formátum! Használj oszlopbetűt és sorszámot (pl. c4)."
            );
        }

        char oszlopBetu = tiszta.charAt(0);

        if (oszlopBetu < 'a' || oszlopBetu > 'z') {
            throw new IllegalArgumentException(
                    "A koordinátának egy 'a' és 'z' közötti oszlopbetűvel kell kezdődnie (pl. c4)!"
            );
        }

        String sorSzoveg = tiszta.substring(1);
        int sorSzam;

        try {
            sorSzam = Integer.parseInt(sorSzoveg);
        } catch (NumberFormatException hiba) {
            throw new IllegalArgumentException(
                    "A koordináta második része csak pozitív egész sorszám lehet (pl. c4)!",
                    hiba
            );
        }

        if (sorSzam <= 0) {
            throw new IllegalArgumentException(
                    "A sorszámnak legalább 1-nek kell lennie (pl. c4)!"
            );
        }

        int sorIndex = sorSzam - 1;
        int oszlopIndex = oszlopBetu - 'a';

        return new Position(sorIndex, oszlopIndex);
    }

    public Move lepestKiszamol(
            Board tabla,
            String jarmuAzonosito,
            String celKoordinata
    ) {
        if (tabla == null) {
            throw new IllegalArgumentException("A pálya nem lehet null!");
        }

        if (jarmuAzonosito == null || jarmuAzonosito.isBlank()) {
            throw new IllegalArgumentException(
                    "A jármű azonosítója nem lehet üres!"
            );
        }

        Position celPozicio = poziciovaAlakit(celKoordinata);

        if (!tabla.palyanBelul(celPozicio)) {
            throw new IllegalArgumentException(
                    "A megadott célkoordináta kívül esik a pályán!"
            );
        }

        Vehicle keresettJarmu = null;

        for (Vehicle jarmu : tabla.jarmuvek()) {
            if (jarmu.azonosito().equalsIgnoreCase(jarmuAzonosito.trim())) {
                keresettJarmu = jarmu;
                break;
            }
        }

        if (keresettJarmu == null) {
            throw new IllegalArgumentException(
                    "Nem található ilyen jármű a pályán: " + jarmuAzonosito
            );
        }

        Position kezdo = keresettJarmu.kezdoPozicio();
        int hossz = keresettJarmu.hossz();

        if (keresettJarmu.tajolas() == VehicleOrientation.VIZSZINTES) {
            if (celPozicio.sor() != kezdo.sor()) {
                throw new IllegalArgumentException(
                        "Vízszintes jármű csak a saját sorában (" + (kezdo.sor() + 1) + ". sor) mozoghat!"
                );
            }

            int vegeOszlop = kezdo.oszlop() + hossz - 1;

            if (celPozicio.oszlop() > vegeOszlop) {
                int eltoltas = celPozicio.oszlop() - vegeOszlop;
                return new Move(keresettJarmu.azonosito(), eltoltas);
            }

            if (celPozicio.oszlop() < kezdo.oszlop()) {
                int eltoltas = celPozicio.oszlop() - kezdo.oszlop();
                return new Move(keresettJarmu.azonosito(), eltoltas);
            }

            throw new IllegalArgumentException(
                    "A jármű már elfoglalja ezt a mezőt!"
            );
        } else {
            if (celPozicio.oszlop() != kezdo.oszlop()) {
                char oszlopBetu = (char) ('a' + kezdo.oszlop());
                throw new IllegalArgumentException(
                        "Függőleges jármű csak a saját oszlopában ('" + oszlopBetu + "' oszlop) mozoghat!"
                );
            }

            int vegeSor = kezdo.sor() + hossz - 1;

            if (celPozicio.sor() > vegeSor) {
                int eltoltas = celPozicio.sor() - vegeSor;
                return new Move(keresettJarmu.azonosito(), eltoltas);
            }

            if (celPozicio.sor() < kezdo.sor()) {
                int eltoltas = celPozicio.sor() - kezdo.sor();
                return new Move(keresettJarmu.azonosito(), eltoltas);
            }

            throw new IllegalArgumentException(
                    "A jármű már elfoglalja ezt a mezőt!"
            );
        }
    }
}