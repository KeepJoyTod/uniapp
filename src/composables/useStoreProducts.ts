import { ref } from 'vue';
import { getProductsByStore } from '@/api/home';
import type { Product } from '@/types/home';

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
      error.value = e?.message || '加载商品失败';
      products.value = [];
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
