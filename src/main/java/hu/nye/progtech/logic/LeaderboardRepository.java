package hu.nye.progtech.logic;

import hu.nye.progtech.model.LeaderboardEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LeaderboardRepository {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(LeaderboardRepository.class);

    private static final String ALAP_ADATBAZIS =
            "data/rushhour.db";

    private final Path adatbazisUtvonal;

    public LeaderboardRepository() {
        this(Path.of(ALAP_ADATBAZIS));
    }

    public LeaderboardRepository(Path adatbazisUtvonal) {

        if (adatbazisUtvonal == null) {
            throw new IllegalArgumentException(
                    "Az adatbázis útvonala nem lehet null!"
            );
        }

        this.adatbazisUtvonal = adatbazisUtvonal.toAbsolutePath();

        adatbazisLetrehozasa();
    }

    private Connection kapcsolatMegnyitasa() throws SQLException {

        return DriverManager.getConnection(
                "jdbc:sqlite:" + adatbazisUtvonal
        );
    }

    private void adatbazisLetrehozasa() {

        try {
            Path szuloMappa = adatbazisUtvonal.getParent();

            if (szuloMappa != null) {
                Files.createDirectories(szuloMappa);
            }

            try (Connection kapcsolat = kapcsolatMegnyitasa();
                 Statement utasitas = kapcsolat.createStatement()) {

                utasitas.executeUpdate(
                        """
                        CREATE TABLE IF NOT EXISTS jatekosok (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            nev TEXT NOT NULL UNIQUE COLLATE NOCASE,
                            gyozelmek INTEGER NOT NULL DEFAULT 0
                                CHECK (gyozelmek >= 0)
                        )
                        """
                );
            }

            kezdoJatekosokFeltoltese();
            LOGGER.info("Ranglista adatbázis inicializálva: {}", adatbazisUtvonal);

        } catch (Exception hiba) {
            LOGGER.error("Nem sikerült létrehozni az adatbázist!", hiba);
            throw new IllegalStateException(
                    "Nem sikerült létrehozni az adatbázist!",
                    hiba
            );
        }
    }

    private void kezdoJatekosokFeltoltese() {

        String sql = """
                INSERT OR IGNORE INTO jatekosok (nev, gyozelmek)
                VALUES (?, ?)
                """;

        String[][] jatekosok = {
                {"A Dugóhúzó Mestere", "999999"},
                {"Villámkezű Béla", "850000"},
                {"Parkolóhely Pista", "750000"},
                {"A Tolatás Királya", "620000"},
                {"Kormánytekerő Károly", "500000"},
                {"Autómentő Aladár", "420000"},
                {"Sebességváltó Sanyi", "300000"},
                {"Piros Autó Rettegése", "250000"}
        };

        try (Connection kapcsolat = kapcsolatMegnyitasa();
             PreparedStatement utasitas =
                     kapcsolat.prepareStatement(sql)) {

            for (String[] jatekos : jatekosok) {
                utasitas.setString(1, jatekos[0]);
                utasitas.setInt(2, Integer.parseInt(jatekos[1]));
                utasitas.addBatch();
            }

            utasitas.executeBatch();

        } catch (SQLException hiba) {
            LOGGER.error("Nem sikerült feltölteni a kezdő ranglistát!", hiba);
            throw new IllegalStateException(
                    "Nem sikerült feltölteni a kezdő ranglistát!",
                    hiba
            );
        }
    }

    public void gyozelemRogzitese(String jatekosNev) {

        if (jatekosNev == null || jatekosNev.isBlank()) {
            throw new IllegalArgumentException(
                    "A játékos neve nem lehet üres!"
            );
        }

        String sql = """
                INSERT INTO jatekosok (nev, gyozelmek)
                VALUES (?, 1)
                ON CONFLICT(nev)
                DO UPDATE SET gyozelmek = gyozelmek + 1
                """;

        try (Connection kapcsolat = kapcsolatMegnyitasa();
             PreparedStatement utasitas =
                     kapcsolat.prepareStatement(sql)) {

            utasitas.setString(1, jatekosNev.trim());
            utasitas.executeUpdate();
            LOGGER.info("Győzelem rögzítve: {}", jatekosNev.trim());

        } catch (SQLException hiba) {
            LOGGER.error("Nem sikerült elmenteni a győzelmet!", hiba);
            throw new IllegalStateException(
                    "Nem sikerült elmenteni a győzelmet!",
                    hiba
            );
        }
    }

    public List<LeaderboardEntry> ranglistaLekerdezese(int maximum) {

        if (maximum <= 0) {
            throw new IllegalArgumentException(
                    "A ranglista mérete csak pozitív szám lehet!"
            );
        }

        String sql = """
                SELECT nev, gyozelmek
                FROM jatekosok
                ORDER BY gyozelmek DESC, nev ASC
                LIMIT ?
                """;

        List<LeaderboardEntry> ranglista = new ArrayList<>();

        try (Connection kapcsolat = kapcsolatMegnyitasa();
             PreparedStatement utasitas =
                     kapcsolat.prepareStatement(sql)) {

            utasitas.setInt(1, maximum);

            try (ResultSet eredmeny = utasitas.executeQuery()) {

                while (eredmeny.next()) {
                    ranglista.add(
                            new LeaderboardEntry(
                                    eredmeny.getString("nev"),
                                    eredmeny.getInt("gyozelmek")
                            )
                    );
                }
            }

        } catch (SQLException hiba) {
            LOGGER.error("Nem sikerült lekérdezni a ranglistát!", hiba);
            throw new IllegalStateException(
                    "Nem sikerült lekérdezni a ranglistát!",
                    hiba
            );
        }

        return List.copyOf(ranglista);
    }
}