# Bien-être et carnet médical/santé des employés ingénieurs

Projet B (DOS, 3 IDL 26/27) : deux microservices dans un même dépôt. Données fictives uniquement.

```
bien-etre-sante/
├── bien-etre-service/   Python, FastAPI, REST, JWT   (port 8002)
└── carnet-sante-soap/   Java, JAX-WS, SOAP, WSDL     (port 8003)
```

Le Bien-être Service appelle le Carnet Santé (SOAP) pour obtenir l'aptitude d'un employé :
`Client → GET /aptitude/ING001 → Bien-être (REST) → SOAP consulterAptitude → Carnet Santé`.

## Démonstration complète
1. Terminal 1 : `cd carnet-sante-soap` puis `mvn compile exec:java`. WSDL : http://localhost:8003/services/carnet?wsdl
2. Terminal 2 : `cd bien-etre-service`, installer (voir son README), puis `uvicorn app.main:app --port 8002`.
3. Ouvrir http://127.0.0.1:8002/docs, obtenir un jeton `medecin` via `/auth/token`, cliquer sur Authorize.
4. `GET /aptitude/ING001` → APTE (source: soap). `GET /aptitude/ZZZ999` → 404.
5. Arrêter le service Java : la même requête renvoie 502 (erreur contrôlée).
6. Jeton `employe` : `POST /humeurs` valide (201), score 9 (422), puis `GET /aptitude/ING001` (403).

Sans Java : `CARNET_MODE=simule` pour le Bien-être Service. Tests : `python -m pytest -v` (15) et `mvn test` (7).

## Avec Docker (un seul lancement)
Prérequis : Docker Desktop. Depuis ce dossier :
```
docker compose up --build
```
- Premier lancement : plusieurs minutes (Maven télécharge les dépendances).
- Bien-être : http://127.0.0.1:8002/docs, WSDL : http://localhost:8003/services/carnet?wsdl
- Arrêter : Ctrl+C puis `docker compose down`. Simuler une panne : `docker compose stop carnet` (l'aptitude répond alors 502).
- Dans Docker, les services se joignent par leur nom (`http://carnet:8003/...`), pas par `localhost`.
