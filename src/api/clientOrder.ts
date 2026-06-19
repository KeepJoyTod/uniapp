import { get, post } from './request';

export interface ClientOrder {
  id: string;
  orderNo: string;
  productName: string;
  totalAmount: number;
  status: 'PENDING_PAY' | 'PAID' | 'COMPLETED' | 'REFUNDED' | 'CANCELLED';
  statusText: string;
  createdAt: string;
  paidAt?: string;
}

export async function getClientOrders(page = 1, size = 10): Promise<{ list: ClientOrder[]; total: number }> {
  const res = await get('/api/client/orders', { page, size });
  return res.data;
}

export async function getClientOrderDetail(orderId: string): Promise<ClientOrder> {
  const res = await get(`/api/client/orders/${orderId}`);
  return res.data;
}

export async function cancelClientOrder(orderId: string): Promise<void> {
  await post(`/api/client/orders/${orderId}/cancel`);
}

export async function requestClientRefund(orderId: string, reason: string): Promise<void> {
  await post(`/api/client/orders/${orderId}/refund`, { reason });
}
