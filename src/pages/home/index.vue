<template>
  <view class="home-container">
    <view class="header">
      <view class="header-content">
        <view class="brand-info">
          <text class="brand-name">{{ brandName }}</text>
          <text class="brand-summary">{{ brandSummary }}</text>
        </view>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <swiper class="banner-swiper" indicator-dots indicator-color="rgba(255,255,255,0.5)" indicator-active-color="#fff" autoplay circular>
        <swiper-item v-for="banner in banners" :key="banner.id">
          <image :src="banner.image" class="banner-image" mode="aspectFill" />
        </swiper-item>
      </swiper>

      <view class="section">
        <view class="section-header">
          <text class="section-title">服务分类</text>
        </view>
        <view class="category-grid">
          <view v-for="category in categories" :key="category.id" class="category-item" @click="goToCategory(category.id)">
            <view class="category-icon">{{ category.icon }}</view>
            <text class="category-name">{{ category.name }}</text>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-title">热门套餐</text>
          <text class="section-more" @click="goToProducts">更多</text>
        </view>
        <view class="product-list">
          <view v-for="product in hotProducts" :key="product.id" class="product-card" @click="goToProduct(product.id)">
            <image :src="product.image" class="product-image" mode="aspectFill" />
            <view class="product-info">
              <text class="product-name">{{ product.name }}</text>
              <text class="product-desc">{{ product.description }}</text>
              <view class="product-price-row">
                <text class="product-price">¥{{ product.price }}</text>
                <text v-if="product.originalPrice" class="product-original-price">¥{{ product.originalPrice }}</text>
                <text class="product-sales">已售{{ product.sales }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-title">附近门店</text>
          <text class="section-more" @click="goToStores">更多</text>
        </view>
        <view class="store-list">
          <view v-for="store in nearbyStores" :key="store.id" class="store-card" @click="goToStore(store.id)">
            <image :src="store.image" class="store-image" mode="aspectFill" />
            <view class="store-info">
              <text class="store-name">{{ store.name }}</text>
              <text class="store-address">{{ store.address }}</text>
              <text v-if="store.distance" class="store-distance">{{ store.distance }}km</text>
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useHome } from '@/composables/useHome';

const { brandName, brandSummary, banners, categories, menuItems, loading, loadHome } = useHome();

const hotProducts = ref([
  { id: '1', name: '情侣写真', price: 599, originalPrice: 899, image: '/static/reference-assets/sample-couple-generated.png', description: '浪漫情侣拍摄套餐', sales: 128 },
  { id: '2', name: '全家福', price: 1299, originalPrice: 1699, image: '/static/reference-assets/sample-family-generated.png', description: '温馨家庭拍摄套餐', sales: 86 },
  { id: '3', name: '证件照', price: 99, originalPrice: 159, image: '/static/reference-assets/sample-id-generated.png', description: '专业证件照拍摄', sales: 356 },
]);

const nearbyStores = ref([
  { id: '1', name: '影约云摄影馆', address: '北京市朝阳区三里屯路19号', distance: 1.2, image: '/static/reference-assets/home-mosaic-square-01.jpg' },
  { id: '2', name: '影约云艺术中心', address: '北京市海淀区中关村大街27号', distance: 3.5, image: '/static/reference-assets/home-mosaic-square-02.jpg' },
]);

onMounted(() => {
  loadHome('DEFAULT');
});

function goToCategory(id: string) {
  uni.navigateTo({ url: `/pages/products/index?category=${id}` });
}

function goToProduct(id: string) {
  uni.navigateTo({ url: `/pages/product/detail/index?id=${id}` });
}

function goToProducts() {
  uni.navigateTo({ url: '/pages/products/index' });
}

function goToStore(id: string) {
  uni.navigateTo({ url: `/pages/store/products/index?id=${id}` });
}

function goToStores() {
  uni.switchTab({ url: '/pages/store/list/index' });
}
</script>

<style lang="scss" scoped>
.home-container {
  min-height: 100vh;
  background: #f4f7f6;
}

.header {
  background: linear-gradient(135deg, #0c5c52 0%, #1a7a6f 100%);
  padding: 80rpx 30rpx 60rpx;
  border-radius: 0 0 40rpx 40rpx;
}

.header-content {
  display: flex;
  align-items: center;
}

.brand-info {
  flex: 1;
}

.brand-name {
  display: block;
  font-size: 48rpx;
  font-weight: 700;
  color: #fff;
  margin-bottom: 10rpx;
}

.brand-summary {
  display: block;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.8);
}

.content-scroll {
  height: calc(100vh - 200rpx);
  padding: 20rpx;
}

.banner-swiper {
  height: 300rpx;
  border-radius: 20rpx;
  overflow: hidden;
  margin-bottom: 30rpx;
}

.banner-image {
  width: 100%;
  height: 100%;
}

.section {
  margin-bottom: 30rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
  padding: 0 10rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}

.section-more {
  font-size: 26rpx;
  color: #0c5c52;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20rpx;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx;
  background: #fff;
  border-radius: 16rpx;
}

.category-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #0c5c52 0%, #1a7a6f 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  color: #fff;
  margin-bottom: 12rpx;
}

.category-name {
  font-size: 24rpx;
  color: #666;
}

.product-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.product-card {
  display: flex;
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
}

.product-image {
  width: 200rpx;
  height: 180rpx;
}

.product-info {
  flex: 1;
  padding: 20rpx;
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 8rpx;
}

.product-desc {
  font-size: 24rpx;
  color: #999;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.product-price {
  font-size: 32rpx;
  font-weight: 700;
  color: #e74c3c;
}

.product-original-price {
  font-size: 22rpx;
  color: #ccc;
  text-decoration: line-through;
}

.product-sales {
  font-size: 22rpx;
  color: #999;
  margin-left: auto;
}

.store-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.store-card {
  display: flex;
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
}

.store-image {
  width: 160rpx;
  height: 140rpx;
}

.store-info {
  flex: 1;
  padding: 20rpx;
  display: flex;
  flex-direction: column;
}

.store-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 8rpx;
}

.store-address {
  font-size: 24rpx;
  color: #999;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.store-distance {
  font-size: 22rpx;
  color: #0c5c52;
}

.bottom-space {
  height: 120rpx;
}
</style>
