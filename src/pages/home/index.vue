<script setup lang="ts">
import { computed, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import UniIcons from '@dcloudio/uni-ui/lib/uni-icons/uni-icons.vue';
import { useHome } from '@/composables/useHome';
import type { HomeBanner, HomeCategory, HomeMenuItem } from '@/types/home';
import { openExternalWebView, openPage } from '@/utils/navigation';
import { pickReferenceImage, referenceAssets } from '@/utils/referenceAssets';

const brandCode = ref(import.meta.env.VITE_BRAND_CODE || 'yingyue');
const selectedCategoryId = ref('');

const {
  brandName,
  brandLogo,
  brandSummary,
  banners,
  categories,
  menuItems,
  serviceNotice,
  loading,
  error,
  loadHome,
} = useHome();

const fallbackMenus: HomeMenuItem[] = [
  { menuItemId: 'appointment', label: '预约时间', linkType: 'STORE' },
  { menuItemId: 'orders', label: '我的订单', linkType: 'ORDER' },
  { menuItemId: 'notice', label: '拍摄须知', linkType: 'NOTICE' },
  { menuItemId: 'stores', label: '门店地址', linkType: 'STORE' },
  { menuItemId: 'service', label: '联系客服', linkType: 'WECHAT_SERVICE' },
  { menuItemId: 'samples', label: '样片首页', linkType: 'SAMPLES' },
];

const fallbackCategories: HomeCategory[] = [
  { categoryId: 'fallback-portrait', name: '形象照', imageUrl: referenceAssets.categoryPortraits[0], linkType: 'STORE' },
  { categoryId: 'fallback-family', name: '亲子照', imageUrl: referenceAssets.categoryPortraits[1], linkType: 'STORE' },
  { categoryId: 'fallback-id', name: '证件照', imageUrl: referenceAssets.categoryPortraits[2], linkType: 'STORE' },
  { categoryId: 'fallback-couple', name: '情侣照', imageUrl: referenceAssets.categoryPortraits[3], linkType: 'STORE' },
];

const menuItemIconMap: Record<string, string> = {
  appointment: 'calendar',
  orders: 'compose',
  notice: 'camera',
  stores: 'map-pin',
  service: 'phone',
  samples: 'images',
  '预约时间': 'calendar',
  '选择门店': 'calendar',
  '我的订单': 'compose',
  '拍摄须知': 'camera',
  '预约须知': 'camera',
  '门店地址': 'map-pin',
  '联系客服': 'phone',
  '样片首页': 'images',
};

const heroSlides = computed<HomeBanner[]>(() => {
  if (banners.value.length) {
    return banners.value.map((banner, index) => ({
      ...banner,
      imageUrl: banner.imageUrl || pickReferenceImage(referenceAssets.homeHeroSlides, index),
    }));
  }
  return referenceAssets.homeHeroSlides.map((imageUrl, index) => ({
    bannerId: `reference-hero-${index}`,
    imageUrl,
    title: index === 0 ? '记录每个重要时刻' : '预约专业影像服务',
    linkType: 'STORE',
  }));
});

const displayedMenuItems = computed(() => (menuItems.value.length ? menuItems.value : fallbackMenus).slice(0, 6));
const displayedCategories = computed(() => (categories.value.length ? categories.value : fallbackCategories));
const homeServiceEntries = computed(() =>
  displayedMenuItems.value.map((item) => ({
    ...item,
    iconType: resolveMenuIcon(item),
  })),
);
const activeCategoryIndex = computed(() => {
  const index = displayedCategories.value.findIndex((item) => item.categoryId === selectedCategoryId.value);
  return index >= 0 ? index : 0;
});
const activeCategory = computed(() => displayedCategories.value[activeCategoryIndex.value]);
const activeCategoryImage = computed(() => categoryImage(activeCategory.value, activeCategoryIndex.value));
const sampleSlides = computed(() =>
  referenceAssets.sampleLibrary.map((sample, index) => ({
    ...sample,
    categoryId: displayedCategories.value[index]?.categoryId || '',
  })),
);

onShow(() => {
  loadHome(brandCode.value);
});

function categoryImage(cat: HomeCategory | undefined, index: number) {
  return cat?.imageUrl || pickReferenceImage(referenceAssets.categoryPortraits, index);
}

function resolveMenuIcon(item: HomeMenuItem) {
  return (
    menuItemIconMap[item.menuItemId] ||
    menuItemIconMap[item.label] ||
    ({
      STORE: 'map-pin',
      ORDER: 'compose',
      NOTICE: 'camera',
      WECHAT_SERVICE: 'phone',
      SAMPLES: 'images',
      EXTERNAL: 'paperplane',
      INTERNAL: 'compose',
      PRODUCT: 'shop',
    } as Record<string, string>)[item.linkType || ''] ||
    'paperplane'
  );
}

function onBannerTap(banner: { linkType?: string; linkTarget?: string; title?: string }) {
  navigateByLink(banner.linkType, banner.linkTarget, banner.title);
}

function onCategoryTap(cat: { linkType?: string; linkTarget?: string; name: string }) {
  navigateByLink(cat.linkType, cat.linkTarget, cat.name);
}

function onMenuItemTap(item: { linkType?: string; linkTarget?: string; label?: string }) {
  navigateByLink(item.linkType, item.linkTarget, item.label);
}

function selectCategory(categoryId: string) {
  selectedCategoryId.value = categoryId;
}

function navigateByLink(linkType?: string, linkTarget?: string, title?: string) {
  switch (linkType) {
    case 'INTERNAL':
      if (linkTarget) openPage(linkTarget);
      break;
    case 'PRODUCT':
      if (linkTarget) openPage(`/pages/product/detail/index?productId=${encodeURIComponent(linkTarget)}`);
      break;
    case 'STORE':
      openPage('/pages/store/list/index');
      break;
    case 'ORDER':
      openPage('/pages/customer/orders/index');
      break;
    case 'NOTICE':
      openPage('/pages/help/shooting-notice/index');
      break;
    case 'WECHAT_SERVICE':
      openPage('/pages/help/contact-service/index');
      break;
    case 'EXTERNAL':
      if (linkTarget) {
        openExternalWebView(linkTarget, title || '外部页面');
      } else {
        uni.showToast({ title: '外部链接未配置', icon: 'none' });
      }
      break;
    case 'SAMPLES':
      if (!categories.value.length) {
        uni.showToast({ title: '样片分类待配置', icon: 'none' });
      }
      break;
    default:
      break;
  }
}

function goStoreList() {
  openPage('/pages/store/list/index');
}

function goOrderQuery() {
  openPage('/pages/customer/orders/index');
}

function retryHome() {
  loadHome(brandCode.value);
}
</script>

<template>
  <view class="replica-page home-photo-page">
    <view class="page-content home-photo-content">
      <view class="home-photo-hero">
        <swiper
          class="home-hero-swiper"
          :indicator-dots="heroSlides.length > 1"
          indicator-color="rgba(255,255,255,0.42)"
          indicator-active-color="#ffffff"
          :autoplay="true"
          :interval="4200"
          :circular="true"
        >
          <swiper-item v-for="banner in heroSlides" :key="banner.bannerId" @tap="onBannerTap(banner)">
            <image class="home-hero-image" :src="banner.imageUrl" mode="aspectFill" />
          </swiper-item>
        </swiper>
        <view class="home-hero-brand">
          <view class="brand-lockup">
            <image v-if="brandLogo" class="brand-logo" :src="brandLogo" mode="aspectFit" />
            <view v-else class="brand-mark">影</view>
            <text class="brand-name">{{ brandName }}</text>
          </view>
          <text class="home-hero-chip">影楼预约</text>
        </view>
      </view>

      <view class="surface-card home-booking-panel">
        <view class="home-booking-head">
          <view class="home-booking-copy">
            <text class="home-booking-title">记录每个重要时刻</text>
            <text class="home-booking-subtitle">{{ brandSummary }}</text>
          </view>
          <button class="home-booking-primary" @tap="goStoreList">立即预约</button>
        </view>
        <view class="home-service-section">
          <view class="home-service-grid">
            <button
              v-for="item in homeServiceEntries"
              :key="item.menuItemId"
              class="home-service-button"
              @tap="onMenuItemTap(item)"
            >
              <UniIcons class="home-service-icon" :type="item.iconType" color="#606773" size="68rpx" />
              <text class="home-service-title">{{ item.label }}</text>
            </button>
          </view>
        </view>
      </view>

      <template v-if="loading">
        <view class="surface-card skeleton-card">
          <view class="skeleton-line" style="width: 60%" />
          <view class="skeleton-line" style="width: 42%" />
          <view class="skeleton-block" />
        </view>
      </template>

      <view v-else-if="error" class="home-inline-warning">
        <view class="home-inline-warning-copy">
          <text class="home-inline-warning-title">首页内容加载失败</text>
          <text class="home-inline-warning-text">{{ error }}。已先展示授权素材，可稍后重试。</text>
        </view>
        <button class="home-inline-warning-action" @tap="retryHome">重试</button>
      </view>

      <view class="home-mosaic-section">
        <view class="home-section-head">
          <text class="section-title">热门样片</text>
          <text class="link-text" @tap="goStoreList">去预约</text>
        </view>
        <swiper
          class="home-sample-swiper"
          indicator-color="rgba(255,255,255,0.46)"
          indicator-active-color="#ffffff"
          :indicator-dots="sampleSlides.length > 1"
          :autoplay="true"
          :interval="3200"
          :duration="420"
          :circular="true"
        >
          <swiper-item
            v-for="sample in sampleSlides"
            :key="sample.id"
            class="home-sample-slide"
            @tap="sample.categoryId ? selectCategory(sample.categoryId) : goStoreList()"
          >
            <image class="home-sample-image" :src="sample.imageUrl" mode="aspectFill" />
            <view class="home-sample-shade" />
            <view class="home-sample-copy">
              <text class="home-sample-title">{{ sample.title }}</text>
              <text class="home-sample-subtitle">{{ sample.subtitle }}</text>
            </view>
          </swiper-item>
        </swiper>
      </view>

      <view class="home-season-section">
        <view class="home-section-head">
          <text class="section-title">本季推荐</text>
          <text class="home-section-note">照片展示优先，套餐以下单页为准</text>
        </view>
        <scroll-view scroll-x class="home-hot-scroll">
          <view class="home-hot-list">
            <view
              v-for="sample in sampleSlides"
              :key="sample.id"
              class="home-hot-card"
              @tap="goStoreList"
            >
              <image class="home-hot-image" :src="sample.imageUrl" mode="aspectFill" />
              <view class="home-hot-copy">
                <text class="home-hot-title">{{ sample.title }}</text>
                <text class="home-hot-subtitle">选门店后查看可预约档期</text>
              </view>
            </view>
          </view>
        </scroll-view>
      </view>

      <view class="surface-card home-category-panel">
        <view class="home-section-head">
          <text class="section-title">样片分类</text>
          <text class="home-section-note">按风格查看照片</text>
        </view>
        <scroll-view scroll-x class="home-category-tabs-scroll">
          <view class="home-category-tabs">
            <button
              v-for="cat in displayedCategories"
              :key="cat.categoryId"
              class="home-category-tab"
              :class="{ 'home-category-tab-active': activeCategory?.categoryId === cat.categoryId }"
              @tap="selectCategory(cat.categoryId)"
            >
              {{ cat.name }}
            </button>
          </view>
        </scroll-view>
        <view v-if="activeCategory" class="home-category-feature" @tap="onCategoryTap(activeCategory)">
          <image class="home-category-feature-image" :src="activeCategoryImage" mode="aspectFill" />
          <view class="home-category-feature-copy">
            <text class="home-category-feature-name">{{ activeCategory.name }}</text>
            <text class="home-category-feature-subtitle">浏览风格后选择门店与档期</text>
          </view>
        </view>
      </view>

      <view v-if="serviceNotice && !loading" class="surface-card home-notice-card">
        <view class="section-title">预约须知</view>
        <text class="home-notice-text">{{ serviceNotice }}</text>
      </view>

      <view class="replica-tab-safe-area" />
    </view>
  </view>
</template>

<style scoped>
.home-photo-page {
  padding-top: 0;
  background:
    linear-gradient(180deg, #eef5f2 0%, rgba(244, 247, 246, 0) 460rpx),
    #f4f7f6;
}

.home-photo-content {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
  padding-top: 24rpx;
}

.home-photo-hero {
  position: relative;
  overflow: hidden;
  border-radius: 24rpx;
  background: #dfe9e6;
  box-shadow: 0 18rpx 48rpx rgba(31, 45, 49, 0.09);
}

.home-hero-swiper,
.home-hero-image {
  width: 100%;
  height: 520rpx;
}

.home-hero-brand {
  position: absolute;
  left: 22rpx;
  right: 22rpx;
  top: 22rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
  padding: 14rpx 16rpx;
  border-radius: 18rpx;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 10rpx 24rpx rgba(31, 45, 49, 0.08);
}

.brand-logo {
  width: 50rpx;
  height: 50rpx;
  border-radius: 16rpx;
  background: #eaf3f1;
}

.home-hero-brand .brand-mark {
  background: #0c5c52;
  color: #fff;
}

.home-hero-brand .brand-name {
  color: #1f2528;
}

.home-hero-chip {
  flex: none;
  min-height: 42rpx;
  padding: 0 16rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.86);
  color: #123d38;
  font-size: 22rpx;
  font-weight: 780;
  line-height: 42rpx;
}

.home-booking-panel {
  position: relative;
  z-index: 2;
  margin-top: -54rpx;
  padding: 26rpx;
  border-color: rgba(255, 255, 255, 0.92);
}

.home-booking-head,
.home-section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
}

.home-booking-copy {
  flex: 1;
  min-width: 0;
}

.home-booking-title,
.home-booking-subtitle,
.home-service-title,
.home-section-note,
.home-hot-title,
.home-hot-subtitle,
.home-category-feature-name,
.home-category-feature-subtitle {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
}

.home-booking-title {
  color: #1f2528;
  font-size: 34rpx;
  font-weight: 840;
  line-height: 1.2;
}

.home-booking-subtitle {
  margin-top: 8rpx;
  color: #657078;
  font-size: 23rpx;
  line-height: 1.45;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.home-booking-primary {
  flex: none;
  width: auto;
  min-width: 156rpx;
  min-height: 68rpx;
  margin: 0;
  padding: 0 24rpx;
  border: 0;
  border-radius: 16rpx;
  background: #0c5c52;
  color: #fff;
  font-size: 25rpx;
  font-weight: 800;
  line-height: 68rpx;
}

.home-booking-primary::after,
.home-category-tab::after,
.home-service-button::after {
  border: 0;
}

.home-service-section {
  margin-top: 8rpx;
}

.home-service-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 28rpx 12rpx;
}

.home-service-button {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 0;
  min-height: 176rpx;
  margin: 0;
  padding: 8rpx 4rpx;
  flex-direction: column;
  border: 0;
  border-radius: 0;
  background: transparent;
  color: #1f2528;
  line-height: normal;
  transition: transform 120ms ease, opacity 120ms ease, background-color 120ms ease;
}

.home-service-icon {
  margin-bottom: 20rpx;
}

.home-service-title {
  color: #23282d;
  font-size: 38rpx;
  font-weight: 500;
  line-height: 1.18;
  text-align: center;
  white-space: nowrap;
}

.home-inline-warning {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
  padding: 18rpx 20rpx;
  border: 1px solid rgba(184, 91, 51, 0.18);
  border-radius: 18rpx;
  background: #fffaf2;
}

.home-inline-warning-copy {
  display: flex;
  flex: 1;
  min-width: 0;
  flex-direction: column;
  gap: 6rpx;
}

.home-inline-warning-title,
.home-inline-warning-text {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
}

.home-inline-warning-title {
  color: #9a4e1f;
  font-size: 23rpx;
  font-weight: 800;
  line-height: 1.25;
}

.home-inline-warning-text {
  color: #7a6254;
  font-size: 21rpx;
  line-height: 1.38;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.home-inline-warning-action {
  flex: none;
  width: auto;
  min-width: 96rpx;
  min-height: 56rpx;
  margin: 0;
  padding: 0 18rpx;
  border: 0;
  border-radius: 999rpx;
  background: #fff;
  color: #9a4e1f;
  font-size: 22rpx;
  font-weight: 760;
  line-height: 56rpx;
}

.home-inline-warning-action::after {
  border: 0;
}

.home-mosaic-section,
.home-season-section {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.home-section-note {
  flex: none;
  color: #697779;
  font-size: 21rpx;
  line-height: 1.35;
  text-align: right;
}

.home-mosaic-grid {
  display: none;
}

.home-sample-swiper {
  overflow: hidden;
  width: 100%;
  height: 430rpx;
  border-radius: 20rpx;
  background: #dfe9e6;
  box-shadow: 0 14rpx 36rpx rgba(31, 45, 49, 0.06);
}

.home-sample-slide {
  position: relative;
  overflow: hidden;
  border-radius: 20rpx;
}

.home-sample-image,
.home-hot-image,
.home-category-feature-image {
  display: block;
  width: 100%;
  height: 100%;
}

.home-sample-shade {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(180deg, rgba(12, 19, 19, 0) 42%, rgba(12, 19, 19, 0.58) 100%),
    linear-gradient(90deg, rgba(12, 19, 19, 0.18), rgba(12, 19, 19, 0) 52%);
}

.home-sample-copy {
  position: absolute;
  left: 22rpx;
  right: 22rpx;
  bottom: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.home-sample-title,
.home-sample-subtitle {
  display: block;
  overflow: hidden;
  color: #fff;
  text-overflow: ellipsis;
  text-shadow: 0 4rpx 14rpx rgba(0, 0, 0, 0.24);
}

.home-sample-title {
  font-size: 34rpx;
  font-weight: 840;
  line-height: 1.2;
  white-space: nowrap;
}

.home-sample-subtitle {
  max-width: 560rpx;
  font-size: 22rpx;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.home-hot-scroll,
.home-category-tabs-scroll {
  margin: 0 -30rpx;
  padding: 0 30rpx;
  white-space: nowrap;
}

.home-hot-list {
  display: inline-flex;
  gap: 16rpx;
  padding: 0 30rpx 4rpx;
}

.home-hot-card {
  overflow: hidden;
  width: 316rpx;
  border-radius: 20rpx;
  background: #fff;
  border: 1px solid rgba(207, 217, 215, 0.9);
  box-shadow: 0 14rpx 36rpx rgba(31, 45, 49, 0.06);
}

.home-hot-image {
  height: 210rpx;
}

.home-hot-copy {
  padding: 18rpx;
}

.home-hot-title {
  color: #1f2528;
  font-size: 26rpx;
  font-weight: 820;
  line-height: 1.25;
  white-space: nowrap;
}

.home-hot-subtitle {
  margin-top: 8rpx;
  color: #657078;
  font-size: 21rpx;
  line-height: 1.35;
  white-space: nowrap;
}

.home-category-panel {
  padding: 24rpx;
}

.home-category-tabs {
  display: inline-flex;
  gap: 12rpx;
  padding: 18rpx 30rpx 18rpx;
}

.home-category-tab {
  width: auto;
  min-height: 58rpx;
  margin: 0;
  padding: 0 24rpx;
  border: 1px solid rgba(207, 217, 215, 0.9);
  border-radius: 999rpx;
  background: #fff;
  color: #53615d;
  font-size: 24rpx;
  font-weight: 760;
  line-height: 58rpx;
}

.home-category-tab-active {
  border-color: #0c5c52;
  background: #0c5c52;
  color: #fff;
}

.home-category-feature {
  position: relative;
  overflow: hidden;
  height: 360rpx;
  border-radius: 20rpx;
  background: #dfe9e6;
}

.home-category-feature-copy {
  position: absolute;
  left: 18rpx;
  right: 18rpx;
  bottom: 18rpx;
  padding: 18rpx;
  border-radius: 16rpx;
  background: rgba(18, 37, 37, 0.62);
}

.home-category-feature-name {
  color: #fff;
  font-size: 30rpx;
  font-weight: 840;
  line-height: 1.22;
  white-space: nowrap;
}

.home-category-feature-subtitle {
  margin-top: 8rpx;
  color: rgba(255, 255, 255, 0.78);
  font-size: 22rpx;
  line-height: 1.35;
  white-space: nowrap;
}

.home-notice-card {
  padding-bottom: 20rpx;
}

.home-notice-text {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  line-height: 1.65;
  color: #657078;
}

.home-service-button:active,
.home-booking-primary:active,
.home-hot-card:active,
.home-category-feature:active {
  transform: scale(0.985);
  opacity: 0.9;
}

@media (max-width: 360px) {
  .home-hero-swiper,
  .home-hero-image {
    height: 470rpx;
  }

  .home-booking-head {
    align-items: stretch;
    flex-direction: column;
  }

  .home-booking-primary {
    width: 100%;
  }

  .home-service-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 24rpx 18rpx;
  }

  .home-mosaic-grid {
    display: none;
  }

  .home-sample-swiper {
    height: 386rpx;
  }
}
</style>
