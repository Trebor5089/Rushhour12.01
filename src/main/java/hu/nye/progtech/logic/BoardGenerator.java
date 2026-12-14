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

    private static final int MAX_ELHELYEZESI_PROBA = 500;

    private final Random veletlen;

    public BoardGenerator() {
        this(new Random());
    }

    public BoardGenerator(Random veletlen) {
        if (veletlen == null) {
            throw new IllegalArgumentException(
                    "A véletlenszám-generátor nem lehet null!"
            );
        }
        this.veletlen = veletlen;
    }

    private record MegoldasAdat(
            int lepesekSzama,
            int mozgatottJarmuvekSzama
    ) {
    }

    private record KeresesiAllapot(
            Board tabla,
            KeresesiAllapot elozo,
            String mozgatottJarmu,
            int melyseg
    ) {
    }

    public Board general(
            int sorokSzama,
            int oszlopokSzama,
            int jarmuDb
    ) {
        return general(
                sorokSzama,
                oszlopokSzama,
                jarmuDb,
                AIDifficulty.KONNYU
        );
    }

    public Board general(
            int sorokSzama,
            int oszlopokSzama,
            int jarmuDb,
            AIDifficulty nehezseg
    ) {

        if (sorokSzama < 6
                || oszlopokSzama < 12
                || jarmuDb < 7) {
            throw new IllegalArgumentException(
                    "A pályának legalább 6x12-esnek "
                            + "és legalább 7 járművesnek kell lennie!"
            );
        }

        if (nehezseg == null) {
            throw new IllegalArgumentException(
                    "A nehézségi szint nem lehet null!"
            );
        }

        int maximalisProba = maximalisGeneralasiProba(nehezseg);
        int maximalisAllapot = maximalisKeresettAllapot(nehezseg);

        System.out.println("Pálya generálása...");

        Board legjobbTabla = null;
        int legjobbPontszam = -1;

        for (int proba = 0; proba < maximalisProba; proba++) {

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
                        oszlop = veletlen.nextInt(
                                oszlopokSzama - hossz + 1
                        );
                    } else {
                        sor = veletlen.nextInt(
                                sorokSzama - hossz + 1
                        );
                        oszlop = veletlen.nextInt(oszlopokSzama);
                    }

                    VehicleColor[] szinek =
                            Arrays.stream(VehicleColor.values())
                                    .filter(szin ->
                                            szin != VehicleColor.PIROS
                                    )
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

            int blokkolok = celSorAkadalyokSzama(ujTabla);

            if (blokkolok < minimalisBlokkolok(nehezseg)) {
                continue;
            }

            MegoldasAdat megoldas = megoldasKeresese(
                    ujTabla,
                    maximalisAllapot
            );

            if (megoldas == null) {
                continue;
            }

            int pontszam =
                    blokkolok * 10
                            + megoldas.lepesekSzama() * 3
                            + megoldas.mozgatottJarmuvekSzama() * 8;

            if (pontszam > legjobbPontszam) {
                legjobbPontszam = pontszam;
                legjobbTabla = ujTabla;
            }

            if (megfeleloKomplexitas(
                    ujTabla,
                    megoldas,
                    nehezseg
            )) {
                palyaInformacioKiirasa(blokkolok, megoldas);
                return ujTabla;
            }
        }

        if (legjobbTabla != null) {
            System.out.println(
                    "Figyelem: a generálási időkorláton belül "
                            + "nem sikerült teljesen elérni a kívánt nehézséget."
            );
            System.out.println(
                    "A legjobb megtalált megoldható pálya kerül betöltésre."
            );

            MegoldasAdat legjobbMegoldas = megoldasKeresese(
                    legjobbTabla,
                    maximalisAllapot
            );

            if (legjobbMegoldas != null) {
                palyaInformacioKiirasa(
                        celSorAkadalyokSzama(legjobbTabla),
                        legjobbMegoldas
                );
            }

            return legjobbTabla;
        }

        System.out.println(
                "A véletlenszerű generálás nem talált megfelelő pályát."
        );
        System.out.println(
                "Tartalékpálya betöltése..."
        );

        Board tartalekTabla = tartalekPalyaGeneralasa(
                sorokSzama,
                oszlopokSzama,
                jarmuDb
        );

        System.out.println("Tartalékpálya sikeresen elkészült!");
        System.out.println("Célútvonal-blokkolók: 4");
        System.out.println("Megoldáshoz szükséges lépések: 5");
        System.out.println("Megmozgatandó különböző járművek: 4");

        return tartalekTabla;
    }

    private int maximalisGeneralasiProba(AIDifficulty nehezseg) {
        return switch (nehezseg) {
            case KONNYU -> 20;
            case KOZEPES -> 14;
            case NEHEZ -> 10;
        };
    }

    private int maximalisKeresettAllapot(AIDifficulty nehezseg) {
        return switch (nehezseg) {
            case KONNYU -> 1000;
            case KOZEPES -> 1500;
            case NEHEZ -> 2200;
        };
    }

    private void palyaInformacioKiirasa(
            int blokkolok,
            MegoldasAdat megoldas
    ) {
        System.out.println("Sikeres pályagenerálás!");
        System.out.println("Célútvonal-blokkolók: " + blokkolok);
        System.out.println(
                "Megoldáshoz szükséges lépések: "
                        + megoldas.lepesekSzama()
        );
        System.out.println(
                "Megmozgatandó különböző járművek: "
                        + megoldas.mozgatottJarmuvekSzama()
        );
    }

    public boolean megfelelNehezsegnek(
            Board tabla,
            AIDifficulty nehezseg
    ) {

        if (tabla == null || nehezseg == null) {
            return false;
        }

        if (celSorAkadalyokSzama(tabla)
                < minimalisBlokkolok(nehezseg)) {
            return false;
        }

        MegoldasAdat megoldas = megoldasKeresese(
                tabla,
                maximalisKeresettAllapot(nehezseg)
        );

        return megoldas != null
                && megfeleloKomplexitas(
                tabla,
                megoldas,
                nehezseg
        );
    }

    private boolean megfeleloKomplexitas(
            Board tabla,
            MegoldasAdat megoldas,
            AIDifficulty nehezseg
    ) {

        int blokkolok = celSorAkadalyokSzama(tabla);

        return blokkolok >= minimalisBlokkolok(nehezseg)
                && megoldas.lepesekSzama()
                >= minimalisLepesek(nehezseg)
                && megoldas.mozgatottJarmuvekSzama()
                >= minimalisMozgatottJarmuvek(nehezseg);
    }

    private int minimalisBlokkolok(AIDifficulty nehezseg) {
        return switch (nehezseg) {
            case KONNYU -> 1;
            case KOZEPES -> 2;
            case NEHEZ -> 3;
        };
    }

    private int minimalisLepesek(AIDifficulty nehezseg) {
        return switch (nehezseg) {
            case KONNYU -> 1;
            case KOZEPES -> 3;
            case NEHEZ -> 5;
        };
    }

    private int minimalisMozgatottJarmuvek(
            AIDifficulty nehezseg
    ) {
        return switch (nehezseg) {
            case KONNYU -> 1;
            case KOZEPES -> 2;
            case NEHEZ -> 4;
        };
    }

    private int celSorAkadalyokSzama(Board tabla) {

        Vehicle celJarmu = null;

        for (Vehicle jarmu : tabla.jarmuvek()) {
            if (jarmu.azonosito().equals("A")) {
                celJarmu = jarmu;
                break;
            }
        }

        if (celJarmu == null) {
            return 0;
        }

        int celSor = celJarmu.kezdoPozicio().sor();
        int elsoOszlop =
                celJarmu.kezdoPozicio().oszlop()
                        + celJarmu.hossz();

        int blokkolok = 0;

        for (Vehicle jarmu : tabla.jarmuvek()) {

            if (jarmu.azonosito().equals("A")) {
                continue;
            }

            boolean blokkolja = false;

            for (int i = 0; i < jarmu.hossz(); i++) {

                int sor = jarmu.kezdoPozicio().sor();
                int oszlop = jarmu.kezdoPozicio().oszlop();

                if (jarmu.tajolas()
                        == VehicleOrientation.VIZSZINTES) {
                    oszlop += i;
                } else {
                    sor += i;
                }

                if (sor == celSor && oszlop >= elsoOszlop) {
                    blokkolja = true;
                    break;
                }
            }

            if (blokkolja) {
                blokkolok++;
            }
        }

        return blokkolok;
    }

    private boolean celSorBlokkolt(Board tabla) {
        return celSorAkadalyokSzama(tabla) > 0;
    }

    private boolean megoldhato(Board kezdoTabla) {
        return megoldasKeresese(
                kezdoTabla,
                10000
        ) != null;
    }

    private MegoldasAdat megoldasKeresese(Board kezdoTabla) {
        return megoldasKeresese(kezdoTabla, 10000);
    }

    private MegoldasAdat megoldasKeresese(
            Board kezdoTabla,
            int maximalisAllapot
    ) {

        Queue<KeresesiAllapot> varakozasiSor =
                new ArrayDeque<>();

        Set<String> latottAllapotok = new HashSet<>();

        KeresesiAllapot kezdoAllapot =
                new KeresesiAllapot(
                        kezdoTabla,
                        null,
                        null,
                        0
                );

        varakozasiSor.add(kezdoAllapot);
        latottAllapotok.add(tablaKulcs(kezdoTabla));

        int vizsgaltAllapotok = 0;

        while (!varakozasiSor.isEmpty()
                && vizsgaltAllapotok < maximalisAllapot) {

            KeresesiAllapot aktualis =
                    varakozasiSor.poll();

            vizsgaltAllapotok++;

            if (aktualis.tabla().celjarmuKijuthat(
                    new Move(
                            "A",
                            aktualis.tabla().oszlopokSzama()
                    )
            )) {
                return megoldasAdatKiszamitasa(aktualis);
            }

            for (Vehicle jarmu : aktualis.tabla().jarmuvek()) {

                if (jarmu.azonosito().equals("A")) {
                    continue;
                }

                int maxEltoltas =
                        jarmu.tajolas()
                                == VehicleOrientation.VIZSZINTES
                                ? aktualis.tabla().oszlopokSzama()
                                : aktualis.tabla().sorokSzama();

                for (int eltoltas = -maxEltoltas;
                     eltoltas <= maxEltoltas;
                     eltoltas++) {

                    if (eltoltas == 0) {
                        continue;
                    }

                    try {
                        Board ujTabla =
                                aktualis.tabla().mozgat(
                                        new Move(
                                                jarmu.azonosito(),
                                                eltoltas
                                        )
                                );

                        String kulcs = tablaKulcs(ujTabla);

                        if (latottAllapotok.add(kulcs)) {

                            varakozasiSor.add(
                                    new KeresesiAllapot(
                                            ujTabla,
                                            aktualis,
                                            jarmu.azonosito(),
                                            aktualis.melyseg() + 1
                                    )
                            );
                        }

                    } catch (IllegalArgumentException hiba) {
                        // Érvénytelen mozgatás kihagyása.
                    }
                }
            }
        }

        return null;
    }

    private MegoldasAdat megoldasAdatKiszamitasa(
            KeresesiAllapot vegAllapot
    ) {

        Set<String> mozgatottJarmuvek = new HashSet<>();

        KeresesiAllapot aktualis = vegAllapot;

        while (aktualis.elozo() != null) {

            String azonosito = aktualis.mozgatottJarmu();

            if (azonosito != null && !azonosito.equals("A")) {
                mozgatottJarmuvek.add(azonosito);
            }

            aktualis = aktualis.elozo();
        }

        return new MegoldasAdat(
                vegAllapot.melyseg() + 1,
                mozgatottJarmuvek.size()
        );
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


    Board tartalekPalyaGeneralasa(
            int sorokSzama,
            int oszlopokSzama,
            int jarmuDb
    ) {
        List<Vehicle> jarmuvek = new ArrayList<>();

        // A céljármű véletlenszerű sorba kerül.
        int celSor = veletlen.nextInt(
                Math.min(4, sorokSzama - 2)
        );

        jarmuvek.add(new Vehicle(
                "A",
                VehicleColor.PIROS,
                2,
                VehicleOrientation.VIZSZINTES,
                new Position(celSor, 0)
        ));

        // A négy akadály helye változó sorrendben kerül kiválasztásra.
        List<Integer> oszlopok = new ArrayList<>(
                List.of(2, 4, 6, 8)
        );
        java.util.Collections.shuffle(oszlopok, veletlen);

        for (int i = 0; i < 4; i++) {
            jarmuvek.add(new Vehicle(
                    "J" + (i + 1),
                    VehicleColor.values()[
                            1 + veletlen.nextInt(
                                    VehicleColor.values().length - 1
                            )
                            ],
                    2,
                    VehicleOrientation.FUGGOLEGES,
                    new Position(celSor, oszlopok.get(i))
            ));
        }

        Board tabla = new Board(
                sorokSzama,
                oszlopokSzama,
                jarmuvek
        );

        // A többi jármű véletlenszerű helyre kerül.
        for (int i = 5; i < jarmuDb; i++) {
            boolean elhelyezve = false;

            for (int proba = 0; proba < 1000; proba++) {
                int hossz = veletlen.nextBoolean() ? 2 : 3;

                VehicleOrientation tajolas =
                        veletlen.nextBoolean()
                                ? VehicleOrientation.VIZSZINTES
                                : VehicleOrientation.FUGGOLEGES;

                int sor;
                int oszlop;

                if (tajolas == VehicleOrientation.VIZSZINTES) {
                    sor = veletlen.nextInt(sorokSzama);
                    oszlop = veletlen.nextInt(
                            oszlopokSzama - hossz + 1
                    );
                } else {
                    sor = veletlen.nextInt(
                            sorokSzama - hossz + 1
                    );
                    oszlop = veletlen.nextInt(oszlopokSzama);
                }

                Vehicle ujJarmu = new Vehicle(
                        "J" + (i + 1),
                        VehicleColor.values()[
                                1 + veletlen.nextInt(
                                        VehicleColor.values().length - 1
                                )
                                ],
                        hossz,
                        tajolas,
                        new Position(sor, oszlop)
                );

                if (!tabla.elhelyezheto(ujJarmu)) {
                    continue;
                }

                // Nem foglalhatja el a blokkolók lefelé vezető útját.
                boolean utbanVan = false;

                for (int k = 0; k < hossz; k++) {
                    int jarmuSor = sor;
                    int jarmuOszlop = oszlop;

                    if (tajolas == VehicleOrientation.VIZSZINTES) {
                        jarmuOszlop += k;
                    } else {
                        jarmuSor += k;
                    }

                    if (jarmuSor == celSor && jarmuOszlop >= 2) {
                        utbanVan = true;
                    }

                    for (int oszlopBlokkolo : oszlopok) {
                        if (jarmuOszlop == oszlopBlokkolo
                                && jarmuSor >= celSor
                                && jarmuSor <= celSor + 2) {
                            utbanVan = true;
                        }
                    }
                }

                if (!utbanVan) {
                    List<Vehicle> ujLista = new ArrayList<>(
                            tabla.jarmuvek()
                    );
                    ujLista.add(ujJarmu);

                    tabla = new Board(
                            sorokSzama,
                            oszlopokSzama,
                            ujLista
                    );

                    elhelyezve = true;
                    break;
                }
            }

            if (!elhelyezve) {
                break;
            }
        }

        return tabla;
    }
}