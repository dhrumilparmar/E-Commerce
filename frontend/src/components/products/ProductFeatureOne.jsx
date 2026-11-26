import React, { useState, useEffect } from 'react';
import { Search, Filter, Plus } from 'lucide-react';
import ProductCard from './ProductCard';

const SAMPLE_PRODUCTS = [
  { id: '1', name: 'Vibrant Nike Air Max Running Shoe', brand: 'Nike', price: 196.84, originalPrice: 275.57, color: 'Red', productSize: '10', rating: 4.7, reviewsCount: 128, description: 'Engineered for supreme comfort and high-energy performance with breathable mesh.' },
  { id: '2', name: 'Adidas Ultraboost Performance Sneaker', brand: 'Adidas', price: 180.00, originalPrice: 220.00, color: 'Black', productSize: '9.5', rating: 4.8, reviewsCount: 94, description: 'Responsive boost cushioning with Primeknit upper for adaptive support.' },
  { id: '3', name: 'Puma RS-X Reinvent Retro Sneaker', brand: 'Puma', price: 110.50, originalPrice: 150.00, color: 'White', productSize: '10', rating: 4.5, reviewsCount: 62, description: 'Bold color blocking and retro-futuristic silhouette for standout streetwear style.' },
  { id: '4', name: 'New Balance 574 Core Classic', brand: 'New Balance', price: 89.99, originalPrice: 100.00, color: 'Grey', productSize: '9', rating: 4.6, reviewsCount: 210, description: 'Iconic everyday sneaker combining cushioning and premium suede/mesh materials.' },
  { id: '5', name: 'Under Armour HOVR Phantom 3', brand: 'Under Armour', price: 140.00, originalPrice: 160.00, color: 'Blue', productSize: '10.5', rating: 4.4, reviewsCount: 51, description: 'Zero gravity feel and energy return with UA IntelliKnit upper.' },
  { id: '6', name: 'Reebok Classic Leather Vintage', brand: 'Reebok', price: 75.00, originalPrice: 90.00, color: 'White', productSize: '8.5', rating: 4.3, reviewsCount: 88, description: 'Timeless clean leather design built for casual comfort and everyday wear.' },
  { id: '7', name: 'Jordan Stay Loyal 2 Basketball Shoe', brand: 'Jordan', price: 115.00, originalPrice: 135.00, color: 'Red', productSize: '11', rating: 4.9, reviewsCount: 142, description: 'Inspired by generations of Air Jordan legacy with Max Air cushioning in the heel.' },
  { id: '8', name: 'Vans Old Skool Skate Shoe', brand: 'Vans', price: 70.00, originalPrice: 75.00, color: 'Black', productSize: '9', rating: 4.7, reviewsCount: 315, description: 'The legendary sidestripe skate shoe with durable suede and canvas uppers.' }
];

export default function ProductFeatureOne({ onSelectProduct, onNewProduct, onEditProduct, onDeleteProduct }) {
  const [products, setProducts] = useState(SAMPLE_PRODUCTS);
  const [loading, setLoading] = useState(true);
  const [searchBrand, setSearchBrand] = useState('');
  const [selectedColor, setSelectedColor] = useState('');
  const [minPrice, setMinPrice] = useState('');
  const [maxPrice, setMaxPrice] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);

  useEffect(() => {
    fetchProducts();
  }, [page, searchBrand, selectedColor, minPrice, maxPrice]);

  const fetchProducts = async () => {
    setLoading(true);
    try {
      let url = `http://localhost:8081/api/v1/products?page=${page}&size=12`;
      if (searchBrand) url += `&brand=${encodeURIComponent(searchBrand)}`;
      if (selectedColor) url += `&color=${encodeURIComponent(selectedColor)}`;
      if (minPrice) url += `&minPrice=${minPrice}`;
      if (maxPrice) url += `&maxPrice=${maxPrice}`;

      const res = await fetch(url);
      if (res.ok) {
        const data = await res.json();
        const fetched = data.content || data.products || [];
        setProducts(fetched.length > 0 ? fetched : SAMPLE_PRODUCTS);
        setTotalPages(data.totalPages || 1);
      } else {
        setProducts(SAMPLE_PRODUCTS);
      }
    } catch (err) {
      console.log('Using sample products data.');
      setProducts(SAMPLE_PRODUCTS);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      {/* Header & Feature Title */}
      <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4 border-b border-slate-200 pb-4">
        <div>
          <span className="text-xs font-semibold uppercase tracking-wider text-accent-primary bg-indigo-50 px-2.5 py-1 rounded-full">Product Feature One (GET /api/v1/products)</span>
          <h2 className="text-3xl font-extrabold text-text-primary mt-1">E-Commerce Vibrant Catalog</h2>
          <p className="text-text-secondary text-sm mt-1">Dynamic product catalog fetched from database and rendered via a reusable template card.</p>
        </div>
        <button
          onClick={onNewProduct}
          className="flex items-center gap-2 bg-accent-primary text-white px-5 py-2.5 rounded-lg font-semibold hover:bg-accent-hover shadow-lg transition transform active:scale-95"
        >
          <Plus size={18} /> Add New Product (Feature 3)
        </button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-4 gap-8">
        {/* Left Filter Sidebar */}
        <div className="bg-surface border border-border-default rounded-xl p-5 shadow-sm space-y-6 h-fit">
          <div className="flex items-center justify-between border-b border-border-default pb-3">
            <h3 className="text-sm font-semibold uppercase tracking-wider text-text-secondary flex items-center gap-2">
              <Filter size={16} /> Filters
            </h3>
            <button
              onClick={() => { setSearchBrand(''); setSelectedColor(''); setMinPrice(''); setMaxPrice(''); }}
              className="text-xs text-text-muted hover:text-accent-primary transition"
            >
              Reset All
            </button>
          </div>

          {/* Brand Filter */}
          <div>
            <label className="block text-sm font-medium text-text-primary mb-2">Brand</label>
            <input
              type="text"
              placeholder="Filter brand (e.g. Nike)..."
              value={searchBrand}
              onChange={(e) => setSearchBrand(e.target.value)}
              className="w-full bg-bg-subtle border border-border-default rounded-lg px-3 py-2 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-accent-primary"
            />
          </div>

          {/* Color Filter */}
          <div>
            <label className="block text-sm font-medium text-text-primary mb-2">Color</label>
            <select
              value={selectedColor}
              onChange={(e) => setSelectedColor(e.target.value)}
              className="w-full bg-bg-subtle border border-border-default rounded-lg px-3 py-2 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-accent-primary"
            >
              <option value="">All Colors</option>
              <option value="Red">Red</option>
              <option value="Black">Black</option>
              <option value="White">White</option>
              <option value="Grey">Grey</option>
              <option value="Blue">Blue</option>
            </select>
          </div>

          {/* Price Range Filter */}
          <div>
            <label className="block text-sm font-medium text-text-primary mb-2">Price Range ($)</label>
            <div className="flex items-center gap-2">
              <input
                type="number"
                placeholder="Min"
                value={minPrice}
                onChange={(e) => setMinPrice(e.target.value)}
                className="w-1/2 bg-bg-subtle border border-border-default rounded-lg px-3 py-2 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-accent-primary"
              />
              <span className="text-text-muted">—</span>
              <input
                type="number"
                placeholder="Max"
                value={maxPrice}
                onChange={(e) => setMaxPrice(e.target.value)}
                className="w-1/2 bg-bg-subtle border border-border-default rounded-lg px-3 py-2 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-accent-primary"
              />
            </div>
          </div>
        </div>

        {/* Product Grid Area - Automatically aligns any number of products (1 to 100+) */}
        <div className="lg:col-span-3">
          {loading ? (
            <div className="text-center py-20 text-text-secondary">Loading vibrant product catalog...</div>
          ) : products.length === 0 ? (
            <div className="text-center py-20 bg-surface rounded-xl border border-border-default">
              <p className="text-text-secondary">No products found matching filters.</p>
            </div>
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-6">
              {products.map((p) => (
                <ProductCard
                  key={p.id}
                  product={p}
                  onSelect={onSelectProduct}
                  onEdit={onEditProduct}
                  onDelete={onDeleteProduct}
                />
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
