import React, { useState } from 'react';
import Login from './components/Login';
import Register from './components/Register';
import Profile from './components/Profile';
import ChangePassword from './components/ChangePassword';

import ProductFeatureOne from './components/products/ProductFeatureOne';
import ProductFeatureTwo from './components/products/ProductFeatureTwo';
import ProductFeatureThree from './components/products/ProductFeatureThree';
import ProductFeatureFour from './components/products/ProductFeatureFour';
import ProductFeatureFive from './components/products/ProductFeatureFive';

import CategoryFeatureOne from './components/categories/CategoryFeatureOne';
import CategoryFeatureTwo from './components/categories/CategoryFeatureTwo';
import CategoryFeatureThree from './components/categories/CategoryFeatureThree';
import CategoryFeatureFour from './components/categories/CategoryFeatureFour';
import CategoryFeatureFive from './components/categories/CategoryFeatureFive';

import InventoryFeatureOne from './components/inventory/InventoryFeatureOne';
import InventoryFeatureTwo from './components/inventory/InventoryFeatureTwo';
import InventoryFeatureThree from './components/inventory/InventoryFeatureThree';
import InventoryFeatureFour from './components/inventory/InventoryFeatureFour';

import CartFeatureOne from './components/cart/CartFeatureOne';
import CartFeatureTwo from './components/cart/CartFeatureTwo';

export default function App() {
  const [token, setToken] = useState(localStorage.getItem('token') || '');
  const [currentTab, setCurrentTab] = useState('products'); // 'products' | 'categories' | 'inventory' | ...
  const [selectedProductId, setSelectedProductId] = useState(null);
  const [selectedCategoryId, setSelectedCategoryId] = useState(null);

  const handleLogout = () => {
    localStorage.removeItem('token');
    setToken('');
    setCurrentTab('login');
  };

  return (
    <div className="min-h-screen bg-canvas text-text-primary">
      <header className="h-16 bg-surface border-b border-slate-200 px-6 flex items-center justify-between sticky top-0 z-50">
        <div className="flex items-center gap-6">
          <h1 className="text-xl font-bold text-accent-primary cursor-pointer" onClick={() => setCurrentTab('products')}>E-Commerce Platform</h1>
          <nav className="hidden md:flex items-center space-x-2">
            <button
              onClick={() => setCurrentTab('products')}
              className={`px-3 py-1.5 rounded-lg text-sm font-medium transition ${currentTab.startsWith('product') ? 'bg-indigo-50 text-accent-primary' : 'text-text-secondary hover:text-text-primary'}`}
            >
              Products
            </button>
            <button
              onClick={() => setCurrentTab('categories')}
              className={`px-3 py-1.5 rounded-lg text-sm font-medium transition ${currentTab.startsWith('category') ? 'bg-indigo-50 text-accent-primary' : 'text-text-secondary hover:text-text-primary'}`}
            >
              Categories
            </button>
            <button
              onClick={() => setCurrentTab('inventory')}
              className={`px-3 py-1.5 rounded-lg text-sm font-medium transition ${currentTab.startsWith('inventory') ? 'bg-indigo-50 text-accent-primary' : 'text-text-secondary hover:text-text-primary'}`}
            >
              Inventory
            </button>
            <button
              onClick={() => setCurrentTab('cart')}
              className={`px-3 py-1.5 rounded-lg text-sm font-medium transition ${currentTab.startsWith('cart') ? 'bg-indigo-50 text-accent-primary' : 'text-text-secondary hover:text-text-primary'}`}
            >
              Cart & Checkout
            </button>
          </nav>
        </div>

        {token ? (
          <nav className="flex items-center space-x-3">
            <button onClick={() => setCurrentTab('profile')} className={`text-sm font-medium px-3 py-1.5 rounded-lg ${currentTab === 'profile' ? 'bg-indigo-50 text-accent-primary' : 'text-text-secondary hover:text-text-primary'}`}>Profile</button>
            <button onClick={() => setCurrentTab('password')} className={`text-sm font-medium px-3 py-1.5 rounded-lg ${currentTab === 'password' ? 'bg-indigo-50 text-accent-primary' : 'text-text-secondary hover:text-text-primary'}`}>Security</button>
            <button onClick={handleLogout} className="bg-red-50 text-red-600 px-3 py-1.5 rounded-lg text-sm font-medium hover:bg-red-100 transition">Logout</button>
          </nav>
        ) : (
          <nav className="flex space-x-2">
            <button onClick={() => setCurrentTab('login')} className={`text-sm font-medium px-3 py-1.5 rounded-lg ${currentTab === 'login' ? 'bg-indigo-50 text-accent-primary' : 'text-text-secondary'}`}>Login</button>
            <button onClick={() => setCurrentTab('register')} className={`text-sm font-medium px-3 py-1.5 rounded-lg ${currentTab === 'register' ? 'bg-indigo-50 text-accent-primary' : 'text-text-secondary'}`}>Register</button>
          </nav>
        )}
      </header>

      <main className="pb-12">
        {/* Product Screens */}
        {currentTab === 'products' && (
          <ProductFeatureOne
            onSelectProduct={(id) => { setSelectedProductId(id); setCurrentTab('product-detail'); }}
            onNewProduct={() => setCurrentTab('product-create')}
            onEditProduct={(id) => { setSelectedProductId(id); setCurrentTab('product-update'); }}
            onDeleteProduct={(id) => { setSelectedProductId(id); setCurrentTab('product-delete'); }}
          />
        )}
        {currentTab === 'product-detail' && <ProductFeatureTwo productId={selectedProductId} onBack={() => setCurrentTab('products')} />}
        {currentTab === 'product-create' && <ProductFeatureThree onBack={() => setCurrentTab('products')} onSuccess={() => setCurrentTab('products')} />}
        {currentTab === 'product-update' && <ProductFeatureFour productId={selectedProductId} onBack={() => setCurrentTab('products')} onSuccess={() => setCurrentTab('products')} />}
        {currentTab === 'product-delete' && <ProductFeatureFive productId={selectedProductId} onBack={() => setCurrentTab('products')} onSuccess={() => setCurrentTab('products')} />}

        {/* Category Screens */}
        {currentTab === 'categories' && (
          <CategoryFeatureOne
            onSelectCategory={(id) => { setSelectedCategoryId(id); setCurrentTab('category-detail'); }}
            onNewCategory={() => setCurrentTab('category-create')}
            onEditCategory={(id) => { setSelectedCategoryId(id); setCurrentTab('category-update'); }}
            onDeleteCategory={(id) => { setSelectedCategoryId(id); setCurrentTab('category-delete'); }}
          />
        )}
        {currentTab === 'category-detail' && <CategoryFeatureTwo categoryId={selectedCategoryId} onBack={() => setCurrentTab('categories')} />}
        {currentTab === 'category-create' && <CategoryFeatureThree onBack={() => setCurrentTab('categories')} onSuccess={() => setCurrentTab('categories')} />}
        {currentTab === 'category-update' && <CategoryFeatureFour categoryId={selectedCategoryId} onBack={() => setCurrentTab('categories')} onSuccess={() => setCurrentTab('categories')} />}
        {currentTab === 'category-delete' && <CategoryFeatureFive categoryId={selectedCategoryId} onBack={() => setCurrentTab('categories')} onSuccess={() => setCurrentTab('categories')} />}

        {/* Inventory Screens */}
        {currentTab === 'inventory' && (
          <div className="max-w-5xl mx-auto px-4 py-8 space-y-12">
            <InventoryFeatureOne />
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 pt-6 border-t border-border-default">
              <div className="bg-surface border border-border-default rounded-xl p-6 shadow-sm flex flex-col justify-between">
                <div>
                  <h3 className="font-bold text-lg mb-2">Initialize / Update Stock</h3>
                  <p className="text-text-secondary text-sm mb-4">Set or update inventory quantity for a given SKU (Admin).</p>
                </div>
                <button
                  onClick={() => setCurrentTab('inventory-create')}
                  className="w-full bg-accent-primary text-white py-2.5 rounded-lg font-medium hover:bg-accent-hover transition"
                >
                  Open Feature 2
                </button>
              </div>
              <div className="bg-surface border border-border-default rounded-xl p-6 shadow-sm flex flex-col justify-between">
                <div>
                  <h3 className="font-bold text-lg mb-2">Deduct Stock</h3>
                  <p className="text-text-secondary text-sm mb-4">Deduct stock quantity upon order checkout.</p>
                </div>
                <button
                  onClick={() => setCurrentTab('inventory-deduct')}
                  className="w-full bg-accent-primary text-white py-2.5 rounded-lg font-medium hover:bg-accent-hover transition"
                >
                  Open Feature 3
                </button>
              </div>
              <div className="bg-surface border border-border-default rounded-xl p-6 shadow-sm flex flex-col justify-between">
                <div>
                  <h3 className="font-bold text-lg mb-2">Revert Stock</h3>
                  <p className="text-text-secondary text-sm mb-4">Revert stock quantity on order cancellation or return.</p>
                </div>
                <button
                  onClick={() => setCurrentTab('inventory-revert')}
                  className="w-full bg-accent-primary text-white py-2.5 rounded-lg font-medium hover:bg-accent-hover transition"
                >
                  Open Feature 4
                </button>
              </div>
            </div>
          </div>
        )}
        {currentTab === 'inventory-create' && <InventoryFeatureTwo onBack={() => setCurrentTab('inventory')} onSuccess={() => setCurrentTab('inventory')} />}
        {currentTab === 'inventory-deduct' && <InventoryFeatureThree onBack={() => setCurrentTab('inventory')} onSuccess={() => setCurrentTab('inventory')} />}
        {currentTab === 'inventory-revert' && <InventoryFeatureFour onBack={() => setCurrentTab('inventory')} onSuccess={() => setCurrentTab('inventory')} />}

        {/* Cart Screens */}
        {currentTab === 'cart' && <CartFeatureOne onCheckout={() => setCurrentTab('cart-checkout')} />}
        {currentTab === 'cart-checkout' && <CartFeatureTwo onBack={() => setCurrentTab('cart')} />}

        {/* Auth Screens */}
        {currentTab === 'login' && (
          <div className="p-6 max-w-md mx-auto mt-12">
            <Login onLoginSuccess={(t) => { setToken(t); setCurrentTab('products'); }} onSwitchToRegister={() => setCurrentTab('register')} />
          </div>
        )}
        {currentTab === 'register' && (
          <div className="p-6 max-w-md mx-auto mt-12">
            <Register onSwitchToLogin={() => setCurrentTab('login')} />
          </div>
        )}
        {currentTab === 'profile' && token && (
          <div className="p-6 max-w-xl mx-auto mt-12">
            <Profile token={token} />
          </div>
        )}
        {currentTab === 'password' && token && (
          <div className="p-6 max-w-xl mx-auto mt-12">
            <ChangePassword token={token} />
          </div>
        )}
      </main>
    </div>
  );
}
