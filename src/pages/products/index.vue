<template>
  <view class="page-shell">
    <view class="page-content">
      <view class="header">
        <text class="page-title">商品列表</text>
      </view>
      <view class="product-grid">
        <view v-for="product in products" :key="product.id" class="product-card" @click="goProduct(product.id)">
          <image :src="product.image" class="product-image" mode="aspectFill" />
          <view class="product-info">
            <text class="product-name">{{ product.name }}</text>
            <view class="product-price-row">
              <text class="product-price">¥{{ product.price }}</text>
              <text v-if="product.originalPrice" class="product-original-price">¥{{ product.originalPrice }}</text>
              <text class="product-sales">已售{{ product.sales }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onShow } from '@dcloudio/uni-app';
import { getHotProducts } from '@/api/home';

const products = ref([
  { id: '1', name: '情侣写真', price: 599, originalPrice: 899, image: '/static/reference-assets/sample-couple-generated.png', sales: 128 },
  { id: '2', name: '全家福', price: 1299, originalPrice: 1699, image: '/static/reference-assets/sample-family-generated.png', sales: 86 },
  { id: '3', name: '证件照', price: 99, originalPrice: 159, image: '/static/reference-assets/sample-id-generated.png', sales: 356 },
]);

onShow(() => {
  getHotProducts().then(res => {
    if (res?.length) {
      products.value = res;
    }
  }).catch(() => {});
});

function goProduct(id: string) {
  uni.navigateTo({ url: `/pages/product/detail/index?id=${id}` });
}
</script>

<style lang="scss" scoped>
.page-shell {
  min-height: 100vh;
  background: #f4f7f6;
}

.page-content {
  padding: 20rpx;
}

.header {
  margin-bottom: 20rpx;
}

.page-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #333;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20rpx;
}

.product-card {
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 240rpx;
}

.product-info {
  padding: 16rpx;
}

.product-name {
  font-size: 26rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 8rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price-row {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.product-price {
  font-size: 28rpx;
  font-weight: 700;
  color: #e74c3c;
}

.product-original-price {
  font-size: 20rpx;
  color: #ccc;
  text-decoration: line-through;
}

.product-sales {
  font-size: 20rpx;
  color: #999;
  margin-left: auto;
}
</style>
