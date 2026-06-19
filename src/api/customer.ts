import { customerRequest } from './request';
import type {
  CreateCustomerOrderPayload,
  CustomerAuthResponse,
  CustomerOrder,
  CustomerOrderPage,
  CustomerRescheduleRequest,
  CustomerOrderSummary,
  CustomerPaymentParams,
  CustomerProfile,
  ClientPhotoAlbum,
  ClientPhotoAlbumDetail,
  ClientPhotoId,
  ClientPhotoSignedUrl,
} from '@/types/clientPhoto';
import {
  getCachedSignedUrl,
  setCachedSignedUrl,
  type CachedSignedUrlKind,
} from '@/utils/clientPhotoCache';

const customerRoot = '/api/customer';

export function customerWechatLogin(code: string) {
  return customerRequest<CustomerAuthResponse>({
    url: `${customerRoot}/auth/wechat-login`,
    method: 'POST',
    data: { code },
    silent: true,
  });
}

export function bindCustomerPhone(phone: string, verificationCode?: string) {
  return customerRequest<CustomerProfile>({
    url: `${customerRoot}/auth/bind-phone`,
    method: 'POST',
    data: { phone, verificationCode },
  });
}

export function getCustomerProfile() {
  return customerRequest<CustomerProfile>({
    url: `${customerRoot}/profile`,
    silent: true,
  });
}

export function getCustomerOrderSummary() {
  return customerRequest<CustomerOrderSummary>({
    url: `${customerRoot}/orders/summary`,
    silent: true,
  });
}

export interface CustomerOrderListParams {
  page?: number;
  size?: number;
  status?: string;
}

export function listCustomerOrders(params: CustomerOrderListParams = {}) {
  const query: string[] = [
    `page=${encodeURIComponent(String(params.page ?? 0))}`,
    `size=${encodeURIComponent(String(params.size ?? 20))}`,
  ];
  if (params.status) {
    query.push(`status=${encodeURIComponent(params.status)}`);
  }
  return customerRequest<CustomerOrderPage>({
    url: `${customerRoot}/orders?${query.join('&')}`,
    silent: true,
  });
}

export function getCustomerOrder(orderId: string) {
  return customerRequest<CustomerOrder>({
    url: `${customerRoot}/orders/${encodeURIComponent(orderId)}`,
    silent: true,
  });
}

export function createCustomerOrder(payload: CreateCustomerOrderPayload) {
  return customerRequest<CustomerOrder>({
    url: `${customerRoot}/orders`,
    method: 'POST',
    data: payload as unknown as Record<string, unknown>,
  });
}

export function payCustomerOrder(orderId: string) {
  return customerRequest<CustomerPaymentParams>({
    url: `${customerRoot}/orders/${encodeURIComponent(orderId)}/pay`,
    method: 'POST',
  });
}

export function cancelCustomerOrder(orderId: string, reason?: string) {
  return customerRequest<CustomerOrder>({
    url: `${customerRoot}/orders/${encodeURIComponent(orderId)}/cancel`,
    method: 'POST',
    data: { reason: reason || '' },
  });
}

export function rescheduleCustomerOrder(
  orderId: string,
  payload: { newDate: string; newTimeSlot: string; reason?: string },
) {
  return customerRequest<CustomerRescheduleRequest>({
    url: `${customerRoot}/orders/${encodeURIComponent(orderId)}/reschedule`,
    method: 'POST',
    data: payload,
  });
}

export function listCustomerAlbums() {
  return customerRequest<ClientPhotoAlbum[]>({
    url: `${customerRoot}/albums`,
    silent: true,
  });
}

export function getCustomerAlbum(albumId: ClientPhotoId) {
  return customerRequest<ClientPhotoAlbumDetail>({
    url: `${customerRoot}/albums/${toPathId(albumId)}`,
    silent: true,
  });
}

export function submitCustomerAlbumSelection(albumId: ClientPhotoId, assetIds: ClientPhotoId[]) {
  return customerRequest<ClientPhotoAlbumDetail>({
    method: 'POST',
    url: `${customerRoot}/albums/${toPathId(albumId)}/selection`,
    data: {
      assetIds: assetIds.map((assetId) => String(assetId)),
    },
  });
}

export function getCustomerThumbnailUrl(assetId: ClientPhotoId) {
  return getCustomerSignedUrl('thumbnail', assetId);
}

export function getCustomerPreviewUrl(assetId: ClientPhotoId) {
  return getCustomerSignedUrl('preview', assetId);
}

export function getCustomerDownloadUrl(assetId: ClientPhotoId) {
  return getCustomerSignedUrl('download', assetId);
}

export function getCustomerStreamUrl(assetId: ClientPhotoId, kind: CachedSignedUrlKind = 'preview') {
  let baseUrl = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '');
  // #ifdef MP-WEIXIN || MP-TOUTIAO
  if (!baseUrl) {
    throw new Error('小程序 API 域名未配置');
  }
  // #endif
  return `${baseUrl}${customerRoot}/albums/photos/${toPathId(assetId)}/${kind}-url`;
}

function getCustomerSignedUrl(kind: CachedSignedUrlKind, assetId: ClientPhotoId) {
  const assetKey = `customer:${assetId}`;
  const cached = getCachedSignedUrl(assetKey, kind);
  if (cached) {
    return Promise.resolve(cached);
  }
  const pathMap: Record<CachedSignedUrlKind, string> = {
    thumbnail: 'thumbnail-url',
    preview: 'preview-url',
    download: 'download-url',
  };
  return customerRequest<ClientPhotoSignedUrl>({
    url: `${customerRoot}/albums/photos/${toPathId(assetId)}/${pathMap[kind]}`,
    silent: kind !== 'download',
  }).then((payload) => {
    setCachedSignedUrl(assetKey, kind, payload);
    return payload;
  });
}

function toPathId(id: ClientPhotoId) {
  return encodeURIComponent(String(id));
}
