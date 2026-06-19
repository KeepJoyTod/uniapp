<template>
  <view class="page-shell">
    <view class="page-content">
      <view class="card">
        <text class="section-title">联系客服</text>
        <view class="contact-info">
          <view class="contact-item">
            <text class="contact-label">客服电话</text>
            <text class="contact-value" @click="callPhone">400-888-8888</text>
          </view>
          <view class="contact-item">
            <text class="contact-label">工作时间</text>
            <text class="contact-value">周一至周日 9:00-18:00</text>
          </view>
          <view class="contact-item">
            <text class="contact-label">微信公众号</text>
            <text class="contact-value">影约云</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
function callPhone() {
  uni.makePhoneCall({
    phoneNumber: '4008888888'
  });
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
  padding: 30rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 24rpx;
}

.contact-info {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.contact-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.contact-label {
  font-size: 28rpx;
  color: #666;
}

.contact-value {
  font-size: 28rpx;
  color: #0c5c52;
  font-weight: 500;
}
</style>
