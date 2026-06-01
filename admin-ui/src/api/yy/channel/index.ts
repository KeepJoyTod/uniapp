import request from '@/utils/request';
import type { AxiosPromise } from 'axios';
import type { YyChannelOrderQuery, YyChannelOrderVO } from './types';

export const searchYyChannelOrders = (channelType: string, query?: YyChannelOrderQuery): AxiosPromise<YyChannelOrderVO[]> => {
  return request({
    url: `/yy/channel/${channelType}/orders`,
    method: 'get',
    params: query
  });
};

export const getYyChannelOrderDetail = (channelType: string, externalOrderId: string): AxiosPromise<YyChannelOrderVO> => {
  return request({
    url: `/yy/channel/${channelType}/orders/${externalOrderId}`,
    method: 'get'
  });
};
