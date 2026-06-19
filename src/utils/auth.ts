const TOKEN_KEY = 'yy_customer_token';
const USER_KEY = 'yy_customer_user';
const REFRESH_TOKEN_KEY = 'yy_customer_refresh_token';
const CLIENT_TOKEN_KEY = 'yy_photo_client_token';

export function saveToken(token: string) {
  uni.setStorageSync(TOKEN_KEY, token);
}

export function getToken(): string {
  return uni.getStorageSync(TOKEN_KEY) || '';
}

export function saveUser(user: any) {
  uni.setStorageSync(USER_KEY, JSON.stringify(user));
}

export function getUser(): any {
  try {
    const raw = uni.getStorageSync(USER_KEY);
    if (!raw) return null;
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export function saveRefreshToken(token: string) {
  uni.setStorageSync(REFRESH_TOKEN_KEY, token);
}

export function getRefreshToken(): string {
  return uni.getStorageSync(REFRESH_TOKEN_KEY) || '';
}

export function clearAuth() {
  uni.removeStorageSync(TOKEN_KEY);
  uni.removeStorageSync(USER_KEY);
  uni.removeStorageSync(REFRESH_TOKEN_KEY);
  uni.removeStorageSync(CLIENT_TOKEN_KEY);
}

export function hasToken(): boolean {
  return Boolean(getToken());
}

export function saveClientToken(token: any) {
  uni.setStorageSync(CLIENT_TOKEN_KEY, JSON.stringify(token));
}

export function getClientToken(): any {
  try {
    const raw = uni.getStorageSync(CLIENT_TOKEN_KEY);
    if (!raw) return null;
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export function clearClientToken() {
  uni.removeStorageSync(CLIENT_TOKEN_KEY);
}

export default {
  saveToken,
  getToken,
  saveUser,
  getUser,
  saveRefreshToken,
  getRefreshToken,
  clearAuth,
  hasToken,
  saveClientToken,
  getClientToken,
  clearClientToken,
};
