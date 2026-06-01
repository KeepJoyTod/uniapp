import request from '@/utils/request';
import type { AxiosPromise } from 'axios';
import type { YyChannelApiResultVO, YyChannelOrderQuery, YyChannelOrderVO } from './types';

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

export const getYyChannelClientToken = (channelType: string, query?: YyChannelOrderQuery): AxiosPromise<YyChannelApiResultVO> => {
  return request({
    url: `/yy/channel/${channelType}/client-token`,
    method: 'get',
    params: query
  });
};

export const getYyChannelServiceStatus = (channelType: string, query?: YyChannelOrderQuery): AxiosPromise<YyChannelApiResultVO> => {
  return request({
    url: `/yy/channel/${channelType}/service-status`,
    method: 'get',
    params: query
  });
};

export const getYyChannelPurchaseList = (channelType: string, query?: YyChannelOrderQuery): AxiosPromise<YyChannelApiResultVO> => {
  return request({
    url: `/yy/channel/${channelType}/purchase-list`,
    method: 'get',
    params: query
  });
};

export const postYyChannelWebhook = (channelType: string, payload?: string) => {
  return request({
    url: `/yy/channel/${channelType}/webhook`,
    method: 'post',
    data: payload || ''
  });
};
