import type { PlatformConfig } from './types';

export const platformConfig: PlatformConfig = {
  name: 'H5',
  code: 'h5',
  isMiniProgram: false,
  platform: 'H5',
  canUsePhoneAuth: false,
};

export async function login(): Promise<string> {
  return '';
}

export function getSystemInfo(): UniApp.SystemInfo {
  try {
    return uni.getSystemInfoSync();
  } catch {
    return {} as UniApp.SystemInfo;
  }
}

export default {
  platformConfig,
  login,
  getSystemInfo,
};
