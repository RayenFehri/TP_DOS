# TP2 - Service web REST (Employee)

Spring Boot 3 + Spring Data JPA + MySQL (via Docker). Java 17 requis.

## Lancer le projet
1. Démarrer MySQL avec Docker (à la racine du projet) :
   `docker compose up -d`
   La base `employee_schema` et la table `employee` sont créées automatiquement
   (script `sql/create_database.sql`). Identifiants : root / root.
2. `mvn clean install` puis `mvn spring-boot:run`.
3. Importer `postman/Employee-API.postman_collection.json` dans Postman.

API : http://localhost:8080/api/employees

## Commandes Docker utiles
- Voir les logs : `docker compose logs -f mysql`
- Arrêter : `docker compose down`
- Tout réinitialiser (efface les données) : `docker compose down -v`
- Ouvrir MySQL en console : `docker exec -it employee-mysql mysql -uroot -proot employee_schema`

Avec Java 8/11 : utiliser Spring Boot 2.7.x et remplacer `jakarta.persistence` par `javax.persistence`.
