
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleOrientation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

public class AIPlayer {

    private static final int KOZEPES_KERES_MELYSEGE = 2;
    private static final int KOZEPES_MAX_ALLAPOT = 15;
    private static final int NEHEZ_KERES_MELYSEGE = 6;
    private static final int NEHEZ_MAX_ALLAPOT = 20;
    private static final int EMLÉKEZET_MERETE = 30;

    private final Random veletlen = new Random();
    private final MoveValidator ellenorzo = new MoveValidator();
    private final AIDifficulty nehezseg;

    private final Set<String> korabbiAllapotok = new HashSet<>();
    private final Queue<String> allapotEmlékezet = new ArrayDeque<>();

    public AIPlayer() {
        this(AIDifficulty.KONNYU);
    }

    public AIPlayer(AIDifficulty nehezseg) {
        if (nehezseg == null) {
            throw new IllegalArgumentException(
                    "A nehézségi szint nem lehet null!"
            );
        }

        this.nehezseg = nehezseg;
    }

    public Move valasztLepest(Board tabla) {

        if (tabla == null) {
            throw new IllegalArgumentException(
                    "A tábla nem lehet null értékű!"
            );
        }

        Move kijutas = kijutasLepes(tabla);

        if (kijutas != null) {
            return kijutas;
        }

        List<Move> lehetsegesLepesek = ervenyesLepesek(tabla);

        if (lehetsegesLepesek.isEmpty()) {
            return null;
        }

        Move valasztott;

        if (nehezseg == AIDifficulty.KONNYU) {
            valasztott = konnyuLepes(tabla, lehetsegesLepesek);
        } else if (nehezseg == AIDifficulty.KOZEPES) {
            valasztott = kozepesLepes(tabla, lehetsegesLepesek);
        } else {
            valasztott = nehezLepes(tabla, lehetsegesLepesek);
        }

        if (valasztott != null
                && !tabla.celjarmuKijuthat(valasztott)) {
            allapotMegjegyzese(tabla.mozgat(valasztott));
        }

        return valasztott;
    }

    // KÖNNYŰ: véletlenszerű választás.
    private Move konnyuLepes(
            Board tabla,
            List<Move> lehetsegesLepesek) {

        List<Move> ujAllapototEredmenyezoLepesek =
                new ArrayList<>();

        for (Move lepes : lehetsegesLepesek) {

            Board ujTabla = tabla.mozgat(lepes);

            if (!korabbiAllapotok.contains(tablaKulcs(ujTabla))) {
                ujAllapototEredmenyezoLepesek.add(lepes);
            }
        }

        if (ujAllapototEredmenyezoLepesek.isEmpty()) {
            return veletlenLepes(lehetsegesLepesek);
        }

        return veletlenLepes(ujAllapototEredmenyezoLepesek);
    }

    // KÖZEPES: két lépésre előretekintő keresés.
    private Move kozepesLepes(
            Board tabla,
            List<Move> lehetsegesLepesek) {

        Move keresesiEredmeny = keresMegoldast(
                tabla,
                KOZEPES_KERES_MELYSEGE,
                KOZEPES_MAX_ALLAPOT
        );

        if (keresesiEredmeny != null) {
            return keresesiEredmeny;
        }

        return legjobbHeurisztikusLepes(
                tabla,
                lehetsegesLepesek
        );
    }

    // NEHÉZ: hat lépésre előretekintő keresés.
    private Move nehezLepes(
            Board tabla,
            List<Move> lehetsegesLepesek) {

        Move keresesiEredmeny = keresMegoldast(
                tabla,
                NEHEZ_KERES_MELYSEGE,
                NEHEZ_MAX_ALLAPOT
        );

        if (keresesiEredmeny != null) {
            return keresesiEredmeny;
        }

        return legjobbHeurisztikusLepes(
                tabla,
                lehetsegesLepesek
        );
    }

    // Szélességi keresés.
    private Move keresMegoldast(
            Board kezdoTabla,
            int maximalisMelyseg,
            int maximalisAllapot) {

        Queue<KeresesiAllapot> sor = new ArrayDeque<>();
        Set<String> meglatogatott = new HashSet<>();

        sor.add(new KeresesiAllapot(kezdoTabla, null, 0));
        meglatogatott.add(tablaKulcs(kezdoTabla));

        int vizsgaltAllapotok = 0;

        while (!sor.isEmpty()
                && vizsgaltAllapotok < maximalisAllapot) {

            KeresesiAllapot aktualis = sor.poll();
            vizsgaltAllapotok++;

            Move kijutas = kijutasLepes(aktualis.tabla());

            if (kijutas != null) {
                if (aktualis.elsoLepes() == null) {
                    return kijutas;
                }

                return aktualis.elsoLepes();
            }

            if (aktualis.melyseg() >= maximalisMelyseg) {
                continue;
            }

            List<Move> lehetsegesLepesek =
                    ervenyesLepesek(aktualis.tabla());

            for (Move lepes : lehetsegesLepesek) {

                Board ujTabla = aktualis.tabla().mozgat(lepes);
                String kulcs = tablaKulcs(ujTabla);

                if (!meglatogatott.add(kulcs)) {
                    continue;
                }

                Move elsoLepes = aktualis.elsoLepes() == null
                        ? lepes
                        : aktualis.elsoLepes();

                sor.add(new KeresesiAllapot(
                        ujTabla,
                        elsoLepes,
                        aktualis.melyseg() + 1
                ));
            }
        }

        return null;
    }

    // Heurisztikus választás.
    private Move legjobbHeurisztikusLepes(
            Board tabla,
            List<Move> lehetsegesLepesek) {

        if (lehetsegesLepesek.isEmpty()) {
            return null;
        }

        int legjobbPontszam = Integer.MIN_VALUE;
        List<Move> legjobbLepesek = new ArrayList<>();

        for (Move lepes : lehetsegesLepesek) {

            Board ujTabla = tabla.mozgat(lepes);
            int pontszam = tablaErteke(ujTabla);

            if (korabbiAllapotok.contains(tablaKulcs(ujTabla))) {
                pontszam -= 100000;
            }

            if (pontszam > legjobbPontszam) {
                legjobbPontszam = pontszam;
                legjobbLepesek.clear();
                legjobbLepesek.add(lepes);
            } else if (pontszam == legjobbPontszam) {
                legjobbLepesek.add(lepes);
            }
        }

        return veletlenLepes(legjobbLepesek);
    }

    private int tablaErteke(Board tabla) {

        int akadalyok = akadalyokSzama(tabla);
        int mozgaster = akadalyokMozgastere(tabla);

        return -10000 * akadalyok + mozgaster;
    }

    private int akadalyokSzama(Board tabla) {

        Vehicle celAuto = celAutoKeresese(tabla);

        if (celAuto == null) {
            return 0;
        }

        int celSor = celAuto.kezdoPozicio().sor();
        int elsoSzabadOszlop =
                celAuto.kezdoPozicio().oszlop() + celAuto.hossz();

        int akadalyok = 0;

        for (Vehicle jarmu : tabla.jarmuvek()) {

            if (jarmu.azonosito().equals("A")) {
                continue;
            }

            if (jarmuAkadaly(
                    jarmu,
                    celSor,
                    elsoSzabadOszlop,
                    tabla.oszlopokSzama())) {
                akadalyok++;
            }
        }

        return akadalyok;
    }

    private int akadalyokMozgastere(Board tabla) {

        Vehicle celAuto = celAutoKeresese(tabla);

        if (celAuto == null) {
            return 0;
        }

        int celSor = celAuto.kezdoPozicio().sor();
        int elsoSzabadOszlop =
                celAuto.kezdoPozicio().oszlop() + celAuto.hossz();

        int lehetosegek = 0;

        for (Vehicle jarmu : tabla.jarmuvek()) {

            if (jarmu.azonosito().equals("A")) {
                continue;
            }

            if (!jarmuAkadaly(
                    jarmu,
                    celSor,
                    elsoSzabadOszlop,
                    tabla.oszlopokSzama())) {
                continue;
            }

            int maxEltolas = Math.max(
                    tabla.sorokSzama(),
                    tabla.oszlopokSzama()
            );

            for (int eltoltas = -maxEltolas;
                 eltoltas <= maxEltolas;
                 eltoltas++) {

                if (eltoltas == 0) {
                    continue;
                }

                Move lepes = new Move(jarmu.azonosito(), eltoltas);

                if (ellenorzo.ervenyes(tabla, lepes)
                        && !tabla.celjarmuKijuthat(lepes)) {
                    lehetosegek++;
                }
            }
        }

        return lehetosegek;
    }

    private boolean jarmuAkadaly(
            Vehicle jarmu,
            int celSor,
            int elsoSzabadOszlop,
            int oszlopokSzama) {

        for (int i = 0; i < jarmu.hossz(); i++) {

            int sor = jarmu.kezdoPozicio().sor();
            int oszlop = jarmu.kezdoPozicio().oszlop();

            if (jarmu.tajolas() == VehicleOrientation.VIZSZINTES) {
                oszlop += i;
            } else {
                sor += i;
            }

            if (sor == celSor
                    && oszlop >= elsoSzabadOszlop
                    && oszlop < oszlopokSzama) {
                return true;
            }
        }

        return false;
    }

    private Vehicle celAutoKeresese(Board tabla) {

        for (Vehicle jarmu : tabla.jarmuvek()) {
            if (jarmu.azonosito().equals("A")) {
                return jarmu;
            }
        }

        return null;
    }

    private Move kijutasLepes(Board tabla) {

        int maxEltolas = tabla.oszlopokSzama() + 3;

        for (int eltoltas = 1;
             eltoltas <= maxEltolas;
             eltoltas++) {

            Move lepes = new Move("A", eltoltas);

            if (tabla.celjarmuKijuthat(lepes)) {
                return lepes;
            }
        }

        return null;
    }

    private List<Move> ervenyesLepesek(Board tabla) {

        List<Move> lehetsegesLepesek = new ArrayList<>();

        int maxEltolas = Math.max(
                tabla.sorokSzama(),
                tabla.oszlopokSzama()
        ) + 3;

        for (Vehicle jarmu : tabla.jarmuvek()) {

            if (jarmu.azonosito().equals("A")) {
                continue;
            }

            for (int eltoltas = -maxEltolas;
                 eltoltas <= maxEltolas;
                 eltoltas++) {

                if (eltoltas == 0) {
                    continue;
                }

                Move lepes = new Move(jarmu.azonosito(), eltoltas);

                if (ellenorzo.ervenyes(tabla, lepes)) {
                    lehetsegesLepesek.add(lepes);
                }
            }
        }

        return lehetsegesLepesek;
    }

    private Move veletlenLepes(List<Move> lehetsegesLepesek) {

        if (lehetsegesLepesek.isEmpty()) {
            return null;
        }

        int index = veletlen.nextInt(lehetsegesLepesek.size());

        return lehetsegesLepesek.get(index);
    }

    private void allapotMegjegyzese(Board tabla) {

        String kulcs = tablaKulcs(tabla);

        if (korabbiAllapotok.add(kulcs)) {
            allapotEmlékezet.add(kulcs);
        }

        while (allapotEmlékezet.size() > EMLÉKEZET_MERETE) {
            String regiAllapot = allapotEmlékezet.poll();
            korabbiAllapotok.remove(regiAllapot);
        }
    }

    // A tábla egyedi kulcsának előállítása.
    private String tablaKulcs(Board tabla) {

        StringBuilder kulcs = new StringBuilder();

        kulcs.append(tabla.sorokSzama())
                .append("x")
                .append(tabla.oszlopokSzama())
                .append("|");

        List<Vehicle> rendezettJarmuvek =
                new ArrayList<>(tabla.jarmuvek());

        rendezettJarmuvek.sort(
                Comparator.comparing(Vehicle::azonosito)
        );

        for (Vehicle jarmu : rendezettJarmuvek) {

            String azonosito = jarmu.azonosito();

            kulcs.append(azonosito.length())
                    .append(":")
                    .append(azonosito)
                    .append(":")
                    .append(jarmu.hossz())
                    .append(":")
                    .append(jarmu.tajolas())
                    .append(":")
                    .append(jarmu.kezdoPozicio().sor())
                    .append(":")
                    .append(jarmu.kezdoPozicio().oszlop())
                    .append("|");
        }

        return kulcs.toString();
    }

    private record KeresesiAllapot(
            Board tabla,
            Move elsoLepes,
            int melyseg
    ) {
    }
}
