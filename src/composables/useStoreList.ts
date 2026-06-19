import { ref } from 'vue';
import { getStores } from '@/api/home';
import type { Store } from '@/types/home';

export function useStoreList() {
  const stores = ref<Store[]>([]);
  const loading = ref(false);
  const locating = ref(false);
  const error = ref('');
  const keyword = ref('');
  const locationEnabled = ref(false);
  const locationError = ref('');

  async function loadStores(params?: { brandCode?: string }) {
    loading.value = true;
    error.value = '';
    try {
      stores.value = await getStores();
    } catch (e: any) {
      error.value = e?.message || '加载门店失败';
      stores.value = [];
    } finally {
      loading.value = false;
    }
  }

  async function searchStores(brandCode?: string) {
    await loadStores({ brandCode });
    if (keyword.value) {
      stores.value = stores.value.filter(s =>
        s.name?.includes(keyword.value) ||
        s.address?.includes(keyword.value)
      );
    }
  }

  function requestLocation(brandCode?: string) {
    locating.value = true;
    locationError.value = '';
    uni.getLocation({
      type: 'gcj02',
      success: (res) => {
        locationEnabled.value = true;
        locating.value = false;
      },
      fail: (err) => {
        locationEnabled.value = false;
        locationError.value = '定位失败，请检查权限设置';
        locating.value = false;
      },
    });
  }

  function formatDistance(distance?: number) {
    if (!distance) return '';
    if (distance < 1) {
      return `${Math.round(distance * 1000)}m`;
    }
    return `${distance.toFixed(1)}km`;
  }

  function statusLabel(status?: string) {
    if (status === 'OPEN') return '营业中';
    if (status === 'CLOSED') return '休息中';
    return '营业中';
  }

  function isStoreOpen(status?: string) {
    return status !== 'CLOSED';
  }

  function navigateToCall(phone?: string) {
    if (phone) {
      uni.makePhoneCall({ phoneNumber: phone });
    }
  }

  function navigateToMap(store: Store) {
    const address = [store.province, store.city, store.district, store.address]
      .filter(Boolean).join('');
    uni.openLocation({
      name: store.name,
      address: address,
      latitude: 0,
      longitude: 0,
      fail: () => {
        uni.showToast({ title: '无法打开地图', icon: 'none' });
      },
    });
  }

  return {
    stores,
    loading,
    locating,
    error,
    keyword,
    locationEnabled,
    locationError,
    loadStores,
    searchStores,
    requestLocation,
    formatDistance,
    statusLabel,
    isStoreOpen,
    navigateToCall,
    navigateToMap,
  };
}
