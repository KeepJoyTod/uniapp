export interface YyOption {
  label: string;
  value: string;
  type?: 'primary' | 'success' | 'info' | 'warning' | 'danger';
}

export const storeStatusOptions: YyOption[] = [
  { label: '营业中', value: '0', type: 'success' },
  { label: '停业', value: '1', type: 'info' }
];

export const commonStatusOptions: YyOption[] = [
  { label: '启用', value: '0', type: 'success' },
  { label: '停用', value: '1', type: 'info' }
];

export const yesNoOptions: YyOption[] = [
  { label: '是', value: '1', type: 'success' },
  { label: '否', value: '0', type: 'info' }
];

export const orderSourceOptions: YyOption[] = [
  { label: '本地', value: 'LOCAL', type: 'primary' },
  { label: '抖音', value: 'DOUYIN', type: 'danger' },
  { label: '美团', value: 'MEITUAN', type: 'warning' },
  { label: '微信', value: 'WECHAT', type: 'success' },
  { label: '手工导入', value: 'IMPORT', type: 'info' }
];

export const bookingMethodOptions: YyOption[] = [
  { label: '人工预约', value: 'MANUAL', type: 'primary' },
  { label: 'H5预约', value: 'H5', type: 'success' },
  { label: '小程序', value: 'MINI_APP', type: 'success' },
  { label: 'App', value: 'APP', type: 'warning' },
  { label: '渠道同步', value: 'CHANNEL', type: 'info' }
];

export const orderStatusOptions: YyOption[] = [
  { label: '待确认', value: 'PENDING', type: 'warning' },
  { label: '已确认', value: 'CONFIRMED', type: 'primary' },
  { label: '已到店', value: 'ARRIVED', type: 'success' },
  { label: '服务中', value: 'SERVING', type: 'success' },
  { label: '已完成', value: 'COMPLETED', type: 'info' },
  { label: '已取消', value: 'CANCELLED', type: 'danger' }
];

export const productTypeOptions: YyOption[] = [
  { label: '拍摄套餐', value: 'SERVICE', type: 'primary' },
  { label: '团单产品', value: 'GROUP_BUY', type: 'warning' },
  { label: '附加产品', value: 'ADDON', type: 'success' },
  { label: '冲印产品', value: 'PRINT', type: 'info' },
  { label: '抖音产品', value: 'DOUYIN', type: 'danger' },
  { label: '美团产品', value: 'MEITUAN', type: 'warning' }
];

export const selectionStatusOptions: YyOption[] = [
  { label: '草稿', value: 'DRAFT', type: 'info' },
  { label: '待选片', value: 'WAITING', type: 'warning' },
  { label: '选片中', value: 'SELECTING', type: 'primary' },
  { label: '已完成', value: 'COMPLETED', type: 'success' },
  { label: '已过期', value: 'EXPIRED', type: 'danger' }
];

export const channelTypeOptions: YyOption[] = [
  { label: '抖音', value: 'DOUYIN', type: 'danger' },
  { label: '美团', value: 'MEITUAN', type: 'warning' },
  { label: '微信生态', value: 'WECHAT', type: 'success' }
];

export const authStatusOptions: YyOption[] = [
  { label: '未开通', value: 'UNOPENED', type: 'info' },
  { label: '未授权', value: 'UNAUTHORIZED', type: 'warning' },
  { label: '已授权', value: 'AUTHORIZED', type: 'success' },
  { label: '授权过期', value: 'EXPIRED', type: 'danger' }
];

export const syncStatusOptions: YyOption[] = [
  { label: '待同步', value: 'PENDING', type: 'warning' },
  { label: '已同步', value: 'SYNCED', type: 'success' },
  { label: '同步失败', value: 'FAILED', type: 'danger' },
  { label: '已忽略', value: 'IGNORED', type: 'info' }
];

export const getOptionLabel = (options: YyOption[], value?: string | number) => {
  const item = options.find((option) => option.value === String(value ?? ''));
  return item?.label ?? (value ? String(value) : '-');
};

export const getOptionType = (options: YyOption[], value?: string | number) => {
  const item = options.find((option) => option.value === String(value ?? ''));
  return item?.type ?? 'info';
};
