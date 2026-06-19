<template>
  <view class="page-shell">
    <view class="page-content">
      <view class="card">
        <text class="section-title">拍摄须知</text>
        <view class="notice-list">
          <view class="notice-item">
            <text class="notice-title">1. 预约时间</text>
            <text class="notice-content">请提前预约拍摄时间，准时到达门店。如需改期，请提前24小时联系门店。</text>
          </view>
          <view class="notice-item">
            <text class="notice-title">2. 拍摄准备</text>
            <text class="notice-content">拍摄前请保持充足睡眠，女士可淡妆出席。建议穿着浅色系服装，便于搭配。</text>
          </view>
          <view class="notice-item">
            <text class="notice-title">3. 取片流程</text>
            <text class="notice-content">拍摄完成后，门店将在约定时间内完成精修。您可通过手机号和取片码查看和下载照片。</text>
          </view>
          <view class="notice-item">
            <text class="notice-title">4. 售后服务</text>
            <text class="notice-content">如对照片有异议，请在取片后7天内联系门店协商处理。</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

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

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.notice-item {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.notice-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #0c5c52;
}

.notice-content {
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
}
</style>
