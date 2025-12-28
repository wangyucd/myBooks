<template>
  <div class="book-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>图书列表</span>
          <div class="header-buttons">
            <el-button type="success" @click="handleExport" v-if="isAdmin" :loading="exportLoading">
              <el-icon><Download /></el-icon>
              导出图书
            </el-button>
            <el-button type="primary" @click="handleAdd" v-if="isAdmin">添加图书</el-button>
          </div>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="书名/作者/ISBN" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable>
            <el-option
              v-for="category in bookStore.categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="bookStore.books" style="width: 100%" v-loading="loading">
        <el-table-column prop="isbn" label="ISBN" width="150" />
        <el-table-column prop="title" label="书名" width="200" />
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="publisher" label="出版社" width="150" />
        <el-table-column label="分类" width="100">
          <template #default="{ row }">
            {{ getCategoryName(row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column label="库存" width="100">
          <template #default="{ row }">
            {{ row.availableQuantity }}/{{ row.totalQuantity }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" @click="handleBorrow(row)" v-if="canBorrow(row)">借阅</el-button>
            <el-button link type="primary" @click="handleEdit(row)" v-if="isAdmin">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)" v-if="isAdmin">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="bookStore.total"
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Download } from '@element-plus/icons-vue'
import { useBookStore } from '../stores/book'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as bookApi from '../api/book'
import * as borrowApi from '../api/borrow'

const router = useRouter()
const bookStore = useBookStore()
const userStore = useUserStore()

const loading = ref(false)
const exportLoading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const searchForm = ref({
  keyword: '',
  categoryId: null,
  status: null
})

const isAdmin = computed(() => userStore.userInfo?.role === 'ADMIN')

const canBorrow = (book) => {
  return book.status === 1 && book.availableQuantity > 0
}

const getCategoryName = (categoryId) => {
  const category = bookStore.categories.find(c => c.id === categoryId)
  return category ? category.name : '-'
}

const loadBooks = async () => {
  loading.value = true
  try {
    await bookStore.fetchBooks({
      current: currentPage.value,
      size: pageSize.value,
      ...searchForm.value
    })
  } catch (error) {
    ElMessage.error('加载图书列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadBooks()
}

const handleReset = () => {
  searchForm.value = {
    keyword: '',
    categoryId: null,
    status: null
  }
  currentPage.value = 1
  loadBooks()
}

const handleAdd = () => {
  router.push('/books/add')
}

const handleView = (row) => {
  router.push(`/books/${row.id}`)
}

const handleEdit = (row) => {
  router.push(`/books/edit/${row.id}`)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该图书吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await bookApi.deleteBook(row.id)
    ElMessage.success('删除成功')
    loadBooks()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleBorrow = async (row) => {
  try {
    await borrowApi.borrowBook(row.id)
    ElMessage.success('借阅成功')
    loadBooks()
  } catch (error) {
    ElMessage.error(error.message || '借阅失败')
  }
}

const handleExport = async () => {
  exportLoading.value = true
  try {
    const response = await bookApi.exportBooks({
      categoryId: searchForm.value.categoryId,
      status: searchForm.value.status
    })

    // 创建下载链接
    const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url

    // 生成文件名（包含时间戳）
    const timestamp = new Date().toISOString().replace(/[:.]/g, '').slice(0, 15)
    link.download = `图书导出_${timestamp}.xlsx`

    // 触发下载
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  } finally {
    exportLoading.value = false
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadBooks()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadBooks()
}

onMounted(async () => {
  await bookStore.fetchCategories()
  loadBooks()
})
</script>

<style scoped>
.book-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-buttons {
  display: flex;
  gap: 10px;
}

.search-form {
  margin-bottom: 20px;
}
</style>