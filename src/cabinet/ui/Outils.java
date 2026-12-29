package cabinet.ui;

import java.awt.*;
import java.time.*;
import java.time.format.*;
import javax.swing.*;

final class Outils {
    static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    static LocalDate jour(String s) { return LocalDate.parse(s.trim(), JOUR); }
    static LocalDateTime heure(String s) { return LocalDateTime.parse(s.trim(), HEURE); }

    static void erreur(Component p, String message) {
        JOptionPane.showMessageDialog(p, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
    /** Affiche un formulaire (libellé, champ, ...) jusqu'à validation ou annulation. */
    static boolean formulaire(Component p, String titre, Runnable action, Object... champs) {
        JPanel f = new JPanel(new GridLayout(0, 2, 6, 6));
        for (int i = 0; i < champs.length; i += 2) {
            f.add(new JLabel((String) champs[i]));
            f.add((Component) champs[i + 1]);
        }
        while (JOptionPane.showConfirmDialog(p, f, titre, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                action.run();
                return true;
            } catch (DateTimeParseException e) {
                erreur(p, "Date invalide (jj/mm/aaaa, avec hh:mm pour un rendez-vous).");
            } catch (IllegalArgumentException e) {
                erreur(p, e.getMessage());
            }
        }
        return false;
    }
}
