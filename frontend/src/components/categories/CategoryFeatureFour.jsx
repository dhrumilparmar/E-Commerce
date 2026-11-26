import React, { useState, useEffect } from 'react';
import { ArrowLeft, Save } from 'lucide-react';

export default function CategoryFeatureFour({ categoryId, onBack, onSuccess }) {
  const [formData, setFormData] = useState({ name: '', description: '' });
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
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
        setFormData({
          name: data.name || '',
          description: data.description || ''
        });
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');

    try {
      const res = await fetch(`http://localhost:8081/api/v1/categories/${categoryId}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('token') || ''}`
        },
        body: JSON.stringify(formData)
      });

      if (res.ok) {
        alert('Category updated successfully!');
        if (onSuccess) onSuccess();
      } else {
        const errData = await res.json().catch(() => ({}));
        setError(errData.message || 'Failed to update category. Ensure you have Admin role.');
      }
    } catch (err) {
      console.error(err);
      setError('Network error connecting to backend.');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return <div className="text-center py-20 text-text-secondary">Loading Category for Update (Feature 4)...</div>;
  }

  return (
    <div className="max-w-xl mx-auto px-4 py-8">
      <button
        onClick={onBack}
        className="flex items-center gap-2 text-text-secondary hover:text-text-primary mb-6 text-sm font-medium transition"
      >
        <ArrowLeft size={16} /> Back to Categories
      </button>

      <div className="bg-surface border border-border-default rounded-2xl p-8 shadow-sm">
        <span className="text-xs font-semibold uppercase tracking-wider text-accent-primary bg-indigo-50 px-2.5 py-1 rounded-full">
          Category Feature Four (PUT /api/v1/categories/{'{id}'})
        </span>
        <h1 className="text-2xl font-bold text-text-primary mt-3 mb-6">Update Category (Admin)</h1>

        {error && <div className="bg-red-50 text-red-600 p-4 rounded-xl text-sm mb-6">{error}</div>}

        <form onSubmit={handleSubmit} className="space-y-5">
          <div>
            <label className="block text-sm font-medium text-text-primary mb-2">Category Name</label>
            <input
              type="text"
              required
              value={formData.name}
              onChange={(e) => setFormData({ ...formData, name: e.target.value })}
              className="w-full bg-bg-subtle border border-border-default rounded-xl px-4 py-3 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-accent-primary"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-text-primary mb-2">Description</label>
            <textarea
              rows={4}
              value={formData.description}
              onChange={(e) => setFormData({ ...formData, description: e.target.value })}
              className="w-full bg-bg-subtle border border-border-default rounded-xl px-4 py-3 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-accent-primary"
            />
          </div>

          <button
            type="submit"
            disabled={submitting}
            className="w-full flex items-center justify-center gap-2 bg-accent-primary hover:bg-accent-hover text-white py-3.5 rounded-xl font-semibold shadow-md transition"
          >
            <Save size={18} /> {submitting ? 'Updating...' : 'Save Changes'}
          </button>
        </form>
      </div>
    </div>
  );
}
