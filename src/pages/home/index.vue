<script setup lang="ts">
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { useHome } from '@/composables/useHome';
import { openPage } from '@/utils/navigation';

const brandCode = ref(import.meta.env.VITE_BRAND_CODE || 'yingyue');
const { brandName, banners, categories, menuItems, serviceNotice, loading, loadHome } = useHome();

onShow(() => {
  loadHome(brandCode.value);
});

function onBannerTap(banner: { linkType?: string; linkTarget?: string }) {
  navigateByLink(banner.linkType, banner.linkTarget);
}

function onCategoryTap(cat: { linkType?: string; linkTarget?: string; name: string }) {
  navigateByLink(cat.linkType, cat.linkTarget);
}

function onMenuItemTap(item: { linkType?: string; linkTarget?: string }) {
  navigateByLink(item.linkType, item.linkTarget);
}

function navigateByLink(linkType?: string, linkTarget?: string) {
  if (!linkType || !linkTarget) return;
  switch (linkType) {
    case 'INTERNAL':
      openPage(linkTarget);
      break;
    case 'PRODUCT':
      openPage(`/pages/store/products/index?storeId=${encodeURIComponent(linkTarget)}`);
      break;
    case 'STORE':
      openPage('/pages/store/list/index');
      break;
    default:
      break;
  }
}

function goStoreList() {
  openPage('/pages/store/list/index');
}

function goOrderQuery() {
  openPage('/pages/order/query/index');
}
</script>

<template>
  <view class="replica-page">
    <view class="page-content stack">
      <!-- 品牌头部 -->
      <view class="hero-panel">
        <view class="brand-row">
          <view class="brand-lockup">
            <view class="brand-mark">影</view>
            <text class="brand-name">{{ brandName }}</text>
          </view>
          <text class="chip chip-neutral">影楼预约</text>
        </view>
        <view class="hero-title">记录每个重要时刻</view>
        <view class="hero-copy">专业摄影预约平台，为您打造专属影像体验</view>
        <view class="hero-meta">
          <text class="hero-meta-chip">在线预约</text>
          <text class="hero-meta-chip">专业团队</text>
          <text class="hero-meta-chip">品质保障</text>
        </view>
      </view>

      <!-- 轮播区域 -->
      <view v-if="banners.length" class="home-banner-section">
        <swiper
          class="home-banner-swiper"
          :indicator-dots="banners.length > 1"
          indicator-color="rgba(255,255,255,0.4)"
          indicator-active-color="#ffffff"
          :autoplay="true"
          :interval="4000"
          :circular="true"
        >
          <swiper-item v-for="banner in banners" :key="banner.bannerId" @tap="onBannerTap(banner)">
            <image class="home-banner-image" :src="banner.imageUrl" mode="aspectFill" />
          </swiper-item>
        </swiper>
      </view>

      <!-- 骨架屏加载态 -->
      <template v-if="loading">
        <view class="skeleton-card">
          <view class="skeleton-line" style="width: 60%" />
          <view class="skeleton-line" style="width: 40%" />
          <view class="skeleton-block" />
        </view>
      </template>

      <!-- 快捷入口菜单 -->
      <view v-if="menuItems.length && !loading" class="surface-card home-menu-card">
        <view class="section-title">快捷服务</view>
        <view class="home-menu-grid">
          <view
            v-for="item in menuItems"
            :key="item.menuItemId"
            class="home-menu-item"
            @tap="onMenuItemTap(item)"
          >
            <view class="home-menu-icon">
              <text v-if="item.icon">{{ item.icon }}</text>
            </view>
            <text class="home-menu-label">{{ item.label }}</text>
          </view>
        </view>
      </view>

      <!-- 门店入口 -->
      <view class="surface-card home-store-entry" @tap="goStoreList">
        <view class="home-store-row">
          <view class="home-store-copy">
            <text class="section-title">选择门店</text>
            <text class="subtitle">查看附近门店，了解更多服务详情</text>
          </view>
          <text class="link-text">查看全部</text>
        </view>
      </view>

      <!-- 订单查询入口 -->
      <view class="surface-card home-order-entry" @tap="goOrderQuery">
        <view class="home-store-row">
          <view class="home-store-copy">
            <text class="section-title">订单查询</text>
            <text class="subtitle">查看您的预约订单和拍摄进度</text>
          </view>
          <text class="link-text">查询</text>
        </view>
      </view>

      <!-- 样片分类 -->
      <view v-if="categories.length && !loading" class="surface-card home-category-card">
        <view class="section-title">样片分类</view>
        <view class="subtitle" style="margin-top: 6rpx">浏览不同风格的样片，找到您喜欢的类型</view>
        <view class="home-category-grid">
          <view
            v-for="cat in categories"
            :key="cat.categoryId"
            class="home-category-item"
            @tap="onCategoryTap(cat)"
          >
            <view class="home-category-cover">
              <image
                v-if="cat.imageUrl"
                class="home-category-image"
                :src="cat.imageUrl"
                mode="aspectFill"
              />
              <view v-else class="home-category-placeholder">
                <text class="home-category-placeholder-text">{{ cat.name.slice(0, 1) }}</text>
              </view>
            </view>
            <text class="home-category-name">{{ cat.name }}</text>
          </view>
        </view>
      </view>

      <!-- 服务说明 -->
      <view v-if="serviceNotice && !loading" class="surface-card home-notice-card">
        <view class="section-title">预约须知</view>
        <text class="home-notice-text">{{ serviceNotice }}</text>
      </view>

      <!-- 底部留白 -->
      <view class="replica-tab-safe-area" />
    </view>
  </view>
</template>

<style scoped>
.home-banner-section {
  margin-bottom: 0;
}

.home-banner-swiper {
  width: 100%;
  height: 300rpx;
  border-radius: 22rpx;
  overflow: hidden;
}

.home-banner-image {
  width: 100%;
  height: 300rpx;
  border-radius: 22rpx;
}

.home-menu-card {
  padding-bottom: 20rpx;
}

.home-menu-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18rpx 0;
  margin-top: 20rpx;
}

.home-menu-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
}

.home-menu-item:active {
  opacity: 0.7;
}

.home-menu-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 84rpx;
  height: 84rpx;
  border-radius: 22rpx;
  background: linear-gradient(135deg, #e7f1ef, #d8ebe7);
  font-size: 36rpx;
  color: #0c5c52;
}

.home-menu-label {
  font-size: 22rpx;
  font-weight: 600;
  color: #1f2528;
  text-align: center;
}

.home-store-entry,
.home-order-entry {
  cursor: pointer;
}

.home-store-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
}

.home-store-copy {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.home-category-card {
  padding-bottom: 20rpx;
}

.home-category-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 20rpx;
  margin-top: 20rpx;
}

.home-category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
}

.home-category-item:active {
  opacity: 0.7;
}

.home-category-cover {
  width: 100%;
  aspect-ratio: 1;
  border-radius: 18rpx;
  overflow: hidden;
  background: linear-gradient(135deg, #e7f1ef, #d8ebe7);
}

.home-category-image {
  width: 100%;
  height: 100%;
}

.home-category-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.home-category-placeholder-text {
  font-size: 40rpx;
  font-weight: 700;
  color: #0c5c52;
}

.home-category-name {
  font-size: 22rpx;
  font-weight: 600;
  color: #1f2528;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 100%;
}

.home-notice-card {
  padding-bottom: 20rpx;
}

.home-notice-text {
  margin-top: 12rpx;
  font-size: 24rpx;
  line-height: 1.65;
  color: #657078;
}
</style>
