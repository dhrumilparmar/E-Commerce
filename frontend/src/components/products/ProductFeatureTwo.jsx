import React, { useState, useEffect } from 'react';
import { ArrowLeft, Star, ShoppingCart, ShieldCheck, Truck, RotateCcw } from 'lucide-react';

export default function ProductFeatureTwo({ productId, onBack }) {
  const [product, setProduct] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (productId) {
      fetchProductDetail();
    }
  }, [productId]);

  const fetchProductDetail = async () => {
    setLoading(true);
    try {
      const res = await fetch(`http://localhost:8081/api/v1/products/${productId}`);
      if (res.ok) {
        const data = await res.json();
        setProduct(data);
      }
    } catch (err) {
      console.error('Failed to fetch product detail', err);
      // Fallback mock
      setProduct({
        id: productId,
        name: 'Vibrant Nike Air Max Running Shoe',
        brand: 'Nike',
        price: 196.84,
        originalPrice: 275.57,
        color: 'Red',
        productSize: '10',
        description: 'Engineered for supreme comfort and high-energy performance. Features responsive cushioning, breathable mesh upper, and high-traction rubber outsole.',
        rating: 4.7,
        reviewsCount: 128
      });
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="text-center py-20 text-text-secondary">Loading Product Detail (Feature 2)...</div>;
  }

  if (!product) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-12 text-center">
        <p className="text-text-secondary mb-4">Product not found.</p>
        <button onClick={onBack} className="text-accent-primary font-semibold underline">Back to Catalog</button>
      </div>
    );
  }

  return (
    <div className="max-w-5xl mx-auto px-4 py-8">
      <button
        onClick={onBack}
        className="flex items-center gap-2 text-text-secondary hover:text-text-primary mb-6 text-sm font-medium transition"
      >
        <ArrowLeft size={16} /> Back to Catalog
      </button>

      <div className="bg-surface border border-border-default rounded-2xl p-8 shadow-sm grid grid-cols-1 md:grid-cols-2 gap-10">
        {/* Image Showcase */}
        <div className="bg-bg-subtle rounded-xl flex items-center justify-center p-12 relative">
          <span className="absolute top-4 left-4 bg-amber-100 text-amber-800 text-xs font-bold px-3 py-1 rounded-full">
            {product.brand}
          </span>
          <div className="text-8xl">👟</div>
        </div>

        {/* Product Details & Feature Info */}
        <div className="flex flex-col justify-between">
          <div>
            <span className="text-xs font-semibold uppercase tracking-wider text-accent-primary bg-indigo-50 px-2.5 py-1 rounded-full">
              Product Feature Two (GET /api/v1/products/{'{id}'})
            </span>
            <h1 className="text-2xl font-bold text-text-primary mt-3">{product.name}</h1>

            <div className="flex items-center gap-2 mt-2 mb-4">
              <div className="flex items-center gap-1 text-amber-500 font-medium text-sm">
                <Star size={16} className="fill-amber-500" />
                <span>{product.rating || 4.7}</span>
              </div>
              <span className="text-text-muted">({product.reviewsCount || 128} customer reviews)</span>
            </div>

            <div className="flex items-baseline gap-3 mb-6">
              <span className="text-3xl font-extrabold text-text-primary tabular-nums">${product.price}</span>
              {product.originalPrice && (
                <span className="text-lg text-text-muted line-through tabular-nums">${product.originalPrice}</span>
              )}
            </div>

            <p className="text-text-secondary text-sm leading-relaxed mb-6">
              {product.description || 'No description provided.'}
            </p>

            <div className="grid grid-cols-2 gap-4 mb-6 py-4 border-y border-border-default text-sm">
              <div>
                <span className="text-text-muted block">Color</span>
                <span className="font-semibold text-text-primary">{product.color || 'N/A'}</span>
              </div>
              <div>
                <span className="text-text-muted block">Size</span>
                <span className="font-semibold text-text-primary">{product.productSize || product.size || 'N/A'}</span>
              </div>
            </div>
          </div>

          <div className="space-y-4">
            <button
              onClick={() => alert('Added to Cart!')}
              className="w-full flex items-center justify-center gap-2 bg-accent-primary hover:bg-accent-hover text-white py-3.5 rounded-xl font-semibold shadow-md transition active:scale-98"
            >
              <ShoppingCart size={18} /> Add to Cart
            </button>

            <div className="grid grid-cols-3 gap-2 text-center text-xs text-text-muted pt-2">
              <div className="flex flex-col items-center gap-1">
                <Truck size={18} className="text-accent-primary" />
                <span>Free Shipping</span>
              </div>
              <div className="flex flex-col items-center gap-1">
                <ShieldCheck size={18} className="text-accent-primary" />
                <span>2 Year Warranty</span>
              </div>
              <div className="flex flex-col items-center gap-1">
                <RotateCcw size={18} className="text-accent-primary" />
                <span>30-Day Returns</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
