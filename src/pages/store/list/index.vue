<script setup lang="ts">
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { useStoreList } from '@/composables/useStoreList';
import { pickReferenceImage, referenceAssets } from '@/utils/referenceAssets';

const brandCode = ref(import.meta.env.VITE_BRAND_CODE || 'yingyue');
const {
  stores,
  loading,
  locating,
  error,
  keyword,
  locationEnabled,
  locationError,
  formatDistance,
  statusLabel,
  isStoreOpen,
  navigateToCall,
  navigateToMap,
  requestLocation,
  loadStores,
  searchStores,
} = useStoreList();

onShow(() => {
  loadStores({ brandCode: brandCode.value });
});

function onSearchInput(event: any) {
  keyword.value = String(event?.detail?.value ?? '');
}

function onSearchConfirm() {
  searchStores(brandCode.value);
}

function onSearchClear() {
  keyword.value = '';
  searchStores(brandCode.value);
}

function onLocateTap() {
  requestLocation(brandCode.value);
}

function retryStores() {
  loadStores({ brandCode: brandCode.value });
}

function goProducts(storeId: string) {
  uni.navigateTo({
    url: `/pages/store/products/index?storeId=${encodeURIComponent(storeId)}`,
  });
}

function storeName(item: { name?: string; storeId?: string }) {
  return item.name || `门店 ${item.storeId || ''}`.trim();
}

function storeAddress(item: { province?: string; city?: string; district?: string; address?: string }) {
  const segments = [item.province, item.city, item.district, item.address]
    .filter(Boolean)
    .join('');
  return segments || '门店地址待完善';
}

function storeCover(item: { storeImage?: string; imageUrl?: string }, index: number) {
  return item.storeImage || item.imageUrl || pickReferenceImage(referenceAssets.homeHeroSlides, index);
}
</script>

<template>
  <view class="replica-page">
    <view class="page-content stack">
      <view class="store-photo-hero">
        <image class="store-photo-hero-image" :src="referenceAssets.homeHeroSlides[1]" mode="aspectFill" />
        <view class="store-photo-hero-copy">
          <text class="store-photo-title">选择门店</text>
          <text class="store-photo-subtitle">先确认地址和服务，再进入商品预约。</text>
        </view>
      </view>

      <view class="surface-card store-search-card">
        <view class="store-search-row">
          <view class="store-search-input-wrap">
            <text class="store-search-icon">搜</text>
            <input
              class="store-search-input"
              :value="keyword"
              placeholder="搜索门店名称、地址"
              confirm-type="search"
              @input="onSearchInput"
              @confirm="onSearchConfirm"
            />
          </view>
          <text v-if="keyword" class="store-search-clear" @tap="onSearchClear">清除</text>
        </view>
        <view class="store-location-row">
          <text class="store-location-copy">
            {{ locationEnabled ? '已按距离由近到远排序' : locationError || '未授权定位时按门店推荐顺序展示' }}
          </text>
          <button class="store-location-button" :loading="locating" :disabled="locating" @tap="onLocateTap">
            使用当前位置
          </button>
        </view>
      </view>

      <template v-if="loading">
        <view v-for="n in 3" :key="n" class="skeleton-card">
          <view class="skeleton-line" style="width: 50%" />
          <view class="skeleton-line" style="width: 70%" />
          <view class="skeleton-line" style="width: 40%" />
        </view>
      </template>

      <view v-else-if="error" class="surface-card store-error-card">
        <text class="state-title">加载失败</text>
        <text class="state-copy">{{ error }}</text>
        <button class="button-secondary" style="margin-top: 20rpx" @tap="retryStores">重新加载</button>
      </view>

      <view v-else-if="stores.length === 0" class="surface-card store-empty-card">
        <view class="empty-visual"><view class="empty-visual-inner" /></view>
        <text class="state-title">暂无门店</text>
        <text class="state-copy">当前品牌暂无开放门店，请稍后再来查看</text>
      </view>

      <template v-else>
        <view
          v-for="(item, index) in stores"
          :key="item.storeId"
          class="surface-card store-card"
          @tap="goProducts(item.storeId)"
        >
          <view class="store-card-cover">
            <image class="store-card-image" :src="storeCover(item, index)" mode="aspectFill" />
            <view class="store-card-status" :class="isStoreOpen(item.status) ? 'store-status-open' : 'store-status-closed'">
              {{ statusLabel(item.status) }}
            </view>
          </view>

          <view class="store-card-meta">
            <view class="store-card-head">
              <text class="store-card-name">{{ storeName(item) }}</text>
              <text v-if="item.distance" class="store-card-distance">{{ formatDistance(item.distance) }}</text>
            </view>
            <text class="store-card-address">{{ storeAddress(item) }}</text>
            <view v-if="item.businessHours" class="store-card-hours">
              <text class="store-card-hours-text">营业时间：{{ item.businessHours }}</text>
            </view>
            <view class="store-card-actions">
              <button class="store-action-btn store-action-call" @tap.stop="navigateToCall(item.phone)">电话咨询</button>
              <button class="store-action-btn store-action-nav" @tap.stop="navigateToMap(item)">导航到店</button>
              <button class="store-action-btn store-action-view" @tap.stop="goProducts(item.storeId)">查看商品</button>
            </view>
          </view>
        </view>
      </template>

      <view class="replica-tab-safe-area" />
    </view>
  </view>
</template>
