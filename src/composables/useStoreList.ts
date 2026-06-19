import { ref } from 'vue';
import type { Store } from '@/types/home';
import { getStores } from '@/api/home';

export function useStoreList() {
  const stores = ref<Store[]>([]);
  const loading = ref(false);
  const error = ref('');

  async function loadStores() {
    loading.value = true;
    error.value = '';
    try {
      stores.value = await getStores();
    } catch (e: any) {
      error.value = e?.message || '加载门店列表失败';
    } finally {
      loading.value = false;
    }
  }

  return {
    stores,
    loading,
    error,
    loadStores,
  };
}
