package cabinet.metier;

import java.io.Serializable;
import java.time.*;
import java.util.*;

/** Racine des données et règles de gestion. */
public class Cabinet implements Serializable {
    public final List<Patient> patients = new ArrayList<>();
    public final List<Medecin> medecins = new ArrayList<>();
    public final List<RendezVous> rendezVous = new ArrayList<>();
    public final List<Compte> comptes = new ArrayList<>();

    public void ajouterMedecin(Medecin m, String login, String mdp) {
        if (comptes.stream().anyMatch(c -> c.getLogin().equals(login.trim())))
            throw new IllegalArgumentException("Identifiant déjà utilisé.");
        comptes.add(new Compte(login, mdp, m));
        medecins.add(m);
    }
    public void supprimer(Patient p) {
        if (rendezVous.stream().anyMatch(r -> r.getPatient() == p))
            throw new IllegalArgumentException("Suppression impossible : ce patient a des rendez-vous.");
        patients.remove(p);
    }
    public void supprimer(Medecin m) {
        if (rendezVous.stream().anyMatch(r -> r.getMedecin() == m))
            throw new IllegalArgumentException("Suppression impossible : ce médecin a des rendez-vous.");
        medecins.remove(m);
        comptes.removeIf(c -> c.getMedecin() == m);
    }
    public Compte connecter(String login, String mdp) {
        return comptes.stream().filter(c -> c.verifier(login, mdp)).findFirst().orElse(null);
    }
    public void prendre(Patient p, Medecin m, LocalDateTime d) {
        verifierCreneau(m, d, null);
        rendezVous.add(new RendezVous(p, m, d));
    }
    public void deplacer(RendezVous r, LocalDateTime d) {
        exigerPlanifie(r);
        verifierCreneau(r.getMedecin(), d, r);
        r.date = d;
    }
    public void annuler(RendezVous r) { exigerPlanifie(r); r.statut = Statut.ANNULE; }
    public void honorer(RendezVous r) {
        exigerPlanifie(r);
        if (r.date.toLocalDate().isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Ce rendez-vous n'est pas encore arrivé.");
        r.statut = Statut.HONORE;
    }
    public void signalerNonHonore(RendezVous r) {
        exigerPlanifie(r);
        if (r.date.isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("L'heure du rendez-vous n'est pas passée.");
        r.statut = Statut.NON_HONORE;
    }
    public void consulter(RendezVous r, String motif, String diagnostic) {
        if (r.statut != Statut.HONORE) throw new IllegalArgumentException("Le rendez-vous doit être honoré.");
        if (r.consultation != null) throw new IllegalArgumentException("Consultation déjà enregistrée.");
        r.consultation = new Consultation(r, motif, diagnostic);
        r.getPatient().getDossier().ajouter(r.consultation);
    }
    private void exigerPlanifie(RendezVous r) {
        if (r.statut != Statut.PLANIFIE) throw new IllegalArgumentException("Action réservée à un rendez-vous planifié.");
    }
    private void verifierCreneau(Medecin m, LocalDateTime d, RendezVous ignore) {
        if (d.isBefore(LocalDateTime.now().minusMinutes(30))) throw new IllegalArgumentException("Date passée.");
        if (d.getMinute() % 30 != 0) throw new IllegalArgumentException("Créneaux de 30 min : hh:00 ou hh:30.");
        for (RendezVous r : rendezVous)
            if (r != ignore && r.getMedecin() == m && r.statut != Statut.ANNULE && r.date.equals(d))
                throw new IllegalArgumentException("Ce médecin a déjà un rendez-vous sur ce créneau.");
    }
}
