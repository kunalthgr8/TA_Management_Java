from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from sentence_transformers import SentenceTransformer
from sklearn.metrics.pairwise import cosine_similarity
import joblib
import logging
import os

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(title="TA Recommendation ML Service", version="1.0.0")

# ── Model loaded ONCE at startup (not per request) ──────────────────────────
_embeddings_df = None
_sentence_model = None

MODEL_PATH = os.getenv("MODEL_PATH", "model.pkl")
SENTENCE_MODEL = os.getenv("SENTENCE_MODEL", "all-MiniLM-L6-v2")


@app.on_event("startup")
def load_models():
    global _embeddings_df, _sentence_model
    logger.info("Loading sentence transformer model...")
    _sentence_model = SentenceTransformer(SENTENCE_MODEL)
    logger.info("Loading TA embeddings from %s...", MODEL_PATH)
    _embeddings_df = joblib.load(MODEL_PATH)
    logger.info("Models loaded. Ready to serve predictions.")


class PredictRequest(BaseModel):
    course_skills: str


class PredictResponse(BaseModel):
    ranked_ids: list[str]


@app.post("/predict", response_model=PredictResponse)
def predict(req: PredictRequest):
    if _embeddings_df is None or _sentence_model is None:
        raise HTTPException(status_code=503, detail="Model not loaded yet")

    logger.info("Predicting for skills: %s", req.course_skills)

    input_encoding = _sentence_model.encode(req.course_skills, normalize_embeddings=False)

    df = _embeddings_df.copy()
    df["Similarity_Score"] = (
        df["ada_embedding"].apply(lambda x: cosine_similarity([x], [input_encoding])[0][0]) * 3
        + df["specialisation_embedding"].apply(lambda x: cosine_similarity([x], [input_encoding])[0][0]) * 4
        + df["primary_embedding"].apply(lambda x: cosine_similarity([x], [input_encoding])[0][0]) * 3
    )

    ranked = df.sort_values(by="Similarity_Score", ascending=False)["idNumber"].tolist()
    logger.info("Returned %d ranked TAs", len(ranked))
    return PredictResponse(ranked_ids=ranked)


@app.get("/health")
def health():
    return {"status": "ok", "model_loaded": _embeddings_df is not None}
