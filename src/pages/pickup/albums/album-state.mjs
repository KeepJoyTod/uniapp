import type { ClientPhotoAlbum } from '@/types/clientPhoto';

export function getAlbumAvailabilityLabel(album) {
  const count = Number(album.assetCount || 0);
  if (count > 0) {
    return '可查看';
  }
  if (album.deliveryState === 'DELIVERED') {
    return '已交付';
  }
  if (album.deliveryState === 'UPLOADING') {
    return '上传中';
  }
  return '准备中';
}

export function getAlbumActionLabel(album) {
  const count = Number(album.assetCount || 0);
  if (count > 0) {
    return '查看照片';
  }
  return '等待交付';
}

export function getAlbumListRecoverySteps({ loadFailed }) {
  if (loadFailed) {
    return [
      {
        title: '网络连接异常',
        copy: '请检查网络后重试',
      },
      {
        title: '登录状态已过期',
        copy: '重新登录可恢复访问',
      },
    ];
  }
  return [
    {
      title: '确认预约手机号',
      copy: '当前登录账号需与预约时一致',
    },
    {
      title: '联系门店确认',
      copy: '门店上传后会自动显示',
    },
  ];
}

export default {
  getAlbumAvailabilityLabel,
  getAlbumActionLabel,
  getAlbumListRecoverySteps,
};
