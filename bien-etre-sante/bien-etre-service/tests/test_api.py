import threading
from http.server import BaseHTTPRequestHandler, HTTPServer

from app import carnet_client as carnet


def test_health(client):
    assert client.get("/health").json()["status"] == "ok"


def test_saisie_valide(client, jeton):
    r = client.post("/humeurs", json={"score": 4}, headers=jeton("ING001", "employe"))
    assert r.status_code == 201 and r.json()["score"] == 4


def test_score_invalide_422(client, jeton):
    r = client.post("/humeurs", json={"score": 9}, headers=jeton("ING001", "employe"))
    assert r.status_code == 422


def test_sans_jeton_401(client):
    assert client.get("/humeurs/me").status_code == 401


def test_mauvais_role_403(client, jeton):
    r = client.post("/humeurs", json={"score": 3}, headers=jeton("MED01", "medecin"))
    assert r.status_code == 403


def test_mes_humeurs_filtre_par_employe(client, jeton):
    client.post("/humeurs", json={"score": 5}, headers=jeton("ING001", "employe"))
    client.post("/humeurs", json={"score": 2}, headers=jeton("ING002", "employe"))
    r = client.get("/humeurs/me", headers=jeton("ING001", "employe"))
    assert [h["score"] for h in r.json()] == [5]


def test_indicateurs_masques_si_groupe_trop_petit(client, jeton):
    client.post("/humeurs", json={"score": 5}, headers=jeton("ING001", "employe"))
    r = client.get("/indicateurs", headers=jeton("RH01", "rh"))
    assert r.json()["disponible"] is False


def test_indicateurs_agreges(client, jeton):
    for m, s in [("ING001", 5), ("ING002", 3), ("ING003", 1)]:
        client.post("/humeurs", json={"score": s, "commentaire": "secret"}, headers=jeton(m, "employe"))
    r = client.get("/indicateurs", headers=jeton("RH01", "rh"))
    d = r.json()
    assert d["disponible"] and d["moyenne"] == 3.0 and "secret" not in r.text


def test_aptitude_simulee(client, jeton):
    r = client.get("/aptitude/ING001", headers=jeton("MED01", "medecin"))
    assert r.json() == {"matricule": "ING001", "aptitude": "APTE", "source": "simule"}


def test_aptitude_introuvable_404(client, jeton):
    assert client.get("/aptitude/ZZZ999", headers=jeton("MED01", "medecin")).status_code == 404


def test_aptitude_interdite_a_l_employe(client, jeton):
    assert client.get("/aptitude/ING001", headers=jeton("ING001", "employe")).status_code == 403


# ---- client SOAP : analyse des réponses
OK = ('<S:Envelope xmlns:S="http://schemas.xmlsoap.org/soap/envelope/"><S:Body>'
      '<ns2:consulterAptitudeResponse xmlns:ns2="http://sante.idl.tn/"><aptitude>APTE</aptitude>'
      "</ns2:consulterAptitudeResponse></S:Body></S:Envelope>")
FAULT = ('<S:Envelope xmlns:S="http://schemas.xmlsoap.org/soap/envelope/"><S:Body><S:Fault>'
         "<faultcode>S:Server</faultcode><faultstring>Acces refuse</faultstring><detail>"
         '<ns2:ErreurSante xmlns:ns2="http://sante.idl.tn/"><code>ACCES_REFUSE</code>'
         "<message>Acces refuse</message></ns2:ErreurSante></detail></S:Fault></S:Body></S:Envelope>")


def test_parser_reponse_ok():
    assert carnet.parser_reponse(OK) == "APTE"


def test_parser_fault():
    try:
        carnet.parser_reponse(FAULT)
        assert False
    except carnet.CarnetErreur as e:
        assert e.code == "ACCES_REFUSE"


def test_mode_reel_avec_faux_serveur_soap(client, jeton, monkeypatch):
    class H(BaseHTTPRequestHandler):
        def do_POST(self):
            self.rfile.read(int(self.headers["Content-Length"]))
            self.send_response(200)
            self.end_headers()
            self.wfile.write(OK.encode())

        def log_message(self, *a):
            pass

    srv = HTTPServer(("127.0.0.1", 0), H)
    threading.Thread(target=srv.serve_forever, daemon=True).start()
    monkeypatch.setenv("CARNET_MODE", "reel")
    monkeypatch.setenv("CARNET_URL", f"http://127.0.0.1:{srv.server_port}/x")
    r = client.get("/aptitude/ING001", headers=jeton("MED01", "medecin"))
    srv.shutdown()
    assert r.json()["source"] == "soap"


def test_carnet_injoignable_502(client, jeton, monkeypatch):
    monkeypatch.setenv("CARNET_MODE", "reel")
    monkeypatch.setenv("CARNET_URL", "http://127.0.0.1:9/x")
    assert client.get("/aptitude/ING001", headers=jeton("MED01", "medecin")).status_code == 502
