<script setup lang="ts">
import { computed, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import {
  cancelCustomerOrder,
  listCustomerOrders,
  payCustomerOrder,
  rescheduleCustomerOrder,
} from '@/api/customer';
import { useCustomerAuth } from '@/composables/useCustomerAuth';
import type { CustomerOrder, CustomerOrderPage, CustomerOrderStatus } from '@/types/clientPhoto';
import { referenceAssets } from '@/utils/referenceAssets';

const ORDER_STATUS_FILTER_KEY = 'yy_customer_order_status_filter';

interface StatusTab {
  key: string;
  label: string;
  status?: CustomerOrderStatus | 'AFTERSALE';
}

const tabs: StatusTab[] = [
  { key: 'all', label: '全部' },
  { key: 'pay', label: '待支付', status: 'PENDING_PAYMENT' },
  { key: 'confirm', label: '待确认', status: 'PENDING_CONFIRM' },
  { key: 'booked', label: '已预约', status: 'CONFIRMED' },
  { key: 'shooting', label: '拍摄中', status: 'SHOOTING' },
  { key: 'selection', label: '待选片', status: 'PENDING_SELECTION' },
  { key: 'done', label: '已完成', status: 'DELIVERED' },
  { key: 'after', label: '售后', status: 'AFTERSALE' },
];

const { isLoggedIn, requireCustomerLogin } = useCustomerAuth();
const activeKey = ref('all');
const orders = ref<CustomerOrder[]>([]);
const loading = ref(false);
const error = ref('');
const actionLoadingId = ref('');
const expandedOrderId = ref('');
const afterSaleMode = ref<'reschedule' | 'cancel' | ''>('');
const rescheduleDate = ref('');
const rescheduleSlot = ref('');
const afterSaleReason = ref('');

const activeTab = computed(() => tabs.find((item) => item.key === activeKey.value) || tabs[0]);
const emptyCopy = computed(() => {
  if (!isLoggedIn.value) {
    return '登录后可查看预约、支付、选片和底片进度。';
  }
  if (activeKey.value === 'all') {
    return '还没有预约订单，可先选择门店和套餐。';
  }
  return `当前没有${activeTab.value.label}订单。`;
});

function normalizeOrder(raw: CustomerOrder): CustomerOrder {
  const status = (raw.status || raw.orderStatus || 'PENDING_PAYMENT') as CustomerOrderStatus;
  return {
    ...raw,
    orderId: String(raw.orderId || raw.id || ''),
    status,
    statusLabel: raw.statusLabel || statusLabel(status),
    amount: Number(raw.amount ?? raw.payAmount ?? 0),
    productTitle: raw.productTitle || '摄影套餐',
    storeName: raw.storeName || '影约云门店',
    appointmentTime: raw.appointmentTime || [
      raw.appointmentDate,
      raw.appointmentTimeSlot,
    ].filter(Boolean).join(' '),
  };
}

function normalizePage(payload: CustomerOrderPage): CustomerOrder[] {
  const list = payload?.content || payload?.records || payload?.list || [];
  return list.map(normalizeOrder);
}

function statusLabel(status?: string) {
  const map: Record<string, string> = {
    PENDING_PAYMENT: '待支付',
    PENDING_CONFIRM: '待确认',
    CONFIRMED: '已预约',
    SHOOTING: '拍摄中',
    PENDING_SELECTION: '待选片',
    RETOUCHING: '修图中',
    DELIVERED: '已完成',
    CANCELLED: '已取消',
    REFUNDING: '退款中',
    REFUNDED: '已退款',
  };
  return map[status || ''] || status || '';
}

function payLabel(payStatus?: string) {
  const map: Record<string, string> = {
    UNPAID: '未支付',
    PAID: '已支付',
    REFUNDING: '退款中',
    REFUNDED: '已退款',
  };
  return map[payStatus || ''] || payStatus || '未支付';
}

function amountLabel(order: CustomerOrder) {
  return `¥${Number(order.amount ?? order.payAmount ?? 0).toFixed(0)}`;
}

function moneyLabel(value?: number) {
  return `¥${Number(value || 0).toFixed(0)}`;
}

function percentLabel(value?: number) {
  return `${Math.round(Number(value || 0) * 100)}%`;
}

function formatDateValue(date: Date) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

function formatDateTime(value?: string) {
  if (!value) {
    return '以订单规则为准';
  }
  return String(value).replace('T', ' ').slice(0, 16);
}

function buildDefaultRescheduleDate() {
  const date = new Date();
  date.setDate(date.getDate() + 1);
  return formatDateValue(date);
}

function readPresetStatus() {
  const preset = uni.getStorageSync(ORDER_STATUS_FILTER_KEY);
  if (!preset) {
    return;
  }
  uni.removeStorageSync(ORDER_STATUS_FILTER_KEY);
  const matched = tabs.find((tab) => tab.status === preset);
  if (matched) {
    activeKey.value = matched.key;
  }
}

function queryStatus() {
  const status = activeTab.value.status;
  if (!status) {
    return undefined;
  }
  if (status === 'AFTERSALE') {
    return undefined;
  }
  return status;
}

async function loadOrders() {
  if (!isLoggedIn.value) {
    orders.value = [];
    error.value = '';
    return;
  }
  loading.value = true;
  error.value = '';
  try {
    const payload = await listCustomerOrders({
      page: 0,
      size: 50,
      status: queryStatus(),
    });
    const list = normalizePage(payload);
    orders.value = activeTab.value.status === 'AFTERSALE'
      ? list.filter((order) => ['CANCELLED', 'REFUNDING', 'REFUNDED'].includes(order.status))
      : list;
  } catch (err: any) {
    error.value = err?.message || '订单加载失败';
  } finally {
    loading.value = false;
  }
}

function switchTab(tab: StatusTab) {
  activeKey.value = tab.key;
  void loadOrders();
}

function goLogin() {
  requireCustomerLogin('/pages/customer/orders/index');
}

function goAppointment() {
  uni.switchTab({ url: '/pages/store/list/index' });
}

function goAlbums(order: CustomerOrder) {
  if (order.albumId) {
    uni.navigateTo({ url: `/pages/pickup/detail/index?albumId=${encodeURIComponent(order.albumId)}` });
    return;
  }
  uni.switchTab({ url: '/pages/pickup/albums/index' });
}

function goSelection(order: CustomerOrder) {
  if (order.albumId) {
    uni.navigateTo({ url: `/pages/pickup/detail/index?albumId=${encodeURIComponent(order.albumId)}` });
    return;
  }
  uni.switchTab({ url: '/pages/pickup/albums/index' });
}

function showDetail(order: CustomerOrder) {
  uni.showModal({
    title: order.orderNo,
    content: [
      order.productTitle,
      order.storeName,
      order.appointmentTime,
      `状态：${order.statusLabel}`,
      order.storePhone ? `门店电话：${order.storePhone}` : '',
      order.refundRule ? `退款规则：${order.refundRule}` : '',
      order.rescheduleRule ? `改期规则：${order.rescheduleRule}` : '',
    ].filter(Boolean).join('\n'),
    showCancel: false,
    confirmText: '知道了',
  });
}

function openAfterSale(order: CustomerOrder, mode: 'reschedule' | 'cancel') {
  expandedOrderId.value = expandedOrderId.value === order.orderId && afterSaleMode.value === mode
    ? ''
    : order.orderId;
  afterSaleMode.value = expandedOrderId.value ? mode : '';
  afterSaleReason.value = mode === 'cancel' ? '客户主动取消' : '';
  rescheduleDate.value = buildDefaultRescheduleDate();
  rescheduleSlot.value = order.appointmentTimeSlot || '';
}

async function payOrder(order: CustomerOrder) {
  actionLoadingId.value = `pay-${order.orderId}`;
  try {
    const params = await payCustomerOrder(order.orderId);
    if (uni.requestPayment && params?.timeStamp) {
      await new Promise<void>((resolve, reject) => {
        (uni.requestPayment as any)({
          ...params,
          success: () => resolve(),
          fail: (err: unknown) => reject(err),
        });
      });
    }
    uni.showToast({ title: '已发起支付', icon: 'success' });
    await loadOrders();
  } catch {
    uni.showToast({ title: '可稍后重新支付', icon: 'none' });
  } finally {
    actionLoadingId.value = '';
  }
}

function cancelOrder(order: CustomerOrder) {
  if (order.canCancel === false) {
    uni.showToast({ title: order.cancelDisabledReason || '当前订单不可取消', icon: 'none' });
    return;
  }
  uni.showModal({
    title: '取消订单',
    content: [
      `预计退款：${percentLabel(order.refundRatio)} / ${moneyLabel(order.estimatedRefundAmount)}`,
      order.refundRule || '',
      '确认提交取消申请吗？',
    ].filter(Boolean).join('\n'),
    confirmText: '确认取消',
    confirmColor: '#9a4e1f',
    success: async (res) => {
      if (!res.confirm) {
        return;
      }
      actionLoadingId.value = `cancel-${order.orderId}`;
      try {
        await cancelCustomerOrder(order.orderId, afterSaleReason.value.trim() || '客户主动取消');
        expandedOrderId.value = '';
        afterSaleMode.value = '';
        uni.showToast({ title: order.estimatedRefundAmount ? '取消已提交' : '订单已取消', icon: 'none' });
        await loadOrders();
      } finally {
        actionLoadingId.value = '';
      }
    },
  });
}

async function submitReschedule(order: CustomerOrder) {
  if (order.canReschedule === false) {
    uni.showToast({ title: order.rescheduleDisabledReason || '当前订单不可改期', icon: 'none' });
    return;
  }
  if (!rescheduleDate.value || !rescheduleSlot.value.trim()) {
    uni.showToast({ title: '请填写新的日期和时段', icon: 'none' });
    return;
  }
  actionLoadingId.value = `reschedule-${order.orderId}`;
  try {
    await rescheduleCustomerOrder(order.orderId, {
      newDate: rescheduleDate.value,
      newTimeSlot: rescheduleSlot.value.trim(),
      reason: afterSaleReason.value.trim() || '客户申请改期',
    });
    expandedOrderId.value = '';
    afterSaleMode.value = '';
    uni.showToast({ title: '改期申请已提交', icon: 'none' });
    await loadOrders();
  } finally {
    actionLoadingId.value = '';
  }
}

function actionsFor(order: CustomerOrder) {
  const actions = [{ key: 'detail', label: '查看详情', type: 'secondary' }];
  if (order.status === 'PENDING_PAYMENT') {
    actions.unshift({ key: 'pay', label: '去支付', type: 'primary' });
    actions.push({ key: 'cancel', label: '取消', type: 'plain' });
  }
  if (order.status === 'CONFIRMED') {
    actions.push({
      key: 'reschedule',
      label: order.canReschedule === false ? '不可改期' : '改期',
      type: 'secondary',
    });
    actions.push({ key: 'cancel', label: '取消', type: 'plain' });
  }
  if (order.status === 'PENDING_SELECTION') {
    actions.unshift({ key: 'selection', label: '去选片', type: 'primary' });
    actions.push({ key: 'albums', label: '查看底片', type: 'secondary' });
  }
  if (order.status === 'DELIVERED') {
    actions.unshift({ key: 'albums', label: '查看底片', type: 'primary' });
  }
  return actions;
}

function runAction(order: CustomerOrder, key: string) {
  if (key === 'pay') {
    void payOrder(order);
  } else if (key === 'cancel') {
    openAfterSale(order, 'cancel');
  } else if (key === 'selection') {
    goSelection(order);
  } else if (key === 'albums') {
    goAlbums(order);
  } else if (key === 'reschedule') {
    openAfterSale(order, 'reschedule');
  } else {
    showDetail(order);
  }
}

onShow(() => {
  readPresetStatus();
  void loadOrders();
});
</script>

<template>
  <view class="replica-page orders-page">
    <view class="page-content orders-content">
      <view class="orders-head">
        <image class="orders-head-image" :src="referenceAssets.seasonalHot[0]" mode="aspectFill" />
        <view class="orders-head-content">
          <view>
            <text class="orders-title">我的订单</text>
            <text class="orders-subtitle">查看预约、支付、选片和底片进度</text>
          </view>
          <button v-if="!isLoggedIn" class="orders-head-action" @click="goLogin">登录</button>
        </view>
      </view>

      <scroll-view scroll-x class="orders-tabs-scroll">
        <view class="orders-tabs">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            class="orders-tab"
            :class="{ 'orders-tab-active': activeKey === tab.key }"
            @click="switchTab(tab)"
          >
            {{ tab.label }}
          </button>
        </view>
      </scroll-view>

      <template v-if="loading">
        <view v-for="n in 4" :key="n" class="surface-card skeleton-card">
          <view class="skeleton-line" style="width: 46%" />
          <view class="skeleton-line" style="width: 78%" />
          <view class="skeleton-block" style="height: 160rpx" />
        </view>
      </template>

      <view v-else-if="error" class="surface-card orders-state-card">
        <text class="state-title">加载失败</text>
        <text class="state-copy">{{ error }}</text>
        <button class="button-secondary" @click="loadOrders">重新加载</button>
      </view>

      <view v-else-if="orders.length === 0" class="surface-card orders-state-card">
        <view class="empty-visual">
          <view class="empty-visual-inner" />
        </view>
        <text class="state-title">{{ isLoggedIn ? '暂无订单' : '请先登录' }}</text>
        <text class="state-copy">{{ emptyCopy }}</text>
        <button v-if="isLoggedIn" class="button-primary" @click="goAppointment">去预约</button>
        <button v-else class="button-primary" @click="goLogin">登录会员</button>
      </view>

      <view v-for="order in orders" :key="order.orderId" class="surface-card order-card">
        <view class="order-card-head">
          <view class="order-title-box">
            <text class="order-product">{{ order.productTitle }}</text>
            <text class="order-no">订单号 {{ order.orderNo }}</text>
          </view>
          <text class="order-status">{{ order.statusLabel }}</text>
        </view>

        <view class="order-info-grid">
          <view class="order-info-item">
            <text class="order-info-label">门店</text>
            <text class="order-info-value">{{ order.storeName }}</text>
          </view>
          <view class="order-info-item">
            <text class="order-info-label">预约时间</text>
            <text class="order-info-value">{{ order.appointmentTime || '待确认' }}</text>
          </view>
          <view class="order-info-item">
            <text class="order-info-label">金额</text>
            <text class="order-info-value order-amount">{{ amountLabel(order) }}</text>
          </view>
          <view class="order-info-item">
            <text class="order-info-label">支付</text>
            <text class="order-info-value">{{ payLabel(order.payStatus) }}</text>
          </view>
        </view>

        <view class="order-rule-panel">
          <text class="order-rule-line">{{ order.rescheduleRule }}</text>
          <text class="order-rule-line">{{ order.refundRule }}</text>
          <text v-if="order.canReschedule === false && order.rescheduleDisabledReason" class="order-rule-warning">
            改期：{{ order.rescheduleDisabledReason }}
          </text>
          <text v-if="order.canCancel === false && order.cancelDisabledReason" class="order-rule-warning">
            取消：{{ order.cancelDisabledReason }}
          </text>
        </view>

        <view class="order-actions">
          <button
            v-for="action in actionsFor(order)"
            :key="action.key"
            class="order-action"
            :class="{
              'order-action-primary': action.type === 'primary',
              'order-action-plain': action.type === 'plain',
            }"
            :loading="actionLoadingId === `${action.key}-${order.orderId}`"
            :disabled="Boolean(actionLoadingId) || (action.key === 'reschedule' && order.canReschedule === false) || (action.key === 'cancel' && order.canCancel === false)"
            @click="runAction(order, action.key)"
          >
            {{ action.label }}
          </button>
        </view>

        <view
          v-if="expandedOrderId === order.orderId && afterSaleMode === 'reschedule'"
          class="after-sale-panel"
        >
          <view class="after-sale-head">
            <text class="after-sale-title">申请改期</text>
            <text class="after-sale-note">剩余 {{ order.rescheduleRemainingCount ?? 0 }} 次 · 最晚 {{ formatDateTime(order.latestRescheduleTime) }}</text>
          </view>
          <view class="after-sale-fields">
            <view class="after-sale-field">
              <text class="after-sale-label">新日期</text>
              <input v-model="rescheduleDate" class="after-sale-input" placeholder="YYYY-MM-DD" />
            </view>
            <view class="after-sale-field">
              <text class="after-sale-label">新时段</text>
              <input v-model="rescheduleSlot" class="after-sale-input" placeholder="10:00-10:30" />
            </view>
          </view>
          <view class="after-sale-field">
            <text class="after-sale-label">改期原因</text>
            <textarea v-model="afterSaleReason" class="after-sale-textarea" maxlength="120" placeholder="填写改期原因，便于门店确认" />
          </view>
          <button
            class="after-sale-submit"
            :loading="actionLoadingId === `reschedule-${order.orderId}`"
            :disabled="Boolean(actionLoadingId)"
            @click="submitReschedule(order)"
          >
            提交改期
          </button>
        </view>

        <view
          v-if="expandedOrderId === order.orderId && afterSaleMode === 'cancel'"
          class="after-sale-panel after-sale-cancel-panel"
        >
          <view class="after-sale-head">
            <text class="after-sale-title">取消订单</text>
            <text class="after-sale-note">预计退款 {{ percentLabel(order.refundRatio) }} · {{ moneyLabel(order.estimatedRefundAmount) }}</text>
          </view>
          <view class="refund-estimate-grid">
            <view>
              <text class="refund-estimate-label">退款比例</text>
              <text class="refund-estimate-value">{{ percentLabel(order.refundRatio) }}</text>
            </view>
            <view>
              <text class="refund-estimate-label">预计金额</text>
              <text class="refund-estimate-value">{{ moneyLabel(order.estimatedRefundAmount) }}</text>
            </view>
          </view>
          <view class="after-sale-field">
            <text class="after-sale-label">取消原因</text>
            <textarea v-model="afterSaleReason" class="after-sale-textarea" maxlength="120" placeholder="请填写取消原因" />
          </view>
          <button
            class="after-sale-submit after-sale-submit-danger"
            :loading="actionLoadingId === `cancel-${order.orderId}`"
            :disabled="Boolean(actionLoadingId)"
            @click="cancelOrder(order)"
          >
            提交取消
          </button>
        </view>
      </view>

      <view class="replica-tab-safe-area" />
    </view>
  </view>
</template>

<style scoped>
.orders-content {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.orders-head {
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18rpx;
  min-height: 218rpx;
  padding: 24rpx;
  border-radius: 24rpx;
  background: #dfe9e6;
  box-shadow: 0 18rpx 48rpx rgba(31, 45, 49, 0.08);
}

.orders-head-image {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.orders-head-content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  gap: 18rpx;
  box-sizing: border-box;
  padding: 18rpx;
  border-radius: 18rpx;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 10rpx 24rpx rgba(31, 45, 49, 0.08);
}

.orders-title,
.orders-subtitle,
.order-product,
.order-no,
.order-status,
.order-info-label,
.order-info-value {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
}

.orders-title {
  color: #1f2528;
  font-size: 42rpx;
  font-weight: 840;
  line-height: 1.18;
}

.orders-subtitle {
  margin-top: 8rpx;
  color: #657078;
  font-size: 24rpx;
  line-height: 1.45;
}

.orders-head-action {
  flex: none;
  width: auto;
  min-width: 106rpx;
  min-height: 58rpx;
  margin: 0;
  padding: 0 22rpx;
  border: 0;
  border-radius: 999rpx;
  background: #0c5c52;
  color: #fff;
  font-size: 24rpx;
  font-weight: 760;
  line-height: 58rpx;
}

.orders-tabs-scroll {
  margin: 4rpx -30rpx 2rpx;
  padding: 0 30rpx;
  white-space: nowrap;
}

.orders-tabs {
  display: inline-flex;
  gap: 12rpx;
  padding: 2rpx 30rpx 4rpx;
}

.orders-tab {
  width: auto;
  min-height: 58rpx;
  margin: 0;
  padding: 0 22rpx;
  border: 1px solid rgba(207, 217, 215, 0.9);
  border-radius: 999rpx;
  background: #fff;
  color: #53615d;
  font-size: 24rpx;
  font-weight: 720;
  line-height: 58rpx;
}

.orders-tab-active {
  border-color: #0c5c52;
  background: #0c5c52;
  color: #fff;
}

.orders-tab::after,
.orders-head-action::after,
.order-action::after {
  border: 0;
}

.orders-state-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 52rpx 32rpx;
  text-align: center;
}

.order-card {
  padding: 24rpx;
}

.order-card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.order-title-box {
  min-width: 0;
}

.order-product {
  color: #1f2528;
  font-size: 30rpx;
  font-weight: 820;
  line-height: 1.25;
}

.order-no {
  margin-top: 8rpx;
  color: #7a8589;
  font-size: 21rpx;
  line-height: 1.35;
}

.order-status {
  flex: none;
  min-height: 42rpx;
  padding: 0 16rpx;
  border-radius: 999rpx;
  background: #eaf3f1;
  color: #0b4d45;
  font-size: 21rpx;
  font-weight: 780;
  line-height: 42rpx;
}

.order-info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12rpx;
  margin-top: 22rpx;
}

.order-info-item {
  min-width: 0;
  padding: 16rpx;
  border-radius: 16rpx;
  background: #f7faf8;
}

.order-info-label {
  color: #7a8589;
  font-size: 20rpx;
  font-weight: 720;
  line-height: 1.25;
  white-space: nowrap;
}

.order-info-value {
  margin-top: 7rpx;
  color: #263033;
  font-size: 23rpx;
  font-weight: 700;
  line-height: 1.35;
}

.order-amount {
  color: #b85b33;
}

.order-rule-panel {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  margin-top: 18rpx;
  padding: 18rpx;
  border-radius: 16rpx;
  background: #f7faf8;
}

.order-rule-line,
.order-rule-warning {
  display: block;
  color: #657078;
  font-size: 22rpx;
  line-height: 1.45;
}

.order-rule-warning {
  color: #9a4e1f;
}

.order-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 12rpx;
  margin-top: 22rpx;
}

.order-action {
  width: auto;
  min-width: 136rpx;
  min-height: 62rpx;
  margin: 0;
  padding: 0 22rpx;
  border: 0;
  border-radius: 16rpx;
  background: #edf5f3;
  color: #0b4d45;
  font-size: 23rpx;
  font-weight: 760;
  line-height: 62rpx;
}

.order-action-primary {
  background: #0c5c52;
  color: #fff;
}

.order-action-plain {
  background: #fff8ef;
  color: #9a4e1f;
}

.after-sale-panel {
  margin-top: 18rpx;
  padding: 20rpx;
  border: 1px solid rgba(207, 217, 215, 0.9);
  border-radius: 18rpx;
  background: #f7faf8;
}

.after-sale-cancel-panel {
  background: #fffaf2;
  border-color: rgba(184, 91, 51, 0.18);
}

.after-sale-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14rpx;
}

.after-sale-title,
.after-sale-note,
.after-sale-label,
.refund-estimate-label,
.refund-estimate-value {
  display: block;
}

.after-sale-title {
  color: #1f2528;
  font-size: 26rpx;
  font-weight: 820;
  line-height: 1.25;
}

.after-sale-note {
  max-width: 360rpx;
  color: #657078;
  font-size: 21rpx;
  line-height: 1.4;
  text-align: right;
}

.after-sale-fields {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14rpx;
  margin-top: 16rpx;
}

.after-sale-field {
  margin-top: 16rpx;
}

.after-sale-label {
  margin-bottom: 10rpx;
  color: #3a4749;
  font-size: 22rpx;
  font-weight: 760;
  line-height: 1.3;
}

.after-sale-input,
.after-sale-textarea {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #cfd9d7;
  border-radius: 16rpx;
  background: #fff;
  color: #1f2528;
  font-size: 24rpx;
  line-height: 1.45;
}

.after-sale-input {
  min-height: 76rpx;
  padding: 16rpx 18rpx;
}

.after-sale-textarea {
  min-height: 128rpx;
  padding: 18rpx;
}

.refund-estimate-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12rpx;
  margin-top: 16rpx;
}

.refund-estimate-grid > view {
  min-width: 0;
  padding: 16rpx;
  border-radius: 16rpx;
  background: rgba(255, 255, 255, 0.72);
}

.refund-estimate-label {
  color: #85684a;
  font-size: 20rpx;
  font-weight: 720;
}

.refund-estimate-value {
  margin-top: 8rpx;
  color: #9a4e1f;
  font-size: 28rpx;
  font-weight: 840;
}

.after-sale-submit {
  width: 100%;
  min-height: 72rpx;
  margin-top: 18rpx;
  border: 0;
  border-radius: 16rpx;
  background: #0c5c52;
  color: #fff;
  font-size: 25rpx;
  font-weight: 800;
  line-height: 72rpx;
}

.after-sale-submit-danger {
  background: #9a4e1f;
}

.after-sale-submit::after {
  border: 0;
}

button[disabled] {
  opacity: 0.55;
}

@media (max-width: 360px) {
  .orders-head,
  .order-card-head {
    align-items: stretch;
    flex-direction: column;
  }

  .orders-head-content {
    align-items: stretch;
    flex-direction: column;
  }

  .orders-head-action {
    width: 100%;
  }

  .order-info-grid {
    grid-template-columns: 1fr;
  }

  .after-sale-head,
  .after-sale-fields {
    display: flex;
    flex-direction: column;
  }

  .after-sale-note {
    max-width: none;
    text-align: left;
  }

  .order-actions {
    justify-content: stretch;
  }

  .order-action {
    flex: 1;
  }
}
</style>
