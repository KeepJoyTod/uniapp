export function createAlbumCoverSigningBatches(albums, { firstBatchSize = 3, batchSize = 2 }) {
  const result = [];
  if (albums.length <= firstBatchSize) {
    result.push([...albums]);
    return result;
  }
  result.push(albums.slice(0, firstBatchSize));
  for (let i = firstBatchSize; i < albums.length; i += batchSize) {
    result.push(albums.slice(i, i + batchSize));
  }
  return result;
}

export function parsePhotoId(raw) {
  const value = String(raw || '').trim();
  if (!value) {
    return null;
  }
  return value;
}

export function parseAlbumId(raw) {
  const value = String(raw || '').trim();
  if (!value) {
    return null;
  }
  return value;
}

export function parseIndex(raw) {
  const num = parseInt(String(raw || ''), 10);
  if (Number.isNaN(num) || num < 0) {
    return 0;
  }
  return num;
}

export default {
  createAlbumCoverSigningBatches,
  parsePhotoId,
  parseAlbumId,
  parseIndex,
};
