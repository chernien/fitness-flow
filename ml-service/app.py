from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
import joblib
import pandas as pd

# Charger le modèle entraîné (une seule fois, au démarrage)
model = joblib.load("model.pkl")

app = FastAPI(title="Service IA - Prédiction de calories")

# Autoriser les appels depuis le front / le backend
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

# Les 6 informations attendues en entrée (mêmes features qu'à l'entraînement)
class ActivityInput(BaseModel):
    gender: int        # 0 = homme, 1 = femme
    age: int
    height: float
    weight: float
    duration: float
    heart_rate: float

# Page de test pour vérifier que le service tourne
@app.get("/")
def health():
    return {"status": "ok", "message": "Service IA actif"}

# L'endpoint de prédiction
@app.post("/predict")
def predict(data: ActivityInput):
    # ⚠️ Mêmes noms et MÊME ordre de colonnes qu'à l'entraînement !
    X = pd.DataFrame([[
        data.gender, data.age, data.height,
        data.weight, data.duration, data.heart_rate
    ]], columns=["Gender", "Age", "Height", "Weight", "Duration", "Heart_Rate"])

    prediction = model.predict(X)[0]
    return {"calories": round(float(prediction), 1)}