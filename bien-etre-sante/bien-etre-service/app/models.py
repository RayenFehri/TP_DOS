from typing import Literal

from pydantic import BaseModel, Field


class TokenRequest(BaseModel):
    matricule: str = Field(min_length=2, max_length=20)
    role: Literal["employe", "medecin", "rh"]


class HumeurCreate(BaseModel):
    score: int = Field(ge=1, le=5, description="1 = très mauvais, 5 = très bon")
    commentaire: str | None = Field(default=None, max_length=200)
