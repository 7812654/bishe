<template>
  <!-- 公告管理页面 -->
  <div class="card" style="padding: 10px">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
          v-model="searchQuery"
          placeholder="请输入公告标题查询"
          @keyup.enter="searchAnnouncements"
          clearable
          style="width: 300px;height: 30px"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="searchAnnouncements">查询</el-button>
      <!-- 操作按钮 -->
      <el-button type="primary" @click="openDialog" class="add-button">
        <el-icon><Plus /></el-icon>&nbsp;&nbsp;添加公告

      </el-button>
    </div>

    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '新增公告'">
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <el-input
              v-model="form.content"
              type="textarea"
              :rows="6"
              placeholder="请输入详细内容"
              show-word-limit
              maxlength="500"
          />
        </el-form-item>

        <el-form-item label="发布时间" prop="publishDate">
          <el-date-picker
              v-model="form.publishDate"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="选择发布时间"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>



    <!-- 公告列表 -->
    <el-table :data="announcements" stripe height="525px">
      <el-table-column prop="title" label="标题" width="200" />
      <el-table-column prop="content" label="内容">
        <template #default="{ row }">
          <div class="content-preview">{{ row.content }}</div>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.publishDate) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="editAnnouncement(row)">编辑</el-button>
          <el-button type="danger" size="small" @click="deleteAnnouncement(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script lang="ts" setup>
import {Plus,Edit, Search} from "@element-plus/icons-vue";
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElLoading, type FormInstance } from 'element-plus'
import axios from 'axios'
import dayjs from 'dayjs'

// 类型定义 --------------------------------------------------
interface Announcement {
  id?: number
  title: string
  content: string
  publishDate: string
}

// 工具函数 --------------------------------------------------
const formatDate = (dateStr: string) => {
  return dayjs(dateStr).format('YYYY-MM-DD HH:mm')
}

// 响应式数据 --------------------------------------------------
const dialogVisible = ref(false)
const isEdit = ref(false)
const searchQuery = ref('')
const formRef = ref<FormInstance>()
const announcements = ref<Announcement[]>([])

const form = reactive<Announcement>({
  title: '',
  content: '',
  publishDate: ''
})

// 验证规则 --------------------------------------------------
const rules = {
  title: [
    { required: true, message: '标题不能为空', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在2到50个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '内容不能为空', trigger: 'blur' },
    { min: 10, message: '内容至少需要10个字符', trigger: 'blur' }
  ],
  publishDate: [
    { required: true, message: '请选择发布时间', trigger: 'change' }
  ]
}

// 核心方法 --------------------------------------------------
const fetchAnnouncements = async () => {
  const loading = ElLoading.service({ lock: true })
  try {
    const res = await axios.get('/api/admin/GetAnnouncement')
    announcements.value = res.data.data
  } finally {
    loading.close()
  }
}

const openDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const editAnnouncement = (row: Announcement) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const submitForm = async () => {
  try {
    await formRef.value?.validate()

    const loading = ElLoading.service({ lock: true })
    try {
      const url = isEdit.value
          ? `/api/admin/UpdateAnnouncement/${form.id}`
          : '/api/admin/AddAnnouncement'

      const method = isEdit.value ? 'put' : 'post'

      await axios[method](url, form, {
        headers: {
          Authorization: `Bearer ${localStorage.getItem('token')}`
        }
      })

      ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
      dialogVisible.value = false
      fetchAnnouncements()
    } finally {
      loading.close()
    }
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const deleteAnnouncement = async (id: number) => {
  try {
    await axios.delete(`/api/admin/DeleteAnnouncement/${id}`)
    ElMessage.success('删除成功')
    fetchAnnouncements()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const searchAnnouncements = async () => {
  try {
    const res = await axios.get('/api/admin/SearchAnnouncement', {
      params: { name: searchQuery.value }
    })
    announcements.value = res.data.data
  } catch (error) {
    ElMessage.error('搜索失败')
  }
}

const resetForm = () => {
  form.id = undefined
  form.title = ''
  form.content = ''
  form.publishDate = ''
}

// 生命周期 --------------------------------------------------
onMounted(() => {
  fetchAnnouncements()
})
</script>

<style scoped>
.content-preview {
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.5;
}

.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.add-button {
  margin-bottom: 15px;
}
</style>