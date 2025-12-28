<template>
  <div class="borrow-list">
    <el-card>
      <template #header>
        <span>我的借阅</span>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="借阅中" value="BORROWED" />
            <el-option label="已归还" value="RETURNED" />
            <el-option label="逾期" value="OVERDUE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="borrows" style="width: 100%" v-loading="loading">
        <el-table-column prop="book.title" label="书名" width="200" />
        <el-table-column prop="book.author" label="作者" width="120" />
        <el-table-column prop="borrowDate" label="借阅日期" width="180">
          <template #default="{ row }">
            {{ formatDate(row.borrowDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="应还日期" width="180">
          <template #default="{ row }">
            {{ formatDate(row.dueDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="returnDate" label="归还日期" width="180">
          <template #default="{ row }">
            {{ row.returnDate ? formatDate(row.returnDate) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleReturn(row)" v-if="row.status === 'BORROWED'">
              归还
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as borrowApi from '../api/borrow'

const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const borrows = ref([])
const searchForm = ref({
  status: ''
})

const formatDate = (date) => {
  return new Date(date).toLocaleString('zh-CN')
}

const getStatusType = (status) => {
  const map = {
    BORROWED: 'warning',
    RETURNED: 'success',
    OVERDUE: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    BORROWED: '借阅中',
    RETURNED: '已归还',
    OVERDUE: '逾期'
  }
  return map[status] || status
}

const loadBorrows = async () => {
  loading.value = true
  try {
    const response = await borrowApi.getMyBorrows({
      current: currentPage.value,
      size: pageSize.value,
      ...searchForm.value
    })
    borrows.value = response.data.records
    total.value = response.data.total
  } catch (error) {
    ElMessage.error('加载借阅记录失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadBorrows()
}

const handleReset = () => {
  searchForm.value = {
    status: ''
  }
  currentPage.value = 1
  loadBorrows()
}

const handleReturn = async (row) => {
  try {
    await ElMessageBox.confirm('确定要归还该图书吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await borrowApi.returnBook(row.id)
    ElMessage.success('归还成功')
    loadBorrows()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('归还失败')
    }
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadBorrows()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadBorrows()
}

onMounted(() => {
  loadBorrows()
})
</script>

<style scoped>
.borrow-list {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
}
</style>