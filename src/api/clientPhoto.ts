import { get, post } from './request';
import type { ClientPhotoToken, ClientPhotoAlbum, ClientPhotoAlbumDetail, ClientPhotoLoginResult } from '@/types/clientPhoto';

export async function verifyPickupCode(
  phone: string,
  code: string,
  platform?: string
): Promise<ClientPhotoToken> {
  const res = await post<ClientPhotoToken>('/api/client/photo/login', {
    phone,
    code,
    platform,
  });
  return res.data;
}

export async function platformLogin(payload: {
  platform: string;
  loginCode: string;
  phoneCode?: string;
}): Promise<ClientPhotoToken> {
  const res = await post<ClientPhotoToken>('/api/client/photo/platform-login', payload);
  return res.data;
}

export async function sendCode(phone: string, platform?: string): Promise<{ message: string }> {
  const res = await post<{ message: string }>('/api/client/photo/send-code', {
    phone,
    platform,
  });
  return res.data;
}

export async function getAlbumDetail(albumId: string): Promise<ClientPhotoAlbumDetail> {
  const res = await get<ClientPhotoAlbumDetail>(`/api/client/photo/albums/${albumId}`);
  return res.data;
}

export async function getPhotoUrl(assetId: string): Promise<{ url: string; fileName?: string }> {
  const res = await get<{ url: string; fileName?: string }>(`/api/client/photo/assets/${assetId}/url`);
  return res.data;
}

export async function downloadPhoto(assetId: string): Promise<void> {
  await get(`/api/client/photo/assets/${assetId}/download`);
}
