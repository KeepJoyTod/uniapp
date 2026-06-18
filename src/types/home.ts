export type StoreStatus = 'OPEN' | 'CLOSED' | 'PAUSED' | 'HIDDEN';

export interface BrandInfo {
  brandId: string;
  brandCode: string;
  name: string;
  logo?: string;
  summary?: string;
  themeColor?: string;
  shareTitle?: string;
  shareImage?: string;
  shareDescription?: string;
}

export interface HomeBanner {
  bannerId: string;
  imageUrl: string;
  title?: string;
  linkType?: 'INTERNAL' | 'PRODUCT' | 'STORE' | 'EXTERNAL' | 'WECHAT_SERVICE';
  linkTarget?: string;
  sort?: number;
}

export interface HomeCategory {
  categoryId: string;
  name: string;
  icon?: string;
  imageUrl?: string;
  linkType?: string;
  linkTarget?: string;
  sort?: number;
}

export interface HomeMenuItem {
  menuItemId: string;
  label: string;
  icon?: string;
  linkType?: string;
  linkTarget?: string;
  sort?: number;
}

export interface HomeData {
  brand: BrandInfo;
  banners: HomeBanner[];
  categories: HomeCategory[];
  menuItems: HomeMenuItem[];
  serviceNotice?: string;
}

export interface StoreItem {
  storeId: string;
  name: string;
  province?: string;
  city?: string;
  district?: string;
  address: string;
  phone?: string;
  longitude?: number;
  latitude?: number;
  businessHours?: string;
  status: StoreStatus;
  storeImage?: string;
  distance?: number;
  sort?: number;
}

export interface StoreListParams {
  brandCode?: string;
  lng?: number;
  lat?: number;
  keyword?: string;
}

export interface ProductItem {
  productId: string;
  storeId: string;
  categoryId?: string;
  categoryName?: string;
  name: string;
  subtitle?: string;
  coverImage?: string;
  price: number;
  originalPrice?: number;
  priceRange?: string;
  tag?: string;
  includeCount?: number;
  retouchCount?: number;
  shootDuration?: string;
  applicableCount?: string;
  makeupService?: string;
  deliveryCycle?: string;
  description?: string;
  status?: string;
  sort?: number;
}

export interface ProductCategory {
  categoryId: string;
  name: string;
  icon?: string;
  productCount?: number;
}

export interface StoreProductsData {
  store: StoreItem;
  categories: ProductCategory[];
  products: ProductItem[];
}