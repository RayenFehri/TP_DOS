from datetime import date

from fastapi import Depends, FastAPI, HTTPException, status

from . import carnet_client as carnet
from .models import HumeurCreate, TokenRequest
from .security import creer_jeton, exiger_role

app = FastAPI(
    title="Bien-être Service",
    description="Suivi du bien-être des employés ingénieurs (données fictives). "
    "Aucun diagnostic, aucune décision automatique.",
    version="1.0.0",
)

humeurs: list[dict] = []  # stockage en mémoire
MIN_GROUPE = 3  # indicateurs masqués sous ce nombre d'employés (anonymat)


@app.get("/")
def accueil():
    return {"message": "Bienvenue dans le Bien-être Service"}


@app.get("/health")
def health():
    return {"status": "ok", "carnet_mode": carnet.mode()}


@app.post("/auth/token")
def token(req: TokenRequest):
    """DÉMO uniquement : l'Auth Service remplacera cette route."""
    return {"access_token": creer_jeton(req.matricule, req.role), "token_type": "bearer"}


@app.post("/humeurs", status_code=status.HTTP_201_CREATED)
def saisir_humeur(h: HumeurCreate, user: dict = Depends(exiger_role("employe"))):
    element = {
        "id": len(humeurs) + 1,
        "matricule": user["matricule"],
        "score": h.score,
        "commentaire": h.commentaire,
        "date": date.today().isoformat(),
    }
    humeurs.append(element)
    return element


@app.get("/humeurs/me")
def mes_humeurs(user: dict = Depends(exiger_role("employe"))):
    return [h for h in humeurs if h["matricule"] == user["matricule"]]


@app.get("/indicateurs")
def indicateurs(user: dict = Depends(exiger_role("rh"))):
    """Indicateurs agrégés : jamais de commentaire ni de matricule."""
    employes = {h["matricule"] for h in humeurs}
    if len(employes) < MIN_GROUPE:
        return {"disponible": False, "raison": f"Moins de {MIN_GROUPE} employés : données masquées"}
    scores = [h["score"] for h in humeurs]
    return {
        "disponible": True,
        "nb_employes": len(employes),
        "moyenne": round(sum(scores) / len(scores), 2),
        "repartition": {str(n): scores.count(n) for n in range(1, 6)},
    }


@app.get("/aptitude/{matricule}")
def aptitude(matricule: str, user: dict = Depends(exiger_role("medecin", "rh"))):
    """Appelle le Carnet Santé Service (SOAP). Renvoie uniquement l'aptitude."""
    try:
        valeur, source = carnet.consulter_aptitude(matricule, user["role"].upper())
    except carnet.CarnetErreur as e:
        codes = {"ACCES_REFUSE": 403, "INTROUVABLE": 404, "PARAMETRE_INVALIDE": 400}
        raise HTTPException(codes.get(e.code, 502), e.message)
    except carnet.CarnetIndisponible:
        raise HTTPException(status.HTTP_502_BAD_GATEWAY, "Carnet Santé indisponible")
    return {"matricule": matricule, "aptitude": valeur, "source": source}
