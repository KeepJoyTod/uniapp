<template>
  <YyPlanShell
    title="通知中心"
    code="P1-NOTIFICATION"
    subtitle="预约确认、到店提醒、选片提醒、渠道异常通知。"
    summary="通知先做模板和发送日志，真实发送通过微信、短信或企微 adapter 接入，异步任务交给 SnailJob。"
    backend-target="yy_notification_template / yy_notification_log"
    frontend-target="src/views/yy/notification/index.vue"
    note="不在数据库保存明文 app_secret/access_token，发送失败要保留 request_id 和错误摘要方便排查。"
    :rows="rows"
  />
</template>

<script setup name="YyNotification" lang="ts">
import YyPlanShell from '@/views/yy/components/YyPlanShell.vue';

const rows = [
  { item: '模板管理', backend: 'yy_notification_template：场景、渠道、模板内容', frontend: '模板列表和启停', priority: 'P1', status: '结构已补' },
  { item: '发送日志', backend: 'yy_notification_log：接收人、状态、request_id、错误', frontend: '日志筛选和重试入口', priority: 'P1', status: '结构已补' },
  { item: '微信通知', backend: '复用 yy/wechat notice test，后续接公众号/小程序订阅消息', frontend: '微信生态页配置模板', priority: 'P1', status: '待实现' },
  { item: '异步任务', backend: 'SnailJob 定时发送到店提醒、失败重试', frontend: '展示发送计划和失败原因', priority: 'P1', status: '待实现' }
];
</script>
