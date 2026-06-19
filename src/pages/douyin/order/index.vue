<template>
  <view class="page-shell">
    <view class="page-content">
      <view class="card">
        <text class="section-title">抖音下单</text>
        <text class="section-desc">抖音小程序下单入口开发中，请使用微信小程序或H5预约。</text>
        <button class="btn-secondary" @click="goBack">返回</button>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
function goBack() {
  uni.navigateBack();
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

.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 40rpx 30rpx;
  text-align: center;
}

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 16rpx;
}

.section-desc {
  font-size: 26rpx;
  color: #666;
  display: block;
  margin-bottom: 30rpx;
  line-height: 1.6;
}

.btn-secondary {
  background: #f4f7f6;
  color: #0c5c52;
  border: 2rpx solid #0c5c52;
  border-radius: 40rpx;
  padding: 24rpx 48rpx;
  font-size: 28rpx;
}
</style>
