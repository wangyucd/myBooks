<template>
  <div class="book-form">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑图书' : '添加图书' }}</span>
          <el-button @click="handleBack">返回</el-button>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="form.isbn" placeholder="请输入ISBN" />
        </el-form-item>
        <el-form-item label="书名" prop="title">
          <el-input v-model="form.title" placeholder="请输入书名" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="form.author" placeholder="请输入作者" />
        </el-form-item>
        <el-form-item label="出版社" prop="publisher">
          <el-input v-model="form.publisher" placeholder="请输入出版社" />
        </el-form-item>
        <el-form-item label="出版日期" prop="publishDate">
          <el-date-picker
            v-model="form.publishDate"
            type="date"
            placeholder="请选择出版日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类">
            <el-option
              v-for="category in bookStore.categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="总数量" prop="totalQuantity">
          <el-input-number v-model="form.totalQuantity" :min="1" />
        </el-form-item>
        <el-form-item label="可借数量" prop="availableQuantity">
          <el-input-number v-model="form.availableQuantity" :min="0" :max="form.totalQuantity" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <el-upload
            class="avatar-uploader"
            action="#"
            :show-file-list="false"
            :on-change="handleCoverChange"
            :auto-upload="false"
          >
            <img v-if="form.coverImage" :src="form.coverImage" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入图书描述"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit">提交</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useBookStore } from '../stores/book'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const bookStore = useBookStore()

const formRef = ref(null)
const isEdit = computed(() => !!route.params.id)
const coverFile = ref(null)

const form = ref({
  isbn: '',
  title: '',
  author: '',
  publisher: '',
  publishDate: '',
  categoryId: null,
  price: 0,
  totalQuantity: 1,
  availableQuantity: 1,
  status: 1,
  coverImage: '',
  description: ''
})

const rules = {
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  totalQuantity: [{ required: true, message: '请输入总数量', trigger: 'blur' }]
}

const loadBookDetail = async () => {
  if (isEdit.value) {
    try {
      await bookStore.fetchBookDetail(route.params.id)
      Object.assign(form.value, bookStore.currentBook)
    } catch (error) {
      ElMessage.error('加载图书详情失败')
    }
  }
}

const handleCoverChange = (file) => {
  const isJPG = file.raw.type === 'image/jpeg' || file.raw.type === 'image/png'
  const isLt2M = file.raw.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('上传图片只能是 JPG/PNG 格式!')
    return
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
    return
  }

  coverFile.value = file.raw
  form.value.coverImage = URL.createObjectURL(file.raw)
}

const handleSubmit = async () => {
  await formRef.value.validate()

  try {
    let bookId
    if (isEdit.value) {
      await bookStore.updateBook(route.params.id, form.value)
      bookId = route.params.id
    } else {
      const response = await bookStore.addBook(form.value)
      bookId = response.data
    }

    if (coverFile.value) {
      await bookStore.uploadCover(bookId, coverFile.value)
      ElMessage.success('保存成功')
    } else {
      ElMessage.success('保存成功')
    }

    router.push('/books')
  } catch (error) {
    ElMessage.error(error.message || '保存失败')
  }
}

const handleReset = () => {
  formRef.value.resetFields()
  coverFile.value = null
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
.book-form {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
}

.avatar-uploader .avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
}

.avatar-uploader:hover .avatar-uploader-icon {
  border-color: #409eff;
}
</style>