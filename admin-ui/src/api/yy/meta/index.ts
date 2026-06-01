import request from '@/utils/request';
import type { AxiosPromise } from 'axios';
import type { PriorityFeatureVO } from './types';

export const listPriorityFeatures = (): AxiosPromise<PriorityFeatureVO[]> => {
  return request({
    url: '/yy/meta/priority-features',
    method: 'get'
  });
};
