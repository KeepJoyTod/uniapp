<template>
  <view class="page-shell">
    <view class="page-content">
      <view class="header">
        <view class="user-card">
          <view class="user-avatar">
            <text class="avatar-icon">用</text>
          </view>
          <view class="user-info">
            <text class="user-name">影约云用户</text>
            <text class="user-phone">登录后查看会员信息</text>
          </view>
          <button class="login-btn" @click="goLogin">
            {{ isLoggedIn ? '退出登录' : '登录' }}
          </button>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-title">我的订单</text>
          <text class="section-more" @click="goOrders">查看全部</text>
        </view>
        <view class="order-tabs">
          <view class="order-tab-item" @click="goOrders">
            <view class="order-tab-icon">待</view>
            <text class="order-tab-label">待付款</text>
            <text class="order-tab-badge">0</text>
          </view>
          <view class="order-tab-item" @click="goOrders">
            <view class="order-tab-icon">约</view>
            <text class="order-tab-label">待预约</text>
            <text class="order-tab-badge">0</text>
          </view>
          <view class="order-tab-item" @click="goOrders">
            <view class="order-tab-icon">拍</view>
            <text class="order-tab-label">待拍摄</text>
            <text class="order-tab-badge">0</text>
          </view>
          <view class="order-tab-item" @click="goOrders">
            <view class="order-tab-icon">取</view>
            <text class="order-tab-label">待取片</text>
            <text class="order-tab-badge">0</text>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="menu-list">
          <view class="menu-item" @click="goPickup">
            <view class="menu-icon">相</view>
            <text class="menu-text">我的相册</text>
            <text class="menu-arrow">></text>
          </view>
          <view class="menu-item" @click="goOrders">
            <view class="menu-icon">订</view>
            <text class="menu-text">订单记录</text>
            <text class="menu-arrow">></text>
          </view>
          <view class="menu-item" @click="goShootingNotice">
            <view class="menu-icon">知</view>
            <text class="menu-text">拍摄须知</text>
            <text class="menu-arrow">></text>
          </view>
          <view class="menu-item" @click="goContact">
            <view class="menu-icon">联</view>
            <text class="menu-text">联系客服</text>
            <text class="menu-arrow">></text>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="card about-card">
          <text class="about-title">影约云取片</text>
          <text class="about-version">版本 0.1.0</text>
          <text class="about-desc">专业摄影预约平台</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useCustomerAuth } from '@/composables/useCustomerAuth';

const { isLoggedIn, logout } = useCustomerAuth();

function goLogin() {
  if (isLoggedIn.value) {
    logout();
    uni.redirectTo({ url: '/pages/pickup/login/index' });
  } else {
    uni.navigateTo({ url: '/pages/pickup/login/index' });
  }
}

function goOrders() {
  uni.switchTab({ url: '/pages/customer/orders/index' });
}

function goPickup() {
  uni.switchTab({ url: '/pages/pickup/albums/index' });
}

function goShootingNotice() {
  uni.navigateTo({ url: '/pages/help/shooting-notice/index' });
}

function goContact() {
  uni.navigateTo({ url: '/pages/help/contact-service/index' });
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

.user-card {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #0c5c52 0%, #1a7a6f 100%);
  padding: 40rpx 30rpx;
  border-radius: 24rpx;
}

.user-avatar {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}

.avatar-icon {
  font-size: 40rpx;
  color: #fff;
}

.user-info {
  flex: 1;
}

.user-name {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8rpx;
}

.user-phone {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.7);
}

.login-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 2rpx solid rgba(255, 255, 255, 0.4);
  border-radius: 30rpx;
  padding: 16rpx 32rpx;
  font-size: 26rpx;
  color: #fff;
}

.section {
  margin-bottom: 20rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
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

.order-tabs {
  display: flex;
  background: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
}

.order-tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
}

.order-tab-icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: #f4f7f6;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  color: #0c5c52;
  margin-bottom: 12rpx;
}

.order-tab-label {
  font-size: 24rpx;
  color: #666;
}

.order-tab-badge {
  position: absolute;
  top: -8rpx;
  right: 16rpx;
  background: #e74c3c;
  color: #fff;
  font-size: 20rpx;
  padding: 4rpx 12rpx;
  border-radius: 20rpx;
}

.menu-list {
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;

  &:last-child {
    border-bottom: none;
  }
}

.menu-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 16rpx;
  background: linear-gradient(135deg, #0c5c52 0%, #1a7a6f 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  color: #fff;
  margin-right: 24rpx;
}

.menu-text {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.menu-arrow {
  font-size: 28rpx;
  color: #ccc;
}

.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
}

.about-card {
  text-align: center;
}

.about-title {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 12rpx;
}

.about-version {
  display: block;
  font-size: 24rpx;
  color: #999;
  margin-bottom: 8rpx;
}

.about-desc {
  display: block;
  font-size: 24rpx;
  color: #999;
}
</style>
