
package hu.nye.progtech.logic;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PlayerProfileManagerTest {

    private final PlayerProfileManager kezelo =
            new PlayerProfileManager();

    private final Path profilFajl =
            Path.of("data", "profil.txt");

    private final Path tutorialFajl =
            Path.of("data", "tutorial.txt");

    @AfterEach
    void takaritas() throws IOException {
        Files.deleteIfExists(profilFajl);
        Files.deleteIfExists(tutorialFajl);
    }

    @Test
    void nevBetolteseNemLetezoFajlEsetenNullErteketAd()
            throws IOException {
        Files.deleteIfExists(profilFajl);

        assertNull(kezelo.nevBetoltese());
    }

    @Test
    void nevBetolteseUresFajlEsetenNullErteketAd()
            throws IOException {
        Files.createDirectories(profilFajl.getParent());
        Files.writeString(profilFajl, "");

        assertNull(kezelo.nevBetoltese());
    }

    @Test
    void nevBetolteseSzokozoketTartalmazoFajlEsetenNullErteketAd()
            throws IOException {
        Files.createDirectories(profilFajl.getParent());
        Files.writeString(profilFajl, "   ");

        assertNull(kezelo.nevBetoltese());
    }

    @Test
    void nevMenteseEsBetolteseSikeres() {
        kezelo.nevMentese("  Teszt Jatekos  ");

        assertEquals("Teszt Jatekos", kezelo.nevBetoltese());
    }

    @Test
    void nevMenteseNullErtekEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> kezelo.nevMentese(null)
        );
    }

    @Test
    void nevMenteseUresNevEsetenHibatDob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> kezelo.nevMentese("   ")
        );
    }

    @Test
    void nevTorleseEltavolitjaAFajlt() {
        kezelo.nevMentese("Teszt Jatekos");

        kezelo.nevTorlese();

        assertFalse(Files.exists(profilFajl));
    }

    @Test
    void tutorialTeljesitveHamisHaNincsFajl() {
        assertFalse(kezelo.tutorialTeljesitve());
    }

    @Test
    void tutorialTeljesitesMenteseUtanIgaz() {
        kezelo.tutorialTeljesitesMentese();

        assertTrue(kezelo.tutorialTeljesitve());
    }
}
