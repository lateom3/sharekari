import React, { useCallback, useEffect, useState } from 'react';
import {
  completeUpload,
  deleteFile,
  formatBytes,
  formatTimeLeft,
  getOwnerToken,
  getRoom,
  reportRoom,
  requestDownloadUrl,
  requestUploadUrl,
  uploadFileWithProgress
} from '../api.js';
import DropZone from '../components/DropZone.jsx';
import FileList from '../components/FileList.jsx';
import QrModal from '../components/QrModal.jsx';

export default function RoomPage({ roomId, onHome }) {
  const [room, setRoom] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [actionError, setActionError] = useState('');
  const [copied, setCopied] = useState(false);
  const [showQr, setShowQr] = useState(false);
  const [uploads, setUploads] = useState([]);
  const [showReport, setShowReport] = useState(false);
  const [reportReason, setReportReason] = useState('');
  const [reportMessage, setReportMessage] = useState('');

  const ownerToken = getOwnerToken(roomId);
  const shareUrl = `${window.location.origin}/r/${roomId}`;

  const loadRoom = useCallback(async () => {
    try {
      const data = await getRoom(roomId);
      setRoom(data);
      setError('');
    } catch (err) {
      setError(err.message || 'Could not load room.');
    } finally {
      setLoading(false);
    }
  }, [roomId]);

  useEffect(() => {
    loadRoom();
  }, [loadRoom]);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(shareUrl);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      window.prompt('Copy this link:', shareUrl);
    }
  };

  const updateUpload = (id, patch) => {
    setUploads((prev) => prev.map((item) => (item.id === id ? { ...item, ...patch } : item)));
  };

  const handleFilesSelected = async (files) => {
    setActionError('');
    for (const file of files) {
      const tempId = `${Date.now()}_${Math.random().toString(36).slice(2, 8)}`;
      setUploads((prev) => [
        { id: tempId, name: file.name, progress: 0, status: 'uploading', error: '' },
        ...prev
      ]);

      try {
        const presign = await requestUploadUrl(roomId, file);
        await uploadFileWithProgress(presign.uploadUrl, file, presign.headers, (progress) => {
          updateUpload(tempId, { progress });
        });
        updateUpload(tempId, { status: 'completing', progress: 100 });
        await completeUpload(roomId, presign.fileId);
        updateUpload(tempId, { status: 'done', progress: 100 });
        await loadRoom();
        setTimeout(() => {
          setUploads((prev) => prev.filter((item) => item.id !== tempId));
        }, 2500);
      } catch (err) {
        updateUpload(tempId, { status: 'error', error: err.message || 'Upload failed' });
      }
    }
  };

  const handleDownload = async (file) => {
    setActionError('');
    try {
      const { downloadUrl } = await requestDownloadUrl(roomId, file.id);
      const link = document.createElement('a');
      link.href = downloadUrl;
      link.download = file.name;
      link.rel = 'noopener';
      document.body.appendChild(link);
      link.click();
      link.remove();
      await loadRoom();
    } catch (err) {
      setActionError(err.message || 'Download failed.');
    }
  };

  const handleDelete = async (file) => {
    if (!ownerToken) return;
    setActionError('');
    try {
      await deleteFile(roomId, file.id, ownerToken);
      await loadRoom();
    } catch (err) {
      setActionError(err.message || 'Could not delete file.');
    }
  };

  const handleReportSubmit = async (e) => {
    e.preventDefault();
    if (!reportReason.trim()) return;
    setReportMessage('');
    try {
      const res = await reportRoom(roomId, reportReason.trim());
      setReportMessage(res.message || 'Report submitted.');
      setReportReason('');
      setShowReport(false);
    } catch (err) {
      setActionError(err.message || 'Failed to send report.');
    }
  };

  if (loading) {
    return (
      <section className="card">
        <p className="muted">Loading room...</p>
      </section>
    );
  }

  if (error || !room) {
    return (
      <section className="card center-card">
        <h2>Link Unavailable</h2>
        <p className="muted">{error || 'This share link does not exist or has expired.'}</p>
        <button type="button" className="btn btn-primary" onClick={onHome}>
          Create a New Link
        </button>
      </section>
    );
  }

  const usedPercent = Math.min(100, Math.round((room.usedBytes / room.maxBytes) * 100));

  return (
    <section className="room-layout">
      <div className="card share-card">
        <div className="share-top">
          <div>
            <h1 className="room-title">Shared Room</h1>
            <p className="room-meta">
              {formatTimeLeft(room.expiresAt)} · {room.files.length} / {room.maxFilesPerRoom} files ·{' '}
              {formatBytes(room.usedBytes)} / {formatBytes(room.maxBytes)}
            </p>
          </div>
          <div className="share-top-actions">
            <button type="button" className="btn btn-secondary btn-sm" onClick={loadRoom}>
              Refresh
            </button>
            <button type="button" className="btn btn-ghost btn-sm" onClick={onHome}>
              New Room
            </button>
          </div>
        </div>

        <div className="usage-bar" aria-label="Room storage usage">
          <div className="usage-fill" style={{ width: `${usedPercent}%` }} />
        </div>

        <div className="link-bar">
          <input type="text" readOnly value={shareUrl} aria-label="Share link" onClick={(e) => e.target.select()} />
          <button type="button" className="btn btn-primary btn-sm" onClick={handleCopy}>
            {copied ? 'Copied!' : 'Copy Link'}
          </button>
          <button type="button" className="btn btn-secondary btn-sm" onClick={() => setShowQr(true)}>
            QR Code
          </button>
        </div>
      </div>

      {actionError && <p className="alert alert-error">{actionError}</p>}
      {reportMessage && <p className="alert alert-success">{reportMessage}</p>}

      <div className="card">
        <DropZone
          maxFileSizeBytes={room.maxFileSizeBytes}
          disabled={room.files.length >= room.maxFilesPerRoom}
          onFilesSelected={handleFilesSelected}
          uploads={uploads}
        />
      </div>

      <div className="card">
        <div className="section-head">
          <h2>Files</h2>
          <span className="muted">{room.files.length} item{room.files.length === 1 ? '' : 's'}</span>
        </div>
        <FileList
          files={room.files}
          canDelete={Boolean(ownerToken)}
          onDownload={handleDownload}
          onDelete={handleDelete}
        />
      </div>

      <div className="card media-teaser">
        <div>
          <strong>MP3 / MP4 Link Import</strong>
          <span className="muted">
            {room.mediaImportEnabled
              ? 'Enabled on this server — worker setup pending.'
              : 'Coming in a future update (disabled by default via feature flag).'}
          </span>
        </div>
        <button
          type="button"
          className="btn btn-ghost btn-sm text-muted"
          onClick={() => setShowReport((v) => !v)}
        >
          Report Abuse
        </button>
      </div>

      {showReport && (
        <form className="card report-form" onSubmit={handleReportSubmit}>
          <label htmlFor="report-reason">Report inappropriate or unlawful content in this room:</label>
          <textarea
            id="report-reason"
            rows={2}
            maxLength={500}
            placeholder="Briefly describe the issue..."
            value={reportReason}
            onChange={(e) => setReportReason(e.target.value)}
            required
          />
          <div className="report-actions">
            <button type="button" className="btn btn-ghost btn-sm" onClick={() => setShowReport(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary btn-sm">
              Submit Report
            </button>
          </div>
        </form>
      )}

      {showQr && <QrModal url={shareUrl} onClose={() => setShowQr(false)} />}
    </section>
  );
}
