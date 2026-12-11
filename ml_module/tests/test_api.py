"""Tester för FastAPI-endpoints i app/main.py."""

from unittest.mock import MagicMock, patch

import app.main
from fastapi.testclient import TestClient


def test_health():
    """Health-endpoint ska returnera healthy."""
    client = TestClient(app.main.app)
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "healthy"}


def test_recommendations_cache_miss():
    """Cache-miss ska leda till att rekommendationer beräknas och cachas."""
    mock_recommender = MagicMock()
    mock_recommender.recommend.return_value = ["b3", "b4", "b5"]

    mock_cache = MagicMock()
    mock_cache.get.return_value = None  # Cache-miss

    app.main.recommender = mock_recommender
    app.main.cache = mock_cache

    client = TestClient(app.main.app)
    response = client.get("/recommendations/u1")

    assert response.status_code == 200
    data = response.json()
    assert data["user_id"] == "u1"
    assert data["recommendations"] == ["b3", "b4", "b5"]
    mock_recommender.recommend.assert_called_once_with("u1", 10)
    mock_cache.set.assert_called_once_with("u1", ["b3", "b4", "b5"])


def test_recommendations_cache_hit():
    """Cache-hit ska returnera cachade rekommendationer utan att anropa modellen."""
    mock_recommender = MagicMock()
    mock_cache = MagicMock()
    mock_cache.get.return_value = ["b1", "b2"]  # Cache-hit

    app.main.recommender = mock_recommender
    app.main.cache = mock_cache

    client = TestClient(app.main.app)
    response = client.get("/recommendations/u1")

    assert response.status_code == 200
    data = response.json()
    assert data["recommendations"] == ["b1", "b2"]
    mock_recommender.recommend.assert_not_called()


def test_retrain():
    """/retrain ska träna om och spara modellen."""
    mock_recommender = MagicMock()
    app.main.recommender = mock_recommender

    client = TestClient(app.main.app)
    response = client.post("/retrain")

    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "success"
    assert "saved" in data["message"]
    mock_recommender.train.assert_called_once()
    mock_recommender.save.assert_called_once()
