import type { PlatformConfig, PhoneAuthResult } from './types';

export const platformConfig: PlatformConfig = {
  name: '微信小程序',
  code: 'mp-weixin',
  isMiniProgram: true,
};

export async function requestPhoneAuth(): Promise<PhoneAuthResult> {
  return new Promise((resolve) => {
    uni.login({
      success: (loginRes) => {
        uni.requestSubscribeMessage({
          tmplIds: [],
          success: () => {
            resolve({
              success: false,
              message: '微信手机号授权功能开发中',
            });
          },
          fail: () => {
            resolve({
              success: false,
              message: '微信手机号授权功能开发中',
            });
          },
        });
      },
      fail: () => {
        resolve({
          success: false,
          message: '微信手机号授权功能开发中',
        });
      },
    });
  });
}
