import { ref } from 'vue';
import type { StoreItem, StoreListParams } from '@/types/home';
import { getStoreList } from '@/api/home';

export function useStoreList() {
  const stores = ref<StoreItem[]>([]);
  const loading = ref(false);
  const error = ref('');
  const keyword = ref('');

  function formatDistance(meters?: number): string {
    if (meters === undefined || meters === null) {
      return '';
    }
    if (meters < 1000) {
      return `${Math.round(meters)}m`;
    }
    return `${(meters / 1000).toFixed(1)}km`;
  }

  function statusLabel(status: StoreItem['status']): string {
    const map: Record<string, string> = {
      OPEN: '营业中',
      CLOSED: '暂未营业',
      PAUSED: '暂停预约',
      HIDDEN: '已下架',
    };
    return map[status] || status;
  }

  function isStoreOpen(status: StoreItem['status']): boolean {
    return status === 'OPEN';
  }

  function navigateToCall(phone?: string) {
    if (!phone) {
      uni.showToast({ title: '暂无联系电话', icon: 'none' });
      return;
    }
    uni.makePhoneCall({ phoneNumber: phone });
  }

  function navigateToMap(store: StoreItem) {
    if (!store.latitude || !store.longitude) {
      uni.showToast({ title: '暂无位置信息', icon: 'none' });
      return;
    }
    uni.openLocation({
      latitude: store.latitude,
      longitude: store.longitude,
      name: store.name,
      address: store.address,
    });
  }

  async function loadStores(params: StoreListParams = {}) {
    loading.value = true;
    error.value = '';
    try {
      const result = await getStoreList(params);
      stores.value = Array.isArray(result) ? result : [];
    } catch (e: any) {
      error.value = e?.message || '加载门店列表失败';
    } finally {
      loading.value = false;
    }
  }

  async function searchStores(brandCode: string, kw?: string) {
    const trimmed = (kw ?? keyword.value).trim();
    keyword.value = trimmed;
    await loadStores({ brandCode, keyword: trimmed || undefined });
  }

  return {
    stores,
    loading,
    error,
    keyword,
    formatDistance,
    statusLabel,
    isStoreOpen,
    navigateToCall,
    navigateToMap,
    loadStores,
    searchStores,
  };
}
