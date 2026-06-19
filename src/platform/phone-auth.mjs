const PLATFORM_PHONE_AUTH_MAP = {
  WECHAT_MINI_APP: true,
  DOUYIN_MINI_APP: true,
};

export function canUsePlatformPhoneAuth(platform) {
  return Boolean(PLATFORM_PHONE_AUTH_MAP[platform]);
}

export function extractPhoneAuthCode(event) {
  if (!event?.detail) {
    return null;
  }
  if (event.detail.errMsg && event.detail.errMsg.includes('getPhoneNumber:ok')) {
    return event.detail;
  }
  return null;
}

export function buildPlatformPhoneLoginPayload({ platform, loginCode, phoneCode }) {
  return {
    platform,
    loginCode,
    phoneCode: phoneCode?.code || phoneCode?.phonenumber || '',
  };
}

export function getPlatformPhoneAuthFallbackMessage(errMsg) {
  if (!errMsg) {
    return '可继续使用取片码登录';
  }
  if (errMsg.includes('user deny') || errMsg.includes('cancel')) {
    return '您已取消授权，可继续使用取片码登录';
  }
  if (errMsg.includes('timeout')) {
    return '授权超时，可继续使用取片码登录';
  }
  return '授权失败，可继续使用取片码登录';
}

export default {
  canUsePlatformPhoneAuth,
  extractPhoneAuthCode,
  buildPlatformPhoneLoginPayload,
  getPlatformPhoneAuthFallbackMessage,
};
