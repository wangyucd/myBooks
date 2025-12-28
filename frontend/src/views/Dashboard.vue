<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon book-icon">
              <el-icon :size="40"><Reading /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalBooks }}</div>
              <div class="stat-label">图书总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon user-icon">
              <el-icon :size="40"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalUsers }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon borrow-icon">
              <el-icon :size="40"><List /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.activeBorrows }}</div>
              <div class="stat-label">借阅中</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon overdue-icon">
              <el-icon :size="40"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.overdue }}</div>
              <div class="stat-label">逾期未还</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>欢迎来到 myBooks</span>
            </div>
          </template>
          <div class="welcome-content">
            <p>这是一个小型图书管理系统,提供以下功能:</p>
            <ul>
              <li>图书管理 - 添加、编辑、删除图书</li>
              <li>借阅管理 - 借阅、归还、预约图书</li>
              <li>用户管理 - 管理用户信息和权限</li>
              <li>统计分析 - 查看借阅统计和热门图书</li>
            </ul>
            <p>当前用户: {{ userStore.userInfo?.realName }}</p>
            <p>用户角色: {{ userStore.userInfo?.role === 'ADMIN' ? '管理员' : '普通用户' }}</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>快速操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="goToBooks">
              <el-icon><Reading /></el-icon>
              查看图书
            </el-button>
            <el-button type="success" @click="goToBorrows">
              <el-icon><List /></el-icon>
              我的借阅
            </el-button>
            <el-button type="warning" @click="goToStatistics">
              <el-icon><DataAnalysis /></el-icon>
              统计分析
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import * as statisticsApi from '../api/statistics'

const router = useRouter()
const userStore = useUserStore()

const stats = ref({
  totalBooks: 0,
  totalUsers: 0,
  activeBorrows: 0,
  overdue: 0
})

const loadStats = async () => {
  try {
    const response = await statisticsApi.getOverview()
    stats.value = {
      totalBooks: response.data.totalBooks,
      totalUsers: response.data.totalUsers,
      activeBorrows: response.data.borrowedBooks,
      overdue: response.data.overdueBooks
    }
  } catch (error) {
    ElMessage.error('加载统计数据失败')
  }
}

onMounted(() => {
  loadStats()
})

const goToBooks = () => {
  router.push('/books')
}

const goToBorrows = () => {
  router.push('/borrows')
}

const goToStatistics = () => {
  router.push('/statistics')
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.book-icon {
  background-color: #409eff;
  color: #fff;
}

.user-icon {
  background-color: #67c23a;
  color: #fff;
}

.borrow-icon {
  background-color: #e6a23c;
  color: #fff;
}

.overdue-icon {
  background-color: #f56c6c;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.content-row {
  margin-top: 20px;
}

.welcome-content p {
  margin: 10px 0;
  color: #666;
}

.welcome-content ul {
  margin: 10px 0;
  padding-left: 20px;
  color: #666;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.quick-actions .el-button {
  width: 100%;
  justify-content: flex-start;
}
</style>