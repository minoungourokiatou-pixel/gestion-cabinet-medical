# Descriptions textuelles des cas d'utilisation

## 1. Prendre un rendez-vous
- **Acteur principal :** Secrétaire
- **Précondition :** la secrétaire est authentifiée ; le patient et le médecin sont enregistrés.
- **Scénario nominal :**
  1. La secrétaire ouvre l'onglet Rendez-vous et choisit « Prendre ».
  2. Le système affiche le formulaire.
  3. Elle choisit le patient, le médecin, la date et l'heure, puis valide.
  4. Le système vérifie la disponibilité du créneau.
  5. Le système enregistre le rendez-vous au statut « planifié ».
- **Scénario alternatif :** la secrétaire annule la saisie ; rien n'est enregistré.
- **Scénarios d'exception :** date au mauvais format, date passée, heure différente de hh:00 ou hh:30, ou créneau déjà occupé : le système affiche un message et la saisie peut être corrigée.
- **Postcondition :** le rendez-vous est sauvegardé et figure au planning du médecin.

## 2. Enregistrer une consultation
- **Acteur principal :** Médecin
- **Précondition :** le médecin est authentifié ; le rendez-vous est le sien et il est honoré.
- **Scénario nominal :**
  1. Le médecin ouvre l'onglet Consultations.
  2. Il sélectionne un rendez-vous « à saisir » et choisit « Enregistrer ».
  3. Il saisit le motif et le diagnostic, puis valide.
  4. Le système fixe le montant selon la spécialité (5 000 ou 10 000 FCFA).
  5. Le système ajoute la consultation au dossier médical.
- **Scénario alternatif :** avant la saisie, le médecin consulte l'historique du patient dans l'onglet Patients.
- **Scénarios d'exception :** motif ou diagnostic vide, ou consultation déjà enregistrée : le système refuse et affiche un message.
- **Postcondition :** la consultation est sauvegardée ; elle ne peut pas être supprimée, seul le diagnostic est corrigeable.

## 3. Annuler un rendez-vous
- **Acteur principal :** Secrétaire
- **Précondition :** la secrétaire est authentifiée ; le rendez-vous existe.
- **Scénario nominal :**
  1. La secrétaire ouvre l'onglet Rendez-vous.
  2. Elle recherche et sélectionne le rendez-vous.
  3. Elle choisit « Annuler ».
  4. Le système passe le rendez-vous au statut « annulé ».
- **Scénario alternatif :** pour un simple report, elle choisit « Modifier » et saisit une nouvelle date.
- **Scénarios d'exception :** aucune ligne sélectionnée, ou rendez-vous qui n'est plus « planifié » : le système affiche un message.
- **Postcondition :** le créneau redevient disponible et le changement est sauvegardé.
