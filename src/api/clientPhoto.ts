import type { Album, AlbumDetail, Photo, PickupResult } from '@/types/clientPhoto'
import { get, post } from './request'

export async function loginWithPickupCode(phone: string, code: string): Promise<PickupResult> {
  const res = await post('/api/client/photo/login', { phone, code })
  return res.data
}

export async function getAlbums(): Promise<Album[]> {
  const res = await get('/api/client/photo/albums')
  return res.data
}

export async function getAlbumDetail(albumId: string): Promise<AlbumDetail> {
  const res = await get(`/api/client/photo/albums/${albumId}`)
  return res.data
}

export async function getPhotoUrl(assetId: string): Promise<string> {
  const res = await get(`/api/client/photo/assets/${assetId}/url`)
  return res.data
}

export async function downloadPhoto(assetId: string): Promise<void> {
  await get(`/api/client/photo/assets/${assetId}/download`)
}

export async function batchDownload(albumId: string, assetIds: string[]): Promise<void> {
  await post(`/api/client/photo/albums/${albumId}/download`, { assetIds })
}
