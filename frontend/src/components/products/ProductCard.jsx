import React from 'react';
import { Star, Eye, Edit, Trash2 } from 'lucide-react';

export default function ProductCard({ product, onSelect, onEdit, onDelete }) {
  return (
    <div className="bg-surface border border-border-default rounded-xl overflow-hidden shadow-sm hover:shadow-md hover:border-border-hover transition flex flex-col group">
      <div className="relative bg-bg-subtle h-48 flex items-center justify-center p-4">
        <span className="absolute top-3 left-3 bg-amber-100 text-amber-800 text-xs font-bold px-2.5 py-0.5 rounded-full">
          {product.brand || 'Featured'}
        </span>
        <div className="text-5xl group-hover:scale-110 transition duration-300">👟</div>
      </div>

      <div className="p-4 flex-1 flex flex-col justify-between">
        <div>
          <h4 className="font-medium text-text-primary line-clamp-2 h-12 text-sm mb-1">{product.name}</h4>
          <div className="flex items-center gap-1 text-xs text-amber-500 font-medium mb-3">
            <Star size={14} className="fill-amber-500" />
            <span>{product.rating || 4.7}</span>
            <span className="text-text-muted">({product.reviewsCount || 128})</span>
          </div>
        </div>

        <div>
          <div className="flex items-baseline justify-between mb-4">
            <div>
              <span className="text-lg font-bold text-text-primary tabular-nums">${product.price}</span>
              {product.originalPrice && (
                <span className="ml-2 text-xs text-text-muted line-through tabular-nums">${product.originalPrice}</span>
              )}
            </div>
            <span className="text-xs bg-indigo-50 text-accent-primary px-2 py-1 rounded font-medium">{product.color || 'Multi'}</span>
          </div>

          <div className="grid grid-cols-3 gap-2 pt-2 border-t border-border-default">
            <button
              onClick={() => onSelect(product.id)}
              className="flex items-center justify-center gap-1 bg-bg-subtle hover:bg-slate-200 text-text-secondary text-xs py-2 rounded-lg font-medium transition"
              title="View Details"
            >
              <Eye size={14} /> View
            </button>
            <button
              onClick={() => onEdit(product.id)}
              className="flex items-center justify-center gap-1 bg-indigo-50 hover:bg-indigo-100 text-accent-primary text-xs py-2 rounded-lg font-medium transition"
              title="Edit Product"
            >
              <Edit size={14} /> Edit
            </button>
            <button
              onClick={() => onDelete(product.id)}
              className="flex items-center justify-center gap-1 bg-red-50 hover:bg-red-100 text-red-600 text-xs py-2 rounded-lg font-medium transition"
              title="Delete Product"
            >
              <Trash2 size={14} /> Delete
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
