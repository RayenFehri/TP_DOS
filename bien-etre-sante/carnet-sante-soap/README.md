# Carnet Sante Service (SOAP, Java)

Service SOAP du projet "Bien-etre et carnet medical/sante des employes ingenieurs" (module DOS).
**Donnees fictives uniquement. Pas de diagnostic, pas de prescription.**
Le champ `role` est simule : ce n'est pas une authentification (voir la javadoc de `CarnetService`).

## Prerequis
JDK 17+, Maven 3.9+ (comme le TP2). SoapUI facultatif.

## Lancer
```
mvn clean test          # 7 tests unitaires
mvn compile exec:java   # publie le service
```
WSDL : http://localhost:8003/services/carnet?wsdl
(Si le port 8003 est occupe, changez-le dans `Main.java`.)

## Operations
| Operation | Role autorise | Resultat |
|---|---|---|
| consulterAptitude(matricule, role) | MEDECIN, RH | APTE / INAPTE / APTE_AVEC_RESERVES / NON_EVALUE |
| consulterCarnet(matricule, demandeur, role) | EMPLOYE (le sien), MEDECIN (si consentement) | visites + vaccinations |
| ajouterVisite(matricule, role, type, remarque, aptitude) | MEDECIN | visite creee |

Erreurs (SOAP Fault, element ErreurSante) : `ACCES_REFUSE`, `INTROUVABLE`, `PARAMETRE_INVALIDE`.
Donnees : ING001 (consentement donne), ING002 (consentement refuse).

## Tester sans SoapUI
```
curl -s -H "Content-Type: text/xml" -d @requests/01-aptitude-medecin.xml http://localhost:8003/services/carnet
curl -s -H "Content-Type: text/xml" -d @requests/02-carnet-rh-refuse.xml  http://localhost:8003/services/carnet
```
Les 5 fichiers de `requests/` couvrent : cas valide, acces refuse, matricule inconnu, ecriture.
Dans SoapUI : New SOAP Project avec l'URL du WSDL.

## Etape suivante (architecture complete)
`AuditLog` affiche l'evenement `acces.carnet` ; il sera publie sur Kafka (Audit Service).
Le `role` viendra du jeton JWT verifie par la passerelle.
