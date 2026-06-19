import { get, post } from './request';
import type { CustomerProfile, CustomerUser } from '@/types/clientPhoto';

export interface CustomerLoginResponse {
  accessToken: string;
  refreshToken?: string;
  expiresIn?: number;
  expiresAt?: string;
  token?: string;
  user?: CustomerUser;
  customer?: CustomerUser;
}

export async function customerWechatLogin(code: string): Promise<CustomerLoginResponse> {
  const res = await post<CustomerLoginResponse>('/api/customer/auth/wechat-login', { code });
  return res.data;
}

export async function bindCustomerPhone(
  phone: string,
  verificationCode?: string
): Promise<CustomerProfile> {
  const res = await post<CustomerProfile>('/api/customer/auth/bind-phone', {
    phone,
    verificationCode,
  });
  return res.data;
}

export async function getCustomerProfile(): Promise<CustomerProfile> {
  const res = await get<CustomerProfile>('/api/customer/profile');
  return res.data;
}

export async function updateCustomerProfile(data: Record<string, any>): Promise<CustomerProfile> {
  const res = await post<CustomerProfile>('/api/customer/profile', data);
  return res.data;
}

export async function listCustomerAlbums(): Promise<any[]> {
  const res = await get('/api/customer/albums');
  return res.data || [];
}

export async function getCustomerAlbum(albumId: string): Promise<any> {
  const res = await get(`/api/customer/albums/${albumId}`);
  return res.data;
}

export async function getCustomerThumbnailUrl(assetId: string): Promise<{ url: string }> {
  const res = await get<{ url: string }>(`/api/customer/thumbnail/${assetId}`);
  return res.data;
}

export async function getCustomerPreviewUrl(assetId: string): Promise<{ url: string; fileName?: string }> {
  const res = await get<{ url: string; fileName?: string }>(`/api/customer/preview/${assetId}`);
  return res.data;
}

export async function getCustomerDownloadUrl(assetId: string): Promise<{ url: string; fileName?: string }> {
  const res = await get<{ url: string; fileName?: string }>(`/api/customer/download/${assetId}`);
  return res.data;
}

export async function submitCustomerAlbumSelection(
  albumId: string,
  assetIds: string[]
): Promise<any> {
  const res = await post(`/api/customer/albums/${albumId}/selection`, { assetIds });
  return res.data;
}

export interface CustomerOrder {
  orderId?: string;
  id?: string;
  orderNo?: string;
  productTitle?: string;
  storeName?: string;
  status?: string;
  orderStatus?: string;
  statusLabel?: string;
  amount?: number;
  payAmount?: number;
  appointmentTime?: string;
  appointmentDate?: string;
  appointmentTimeSlot?: string;
  payStatus?: string;
  storePhone?: string;
  refundRule?: string;
  rescheduleRule?: string;
  refundRatio?: number;
  estimatedRefundAmount?: number;
  canCancel?: boolean;
  canReschedule?: boolean;
  cancelDisabledReason?: string;
  rescheduleDisabledReason?: string;
  rescheduleRemainingCount?: number;
  latestRescheduleTime?: string;
  albumId?: string;
}

export interface CustomerOrderPage {
  content?: CustomerOrder[];
  records?: CustomerOrder[];
  list?: CustomerOrder[];
}

export type CustomerOrderStatus =
  | 'PENDING_PAYMENT'
  | 'PENDING_CONFIRM'
  | 'CONFIRMED'
  | 'SHOOTING'
  | 'PENDING_SELECTION'
  | 'RETOUCHING'
  | 'DELIVERED'
  | 'CANCELLED'
  | 'REFUNDING'
  | 'REFUNDED';

export async function listCustomerOrders(params?: {
  page?: number;
  size?: number;
  status?: string;
}): Promise<CustomerOrderPage> {
  const res = await get<CustomerOrderPage>('/api/customer/orders', params);
  return res.data;
}

export async function getCustomerOrder(orderId: string): Promise<CustomerOrder> {
  const res = await get<CustomerOrder>(`/api/customer/orders/${orderId}`);
  return res.data;
}

export async function payCustomerOrder(orderId: string): Promise<any> {
  const res = await post(`/api/customer/orders/${orderId}/pay`);
  return res.data;
}

export async function cancelCustomerOrder(orderId: string, reason?: string): Promise<void> {
  await post(`/api/customer/orders/${orderId}/cancel`, { reason });
}

export async function rescheduleCustomerOrder(
  orderId: string,
  data: { newDate: string; newTimeSlot: string; reason?: string }
): Promise<void> {
  await post(`/api/customer/orders/${orderId}/reschedule`, data);
}
