import { ref } from 'vue';
import type { Product } from '@/types/home';
import { getProductsByStore } from '@/api/home';

export function useStoreProducts() {
  const products = ref<Product[]>([]);
  const loading = ref(false);
  const error = ref('');

  async function loadProducts(storeId: string) {
    loading.value = true;
    error.value = '';
    try {
      products.value = await getProductsByStore(storeId);
    } catch (e: any) {
      error.value = e?.message || '加载门店商品失败';
    } finally {
      loading.value = false;
    }
  }

  return {
    products,
    loading,
    error,
    loadProducts,
  };
}
