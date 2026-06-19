export interface ClientPhotoToken {
  clientToken: string;
  expiresAt: string;
}

export interface ClientPhotoAlbum {
  albumId: string;
  title: string;
  customerName?: string;
  assetCount?: number;
  coverAssetId?: string;
  channelType?: string;
  deliveryState?: string;
  expireTime?: string;
  createdAt?: string;
}

export interface ClientPhotoAlbumDetail {
  albumId: string;
  title: string;
  orderNo?: string;
  status?: 'PENDING' | 'READY' | 'EXPIRED';
  assets?: ClientPhotoAsset[];
  createdAt?: string;
  expireTime?: string;
  selectedCount?: number;
  selectionStatus?: string;
  lastSelectionSubmitTime?: string;
}

export interface ClientPhotoAsset {
  assetId: string;
  albumId?: string;
  fileName?: string;
  thumbnailUrl?: string;
  originalUrl?: string;
  width?: number;
  height?: number;
  selected?: boolean | string;
}

export interface ClientPhotoLoginResult {
  success: boolean;
  message: string;
  token?: ClientPhotoToken;
  album?: ClientPhotoAlbum;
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
  platform?: string;
  createdAt?: string;
}

export interface CustomerProfile {
  id: string;
  openId?: string;
  openid?: string;
  unionId?: string;
  unionid?: string;
  phone?: string;
  phoneMasked?: string;
  nickname?: string;
  avatarUrl?: string;
  createdAt?: string;
}

export type ClientPhotoId = string | number;
