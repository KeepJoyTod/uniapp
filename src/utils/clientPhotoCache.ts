const ALBUM_CACHE_PREFIX = 'yy_album_cache_';
const URL_CACHE_PREFIX = 'yy_url_cache_';
const CACHE_EXPIRE_MS = 5 * 60 * 1000;

function makeKey(prefix, key) {
  return `${prefix}${key}`;
}

function isExpired(cachedAt) {
  return Date.now() - cachedAt > CACHE_EXPIRE_MS;
}

export function setCachedAlbumDetail(albumId, detail) {
  const key = makeKey(ALBUM_CACHE_PREFIX, albumId);
  uni.setStorageSync(key, JSON.stringify({
    data: detail,
    cachedAt: Date.now(),
  }));
}

export function getCachedAlbumDetail(albumId) {
  try {
    const raw = uni.getStorageSync(makeKey(ALBUM_CACHE_PREFIX, albumId));
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (isExpired(parsed.cachedAt)) {
      uni.removeStorageSync(makeKey(ALBUM_CACHE_PREFIX, albumId));
      return null;
    }
    return parsed.data;
  } catch {
    return null;
  }
}

export function clearCachedAlbumDetail(albumId) {
  uni.removeStorageSync(makeKey(ALBUM_CACHE_PREFIX, albumId));
}

export function setCachedSignedUrl(cacheKey, urlData) {
  const key = makeKey(URL_CACHE_PREFIX, cacheKey);
  uni.setStorageSync(key, JSON.stringify({
    data: urlData,
    cachedAt: Date.now(),
  }));
}

export function getCachedSignedUrl(cacheKey) {
  try {
    const raw = uni.getStorageSync(makeKey(URL_CACHE_PREFIX, cacheKey));
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (isExpired(parsed.cachedAt)) {
      uni.removeStorageSync(makeKey(URL_CACHE_PREFIX, cacheKey));
      return null;
    }
    return parsed.data;
  } catch {
    return null;
  }
}

export function clearCachedSignedUrl(cacheKey, type) {
  const key = makeKey(URL_CACHE_PREFIX, `${type}:${cacheKey}`);
  uni.removeStorageSync(key);
}

export function clearClientPhotoCache() {
  try {
    const keys = uni.getStorageInfoSync().keys || [];
    keys.forEach(k => {
      if (k.startsWith(ALBUM_CACHE_PREFIX) || k.startsWith(URL_CACHE_PREFIX)) {
        uni.removeStorageSync(k);
      }
    });
  } catch {
    // ignore
  }
}

export default {
  setCachedAlbumDetail,
  getCachedAlbumDetail,
  clearCachedAlbumDetail,
  setCachedSignedUrl,
  getCachedSignedUrl,
  clearCachedSignedUrl,
  clearClientPhotoCache,
};
