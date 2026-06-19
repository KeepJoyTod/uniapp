<template>
  <view class="page-shell">
    <view class="page-content">
      <view class="result-card">
        <view class="result-icon" :class="resultClass">{{ resultIcon }}</view>
        <text class="result-title">{{ resultTitle }}</text>
        <text class="result-message">{{ resultMessage }}</text>
        <view class="result-actions">
          <button class="btn-primary" @click="goBack">返回相册</button>
          <button class="btn-secondary" @click="goHome">返回首页</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { onLoad } from '@dcloudio/uni-app';

const status = ref('success');

const resultIcon = computed(() => {
  if (status.value === 'success') return '✓';
  if (status.value === 'error') return '✗';
  return '!';
});

const resultClass = computed(() => ({
  'result-icon-success': status.value === 'success',
  'result-icon-error': status.value === 'error',
  'result-icon-warning': status.value === 'warning',
}));

const resultTitle = computed(() => {
  if (status.value === 'success') return '提交成功';
  if (status.value === 'error') return '提交失败';
  return '操作提示';
});

const resultMessage = computed(() => {
  if (status.value === 'success') return '您的选片已成功提交，门店会尽快处理。';
  if (status.value === 'error') return '提交失败，请稍后重试或联系门店。';
  return '请查看详细信息。';
});

onLoad((query) => {
  status.value = String(query?.status || 'success').trim();
});

function goBack() {
  uni.navigateBack({
    fail: () => {
      uni.switchTab({ url: '/pages/pickup/albums/index' });
    }
  });
}

function goHome() {
  uni.switchTab({ url: '/pages/home/index' });
}
</script>

<style lang="scss" scoped>
.page-shell {
  min-height: 100vh;
  background: #f4f7f6;
}

.page-content {
  padding: 40rpx 20rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 80rpx);
}

.result-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 60rpx 40rpx;
  text-align: center;
  width: 100%;
  max-width: 600rpx;
}

.result-icon {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 60rpx;
  margin: 0 auto 30rpx;
}

.result-icon-success {
  background: #e8f5f3;
  color: #0c5c52;
}

.result-icon-error {
  background: #fef0ef;
  color: #e74c3c;
}

.result-icon-warning {
  background: #fef9e7;
  color: #f39c12;
}

.result-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 16rpx;
}

.result-message {
  font-size: 28rpx;
  color: #666;
  display: block;
  margin-bottom: 40rpx;
  line-height: 1.6;
}

.result-actions {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.btn-primary {
  width: 100%;
  background: linear-gradient(135deg, #0c5c52 0%, #1a7a6f 100%);
  color: #fff;
  border-radius: 40rpx;
  border: none;
  padding: 28rpx;
  font-size: 32rpx;
  font-weight: 500;
}

.btn-secondary {
  width: 100%;
  background: #f4f7f6;
  color: #0c5c52;
  border: 2rpx solid #0c5c52;
  border-radius: 40rpx;
  padding: 28rpx;
  font-size: 32rpx;
  font-weight: 500;
}
</style>
