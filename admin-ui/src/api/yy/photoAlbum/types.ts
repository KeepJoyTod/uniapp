export interface YyPhotoAlbumVO extends BaseEntity {
  id: string | number;
  storeId: string | number;
  orderId: string | number;
  albumName: string;
  publicToken: string;
  selectionStatus: string;
  expireTime: string;
  remark: string;
  tenantId?: string;
}

export interface YyPhotoAlbumForm {
  id?: string | number | undefined;
  storeId: string | number;
  orderId: string | number;
  albumName: string;
  publicToken: string;
  selectionStatus: string;
  expireTime: string;
  remark: string;
}

export interface YyPhotoAlbumQuery extends PageQuery {
  storeId?: string | number;
  orderId?: string | number;
  albumName?: string;
  selectionStatus?: string;
}
