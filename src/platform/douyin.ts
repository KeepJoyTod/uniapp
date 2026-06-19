import type { PlatformConfig, PhoneAuthResult } from './types';

export const platformConfig: PlatformConfig = {
  name: '抖音小程序',
  code: 'mp-toutiao',
  isMiniProgram: true,
};

export async function requestPhoneAuth(): Promise<PhoneAuthResult> {
  return new Promise((resolve) => {
    uni.login({
      success: () => {
        resolve({
          success: false,
          message: '抖音手机号授权功能开发中',
        });
      },
      fail: () => {
        resolve({
          success: false,
          message: '抖音手机号授权功能开发中',
        });
      },
    });
  });
}
