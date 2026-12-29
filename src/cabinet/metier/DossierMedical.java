package cabinet.metier;

import java.io.Serializable;
import java.util.*;

public class DossierMedical implements Serializable {
    private String antecedents = "";
    private final List<Consultation> consultations = new ArrayList<>();

    public String getAntecedents() { return antecedents; }
    public void setAntecedents(String a) { antecedents = a.trim(); }
    public List<Consultation> getConsultations() { return Collections.unmodifiableList(consultations); }
    void ajouter(Consultation c) { consultations.add(c); }
}
