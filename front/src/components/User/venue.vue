<template>
  <div class="card" style="padding: 10px">
    <!-- 搜索区域 -->
    <div class="filter-container">
      <el-input v-model="searchQuery"
                style="width: 300px; margin-right: 10px" placeholder="请输入赛事场地名称查询" clearable
        @keyup.enter="searchVenues">
        <template #prefix>
          <el-icon>
            <Search />
          </el-icon>
        </template>
      </el-input>
      <el-button type="primary" :loading="searching" @click="searchVenues">
        <el-icon>
          <Search />
        </el-icon>
        查询
      </el-button>
    </div>

    <!-- 赛事场地信息展示 -->
    <div class="card" style="min-height: calc(100vh - 80px)">
      <el-table :data="venues" stripe>
        <el-table-column label="序号" type="index"></el-table-column>
        <el-table-column label="名称" prop="name"></el-table-column>
        <el-table-column label="图片">
          <template #default="{ row }">
            <div v-if="row.imageUrls" class="image-preview">
              <el-image v-for="(url, index) in row.imageUrls.split(',')" :key="index" :src="url"
                :preview-src-list="row.imageUrls.split(',')" style="width: 80px; height: 60px; margin-right: 5px"
                fit="cover" />
            </div>
          </template>
        </el-table-column>
        <el-table-column label="场地类型" prop="type"></el-table-column>
        <el-table-column label="位置">
          <template #default="{ row }">
            {{ row.provinceName }} {{ row.cityName }} {{ row.districtName }} {{ row.address }}
          </template>
        </el-table-column>
        <!-- <el-table-column label="价格" prop="price">
          <template #default="{ row }">
            {{ row.price }}元
          </template>
        </el-table-column> -->
        <el-table-column label="容纳人数" prop="peopleNum"></el-table-column>
        <el-table-column label="设施">
          <template #default="{ row }">
            <el-tag v-for="(facility, index) in row.facilities.split(',')" :key="index" size="small"
              style="margin-right: 5px">
              {{ facility }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- <el-table-column label="状态" prop="status"></el-table-column>
        <el-table-column label="比赛时间" prop="date">
          <template #default="{ row }">
            {{ formatDate(row.date) }}
          </template>
        </el-table-column> -->
      </el-table>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { Search } from "@element-plus/icons-vue";
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus';
import axios from 'axios';

// 搜索相关
const searchQuery = ref('');
const searching = ref(false);

// 场地数据
const venues = ref([]);

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleString();
};

// 获取场地数据
const fetchVenues = async () => {
  try {
    const response = await axios.get('/api/user/GetVenues');
    venues.value = response.data.data || [];
  } catch (error) {
    ElMessage.error('获取场地数据失败');
  }
};

// 搜索场地
const searchVenues = async () => {
  const query = searchQuery.value;
  searching.value = true;
  try {
    const response = await axios.get(`/api/user/SearchVenues?name=${query}`);
    venues.value = response.data.data || [];
  } catch (error) {
    ElMessage.error("搜索失败，请检查网络或输入内容");
  } finally {
    searching.value = false;
  }
};

onMounted(() => {
  fetchVenues();
});
</script>

<style scoped>
.filter-container {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.image-preview {
  display: flex;
  flex-wrap: wrap;
}
</style>