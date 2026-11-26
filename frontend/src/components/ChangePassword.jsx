import React, { useState } from 'react';

export default function ChangePassword({ token }) {
  const [form, setForm] = useState({ currentPassword: '', newPassword: '', confirmNewPassword: '' });
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setMessage('');
    try {
      const res = await fetch('http://localhost:8081/api/v1/users/profile/password', {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify(form)
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || 'Failed to change password');
      setMessage(data.message || 'Password changed successfully');
      setForm({ currentPassword: '', newPassword: '', confirmNewPassword: '' });
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="max-w-md mx-auto bg-surface p-8 rounded-xl border border-slate-200 shadow-sm mt-10">
      <h2 className="text-2xl font-bold text-text-primary mb-6">Change Password</h2>
      {error && <div className="bg-red-50 text-red-600 p-3 rounded-lg mb-4 text-sm">{error}</div>}
      {message && <div className="bg-green-50 text-green-600 p-3 rounded-lg mb-4 text-sm">{message}</div>}
      <form onSubmit={handleSubmit} className="space-y-4">
        <div>
          <label className="block text-sm font-medium text-text-secondary mb-1">Current Password</label>
          <input type="password" value={form.currentPassword} onChange={e => setForm({...form, currentPassword: e.target.value})} required
            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-accent-primary" />
        </div>
        <div>
          <label className="block text-sm font-medium text-text-secondary mb-1">New Password</label>
          <input type="password" value={form.newPassword} onChange={e => setForm({...form, newPassword: e.target.value})} required
            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-accent-primary" />
        </div>
        <div>
          <label className="block text-sm font-medium text-text-secondary mb-1">Confirm New Password</label>
          <input type="password" value={form.confirmNewPassword} onChange={e => setForm({...form, confirmNewPassword: e.target.value})} required
            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-accent-primary" />
        </div>
        <button type="submit" className="w-full bg-accent-primary text-white py-2 rounded-lg font-semibold hover:bg-accent-hover transition">
          Change Password
        </button>
      </form>
    </div>
  );
}
