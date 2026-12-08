
package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Player;

public class CompetitionGame {

    private Board emberiTabla;
    private Board gepiTabla;

    private final Player emberiJatekos;
    private final Player gepiJatekos;

    private int emberiLepesek;
    private int gepiLepesek;

    private boolean emberBefejezte;
    private boolean gepBefejezte;
    private boolean gepFeladta;

    private final AIPlayer gepiVezerlo;
    private final AIDifficulty nehezseg;

    public CompetitionGame(
            Board alapTabla,
            Player emberiJatekos,
            Player gepiJatekos) {

        this(
                alapTabla,
                emberiJatekos,
                gepiJatekos,
                AIDifficulty.KONNYU
        );
    }

    public CompetitionGame(
            Board alapTabla,
            Player emberiJatekos,
            Player gepiJatekos,
            AIDifficulty nehezseg) {

        if (alapTabla == null || emberiJatekos == null
                || gepiJatekos == null || nehezseg == null) {
            throw new IllegalArgumentException(
                    "A játék adatai nem lehetnek null értékűek!"
            );
        }

        if (emberiJatekos.gepiJatekos()
                || !gepiJatekos.gepiJatekos()) {
            throw new IllegalArgumentException(
                    "A játékosok típusa nem megfelelő!"
            );
        }

        this.emberiJatekos = emberiJatekos;
        this.gepiJatekos = gepiJatekos;
        this.nehezseg = nehezseg;

        this.emberiTabla = new Board(
                alapTabla.sorokSzama(),
                alapTabla.oszlopokSzama(),
                alapTabla.jarmuvek()
        );

        this.gepiTabla = new Board(
                alapTabla.sorokSzama(),
                alapTabla.oszlopokSzama(),
                alapTabla.jarmuvek()
        );

        this.emberiLepesek = 0;
        this.gepiLepesek = 0;

        this.emberBefejezte = false;
        this.gepBefejezte = false;
        this.gepFeladta = false;

        this.gepiVezerlo = new AIPlayer(nehezseg);
    }

    /**
     * Mentett játékállapot visszaállítása.
     */
    public CompetitionGame(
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

        if (emberiTabla == null || gepiTabla == null
                || emberiJatekos == null || gepiJatekos == null
                || nehezseg == null) {
            throw new IllegalArgumentException(
                    "A visszaállított játék adatai nem lehetnek null értékűek!"
            );
        }

        if (emberiJatekos.gepiJatekos()
                || !gepiJatekos.gepiJatekos()) {
            throw new IllegalArgumentException(
                    "A játékosok típusa nem megfelelő!"
            );
        }

        if (emberiLepesek < 0 || gepiLepesek < 0) {
            throw new IllegalArgumentException(
                    "A lépésszám nem lehet negatív!"
            );
        }

        this.emberiTabla = emberiTabla;
        this.gepiTabla = gepiTabla;
        this.emberiJatekos = emberiJatekos;
        this.gepiJatekos = gepiJatekos;
        this.nehezseg = nehezseg;

        this.emberiLepesek = emberiLepesek;
        this.gepiLepesek = gepiLepesek;

        this.emberBefejezte = emberBefejezte;
        this.gepBefejezte = gepBefejezte;
        this.gepFeladta = gepFeladta;

        this.gepiVezerlo = new AIPlayer(nehezseg);
    }

    public Board emberiTabla() {
        return emberiTabla;
    }

    public Board gepiTabla() {
        return gepiTabla;
    }

    public Player emberiJatekos() {
        return emberiJatekos;
    }

    public Player gepiJatekos() {
        return gepiJatekos;
    }

    public AIDifficulty nehezseg() {
        return nehezseg;
    }

    public int emberiLepesek() {
        return emberiLepesek;
    }

    public int gepiLepesek() {
        return gepiLepesek;
    }

    public boolean emberBefejezte() {
        return emberBefejezte;
    }

    public boolean gepBefejezte() {
        return gepBefejezte;
    }

    public boolean gepFeladta() {
        return gepFeladta;
    }

    public boolean emberiLepes(Move lepes) {

        if (emberBefejezte || lepes == null) {
            return false;
        }

        MoveValidator ellenorzo = new MoveValidator();

        if (!ellenorzo.ervenyes(emberiTabla, lepes)) {
            return false;
        }

        if (emberiTabla.celjarmuKijuthat(lepes)) {

            emberiTabla = emberiTabla.jarmuEltavolitasa(
                    lepes.azonosito()
            );

            emberiLepesek++;
            emberBefejezte = true;

            return true;
        }

        emberiTabla = emberiTabla.mozgat(lepes);
        emberiLepesek++;

        return true;
    }

    public boolean gepiLepes(Move lepes) {

        if (gepBefejezte || gepFeladta || lepes == null) {
            return false;
        }

        MoveValidator ellenorzo = new MoveValidator();

        if (!ellenorzo.ervenyes(gepiTabla, lepes)) {
            return false;
        }

        if (gepiTabla.celjarmuKijuthat(lepes)) {

            gepiTabla = gepiTabla.jarmuEltavolitasa(
                    lepes.azonosito()
            );

            gepiLepesek++;
            gepBefejezte = true;

            return true;
        }

        gepiTabla = gepiTabla.mozgat(lepes);
        gepiLepesek++;

        return true;
    }

    public boolean gepAutomatikusLepes() {

        if (gepBefejezte || gepFeladta) {
            return false;
        }

        Move lepes = gepiVezerlo.valasztLepest(gepiTabla);

        if (lepes == null) {
            gepFelad();
            return false;
        }

        boolean sikeres = gepiLepes(lepes);

        if (!sikeres) {
            gepFelad();
        }

        return sikeres;
    }

    public void gepFelad() {

        if (!gepBefejezte) {
            gepFeladta = true;
        }
    }

    public boolean jatekVege() {

        return emberBefejezte
                && (gepBefejezte || gepFeladta);
    }

    /**
     * Megvizsgálja, hogy a befejezett versenyt az emberi játékos nyerte-e.
     *
     * @return true, ha a verseny véget ért és az emberi játékos nyert
     */
    public boolean emberNyert() {

        if (!jatekVege()) {
            return false;
        }

        if (gepFeladta && !gepBefejezte) {
            return true;
        }

        return emberiLepesek < gepiLepesek;
    }

    public String eredmeny() {

        if (!jatekVege()) {
            return "A verseny még nem ért véget!";
        }

        if (gepFeladta && !gepBefejezte) {
            return gepiJatekos.nev()
                    + " feladta. "
                    + emberiJatekos.nev()
                    + " nyert!";
        }

        if (emberiLepesek < gepiLepesek) {
            return emberiJatekos.nev() + " nyert!";
        }

        if (gepiLepesek < emberiLepesek) {
            return gepiJatekos.nev() + " nyert!";
        }

        return "Döntetlen!";
    }
}
