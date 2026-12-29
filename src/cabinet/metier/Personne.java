package cabinet.metier;

import java.io.Serializable;

public abstract class Personne implements Serializable {
    private String nom, prenom, telephone;

    protected Personne(String nom, String prenom, String telephone) {
        modifierIdentite(nom, prenom, telephone);
    }
    public final void modifierIdentite(String nom, String prenom, String telephone) {
        if (nom.isBlank() || prenom.isBlank()) throw new IllegalArgumentException("Nom et prénom obligatoires.");
        if (!telephone.matches("\\+?[0-9 ]{8,17}")) throw new IllegalArgumentException("Téléphone invalide.");
        this.nom = nom.trim();
        this.prenom = prenom.trim();
        this.telephone = telephone.trim();
    }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }
    @Override public String toString() { return nom + " " + prenom; }
}
