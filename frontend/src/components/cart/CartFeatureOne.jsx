import React, { useState, useEffect } from 'react';
import { ShoppingCart, Trash2, Plus, Minus, ArrowRight, ShieldCheck } from 'lucide-react';

const SAMPLE_CART = {
  id: 'cart-123',
  items: [
    { sku: 'NIKE-AM-01', name: 'Vibrant Nike Air Max Running Shoe', price: 196.84, quantity: 2, color: 'Red' },
    { sku: 'ADIDAS-UB-02', name: 'Adidas Ultraboost Performance Sneaker', price: 180.00, quantity: 1, color: 'Black' }
  ],
  subtotal: 573.68,
  shipping: 0.00,
  total: 573.68
};

export default function CartFeatureOne({ onCheckout }) {
  const [cartId, setCartId] = useState('cart-123');
  const [cart, setCart] = useState(SAMPLE_CART);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchCart();
  }, [cartId]);

  const fetchCart = async () => {
    setLoading(true);
    try {
      const res = await fetch(`http://localhost:8081/api/cart/${cartId}`);
      if (res.ok) {
        const data = await res.json();
        if (data && data.items) {
          setCart(data);
        }
      }
    } catch (err) {
      console.log('Using sample cart fallback.');
    } finally {
      setLoading(false);
    }
  };

  const updateQuantity = async (sku, newQty) => {
    if (newQty < 0) return;
    try {
      const res = await fetch(`http://localhost:8081/api/cart/${cartId}/items`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ sku, quantity: newQty })
      });
      if (res.ok) {
        const data = await res.json();
        setCart(data);
      } else {
        // Local state update for mock demo
        setCart(prev => ({
          ...prev,
          items: prev.items.map(item => item.sku === sku ? { ...item, quantity: newQty } : item).filter(item => item.quantity > 0)
        }));
      }
    } catch (err) {
      console.error(err);
    }
  };

  const removeItem = async (sku) => {
    try {
      const res = await fetch(`http://localhost:8081/api/cart/${cartId}/items/${sku}`, {
        method: 'DELETE'
      });
      if (res.ok) {
        const data = await res.json();
        setCart(data);
      } else {
        setCart(prev => ({
          ...prev,
          items: prev.items.filter(item => item.sku !== sku)
        }));
      }
    } catch (err) {
      console.error(err);
    }
  };

  const calculateTotal = () => {
    if (!cart || !cart.items) return 0;
    return cart.items.reduce((sum, item) => sum + (item.price * item.quantity), 0);
  };

  return (
    <div className="max-w-5xl mx-auto px-4 py-8">
      <span className="text-xs font-semibold uppercase tracking-wider text-accent-primary bg-indigo-50 px-2.5 py-1 rounded-full">
        Cart Feature One & Two & Three (GET /api/cart, PUT /items, DELETE /items)
      </span>
      <h2 className="text-3xl font-extrabold text-text-primary mt-2 mb-8">Shopping Cart & Order Summary</h2>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Cart Items List */}
        <div className="lg:col-span-2 space-y-4">
          {loading ? (
            <div className="text-center py-12 text-text-secondary">Loading cart...</div>
          ) : !cart || !cart.items || cart.items.length === 0 ? (
            <div className="bg-surface border border-border-default rounded-2xl p-12 text-center">
              <ShoppingCart size={48} className="mx-auto text-text-muted mb-3" />
              <p className="text-text-secondary font-medium">Your cart is empty.</p>
            </div>
          ) : (
            cart.items.map((item) => (
              <div key={item.sku} className="bg-surface border border-border-default rounded-xl p-5 shadow-sm flex items-center justify-between gap-4">
                <div className="flex items-center gap-4">
                  <div className="w-16 h-16 bg-bg-subtle rounded-xl flex items-center justify-center text-3xl">👟</div>
                  <div>
                    <h4 className="font-semibold text-text-primary text-sm">{item.name}</h4>
                    <span className="text-xs text-text-muted font-mono">SKU: {item.sku}</span>
                    <div className="text-sm font-bold text-accent-primary mt-1 tabular-nums">${item.price}</div>
                  </div>
                </div>

                <div className="flex items-center gap-4">
                  <div className="flex items-center border border-border-default rounded-lg bg-bg-subtle">
                    <button
                      onClick={() => updateQuantity(item.sku, item.quantity - 1)}
                      className="p-1.5 hover:bg-slate-200 text-text-secondary transition rounded-l-lg"
                    >
                      <Minus size={14} />
                    </button>
                    <span className="px-3 text-sm font-semibold tabular-nums">{item.quantity}</span>
                    <button
                      onClick={() => updateQuantity(item.sku, item.quantity + 1)}
                      className="p-1.5 hover:bg-slate-200 text-text-secondary transition rounded-r-lg"
                    >
                      <Plus size={14} />
                    </button>
                  </div>

                  <button
                    onClick={() => removeItem(item.sku)}
                    className="p-2 text-red-500 hover:bg-red-50 rounded-lg transition"
                    title="Remove item"
                  >
                    <Trash2 size={16} />
                  </button>
                </div>
              </div>
            ))
          )}
        </div>

        {/* Order Summary Sidebar */}
        <div className="bg-surface border border-border-default rounded-2xl p-6 shadow-sm h-fit space-y-6">
          <h3 className="text-lg font-bold text-text-primary border-b border-border-default pb-4">Order Summary</h3>

          <div className="space-y-3 text-sm">
            <div className="flex justify-between text-text-secondary">
              <span>Subtotal</span>
              <span className="font-semibold text-text-primary tabular-nums">${calculateTotal().toFixed(2)}</span>
            </div>
            <div className="flex justify-between text-text-secondary">
              <span>Shipping</span>
              <span className="font-semibold text-emerald-600">Free</span>
            </div>
            <div className="border-t border-border-default pt-3 flex justify-between text-base font-extrabold text-text-primary">
              <span>Total</span>
              <span className="tabular-nums">${calculateTotal().toFixed(2)}</span>
            </div>
          </div>

          <button
            onClick={onCheckout}
            className="w-full flex items-center justify-center gap-2 bg-accent-primary hover:bg-accent-hover text-white py-3.5 rounded-xl font-semibold shadow-md transition"
          >
            Proceed to Checkout <ArrowRight size={18} />
          </button>

          <div className="flex items-center justify-center gap-2 text-xs text-text-muted pt-2">
            <ShieldCheck size={16} className="text-accent-primary" />
            <span>Secure Checkout & Payment Guarantee</span>
          </div>
        </div>
      </div>
    </div>
  );
}
