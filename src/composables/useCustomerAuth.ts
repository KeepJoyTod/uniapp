import { computed, ref } from 'vue';
import { customerWechatLogin, bindCustomerPhone, getCustomerProfile } from '@/api/customer';
import { saveToken, saveUser, saveRefreshToken, getToken, getRefreshToken, getUser, clearAuth } from '@/utils/auth';
import { currentPlatform } from '@/platform';

export function useCustomerAuth() {
  const profile = ref<any>(null);
  const loading = ref(false);
  const error = ref('');

  const isLoggedIn = computed(() => Boolean(getToken()));
  const user = computed(() => getUser());

  async function loginWithWechat() {
    loading.value = true;
    error.value = '';
    try {
      const platform = currentPlatform();
      const code = await platform.login();
      if (!code) {
        throw new Error('获取登录凭证失败');
      }
      const result = await customerWechatLogin(code);
      saveToken(result.accessToken || result.token || '');
      saveRefreshToken(result.refreshToken || '');
      saveUser(result.user || result.customer || {});
      profile.value = result.user || result.customer;
      return result;
    } catch (e: any) {
      error.value = e?.message || '登录失败';
      throw e;
    } finally {
      loading.value = false;
    }
  }

  async function bindPhone(phone: string, code?: string) {
    loading.value = true;
    error.value = '';
    try {
      const result = await bindCustomerPhone(phone, code);
      saveUser(result);
      profile.value = result;
      return result;
    } catch (e: any) {
      error.value = e?.message || '绑定失败';
      throw e;
    } finally {
      loading.value = false;
    }
  }

  async function refreshProfile() {
    try {
      const result = await getCustomerProfile();
      saveUser(result);
      profile.value = result;
      return result;
    } catch {
      // ignore
      return null;
    }
  }

  function logout() {
    clearAuth();
    profile.value = null;
  }

  function requireLogin(redirect?: string) {
    if (isLoggedIn.value) {
      return true;
    }
    const target = redirect || '/pages/home/index';
    uni.showToast({ title: '请先登录', icon: 'none' });
    uni.navigateTo({ url: `/pages/pickup/login/index?redirect=${encodeURIComponent(target)}` });
    return false;
  }

  return {
    profile,
    user,
    isLoggedIn,
    loading,
    error,
    loginWithWechat,
    bindPhone,
    refreshProfile,
    logout,
    requireLogin,
  };
}
