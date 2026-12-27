const API_BASE = import.meta.env.VITE_API_BASE_URL || '';

async function parseJsonOrThrow(response) {
  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = null;
    }
  }
  if (!response.ok) {
    const message = data?.error || `Request failed (${response.status})`;
    const err = new Error(message);
    err.status = response.status;
    throw err;
  }
  return data;
}

export async function createRoom(ttlHours) {
  const res = await fetch(`${API_BASE}/api/rooms`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ ttlHours })
  });
  return parseJsonOrThrow(res);
}

export async function getRoom(roomId) {
  const res = await fetch(`${API_BASE}/api/rooms/${encodeURIComponent(roomId)}`);
  return parseJsonOrThrow(res);
}

export async function requestUploadUrl(roomId, file) {
  const res = await fetch(`${API_BASE}/api/rooms/${encodeURIComponent(roomId)}/files/upload-url`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      name: file.name,
      sizeBytes: file.size,
      contentType: file.type || 'application/octet-stream'
    })
  });
  return parseJsonOrThrow(res);
}

export function uploadFileWithProgress(uploadUrl, file, headers, onProgress) {
  return new Promise((resolve, reject) => {
    const xhr = new XMLHttpRequest();
    xhr.open('PUT', uploadUrl, true);
    if (headers) {
      Object.entries(headers).forEach(([k, v]) => xhr.setRequestHeader(k, v));
    }
    xhr.upload.onprogress = (event) => {
      if (event.lengthComputable && onProgress) {
        onProgress(Math.round((event.loaded / event.total) * 100));
      }
    };
    xhr.onload = () => {
      if (xhr.status >= 200 && xhr.status < 300) {
        resolve();
      } else {
        reject(new Error(`Upload failed (${xhr.status})`));
      }
    };
    xhr.onerror = () => reject(new Error('Network error during upload'));
    xhr.send(file);
  });
}

export async function completeUpload(roomId, fileId) {
  const res = await fetch(
    `${API_BASE}/api/rooms/${encodeURIComponent(roomId)}/files/${encodeURIComponent(fileId)}/complete`,
    { method: 'POST' }
  );
  return parseJsonOrThrow(res);
}

export async function requestDownloadUrl(roomId, fileId) {
  const res = await fetch(
    `${API_BASE}/api/rooms/${encodeURIComponent(roomId)}/files/${encodeURIComponent(fileId)}/download-url`
  );
  return parseJsonOrThrow(res);
}

export async function deleteFile(roomId, fileId, ownerToken) {
  const res = await fetch(
    `${API_BASE}/api/rooms/${encodeURIComponent(roomId)}/files/${encodeURIComponent(fileId)}`,
    {
      method: 'DELETE',
      headers: { 'X-Room-Owner-Token': ownerToken }
    }
  );
  if (!res.ok) {
    return parseJsonOrThrow(res);
  }
}

export async function reportRoom(roomId, reason) {
  const res = await fetch(`${API_BASE}/api/rooms/${encodeURIComponent(roomId)}/report`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ reason })
  });
  return parseJsonOrThrow(res);
}

export function formatBytes(bytes) {
  if (!bytes || bytes <= 0) return '0 B';
  const units = ['B', 'KB', 'MB', 'GB'];
  const idx = Math.min(Math.floor(Math.log(bytes) / Math.log(1024)), units.length - 1);
  const val = bytes / Math.pow(1024, idx);
  return `${val >= 10 || idx === 0 ? val.toFixed(0) : val.toFixed(1)} ${units[idx]}`;
}

export function formatTimeLeft(expiresAtIso) {
  const diffMs = new Date(expiresAtIso).getTime() - Date.now();
  if (diffMs <= 0) return 'Expired';
  const totalMinutes = Math.floor(diffMs / 60000);
  const days = Math.floor(totalMinutes / (60 * 24));
  const hours = Math.floor((totalMinutes % (60 * 24)) / 60);
  const minutes = totalMinutes % 60;
  if (days > 0) return `${days}d ${hours}h left`;
  if (hours > 0) return `${hours}h ${minutes}m left`;
  return `${Math.max(minutes, 1)}m left`;
}

export function getOwnerToken(roomId) {
  try {
    return localStorage.getItem(`sharekari_owner_${roomId}`);
  } catch {
    return null;
  }
}

export function saveOwnerToken(roomId, token) {
  try {
    if (token) {
      localStorage.setItem(`sharekari_owner_${roomId}`, token);
    }
  } catch {
    // Ignore storage errors in restricted browsing modes.
  }
}
