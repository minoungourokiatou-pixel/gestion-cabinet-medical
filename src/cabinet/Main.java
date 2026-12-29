package cabinet;

import cabinet.donnees.Depot;
import cabinet.metier.*;
import cabinet.ui.Fenetre;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::demarrer);
    }
    private static void demarrer() {
        Depot depot = new Depot();
        Cabinet cabinet;
        try {
            cabinet = depot.charger();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Lecture des données impossible : " + e.getMessage());
            return;
        }
        JTextField login = new JTextField();
        JPasswordField mdp = new JPasswordField();
        Object[] champs = {"Identifiant", login, "Mot de passe", mdp};
        while (JOptionPane.showConfirmDialog(null, champs, "Connexion", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            Compte c = cabinet.connecter(login.getText().trim(), new String(mdp.getPassword()));
            if (c != null) {
                Fenetre fenetre = new Fenetre(cabinet, depot, c);
                fenetre.ajouterDeconnexion(Main::demarrer);
                fenetre.setVisible(true);
                return;
            }
            JOptionPane.showMessageDialog(null, "Identifiant ou mot de passe incorrect.");
        }
    }
}
