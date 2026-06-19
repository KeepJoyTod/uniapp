export type AssetFilterKey = 'all' | 'selected' | 'pending' | 'error';

export function createAssetFilterItems(assets, selectedIds, loadMap) {
  const selectedSet = new Set(selectedIds);
  const pendingCount = assets.filter((asset) => {
    const key = String(asset.assetId);
    return !selectedSet.has(key) && loadMap[key] !== 'error';
  }).length;
  const errorCount = assets.filter((asset) => loadMap[String(asset.assetId)] === 'error').length;
  return [
    {
      key: 'all',
      label: '全部',
      count: assets.length,
    },
    {
      key: 'selected',
      label: '已选',
      count: selectedIds.length,
    },
    {
      key: 'pending',
      label: '未选',
      count: pendingCount,
    },
    {
      key: 'error',
      label: '错误',
      count: errorCount,
    },
  ];
}

export function filterAssetsByKey(assets, key, selectedIds, loadMap) {
  const selectedSet = new Set(selectedIds);
  if (key === 'all') {
    return assets;
  }
  if (key === 'selected') {
    return assets.filter((asset) => selectedSet.has(String(asset.assetId)));
  }
  if (key === 'pending') {
    return assets.filter((asset) => {
      const assetKey = String(asset.assetId);
      return !selectedSet.has(assetKey) && loadMap[assetKey] !== 'error';
    });
  }
  if (key === 'error') {
    return assets.filter((asset) => loadMap[String(asset.assetId)] === 'error');
  }
  return assets;
}

export function getAssetFilterEmptyCopy(key) {
  if (key === 'selected') {
    return '还没有选择照片，可以点击右上角选择';
  }
  if (key === 'pending') {
    return '所有照片都已被选择';
  }
  if (key === 'error') {
    return '没有加载失败的照片';
  }
  return '暂无照片';
}

export function getSelectedSequence(asset, selectedIds) {
  const assetKey = String(asset.assetId);
  const index = selectedIds.indexOf(assetKey);
  return index >= 0 ? index + 1 : 0;
}

export function getSelectionSummary(selectedCount, totalCount, submittedCount, status) {
  if (selectedCount === 0) {
    if (submittedCount > 0) {
      return {
        title: `已提交 ${submittedCount} 张`,
        subtitle: '可以继续选择或取消已选照片',
      };
    }
    return {
      title: '还没有选择照片',
      subtitle: '点击照片右上角可以选择精修顺序',
    };
  }
  if (selectedCount === submittedCount) {
    return {
      title: `已选择 ${selectedCount} 张`,
      subtitle: '提交后门店会按顺序进行精修',
    };
  }
  return {
    title: `已选择 ${selectedCount} 张`,
    subtitle: `上次提交了 ${submittedCount} 张，修改后需要重新提交`,
  };
}

export function getSelectionTimelineCopy(status, lastSubmitTime) {
  if (status === 'SUBMITTED') {
    return lastSubmitTime ? `上次提交：${lastSubmitTime}` : '已提交选片';
  }
  if (status === 'CONFIRMED') {
    return '门店已确认选片';
  }
  return '';
}

export function getDeliveryNextStep({ totalCount, selectedCount, submittedCount, previewFailed, selectionStatus }) {
  if (!totalCount) {
    return {
      title: '照片还未开放',
      subtitle: '等待门店上传后自动显示',
      action: '刷新状态',
      tone: 'waiting',
    };
  }
  if (previewFailed > 0) {
    return {
      title: `${previewFailed} 张照片加载失败`,
      subtitle: '可以在错误分类里查看并重试',
      action: '查看错误',
      tone: 'warning',
    };
  }
  if (!selectedCount) {
    if (submittedCount > 0) {
      return {
        title: '已选照片已清空',
        subtitle: '重新选择后需要再次提交',
        action: '继续选择',
        tone: 'pending',
      };
    }
    return {
      title: '开始选择精修照片',
      subtitle: '点击照片右上角选择，顺序即为精修顺序',
      action: '开始选片',
      tone: 'default',
    };
  }
  if (selectedCount !== submittedCount) {
    return {
      title: `已选择 ${selectedCount} 张`,
      subtitle: '提交后门店会按顺序精修，提交前可以修改',
      action: '提交选片',
      tone: 'submit',
    };
  }
  if (selectionStatus === 'CONFIRMED') {
    return {
      title: '选片已确认',
      subtitle: '门店已确认选片，如需调整请联系门店',
      action: '查看已选',
      tone: 'ready',
    };
  }
  return {
    title: '选片已提交',
    subtitle: '门店收到后会尽快处理',
    action: '查看已选',
    tone: 'ready',
  };
}

export default {
  createAssetFilterItems,
  filterAssetsByKey,
  getAssetFilterEmptyCopy,
  getSelectedSequence,
  getSelectionSummary,
  getSelectionTimelineCopy,
  getDeliveryNextStep,
};
