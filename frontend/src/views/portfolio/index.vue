<template>
  <div class="portfolio-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>成长档案列表</span>
          <div class="header-actions">
            <el-button type="primary" @click="goCreate" v-if="isStudent || isTeacher">
              <el-icon><Plus /></el-icon>
              新建档案
            </el-button>
          </div>
        </div>
      </template>
      
      <div class="search-form">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="标题">
            <el-input
              v-model="searchForm.title"
              placeholder="请输入标题关键词"
              clearable
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="searchForm.category" placeholder="请选择分类" clearable style="width: 150px">
              <el-option label="学业" :value="1" />
              <el-option label="德育" :value="2" />
              <el-option label="艺术" :value="3" />
              <el-option label="体育" :value="4" />
              <el-option label="社会实践" :value="5" />
              <el-option label="其他" :value="6" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
              <el-option label="草稿" :value="0" />
              <el-option label="已提交" :value="1" />
              <el-option label="审核中" :value="2" />
              <el-option label="已通过" :value="3" />
              <el-option label="已拒绝" :value="4" />
              <el-option label="已归档" :value="5" />
            </el-select>
          </el-form-item>
          <el-form-item label="学年">
            <el-select v-model="searchForm.academicYear" placeholder="请选择学年" clearable style="width: 150px">
              <el-option label="2024-2025" value="2024-2025" />
              <el-option label="2023-2024" value="2023-2024" />
              <el-option label="2022-2023" value="2022-2023" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="scope">
            <el-link type="primary" @click="goDetail(scope.row.id)">
              {{ scope.row.title }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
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
        <el-table-column prop="academicYear" label="学年" width="120" />
        <el-table-column prop="semester" label="学期" width="80">
          <template #default="scope">
            {{ scope.row.semester === 1 ? '上学期' : '下学期' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="goDetail(scope.row.id)">
              详情
            </el-button>
            <el-button
              type="primary"
              link
              size="small"
              :disabled="scope.row.status !== 0 && scope.row.status !== 4"
              @click="handleSubmit(scope.row)"
              v-if="(isStudent || isTeacher) && scope.row.status !== 1 && scope.row.status !== 2 && scope.row.status !== 5"
            >
              提交
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              :disabled="scope.row.status !== 0 && scope.row.status !== 4"
              @click="handleDelete(scope.row)"
              v-if="isStudent || isTeacher"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

const isStudent = ref(userStore.isStudent)
const isTeacher = ref(userStore.isTeacher)
const loading = ref(false)

const searchForm = reactive({
  title: '',
  category: null,
  status: null,
  academicYear: '',
  semester: null
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([
  {
    id: 1,
    title: '数学竞赛获奖证书',
    description: '参加全国中学生数学竞赛获得三等奖',
    category: 1,
    status: 3,
    academicYear: '2024-2025',
    semester: 1,
    createTime: '2024-01-15 10:30:00'
  },
  {
    id: 2,
    title: '校园运动会100米冠军',
    description: '参加学校秋季运动会获得男子100米冠军',
    category: 4,
    status: 3,
    academicYear: '2024-2025',
    semester: 1,
    createTime: '2024-01-14 15:20:00'
  },
  {
    id: 3,
    title: '社会实践活动报告',
    description: '社区服务实践活动总结报告',
    category: 5,
    status: 2,
    academicYear: '2024-2025',
    semester: 1,
    createTime: '2024-01-13 09:45:00'
  },
  {
    id: 4,
    title: '美术作品展览',
    description: '我的水彩画作品参加学校艺术节展览',
    category: 3,
    status: 1,
    academicYear: '2024-2025',
    semester: 1,
    createTime: '2024-01-12 14:30:00'
  },
  {
    id: 5,
    title: '期中成绩单',
    description: '本学期期中考试成绩汇总',
    category: 1,
    status: 0,
    academicYear: '2024-2025',
    semester: 1,
    createTime: '2024-01-11 16:00:00'
  }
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

function goCreate() {
  router.push('/portfolio/create')
}

function goDetail(id) {
  router.push(`/portfolio/${id}`)
}

function handleSearch() {
  pagination.currentPage = 1
  fetchData()
}

function handleReset() {
  searchForm.title = ''
  searchForm.category = null
  searchForm.status = null
  searchForm.academicYear = ''
  searchForm.semester = null
  handleSearch()
}

function handleSizeChange(val) {
  pagination.pageSize = val
  fetchData()
}

function handleCurrentChange(val) {
  pagination.currentPage = val
  fetchData()
}

async function fetchData() {
  loading.value = true
  try {
    pagination.total = 25
  } finally {
    loading.value = false
  }
}

async function handleSubmit(row) {
  try {
    await ElMessageBox.confirm('确定要提交该档案吗？提交后将进入审核流程。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('提交成功')
    fetchData()
  } catch {}
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该档案吗？此操作不可恢复。', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('删除成功')
    fetchData()
  } catch {}
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.portfolio-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
    padding: 20px;
    background-color: #f5f7fa;
    border-radius: 4px;
  }

  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
