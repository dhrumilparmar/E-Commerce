import React, { useState, useEffect } from 'react';
import { ArrowLeft, Folder, Package } from 'lucide-react';

export default function CategoryFeatureTwo({ categoryId, onBack }) {
  const [category, setCategory] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (categoryId) {
      fetchCategoryDetail();
    }
  }, [categoryId]);

  const fetchCategoryDetail = async () => {
    setLoading(true);
    try {
      const res = await fetch(`http://localhost:8081/api/v1/categories/${categoryId}`);
      if (res.ok) {
        const data = await res.json();
        setCategory(data);
      }
    } catch (err) {
      console.log('Using sample category detail fallback.');
      setCategory({
        id: categoryId,
        name: 'Footwear & Sneakers',
        description: 'Running shoes, casual sneakers, and high-performance athletic footwear designed for ultimate comfort and durability.',
        productCount: 42
      });
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="text-center py-20 text-text-secondary">Loading Category Detail (Feature 2)...</div>;
  }

  if (!category) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-12 text-center">
        <p className="text-text-secondary mb-4">Category not found.</p>
        <button onClick={onBack} className="text-accent-primary font-semibold underline">Back to Categories</button>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <button
        onClick={onBack}
        className="flex items-center gap-2 text-text-secondary hover:text-text-primary mb-6 text-sm font-medium transition"
      >
        <ArrowLeft size={16} /> Back to Categories
      </button>

      <div className="bg-surface border border-border-default rounded-2xl p-8 shadow-sm">
        <span className="text-xs font-semibold uppercase tracking-wider text-accent-primary bg-indigo-50 px-2.5 py-1 rounded-full">
          Category Feature Two (GET /api/v1/categories/{'{id}'})
        </span>

        <div className="flex items-center gap-4 mt-6 mb-6">
          <div className="w-16 h-16 rounded-2xl bg-indigo-50 text-accent-primary flex items-center justify-center font-bold text-2xl">
            <Folder size={32} />
          </div>
          <div>
            <h1 className="text-2xl font-bold text-text-primary">{category.name}</h1>
            <p className="text-text-secondary text-sm mt-1 flex items-center gap-2">
              <Package size={14} /> {category.productCount || 42} Products in this category
            </p>
          </div>
        </div>

        <div className="border-t border-border-default pt-6">
          <h3 className="text-sm font-semibold uppercase tracking-wider text-text-secondary mb-2">Description</h3>
          <p className="text-text-primary text-base leading-relaxed">{category.description || 'No description provided.'}</p>
        </div>
      </div>
    </div>
  );
}
