package hu.nye.progtech.model;

public final class Move {

    private final String azonosito;
    private final int eltoltas;

    public Move(String azonosito, int eltoltas) {

        if (azonosito == null || azonosito.isBlank()) {
            throw new IllegalArgumentException(
                    "A jármű azonosítója nem lehet üres!"
            );
        }

        if (eltoltas == 0) {
            throw new IllegalArgumentException(
                    "Az eltolás nem lehet nulla!"
            );
        }

        if (eltoltas == Integer.MIN_VALUE) {
            throw new IllegalArgumentException(
                    "Az eltolás túl nagy!"
            );
        }

        this.azonosito = azonosito;
        this.eltoltas = eltoltas;
    }

    public String azonosito() {
        return azonosito;
    }

    public int eltoltas() {
        return eltoltas;
    }

    @Override
    public boolean equals(Object objektum) {

        if (this == objektum) {
            return true;
        }

        if (objektum == null || getClass() != objektum.getClass()) {
            return false;
        }

        Move masik = (Move) objektum;

        return eltoltas == masik.eltoltas
                && azonosito.equals(masik.azonosito);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(azonosito, eltoltas);
    }

    @Override
    public String toString() {
        return "Move{" +
                "azonosito='" + azonosito + '\'' +
                ", eltoltas=" + eltoltas +
                '}';
    }
}