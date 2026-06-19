<template>
  <YyPlanShell
    title="员工管理"
    code="P1-EMPLOYEE"
    subtitle="门店员工台账、岗位技能、系统用户绑定和订单分配。"
    summary="企业使用时必须能按门店管理员、摄影师、修图师、客服区分权限和工作量。"
    backend-target="yy_employee + sys_user/sys_role"
    frontend-target="src/views/yy/employee/index.vue"
    note="先做员工台账和订单员工分配，再接员工业绩、服务评价和排班能力。"
    :rows="rows"
  />
</template>

<script setup name="YyEmployee" lang="ts">
import YyPlanShell from '@/views/yy/components/YyPlanShell.vue';

const rows = [
  { item: '员工台账', backend: 'yy_employee：门店、员工编号、手机号、岗位、技能', frontend: '员工列表、筛选、启停', priority: 'P1', status: '结构已补' },
  { item: '账号绑定', backend: '绑定 sys_user，继承 RuoYi 角色权限', frontend: '选择系统用户并绑定门店员工', priority: 'P1', status: '待实现' },
  { item: '订单分配', backend: 'yy_order 后续增加 employee_id / service_staff_id', frontend: '订单详情选择服务人员', priority: 'P1', status: '待实现' },
  { item: '员工业绩', backend: '报表按员工聚合完成量和收入', frontend: '报表页展示员工维度', priority: 'P2', status: '待实现' }
];
</script>
