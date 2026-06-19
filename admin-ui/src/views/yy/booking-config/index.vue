<template>
  <YyPlanShell
    title="预约配置"
    code="P1-BOOKING-CONFIG"
    subtitle="服务组、预约时段、容量和满员规则，是 H5/小程序/App 预约的底座。"
    summary="先把门店的服务组和排期规则落库，后续订单提交时按门店、产品、服务组、日期计算可预约时段。"
    backend-target="yy_service_group / yy_schedule_rule"
    frontend-target="src/views/yy/booking-config/index.vue"
    note="优先接入预约提交校验，避免多端上线后出现超卖、重复预约和工位冲突。"
    :rows="rows"
  />
</template>

<script setup name="YyBookingConfig" lang="ts">
import YyPlanShell from '@/views/yy/components/YyPlanShell.vue';

const rows = [
  { item: '服务组维护', backend: 'yy_service_group：门店、容量、时长、启停', frontend: '服务组列表与编辑表单', priority: 'P1', status: '结构已补' },
  { item: '预约规则', backend: 'yy_schedule_rule：星期、开始结束时间、容量', frontend: '周历规则配置', priority: 'P1', status: '结构已补' },
  { item: '容量校验', backend: '订单提交时按规则扣减容量', frontend: '满员时段置灰', priority: 'P1', status: '待实现' },
  { item: '多端复用', backend: '统一输出可预约日期和时段 API', frontend: 'H5/小程序/App 共用数据结构', priority: 'P1', status: '待实现' }
];
</script>
