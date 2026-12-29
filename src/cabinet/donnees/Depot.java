package cabinet.donnees;

import cabinet.metier.*;
import java.io.*;
import java.nio.file.*;

public class Depot {
    private final Path fichier = Paths.get("data", "cabinet.ser");

    public Cabinet charger() throws IOException, ClassNotFoundException {
        if (!Files.exists(fichier)) {
            Cabinet c = new Cabinet();
            c.comptes.add(new Compte("secretaire", "secret123", null));
            c.ajouterMedecin(new Medecin("Demo", "Docteur", "00000000", Specialite.GENERALE), "medecin", "medecin123");
            return c;
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(fichier))) {
            return (Cabinet) in.readObject();
        }
    }
    public void sauver(Cabinet c) throws IOException {
        Files.createDirectories(fichier.getParent());
        Path tmp = fichier.resolveSibling("cabinet.tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(tmp))) {
            out.writeObject(c);
        }
        Files.move(tmp, fichier, StandardCopyOption.REPLACE_EXISTING);
    }
}
