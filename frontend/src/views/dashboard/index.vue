<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6" v-for="(item, index) in statsCards" :key="index">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: item.color }">
              <el-icon :size="28" color="#fff">
                <component :is="item.icon" />
              </el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ item.value }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>成长趋势</span>
              <el-select v-model="chartType" size="small" style="width: 120px">
                <el-option label="综合评价" value="evaluation" />
                <el-option label="档案数量" value="portfolio" />
              </el-select>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>待办事项</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="(item, index) in todoList"
              :key="index"
              :type="item.type"
              :timestamp="item.time"
              placement="top"
            >
              <el-card :shadow="item.pending ? 'hover' : 'never'" class="todo-card">
                <div class="todo-content">
                  <el-tag :type="item.tagType" size="small">{{ item.tag }}</el-tag>
                  <span class="todo-text">{{ item.content }}</span>
                </div>
                <div class="todo-actions" v-if="item.pending">
                  <el-button type="primary" link size="small">处理</el-button>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近档案</span>
              <el-button type="primary" link size="small" @click="goToPortfolio">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentPortfolios" style="width: 100%">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="category" label="分类" width="100">
              <template #default="scope">
                <el-tag :type="getCategoryType(scope.row.category)" size="small">
                  {{ getCategoryName(scope.row.category) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" size="small">
                  {{ getStatusName(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="160">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>评价维度分布</span>
            </div>
          </template>
          <div ref="radarChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const router = useRouter()
const chartType = ref('evaluation')
const trendChartRef = ref(null)
const radarChartRef = ref(null)

const statsCards = ref([
  { label: '成长档案', value: 156, icon: 'Document', color: '#409EFF' },
  { label: '待审核', value: 8, icon: 'CircleCheck', color: '#E6A23C' },
  { label: '教师评语', value: 89, icon: 'EditPen', color: '#67C23A' },
  { label: '家长反馈', value: 45, icon: 'ChatDotRound', color: '#F56C6C' }
])

const todoList = ref([
  {
    type: 'primary',
    time: '2024-01-15 09:30',
    tag: '审核',
    tagType: 'warning',
    content: '有3份档案待审核',
    pending: true
  },
  {
    type: 'success',
    time: '2024-01-14 16:45',
    tag: '评语',
    tagType: 'success',
    content: '张老师为您的孩子写了新学期评语',
    pending: false
  },
  {
    type: 'info',
    time: '2024-01-13 14:20',
    tag: '反馈',
    tagType: 'info',
    content: '家长反馈已回复',
    pending: false
  }
])

const recentPortfolios = ref([
  { id: 1, title: '数学竞赛获奖证书', category: 1, status: 3, createTime: '2024-01-15 10:30:00' },
  { id: 2, title: '校园运动会100米冠军', category: 4, status: 3, createTime: '2024-01-14 15:20:00' },
  { id: 3, title: '社会实践活动报告', category: 5, status: 2, createTime: '2024-01-13 09:45:00' },
  { id: 4, title: '期末成绩单', category: 1, status: 5, createTime: '2024-01-12 16:30:00' }
])

const categories = {
  1: { name: '学业', type: 'primary' },
  2: { name: '德育', type: 'success' },
  3: { name: '艺术', type: 'warning' },
  4: { name: '体育', type: 'danger' },
  5: { name: '社会实践', type: 'info' },
  6: { name: '其他', type: '' }
}

const statuses = {
  0: { name: '草稿', type: 'info' },
  1: { name: '已提交', type: 'warning' },
  2: { name: '审核中', type: 'primary' },
  3: { name: '已通过', type: 'success' },
  4: { name: '已拒绝', type: 'danger' },
  5: { name: '已归档', type: 'info' }
}

function getCategoryName(category) {
  return categories[category]?.name || '其他'
}

function getCategoryType(category) {
  return categories[category]?.type || ''
}

function getStatusName(status) {
  return statuses[status]?.name || '未知'
}

function getStatusType(status) {
  return statuses[status]?.type || 'info'
}

function formatDate(date) {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

function goToPortfolio() {
  router.push('/portfolio')
}

function initTrendChart() {
  if (!trendChartRef.value) return
  
  const chart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['学业', '德育', '综合评分']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['9月', '10月', '11月', '12月', '1月']
    },
    yAxis: {
      type: 'value',
      max: 100
    },
    series: [
      {
        name: '学业',
        type: 'line',
        smooth: true,
        data: [85, 87, 88, 89, 92]
      },
      {
        name: '德育',
        type: 'line',
        smooth: true,
        data: [90, 89, 91, 92, 93]
      },
      {
        name: '综合评分',
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        data: [88, 88, 90, 91, 93]
      }
    ]
  }
  chart.setOption(option)
  window.addEventListener('resize', () => chart.resize())
}

function initRadarChart() {
  if (!radarChartRef.value) return
  
  const chart = echarts.init(radarChartRef.value)
  const option = {
    tooltip: {},
    radar: {
      indicator: [
        { name: '思想品德', max: 100 },
        { name: '学业水平', max: 100 },
        { name: '身心健康', max: 100 },
        { name: '艺术素养', max: 100 },
        { name: '社会实践', max: 100 }
      ],
      radius: '65%'
    },
    series: [{
      type: 'radar',
      data: [
        {
          value: [92, 88, 85, 78, 82],
          name: '本学期',
          areaStyle: {
            color: 'rgba(64, 158, 255, 0.3)'
          },
          lineStyle: {
            color: '#409EFF'
          }
        }
      ]
    }]
  }
  chart.setOption(option)
  window.addEventListener('resize', () => chart.resize())
}

onMounted(() => {
  nextTick(() => {
    initTrendChart()
    initRadarChart()
  })
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      gap: 16px;

      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
      }

      .stat-info {
        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #303133;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .chart-container {
    height: 350px;
    width: 100%;
  }

  .todo-card {
    :deep(.el-card__body) {
      padding: 12px;
    }

    .todo-content {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;

      .todo-text {
        font-size: 13px;
        color: #606266;
      }
    }

    .todo-actions {
      text-align: right;
    }
  }
}
</style>
