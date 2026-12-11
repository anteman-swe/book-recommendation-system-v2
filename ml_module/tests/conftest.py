"""Pytest fixtures för book-recommendation ML-tjänst."""

import pandas as pd
import pytest


@pytest.fixture
def sample_ratings():
    """Litet testdataset med betyg."""
    return pd.DataFrame({
        "user_id": ["u1", "u1", "u1", "u2", "u2", "u3", "u3"],
        "book_id": ["b1", "b2", "b3", "b1", "b4", "b2", "b5"],
        "rating": [5, 3, 4, 2, 5, 1, 4],
    })


@pytest.fixture
def sample_books():
    """Litet testdataset med bokmetadata."""
    return pd.DataFrame({
        "book_id": ["b1", "b2", "b3", "b4", "b5"],
        "title": [
            "Book One", "Book Two", "Book Three", "Book Four", "Book Five",
        ],
        "author": ["Author A", "Author B", "Author A", "Author C", "Author B"],
        "genre": ["Fiction", "Mystery", "Fiction", "SciFi", "Mystery"],
        "description": [
            "Great fiction book",
            "Mystery novel",
            "Another fiction",
            "Sci fi story",
            "Mystery tale",
        ],
    })


@pytest.fixture
def temp_model_path(tmp_path):
    """Temporär katalog för sparade modeller."""
    return tmp_path / "saved_models"
