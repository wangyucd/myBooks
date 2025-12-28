<template>
  <div class="statistics">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <el-statistic title="图书总数" :value="overview.totalBooks">
            <template #suffix>本</template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic title="用户总数" :value="overview.totalUsers">
            <template #suffix>人</template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic title="借阅中" :value="overview.borrowedBooks">
            <template #suffix>本</template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic title="逾期未还" :value="overview.overdueBooks">
            <template #suffix>本</template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>热门图书 Top 10</span>
          </template>
          <el-table :data="popularBooks" style="width: 100%">
            <el-table-column type="index" label="排名" width="80" />
            <el-table-column prop="title" label="书名" />
            <el-table-column prop="author" label="作者" width="120" />
            <el-table-column prop="borrowCount" label="借阅次数" width="100" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>借阅排行 Top 10</span>
          </template>
          <el-table :data="borrowRanking" style="width: 100%">
            <el-table-column type="index" label="排名" width="80" />
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="realName" label="姓名" width="120" />
            <el-table-column prop="borrowCount" label="借阅次数" width="100" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <el-statistic title="活跃用户" :value="userActivity.activeUsers">
            <template #suffix>人</template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <el-statistic title="总评论数" :value="userActivity.totalComments">
            <template #suffix>条</template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as statisticsApi from '../api/statistics'

const overview = ref({
  totalBooks: 0,
  totalUsers: 0,
  borrowedBooks: 0,
  overdueBooks: 0
})

const popularBooks = ref([])
const borrowRanking = ref([])
const userActivity = ref({
  activeUsers: 0,
  totalComments: 0
})

const loadOverview = async () => {
  try {
    const response = await statisticsApi.getOverview()
    overview.value = response.data
  } catch (error) {
    ElMessage.error('加载概览数据失败')
  }
}

const loadPopularBooks = async () => {
  try {
    const response = await statisticsApi.getPopularBooks()
    popularBooks.value = response.data.popularBooks || []
  } catch (error) {
    ElMessage.error('加载热门图书失败')
  }
}

const loadBorrowRanking = async () => {
  try {
    const response = await statisticsApi.getBorrowRanking()
    borrowRanking.value = response.data.borrowRanking || []
  } catch (error) {
    ElMessage.error('加载借阅排行失败')
  }
}

const loadUserActivity = async () => {
  try {
    const response = await statisticsApi.getUserActivity()
    userActivity.value = response.data
  } catch (error) {
    ElMessage.error('加载用户活跃度失败')
  }
}

onMounted(() => {
  loadOverview()
  loadPopularBooks()
  loadBorrowRanking()
  loadUserActivity()
})
</script>

<style scoped>
.statistics {
  padding: 20px;
}
</style>