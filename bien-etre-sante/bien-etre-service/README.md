# Bien-être Service (REST, FastAPI)

Données fictives. Aucun diagnostic, aucune décision automatique.

## Installer et lancer
```
python -m venv .venv
.venv\Scripts\activate          # Windows   (Linux/macOS : source .venv/bin/activate)
python -m pip install -r requirements.txt
uvicorn app.main:app --reload --port 8002
```
Documentation interactive : http://127.0.0.1:8002/docs

## Tester
```
python -m pytest -v     # 15 tests, sans Internet ni Java
```

## Routes
| Méthode | Route | Rôle | Résultat |
|---|---|---|---|
| POST | /auth/token | (démo) | jeton JWT : `{"matricule":"ING001","role":"employe"}` |
| POST | /humeurs | employe | 201, score de 1 à 5 (sinon 422) |
| GET | /humeurs/me | employe | ses propres humeurs |
| GET | /indicateurs | rh | moyenne agrégée, masquée sous 3 employés |
| GET | /aptitude/{matricule} | medecin, rh | appelle le Carnet Santé SOAP |

Codes : 401 jeton absent, 403 rôle interdit, 404 matricule inconnu, 502 Carnet Santé indisponible.

## Lien avec le service SOAP
- `CARNET_MODE=reel` (défaut) : appelle `http://localhost:8003/services/carnet`.
- `CARNET_MODE=simule` : réponses locales (ING001 = APTE, ING002 = APTE_AVEC_RESERVES), sans Java.
- `CARNET_URL` change l'adresse du service. Délai d'attente : 3 s.

Windows : `set CARNET_MODE=simule` avant `uvicorn`. Linux/macOS : `CARNET_MODE=simule uvicorn ...`.

## Limites
`/auth/token` est une démo : l'Auth Service (OAuth2) le remplacera. Stockage en mémoire. Pas de HTTPS.
