import type { Banner, Product, Category, Store } from '@/types/home'
import { get } from './request'

export async function getBanners(): Promise<Banner[]> {
  const res = await get('/api/public/banners')
  return res.data
}

export async function getCategories(): Promise<Category[]> {
  const res = await get('/api/public/categories')
  return res.data
}

export async function getHotProducts(): Promise<Product[]> {
  const res = await get('/api/public/products/hot')
  return res.data
}

export async function getStores(): Promise<Store[]> {
  const res = await get('/api/public/stores')
  return res.data
}
