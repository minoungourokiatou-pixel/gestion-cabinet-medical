package cabinet.metier;

public enum Specialite {
    GENERALE(5000), PEDIATRIE(10000), CARDIOLOGIE(10000), GYNECOLOGIE(10000), DERMATOLOGIE(10000);

    private final int tarif;
    Specialite(int tarif) { this.tarif = tarif; }
    public int getTarif() { return tarif; }
}
