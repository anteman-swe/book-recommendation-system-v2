"""Tester för ContentModel (TF-IDF + cosine similarity)."""

from unittest.mock import patch

import numpy as np
import pandas as pd
import pytest

from app.models.content_model import ContentModel


def test_train_and_get_similar(sample_books):
    """Modellen ska kunna tränas och hitta liknande böcker."""
    with patch("app.models.content_model.fetch_books", return_value=sample_books):
        model = ContentModel()
        model.train()

    assert model.books is not None
    assert model.similarity_matrix is not None
    assert model.book_id_to_idx is not None
    assert len(model.book_id_to_idx) == len(sample_books)

    similar = model.get_similar_books("b1", top_n=3)
    assert isinstance(similar, list)
    assert len(similar) <= 3
    assert "b1" not in similar  # Ska inte inkludera sig själv

    # Okänd bok ska returnera tom lista
    assert model.get_similar_books("okand_bok") == []


def test_get_similarity_returns_valid_range(sample_books):
    """get_similarity ska returnera ett värde mellan 0 och 1."""
    with patch("app.models.content_model.fetch_books", return_value=sample_books):
        model = ContentModel()
        model.train()

    sim = model.get_similarity("b1", "b3")  # Båda fiction, samma författare
    assert 0.0 <= sim <= 1.0

    # En bok med sig själv ska ha similarity 1.0
    sim_self = model.get_similarity("b1", "b1")
    assert abs(sim_self - 1.0) < 1e-6

    # Okända böcker ska returnera 0.0
    assert model.get_similarity("okand", "b1") == 0.0
    assert model.get_similarity("b1", "okand") == 0.0


def test_save_and_load(sample_books, temp_model_path):
    """Sparade och laddade modeller ska ge samma similarity-värden."""
    with patch("app.models.content_model.fetch_books", return_value=sample_books):
        model = ContentModel()
        model.train()

    model.save(str(temp_model_path))

    loaded = ContentModel()
    loaded.load(str(temp_model_path))

    sim_orig = model.get_similarity("b1", "b3")
    sim_loaded = loaded.get_similarity("b1", "b3")
    assert abs(sim_orig - sim_loaded) < 1e-6
