import React, { useState } from 'react';
import { MinusCircle } from 'lucide-react';

export default function InventoryFeatureThree({ onSuccess }) {
  const [formData, setFormData] = useState({ sku: '', quantity: '' });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const res = await fetch('http://localhost:8081/api/v1/inventory/deduct', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('token') || ''}`
        },
        body: JSON.stringify({
          sku: formData.sku,
          quantity: parseInt(formData.quantity, 10)
        })
      });

      if (res.ok) {
        alert('Stock deducted successfully!');
        if (onSuccess) onSuccess();
      } else {
        const errData = await res.json().catch(() => ({}));
        setError(errData.message || 'Failed to deduct stock. Check available quantity.');
      }
    } catch (err) {
      console.error(err);
      setError('Network error connecting to backend.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-xl mx-auto px-4 py-8">
      <span className="text-xs font-semibold uppercase tracking-wider text-accent-primary bg-indigo-50 px-2.5 py-1 rounded-full">
        Inventory Feature Three (POST /api/v1/inventory/deduct)
      </span>
      <h2 className="text-3xl font-extrabold text-text-primary mt-2 mb-6">Deduct Inventory Stock</h2>

      {error && <div className="bg-red-50 text-red-600 p-4 rounded-xl text-sm mb-6">{error}</div>}

      <form onSubmit={handleSubmit} className="bg-surface border border-border-default rounded-2xl p-8 shadow-sm space-y-5">
        <div>
          <label className="block text-sm font-medium text-text-primary mb-2">Product SKU</label>
          <input
            type="text"
            required
            placeholder="e.g. NIKE-AM-01"
            value={formData.sku}
            onChange={(e) => setFormData({ ...formData, sku: e.target.value })}
            className="w-full bg-bg-subtle border border-border-default rounded-xl px-4 py-3 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-accent-primary font-mono"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-text-primary mb-2">Quantity to Deduct</label>
          <input
            type="number"
            required
            placeholder="2"
            value={formData.quantity}
            onChange={(e) => setFormData({ ...formData, quantity: e.target.value })}
            className="w-full bg-bg-subtle border border-border-default rounded-xl px-4 py-3 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-accent-primary"
          />
        </div>

        <button
          type="submit"
          disabled={loading}
          className="w-full flex items-center justify-center gap-2 bg-accent-primary hover:bg-accent-hover text-white py-3.5 rounded-xl font-semibold shadow-md transition"
        >
          <MinusCircle size={18} /> {loading ? 'Deducting Stock...' : 'Deduct Stock'}
        </button>
      </form>
    </div>
  );
}
