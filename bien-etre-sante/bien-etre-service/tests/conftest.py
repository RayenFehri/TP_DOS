import os

os.environ["CARNET_MODE"] = "simule"

import pytest
from fastapi.testclient import TestClient

from app import main


@pytest.fixture(autouse=True)
def vider():
    main.humeurs.clear()


@pytest.fixture
def client():
    return TestClient(main.app)


@pytest.fixture
def jeton(client):
    def _jeton(matricule, role):
        r = client.post("/auth/token", json={"matricule": matricule, "role": role})
        return {"Authorization": f"Bearer {r.json()['access_token']}"}

    return _jeton
