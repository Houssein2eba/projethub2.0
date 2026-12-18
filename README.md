# ProjectHub

Application JEE minimale pour gérer des groupes, sujets et livrables.

## Technologies

- Java 17
- Jakarta Servlet 6 / JSP / JSTL
- JDBC et MySQL 8
- Maven WAR
- Bootstrap 5

## Démarrage rapide avec Docker

```powershell
docker compose up --build
```

Ouvrir <http://localhost:8080/gestion-projets/>.

## Démarrage sans Docker

1. Installer Java 17, Maven, MySQL 8 et Tomcat 10.1.
2. Importer la base : `mysql -u root -p < schema.sql`
3. Ajuster `src/main/resources/db.properties`.
4. Construire : `mvn clean package`.
5. Déployer `target/gestion-projets.war` dans Tomcat.

Pour une base existante, appliquer une seule fois `migration-suivi-projets.sql`
avant de déployer la nouvelle version. Cette migration conserve les données et
les sujets existants, tout en permettant de conserver l'historique des sujets
refusés et reproposés.

## Structure

- `model` : objets métier simples.
- `dao` : requêtes SQL JDBC.
- `servlet` : traitement des actions HTTP.
- `filter` : encodage, connexion et rôles.
- `WEB-INF/views` : pages JSP protégées.

## Compte de démonstration

- Enseignant : `enseignant@univ.tn`
- Étudiant : `sami.ahmed@etudiant.tn`
- Mot de passe : `password`

Changez ces mots de passe avant une utilisation réelle.

