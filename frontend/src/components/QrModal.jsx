import React from 'react';
import { QRCodeSVG } from 'qrcode.react';

export default function QrModal({ url, onClose }) {
  return (
    <div className="modal-backdrop" onClick={onClose} role="dialog" aria-modal="true" aria-label="QR Code">
      <div className="modal-card" onClick={(e) => e.stopPropagation()}>
        <h3>Scan to open this room</h3>
        <div className="qr-box">
          <QRCodeSVG value={url} size={200} level="M" includeMargin />
        </div>
        <p className="modal-url">{url}</p>
        <button type="button" className="btn btn-primary" onClick={onClose}>
          Close
        </button>
      </div>
    </div>
  );
}
