<template>
  <YyChannelWorkbench
    channel-title="抖音产品"
    channel-type="DOUYIN"
    subtitle="B-026：按抖音服务市场平台应用类服务接入，优先判断已购、购买详情和订单事件流。"
    default-open-tip="抖音服务市场平台应用未开通，请先准备 client_key、service_id、测试白名单和 webhook 回调。"
    :integration-notes="integrationNotes"
  />
</template>

<script setup name="YyChannelDouyin" lang="ts">
import YyChannelWorkbench from '@/views/yy/components/YyChannelWorkbench.vue';

const integrationNotes = [
  'client_key / client_secret 用于换 client_access_token',
  'service_id / service_mode_id 用于查询服务购买信息',
  '测试 open_id 通过授权 code 换取，沙盒需加入测试白名单',
  '未购买时可用 service_market_app_id / service_market_path 跳到购买页',
  'webhook 使用 service_market_order，事件覆盖支付、接单、确认实施、用户确认、取消',
  '回调地址预留 POST /yy/channel/DOUYIN/webhook，真实环境必须补签名校验',
  '只看是否已购走 /aweme/v2/creator/service_market/user/service/status',
  '详细购买信息走 /market/service/user/purchase/list/'
];
</script>
