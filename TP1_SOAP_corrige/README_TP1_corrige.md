# TP 1 — Création de service web SOAP (version corrigée)

Module : Développement Orientée Service — 3IDL

Ce dossier contient **deux projets Maven prêts à ouvrir** :

| Dossier | Rôle | Port |
|---|---|---|
| `tp1-soap-service/` | Partie 1 : le service SOAP (serveur) | 8080 |
| `tp1-soap-client/`  | Partie 2 : le client qui appelle le service | 8081 |

---

## 0. Comprendre en 2 minutes

- **SOAP** : protocole d'échange de messages **XML** entre deux applications.
- **XSD** (`Student.xsd`) : décrit la structure des messages (ici : requête = un `name`, réponse = un `Student`).
- **WSDL** : « mode d'emploi » du service, **généré automatiquement** par Spring à partir du XSD.
- **Contract-first** : on écrit d'abord le contrat (XSD), puis on génère le code Java (classes `Student`, `StudentDetailsRequest`, …) avec **JAXB/XJC**. Tu n'écris donc PAS ces classes à la main.

Flux : `Client → (XML SOAP) → MessageDispatcherServlet → StudentEndpoint → StudentRepository → réponse XML`.

## 1. Prérequis

- **JDK 8 ou 11** (17 fonctionne aussi) → `java -version`
- **Maven 3.6+** → `mvn -version` (ou utilise l'IDE : Eclipse/IntelliJ/NetBeans embarquent Maven)
- Un IDE, et **SoapUI** ou **Postman** pour tester

## 2. Corrections apportées par rapport à l'énoncé

| Problème dans l'énoncé | Correction |
|---|---|
| Spring Boot 1.5.7 (obsolète) | Spring Boot **2.7.18** |
| `jaxb2-maven-plugin` 1.6 (ne marche pas avec JDK récents) | version **2.5.0** + configuration `<sources>` / `<packageName>` |
| La config charge `school.xsd` alors que le fichier s'appelle `Student.xsd` | `new ClassPathResource("Student.xsd")` |
| `StudentRepository.findStudent(...)` appelé comme méthode **statique** dans l'endpoint | repository **injecté** par le constructeur (`@Autowired`) |
| Imports `com.howtodoinjava...` copiés d'un autre tutoriel | package `com.example.soap.student` (généré par JAXB) |
| Classes générées écrites dans `src/main/java` | générées dans `target/generated-sources/jaxb` (propre, pas de conflit) |
| `@Component` / `@Repository` incohérents | `@Repository` sur `StudentRepository` |

## 3. Partie 1 — Lancer le service SOAP

### Ouvrir le projet
- **Eclipse** : `File > Import > Maven > Existing Maven Projects` → choisir `tp1-soap-service`.
- **IntelliJ** : `Open` → sélectionner le `pom.xml` → *Open as Project*.

### Générer le code + compiler
```bash
cd tp1-soap-service
mvn clean install
```
Maven exécute **xjc** : les classes `Student`, `StudentDetailsRequest`, `StudentDetailsResponse` apparaissent dans `target/generated-sources/jaxb/com/example/soap/student/`.

> Dans Eclipse, si les classes sont rouges : clic droit sur le projet → `Maven > Update Project…`.

### Démarrer
```bash
java -jar target/spring-boot-soap-service-0.0.1-SNAPSHOT.jar
```
(ou `mvn spring-boot:run`, ou exécuter `SoapServiceApplication` depuis l'IDE)

### Vérifier le WSDL
Ouvre : <http://localhost:8080/service/studentDetailsWsdl.wsdl>
Tu dois voir du XML qui contient `StudentDetailsPort`.

### Tester avec SoapUI
1. `File > New SOAP Project`
2. *Initial WSDL* : `http://localhost:8080/service/studentDetailsWsdl.wsdl`
3. Ouvre `StudentDetailsPortSoap11 > StudentDetails > Request 1`
4. Remplace `?` par `Sajal` → ▶

### Tester avec Postman
- Méthode **POST** → `http://localhost:8080/service/student-details`
- Header `Content-Type: text/xml`
- Body *raw* : contenu du fichier `tp1-soap-service/test-request.xml`

### Réponse attendue
```xml
<ns2:StudentDetailsResponse xmlns:ns2="http://www.exemple.org/student">
  <ns2:Student>
    <ns2:name>Sajal</ns2:name>
    <ns2:standard>5</ns2:standard>
    <ns2:address>Pune</ns2:address>
  </ns2:Student>
</ns2:StudentDetailsResponse>
```
Noms disponibles : `Sajal`, `Kajal`, `Lokesh`, `Sukesh` (respecter la casse).
Un nom inconnu renvoie une réponse sans `Student`.

## 4. Partie 2 — Lancer le client

**Garde le service démarré** (port 8080), puis dans un autre terminal :
```bash
cd tp1-soap-client
mvn clean install
mvn spring-boot:run
```
Teste dans le navigateur : <http://localhost:8081/student/Sajal>

Réponse JSON :
```json
{"name":"Sajal","standard":5,"address":"Pune"}
```
Nom inconnu → `404`.

Rôle des classes du client :
- `StudentClient` : construit la requête et l'envoie (`marshalSendAndReceive`).
- `ClientConfig` : configure le **marshaller JAXB** (objet Java ↔ XML) et l'URL du service.
- `StudentController` : expose une URL REST simple pour tester sans SoapUI.

## 5. Rôle de chaque fichier du service

| Fichier | Rôle |
|---|---|
| `Student.xsd` | Le contrat : structure des messages |
| `pom.xml` | Dépendances (Spring WS, wsdl4j, JAXB) + plugin qui génère les classes |
| `Config.java` | `MessageDispatcherServlet` (reçoit `/service/*`) + génération du WSDL |
| `StudentEndpoint.java` | `@Endpoint` / `@PayloadRoot` / `@RequestPayload` / `@ResponsePayload` |
| `StudentRepository.java` | Données en dur (HashMap) + `findStudent()` |
| `SoapServiceApplication.java` | Point d'entrée Spring Boot |

## 6. Erreurs fréquentes

| Erreur | Cause / solution |
|---|---|
| `cannot find symbol: Student` | Classes non générées → `mvn clean compile`, puis *Update Project* |
| `Port 8080 already in use` | Un autre programme utilise 8080 → change `server.port` |
| WSDL en 404 | Vérifier l'URL `/service/studentDetailsWsdl.wsdl` et le nom du bean `studentDetailsWsdl` |
| `No endpoint mapping found` | Le namespace de la requête doit être exactement `http://www.exemple.org/student` |
| `ClassNotFoundException: javax.xml.bind...` | JDK 11+ sans JAXB → la dépendance `jaxb-runtime` du `pom.xml` doit rester |
| Client : `Connection refused` | Le service (port 8080) n'est pas démarré |
