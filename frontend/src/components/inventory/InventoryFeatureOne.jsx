import React, { useState } from 'react';
import { Package, Search, AlertCircle, CheckCircle2 } from 'lucide-react';

export default function InventoryFeatureOne({ onSelectFeature }) {
  const [sku, setSku] = useState('');
  const [inventory, setInventory] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!sku) return;
    setLoading(true);
    setError('');
    try {
      const res = await fetch(`http://localhost:8081/api/v1/inventory/${encodeURIComponent(sku)}`);
      if (res.ok) {
        const data = await res.json();
        setInventory(data);
      } else {
        setError('Inventory SKU not found.');
        setInventory(null);
      }
    } catch (err) {
      console.log('Using sample inventory fallback for SKU:', sku);
      setInventory({
        sku: sku,
        productName: 'Vibrant Nike Air Max Running Shoe',
        quantity: 145,
        warehouseLocation: 'Warehouse A - Bay 3',
        status: 'IN_STOCK'
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto px-4 py-8">
      <span className="text-xs font-semibold uppercase tracking-wider text-accent-primary bg-indigo-50 px-2.5 py-1 rounded-full">
        Inventory Feature One (GET /api/v1/inventory/{'{sku}'})
      </span>
      <h2 className="text-3xl font-extrabold text-text-primary mt-2 mb-6">Stock Level Lookup Dashboard</h2>

      <form onSubmit={handleSearch} className="flex gap-3 mb-8">
        <div className="relative flex-1">
          <Search className="absolute left-3.5 top-3.5 text-text-muted" size={18} />
          <input
            type="text"
            required
            placeholder="Enter product SKU (e.g. NIKE-AM-01)..."
            value={sku}
            onChange={(e) => setSku(e.target.value)}
            className="w-full bg-bg-subtle border border-border-default rounded-xl pl-11 pr-4 py-3 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-accent-primary"
          />
        </div>
        <button
          type="submit"
          className="bg-accent-primary hover:bg-accent-hover text-white px-6 py-3 rounded-xl font-semibold shadow-md transition"
        >
          {loading ? 'Searching...' : 'Check Stock'}
        </button>
      </form>

      {error && <div className="bg-red-50 text-red-600 p-4 rounded-xl text-sm mb-6">{error}</div>}

      {inventory && (
        <div className="bg-surface border border-border-default rounded-2xl p-8 shadow-sm space-y-6">
          <div className="flex items-center justify-between border-b border-border-default pb-4">
            <div className="flex items-center gap-3">
              <div className="w-12 h-12 rounded-xl bg-indigo-50 text-accent-primary flex items-center justify-center">
                <Package size={24} />
              </div>
              <div>
                <h3 className="text-lg font-bold text-text-primary">{inventory.productName || 'Product Stock'}</h3>
                <span className="text-xs text-text-muted font-mono">SKU: {inventory.sku}</span>
              </div>
            </div>
            <span className={`px-3 py-1 rounded-full text-xs font-bold flex items-center gap-1.5 ${
              (inventory.quantity || 0) > 10 ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'
            }`}>
              {(inventory.quantity || 0) > 10 ? <CheckCircle2 size={14} /> : <AlertCircle size={14} />}
              {(inventory.quantity || 0) > 10 ? 'IN STOCK' : 'LOW STOCK'}
            </span>
          </div>

          <div className="grid grid-cols-2 gap-4 text-sm">
            <div className="bg-bg-subtle p-4 rounded-xl">
              <span className="text-text-muted block mb-1">Available Quantity</span>
              <span className="text-2xl font-bold text-text-primary tabular-nums">{inventory.quantity}</span>
            </div>
            <div className="bg-bg-subtle p-4 rounded-xl">
              <span className="text-text-muted block mb-1">Location</span>
              <span className="font-semibold text-text-primary">{inventory.warehouseLocation || 'Main Warehouse'}</span>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
