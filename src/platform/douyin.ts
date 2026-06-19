import type { PlatformConfig, PhoneAuthResult } from './types';

export const platformConfig: PlatformConfig = {
  name: '抖音小程序',
  code: 'mp-toutiao',
  isMiniProgram: true,
  platform: 'DOUYIN_MINI_APP',
  canUsePhoneAuth: true,
};

export async function login(): Promise<string> {
  return new Promise((resolve, reject) => {
    uni.login({
      provider: 'toutiao',
      success: (res) => {
        resolve(res.code || '');
      },
      fail: (err) => {
        reject(err);
      },
    });
  });
}

export async function requestPhoneAuth(): Promise<PhoneAuthResult> {
  return {
    success: false,
    message: '抖音手机号授权功能开发中',
  };
}

export default {
  platformConfig,
  login,
  requestPhoneAuth,
};
