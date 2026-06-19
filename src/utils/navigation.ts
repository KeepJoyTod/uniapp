const TAB_PAGES = [
  '/pages/home/index',
  '/pages/store/list/index',
  '/pages/customer/orders/index',
  '/pages/pickup/albums/index',
  '/pages/my/index',
];

export function isTabPage(path: string): boolean {
  return TAB_PAGES.includes(path);
}

export function navigateTo(url: string) {
  if (isTabPage(url.split('?')[0])) {
    uni.switchTab({ url });
  } else {
    uni.navigateTo({ url });
  }
}

export function redirectTo(url: string) {
  if (isTabPage(url.split('?')[0])) {
    uni.switchTab({ url });
  } else {
    uni.redirectTo({ url });
  }
}

export function reLaunch(url: string) {
  if (isTabPage(url.split('?')[0])) {
    uni.reLaunch({ url });
  } else {
    uni.reLaunch({ url });
  }
}

export function navigateBack(delta = 1) {
  uni.navigateBack({ delta });
}

export default {
  isTabPage,
  navigateTo,
  redirectTo,
  reLaunch,
  navigateBack,
};
