package hu.nye.progtech.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class Board {

    private final int sorokSzama;
    private final int oszlopokSzama;
    private final List<Vehicle> jarmuvek;

    public Board(int sorokSzama, int oszlopokSzama, List<Vehicle> jarmuvek) {

        if (sorokSzama <= 0 || oszlopokSzama <= 0) {
            throw new IllegalArgumentException("A pálya mérete érvénytelen!");
        }

        if (jarmuvek == null) {
            throw new IllegalArgumentException("A járműlista nem lehet null!");
        }

        // Ellenőrizzük, hogy minden járműnek egyedi azonosítója legyen.
        Set<String> azonositok = new HashSet<>();

        for (Vehicle jarmu : jarmuvek) {
            if (jarmu == null) {
                throw new IllegalArgumentException(
                        "A járműlista nem tartalmazhat null elemet!"
                );
            }

            if (!azonositok.add(jarmu.azonosito())) {
                throw new IllegalArgumentException(
                        "A járművek azonosítójának egyedinek kell lennie!"
                );
            }
        }

        this.sorokSzama = sorokSzama;
        this.oszlopokSzama = oszlopokSzama;
        this.jarmuvek = List.copyOf(jarmuvek);

        for (Vehicle jarmu : this.jarmuvek) {

            if (!jarmuPalyanBelul(jarmu)) {
                throw new IllegalArgumentException(
                        "Egy jármű kívül esik a pályán!"
                );
            }

            if (utkozik(jarmu)) {
                throw new IllegalArgumentException(
                        "Két jármű nem foglalhatja el ugyanazt a mezőt!"
                );
            }
        }
    }

    public int sorokSzama() {
        return sorokSzama;
    }

    public int oszlopokSzama() {
        return oszlopokSzama;
    }

    public List<Vehicle> jarmuvek() {
        return jarmuvek;
    }

    public boolean palyanBelul(Position pozicio) {

        return pozicio != null
                && pozicio.sor() >= 0
                && pozicio.sor() < sorokSzama
                && pozicio.oszlop() >= 0
                && pozicio.oszlop() < oszlopokSzama;
    }

    public boolean utkozik(Vehicle vizsgaltJarmu) {

        if (vizsgaltJarmu == null) {
            return false;
        }

        for (Vehicle masikJarmu : jarmuvek) {

            if (vizsgaltJarmu.azonosito().equals(masikJarmu.azonosito())) {
                continue;
            }

            for (int i = 0; i < vizsgaltJarmu.hossz(); i++) {

                Position vizsgaltPozicio = new Position(
                        vizsgaltJarmu.kezdoPozicio().sor()
                                + (vizsgaltJarmu.tajolas()
                                == VehicleOrientation.FUGGOLEGES ? i : 0),
                        vizsgaltJarmu.kezdoPozicio().oszlop()
                                + (vizsgaltJarmu.tajolas()
                                == VehicleOrientation.VIZSZINTES ? i : 0)
                );

                for (int j = 0; j < masikJarmu.hossz(); j++) {

                    Position masikPozicio = new Position(
                            masikJarmu.kezdoPozicio().sor()
                                    + (masikJarmu.tajolas()
                                    == VehicleOrientation.FUGGOLEGES ? j : 0),
                            masikJarmu.kezdoPozicio().oszlop()
                                    + (masikJarmu.tajolas()
                                    == VehicleOrientation.VIZSZINTES ? j : 0)
                    );

                    if (vizsgaltPozicio.equals(masikPozicio)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean jarmuPalyanBelul(Vehicle jarmu) {

        if (jarmu == null) {
            return false;
        }

        for (int i = 0; i < jarmu.hossz(); i++) {

            int sor = jarmu.kezdoPozicio().sor();
            int oszlop = jarmu.kezdoPozicio().oszlop();

            if (jarmu.tajolas() == VehicleOrientation.FUGGOLEGES) {
                sor += i;
            } else {
                oszlop += i;
            }

            if (!palyanBelul(new Position(sor, oszlop))) {
                return false;
            }
        }

        return true;
    }

    public boolean elhelyezheto(Vehicle jarmu) {

        return jarmu != null
                && jarmuPalyanBelul(jarmu)
                && !utkozik(jarmu);
    }

    public Board mozgat(Move lepes) {

        if (lepes == null) {
            throw new IllegalArgumentException("A lépés nem lehet null!");
        }

        if (lepes.eltoltas() == 0
                || lepes.eltoltas() == Integer.MIN_VALUE) {
            throw new IllegalArgumentException("Az eltolás érvénytelen!");
        }

        Vehicle mozgatottJarmu = null;

        // Megkeressük a mozgatni kívánt járművet.
        for (Vehicle jarmu : jarmuvek) {

            if (jarmu.azonosito().equals(lepes.azonosito())) {
                mozgatottJarmu = jarmu;
                break;
            }
        }

        if (mozgatottJarmu == null) {
            throw new IllegalArgumentException("Nem található ilyen jármű!");
        }

        int eltoltas = lepes.eltoltas();

        int irany = eltoltas > 0 ? 1 : -1;
        int lepesekSzama = Math.abs(eltoltas);

        int sorValtozas = 0;
        int oszlopValtozas = 0;

        if (mozgatottJarmu.tajolas() == VehicleOrientation.VIZSZINTES) {
            oszlopValtozas = irany;
        } else {
            sorValtozas = irany;
        }

        Position kezdoPozicio = mozgatottJarmu.kezdoPozicio();

        // Előre ellenőrizzük a végső pozíciót, hogy ne legyen
        // szükségtelenül hosszú vagy túlcsorduló mozgatási ciklus.
        long vegsoSor = (long) kezdoPozicio.sor()
                + (long) sorValtozas * lepesekSzama;

        long vegsoOszlop = (long) kezdoPozicio.oszlop()
                + (long) oszlopValtozas * lepesekSzama;

        if (vegsoSor < 0
                || vegsoSor >= sorokSzama
                || vegsoOszlop < 0
                || vegsoOszlop >= oszlopokSzama) {
            throw new IllegalArgumentException(
                    "A mozgás túllépné a pálya határát!"
            );
        }

        Position vegsoPozicio = new Position(
                (int) vegsoSor,
                (int) vegsoOszlop
        );

        Vehicle vegsoJarmu = new Vehicle(
                mozgatottJarmu.azonosito(),
                mozgatottJarmu.szin(),
                mozgatottJarmu.hossz(),
                mozgatottJarmu.tajolas(),
                vegsoPozicio
        );

        if (!jarmuPalyanBelul(vegsoJarmu)) {
            throw new IllegalArgumentException(
                    "A mozgás túllépné a pálya határát!"
            );
        }

        List<Vehicle> aktualisJarmuvek = new ArrayList<>(jarmuvek);

        // Egyesével ellenőrizzük a jármű minden köztes pozícióját.
        for (int i = 1; i <= lepesekSzama; i++) {

            Position ujPozicio = new Position(
                    (int) ((long) kezdoPozicio.sor()
                            + (long) sorValtozas * i),
                    (int) ((long) kezdoPozicio.oszlop()
                            + (long) oszlopValtozas * i)
            );

            Vehicle ujJarmu = new Vehicle(
                    mozgatottJarmu.azonosito(),
                    mozgatottJarmu.szin(),
                    mozgatottJarmu.hossz(),
                    mozgatottJarmu.tajolas(),
                    ujPozicio
            );

            Board aktualisTabla = new Board(
                    sorokSzama,
                    oszlopokSzama,
                    aktualisJarmuvek
            );

            if (!aktualisTabla.elhelyezheto(ujJarmu)) {
                throw new IllegalArgumentException(
                        "A mozgás nem lehetséges: akadály vagy pályahatár!"
                );
            }

            // A régi járművet lecseréljük az új pozíciójúra.
            for (int j = 0; j < aktualisJarmuvek.size(); j++) {

                if (aktualisJarmuvek.get(j).azonosito()
                        .equals(ujJarmu.azonosito())) {

                    aktualisJarmuvek.set(j, ujJarmu);
                    break;
                }
            }

            mozgatottJarmu = ujJarmu;
        }

        return new Board(sorokSzama, oszlopokSzama, aktualisJarmuvek);
    }

    public boolean celJarmuUtanSzabadAzUt(String celAzonosito) {

        if (celAzonosito == null || celAzonosito.isBlank()) {
            return false;
        }

        Vehicle celJarmu = null;

        // Megkeressük a céljárművet.
        for (Vehicle jarmu : jarmuvek) {
            if (jarmu.azonosito().equals(celAzonosito)) {
                celJarmu = jarmu;
                break;
            }
        }

        // Ha nem találjuk, vagy nem vízszintes, nem használható a kijárat.
        if (celJarmu == null
                || celJarmu.tajolas() != VehicleOrientation.VIZSZINTES) {
            return false;
        }

        int celSor = celJarmu.kezdoPozicio().sor();
        int elsoSzabadOszlop = celJarmu.kezdoPozicio().oszlop()
                + celJarmu.hossz();

        // Megnézzük a céljármű előtti összes mezőt.
        for (int oszlop = elsoSzabadOszlop;
             oszlop < oszlopokSzama;
             oszlop++) {

            for (Vehicle masikJarmu : jarmuvek) {
                if (masikJarmu.azonosito().equals(celAzonosito)) {
                    continue;
                }

                // Megnézzük, hogy a másik jármű elfoglalja-e ezt a mezőt.
                for (int i = 0; i < masikJarmu.hossz(); i++) {
                    int masikSor = masikJarmu.kezdoPozicio().sor();
                    int masikOszlop = masikJarmu.kezdoPozicio().oszlop();

                    if (masikJarmu.tajolas() == VehicleOrientation.VIZSZINTES) {
                        masikOszlop += i;
                    } else {
                        masikSor += i;
                    }

                    if (masikSor == celSor && masikOszlop == oszlop) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public boolean celjarmuKijuthat(Move lepes) {

        if (lepes == null
                || !lepes.azonosito().equals("A")
                || lepes.eltoltas() <= 0) {
            return false;
        }

        Vehicle celJarmu = null;

        for (Vehicle jarmu : jarmuvek) {
            if (jarmu.azonosito().equals("A")) {
                celJarmu = jarmu;
                break;
            }
        }

        if (celJarmu == null
                || celJarmu.tajolas() != VehicleOrientation.VIZSZINTES) {
            return false;
        }

        long ujKezdoOszlop =
                (long) celJarmu.kezdoPozicio().oszlop() + lepes.eltoltas();

        if (ujKezdoOszlop < oszlopokSzama) {
            return false;
        }

        return celJarmuUtanSzabadAzUt("A");
    }

    public Board jarmuEltavolitasa(String azonosito) {

        if (azonosito == null || azonosito.isBlank()) {
            throw new IllegalArgumentException(
                    "A jármű azonosítója nem lehet üres!"
            );
        }

        List<Vehicle> ujJarmuvek = new ArrayList<>(jarmuvek);

        boolean eltavolitva = ujJarmuvek.removeIf(
                jarmu -> jarmu.azonosito().equals(azonosito)
        );

        if (!eltavolitva) {
            throw new IllegalArgumentException(
                    "Nem található ilyen jármű a pályán!"
            );
        }

        return new Board(
                sorokSzama,
                oszlopokSzama,
                ujJarmuvek
        );
    }

    @Override
    public boolean equals(Object objektum) {
        if (this == objektum) {
            return true;
        }

        if (objektum == null || getClass() != objektum.getClass()) {
            return false;
        }

        Board masikTabla = (Board) objektum;

        return sorokSzama == masikTabla.sorokSzama
                && oszlopokSzama == masikTabla.oszlopokSzama
                && jarmuvek.equals(masikTabla.jarmuvek);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sorokSzama, oszlopokSzama, jarmuvek);
    }

    @Override
    public String toString() {
        return "Board{"
                + "sorokSzama=" + sorokSzama
                + ", oszlopokSzama=" + oszlopokSzama
                + ", jarmuvek=" + jarmuvek
                + '}';
    }
}