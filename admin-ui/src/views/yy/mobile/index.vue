<template>
  <YyPlanShell
    title="多端预约"
    code="P1-MOBILE"
    subtitle="H5、小程序、App 共用一套预约能力，先配置入口和 SDK 状态。"
    summary="企业版第一阶段建议先上线 H5 和微信小程序，App 作为后置项，不影响门店真实运营。"
    backend-target="yy_mobile_channel_config"
    frontend-target="src/views/yy/mobile/index.vue"
    note="多端接口必须复用预约配置、产品、门店和订单接口，避免每个端各做一套业务逻辑。"
    :rows="rows"
  />
</template>

<script setup name="YyMobile" lang="ts">
import YyPlanShell from '@/views/yy/components/YyPlanShell.vue';

const rows = [
  { item: 'H5 预约端', backend: '开放可预约门店、服务组、产品、时段 API', frontend: '手机端预约流程', priority: 'P1', status: '结构已补' },
  { item: '微信小程序', backend: 'AppID、回调、订阅消息、支付配置', frontend: '小程序页面复用预约流程', priority: 'P1', status: '待实现' },
  { item: 'App 入口', backend: '保留 channel_type=APP 配置', frontend: '后续 React Native/uni-app 评估', priority: 'P2', status: '已预留' },
  { item: '统一订单', backend: '所有端最终写入 yy_order', frontend: '提交成功页展示订单号和客服电话', priority: 'P1', status: '待实现' }
];
</script>
