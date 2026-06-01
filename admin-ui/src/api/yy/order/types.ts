export interface YyOrderVO extends BaseEntity {
  id: string | number;
  storeId: string | number;
  orderNo: string;
  customerName: string;
  customerPhone: string;
  source: string;
  bookingMethod: string;
  orderTime: string;
  arrivalTime: string;
  status: string;
  workstationNo: string;
  externalOrderId: string;
  remark: string;
  tenantId?: string;
}

export interface YyOrderForm {
  id?: string | number | undefined;
  storeId: string | number;
  orderNo: string;
  customerName: string;
  customerPhone: string;
  source: string;
  bookingMethod: string;
  orderTime: string;
  arrivalTime: string;
  status: string;
  workstationNo: string;
  externalOrderId: string;
  remark: string;
}

export interface YyOrderQuery extends PageQuery {
  keyword?: string;
  storeId?: string | number;
  orderNo?: string;
  customerName?: string;
  customerPhone?: string;
  source?: string;
  bookingMethod?: string;
  beginOrderTime?: string;
  endOrderTime?: string;
  beginArrivalTime?: string;
  endArrivalTime?: string;
  status?: string;
  externalOrderId?: string;
}
