"""Client du Carnet Santé Service (SOAP, Java) + mode simulé hors ligne."""
import os
import xml.etree.ElementTree as ET

import requests

NS = "http://sante.idl.tn/"
SIMULATION = {"ING001": "APTE", "ING002": "APTE_AVEC_RESERVES"}


class CarnetErreur(Exception):
    """Erreur métier renvoyée par le service SOAP (Fault)."""

    def __init__(self, code: str, message: str):
        super().__init__(message)
        self.code = code
        self.message = message


class CarnetIndisponible(Exception):
    """Service SOAP injoignable, trop lent ou réponse illisible."""


def url() -> str:
    return os.getenv("CARNET_URL", "http://localhost:8003/services/carnet")


def mode() -> str:
    return os.getenv("CARNET_MODE", "reel")  # "reel" ou "simule"


def construire_requete(matricule: str, role: str) -> str:
    return (
        '<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" '
        f'xmlns:s="{NS}"><soapenv:Body><s:consulterAptitude>'
        f"<matricule>{_xml(matricule)}</matricule><role>{_xml(role)}</role>"
        "</s:consulterAptitude></soapenv:Body></soapenv:Envelope>"
    )


def _xml(v: str) -> str:
    return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def _nom(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def parser_reponse(texte: str) -> str:
    """Retourne l'aptitude, ou lève CarnetErreur si la réponse est un Fault."""
    try:
        racine = ET.fromstring(texte)
    except ET.ParseError as e:
        raise CarnetIndisponible("Réponse SOAP illisible") from e
    elements = list(racine.iter())
    if any(_nom(e.tag) == "Fault" for e in elements):
        code = next((e.text for e in elements if _nom(e.tag) == "code" and e.text), "ERREUR")
        msg = next((e.text for e in elements if _nom(e.tag) == "faultstring" and e.text), "Erreur")
        raise CarnetErreur(code, msg)
    for e in elements:
        if _nom(e.tag) == "aptitude" and e.text:
            return e.text.strip()
    raise CarnetIndisponible("Champ aptitude absent de la réponse")


def consulter_aptitude(matricule: str, role: str) -> tuple[str, str]:
    """Retourne (aptitude, source) avec source = 'soap' ou 'simule'."""
    if mode() == "simule":
        if matricule.upper() not in SIMULATION:
            raise CarnetErreur("INTROUVABLE", f"Aucun dossier pour {matricule}")
        return SIMULATION[matricule.upper()], "simule"
    try:
        r = requests.post(
            url(),
            data=construire_requete(matricule, role).encode("utf-8"),
            headers={"Content-Type": "text/xml; charset=utf-8"},
            timeout=3,
        )
    except requests.RequestException as e:
        raise CarnetIndisponible("Carnet Santé injoignable") from e
    return parser_reponse(r.text), "soap"  # un Fault SOAP arrive avec HTTP 500 : on lit le corps
