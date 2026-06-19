<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import {
  getCachedAlbumDetail,
  setCachedAlbumDetail,
  getCachedSignedUrl,
  setCachedSignedUrl,
  clearAlbumCache,
} from '@/utils/clientPhotoCache';
import { parseAlbumId, parseIndex } from '@/pages/pickup/preview/preview-state.mjs';
import {
  createAssetFilterItems,
  filterAssetsByKey,
  getAssetFilterEmptyCopy,
  getSelectedSequence,
  getSelectionSummary,
  getSelectionTimelineCopy,
  getDeliveryNextStep,
} from '@/pages/pickup/detail/detail-state.mjs';
import {
  listCustomerAlbums,
  getCustomerAlbum,
  getCustomerThumbnailUrl,
  getCustomerPreviewUrl,
  submitCustomerAlbumSelection,
} from '@/api/customer';
import { useCustomerAuth } from '@/composables/useCustomerAuth';
import { getReferenceAssetPath } from '@/utils/referenceAssets';
import type { ClientPhotoAsset, ClientPhotoAlbum } from '@/types/clientPhoto';

const albumId = ref('');
const album = ref<ClientPhotoAlbum | null>(null);
const assets = ref<ClientPhotoAsset[]>([]);
const selectedIds = ref<string[]>([]);
const previewLoadMap = ref<Record<string, 'waiting' | 'loading' | 'ready' | 'loaded' | 'error'>>({});
const previewErrorMap = ref<Record<string, string>>({});
const previewUrlMap = ref<Record<string, string>>({});
const activeFilter = ref<'all' | 'selected' | 'pending' | 'error'>('all');
const submitting = ref(false);
const loadError = ref('');
const loading = ref(false);
const albumLoadSeq = ref(0);
const submittingSeq = ref(0);

const { isLoggedIn, requireCustomerLogin } = useCustomerAuth();

const submittedIds = ref<string[]>([]);
const lastSubmitTime = ref('');

const filterItems = computed(() =>
  createAssetFilterItems(assets.value, selectedIds.value, previewLoadMap.value)
);

const filteredAssets = computed(() =>
  filterAssetsByKey(assets.value, activeFilter.value, selectedIds.value, previewLoadMap.value)
);

const selectionSummary = computed(() =>
  getSelectionSummary(selectedIds.value.length, assets.value.length, submittedIds.value.length, '')
);

const timelineCopy = computed(() =>
  getSelectionTimelineCopy('', lastSubmitTime.value)
);

const nextStep = computed(() =>
  getDeliveryNextStep({
    totalCount: assets.value.length,
    selectedCount: selectedIds.value.length,
    submittedCount: submittedIds.value.length,
    previewFailed: Object.values(previewLoadMap.value).filter((s) => s === 'error').length,
    selectionStatus: '',
  })
);

function mapKey(assetId: string) {
  return String(assetId);
}

function isSelected(assetId: string) {
  return selectedIds.value.includes(mapKey(assetId));
}

function getSequence(asset: ClientPhotoAsset) {
  return getSelectedSequence(asset, selectedIds.value);
}

function getCoverUrl(asset: ClientPhotoAsset) {
  const key = mapKey(asset.assetId);
  return previewUrlMap.value[key] || '';
}

function getCoverState(asset: ClientPhotoAsset) {
  const key = mapKey(asset.assetId);
  return previewLoadMap.value[key] || 'waiting';
}

async function loadAlbum(id: string) {
  loading.value = true;
  loadError.value = '';
  albumLoadSeq.value += 1;
  const seq = albumLoadSeq.value;
  try {
    const cached = getCachedAlbumDetail(id);
    if (cached) {
      album.value = cached;
      assets.value = cached.assets || [];
    }
    const detail = await getCustomerAlbum(id);
    if (seq !== albumLoadSeq.value) return;
    album.value = detail;
    assets.value = detail.assets || [];
    if (detail.assets?.length) {
      setCachedAlbumDetail(id, detail);
    }
    void preloadCovers(detail.assets || [], seq);
  } catch (e: any) {
    if (seq !== albumLoadSeq.value) return;
    loadError.value = e?.message || '加载失败';
  } finally {
    if (seq === albumLoadSeq.value) {
      loading.value = false;
    }
  }
}

async function preloadCovers(items: ClientPhotoAsset[], seq: number) {
  for (const asset of items.slice(0, 20)) {
    if (seq !== albumLoadSeq.value) return;
    await signAssetThumbnail(asset.assetId, seq);
  }
}

async function signAssetThumbnail(assetId: string, seq: number) {
  const key = mapKey(assetId);
  if (previewLoadMap.value[key]) return;
  previewLoadMap.value = { ...previewLoadMap.value, [key]: 'loading' };
  try {
    const cached = getCachedSignedUrl(assetId, 'thumbnail');
    if (cached?.url) {
      previewUrlMap.value = { ...previewUrlMap.value, [key]: cached.url };
      previewLoadMap.value = { ...previewLoadMap.value, [key]: 'ready' };
      return;
    }
    const result = await getCustomerThumbnailUrl(assetId);
    if (seq !== albumLoadSeq.value) return;
    previewUrlMap.value = { ...previewUrlMap.value, [key]: result.url };
    previewLoadMap.value = { ...previewLoadMap.value, [key]: 'ready' };
    setCachedSignedUrl(assetId, { url: result.url }, 'thumbnail');
  } catch {
    if (seq !== albumLoadSeq.value) return;
    previewLoadMap.value = { ...previewLoadMap.value, [key]: 'error' };
  }
}

async function signAssetPreview(assetId: string, seq: number) {
  const key = mapKey(assetId);
  previewLoadMap.value = { ...previewLoadMap.value, [key]: 'loading' };
  try {
    const cached = getCachedSignedUrl(assetId, 'preview');
    if (cached?.url) {
      previewUrlMap.value = { ...previewUrlMap.value, [key]: cached.url };
      previewLoadMap.value = { ...previewLoadMap.value, [key]: 'ready' };
      return;
    }
    const result = await getCustomerPreviewUrl(assetId);
    if (seq !== albumLoadSeq.value) return;
    previewUrlMap.value = { ...previewUrlMap.value, [key]: result.url };
    previewLoadMap.value = { ...previewLoadMap.value, [key]: 'ready' };
    setCachedSignedUrl(assetId, { url: result.url }, 'preview');
  } catch {
    if (seq !== albumLoadSeq.value) return;
    previewLoadMap.value = { ...previewLoadMap.value, [key]: 'error' };
  }
}

function toggleSelect(asset: ClientPhotoAsset) {
  const key = mapKey(asset.assetId);
  const index = selectedIds.value.indexOf(key);
  if (index >= 0) {
    selectedIds.value = selectedIds.value.filter((id) => id !== key);
  } else {
    selectedIds.value = [...selectedIds.value, key];
  }
}

function goPreview(asset: ClientPhotoAsset, index: number) {
  const key = mapKey(asset.assetId);
  const state = previewLoadMap.value[key];
  if (state === 'error' || state === 'waiting') {
    albumLoadSeq.value += 1;
    void signAssetPreview(asset.assetId, albumLoadSeq.value);
    return;
  }
  uni.navigateTo({
    url: `/pages/pickup/preview/index?albumId=${encodeURIComponent(albumId.value)}&photoId=${encodeURIComponent(key)}&index=${index}`,
  });
}

function onAssetTap(asset: ClientPhotoAsset, index: number) {
  void goPreview(asset, index);
}

function onAssetLongPress(asset: ClientPhotoAsset) {
  toggleSelect(asset);
}

async function submitSelection() {
  if (!selectedIds.value.length) {
    uni.showToast({ title: '请先选择照片', icon: 'none' });
    return;
  }
  submitting.value = true;
  submittingSeq.value += 1;
  const seq = submittingSeq.value;
  try {
    await submitCustomerAlbumSelection(albumId.value, selectedIds.value);
    if (seq !== submittingSeq.value) return;
    submittedIds.value = [...selectedIds.value];
    lastSubmitTime.value = new Date().toLocaleString();
    uni.showToast({ title: '提交成功', icon: 'success' });
  } catch (e: any) {
    if (seq !== submittingSeq.value) return;
    uni.showToast({ title: e?.message || '提交失败', icon: 'none' });
  } finally {
    if (seq === submittingSeq.value) {
      submitting.value = false;
    }
  }
}

function retryAsset(asset: ClientPhotoAsset, index: number) {
  albumLoadSeq.value += 1;
  void signAssetPreview(asset.assetId, albumLoadSeq.value);
  void goPreview(asset, index);
}

function retryLoad() {
  if (albumId.value) {
    clearAlbumCache(albumId.value);
    void loadAlbum(albumId.value);
  }
}

function switchFilter(key: 'all' | 'selected' | 'pending' | 'error') {
  activeFilter.value = key;
}

onLoad((query) => {
  albumId.value = parseAlbumId(query?.albumId) || '';
  if (!albumId.value) {
    loadError.value = '缺少相册ID';
    return;
  }
  void loadAlbum(albumId.value);
});
</script>

<template>
  <view class="replica-page detail-page">
    <view class="page-content detail-content">
      <view v-if="loading" class="stack">
        <view v-for="n in 4" :key="n" class="skeleton-card">
          <view class="skeleton-line" style="width: 60%" />
          <view class="skeleton-line" style="width: 40%" />
        </view>
      </view>

      <view v-else-if="loadError" class="surface-card detail-error-card">
        <text class="state-title">加载失败</text>
        <text class="state-copy">{{ loadError }}</text>
        <button class="button-secondary" @click="retryLoad">重新加载</button>
      </view>

      <view v-else class="stack">
        <view class="detail-album-hero">
          <image class="detail-album-hero-image" :src="getReferenceAssetPath('home-mosaic-large')" mode="aspectFill" />
          <view class="detail-album-hero-copy">
            <text class="detail-album-title">{{ album?.title || '相册详情' }}</text>
            <text class="detail-album-subtitle">共 {{ assets.length }} 张照片</text>
          </view>
        </view>

        <view class="detail-selection-bar">
          <view class="detail-selection-info">
            <text class="detail-selection-title">{{ selectionSummary.title }}</text>
            <text class="detail-selection-subtitle">{{ selectionSummary.subtitle }}</text>
          </view>
          <button
            v-if="selectedIds.length"
            class="detail-submit-btn"
            :loading="submitting"
            :disabled="submitting"
            @click="submitSelection"
          >
            {{ submitting ? '提交中...' : '提交选片' }}
          </button>
        </view>

        <view class="detail-filter-scroll">
          <view class="detail-filter-tabs">
            <button
              v-for="item in filterItems"
              :key="item.key"
              class="detail-filter-tab"
              :class="{ 'detail-filter-tab-active': activeFilter === item.key }"
              @click="switchFilter(item.key as any)"
            >
              {{ item.label }}
              <text class="detail-filter-count">{{ item.count }}</text>
            </button>
          </view>
        </view>

        <view v-if="filteredAssets.length === 0" class="surface-card detail-empty-card">
          <text class="state-title">{{ getAssetFilterEmptyCopy(activeFilter) }}</text>
        </view>

        <view v-else class="detail-grid">
          <view
            v-for="(asset, index) in filteredAssets"
            :key="asset.assetId"
            class="detail-asset-card"
            @tap="onAssetTap(asset, index)"
            @longpress="onAssetLongPress(asset)"
          >
            <image
              v-if="getCoverUrl(asset)"
              class="detail-asset-image"
              :src="getCoverUrl(asset)"
              mode="aspectFill"
              lazy-load
            />
            <view v-else class="detail-asset-placeholder">
              <text v-if="getCoverState(asset) === 'error'" class="detail-asset-error">加载失败</text>
              <text v-else class="detail-asset-loading">加载中...</text>
            </view>
            <view v-if="isSelected(asset.assetId)" class="detail-asset-selected">
              <text class="detail-asset-seq">{{ getSequence(asset) }}</text>
            </view>
            <view class="detail-asset-overlay">
              <view
                class="detail-select-btn"
                :class="{ 'detail-select-btn-active': isSelected(asset.assetId) }"
                @tap.stop="toggleSelect(asset)"
              >
                <text>{{ isSelected(asset.assetId) ? '✓' : '+' }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="replica-tab-safe-area" />
    </view>
  </view>
</template>
