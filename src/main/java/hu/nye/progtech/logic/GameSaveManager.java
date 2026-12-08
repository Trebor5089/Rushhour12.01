
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Player;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class GameSaveManager {

    private static final String FEJLEC = "RUSHHOUR_MENTES;1";

    public void mentes(
            CompetitionGame jatek,
            AIDifficulty nehezseg,
            Path fajl) throws IOException {

        if (jatek == null || nehezseg == null || fajl == null) {
            throw new IllegalArgumentException(
                    "A mentés adatai nem lehetnek null értékűek!"
            );
        }

        List<String> sorok = new ArrayList<>();

        sorok.add(FEJLEC);
        sorok.add("NEHEZSEG;" + nehezseg.name());
        sorok.add("EMBERI_NEV;" + kodol(jatek.emberiJatekos().nev()));
        sorok.add("GEP_NEV;" + kodol(jatek.gepiJatekos().nev()));
        sorok.add("EMBERI_LEPESEK;" + jatek.emberiLepesek());
        sorok.add("GEP_LEPESEK;" + jatek.gepiLepesek());
        sorok.add("EMBER_BEFEJEZTE;" + jatek.emberBefejezte());
        sorok.add("GEP_BEFEJEZTE;" + jatek.gepBefejezte());
        sorok.add("GEP_FELADTA;" + jatek.gepFeladta());

        tablaMentese(sorok, "EMBERI", jatek.emberiTabla());
        tablaMentese(sorok, "GEP", jatek.gepiTabla());

        Path szuloMappa = fajl.toAbsolutePath().getParent();

        if (szuloMappa != null) {
            Files.createDirectories(szuloMappa);
        }

        Files.write(
                fajl,
                sorok,
                StandardCharsets.UTF_8
        );
    }

    public MentesAllapot betolt(Path fajl) throws IOException {

        if (fajl == null || !Files.exists(fajl)) {
            throw new IOException("A mentési fájl nem található!");
        }

        List<String> sorok = Files.readAllLines(
                fajl,
                StandardCharsets.UTF_8
        );

        if (sorok.isEmpty() || !FEJLEC.equals(sorok.get(0))) {
            throw new IOException("Érvénytelen vagy nem támogatott mentési fájl!");
        }

        try {
            String nehezsegSzoveg = ertekLekerdezese(sorok, "NEHEZSEG");
            AIDifficulty nehezseg = AIDifficulty.valueOf(nehezsegSzoveg);

            String emberNev = dekodol(
                    ertekLekerdezese(sorok, "EMBERI_NEV")
            );

            String gepNev = dekodol(
                    ertekLekerdezese(sorok, "GEP_NEV")
            );

            int emberiLepesek = Integer.parseInt(
                    ertekLekerdezese(sorok, "EMBERI_LEPESEK")
            );

            int gepiLepesek = Integer.parseInt(
                    ertekLekerdezese(sorok, "GEP_LEPESEK")
            );

            boolean emberBefejezte = Boolean.parseBoolean(
                    ertekLekerdezese(sorok, "EMBER_BEFEJEZTE")
            );

            boolean gepBefejezte = Boolean.parseBoolean(
                    ertekLekerdezese(sorok, "GEP_BEFEJEZTE")
            );

            boolean gepFeladta = Boolean.parseBoolean(
                    ertekLekerdezese(sorok, "GEP_FELADTA")
            );

            if (emberiLepesek < 0 || gepiLepesek < 0) {
                throw new IllegalArgumentException(
                        "A lépésszám nem lehet negatív!"
                );
            }

            String emberNevEllenorzes = emberNev;
            String gepNevEllenorzes = gepNev;

            Player ember = new Player(emberNevEllenorzes, false);
            Player gep = new Player(gepNevEllenorzes, true);

            Board emberiTabla = tablaBetoltese(sorok, "EMBERI");
            Board gepiTabla = tablaBetoltese(sorok, "GEP");

            return new MentesAllapot(
                    emberiTabla,
                    gepiTabla,
                    ember,
                    gep,
                    nehezseg,
                    emberiLepesek,
                    gepiLepesek,
                    emberBefejezte,
                    gepBefejezte,
                    gepFeladta
            );

        } catch (IllegalArgumentException | IndexOutOfBoundsException hiba) {
            throw new IOException(
                    "A mentési fájl tartalma hibás!",
                    hiba
            );
        }
    }

    private void tablaMentese(
            List<String> sorok,
            String tablaNev,
            Board tabla) {

        sorok.add(
                "TABLA;" + tablaNev + ";"
                        + tabla.sorokSzama() + ";"
                        + tabla.oszlopokSzama()
        );

        for (Vehicle jarmu : tabla.jarmuvek()) {
            sorok.add(
                    "JARMU;" + tablaNev + ";"
                            + kodol(jarmu.azonosito()) + ";"
                            + jarmu.szin().name() + ";"
                            + jarmu.hossz() + ";"
                            + jarmu.tajolas().name() + ";"
                            + jarmu.kezdoPozicio().sor() + ";"
                            + jarmu.kezdoPozicio().oszlop()
            );
        }
    }

    private Board tablaBetoltese(
            List<String> sorok,
            String tablaNev) {

        int sorokSzama = -1;
        int oszlopokSzama = -1;

        List<Vehicle> jarmuvek = new ArrayList<>();

        for (String sor : sorok) {
            String[] adatok = sor.split(";", -1);

            if (adatok.length == 4
                    && adatok[0].equals("TABLA")
                    && adatok[1].equals(tablaNev)) {

                sorokSzama = Integer.parseInt(adatok[2]);
                oszlopokSzama = Integer.parseInt(adatok[3]);
            }

            if (adatok.length == 8
                    && adatok[0].equals("JARMU")
                    && adatok[1].equals(tablaNev)) {

                Vehicle jarmu = new Vehicle(
                        dekodol(adatok[2]),
                        VehicleColor.valueOf(adatok[3]),
                        Integer.parseInt(adatok[4]),
                        VehicleOrientation.valueOf(adatok[5]),
                        new Position(
                                Integer.parseInt(adatok[6]),
                                Integer.parseInt(adatok[7])
                        )
                );

                jarmuvek.add(jarmu);
            }
        }

        if (sorokSzama <= 0 || oszlopokSzama <= 0) {
            throw new IllegalArgumentException(
                    "A mentésből hiányzik a tábla mérete!"
            );
        }

        return new Board(sorokSzama, oszlopokSzama, jarmuvek);
    }

    private String ertekLekerdezese(
            List<String> sorok,
            String kulcs) {

        for (String sor : sorok) {
            String[] adatok = sor.split(";", -1);

            if (adatok.length == 2 && adatok[0].equals(kulcs)) {
                return adatok[1];
            }
        }

        throw new IllegalArgumentException(
                "Hiányzó mentési adat: " + kulcs
        );
    }

    private String kodol(String szoveg) {
        return Base64.getEncoder().encodeToString(
                szoveg.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String dekodol(String kodoltSzoveg) {
        return new String(
                Base64.getDecoder().decode(kodoltSzoveg),
                StandardCharsets.UTF_8
        );
    }

    public record MentesAllapot(
            Board emberiTabla,
            Board gepiTabla,
            Player emberiJatekos,
            Player gepiJatekos,
            AIDifficulty nehezseg,
            int emberiLepesek,
            int gepiLepesek,
            boolean emberBefejezte,
            boolean gepBefejezte,
            boolean gepFeladta) {
    }
}
