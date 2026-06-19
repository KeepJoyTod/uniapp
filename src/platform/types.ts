export interface PlatformConfig {
  name: string;
  code: 'h5' | 'mp-weixin' | 'mp-toutiao';
  isMiniProgram: boolean;
}

export interface PhoneAuthResult {
  success: boolean;
  phone?: string;
  message?: string;
}
