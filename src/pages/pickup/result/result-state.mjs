export function getResultStatus(query) {
  return String(query?.status || 'success').trim();
}

export function getResultTitle(status) {
  const map = {
    success: '提交成功',
    error: '提交失败',
    warning: '操作提示',
  };
  return map[status] || '操作完成';
}

export function getResultMessage(status) {
  const map = {
    success: '您的选片已成功提交，门店会尽快处理。',
    error: '提交失败，请稍后重试或联系门店。',
    warning: '请查看详细信息。',
  };
  return map[status] || '操作已完成。';
}

export function getResultIcon(status) {
  const map = {
    success: '✓',
    error: '✗',
    warning: '!',
  };
  return map[status] || '✓';
}

export function getResultClass(status) {
  return {
    'result-icon-success': status === 'success',
    'result-icon-error': status === 'error',
    'result-icon-warning': status === 'warning',
  };
}

export default {
  getResultStatus,
  getResultTitle,
  getResultMessage,
  getResultIcon,
  getResultClass,
};
