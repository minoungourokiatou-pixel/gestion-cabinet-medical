package cabinet.metier;

import java.io.Serializable;

public class Consultation implements Serializable {
    private final RendezVous rdv;
    private final String motif;
    private String diagnostic;
    private final int montant;

    Consultation(RendezVous rdv, String motif, String diagnostic) {
        if (motif.isBlank()) throw new IllegalArgumentException("Motif obligatoire.");
        this.rdv = rdv;
        this.motif = motif.trim();
        this.montant = rdv.getMedecin().getSpecialite().getTarif();
        corriger(diagnostic);
    }
    public final void corriger(String d) {
        if (d.isBlank()) throw new IllegalArgumentException("Diagnostic obligatoire.");
        diagnostic = d.trim();
    }
    public RendezVous getRendezVous() { return rdv; }
    public String getMotif() { return motif; }
    public String getDiagnostic() { return diagnostic; }
    public int getMontant() { return montant; }
}
