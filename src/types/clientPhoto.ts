export interface Album {
  id: string
  name: string
  orderNo: string
  status: 'PENDING' | 'READY' | 'EXPIRED'
  photoCount: number
  createdAt: string
  expiresAt?: string
}

export interface Photo {
  id: string
  albumId: string
  assetId: string
  thumbnailUrl: string
  originalUrl: string
  fileName: string
  width: number
  height: number
  selected?: boolean
}

export interface AlbumDetail {
  id: string
  name: string
  orderNo: string
  status: 'PENDING' | 'READY' | 'EXPIRED'
  photos: Photo[]
  createdAt: string
  expiresAt?: string
  downloadCount: number
}

export interface PickupResult {
  success: boolean
  message: string
  album?: Album
}
