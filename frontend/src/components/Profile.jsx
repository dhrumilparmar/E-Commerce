import React, { useState, useEffect } from 'react';

export default function Profile({ token }) {
  const [profile, setProfile] = useState({ name: '', email: '', phoneNumber: '' });
  const [nameInput, setNameInput] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    fetchProfile();
  }, []);

  const fetchProfile = async () => {
    try {
      const res = await fetch('http://localhost:8081/api/v1/users/profile', {
        headers: { 'Authorization': `Bearer ${token}` }
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || 'Failed to fetch profile');
      setProfile(data);
      setNameInput(data.name);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleUpdate = async (e) => {
    e.preventDefault();
    setError('');
    setMessage('');
    try {
      const res = await fetch('http://localhost:8081/api/v1/users/profile', {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ name: nameInput })
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || 'Failed to update profile');
      setProfile(data);
      setMessage('Profile updated successfully!');
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="max-w-md mx-auto bg-surface p-8 rounded-xl border border-slate-200 shadow-sm mt-10">
      <h2 className="text-2xl font-bold text-text-primary mb-6">My Profile</h2>
      {error && <div className="bg-red-50 text-red-600 p-3 rounded-lg mb-4 text-sm">{error}</div>}
      {message && <div className="bg-green-50 text-green-600 p-3 rounded-lg mb-4 text-sm">{message}</div>}
      <div className="space-y-4 mb-6">
        <div>
          <label className="block text-sm font-medium text-text-secondary mb-1">Email (Read-Only)</label>
          <input type="email" value={profile.email} disabled className="w-full px-3 py-2 bg-subtle border border-slate-200 rounded-lg text-slate-500" />
        </div>
        <div>
          <label className="block text-sm font-medium text-text-secondary mb-1">Phone Number (Read-Only)</label>
          <input type="text" value={profile.phoneNumber} disabled className="w-full px-3 py-2 bg-subtle border border-slate-200 rounded-lg text-slate-500" />
        </div>
      </div>
      <form onSubmit={handleUpdate} className="space-y-4">
        <div>
          <label className="block text-sm font-medium text-text-secondary mb-1">Full Name</label>
          <input type="text" value={nameInput} onChange={e => setNameInput(e.target.value)} required
            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-accent-primary" />
        </div>
        <button type="submit" className="w-full bg-accent-primary text-white py-2 rounded-lg font-semibold hover:bg-accent-hover transition">
          Update Profile
        </button>
      </form>
    </div>
  );
}
