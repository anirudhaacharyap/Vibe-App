import sys
import os
from unittest.mock import MagicMock

# 1. Mock numpy robustly to support element-wise operations used in build_vector
class MockArray(list):
    def __truediv__(self, other):
        return MockArray([v / other for v in self])
    def __rtruediv__(self, other):
        return MockArray([other / v for v in self])
    def __mul__(self, other):
        return MockArray([v * other for v in self])
    def __rmul__(self, other):
        return MockArray([v * other for v in self])
    def __add__(self, other):
        if isinstance(other, (int, float)):
            return MockArray([v + other for v in self])
        return MockArray([v1 + v2 for v1, v2 in zip(self, other)])
    def __iadd__(self, other):
        if isinstance(other, (int, float)):
            for i in range(len(self)):
                self[i] += other
        else:
            for i in range(len(self)):
                self[i] += other[i]
        return self

mock_np = MagicMock()
mock_np.zeros.side_effect = lambda size, dtype=float: MockArray([0.0] * (size if isinstance(size, int) else size[0]))
mock_np.linalg.norm.side_effect = lambda x: sum(v**2 for v in x)**0.5
mock_np.ndarray = MockArray
sys.modules['numpy'] = mock_np

# 2. Add ml-service to path
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

# 3. Now we can safely import
from core.vectorizer import build_vector

def test_build_vector_empty():
    """Verify that empty input returns a zero vector."""
    res = build_vector([], [])
    assert len(res) == 100
    assert all(v == 0.0 for v in res)

def test_build_vector_basic():
    """Verify standard input vectorization and dimensionality."""
    artists = ["Artist1", "Artist2"]
    weights = [1.0, 2.0]
    res = build_vector(artists, weights, vector_size=10)

    assert len(res) == 10
    # The result should be normalized (L2 norm = 1.0)
    norm = sum(v**2 for v in res)**0.5
    assert abs(norm - 1.0) < 1e-6

def test_build_vector_normalization():
    """Verify that vectors are correctly normalized to unit length."""
    artists = ["A"]
    weights = [5.0]
    res = build_vector(artists, weights, vector_size=10)

    norm = sum(v**2 for v in res)**0.5
    assert abs(norm - 1.0) < 1e-6
    # Only one element should be non-zero and it should be 1.0 after normalization
    non_zero = [v for v in res if abs(v) > 1e-9]
    assert len(non_zero) == 1
    assert abs(non_zero[0] - 1.0) < 1e-6

def test_build_vector_case_insensitivity():
    """Verify that artist names are treated case-insensitively."""
    res1 = build_vector(["Artist"], [1.0], vector_size=10)
    res2 = build_vector(["artist"], [1.0], vector_size=10)
    assert list(res1) == list(res2)

def test_build_vector_consistency():
    """Verify that same input produces same output (deterministic)."""
    res1 = build_vector(["A", "B"], [1.0, 2.0], vector_size=10)
    res2 = build_vector(["A", "B"], [1.0, 2.0], vector_size=10)
    assert list(res1) == list(res2)

def test_build_vector_zero_weights():
    """Verify that input with all zero weights returns a zero vector."""
    res = build_vector(["A", "B"], [0.0, 0.0], vector_size=10)
    assert all(v == 0.0 for v in res)
    assert len(res) == 10
