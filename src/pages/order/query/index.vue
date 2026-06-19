<template>
  <view class="page-shell">
    <view class="page-content">
      <view class="search-card">
        <input v-model="orderNo" class="input" placeholder="请输入订单号" />
        <button class="btn-primary" @click="queryOrder">查询</button>
      </view>
      <view v-if="order" class="order-detail card">
        <text class="order-title">{{ order.productName }}</text>
        <text class="order-status">{{ order.status }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue';

const orderNo = ref('');
const order = ref(null);

function queryOrder() {
  // 查询订单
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

.search-card {
  display: flex;
  gap: 16rpx;
  background: #fff;
  padding: 20rpx;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
}

.input {
  flex: 1;
  height: 80rpx;
  border: 1rpx solid #ddd;
  border-radius: 8rpx;
  padding: 0 16rpx;
  font-size: 28rpx;
}

.btn-primary {
  background: linear-gradient(135deg, #0c5c52 0%, #1a7a6f 100%);
  color: #fff;
  border: none;
  border-radius: 8rpx;
  padding: 0 32rpx;
  font-size: 28rpx;
}

.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
}

.order-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 12rpx;
}

.order-status {
  font-size: 26rpx;
  color: #0c5c52;
}
</style>
