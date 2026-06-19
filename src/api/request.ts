const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://127.0.0.1:8080';

export interface BaseResponse<T = any> {
  code: number;
  message: string;
  data: T;
}

export async function request<T = any>(
  url: string,
  options: UniApp.RequestOptions = {}
): Promise<BaseResponse<T>> {
  const token = uni.getStorageSync('token');
  
  const defaultOptions: UniApp.RequestOptions = {
    url: `${BASE_URL}${url}`,
    method: 'GET',
    header: {
      'Content-Type': 'application/json',
      ...(token && { 'Authorization': `Bearer ${token}` }),
    },
    timeout: 30000,
  };

  const mergedOptions = { ...defaultOptions, ...options };

  return new Promise((resolve, reject) => {
    uni.request({
      ...mergedOptions,
      success: (res) => {
        if (res.statusCode === 200) {
          resolve(res.data as BaseResponse<T>);
        } else {
          uni.showToast({
            title: (res.data as any)?.message || '请求失败',
            icon: 'none',
          });
          reject(new Error((res.data as any)?.message || 'Request failed'));
        }
      },
      fail: (err) => {
        uni.showToast({
          title: '网络请求失败',
          icon: 'none',
        });
        reject(err);
      },
    });
  });
}

export function get<T = any>(url: string, params?: Record<string, any>): Promise<BaseResponse<T>> {
  const queryString = params ? '?' + new URLSearchParams(params as any).toString() : '';
  const fullUrl = `${url}${queryString}`;
  return request<T>(fullUrl, { method: 'GET' });
}

export function post<T = any>(url: string, data?: Record<string, any>): Promise<BaseResponse<T>> {
  return request<T>(url, { method: 'POST', data });
}

export function put<T = any>(url: string, data?: Record<string, any>): Promise<BaseResponse<T>> {
  return request<T>(url, { method: 'PUT', data });
}

export function del<T = any>(url: string): Promise<BaseResponse<T>> {
  return request<T>(url, { method: 'DELETE' });
}

export default {
  request,
  get,
  post,
  put,
  del,
};
