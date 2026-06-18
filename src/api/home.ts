import { request } from './request';
import type {
  BrandInfo,
  HomeBanner,
  HomeCategory,
  HomeData,
  HomeMenuItem,
  ProductCategory,
  ProductItem,
  StoreItem,
  StoreListParams,
  StoreProductsData,
} from '@/types/home';

const publicRoot = '/api/public';

export function getBrandInfo(brandCode: string) {
  return request<BrandInfo>({
    url: `${publicRoot}/brand/${encodeURIComponent(brandCode)}`,
    token: false,
    silent: true,
  });
}

export function getHomeData(brandCode: string) {
  return request<HomeData>({
    url: `${publicRoot}/pages/home`,
    data: { brandCode },
    token: false,
    silent: true,
  });
}

export function getStoreList(params: StoreListParams = {}) {
  const query: string[] = [];
  if (params.brandCode) {
    query.push(`brandCode=${encodeURIComponent(params.brandCode)}`);
  }
  if (params.lng !== undefined) {
    query.push(`lng=${params.lng}`);
  }
  if (params.lat !== undefined) {
    query.push(`lat=${params.lat}`);
  }
  if (params.keyword) {
    query.push(`keyword=${encodeURIComponent(params.keyword)}`);
  }
  const qs = query.length ? `?${query.join('&')}` : '';
  return request<StoreItem[]>({
    url: `${publicRoot}/stores${qs}`,
    token: false,
    silent: true,
  });
}

export function getStoreProducts(storeId: string) {
  return request<StoreProductsData>({
    url: `${publicRoot}/stores/${encodeURIComponent(storeId)}/products`,
    token: false,
    silent: true,
  });
}

export function getProductDetail(productId: string) {
  return request<ProductItem>({
    url: `${publicRoot}/products/${encodeURIComponent(productId)}`,
    token: false,
    silent: true,
  });
}