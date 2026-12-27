import React, { useState } from 'react';
import { createRoom, saveOwnerToken } from '../api.js';

const TTL_OPTIONS = [
  { label: '1 hour', value: 1 },
  { label: '6 hours', value: 6 },
  { label: '24 hours', value: 24 },
  { label: '3 days', value: 72 },
  { label: '7 days', value: 168 }
];

export default function HomePage({ onRoomCreated }) {
  const [ttlHours, setTtlHours] = useState(24);
  const [creating, setCreating] = useState(false);
  const [error, setError] = useState('');

  const handleCreate = async () => {
    setError('');
    setCreating(true);
    try {
      const room = await createRoom(ttlHours);
      saveOwnerToken(room.id, room.ownerToken);
      onRoomCreated(room.id);
    } catch (err) {
      setError(err.message || 'Could not create share link.');
    } finally {
      setCreating(false);
    }
  };

  return (
    <section className="hero-card">
      <div className="hero-badge">Zero Sign-Up Required</div>
      <h1 className="hero-title">Share files with a single link.</h1>
      <p className="hero-subtitle">
        Create a temporary drop room. Anyone with the link can upload and download files until it expires.
      </p>

      <div className="ttl-group" role="group" aria-label="Link expiration">
        <span className="ttl-label">Expires after</span>
        <div className="ttl-options">
          {TTL_OPTIONS.map((opt) => (
            <button
              key={opt.value}
              type="button"
              className={`ttl-pill ${ttlHours === opt.value ? 'ttl-pill-active' : ''}`}
              onClick={() => setTtlHours(opt.value)}
            >
              {opt.label}
            </button>
          ))}
        </div>
      </div>

      {error && <p className="alert alert-error">{error}</p>}

      <button
        type="button"
        className="btn btn-primary btn-lg"
        onClick={handleCreate}
        disabled={creating}
      >
        {creating ? 'Creating room...' : 'Create Share Link'}
      </button>

      <div className="feature-grid">
        <div className="feature-item">
          <strong>Private unguessable URLs</strong>
          <span>128-bit random room links, hidden from search engines.</span>
        </div>
        <div className="feature-item">
          <strong>Two-way sharing</strong>
          <span>Anyone with the link can both upload and download.</span>
        </div>
        <div className="feature-item">
          <strong>Auto-expiring storage</strong>
          <span>Files and rooms are cleaned up automatically on expiry.</span>
        </div>
      </div>
    </section>
  );
}
