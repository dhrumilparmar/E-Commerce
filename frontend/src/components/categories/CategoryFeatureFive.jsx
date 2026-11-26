import React, { useState, useEffect } from 'react';
import { ArrowLeft, Trash2, AlertTriangle } from 'lucide-react';

export default function CategoryFeatureFive({ categoryId, onBack, onSuccess }) {
  const [category, setCategory] = useState(null);
  const [loading, setLoading] = useState(true);
  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (categoryId) {
      fetchCategory();
    }
  }, [categoryId]);

  const fetchCategory = async () => {
    try {
      const res = await fetch(`http://localhost:8081/api/v1/categories/${categoryId}`);
      if (res.ok) {
        const data = await res.json();
        setCategory(data);
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async () => {
    if (!window.confirm('Are you sure you want to delete this category?')) return;
    setDeleting(true);
    setError('');

    try {
      const res = await fetch(`http://localhost:8081/api/v1/categories/${categoryId}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token') || ''}`
        }
      });

      if (res.ok || res.status === 204) {
        alert('Category deleted successfully!');
        if (onSuccess) onSuccess();
      } else {
        const errData = await res.json().catch(() => ({}));
        setError(errData.message || 'Failed to delete category. Ensure you have Admin role.');
      }
    } catch (err) {
      console.error(err);
      setError('Network error connecting to backend.');
    } finally {
      setDeleting(false);
    }
  };

  if (loading) {
    return <div className="text-center py-20 text-text-secondary">Loading Category for Deletion (Feature 5)...</div>;
  }

  return (
    <div className="max-w-xl mx-auto px-4 py-12">
      <button
        onClick={onBack}
        className="flex items-center gap-2 text-text-secondary hover:text-text-primary mb-6 text-sm font-medium transition"
      >
        <ArrowLeft size={16} /> Back to Categories
      </button>

      <div className="bg-surface border border-red-200 rounded-2xl p-8 shadow-sm text-center">
        <span className="text-xs font-semibold uppercase tracking-wider text-red-600 bg-red-50 px-2.5 py-1 rounded-full">
          Category Feature Five (DELETE /api/v1/categories/{'{id}'})
        </span>

        <div className="my-6 flex justify-center text-red-500">
          <AlertTriangle size={48} />
        </div>

        <h1 className="text-2xl font-bold text-text-primary mb-2">Delete Category</h1>
        <p className="text-text-secondary text-sm mb-6">
          You are about to permanently delete category <strong className="text-text-primary">{category?.name || categoryId}</strong>. This action cannot be undone.
        </p>

        {error && <div className="bg-red-50 text-red-600 p-4 rounded-xl text-sm mb-6 text-left">{error}</div>}

        <div className="flex gap-4">
          <button
            onClick={onBack}
            className="w-1/2 bg-bg-subtle hover:bg-slate-200 text-text-secondary py-3 rounded-xl font-semibold transition"
          >
            Cancel
          </button>
          <button
            onClick={handleDelete}
            disabled={deleting}
            className="w-1/2 flex items-center justify-center gap-2 bg-red-600 hover:bg-red-700 text-white py-3 rounded-xl font-semibold shadow-md transition"
          >
            <Trash2 size={18} /> {deleting ? 'Deleting...' : 'Confirm Delete'}
          </button>
        </div>
      </div>
    </div>
  );
}
