
package hu.nye.progtech.logic;

import hu.nye.progtech.model.LeaderboardEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardRepositoryTest {

    @TempDir
    Path ideiglenesMappa;

    private LeaderboardRepository tarolo;

    @BeforeEach
    void beallitas() {
        tarolo = new LeaderboardRepository(
                ideiglenesMappa.resolve("teszt.db")
        );
    }

    @Test
    void letrehozzaAKezdoRanglistat() {

        List<LeaderboardEntry> ranglista =
                tarolo.ranglistaLekerdezese(100);

        assertEquals(8, ranglista.size());
        assertEquals(
                "A Dugóhúzó Mestere",
                ranglista.get(0).nev()
        );
        assertEquals(999999, ranglista.get(0).gyozelmek());
    }

    @Test
    void ujrainditaskorNemDuplazzaMegAKezdoJatekosokat() {

        new LeaderboardRepository(
                ideiglenesMappa.resolve("teszt.db")
        );

        List<LeaderboardEntry> ranglista =
                tarolo.ranglistaLekerdezese(100);

        assertEquals(8, ranglista.size());
    }

    @Test
    void ujJatekosGyozelmetElmenti() {

        tarolo.gyozelemRogzitese("Teszt Játékos");

        List<LeaderboardEntry> ranglista =
                tarolo.ranglistaLekerdezese(100);

        assertTrue(
                ranglista.stream().anyMatch(
                        jatekos ->
                                jatekos.nev().equals("Teszt Játékos")
                                        && jatekos.gyozelmek() == 1
                )
        );
    }

    @Test
    void meglevoJatekosGyozelmeitNoveli() {

        tarolo.gyozelemRogzitese("Teszt Játékos");
        tarolo.gyozelemRogzitese("Teszt Játékos");

        List<LeaderboardEntry> ranglista =
                tarolo.ranglistaLekerdezese(100);

        LeaderboardEntry jatekos = ranglista.stream()
                .filter(
                        elem -> elem.nev().equals("Teszt Játékos")
                )
                .findFirst()
                .orElseThrow();

        assertEquals(2, jatekos.gyozelmek());
    }

    @Test
    void ranglistatGyozelmekSzerintCsokkenoenRendezi() {

        tarolo.gyozelemRogzitese("Első Játékos");
        tarolo.gyozelemRogzitese("Második Játékos");

        List<LeaderboardEntry> ranglista =
                tarolo.ranglistaLekerdezese(100);

        assertTrue(
                ranglista.get(0).gyozelmek()
                        >= ranglista.get(1).gyozelmek()
        );
    }

    @Test
    void ranglistaMeretetKorlatozza() {

        List<LeaderboardEntry> ranglista =
                tarolo.ranglistaLekerdezese(3);

        assertEquals(3, ranglista.size());
    }

    @Test
    void nullAdatbazisUtvonalHibatDob() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardRepository(null)
        );
    }

    @Test
    void uresJatekosNevvelNemRogzitGyozelmet() {

        assertThrows(
                IllegalArgumentException.class,
                () -> tarolo.gyozelemRogzitese("")
        );
    }

    @Test
    void nullJatekosNevvelNemRogzitGyozelmet() {

        assertThrows(
                IllegalArgumentException.class,
                () -> tarolo.gyozelemRogzitese(null)
        );
    }

    @Test
    void nullaRanglistaMeretHibatDob() {

        assertThrows(
                IllegalArgumentException.class,
                () -> tarolo.ranglistaLekerdezese(0)
        );
    }
}
