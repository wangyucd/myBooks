<template>
  <div class="book-detail">
    <el-page-header @back="handleBack" title="返回" />
    
    <el-card style="margin-top: 20px" v-loading="loading">
      <el-descriptions :column="2" border v-if="book">
        <el-descriptions-item label="ISBN">{{ book.isbn }}</el-descriptions-item>
        <el-descriptions-item label="书名">{{ book.title }}</el-descriptions-item>
        <el-descriptions-item label="作者">{{ book.author }}</el-descriptions-item>
        <el-descriptions-item label="出版社">{{ book.publisher }}</el-descriptions-item>
        <el-descriptions-item label="出版日期">{{ formatDate(book.publishDate) }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ getCategoryName(book.categoryId) }}</el-descriptions-item>
        <el-descriptions-item label="价格">¥{{ book.price }}</el-descriptions-item>
        <el-descriptions-item label="库存">
          {{ book.availableQuantity }}/{{ book.totalQuantity }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="book.status === 1 ? 'success' : 'danger'">
            {{ book.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="封面" :span="2">
          <el-image
            v-if="book.coverImage"
            :src="book.coverImage"
            :preview-src-list="[book.coverImage]"
            style="width: 200px; height: 280px"
          />
          <span v-else>暂无封面</span>
        </el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">
          {{ book.description || '暂无描述' }}
        </el-descriptions-item>
      </el-descriptions>

      <div style="margin-top: 20px" v-if="!isAdmin">
        <el-button
          type="primary"
          @click="handleBorrow"
          :disabled="!canBorrow"
        >
          {{ canBorrow ? '借阅' : '不可借阅' }}
        </el-button>
        <el-button @click="handleReserve">预约</el-button>
      </div>
    </el-card>

    <el-card style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>图书评论</span>
          <el-button type="primary" size="small" @click="showCommentDialog = true">
            添加评论
          </el-button>
        </div>
      </template>

      <div v-if="comments.length === 0" style="text-align: center; color: #999; padding: 20px">
        暂无评论
      </div>
      <el-timeline v-else>
        <el-timeline-item
          v-for="comment in comments"
          :key="comment.id"
          :timestamp="formatDate(comment.createTime)"
        >
          <el-card>
            <div class="comment-header">
              <span>评分: </span>
              <el-rate v-model="comment.rating" disabled />
            </div>
            <div style="margin-top: 10px">{{ comment.content }}</div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <el-dialog v-model="showCommentDialog" title="添加评论" width="500px">
      <el-form :model="commentForm" :rules="commentRules" ref="commentFormRef" label-width="80px">
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="commentForm.rating" />
        </el-form-item>
        <el-form-item label="评论内容" prop="content">
          <el-input
            v-model="commentForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入评论内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCommentDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitComment">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useBookStore } from '../stores/book'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import * as borrowApi from '../api/borrow'
import * as commentApi from '../api/comment'

const router = useRouter()
const route = useRoute()
const bookStore = useBookStore()
const userStore = useUserStore()

const loading = ref(false)
const book = ref(null)
const comments = ref([])
const showCommentDialog = ref(false)
const commentFormRef = ref(null)

const isAdmin = computed(() => userStore.userInfo?.role === 'ADMIN')
const canBorrow = computed(() => {
  return book.value && book.value.status === 1 && book.value.availableQuantity > 0
})

const commentForm = ref({
  rating: 5,
  content: ''
})

const commentRules = {
  rating: [{ required: true, message: '请选择评分', trigger: 'change' }],
  content: [{ required: true, message: '请输入评论内容', trigger: 'blur' }]
}

const formatDate = (date) => {
  return date ? new Date(date).toLocaleString('zh-CN') : '-'
}

const getCategoryName = (categoryId) => {
  const category = bookStore.categories.find(c => c.id === categoryId)
  return category ? category.name : '-'
}

const loadBookDetail = async () => {
  loading.value = true
  try {
    await bookStore.fetchBookDetail(route.params.id)
    book.value = bookStore.currentBook
    await loadComments()
  } catch (error) {
    ElMessage.error('加载图书详情失败')
  } finally {
    loading.value = false
  }
}

const loadComments = async () => {
  try {
    const response = await commentApi.getCommentsByBookId(route.params.id)
    comments.value = response.data
  } catch (error) {
    ElMessage.error('加载评论失败')
  }
}

const handleBorrow = async () => {
  try {
    await borrowApi.borrowBook(route.params.id)
    ElMessage.success('借阅成功')
    loadBookDetail()
  } catch (error) {
    ElMessage.error(error.message || '借阅失败')
  }
}

const handleReserve = async () => {
  try {
    await borrowApi.reserveBook(route.params.id)
    ElMessage.success('预约成功')
  } catch (error) {
    ElMessage.error(error.message || '预约失败')
  }
}

const handleSubmitComment = async () => {
  await commentFormRef.value.validate()
  try {
    await commentApi.addComment({
      bookId: route.params.id,
      rating: commentForm.value.rating,
      content: commentForm.value.content
    })
    ElMessage.success('评论成功')
    showCommentDialog.value = false
    commentForm.value = {
      rating: 5,
      content: ''
    }
    loadComments()
  } catch (error) {
    ElMessage.error('评论失败')
  }
}

const handleBack = () => {
  router.push('/books')
}

onMounted(async () => {
  await bookStore.fetchCategories()
  loadBookDetail()
})
</script>

<style scoped>
.book-detail {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
}
</style>