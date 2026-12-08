
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BoardLoader {

    public Board betolt(Path fajlUtvonal) throws IOException {

        if (fajlUtvonal == null) {
            throw new IllegalArgumentException(
                    "A fájl útvonala nem lehet null!"
            );
        }

        List<String> sorok = Files.readAllLines(
                fajlUtvonal,
                StandardCharsets.UTF_8
        );

        List<String> tartalmiSorok = sorok.stream()
                .map(String::trim)
                .filter(sor -> !sor.isEmpty())
                .filter(sor -> !sor.startsWith("#"))
                .toList();

        if (tartalmiSorok.isEmpty()) {
            throw new IllegalArgumentException(
                    "A pályafájl üres!"
            );
        }

        String[] meretek = tartalmiSorok.get(0).split(";");

        if (meretek.length != 2) {
            throw new IllegalArgumentException(
                    "A pálya méretét két számmal kell megadni!"
            );
        }

        int sorokSzama;
        int oszlopokSzama;

        try {
            sorokSzama = Integer.parseInt(meretek[0].trim());
            oszlopokSzama = Integer.parseInt(meretek[1].trim());
        } catch (NumberFormatException hiba) {
            throw new IllegalArgumentException(
                    "Hibás pályaméret!",
                    hiba
            );
        }

        if (sorokSzama < 6 || oszlopokSzama < 12) {
            throw new IllegalArgumentException(
                    "A pályának legalább 6x12-esnek kell lennie!"
            );
        }

        List<Vehicle> jarmuvek = new ArrayList<>();

        for (int i = 1; i < tartalmiSorok.size(); i++) {

            String[] adatok = tartalmiSorok.get(i).split(";");

            if (adatok.length != 6) {
                throw new IllegalArgumentException(
                        "Hibás járműadat a(z) "
                                + (i + 1) + ". sorban!"
                );
            }

            try {
                String azonosito = adatok[0].trim();
                VehicleColor szin = VehicleColor.valueOf(
                        adatok[1].trim().toUpperCase()
                );
                int hossz = Integer.parseInt(adatok[2].trim());
                VehicleOrientation tajolas =
                        VehicleOrientation.valueOf(
                                adatok[3].trim().toUpperCase()
                        );

                int sor = Integer.parseInt(adatok[4].trim());
                int oszlop = Integer.parseInt(adatok[5].trim());

                Vehicle jarmu = new Vehicle(
                        azonosito,
                        szin,
                        hossz,
                        tajolas,
                        new Position(sor, oszlop)
                );

                jarmuvek.add(jarmu);

            } catch (IllegalArgumentException hiba) {
                throw new IllegalArgumentException(
                        "Hibás járműadat a(z) "
                                + (i + 1) + ". sorban: "
                                + hiba.getMessage(),
                        hiba
                );
            }
        }

        if (jarmuvek.size() < 7) {
            throw new IllegalArgumentException(
                    "A pályának legalább 7 járművet kell tartalmaznia!"
            );
        }

        Vehicle celJarmu = jarmuvek.stream()
                .filter(jarmu -> jarmu.azonosito().equals("A"))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "A pályán nem található A jelű céljármű!"
                ));

        if (celJarmu.tajolas() != VehicleOrientation.VIZSZINTES
                || celJarmu.hossz() != 2
                || celJarmu.szin() != VehicleColor.PIROS) {
            throw new IllegalArgumentException(
                    "Az A céljárműnek piros, vízszintes, 2 hosszú járműnek kell lennie!"
            );
        }

        return new Board(
                sorokSzama,
                oszlopokSzama,
                jarmuvek
        );
    }
}
