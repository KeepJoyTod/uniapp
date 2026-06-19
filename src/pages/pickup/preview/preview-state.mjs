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

export function createDetailPreviewSigningBatches(assets, { firstBatchSize = 6, batchSize = 4 }) {
  const result = [];
  if (assets.length <= firstBatchSize) {
    result.push([...assets]);
    return result;
  }
  result.push(assets.slice(0, firstBatchSize));
  for (let i = firstBatchSize; i < assets.length; i += batchSize) {
    result.push(assets.slice(i, i + batchSize));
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

export function getDetailPreviewProgress(assets, loadMap) {
  let total = 0;
  let prepared = 0;
  let failed = 0;
  for (const asset of assets) {
    const key = String(asset.assetId);
    total++;
    const state = loadMap[key];
    if (state === 'loaded' || state === 'ready') {
      prepared++;
    } else if (state === 'error') {
      failed++;
    }
  }
  return { total, prepared, failed };
}

export function getPreviewBackUrl(albumId) {
  if (albumId) {
    return `/pages/pickup/detail/index?albumId=${encodeURIComponent(albumId)}`;
  }
  return '/pages/pickup/albums/index';
}

export function canDownloadPreview({ assetId, previewUrl, imageLoaded, loading, downloading }) {
  return Boolean(assetId && (previewUrl || imageLoaded) && !loading && !downloading);
}

export function initPreviewState() {
  return {
    previewUrl: '',
    imageLoaded: false,
    errorMessage: '',
  };
}

export function resetPreviewImageState(state) {
  state.previewUrl = '';
  state.imageLoaded = false;
  state.errorMessage = '';
}

export function applyPreviewImageLoad(state) {
  state.imageLoaded = true;
}

export function applyPreviewImageError(state) {
  state.imageLoaded = false;
  state.errorMessage = '图片加载失败';
}

export function applyDetailPreviewError(loadMap, errorMap, assetKey, message) {
  return {
    previewLoadMap: { ...loadMap, [assetKey]: 'error' },
    previewErrorMap: { ...errorMap, [assetKey]: message || '图片加载失败' },
  };
}

export function getPreviewErrorHelpText(errorMessage) {
  if (!errorMessage) {
    return '请稍后重试';
  }
  if (errorMessage.includes('401') || errorMessage.includes('403')) {
    return '身份已过期，请重新登录';
  }
  if (errorMessage.includes('404')) {
    return '图片不存在或已被删除';
  }
  return '请检查网络后重试';
}

export function getDownloadFailureFeedback(message, { action = 'download' }) {
  const normalizedMessage = String(message || '').toLowerCase();
  
  if (normalizedMessage.includes('401') || normalizedMessage.includes('403')) {
    return {
      title: '身份已过期',
      message: '请重新登录后再试',
      help: '登录后会获得新的访问权限',
      type: 'error',
      shouldReauth: true,
    };
  }
  
  if (normalizedMessage.includes('network') || normalizedMessage.includes('timeout')) {
    return {
      title: '网络异常',
      message: '网络连接不稳定',
      help: '请检查网络后重试',
      type: 'warning',
      shouldReauth: false,
    };
  }
  
  if (normalizedMessage.includes('cancel')) {
    return {
      title: '用户取消',
      message: '您已取消操作',
      help: '',
      type: 'info',
      shouldReauth: false,
    };
  }
  
  return {
    title: `${action === 'download' ? '下载' : '保存'}失败`,
    message: message || '操作失败',
    help: '请稍后重试',
    type: 'error',
    shouldReauth: false,
  };
}

export default {
  createAlbumCoverSigningBatches,
  createDetailPreviewSigningBatches,
  parsePhotoId,
  parseAlbumId,
  parseIndex,
  getDetailPreviewProgress,
  getPreviewBackUrl,
  canDownloadPreview,
  initPreviewState,
  resetPreviewImageState,
  applyPreviewImageLoad,
  applyPreviewImageError,
  applyDetailPreviewError,
  getPreviewErrorHelpText,
  getDownloadFailureFeedback,
};
