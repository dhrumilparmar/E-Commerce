import React, { useState } from 'react';

export default function Register({ onSwitchToLogin }) {
  const [form, setForm] = useState({ name: '', email: '', phoneNumber: '', password: '', confirmPassword: '' });
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setMessage('');
    try {
      const res = await fetch('http://localhost:8081/api/v1/users/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form)
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || 'Registration failed');
      setMessage('Registration successful! You can now log in.');
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="max-w-md mx-auto bg-surface p-8 rounded-xl border border-slate-200 shadow-sm mt-10">
      <h2 className="text-2xl font-bold text-text-primary mb-6">Create Account</h2>
      {error && <div className="bg-red-50 text-red-600 p-3 rounded-lg mb-4 text-sm">{error}</div>}
      {message && <div className="bg-green-50 text-green-600 p-3 rounded-lg mb-4 text-sm">{message}</div>}
      <form onSubmit={handleSubmit} className="space-y-4">
        <div>
          <label className="block text-sm font-medium text-text-secondary mb-1">Full Name</label>
          <input type="text" value={form.name} onChange={e => setForm({...form, name: e.target.value})} required
            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-accent-primary" />
        </div>
        <div>
          <label className="block text-sm font-medium text-text-secondary mb-1">Email</label>
          <input type="email" value={form.email} onChange={e => setForm({...form, email: e.target.value})} required
            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-accent-primary" />
        </div>
        <div>
          <label className="block text-sm font-medium text-text-secondary mb-1">Phone Number</label>
          <input type="text" value={form.phoneNumber} onChange={e => setForm({...form, phoneNumber: e.target.value})} required
            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-accent-primary" />
        </div>
        <div>
          <label className="block text-sm font-medium text-text-secondary mb-1">Password</label>
          <input type="password" value={form.password} onChange={e => setForm({...form, password: e.target.value})} required
            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-accent-primary" />
        </div>
        <div>
          <label className="block text-sm font-medium text-text-secondary mb-1">Confirm Password</label>
          <input type="password" value={form.confirmPassword} onChange={e => setForm({...form, confirmPassword: e.target.value})} required
            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-accent-primary" />
        </div>
        <button type="submit" className="w-full bg-accent-primary text-black py-2 rounded-lg font-semibold hover:bg-accent-hover transition">
          Register
        </button>
      </form>
      <p className="mt-4 text-center text-sm text-text-secondary">
        Already have an account? <button onClick={onSwitchToLogin} className="text-accent-primary font-medium hover:underline">Login</button>
      </p>
    </div>
  );
}
