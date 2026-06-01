<template>
  <YyPlanShell
    title="客户管理"
    code="P1-CUSTOMER"
    subtitle="客户档案、预约历史、消费记录、渠道来源和备注标签。"
    summary="客户数据从订单自动沉淀，手机号作为首版去重主键，后续再接会员等级和营销活动。"
    backend-target="yy_customer"
    frontend-target="src/views/yy/customer/index.vue"
    note="第一版重点是能查客户、看历史、做备注；不要一开始扩成大型 CRM。"
    :rows="rows"
  />
</template>

<script setup name="YyCustomer" lang="ts">
import YyPlanShell from '@/views/yy/components/YyPlanShell.vue';

const rows = [
  { item: '客户档案', backend: 'yy_customer：姓名、手机号、来源、等级、标签', frontend: '客户列表和手机号搜索', priority: 'P1', status: '结构已补' },
  { item: '订单沉淀', backend: '订单新增/同步时按手机号 upsert 客户', frontend: '订单详情展示客户卡片', priority: 'P1', status: '待实现' },
  { item: '消费汇总', backend: '累计订单数、消费金额、最近下单时间', frontend: '客户详情页展示消费概览', priority: 'P1', status: '待实现' },
  { item: '选片关联', backend: '关联 yy_photo_album 和选片状态', frontend: '客户详情展示相册记录', priority: 'P2', status: '待实现' }
];
</script>
