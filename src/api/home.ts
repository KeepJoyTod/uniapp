import { get } from './request';
import type { HomeData, Product, Store } from '@/types/home';

export async function getHomeData(brandCode: string): Promise<HomeData> {
  const res = await get<HomeData>('/api/public/home', { brandCode });
  return res.data;
}

export async function getBanners(): Promise<any[]> {
  const res = await get('/api/public/banners');
  return res.data;
}

export async function getCategories(): Promise<any[]> {
  const res = await get('/api/public/categories');
  return res.data;
}

export async function getHotProducts(): Promise<Product[]> {
  const res = await get<Product[]>('/api/public/products/hot');
  return res.data || [];
}

export async function getProductsByStore(storeId: string): Promise<Product[]> {
  const res = await get<Product[]>('/api/public/stores/' + storeId + '/products');
  return res.data || [];
}

export async function getStores(): Promise<Store[]> {
  const res = await get<Store[]>('/api/public/stores');
  return res.data || [];
}
