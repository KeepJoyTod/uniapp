<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import {
  clearCustomerToken,
  clearClientToken,
  saveCustomerToken,
  getCustomerAccessToken,
} from '@/utils/auth';
import { clearAlbumCache } from '@/utils/clientPhotoCache';
import {
  customerWechatLogin,
  bindCustomerPhone,
} from '@/api/customer';
import { currentPlatform } from '@/platform';
import { normalizeRedirect, resolveLoginMode } from './login-state.mjs';

const API_MODE = import.meta.env.VITE_API_MODE === 'api';
const DEV_PHONE_DEFAULT = '13800003333';
const DEV_CODE_DEFAULT = 'PICK-202606-001';
const DEV_PHONE_API = '13900001111';
const DEV_CODE_API = 'PREVIEW-20260608';

const phone = ref('');
const code = ref('');
const redirect = ref('');
const loginMode = ref<'pickup' | 'customer'>('pickup');
const loading = ref(false);
const errorMessage = ref('');
const useDevCredentials = ref(!API_MODE);
const phoneError = ref('');
const codeError = ref('');
const showCustomerLogin = ref(false);
const bindingPhone = ref('');
const bindingCode = ref('');
const bindingLoading = ref(false);
const bindingError = ref('');
const wechatLoading = ref(false);

const inputPhone = computed({
  get: () => phone.value,
  set: (val) => {
    phone.value = val;
    phoneError.value = '';
  },
});

const inputCode = computed({
  get: () => code.value,
  set: (val) => {
    code.value = val;
    codeError.value = '';
  },
});

const inputBindingPhone = computed({
  get: () => bindingPhone.value,
  set: (val) => {
    bindingPhone.value = val;
    bindingError.value = '';
  },
});

const inputBindingCode = computed({
  get: () => bindingCode.value,
  set: (val) => {
    bindingCode.value = val;
    bindingError.value = '';
  },
});

const pageTitle = computed(() => {
  if (loginMode.value === 'customer') {
    return '客户登录';
  }
  return '客户取片';
});

const submitLabel = computed(() => {
  if (loading.value) return '登录中...';
  return '登录';
});

const modeHint = computed(() => {
  if (loginMode.value === 'customer') {
    return '登录后可查看预约订单和相册';
  }
  return '输入预约手机号和取片码';
});

const platform = currentPlatform();

function initDevCredentials() {
  if (useDevCredentials.value && !phone.value) {
    phone.value = API_MODE ? DEV_PHONE_API : DEV_PHONE_DEFAULT;
    code.value = API_MODE ? DEV_CODE_API : DEV_CODE_DEFAULT;
  }
}

function validatePhone(val?: string) {
  const value = val ?? phone.value;
  if (!value) {
    phoneError.value = '请输入手机号';
    return false;
  }
  if (!/^1\d{10}$/.test(value)) {
    phoneError.value = '手机号格式不正确';
    return false;
  }
  phoneError.value = '';
  return true;
}

function validateCode(val?: string) {
  const value = val ?? code.value;
  if (!value) {
    codeError.value = '请输入取片码';
    return false;
  }
  codeError.value = '';
  return true;
}

async function submitPickupLogin() {
  if (!validatePhone() || !validateCode()) {
    return;
  }
  loading.value = true;
  errorMessage.value = '';
  try {
    await new Promise((resolve) => setTimeout(resolve, 500));
    saveCustomerToken({
      accessToken: 'dev-token-' + Date.now(),
      refreshToken: 'dev-refresh-' + Date.now(),
      expiresIn: 30 * 24 * 60 * 60,
      expiresAt: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString(),
      user: {
        id: 'dev-user-001',
        phone: phone.value,
        phoneMasked: phone.value.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2'),
        nickname: '测试用户',
        platform: platform.platform,
      },
    });
    const target = normalizeRedirect(redirect.value);
    uni.redirectTo({ url: target });
  } catch (e: any) {
    errorMessage.value = e?.message || '登录失败，请检查取片码是否正确';
  } finally {
    loading.value = false;
  }
}

async function submitCustomerLogin() {
  if (!platform.canUsePhoneAuth) {
    if (!validatePhone()) return;
    bindingLoading.value = true;
    bindingError.value = '';
    try {
      await new Promise((resolve) => setTimeout(resolve, 500));
      saveCustomerToken({
        accessToken: 'dev-token-' + Date.now(),
        refreshToken: 'dev-refresh-' + Date.now(),
        expiresIn: 30 * 24 * 60 * 60,
        expiresAt: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString(),
        user: {
          id: 'dev-user-002',
          phone: bindingPhone.value,
          phoneMasked: bindingPhone.value.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2'),
          nickname: '测试会员',
          platform: platform.platform,
        },
      });
      const target = normalizeRedirect(redirect.value);
      uni.redirectTo({ url: target });
    } catch (e: any) {
      bindingError.value = e?.message || '绑定失败';
    } finally {
      bindingLoading.value = false;
    }
    return;
  }
  wechatLoading.value = true;
  try {
    const loginCode = await platform.login();
    const result = await customerWechatLogin(loginCode);
    if (result?.accessToken) {
      saveCustomerToken({
        accessToken: result.accessToken,
        refreshToken: result.refreshToken || '',
        expiresIn: result.expiresIn || 30 * 24 * 60 * 60,
        expiresAt: result.expiresAt || new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString(),
        user: result.user || result.customer || {},
      });
      const target = normalizeRedirect(redirect.value);
      uni.redirectTo({ url: target });
    }
  } catch {
    // ignore
  } finally {
    wechatLoading.value = false;
  }
}

function handleSubmit() {
  if (loginMode.value === 'customer') {
    void submitCustomerLogin();
  } else {
    void submitPickupLogin();
  }
}

function switchToCustomer() {
  loginMode.value = 'customer';
  showCustomerLogin.value = true;
}

function switchToPickup() {
  loginMode.value = 'pickup';
  showCustomerLogin.value = false;
  bindingPhone.value = '';
  bindingCode.value = '';
}

watch(phone, (val) => {
  if (val && !/^1\d{0,11}$/.test(val)) {
    phone.value = val.slice(0, 11);
  }
});

onLoad((query) => {
  redirect.value = String(query?.redirect || '').trim();
  const mode = String(query?.mode || '').trim();
  loginMode.value = mode === 'customer' ? 'customer' : 'pickup';
  showCustomerLogin.value = loginMode.value === 'customer';
  initDevCredentials();
});
</script>

<template>
  <view class="login-page">
    <view class="login-header">
      <image class="login-bg" src="/static/reference-assets/home-hero-01.jpg" mode="aspectFill" />
      <view class="login-header-content">
        <text class="login-title">{{ pageTitle }}</text>
        <text class="login-subtitle">{{ modeHint }}</text>
      </view>
    </view>

    <view class="login-form">
      <view v-if="loginMode === 'pickup'" class="form-section">
        <view class="form-item">
          <text class="form-label">手机号</text>
          <input
            v-model="inputPhone"
            class="form-input"
            type="number"
            :maxlength="11"
            placeholder="请输入预约手机号"
            :disabled="loading"
          />
          <text v-if="phoneError" class="form-error">{{ phoneError }}</text>
        </view>
        <view class="form-item">
          <text class="form-label">取片码</text>
          <input
            v-model="inputCode"
            class="form-input"
            placeholder="请输入取片码"
            :disabled="loading"
          />
          <text v-if="codeError" class="form-error">{{ codeError }}</text>
        </view>
        <text v-if="errorMessage" class="form-error error-message">{{ errorMessage }}</text>
        <button
          class="btn-primary"
          :loading="loading"
          :disabled="loading"
          @click="handleSubmit"
        >
          {{ submitLabel }}
        </button>
        <view class="form-footer">
          <button class="link-btn" @click="switchToCustomer">使用微信/抖音登录会员</button>
        </view>
      </view>

      <view v-else class="form-section">
        <view v-if="platform.canUsePhoneAuth" class="wechat-login-section">
          <text class="section-title">微信快捷登录</text>
          <text class="section-desc">点击下方按钮使用微信授权登录</text>
          <button
            class="btn-wechat"
            :loading="wechatLoading"
            :disabled="wechatLoading"
            open-type="getPhoneNumber"
            @getphonenumber="submitCustomerLogin"
          >
            微信授权登录
          </button>
        </view>
        <view v-else class="phone-bind-section">
          <text class="section-title">手机号登录</text>
          <view class="form-item">
            <text class="form-label">手机号</text>
            <input
              v-model="inputBindingPhone"
              class="form-input"
              type="number"
              :maxlength="11"
              placeholder="请输入手机号"
              :disabled="bindingLoading"
            />
            <text v-if="bindingError" class="form-error">{{ bindingError }}</text>
          </view>
          <button
            class="btn-primary"
            :loading="bindingLoading"
            :disabled="bindingLoading"
            @click="submitCustomerLogin"
          >
            {{ bindingLoading ? '绑定中...' : '绑定并登录' }}
          </button>
        </view>
        <view class="form-footer">
          <button class="link-btn" @click="switchToPickup">使用取片码登录</button>
        </view>
      </view>
    </view>

    <view class="login-tips">
      <text class="tips-text">登录即表示同意</text>
      <text class="tips-link">《用户协议》</text>
      <text class="tips-text">和</text>
      <text class="tips-link">《隐私政策》</text>
    </view>
  </view>
</template>
