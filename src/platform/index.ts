import { getCurrentInstance } from 'vue';

export interface PlatformInfo {
  platform: string;
  name: string;
  code: string;
  isMiniProgram: boolean;
  canUsePhoneAuth: boolean;
  login: () => Promise<string>;
}

function getPlatform() {
  // #ifdef MP-WEIXIN
  return 'WECHAT_MINI_APP';
  // #endif
  // #ifdef MP-TOUTIAO
  return 'DOUYIN_MINI_APP';
  // #endif
  return 'H5';
}

function getPlatformName() {
  const platform = getPlatform();
  if (platform === 'WECHAT_MINI_APP') return '微信小程序';
  if (platform === 'DOUYIN_MINI_APP') return '抖音小程序';
  return 'H5';
}

function getPlatformCode() {
  const platform = getPlatform();
  if (platform === 'WECHAT_MINI_APP') return 'mp-weixin';
  if (platform === 'DOUYIN_MINI_APP') return 'mp-toutiao';
  return 'h5';
}

function isMiniProgram() {
  const platform = getPlatform();
  return platform === 'WECHAT_MINI_APP' || platform === 'DOUYIN_MINI_APP';
}

async function login(): Promise<string> {
  return new Promise((resolve, reject) => {
    // #ifdef MP-WEIXIN || MP-TOUTIAO
    uni.login({
      success: (res) => {
        resolve(res.code || '');
      },
      fail: (err) => {
        reject(err);
      },
    });
    // #endif
    // #ifdef H5
    resolve('');
    // #endif
  });
}

export function currentPlatform(): PlatformInfo {
  return {
    platform: getPlatform(),
    name: getPlatformName(),
    code: getPlatformCode(),
    isMiniProgram: isMiniProgram(),
    canUsePhoneAuth: isMiniProgram(),
    login,
  };
}

export default currentPlatform;
