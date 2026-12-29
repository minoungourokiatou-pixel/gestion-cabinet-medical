package cabinet.metier;

public class Medecin extends Personne {
    private Specialite specialite;

    public Medecin(String nom, String prenom, String tel, Specialite s) {
        super(nom, prenom, tel);
        specialite = s;
    }
    public Specialite getSpecialite() { return specialite; }
    public void setSpecialite(Specialite s) { specialite = s; }
}
