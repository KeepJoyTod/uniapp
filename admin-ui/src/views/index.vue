<template>
  <div class="app-container home">
    <section class="home-hero">
      <div>
        <div class="overline">YingYue Cloud Enterprise</div>
        <h1>影约云企业相馆管理系统</h1>
        <p>面向连锁相馆的预约、门店、订单、选片、渠道插件和微信生态工作台。</p>
      </div>
      <div class="hero-actions">
        <el-button type="primary" icon="DataAnalysis" @click="goTarget('/yy/dashboard')">预约概况</el-button>
        <el-button icon="Tickets" @click="goTarget('/yy/order')">预约订单</el-button>
      </div>
    </section>

    <el-row :gutter="16" class="mt-4">
      <el-col v-for="item in priorityModules" :key="item.code" :xs="24" :sm="12" :lg="8">
        <el-card class="module-card" shadow="never">
          <div class="module-head">
            <div>
              <div class="module-code">{{ item.code }}</div>
              <h3>{{ item.title }}</h3>
            </div>
            <el-tag :type="item.type">{{ item.priority }}</el-tag>
          </div>
          <p>{{ item.desc }}</p>
          <el-button link type="primary" icon="ArrowRight" @click="goTarget(item.path)">进入模块</el-button>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt-4">
      <el-col :xs="24" :lg="14">
        <el-card class="ops-card" shadow="never">
          <template #header>
            <div class="card-title">第一阶段交付边界</div>
          </template>
          <el-timeline>
            <el-timeline-item v-for="item in roadmap" :key="item.title" :type="item.type" :timestamp="item.phase">
              <div class="timeline-title">{{ item.title }}</div>
              <div class="timeline-copy">{{ item.desc }}</div>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="10">
        <el-card class="ops-card" shadow="never">
          <template #header>
            <div class="card-title">企业版底座</div>
          </template>
          <div class="stack-list">
            <div v-for="item in stackItems" :key="item.label" class="stack-item">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="Index" lang="ts">
const priorityModules = [
  {
    code: 'B-029',
    title: '预约订单列表',
    priority: 'P0',
    type: 'danger',
    path: '/yy/order',
    desc: '门店、关键字、来源、方式、下单/到店时间和状态筛选。'
  },
  { code: 'B-002', title: '预约概况', priority: 'P0', type: 'danger', path: '/yy/dashboard', desc: '服务订单状态、预约时段工位和预约趋势。' },
  { code: 'B-008', title: '门店管理', priority: 'P0', type: 'danger', path: '/yy/store', desc: '门店卡片、本月订单、待服务单、营业状态和地址资料。' },
  { code: 'B-022', title: '在线选片配置', priority: 'P0', type: 'danger', path: '/yy/product', desc: '服务产品配置选片单价、入册产品和渠道产品。' },
  { code: 'C-020', title: '底片/选片', priority: 'P0', type: 'danger', path: '/yy/photo', desc: '客片相册、底片列表、选片状态和公开选片入口。' },
  {
    code: 'B-026/B-027',
    title: '渠道插件',
    priority: 'P0',
    type: 'danger',
    path: '/yy/channel',
    desc: '抖音、美团插件占位、授权账号、渠道订单和同步日志。'
  }
];

const roadmap = [
  { phase: 'P0', type: 'danger', title: '先跑通门店日常闭环', desc: '预约概况、订单、门店、产品、选片和渠道占位先达到内部试用。' },
  { phase: 'P1', type: 'warning', title: '补运营效率', desc: '员工、客户、导入导出、通知日志和微信生态接口逐步接入。' },
  { phase: 'P2', type: 'success', title: '再做统计营销', desc: '员工业绩、渠道收入、选片统计、优惠券和活动运营。' }
];

const stackItems = [
  { label: '后端', value: 'Spring Boot 3 + Sa-Token + MyBatis-Plus' },
  { label: '前端', value: 'Vue 3 + TypeScript + Element Plus' },
  { label: '多租户', value: '租户 / 门店 / 本人三级数据权限' },
  { label: '存储', value: 'PostgreSQL / MySQL + Redis + MinIO' },
  { label: '扩展', value: '微信生态、抖音、美团按插件化接入' }
];

const goTarget = (url: string) => {
  window.open(url, '__blank');
};
</script>

<style lang="scss" scoped>
.home {
  color: #1f2937;
}

.home-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 24px;
  border: 1px solid #dbe3ef;
  border-radius: 8px;
  background: linear-gradient(135deg, #0f172a 0%, #1d4ed8 55%, #0f766e 100%);
  color: #fff;

  h1 {
    margin: 8px 0;
    font-size: 28px;
    font-weight: 700;
    letter-spacing: 0;
  }

  p {
    margin: 0;
    color: rgba(255, 255, 255, 0.82);
  }
}

.overline,
.module-code {
  color: #60a5fa;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0;
  text-transform: uppercase;
}

.hero-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.module-card,
.ops-card {
  height: 100%;
  border-radius: 8px;
  border-color: #e5e7eb;
}

.module-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;

  h3 {
    margin: 6px 0 0;
    font-size: 17px;
    font-weight: 700;
  }
}

.module-card p {
  min-height: 44px;
  margin: 12px 0 10px;
  color: #64748b;
  line-height: 1.6;
}

.card-title {
  font-weight: 700;
}

.timeline-title {
  font-weight: 700;
}

.timeline-copy {
  margin-top: 4px;
  color: #64748b;
}

.stack-list {
  display: grid;
  gap: 10px;
}

.stack-item {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 12px;
  border-radius: 8px;
  background: #f8fafc;

  span {
    color: #64748b;
  }

  strong {
    text-align: right;
  }
}

@media (max-width: 768px) {
  .home-hero {
    align-items: flex-start;
    flex-direction: column;
  }

  .hero-actions {
    width: 100%;
  }
}
</style>
