import type { AlbumDetail, Photo } from '@/types/clientPhoto';

const ALBUM_CACHE_KEY_PREFIX = 'yy_album_cache_';
const ALBUM_EXPIRE_MS = 5 * 60 * 1000;

interface AlbumCacheItem {
  data: AlbumDetail;
  cachedAt: number;
}

export function cacheAlbumDetail(albumId: string, detail: AlbumDetail): void {
  const item: AlbumCacheItem = {
    data: detail,
    cachedAt: Date.now(),
  };
  uni.setStorageSync(`${ALBUM_CACHE_KEY_PREFIX}${albumId}`, JSON.stringify(item));
}

export function getCachedAlbumDetail(albumId: string): AlbumDetail | null {
  try {
    const raw = uni.getStorageSync(`${ALBUM_CACHE_KEY_PREFIX}${albumId}`);
    if (!raw) return null;
    const item = JSON.parse(raw as string) as AlbumCacheItem;
    if (Date.now() - item.cachedAt > ALBUM_EXPIRE_MS) {
      return null;
    }
    return item.data;
  } catch {
    return null;
  }
}

export function clearAlbumCache(albumId?: string): void {
  if (albumId) {
    uni.removeStorageSync(`${ALBUM_CACHE_KEY_PREFIX}${albumId}`);
    return;
  }
  try {
    const keys = uni.getStorageInfoSync().keys || [];
    keys.forEach(key => {
      if (key.startsWith(ALBUM_CACHE_KEY_PREFIX)) {
        uni.removeStorageSync(key);
      }
    });
  } catch {
    // ignore
  }
}

export function getCachedPhoto(albumId: string, photoId: string): Photo | undefined {
  const detail = getCachedAlbumDetail(albumId);
  return detail?.photos.find(p => p.id === photoId);
}
