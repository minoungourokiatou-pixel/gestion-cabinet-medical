package cabinet.ui;

import cabinet.donnees.Depot;
import cabinet.metier.*;
import java.io.IOException;
import java.time.*;
import java.util.*;
import java.util.stream.*;
import javax.swing.*;

public class Fenetre extends JFrame {
    private final Cabinet cabinet;
    private final Depot depot;
    private final Medecin moi; // null si secrétaire
    private final List<PanneauListe<?>> listes = new ArrayList<>();
    private final JTabbedPane onglets = new JTabbedPane();
    private LocalDate filtreJour;
    private Medecin filtreMedecin;

    public Fenetre(Cabinet cabinet, Depot depot, Compte compte) {
        super("Cabinet médical - " + compte.getLogin());
        this.cabinet = cabinet;
        this.depot = depot;
        this.moi = compte.getMedecin();
        patients();
        if (moi == null) medecins();
        rendezVous();
        if (moi != null) consultations();
        else statistiques();
        onglets.addChangeListener(e -> rafraichir());
        add(onglets);
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
    public void ajouterDeconnexion(Runnable retourConnexion) {
        JButton bouton = new JButton("Se déconnecter");
        bouton.addActionListener(e -> {
            dispose();
            retourConnexion.run();
        });
        JMenuBar barre = new JMenuBar();
        barre.add(bouton);
        setJMenuBar(barre);
    }
    private <T> PanneauListe<T> onglet(String titre, PanneauListe<T> p) {
        listes.add(p);
        onglets.addTab(titre, p);
        return p;
    }
    private void rafraichir() { listes.forEach(PanneauListe::rafraichir); }

    private void sauver() {
        try {
            depot.sauver(cabinet);
        } catch (IOException e) {
            Outils.erreur(this, "Sauvegarde impossible : " + e.getMessage());
        }
        rafraichir();
    }
    private void saisir(String titre, Runnable action, Object... champs) {
        if (Outils.formulaire(this, titre, action, champs)) sauver();
    }
    private void executer(Runnable action) {
        try {
            action.run();
            sauver();
        } catch (IllegalArgumentException e) {
            Outils.erreur(this, e.getMessage());
        }
    }

    private void patients() {
        PanneauListe<Patient> p = onglet("Patients", new PanneauListe<>(
            () -> cabinet.patients.stream()
                .filter(x -> moi == null || cabinet.rendezVous.stream()
                    .anyMatch(r -> r.getPatient() == x && r.getMedecin() == moi))
                .collect(Collectors.toList()),
            x -> new Object[]{x.getNom(), x.getPrenom(), x.getNaissance().format(Outils.JOUR), x.getTelephone()},
            "Nom", "Prénom", "Naissance", "Téléphone"));
        if (moi == null) {
            p.bouton("Ajouter", () -> formPatient(null));
            p.boutonSelection("Modifier", this::formPatient);
            p.boutonSelection("Supprimer", x -> { if (confirmer(x)) executer(() -> cabinet.supprimer(x)); });
        } else {
            p.boutonSelection("Dossier médical", this::dossier);
        }
    }
    private void formPatient(Patient x) {
        JTextField nom = new JTextField(x == null ? "" : x.getNom());
        JTextField prenom = new JTextField(x == null ? "" : x.getPrenom());
        JTextField tel = new JTextField(x == null ? "" : x.getTelephone());
        JTextField ne = new JTextField(x == null ? "" : x.getNaissance().format(Outils.JOUR));
        JTextField ant = new JTextField(x == null ? "" : x.getDossier().getAntecedents());
        saisir("Patient", () -> {
            LocalDate d = Outils.jour(ne.getText());
            if (d.isAfter(LocalDate.now())) throw new IllegalArgumentException("Date de naissance dans le futur.");
            Patient cible = x;
            if (cible == null) {
                cible = new Patient(nom.getText(), prenom.getText(), tel.getText(), d);
                cabinet.patients.add(cible);
            } else {
                cible.modifierIdentite(nom.getText(), prenom.getText(), tel.getText());
                cible.setNaissance(d);
            }
            cible.getDossier().setAntecedents(ant.getText());
        }, "Nom", nom, "Prénom", prenom, "Téléphone", tel, "Né(e) le (jj/mm/aaaa)", ne, "Antécédents", ant);
    }
    private void dossier(Patient x) {
        StringBuilder s = new StringBuilder("Antécédents : " + x.getDossier().getAntecedents() + "\n\n");
        for (Consultation c : x.getDossier().getConsultations())
            s.append(c.getRendezVous().getDate().format(Outils.HEURE)).append(" - ")
             .append(c.getMotif()).append(" : ").append(c.getDiagnostic()).append('\n');
        JTextArea zone = new JTextArea(s.toString(), 15, 50);
        zone.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(zone), "Dossier de " + x, JOptionPane.PLAIN_MESSAGE);
    }

    private void medecins() {
        PanneauListe<Medecin> p = onglet("Médecins", new PanneauListe<>(
            () -> cabinet.medecins,
            m -> new Object[]{m.getNom(), m.getPrenom(), m.getTelephone(), m.getSpecialite(), m.getSpecialite().getTarif()},
            "Nom", "Prénom", "Téléphone", "Spécialité", "Tarif (FCFA)"));
        p.bouton("Ajouter", () -> {
            JTextField nom = new JTextField(), prenom = new JTextField(), tel = new JTextField(), login = new JTextField();
            JPasswordField mdp = new JPasswordField();
            JComboBox<Specialite> spec = new JComboBox<>(Specialite.values());
            saisir("Médecin", () -> cabinet.ajouterMedecin(new Medecin(nom.getText(), prenom.getText(), tel.getText(),
                    (Specialite) spec.getSelectedItem()), login.getText(), new String(mdp.getPassword())),
                "Nom", nom, "Prénom", prenom, "Téléphone", tel, "Spécialité", spec, "Identifiant", login, "Mot de passe", mdp);
        });
        p.boutonSelection("Supprimer", m -> { if (confirmer(m)) executer(() -> cabinet.supprimer(m)); });
        p.boutonSelection("Modifier", m -> {
            JTextField nom = new JTextField(m.getNom()), prenom = new JTextField(m.getPrenom()), tel = new JTextField(m.getTelephone());
            JComboBox<Specialite> spec = new JComboBox<>(Specialite.values());
            spec.setSelectedItem(m.getSpecialite());
            saisir("Médecin", () -> {
                m.modifierIdentite(nom.getText(), prenom.getText(), tel.getText());
                m.setSpecialite((Specialite) spec.getSelectedItem());
            }, "Nom", nom, "Prénom", prenom, "Téléphone", tel, "Spécialité", spec);
        });
    }

    private boolean confirmer(Object x) {
        return JOptionPane.showConfirmDialog(this, "Supprimer " + x + " ?", "Confirmation",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void rendezVous() {
        PanneauListe<RendezVous> p = onglet("Rendez-vous", new PanneauListe<>(
            () -> cabinet.rendezVous.stream()
                .filter(r -> moi == null || r.getMedecin() == moi)
                .filter(r -> filtreMedecin == null || r.getMedecin() == filtreMedecin)
                .filter(r -> filtreJour == null || r.getDate().toLocalDate().equals(filtreJour))
                .sorted(Comparator.comparing(RendezVous::getDate))
                .collect(Collectors.toList()),
            r -> new Object[]{r.getDate().format(Outils.HEURE), r.getPatient(), r.getMedecin(), r.getStatut()},
            "Date", "Patient", "Médecin", "Statut"));
        p.bouton("Planning du jour...", () -> {
            JComboBox<Medecin> med = new JComboBox<>((moi == null ? cabinet.medecins : List.of(moi)).toArray(new Medecin[0]));
            JTextField j = new JTextField(LocalDate.now().format(Outils.JOUR));
            if (Outils.formulaire(this, "Planning", () -> {
                filtreJour = Outils.jour(j.getText());
                filtreMedecin = (Medecin) med.getSelectedItem();
            }, "Médecin", med, "Jour", j)) rafraichir();
        });
        p.bouton("Tout afficher", () -> { filtreJour = null; filtreMedecin = null; rafraichir(); });
        if (moi != null) return;
        p.bouton("Prendre", () -> {
            if (cabinet.patients.isEmpty()) { Outils.erreur(this, "Ajoutez d'abord un patient."); return; }
            JComboBox<Patient> pat = new JComboBox<>(cabinet.patients.toArray(new Patient[0]));
            JComboBox<Medecin> med = new JComboBox<>(cabinet.medecins.toArray(new Medecin[0]));
            JTextField d = new JTextField(LocalDate.now().plusDays(1).format(Outils.JOUR) + " 08:00");
            saisir("Rendez-vous", () -> cabinet.prendre((Patient) pat.getSelectedItem(),
                    (Medecin) med.getSelectedItem(), Outils.heure(d.getText())),
                "Patient", pat, "Médecin", med, "Date et heure", d);
        });
        p.boutonSelection("Modifier", r -> {
            JTextField d = new JTextField(r.getDate().format(Outils.HEURE));
            saisir("Déplacer", () -> cabinet.deplacer(r, Outils.heure(d.getText())), "Date et heure", d);
        });
        p.boutonSelection("Annuler", r -> executer(() -> cabinet.annuler(r)));
        p.boutonSelection("Honoré", r -> executer(() -> cabinet.honorer(r)));
        p.boutonSelection("Non honoré", r -> executer(() -> cabinet.signalerNonHonore(r)));
        p.bouton("Non honorés du jour", () -> {
            String s = cabinet.rendezVous.stream()
                .filter(r -> r.getDate().toLocalDate().equals(LocalDate.now()))
                .filter(r -> r.getStatut() == Statut.NON_HONORE
                    || r.getStatut() == Statut.PLANIFIE && r.getDate().isBefore(LocalDateTime.now()))
                .map(r -> r.getDate().format(Outils.HEURE) + " - " + r.getPatient() + " (" + r.getMedecin() + ")")
                .collect(Collectors.joining("\n"));
            JOptionPane.showMessageDialog(this, s.isEmpty() ? "Aucun." : s);
        });
    }

    private void consultations() {
        PanneauListe<RendezVous> p = onglet("Consultations", new PanneauListe<>(
            () -> cabinet.rendezVous.stream()
                .filter(r -> r.getMedecin() == moi && r.getStatut() == Statut.HONORE)
                .collect(Collectors.toList()),
            r -> {
                Consultation c = r.getConsultation();
                return new Object[]{r.getDate().format(Outils.HEURE), r.getPatient(),
                    c == null ? "à saisir" : c.getMotif(), c == null ? "" : c.getDiagnostic(), c == null ? "" : c.getMontant()};
            },
            "Date", "Patient", "Motif", "Diagnostic", "Montant"));
        p.boutonSelection("Enregistrer", r -> {
            JTextField motif = new JTextField(), diag = new JTextField();
            saisir("Consultation", () -> cabinet.consulter(r, motif.getText(), diag.getText()), "Motif", motif, "Diagnostic", diag);
        });
        p.boutonSelection("Corriger le diagnostic", r -> {
            Consultation c = r.getConsultation();
            if (c == null) { Outils.erreur(this, "Aucune consultation enregistrée."); return; }
            JTextField diag = new JTextField(c.getDiagnostic());
            saisir("Correction", () -> c.corriger(diag.getText()), "Diagnostic", diag);
        });
    }

    private void statistiques() {
        onglet("Statistiques", new PanneauListe<String[]>(() -> {
            List<Consultation> toutes = cabinet.rendezVous.stream()
                .map(RendezVous::getConsultation).filter(Objects::nonNull).collect(Collectors.toList());
            List<String[]> l = new ArrayList<>();
            for (Medecin m : cabinet.medecins)
                l.add(new String[]{"Consultations de " + m,
                    String.valueOf(toutes.stream().filter(c -> c.getRendezVous().getMedecin() == m).count())});
            toutes.stream().collect(Collectors.groupingBy(c -> YearMonth.from(c.getRendezVous().getDate()),
                    TreeMap::new, Collectors.summingInt(Consultation::getMontant)))
                .forEach((mois, total) -> l.add(new String[]{"Recettes " + mois, total + " FCFA"}));
            return l;
        }, s -> s, "Indicateur", "Valeur"));
    }
}
