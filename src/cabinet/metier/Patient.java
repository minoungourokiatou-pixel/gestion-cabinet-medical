package cabinet.metier;

import java.time.LocalDate;

public class Patient extends Personne {
    private LocalDate naissance;
    private final DossierMedical dossier = new DossierMedical();

    public Patient(String nom, String prenom, String tel, LocalDate naissance) {
        super(nom, prenom, tel);
        setNaissance(naissance);
    }
    public void setNaissance(LocalDate d) {
        if (d.isAfter(LocalDate.now())) throw new IllegalArgumentException("Date de naissance dans le futur.");
        naissance = d;
    }
    public LocalDate getNaissance() { return naissance; }
    public DossierMedical getDossier() { return dossier; }
}
