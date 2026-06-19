<template>
  <view class="page-shell">
    <view class="page-content">
      <view class="product-detail">
        <image :src="product.image" class="product-image" mode="aspectFill" />
        <view class="product-info">
          <text class="product-name">{{ product.name }}</text>
          <view class="price-row">
            <text class="price">¥{{ product.price }}</text>
            <text v-if="product.originalPrice" class="original-price">¥{{ product.originalPrice }}</text>
          </view>
          <text class="description">{{ product.description }}</text>
        </view>
        <view class="action-bar">
          <button class="btn-primary" @click="bookNow">立即预约</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onLoad } from '@dcloudio/uni-app';

const product = ref({
  id: '',
  name: '摄影套餐',
  price: 0,
  originalPrice: 0,
  image: '',
  description: ''
});

onLoad((query) => {
  const id = String(query?.id || '').trim();
  // 加载商品详情
});

function bookNow() {
  uni.switchTab({ url: '/pages/store/list/index' });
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

.product-detail {
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 400rpx;
}

.product-info {
  padding: 30rpx;
}

.product-name {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 16rpx;
}

.price-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.price {
  font-size: 40rpx;
  font-weight: 700;
  color: #e74c3c;
}

.original-price {
  font-size: 26rpx;
  color: #ccc;
  text-decoration: line-through;
}

.description {
  font-size: 28rpx;
  color: #666;
  line-height: 1.6;
}

.action-bar {
  padding: 20rpx 30rpx 40rpx;
}

.btn-primary {
  width: 100%;
  background: linear-gradient(135deg, #0c5c52 0%, #1a7a6f 100%);
  color: #fff;
  border-radius: 40rpx;
  border: none;
  padding: 24rpx;
  font-size: 32rpx;
  font-weight: 500;
}
</style>
