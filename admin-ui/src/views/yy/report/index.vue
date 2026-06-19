<template>
  <YyPlanShell
    title="经营报表"
    code="P2-REPORT"
    subtitle="门店日报、渠道收入、预约趋势、选片收入和员工业绩。"
    summary="首版不要实时扫大表，先落日报快照，再按快照出图表和导出。"
    backend-target="yy_report_snapshot"
    frontend-target="src/views/yy/report/index.vue"
    note="报表比核心订单低一档优先级，但企业验收会看，所以先把数据口径和快照表定住。"
    :rows="rows"
  />
</template>

<script setup name="YyReport" lang="ts">
import YyPlanShell from '@/views/yy/components/YyPlanShell.vue';

const rows = [
  { item: '日报快照', backend: 'yy_report_snapshot：订单、到店、完成、收入、选片收入', frontend: '门店日报表格', priority: 'P2', status: '结构已补' },
  { item: '渠道统计', backend: '按 LOCAL/WECHAT/DOUYIN/MEITUAN 聚合', frontend: '渠道收入和订单趋势', priority: 'P2', status: '待实现' },
  { item: '选片分析', backend: '按相册、底片已选、选片单价统计', frontend: '选片收入图表', priority: 'P2', status: '待实现' },
  { item: '导出归档', backend: 'Excel 导出和月报生成', frontend: '按日期和门店导出', priority: 'P2', status: '待实现' }
];
</script>
