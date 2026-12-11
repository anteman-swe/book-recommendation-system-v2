"""Tester för HybridRecommender."""

from unittest.mock import MagicMock, patch

import numpy as np
import pandas as pd
import pytest

from app.models.hybrid import HybridRecommender


def test_recommend_returns_top_n():
    """recommend ska returnera top_n bok-id sorterade efter hybrid-poäng."""
    recommender = HybridRecommender(cf_weight=0.7, content_weight=0.3)

    # Mock CF-modell: b3 har högst betyg
    mock_cf = MagicMock()
    mock_cf.predict_rating.side_effect = lambda user, book: 0.8 if book == "b3" else 0.5
    recommender.cf_model = mock_cf

    # Mock Content-modell: identisk matris (själv-similarity = 1)
    mock_content = MagicMock()
    mock_content.books = pd.DataFrame(
        {"book_id": ["b1", "b2", "b3", "b4", "b5"]}
    )
    mock_content.book_id_to_idx = {"b1": 0, "b2": 1, "b3": 2, "b4": 3, "b5": 4}
    mock_content.similarity_matrix = np.eye(5)
    recommender.content_model = mock_content

    with patch(
        "app.models.hybrid.fetch_user_read_books", return_value=["b1", "b2"]
    ):
        recs = recommender.recommend("u1", top_n=2)

    assert isinstance(recs, list)
    assert len(recs) == 2
    assert "b3" in recs  # b3 har högst CF-poäng


def test_recommend_no_unread_books_returns_empty():
    """Om användaren läst alla böcker ska tom lista returneras."""
    recommender = HybridRecommender()

    mock_content = MagicMock()
    mock_content.books = pd.DataFrame({"book_id": ["b1", "b2"]})
    recommender.content_model = mock_content

    with patch(
        "app.models.hybrid.fetch_user_read_books", return_value=["b1", "b2"]
    ):
        recs = recommender.recommend("u1", top_n=10)

    assert recs == []


def test_save_and_load(tmp_path):
    """Hybrid-modell ska kunna sparas och laddas med samma vikter."""
    recommender = HybridRecommender(cf_weight=0.6, content_weight=0.4)

    # Mocka delmodellernas save/load
    recommender.cf_model.save = MagicMock()
    recommender.content_model.save = MagicMock()
    recommender.cf_model.load = MagicMock()
    recommender.content_model.load = MagicMock()

    path = str(tmp_path / "saved_models")
    recommender.save(path)

    recommender.cf_model.save.assert_called_once_with(path)
    recommender.content_model.save.assert_called_once_with(path)

    # Ladda tillbaka och kontrollera vikter
    recommender2 = HybridRecommender()
    recommender2.cf_model.load = MagicMock()
    recommender2.content_model.load = MagicMock()

    # Simulera att joblib.load returnerar rätt config
    import joblib

    original_load = joblib.load

    def mock_joblib_load(filepath):
        if "hybrid_config" in str(filepath):
            return {"cf_weight": 0.6, "content_weight": 0.4}
        return original_load(filepath)

    with patch("joblib.load", side_effect=mock_joblib_load):
        recommender2.load(path)

    assert recommender2.cf_weight == 0.6
    assert recommender2.content_weight == 0.4
