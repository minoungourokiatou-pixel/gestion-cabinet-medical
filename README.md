# Cabinet médical (Groupe 10)

Application Java Swing de gestion des patients, rendez-vous et consultations. JDK 11 ou plus.

## Lancer
Windows : `lancer.bat`

Linux / macOS :

    javac -encoding UTF-8 -d out src/cabinet/*.java src/cabinet/*/*.java
    java -cp out cabinet.Main

## Comptes de test
- Secrétaire : `secretaire` / `secret123`
- Médecin : `medecin` / `medecin123`

Les données sont enregistrées dans `data/cabinet.ser`.

## Architecture
`cabinet.ui` (présentation), `cabinet.metier` (classes et règles), `cabinet.donnees` (persistance).
