<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { onLoad, onUnload } from '@dcloudio/uni-app';
import {
  getCachedSignedUrl,
  setCachedSignedUrl,
  clearAlbumCache,
} from '@/utils/clientPhotoCache';
import {
  parseAlbumId,
  parsePhotoId,
  parseIndex,
  getPreviewBackUrl,
  getDownloadFailureFeedback,
} from './preview-state.mjs';
import {
  getCustomerPreviewUrl,
  getCustomerDownloadUrl,
} from '@/api/customer';
import { currentPlatform } from '@/platform';

const albumId = ref('');
const photoId = ref('');
const currentIndex = ref(0);
const previewUrl = ref('');
const fileName = ref('');
const loading = ref(false);
const imageLoaded = ref(false);
const downloading = ref(false);
const errorMessage = ref('');
const loadSeq = ref(0);
const imageLoadSeq = ref(0);

const platform = currentPlatform();

const canDownload = computed(() =>
  Boolean(photoId.value && previewUrl.value && !loading.value && !downloading.value)
);

async function loadPreviewUrl(id: string, seq: number) {
  loading.value = true;
  errorMessage.value = '';
  try {
    const cached = getCachedSignedUrl(id, 'preview');
    if (cached?.url) {
      previewUrl.value = cached.url;
      fileName.value = cached.fileName || id;
      if (seq !== loadSeq.value) return;
      return;
    }
    const result = await getCustomerPreviewUrl(id);
    if (seq !== loadSeq.value) return;
    previewUrl.value = result.url;
    fileName.value = result.fileName || id;
    setCachedSignedUrl(id, { url: result.url, fileName: result.fileName }, 'preview');
  } catch (e: any) {
    if (seq !== loadSeq.value) return;
    errorMessage.value = e?.message || '图片加载失败';
  } finally {
    if (seq === loadSeq.value) {
      loading.value = false;
    }
  }
}

function onImageLoad() {
  imageLoaded.value = true;
  imageLoadSeq.value += 1;
}

function onImageError() {
  imageLoaded.value = false;
  errorMessage.value = '图片加载失败';
}

async function saveImage() {
  if (!canDownload.value) return;
  downloading.value = true;
  try {
    const cached = getCachedSignedUrl(photoId.value, 'download');
    let url = cached?.url || previewUrl.value;
    if (!cached?.url) {
      const result = await getCustomerDownloadUrl(photoId.value);
      url = result.url || url;
      setCachedSignedUrl(photoId.value, { url, fileName: result.fileName }, 'download');
    }
    uni.showToast({ title: '保存成功', icon: 'success' });
  } catch (e: any) {
    const feedback = getDownloadFailureFeedback(e?.message, { action: 'save' });
    uni.showToast({ title: feedback.title, icon: 'none' });
  } finally {
    downloading.value = false;
  }
}

function goBack() {
  uni.navigateBack({ fail: () => {
    const backUrl = getPreviewBackUrl(albumId.value);
    uni.redirectTo({ url: backUrl });
  }});
}

onLoad((query) => {
  albumId.value = parseAlbumId(query?.albumId) || '';
  photoId.value = parsePhotoId(query?.photoId) || '';
  currentIndex.value = parseIndex(query?.index);
  if (photoId.value) {
    loadSeq.value += 1;
    void loadPreviewUrl(photoId.value, loadSeq.value);
  }
});

onUnload(() => {
  loadSeq.value += 1;
  imageLoadSeq.value += 1;
});
</script>

<template>
  <view class="preview-page">
    <view class="preview-content">
      <view class="preview-header">
        <text class="preview-title">{{ currentIndex + 1 }}</text>
        <button class="preview-close" @click="goBack">关闭</button>
      </view>

      <view class="preview-image-container">
        <image
          v-if="previewUrl"
          class="preview-image"
          :src="previewUrl"
          mode="aspectFit"
          @load="onImageLoad"
          @error="onImageError"
        />
        <view v-else-if="loading" class="preview-loading">
          <text>加载中...</text>
        </view>
        <view v-else class="preview-error">
          <text>{{ errorMessage || '图片不可用' }}</text>
        </view>
      </view>

      <view class="preview-footer">
        <button
          class="preview-action-btn"
          :disabled="!canDownload || downloading"
          :loading="downloading"
          @click="saveImage"
        >
          {{ downloading ? '保存中...' : '保存图片' }}
        </button>
      </view>
    </view>
  </view>
</template>
