"""Authentification SIMPLIFIEE pour l'atelier (jeton JWT HS256).

Dans le projet complet, le jeton est émis par l'Auth Service (OAuth2) et vérifié
par la passerelle. Ici, /auth/token existe uniquement pour la démonstration.
"""
import os
import time

import jwt
from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

SECRET = os.getenv("JWT_SECRET", "secret-de-demonstration-a-remplacer-0123456789")
bearer = HTTPBearer(auto_error=False)


def creer_jeton(matricule: str, role: str, minutes: int = 15) -> str:
    payload = {"sub": matricule, "role": role, "exp": int(time.time()) + minutes * 60}
    return jwt.encode(payload, SECRET, algorithm="HS256")


def utilisateur_courant(cred: HTTPAuthorizationCredentials | None = Depends(bearer)) -> dict:
    if cred is None:
        raise HTTPException(status.HTTP_401_UNAUTHORIZED, "Jeton manquant")
    try:
        data = jwt.decode(cred.credentials, SECRET, algorithms=["HS256"])
    except jwt.PyJWTError:
        raise HTTPException(status.HTTP_401_UNAUTHORIZED, "Jeton invalide ou expiré")
    return {"matricule": data["sub"], "role": data["role"]}


def exiger_role(*roles: str):
    def verifier(user: dict = Depends(utilisateur_courant)) -> dict:
        if user["role"] not in roles:
            raise HTTPException(status.HTTP_403_FORBIDDEN, "Rôle non autorisé")
        return user

    return verifier
