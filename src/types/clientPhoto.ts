export type PhotoPlatform =
  | 'H5'
  | 'WECHAT_MINI_APP'
  | 'DOUYIN_MINI_APP'
  | 'DOUYIN_LIFE'
  | 'MANUAL';

export type ClientPhotoId = string;

export interface ClientPhotoToken {
  clientToken: string;
  expiresIn: number;
  expiresAt: string;
  phoneMasked: string;
  platform: PhotoPlatform;
}

export interface CustomerUser {
  id: string;
  openId?: string;
  openid?: string;
  unionId?: string;
  unionid?: string;
  phone?: string;
  phoneMasked?: string;
  nickname?: string;
  avatarUrl?: string;
  platform: PhotoPlatform;
  createdAt?: string;
}

export interface CustomerAuthToken {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  expiresAt: string;
  user: CustomerUser;
}

export interface CustomerProfile {
  id: string;
  openId?: string;
  unionId?: string;
  phoneMasked?: string;
  nickname?: string;
  avatarUrl?: string;
  memberLevel?: string;
  createdAt?: string;
}

export interface CustomerOrderSummary {
  totalOrders: number;
  pendingPaymentCount: number;
  pendingSelectionCount: number;
  completedCount: number;
  downloadablePhotoCount: number;
}

export type CustomerOrderStatus =
  | 'PENDING_PAYMENT'
  | 'PENDING_CONFIRM'
  | 'CONFIRMED'
  | 'SHOOTING'
  | 'PENDING_SELECTION'
  | 'RETOUCHING'
  | 'DELIVERED'
  | 'CANCELLED'
  | 'REFUNDING'
  | 'REFUNDED';

export interface CustomerOrder {
  orderId: string;
  orderNo: string;
  productTitle?: string;
  productImage?: string;
  storeName?: string;
  status: CustomerOrderStatus;
  statusLabel?: string;
  amount?: number;
  payStatus?: string;
  appointmentTime?: string;
  createdTime?: string;
}

export interface CreateCustomerOrderPayload {
  storeId: string;
  skuId: string;
  categoryId?: string;
  customerName: string;
  customerPhone: string;
  remark?: string;
  appointmentDate: string;
  timeSlot: string;
}

export interface ClientPhotoAlbum {
  albumId: ClientPhotoId;
  title: string;
  assetCount?: number;
  coverAssetId?: string;
  customerName?: string;
  channelType?: PhotoPlatform | string;
  status?: string;
  expireTime?: string;
}

export interface ClientPhotoAsset {
  assetId: ClientPhotoId;
  fileName: string;
  sort?: number;
  selected?: boolean | string;
}

export interface ClientPhotoAlbumDetail {
  albumId: ClientPhotoId;
  title: string;
  expireTime?: string;
  selectionStatus?: 'DRAFT' | 'SUBMITTED' | 'RETOUCHING' | 'DELIVERED' | string;
  selectedCount?: number;
  lastSelectionSubmitTime?: string;
  assets: ClientPhotoAsset[];
}

export interface ClientPhotoSignedUrl {
  assetId: ClientPhotoId;
  url: string;
  expiresIn: number;
  expiresAt: string;
  fileName?: string;
  contentType?: string;
}

export interface ClientPhotoSendCodeResult {
  requestId?: string;
  expiresIn?: number;
  nextSendIn?: number;
  description?: string;
  message?: string;
}

export interface ClientDouyinLifeOrderEntry {
  entryId: string;
  storeId?: string;
  productId?: string;
  channelType: 'DOUYIN_LIFE';
  title: string;
  externalProductId?: string;
  externalSkuId?: string;
  externalPoiId?: string;
  landingUrl?: string;
  landingPath?: string;
}
