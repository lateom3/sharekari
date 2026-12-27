import React, { useRef, useState } from 'react';
import { formatBytes } from '../api.js';

export default function DropZone({ maxFileSizeBytes, disabled, onFilesSelected, uploads }) {
  const inputRef = useRef(null);
  const [dragging, setDragging] = useState(false);

  const handleFiles = (fileList) => {
    if (!fileList || fileList.length === 0 || disabled) return;
    onFilesSelected(Array.from(fileList));
    if (inputRef.current) inputRef.current.value = '';
  };

  return (
    <div className="dropzone-wrapper">
      <div
        className={`dropzone ${dragging ? 'dropzone-active' : ''} ${disabled ? 'dropzone-disabled' : ''}`}
        onDragOver={(e) => {
          e.preventDefault();
          if (!disabled) setDragging(true);
        }}
        onDragLeave={() => setDragging(false)}
        onDrop={(e) => {
          e.preventDefault();
          setDragging(false);
          handleFiles(e.dataTransfer.files);
        }}
        onClick={() => !disabled && inputRef.current?.click()}
        role="button"
        tabIndex={0}
        onKeyDown={(e) => {
          if ((e.key === 'Enter' || e.key === ' ') && !disabled) {
            e.preventDefault();
            inputRef.current?.click();
          }
        }}
      >
        <input
          ref={inputRef}
          type="file"
          multiple
          hidden
          onChange={(e) => handleFiles(e.target.files)}
        />
        <div className="dropzone-icon" aria-hidden="true">
          <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
            <polyline points="17 8 12 3 7 8" />
            <line x1="12" y1="3" x2="12" y2="15" />
          </svg>
        </div>
        <p className="dropzone-title">Drop files here or click to browse</p>
        <p className="dropzone-sub">
          Anyone with this link can upload and download · Max {formatBytes(maxFileSizeBytes)} per file
        </p>
      </div>

      {uploads.length > 0 && (
        <div className="upload-queue">
          {uploads.map((item) => (
            <div key={item.id} className="upload-item">
              <div className="upload-item-top">
                <span className="truncate">{item.name}</span>
                <span className={`upload-status ${item.status === 'error' ? 'text-danger' : ''}`}>
                  {item.status === 'uploading' && `${item.progress}%`}
                  {item.status === 'completing' && 'Saving...'}
                  {item.status === 'done' && 'Uploaded'}
                  {item.status === 'error' && (item.error || 'Failed')}
                </span>
              </div>
              <div className="progress-track">
                <div
                  className={`progress-fill ${item.status === 'error' ? 'progress-error' : ''}`}
                  style={{ width: `${item.progress}%` }}
                />
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
