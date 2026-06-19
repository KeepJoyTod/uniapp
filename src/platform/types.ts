export interface PlatformConfig {
  name: string;
  code: 'h5' | 'mp-weixin' | 'mp-toutiao';
  isMiniProgram: boolean;
  platform: string;
  canUsePhoneAuth: boolean;
}

export interface PhoneAuthResult {
  success: boolean;
  phone?: string;
  message?: string;
}

export interface LoginResult {
  code: string;
  success: boolean;
  message?: string;
}
