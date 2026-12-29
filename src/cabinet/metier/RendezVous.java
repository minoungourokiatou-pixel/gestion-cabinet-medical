package cabinet.metier;

import java.io.Serializable;
import java.time.LocalDateTime;

public class RendezVous implements Serializable {
    private final Patient patient;
    private final Medecin medecin;
    LocalDateTime date;
    Statut statut = Statut.PLANIFIE;
    Consultation consultation;

    RendezVous(Patient p, Medecin m, LocalDateTime d) { patient = p; medecin = m; date = d; }
    public Patient getPatient() { return patient; }
    public Medecin getMedecin() { return medecin; }
    public LocalDateTime getDate() { return date; }
    public Statut getStatut() { return statut; }
    public Consultation getConsultation() { return consultation; }
}
