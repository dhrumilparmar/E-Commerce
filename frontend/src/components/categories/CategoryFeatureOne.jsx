import React, { useState, useEffect } from 'react';
import { Layers, Plus, Eye, Edit, Trash2, Tag, Folder } from 'lucide-react';

const SAMPLE_CATEGORIES = [
  { id: '1', name: 'Footwear & Sneakers', description: 'Running shoes, casual sneakers, and basketball footwear.', productCount: 42 },
  { id: '2', name: 'Apparel & Activewear', description: 'Hoodies, t-shirts, jackets, and athletic performance wear.', productCount: 88 },
  { id: '3', name: 'Accessories & Bags', description: 'Backpacks, caps, socks, and sports gear accessories.', productCount: 35 },
  { id: '4', name: 'Training & Fitness', description: 'Resistance bands, yoga mats, and home gym equipment.', productCount: 19 }
];

export default function CategoryFeatureOne({ onSelectCategory, onNewCategory, onEditCategory, onDeleteCategory }) {
  const [categories, setCategories] = useState(SAMPLE_CATEGORIES);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchCategories();
  }, []);

  const fetchCategories = async () => {
    setLoading(true);
    try {
      const res = await fetch('http://localhost:8081/api/v1/categories');
      if (res.ok) {
        const data = await res.json();
        if (data && data.length > 0) {
          setCategories(data);
        }
      }
    } catch (err) {
      console.log('Using sample categories data.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4 border-b border-slate-200 pb-4">
        <div>
          <span className="text-xs font-semibold uppercase tracking-wider text-accent-primary bg-indigo-50 px-2.5 py-1 rounded-full">
            Category Feature One (GET /api/v1/categories)
          </span>
          <h2 className="text-3xl font-extrabold text-text-primary mt-1">E-Commerce Categories</h2>
          <p className="text-text-secondary text-sm mt-1">Explore and manage product category hierarchy with vibrant cards.</p>
        </div>
        <button
          onClick={onNewCategory}
          className="flex items-center gap-2 bg-accent-primary text-white px-5 py-2.5 rounded-lg font-semibold hover:bg-accent-hover shadow-lg transition transform active:scale-95"
        >
          <Plus size={18} /> Add New Category (Feature 3)
        </button>
      </div>

      {loading ? (
        <div className="text-center py-20 text-text-secondary">Loading categories...</div>
      ) : categories.length === 0 ? (
        <div className="text-center py-20 bg-surface rounded-xl border border-border-default">
          <p className="text-text-secondary">No categories found.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
          {categories.map((c) => (
            <div
              key={c.id}
              className="bg-surface border border-border-default rounded-xl p-6 shadow-sm hover:shadow-md hover:border-border-hover transition flex flex-col justify-between group"
            >
              <div>
                <div className="flex items-center justify-between mb-4">
                  <div className="w-12 h-12 rounded-xl bg-indigo-50 text-accent-primary flex items-center justify-center font-bold">
                    <Folder size={24} />
                  </div>
                  <span className="text-xs bg-bg-subtle text-text-secondary px-2.5 py-1 rounded-full font-medium">
                    {c.productCount || 0} items
                  </span>
                </div>

                <h3 className="font-bold text-text-primary text-lg mb-2 group-hover:text-accent-primary transition">{c.name}</h3>
                <p className="text-text-secondary text-sm line-clamp-3 mb-6">{c.description || 'No description provided.'}</p>
              </div>

              <div className="grid grid-cols-3 gap-2 pt-4 border-t border-border-default">
                <button
                  onClick={() => onSelectCategory(c.id)}
                  className="flex items-center justify-center gap-1 bg-bg-subtle hover:bg-slate-200 text-text-secondary text-xs py-2 rounded-lg font-medium transition"
                  title="View Detail (Feature 2)"
                >
                  <Eye size={14} /> View
                </button>
                <button
                  onClick={() => onEditCategory(c.id)}
                  className="flex items-center justify-center gap-1 bg-indigo-50 hover:bg-indigo-100 text-accent-primary text-xs py-2 rounded-lg font-medium transition"
                  title="Edit Category (Feature 4)"
                >
                  <Edit size={14} /> Edit
                </button>
                <button
                  onClick={() => onDeleteCategory(c.id)}
                  className="flex items-center justify-center gap-1 bg-red-50 hover:bg-red-100 text-red-600 text-xs py-2 rounded-lg font-medium transition"
                  title="Delete Category (Feature 5)"
                >
                  <Trash2 size={14} /> Delete
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
