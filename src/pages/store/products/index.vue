<template>
  <view class="page-shell">
    <view class="page-content">
      <view class="header">
        <text class="page-title">门店商品</text>
      </view>
      <view class="product-list">
        <view v-for="product in products" :key="product.id" class="product-card" @click="goProduct(product.id)">
          <image :src="product.image" class="product-image" mode="aspectFill" />
          <view class="product-info">
            <text class="product-name">{{ product.name }}</text>
            <text class="product-desc">{{ product.description }}</text>
            <view class="product-price-row">
              <text class="product-price">¥{{ product.price }}</text>
              <text v-if="product.originalPrice" class="product-original-price">¥{{ product.originalPrice }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onLoad } from '@dcloudio/uni-app';
import { useStoreProducts } from '@/composables/useStoreProducts';

const storeId = ref('');
const { products, loading, loadProducts } = useStoreProducts();

onLoad((query) => {
  storeId.value = String(query?.storeId || '').trim();
  if (storeId.value) {
    loadProducts(storeId.value);
  }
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
</style>
