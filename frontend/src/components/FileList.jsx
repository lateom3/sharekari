import React from 'react';
import { formatBytes } from '../api.js';

export default function FileList({ files, canDelete, onDownload, onDelete }) {
  if (files.length === 0) {
    return (
      <div className="empty-files">
        <p>No files shared yet. Drop one above to get started.</p>
      </div>
    );
  }

  return (
    <ul className="file-list">
      {files.map((file) => (
        <li key={file.id} className="file-row">
          <div className="file-meta">
            <span className="file-name truncate" title={file.name}>{file.name}</span>
            <span className="file-sub">
              {formatBytes(file.sizeBytes)} · {file.downloadCount} download{file.downloadCount === 1 ? '' : 's'}
            </span>
          </div>
          <div className="file-actions">
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={() => onDownload(file)}
            >
              Download
            </button>
            {canDelete && (
              <button
                type="button"
                className="btn btn-ghost btn-sm text-danger"
                onClick={() => onDelete(file)}
                title="Delete file (creator only)"
              >
                Delete
              </button>
            )}
          </div>
        </li>
      ))}
    </ul>
  );
}
