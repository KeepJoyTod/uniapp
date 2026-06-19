export interface YyChannelOrderQuery {
  storeId?: string | number;
  channelType?: string;
  keyword?: string;
  openId?: string;
  serviceId?: string;
  serviceModeId?: string;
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

export interface YyChannelApiResultVO {
  channelType: string;
  apiName: string;
  endpoint: string;
  success: boolean;
  message: string;
  rawResponse: string;
  requestSummary: string;
  missingConfig: string[];
}
