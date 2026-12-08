package hu.nye.progtech.model;

public class Position {

    private final int sor;
    private final int oszlop;

    public Position(int sor, int oszlop) {
        if (sor < 0 || oszlop < 0) {
            throw new IllegalArgumentException("A kordínáták nem lehetnek negatívak!");
        }
        this.sor = sor;
        this.oszlop = oszlop;
    }

    public int sor() {
        return sor;
    }

    public int oszlop() {
        return oszlop;
    }

    @Override
    public boolean equals(Object objektum) {
        if (this == objektum) {
            return true;
        }
        if (objektum == null || getClass() != objektum.getClass()) {
            return false;
        }

    Position masikPozicio = (Position) objektum;

    return sor ==masikPozicio.sor
        && oszlop ==masikPozicio.oszlop;

    }
@Override
public int hashCode(){
        return java.util.Objects.hash(sor, oszlop);
        }
@Override
    public String toString() {
        return "pozicio{" +
                "sor=" + sor +
                ", oszlop=" + oszlop +
                '}';
        }
}