export interface HomeBanner {
  id: string;
  image: string;
  link?: string;
  title?: string;
}

export interface HomeCategory {
  id: string;
  name: string;
  icon?: string;
  image?: string;
}

export interface HomeMenuItem {
  id: string;
  title: string;
  icon?: string;
  url?: string;
}

export interface HomeBrand {
  name: string;
  logo?: string;
  logoUrl?: string;
  summary?: string;
  description?: string;
}

export interface HomeData {
  brand?: HomeBrand;
  banners?: HomeBanner[];
  categories?: HomeCategory[];
  menuItems?: HomeMenuItem[];
  serviceNotice?: string;
}

export interface Product {
  id: string;
  name: string;
  price: number;
  originalPrice?: number;
  image: string;
  category?: string;
  description?: string;
  sales?: number;
}

export interface Category {
  id: string;
  name: string;
  icon?: string;
  image?: string;
}

export interface Store {
  id: string;
  storeId?: string;
  name: string;
  address?: string;
  phone?: string;
  distance?: number;
  image?: string;
  storeImage?: string;
  imageUrl?: string;
  province?: string;
  city?: string;
  district?: string;
  businessHours?: string;
  status?: string;
}

export interface Banner {
  id: string;
  image: string;
  link?: string;
}
