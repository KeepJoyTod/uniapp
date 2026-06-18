import { customerRequest } from './request';
import type {
  CustomerOrderSummary,
  CustomerProfile,
} from '@/types/clientPhoto';

const customerRoot = '/api/customer';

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

