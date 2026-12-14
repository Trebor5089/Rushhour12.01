package hu.nye.progtech.model;

public final class Player {

    private final String nev;
    private final boolean gepiJatekos;

    public Player(String nev, boolean gepiJatekos) {

        if (nev == null || nev.isBlank()) {
            throw new IllegalArgumentException(
                    "A játékos neve nem lehet üres!"
            );
        }

        this.nev = nev;
        this.gepiJatekos = gepiJatekos;
    }

    public String nev() {
        return nev;
    }

    public boolean gepiJatekos() {
        return gepiJatekos;
    }

    @Override
    public boolean equals(Object objektum) {

        if (this == objektum) {
            return true;
        }

        if (objektum == null || getClass() != objektum.getClass()) {
            return false;
        }

        Player masikJatekos = (Player) objektum;

        return gepiJatekos == masikJatekos.gepiJatekos
                && nev.equals(masikJatekos.nev);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(nev, gepiJatekos);
    }

    @Override
    public String toString() {
        return "Player{" +
                "nev='" + nev + '\'' +
                ", gepiJatekos=" + gepiJatekos +
                '}';
    }
}