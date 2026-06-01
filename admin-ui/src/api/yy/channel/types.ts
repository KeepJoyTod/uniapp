export interface YyChannelOrderQuery {
  storeId?: string | number;
  channelType?: string;
  keyword?: string;
}

export interface YyChannelOrderVO {
  channelType: string;
  externalOrderId: string;
  externalStatus: string;
  customerName: string;
  customerPhone: string;
  amount: number;
  localOrderId?: string | number;
  syncStatus: string;
  rawPayload: string;
}
