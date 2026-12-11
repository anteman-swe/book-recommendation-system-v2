"""Tester för CFModel (Collaborative Filtering med NMF)."""

from unittest.mock import patch

import pandas as pd
import pytest

from app.models.cf_model import CFModel


def test_train_and_predict(sample_ratings):
    """Modellen ska kunna tränas och förutspå betyg."""
    with patch("app.models.cf_model.fetch_ratings", return_value=sample_ratings):
        model = CFModel(n_components=2)
        model.train()

    assert model.user_index is not None
    assert model.book_index is not None
    assert model.user_factors is not None

    # Känd användare och bok ska returnera ett float-betyg
    rating = model.predict_rating("u1", "b2")
    assert isinstance(rating, float)

    # Okänd användare ska returnera 0.0
    assert model.predict_rating("okand_anvandare", "b1") == 0.0

    # Okänd bok ska returnera 0.0
    assert model.predict_rating("u1", "okand_bok") == 0.0


def test_save_and_load(sample_ratings, temp_model_path):
    """Sparade och laddade modeller ska ge samma förutsägelser."""
    with patch("app.models.cf_model.fetch_ratings", return_value=sample_ratings):
        model = CFModel(n_components=2)
        model.train()

    model.save(str(temp_model_path))

    loaded = CFModel()
    loaded.load(str(temp_model_path))

    orig = model.predict_rating("u1", "b2")
    loaded_pred = loaded.predict_rating("u1", "b2")
    assert abs(orig - loaded_pred) < 1e-6


def test_predict_before_train_returns_zero():
    """predict_rating innan träning ska inte krascha (tom index ger KeyError -> 0.0)."""
    model = CFModel()
    assert model.predict_rating("u1", "b1") == 0.0
