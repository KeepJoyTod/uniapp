import { ref } from 'vue';
import type { HomeBanner, HomeCategory, HomeData, HomeMenuItem } from '@/types/home';
import { getHomeData } from '@/api/home';

export function useHome() {
  const brandName = ref('影约云');
  const brandLogo = ref('');
  const banners = ref<HomeBanner[]>([]);
  const categories = ref<HomeCategory[]>([]);
  const menuItems = ref<HomeMenuItem[]>([]);
  const serviceNotice = ref('');
  const loading = ref(false);
  const error = ref('');

  async function loadHome(brandCode: string) {
    loading.value = true;
    error.value = '';
    try {
      const data = await getHomeData(brandCode);
      brandName.value = data.brand?.name || brandName.value;
      brandLogo.value = data.brand?.logo || '';
      banners.value = data.banners || [];
      categories.value = data.categories || [];
      menuItems.value = data.menuItems || [];
      serviceNotice.value = data.serviceNotice || '';
    } catch (e: any) {
      error.value = e?.message || '加载首页失败';
    } finally {
      loading.value = false;
    }
  }

  return {
    brandName,
    brandLogo,
    banners,
    categories,
    menuItems,
    serviceNotice,
    loading,
    error,
    loadHome,
  };
}