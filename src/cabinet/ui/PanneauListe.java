package cabinet.ui;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;

/** Liste avec recherche et boutons d'action. */
class PanneauListe<T> extends JPanel {
    private final Supplier<List<T>> source;
    private final Function<T, Object[]> ligne;
    private List<T> elements = new ArrayList<>();
    private final DefaultTableModel modele;
    private final JTable table;
    private final JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));

    PanneauListe(Supplier<List<T>> source, Function<T, Object[]> ligne, String... colonnes) {
        super(new BorderLayout());
        this.source = source;
        this.ligne = ligne;
        modele = new DefaultTableModel(colonnes, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(modele);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableRowSorter<DefaultTableModel> tri = new TableRowSorter<>(modele);
        table.setRowSorter(tri);
        JTextField recherche = new JTextField(20);
        recherche.getDocument().addDocumentListener(new DocumentListener() {
            private void filtrer() { tri.setRowFilter(RowFilter.regexFilter("(?iu)" + Pattern.quote(recherche.getText()))); }
            public void insertUpdate(DocumentEvent e) { filtrer(); }
            public void removeUpdate(DocumentEvent e) { filtrer(); }
            public void changedUpdate(DocumentEvent e) { filtrer(); }
        });
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Rechercher :"));
        haut.add(recherche);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table));
        add(boutons, BorderLayout.SOUTH);
        rafraichir();
    }
    void bouton(String texte, Runnable action) {
        JButton b = new JButton(texte);
        b.addActionListener(e -> action.run());
        boutons.add(b);
    }
    /** Bouton agissant sur la ligne sélectionnée. */
    void boutonSelection(String texte, Consumer<T> action) {
        bouton(texte, () -> {
            int i = table.getSelectedRow();
            if (i < 0) Outils.erreur(this, "Sélectionnez une ligne.");
            else action.accept(elements.get(table.convertRowIndexToModel(i)));
        });
    }
    void rafraichir() {
        elements = source.get();
        modele.setRowCount(0);
        for (T t : elements) modele.addRow(ligne.apply(t));
    }
}
