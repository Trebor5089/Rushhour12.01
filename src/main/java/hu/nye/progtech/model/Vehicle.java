package hu.nye.progtech.model;

import java.util.Objects;

public final class Vehicle {

    private final String azonosito;
    private final VehicleColor szin;
    private final int hossz;
    private final VehicleOrientation tajolas;
    private final Position kezdoPozicio;

    public Vehicle(
            String azonosito,
            VehicleColor szin,
            int hossz,
            VehicleOrientation tajolas,
            Position kezdoPozicio
    ) {
        if (azonosito == null || azonosito.isBlank()) {
            throw new IllegalArgumentException(
                    "A jármű azonosítója nem lehet üres!"
            );
        }

        if (hossz != 2 && hossz != 3) {
            throw new IllegalArgumentException(
                    "A jármű hossza csak 2 vagy 3 lehet!"
            );
        }

        if (szin == null) {
            throw new IllegalArgumentException(
                    "A jármű színe nem lehet null!"
            );
        }

        if (tajolas == null) {
            throw new IllegalArgumentException(
                    "A jármű tájolása nem lehet null!"
            );
        }

        if (kezdoPozicio == null) {
            throw new IllegalArgumentException(
                    "A jármű kezdőpozíciója nem lehet null!"
            );
        }

        this.azonosito = azonosito;
        this.szin = szin;
        this.hossz = hossz;
        this.tajolas = tajolas;
        this.kezdoPozicio = kezdoPozicio;
    }

    public String azonosito() {
        return azonosito;
    }

    public VehicleColor szin() {
        return szin;
    }

    public int hossz() {
        return hossz;
    }

    public VehicleOrientation tajolas() {
        return tajolas;
    }

    public Position kezdoPozicio() {
        return kezdoPozicio;
    }

    @Override
    public boolean equals(Object objektum) {
        if (this == objektum) {
            return true;
        }

        if (objektum == null || getClass() != objektum.getClass()) {
            return false;
        }

        Vehicle masikJarmu = (Vehicle) objektum;

        return hossz == masikJarmu.hossz
                && azonosito.equals(masikJarmu.azonosito)
                && szin == masikJarmu.szin
                && tajolas == masikJarmu.tajolas
                && kezdoPozicio.equals(masikJarmu.kezdoPozicio);
    }

    @Override
    public int hashCode() {
        return Objects.hash(azonosito, szin, hossz, tajolas, kezdoPozicio);
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "azonosito='" + azonosito + '\'' +
                ", szin=" + szin +
                ", hossz=" + hossz +
                ", tajolas=" + tajolas +
                ", kezdoPozicio=" + kezdoPozicio +
                '}';
    }
}