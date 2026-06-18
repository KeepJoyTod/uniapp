<script setup lang="ts">
import { ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { useStoreProducts } from '@/composables/useStoreProducts';

const storeId = ref('');
const {
  store,
  categories,
  filteredProducts,
  loading,
  error,
  activeCategoryId,
  filterByCategory,
  formatPrice,
  formatOriginalPrice,
  loadStoreProducts,
} = useStoreProducts();

onLoad((query) => {
  storeId.value = String(query?.storeId || '');
  if (storeId.value) {
    loadStoreProducts(storeId.value);
  }
});

function onCategoryTap(categoryId: string) {
  filterByCategory(categoryId);
}

function goProductDetail(productId: string) {
  // 商品详情页预留，暂用 toast
  uni.showToast({ title: '商品详情页开发中', icon: 'none' });
}
</script>

<template>
  <view class="replica-page">
    <view class="page-content stack">
      <!-- 门店信息条 -->
      <view v-if="store" class="surface-card product-store-bar">
        <view class="product-store-row">
          <view class="product-store-copy">
            <text class="product-store-name">{{ store.name }}</text>
            <text class="product-store-addr">{{ store.address }}</text>
          </view>
          <text
            v-if="store.status === 'OPEN'"
            class="product-store-status product-status-open"
          >
            营业中
          </text>
          <text v-else class="product-store-status product-status-closed">
            暂停营业
          </text>
        </view>
      </view>

      <!-- 骨架屏 -->
      <template v-if="loading">
        <view v-for="n in 4" :key="n" class="skeleton-card">
          <view class="skeleton-line" style="width: 40%" />
          <view class="skeleton-line" style="width: 70%" />
          <view class="skeleton-block" style="height: 200rpx" />
        </view>
      </template>

      <!-- 错误 -->
      <view v-else-if="error" class="surface-card product-error-card">
        <text class="state-title">加载失败</text>
        <text class="state-copy">{{ error }}</text>
        <button
          v-if="storeId"
          class="button-secondary"
          style="margin-top: 20rpx"
          @tap="loadStoreProducts(storeId)"
        >
          重新加载
        </button>
      </view>

      <!-- 空态 -->
      <view v-else-if="filteredProducts.length === 0 && !loading" class="surface-card product-empty-card">
        <view class="empty-visual">
          <view class="empty-visual-inner" />
        </view>
        <text class="state-title">暂无商品</text>
        <text class="state-copy">该门店暂无可预约商品</text>
      </view>

      <template v-else>
        <!-- 分类筛选 -->
        <view v-if="categories.length > 0" class="product-category-bar">
          <scroll-view scroll-x class="product-category-scroll">
            <view class="product-category-list">
              <view
                class="product-category-tag"
                :class="{ 'product-category-tag-active': !activeCategoryId }"
                @tap="onCategoryTap('')"
              >
                全部
              </view>
              <view
                v-for="cat in categories"
                :key="cat.categoryId"
                class="product-category-tag"
                :class="{ 'product-category-tag-active': activeCategoryId === cat.categoryId }"
                @tap="onCategoryTap(cat.categoryId)"
              >
                {{ cat.name }}
              </view>
            </view>
          </scroll-view>
        </view>

        <!-- 商品列表 -->
        <view
          v-for="item in filteredProducts"
          :key="item.productId"
          class="surface-card product-card"
          @tap="goProductDetail(item.productId)"
        >
          <view class="product-card-body">
            <view class="product-card-cover">
              <image
                v-if="item.coverImage"
                class="product-card-image"
                :src="item.coverImage"
                mode="aspectFill"
              />
              <view v-else class="product-card-placeholder">
                <text class="product-card-placeholder-text">{{ item.name.slice(0, 2) }}</text>
              </view>
              <view v-if="item.tag" class="product-card-tag">{{ item.tag }}</view>
            </view>

            <view class="product-card-info">
              <text class="product-card-name">{{ item.name }}</text>
              <text v-if="item.subtitle" class="product-card-subtitle">{{ item.subtitle }}</text>

              <view class="product-card-specs">
                <text v-if="item.includeCount" class="product-card-spec">{{ item.includeCount }}张底片</text>
                <text v-if="item.retouchCount" class="product-card-spec">精修{{ item.retouchCount }}张</text>
                <text v-if="item.shootDuration" class="product-card-spec">{{ item.shootDuration }}</text>
              </view>

              <view class="product-card-price-row">
                <text class="product-card-price">{{ formatPrice(item.price) }}</text>
                <text v-if="item.originalPrice" class="product-card-original">{{ formatOriginalPrice(item.originalPrice) }}</text>
              </view>

              <view v-if="item.applicableCount" class="product-card-meta">
                <text class="product-card-meta-text">适用人数：{{ item.applicableCount }}</text>
              </view>
              <view v-if="item.deliveryCycle" class="product-card-meta">
                <text class="product-card-meta-text">交付周期：{{ item.deliveryCycle }}</text>
              </view>
            </view>
          </view>
        </view>
      </template>

      <view class="replica-tab-safe-area" />
    </view>
  </view>
</template>

<style scoped>
.product-store-bar {
  padding: 20rpx 24rpx;
}

.product-store-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.product-store-copy {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  flex: 1;
  min-width: 0;
}

.product-store-name {
  font-size: 28rpx;
  font-weight: 750;
  color: #1f2528;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-store-addr {
  font-size: 22rpx;
  color: #657078;
}

.product-store-status {
  flex: none;
  min-height: 38rpx;
  padding: 0 14rpx;
  border-radius: 999rpx;
  font-size: 21rpx;
  font-weight: 700;
  line-height: 38rpx;
}

.product-status-open {
  background: #e7f1ef;
  color: #0c5c52;
}

.product-status-closed {
  background: #f3ece4;
  color: #8a6b3f;
}

.product-error-card,
.product-empty-card {
  padding: 48rpx 30rpx;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.product-category-bar {
  margin: 0 -30rpx;
  padding: 0 30rpx;
}

.product-category-scroll {
  white-space: nowrap;
}

.product-category-list {
  display: inline-flex;
  gap: 12rpx;
  padding: 4rpx 0;
}

.product-category-tag {
  display: inline-flex;
  align-items: center;
  min-height: 58rpx;
  padding: 0 22rpx;
  border: 1px solid rgba(207, 217, 215, 0.9);
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.92);
  color: #53615d;
  font-size: 24rpx;
  font-weight: 650;
  white-space: nowrap;
  transition: all 150ms ease;
}

.product-category-tag:active {
  transform: scale(0.97);
}

.product-category-tag-active {
  background: #0c5c52;
  border-color: #0c5c52;
  color: #fff;
}

.product-card {
  overflow: hidden;
  padding: 0;
}

.product-card-body {
  display: flex;
  gap: 20rpx;
  padding: 20rpx;
}

.product-card-cover {
  position: relative;
  flex: none;
  width: 220rpx;
  height: 220rpx;
  border-radius: 16rpx;
  overflow: hidden;
  background: linear-gradient(135deg, #e7f1ef, #d8ebe7);
}

.product-card-image {
  width: 100%;
  height: 100%;
}

.product-card-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #e7f1ef, #d8ebe7);
}

.product-card-placeholder-text {
  font-size: 32rpx;
  font-weight: 700;
  color: #0c5c52;
}

.product-card-tag {
  position: absolute;
  top: 10rpx;
  left: 10rpx;
  min-height: 34rpx;
  padding: 0 12rpx;
  border-radius: 999rpx;
  background: rgba(12, 92, 82, 0.85);
  color: #fff;
  font-size: 19rpx;
  font-weight: 700;
  line-height: 34rpx;
  white-space: nowrap;
}

.product-card-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.product-card-name {
  font-size: 28rpx;
  font-weight: 750;
  color: #1f2528;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-card-subtitle {
  font-size: 22rpx;
  color: #657078;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-card-specs {
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
  margin-top: 4rpx;
}

.product-card-spec {
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  background: #f1f7f5;
  color: #53615d;
  font-size: 20rpx;
  font-weight: 600;
  white-space: nowrap;
}

.product-card-price-row {
  display: flex;
  align-items: baseline;
  gap: 10rpx;
  margin-top: 4rpx;
}

.product-card-price {
  font-size: 32rpx;
  font-weight: 800;
  color: #c04832;
}

.product-card-original {
  font-size: 22rpx;
  color: #a0a8ae;
  text-decoration: line-through;
}

.product-card-meta {
  margin-top: 2rpx;
}

.product-card-meta-text {
  font-size: 20rpx;
  color: #879097;
}
</style>
