
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

public class BoardGenerator {

    private static final int MAX_GENERALO_PROBA = 30;
    private static final int MAX_ELHELYEZESI_PROBA = 500;
    private static final int MAX_KERESITETT_ALLAPOT = 1500;

    private final Random veletlen = new Random();

    public Board general(int sorokSzama, int oszlopokSzama, int jarmuDb) {

        if (sorokSzama < 6 || oszlopokSzama < 12 || jarmuDb < 7) {
            throw new IllegalArgumentException(
                    "A pályának legalább 6x12-esnek és legalább 7 járművesnek kell lennie!"
            );
        }

        System.out.println("Pálya generálása...");

        for (int proba = 0; proba < MAX_GENERALO_PROBA; proba++) {

            List<Vehicle> jarmuvek = new ArrayList<>();

            int celSor = veletlen.nextInt(sorokSzama);

            jarmuvek.add(new Vehicle(
                    "A",
                    VehicleColor.PIROS,
                    2,
                    VehicleOrientation.VIZSZINTES,
                    new Position(celSor, 0)
            ));

            boolean sikerult = true;

            for (int i = 1; i < jarmuDb; i++) {

                boolean elhelyezve = false;

                for (int j = 0; j < MAX_ELHELYEZESI_PROBA; j++) {

                    int hossz = veletlen.nextBoolean() ? 2 : 3;

                    VehicleOrientation tajolas =
                            veletlen.nextBoolean()
                                    ? VehicleOrientation.VIZSZINTES
                                    : VehicleOrientation.FUGGOLEGES;

                    int sor;
                    int oszlop;

                    if (tajolas == VehicleOrientation.VIZSZINTES) {
                        sor = veletlen.nextInt(sorokSzama);
                        oszlop = veletlen.nextInt(oszlopokSzama - hossz + 1);
                    } else {
                        sor = veletlen.nextInt(sorokSzama - hossz + 1);
                        oszlop = veletlen.nextInt(oszlopokSzama);
                    }

                    VehicleColor[] szinek = Arrays.stream(VehicleColor.values())
                            .filter(szin -> szin != VehicleColor.PIROS)
                            .toArray(VehicleColor[]::new);

                    Vehicle ujJarmu = new Vehicle(
                            "J" + i,
                            szinek[veletlen.nextInt(szinek.length)],
                            hossz,
                            tajolas,
                            new Position(sor, oszlop)
                    );

                    Board aktualisTabla = new Board(
                            sorokSzama,
                            oszlopokSzama,
                            jarmuvek
                    );

                    if (aktualisTabla.elhelyezheto(ujJarmu)) {
                        jarmuvek.add(ujJarmu);
                        elhelyezve = true;
                        break;
                    }
                }

                if (!elhelyezve) {
                    sikerult = false;
                    break;
                }
            }

            if (!sikerult) {
                continue;
            }

            Board ujTabla = new Board(
                    sorokSzama,
                    oszlopokSzama,
                    jarmuvek
            );

            if (!celSorBlokkolt(ujTabla)) {
                continue;
            }

            System.out.println(
                    "Pálya elkészült, megoldhatóság ellenőrzése..."
            );

            if (megoldhato(ujTabla)) {
                System.out.println("Sikeres pályagenerálás!");
                return ujTabla;
            }
        }

        throw new IllegalStateException(
                "Nem sikerült megfelelő pályát generálni. Indítsd újra a programot!"
        );
    }

    private boolean celSorBlokkolt(Board tabla) {

        Vehicle celJarmu = null;

        for (Vehicle jarmu : tabla.jarmuvek()) {
            if (jarmu.azonosito().equals("A")) {
                celJarmu = jarmu;
                break;
            }
        }

        if (celJarmu == null) {
            return false;
        }

        int celSor = celJarmu.kezdoPozicio().sor();
        int elsoOszlop = celJarmu.kezdoPozicio().oszlop()
                + celJarmu.hossz();

        for (Vehicle jarmu : tabla.jarmuvek()) {

            if (jarmu.azonosito().equals("A")) {
                continue;
            }

            for (int i = 0; i < jarmu.hossz(); i++) {

                int sor = jarmu.kezdoPozicio().sor();
                int oszlop = jarmu.kezdoPozicio().oszlop();

                if (jarmu.tajolas() == VehicleOrientation.VIZSZINTES) {
                    oszlop += i;
                } else {
                    sor += i;
                }

                if (sor == celSor && oszlop >= elsoOszlop) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean megoldhato(Board kezdoTabla) {

        Queue<Board> varakozasiSor = new ArrayDeque<>();
        Set<String> latottAllapotok = new HashSet<>();

        varakozasiSor.add(kezdoTabla);
        latottAllapotok.add(tablaKulcs(kezdoTabla));

        int vizsgaltAllapotok = 0;

        while (!varakozasiSor.isEmpty()
                && vizsgaltAllapotok < MAX_KERESITETT_ALLAPOT) {

            Board aktualisTabla = varakozasiSor.poll();
            vizsgaltAllapotok++;

            if (aktualisTabla.celjarmuKijuthat(
                    new Move("A", aktualisTabla.oszlopokSzama()))) {
                return true;
            }

            for (Vehicle jarmu : aktualisTabla.jarmuvek()) {

                if (jarmu.azonosito().equals("A")) {
                    continue;
                }

                int maxEltoltas = jarmu.tajolas()
                        == VehicleOrientation.VIZSZINTES
                        ? aktualisTabla.oszlopokSzama()
                        : aktualisTabla.sorokSzama();

                for (int eltoltas = -maxEltoltas;
                     eltoltas <= maxEltoltas;
                     eltoltas++) {

                    if (eltoltas == 0) {
                        continue;
                    }

                    try {
                        Board ujTabla = aktualisTabla.mozgat(
                                new Move(jarmu.azonosito(), eltoltas)
                        );

                        String kulcs = tablaKulcs(ujTabla);

                        if (latottAllapotok.add(kulcs)) {
                            varakozasiSor.add(ujTabla);
                        }

                    } catch (IllegalArgumentException hiba) {
                        // Érvénytelen mozgatás kihagyása.
                    }
                }
            }
        }

        return false;
    }

    private String tablaKulcs(Board tabla) {

        StringBuilder kulcs = new StringBuilder();

        for (Vehicle jarmu : tabla.jarmuvek()) {
            kulcs.append(jarmu.azonosito())
                    .append(':')
                    .append(jarmu.kezdoPozicio().sor())
                    .append(',')
                    .append(jarmu.kezdoPozicio().oszlop())
                    .append(';');
        }

        return kulcs.toString();
    }
}
