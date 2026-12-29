package cabinet.metier;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Arrays;

public class Compte implements Serializable {
    private final String login;
    private final byte[] empreinte;
    private final Medecin medecin; // null pour la secrétaire

    public Compte(String login, String mdp, Medecin medecin) {
        if (login.isBlank() || mdp.length() < 6)
            throw new IllegalArgumentException("Identifiant obligatoire, mot de passe d'au moins 6 caractères.");
        this.login = login.trim();
        this.empreinte = hacher(mdp);
        this.medecin = medecin;
    }
    public boolean verifier(String l, String mdp) { return login.equals(l) && Arrays.equals(empreinte, hacher(mdp)); }
    public String getLogin() { return login; }
    public Medecin getMedecin() { return medecin; }

    private static byte[] hacher(String s) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
