import type { PlatformConfig, PhoneAuthResult } from './types';

export const platformConfig: PlatformConfig = {
  name: 'H5',
  code: 'h5',
  isMiniProgram: false,
};

export async function requestPhoneAuth(): Promise<PhoneAuthResult> {
  return {
    success: false,
    message: 'H5端不支持手机号授权，请使用手机号+取片码登录',
  };
}

export function getSystemInfo(): UniApp.GetSystemInfoResult {
  try {
    return uni.getSystemInfoSync();
  } catch {
    return {} as UniApp.GetSystemInfoResult;
  }
}
