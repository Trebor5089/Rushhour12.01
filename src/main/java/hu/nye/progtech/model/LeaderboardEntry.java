
package hu.nye.progtech.model;

public record LeaderboardEntry(String nev, int gyozelmek) {

    public LeaderboardEntry {
        if (nev == null || nev.isBlank()) {
            throw new IllegalArgumentException(
                    "A játékos neve nem lehet üres!"
            );
        }

        if (gyozelmek < 0) {
            throw new IllegalArgumentException(
                    "A győzelmek száma nem lehet negatív!"
            );
        }
    }
}
