<script setup lang="ts">
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { useStoreList } from '@/composables/useStoreList';

const brandCode = ref(import.meta.env.VITE_BRAND_CODE || 'yingyue');
const {
  stores,
  loading,
  error,
  keyword,
  formatDistance,
  statusLabel,
  isStoreOpen,
  navigateToCall,
  navigateToMap,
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
</script>

<template>
  <view class="replica-page">
    <view class="page-content stack">
      <view class="surface-card store-search-card">
        <view class="store-search-row">
          <view class="store-search-input-wrap">
            <text class="store-search-icon">搜索</text>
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
        <button class="button-secondary" style="margin-top: 20rpx" @tap="loadStores({ brandCode })">重新加载</button>
      </view>

      <view v-else-if="stores.length === 0" class="surface-card store-empty-card">
        <view class="empty-visual"><view class="empty-visual-inner" /></view>
        <text class="state-title">暂无门店</text>
        <text class="state-copy">当前品牌暂无开放门店，请稍后再来查看</text>
      </view>

      <template v-else>
        <view
          v-for="item in stores"
          :key="item.storeId"
          class="surface-card store-card"
          @tap="goProducts(item.storeId)"
        >
          <view class="store-card-cover">
            <image v-if="item.storeImage" class="store-card-image" :src="item.storeImage" mode="aspectFill" />
            <view v-else class="store-card-placeholder">
              <text class="store-card-placeholder-text">{{ storeName(item).slice(0, 1) }}</text>
            </view>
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
              <button class="store-action-btn store-action-view">查看商品</button>
            </view>
          </view>
        </view>
      </template>

      <view class="replica-tab-safe-area" />
    </view>
  </view>
</template>

<style scoped>
.store-search-card { padding: 16rpx 20rpx; }
.store-search-row { display: flex; align-items: center; gap: 14rpx; }
.store-search-input-wrap {
  flex: 1; display: flex; align-items: center; gap: 10rpx;
  height: 72rpx; padding: 0 18rpx;
  border: 1px solid #cfd9d7; border-radius: 14rpx; background: #f7faf8;
}
.store-search-input-wrap:focus-within {
  border-color: #0c5c52; box-shadow: 0 0 0 4rpx rgba(12, 92, 82, 0.08);
}
.store-search-icon { color: #879097; font-size: 22rpx; font-weight: 600; }
.store-search-input { flex: 1; font-size: 26rpx; color: #1f2528; }
.store-search-clear { color: #0c5c52; font-size: 24rpx; font-weight: 600; white-space: nowrap; }
.store-error-card, .store-empty-card {
  padding: 48rpx 30rpx; text-align: center;
  display: flex; flex-direction: column; align-items: center;
}
.store-card { overflow: hidden; padding: 0; }
.store-card-cover { position: relative; height: 260rpx; overflow: hidden; background: linear-gradient(180deg, #edf2f1, #dfe8e6); }
.store-card-image { width: 100%; height: 100%; }
.store-card-placeholder { display: flex; align-items: center; justify-content: center; width: 100%; height: 100%; background: linear-gradient(135deg, #e7f1ef, #d8ebe7); }
.store-card-placeholder-text { font-size: 56rpx; font-weight: 700; color: #0c5c52; }
.store-card-status {
  position: absolute; top: 16rpx; right: 16rpx;
  min-height: 40rpx; padding: 0 16rpx; border-radius: 999rpx;
  font-size: 21rpx; font-weight: 700; line-height: 40rpx; color: #fff;
}
.store-status-open { background: rgba(12, 92, 82, 0.88); }
.store-status-closed { background: rgba(150, 120, 80, 0.85); }
.store-card-meta { padding: 22rpx 24rpx 20rpx; }
.store-card-head { display: flex; align-items: center; justify-content: space-between; gap: 12rpx; }
.store-card-name { flex: 1; font-size: 30rpx; font-weight: 750; color: #1f2528; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.store-card-distance { flex: none; color: #0c5c52; font-size: 22rpx; font-weight: 700; }
.store-card-address { margin-top: 10rpx; font-size: 23rpx; color: #657078; line-height: 1.5; }
.store-card-hours { margin-top: 10rpx; padding: 10rpx 14rpx; border-radius: 10rpx; background: #f1f7f5; }
.store-card-hours-text { font-size: 21rpx; color: #53615d; }
.store-card-actions { display: flex; gap: 12rpx; margin-top: 18rpx; }
.store-action-btn {
  flex: 1; width: auto; min-height: 64rpx; margin: 0; padding: 0 10rpx;
  border: 1px solid #cfd9d7; border-radius: 12rpx; background: #fff;
  color: #1f2528; font-size: 22rpx; font-weight: 650; line-height: 64rpx;
  text-align: center; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.store-action-btn::after { border: 0; }
.store-action-btn:active { transform: scale(0.98); opacity: 0.8; }
.store-action-call { color: #0c5c52; border-color: rgba(12, 92, 82, 0.25); background: #edf5f3; }
.store-action-nav { color: #0b4d45; border-color: rgba(12, 92, 82, 0.25); background: #edf5f3; }
.store-action-view { color: #fff; border-color: transparent; background: #0c5c52; }
.store-action-view:active { background: #0a4d44; }
</style>
