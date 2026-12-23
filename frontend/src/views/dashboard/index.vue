<template>
  <div class="dashboard page-container">
    <section class="hero">
      <div class="hero-left">
        <p class="hello">{{ greeting }}，{{ store.nickname }}</p>
        <h1>设备管理系统 · 数据看板</h1>
        <p class="desc">
          当前共管理 <strong>{{ overview.colleges || 0 }}</strong> 个学院、<strong>{{ overview.classes || 0 }}</strong>
          个班级、<strong>{{ overview.total || 0 }}</strong> 台设备，在用率
          <strong>{{ overview.inUseRate || 0 }}%</strong>。
        </p>
      </div>
      <div class="hero-right">
        <div class="hero-chip">
          <span>今日日期</span>
          <strong>{{ today }}</strong>
        </div>
        <el-button class="ai-btn" size="large" @click="router.push('/ai/chat')">
          <el-icon><MagicStick /></el-icon>
          咨询 AI 设备助手
        </el-button>
      </div>
      <div class="hero-glow"></div>
    </section>

    <section class="stat-grid">
      <div v-for="stat in statCards" :key="stat.label" class="stat-card">
        <span class="stat-label">{{ stat.label }}</span>
        <div class="stat-value">{{ stat.value }}</div>
        <div class="stat-foot">{{ stat.foot }}</div>
        <div class="stat-icon" :style="{ background: stat.color }">
          <el-icon><component :is="stat.icon" /></el-icon>
        </div>
      </div>
    </section>

    <section class="chart-grid">
      <div class="app-card chart-card">
        <div class="chart-head">
          <h3>设备状态分布</h3>
          <span>共 {{ overview.total || 0 }} 台</span>
        </div>
        <EChart :option="statusOption" height="300px" />
      </div>

      <div class="app-card chart-card">
        <div class="chart-head">
          <h3>各学院设备数量</h3>
          <span>按学院统计</span>
        </div>
        <EChart :option="collegeOption" height="300px" />
      </div>

      <div class="app-card chart-card">
        <div class="chart-head">
          <h3>设备分类占比</h3>
          <span>Top 分类</span>
        </div>
        <EChart :option="categoryOption" height="300px" />
      </div>

      <div class="app-card chart-card">
        <div class="chart-head">
          <h3>机房 / 教室 / 宿舍</h3>
          <span>使用场所分布</span>
        </div>
        <EChart :option="locationOption" height="300px" />
      </div>

      <div class="app-card chart-card wide">
        <div class="chart-head">
          <h3>近 6 个月维修趋势</h3>
          <span>设备维修工单数量</span>
        </div>
        <EChart :option="trendOption" height="300px" />
      </div>

      <div class="app-card chart-card">
        <div class="chart-head">
          <h3>班级设备 Top 10</h3>
          <span>设备数量最多的班级</span>
        </div>
        <EChart :option="classOption" height="300px" />
      </div>
    </section>

    <section class="bottom-grid">
      <div class="app-card recent-card">
        <div class="chart-head">
          <h3>最新维修工单</h3>
          <el-button link type="primary" @click="router.push('/device/repair')">查看全部</el-button>
        </div>
        <el-table :data="recentRepairs" size="small" style="width: 100%">
          <el-table-column prop="deviceName" label="设备" min-width="140" />
          <el-table-column prop="faultDesc" label="故障描述" min-width="200" show-overflow-tooltip />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="repairTag(row.repairStatus)" effect="light" size="small">
                {{ repairText(row.repairStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="报修时间" width="170">
            <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
          </el-table-column>
        </el-table>
      </div>

      <div class="app-card quick-card">
        <div class="chart-head">
          <h3>快捷入口</h3>
          <span>常用操作</span>
        </div>
        <div class="quick-list">
          <div v-for="item in quickLinks" :key="item.path" class="quick-item" @click="router.push(item.path)">
            <div class="quick-icon" :style="{ background: item.color }">
              <el-icon><component :is="item.icon" /></el-icon>
            </div>
            <div>
              <strong>{{ item.title }}</strong>
              <span>{{ item.desc }}</span>
            </div>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import EChart from '@/components/EChart.vue'
import { useUserStore } from '@/store/user'
import { formatDateTime } from '@/utils/common'
import {
  overviewApi,
  statusChartApi,
  categoryChartApi,
  locationChartApi,
  collegeChartApi,
  classChartApi,
  repairTrendApi
} from '@/api/dashboard'
import { recentRepairApi } from '@/api/device'

const router = useRouter()
const store = useUserStore()

const overview = ref({})
const statusData = ref([])
const categoryData = ref([])
const locationData = ref([])
const collegeData = ref([])
const classData = ref([])
const trendData = ref([])
const recentRepairs = ref([])

const today = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
  weekday: 'long'
})

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const statCards = computed(() => [
  {
    label: '设备总数',
    value: overview.value.total || 0,
    foot: `覆盖 ${overview.value.classes || 0} 个班级`,
    icon: 'Monitor',
    color: 'linear-gradient(135deg, #2563eb, #3b82f6)'
  },
  {
    label: '在用设备',
    value: overview.value.inUse || 0,
    foot: `在用率 ${overview.value.inUseRate || 0}%`,
    icon: 'CircleCheck',
    color: 'linear-gradient(135deg, #0d9488, #14b8a6)'
  },
  {
    label: '维修中设备',
    value: overview.value.repairing || 0,
    foot: `待处理工单 ${overview.value.pendingRepair || 0} 条`,
    icon: 'Tools',
    color: 'linear-gradient(135deg, #d97706, #f59e0b)'
  },
  {
    label: '闲置 / 报废',
    value: `${overview.value.idle || 0} / ${overview.value.scrapped || 0}`,
    foot: '闲置设备可随时调配',
    icon: 'Delete',
    color: 'linear-gradient(135deg, #b91c1c, #ef4444)'
  },
  {
    label: '学院 / 班级',
    value: `${overview.value.colleges || 0} / ${overview.value.classes || 0}`,
    foot: '三级组织架构',
    icon: 'OfficeBuilding',
    color: 'linear-gradient(135deg, #1e40af, #38bdf8)'
  },
  {
    label: '系统用户',
    value: overview.value.users || 0,
    foot: '按角色分配按钮权限',
    icon: 'User',
    color: 'linear-gradient(135deg, #475569, #64748b)'
  }
])

const palette = ['#2563eb', '#14b8a6', '#f59e0b', '#ef4444', '#0ea5e9', '#64748b', '#84cc16']

const statusOption = computed(() => ({
  color: ['#14b8a6', '#94a3b8', '#f59e0b', '#ef4444'],
  tooltip: { trigger: 'item', formatter: '{b}: {c} 台 ({d}%)' },
  legend: { bottom: 0, icon: 'circle', textStyle: { color: '#64748b' } },
  series: [
    {
      type: 'pie',
      radius: ['48%', '72%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 3 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontWeight: 700, formatter: '{b}\n{c} 台' }
      },
      data: statusData.value
    }
  ]
}))

const collegeOption = computed(() => ({
  color: ['#2563eb'],
  grid: { left: 90, right: 30, top: 20, bottom: 20 },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  xAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#eef2f7' } },
    axisLabel: { color: '#94a3b8' }
  },
  yAxis: {
    type: 'category',
    data: collegeData.value.map((i) => i.name),
    axisLabel: { color: '#475569' },
    axisLine: { lineStyle: { color: '#e2e8f0' } }
  },
  series: [
    {
      type: 'bar',
      barWidth: 16,
      data: collegeData.value.map((i) => i.value),
      itemStyle: {
        borderRadius: [0, 8, 8, 0],
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 1,
          y2: 0,
          colorStops: [
            { offset: 0, color: '#60a5fa' },
            { offset: 1, color: '#1d4ed8' }
          ]
        }
      },
      label: { show: true, position: 'right', color: '#1d4ed8', fontWeight: 600 }
    }
  ]
}))

const categoryOption = computed(() => ({
  color: palette,
  tooltip: { trigger: 'item', formatter: '{b}: {c} 台 ({d}%)' },
  legend: { bottom: 0, type: 'scroll', textStyle: { color: '#64748b', fontSize: 12 } },
  series: [
    {
      type: 'pie',
      radius: '66%',
      center: ['50%', '44%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { color: '#475569', fontSize: 11, formatter: '{b}\n{c}' },
      data: categoryData.value
    }
  ]
}))

const locationOption = computed(() => ({
  color: ['#2563eb', '#14b8a6', '#f59e0b'],
  grid: { left: 40, right: 20, top: 24, bottom: 30 },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  xAxis: {
    type: 'category',
    data: locationData.value.map((i) => i.name),
    axisLabel: { color: '#475569' },
    axisLine: { lineStyle: { color: '#e2e8f0' } }
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#eef2f7' } },
    axisLabel: { color: '#94a3b8' }
  },
  series: [
    {
      type: 'bar',
      barWidth: 42,
      data: locationData.value.map((i, index) => ({
        value: i.value,
        itemStyle: { color: ['#2563eb', '#14b8a6', '#f59e0b'][index % 3], borderRadius: [8, 8, 0, 0] }
      })),
      label: { show: true, position: 'top', color: '#334155', fontWeight: 600 }
    }
  ]
}))

const trendOption = computed(() => ({
  color: ['#2563eb'],
  grid: { left: 46, right: 24, top: 30, bottom: 30 },
  tooltip: { trigger: 'axis' },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: trendData.value.map((i) => i.name),
    axisLabel: { color: '#475569' },
    axisLine: { lineStyle: { color: '#e2e8f0' } }
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#eef2f7' } },
    axisLabel: { color: '#94a3b8' }
  },
  series: [
    {
      name: '维修工单',
      type: 'line',
      smooth: true,
      symbolSize: 8,
      data: trendData.value.map((i) => i.value),
      lineStyle: { width: 3 },
      itemStyle: { color: '#2563eb' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(37, 99, 235, 0.28)' },
            { offset: 1, color: 'rgba(37, 99, 235, 0.02)' }
          ]
        }
      }
    }
  ]
}))

const classOption = computed(() => ({
  color: ['#14b8a6'],
  grid: { left: 30, right: 20, top: 20, bottom: 90 },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  xAxis: {
    type: 'category',
    data: classData.value.map((i) => i.name),
    axisLabel: { color: '#475569', interval: 0, rotate: 32, fontSize: 10 },
    axisLine: { lineStyle: { color: '#e2e8f0' } }
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#eef2f7' } },
    axisLabel: { color: '#94a3b8' }
  },
  series: [
    {
      type: 'bar',
      barWidth: 18,
      data: classData.value.map((i) => i.value),
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: '#2dd4bf' },
            { offset: 1, color: '#0f766e' }
          ]
        }
      }
    }
  ]
}))

const repairText = (status) => ['待处理', '维修中', '已完成'][status] || '待处理'
const repairTag = (status) => (['warning', 'primary', 'success'][status] || 'info')

const quickLinks = [
  { title: '设备台账', desc: '查看 / 新增 / 导出设备', path: '/device/list', icon: 'List', color: 'linear-gradient(135deg,#2563eb,#60a5fa)' },
  { title: '维修工单', desc: '处理设备报修', path: '/device/repair', icon: 'Tools', color: 'linear-gradient(135deg,#d97706,#fbbf24)' },
  { title: '组织架构', desc: '学院 / 专业 / 班级', path: '/system/dept', icon: 'OfficeBuilding', color: 'linear-gradient(135deg,#0d9488,#2dd4bf)' },
  { title: 'AI 助手', desc: '问设备情况', path: '/ai/chat', icon: 'MagicStick', color: 'linear-gradient(135deg,#1e40af,#38bdf8)' }
]

const loadData = async () => {
  const results = await Promise.allSettled([
    overviewApi(),
    statusChartApi(),
    categoryChartApi(),
    locationChartApi(),
    collegeChartApi(),
    classChartApi(),
    repairTrendApi(),
    recentRepairApi(6)
  ])
  const value = (index, fallback) =>
    results[index].status === 'fulfilled' ? results[index].value : fallback

  overview.value = value(0, {})
  statusData.value = value(1, [])
  categoryData.value = value(2, [])
  locationData.value = value(3, [])
  collegeData.value = value(4, [])
  classData.value = value(5, [])
  trendData.value = value(6, [])
  recentRepairs.value = value(7, [])
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.dashboard {
  padding-top: 24px;
}

.hero {
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 30px 34px;
  border-radius: 18px;
  background: linear-gradient(120deg, #0f2a5c 0%, #1d4ed8 62%, #0f766e 100%);
  color: #fff;
  box-shadow: 0 18px 40px rgba(15, 42, 92, 0.28);

  .hello {
    margin: 0 0 10px;
    color: rgba(255, 255, 255, 0.65);
    font-size: 13px;
    letter-spacing: 1px;
  }

  h1 {
    margin: 0 0 12px;
    font-size: 26px;
    letter-spacing: 1px;
  }

  .desc {
    margin: 0;
    font-size: 13px;
    color: rgba(255, 255, 255, 0.72);

    strong {
      color: #7dd3fc;
      font-size: 15px;
      padding: 0 3px;
    }
  }

  .hero-right {
    display: flex;
    align-items: center;
    gap: 14px;
    z-index: 2;
  }

  .hero-chip {
    padding: 10px 16px;
    border-radius: 12px;
    background: rgba(255, 255, 255, 0.12);
    border: 1px solid rgba(255, 255, 255, 0.18);
    text-align: center;

    span {
      display: block;
      font-size: 11px;
      color: rgba(255, 255, 255, 0.6);
    }

    strong {
      font-size: 13px;
    }
  }

  .ai-btn {
    background: linear-gradient(90deg, #38bdf8, #14b8a6);
    border: none;
    color: #fff;
    font-weight: 600;
    box-shadow: 0 10px 24px rgba(20, 184, 166, 0.35);
  }

  .hero-glow {
    position: absolute;
    width: 360px;
    height: 360px;
    border-radius: 50%;
    right: -80px;
    top: -180px;
    background: radial-gradient(circle, rgba(94, 234, 212, 0.35), transparent 65%);
  }
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
  margin-top: 20px;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18px;
  margin-top: 20px;
}

.chart-card {
  padding: 18px 20px 8px;

  &.wide {
    grid-column: span 2;
  }
}

.chart-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;

  h3 {
    margin: 0;
    font-size: 15px;
    color: #0f2a5c;
    position: relative;
    padding-left: 12px;

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 3px;
      bottom: 3px;
      width: 4px;
      border-radius: 4px;
      background: linear-gradient(180deg, #2563eb, #14b8a6);
    }
  }

  span {
    font-size: 12px;
    color: #94a3b8;
  }
}

.bottom-grid {
  display: grid;
  grid-template-columns: 1.55fr 1fr;
  gap: 18px;
  margin-top: 20px;
  padding-bottom: 10px;
}

.recent-card,
.quick-card {
  padding: 18px 20px;
}

.quick-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 10px;
}

.quick-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 12px;
  border: 1px solid #eef2f7;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: #bfdbfe;
    background: #f8fbff;
    transform: translateX(3px);
  }

  .quick-icon {
    width: 38px;
    height: 38px;
    border-radius: 10px;
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
  }

  strong {
    display: block;
    font-size: 13px;
    color: #1f2937;
  }

  span {
    font-size: 11px;
    color: #94a3b8;
  }

  .arrow {
    margin-left: auto;
    color: #cbd5e1;
  }
}

@media (max-width: 1400px) {
  .stat-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1100px) {
  .chart-grid,
  .bottom-grid {
    grid-template-columns: 1fr;
  }

  .chart-card.wide {
    grid-column: span 1;
  }

  .hero {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
