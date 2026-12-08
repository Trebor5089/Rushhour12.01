
package hu.nye.progtech.logic;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class PlayerProfileManager {

    private static final Path PROFIL_FAJL =
            Path.of("data", "profil.txt");

    private static final Path TUTORIAL_FAJL =
            Path.of("data", "tutorial.txt");

    public String nevBetoltese() {
        if (!Files.exists(PROFIL_FAJL)) {
            return null;
        }

        try {
            String nev = Files.readString(
                    PROFIL_FAJL,
                    StandardCharsets.UTF_8
            ).trim();

            return nev.isBlank() ? null : nev;

        } catch (IOException hiba) {
            throw new IllegalStateException(
                    "Nem sikerült betölteni a játékos nevét!",
                    hiba
            );
        }
    }

    public void nevMentese(String nev) {
        if (nev == null || nev.isBlank()) {
            throw new IllegalArgumentException(
                    "A játékos neve nem lehet üres!"
            );
        }

        try {
            Files.createDirectories(PROFIL_FAJL.getParent());

            Files.writeString(
                    PROFIL_FAJL,
                    nev.trim(),
                    StandardCharsets.UTF_8
            );

        } catch (IOException hiba) {
            throw new IllegalStateException(
                    "Nem sikerült elmenteni a játékos nevét!",
                    hiba
            );
        }
    }

    public void nevTorlese() {
        try {
            Files.deleteIfExists(PROFIL_FAJL);
        } catch (IOException hiba) {
            throw new IllegalStateException(
                    "Nem sikerült törölni a játékos nevét!",
                    hiba
            );
        }
    }

    public boolean tutorialTeljesitve() {
        return Files.exists(TUTORIAL_FAJL);
    }

    public void tutorialTeljesitesMentese() {
        try {
            Files.createDirectories(TUTORIAL_FAJL.getParent());

            Files.writeString(
                    TUTORIAL_FAJL,
                    "teljesitve",
                    StandardCharsets.UTF_8
            );

        } catch (IOException hiba) {
            throw new IllegalStateException(
                    "Nem sikerült elmenteni a tutorial állapotát!",
                    hiba
            );
        }
    }
}
