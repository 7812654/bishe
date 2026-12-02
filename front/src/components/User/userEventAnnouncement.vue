<template>
  <el-scrollbar height="700px">
    <div class="announcement-container">
      <div class="header">
        <h2>赛事公告</h2>
        <div class="search-bar">
          <el-input
              v-model="searchQuery"
              placeholder="搜索公告"
              @keyup.enter="searchAnnouncements"
              clearable
              class="search-input"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </div>

      <!-- 公告列表 -->
      <div class="announcements-list">
        <el-card v-for="announcement in announcements"
                 :key="announcement.id"
                 class="announcement-card"
                 shadow="hover">
          <div class="announcement-header">
            <h3 class="announcement-title">{{ announcement.title }}</h3>
            <span class="announcement-date">{{ formatDate(announcement.publishDate) }}</span>
          </div>
          <div class="announcement-content">
            {{ announcement.content }}
          </div>
        </el-card>

        <!-- 无数据时显示 -->
        <el-empty v-if="announcements.length === 0"
                  description="暂无公告" />
      </div>
    </div>
  </el-scrollbar>

</template>

<script setup>
import { Search } from "@element-plus/icons-vue";
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import dayjs from 'dayjs'

// 工具函数
const formatDate = (dateStr) => {
  return dayjs(dateStr).format('YYYY年MM月DD日 HH:mm')
}

// 响应式数据
const searchQuery = ref('')
const announcements = ref([])

// 获取公告列表
const fetchAnnouncements = async () => {
  try {
    const res = await axios.get('/api/user/GetAnnouncement')
    announcements.value = res.data.data
  } catch (error) {
    console.error('获取公告失败:', error)
    ElMessage.error('获取公告列表失败')
  }
}

// 搜索公告
const searchAnnouncements = async () => {
  try {
    const res = await axios.get('/api/user/SearchAnnouncement', {
      params: { name: searchQuery.value }
    })
    announcements.value = res.data.data
  } catch (error) {
    ElMessage.error('搜索失败')
  }
}

// 生命周期钩子
onMounted(() => {
  fetchAnnouncements()
})
</script>

<style scoped>
.announcement-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.header {
  margin-bottom: 30px;
}

.header h2 {
  color: #409EFF;
  font-size: 24px;
  margin-bottom: 20px;
  text-align: center;
  font-weight: 600;
}

.search-bar {
  max-width: 400px;
  margin: 0 auto;
}

.search-input :deep(.el-input__wrapper) {
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.announcements-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.announcement-card {
  transition: all 0.3s ease;
  border-radius: 8px;
}

.announcement-card:hover {
  transform: translateY(-2px);
}

.announcement-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.announcement-title {
  margin: 0;
  font-size: 18px;
  color: #303133;
  font-weight: 600;
}

.announcement-date {
  color: #909399;
  font-size: 14px;
}

.announcement-content {
  color: #606266;
  line-height: 1.8;
  font-size: 15px;
  white-space: pre-wrap;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .announcement-container {
    padding: 15px;
  }
  
  .announcement-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .announcement-title {
    font-size: 16px;
  }
  
  .announcement-content {
    font-size: 14px;
  }
}
</style> 