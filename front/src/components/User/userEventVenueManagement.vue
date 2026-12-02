<template>
  <div class="card search-container" style="display: flex; justify-content: center; align-items: center; gap: 20px;">
    <el-input
        v-model="searchQuery"
        style="width: 350px;height: 35px"
        placeholder="请输入赛事场地名称查询"
        clearable
        @keyup.enter="searchVenues"
    >
      <template #prefix>
        <el-icon><Search/></el-icon>
      </template>
    </el-input>
    <el-button type="primary" :loading="searching" style="margin-left: 15px;" @click="searchVenues">
      <el-icon><Search /></el-icon>
      查询
    </el-button>
  </div>

  <!--赛事场地信息展示-->
  <div class="card" style="min-height: calc(100vh - 80px)">
    <el-table :data="venues" stripe>
      <el-table-column label="序号" type="index" ></el-table-column>
      <el-table-column label="ID" prop="id"></el-table-column>
      <el-table-column label="名称" prop="name"></el-table-column>
      <el-table-column label="图片">
        <template #default="{ row }">
          <el-image
            v-if="row.imageUrls && row.imageUrls.split(',')[0]"
            :src="'data:image/jpeg;base64,' + row.imageUrls.split(',')[0]"
            :preview-src-list="row.imageUrls.split(',').map(url => 'data:image/jpeg;base64,' + url)"
            :initial-index="0"
            fit="contain"
            style="width: 80px; height: 80px; border-radius: 4px; cursor: pointer;"
            :preview-teleported="true"
          />
          <span v-else>暂无图片</span>
        </template>
      </el-table-column>
      <el-table-column label="场地类型" prop="type"></el-table-column>
      <el-table-column label="容纳人数" prop="peopleNum"></el-table-column>
      <el-table-column label="详细地址" prop="address"></el-table-column>
      <el-table-column label="场地设施">
        <template #default="{ row }">
          <el-tag 
            v-for="facility in row.facilities.split(',')" 
            :key="facility"
            size="small"
            style="margin-right: 4px"
          >
            {{ facility }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script lang="ts" setup>
import {Edit, Search, Delete} from "@element-plus/icons-vue";
import { ref, onMounted } from 'vue'
import {ElButton, ElMessage, ElTable, ElTableColumn, ElPopconfirm, ElImage, ElTag} from 'element-plus';
import axios from 'axios';

const venues = ref([]);
const total = ref(0);

const fetchVenues = async () => {
  try {
    const response = await axios.get('/api/user/GetVenues');
    venues.value = response.data.data;
  } catch (error) {
    ElMessage.error("获取场地列表失败");
  }
};

onMounted(() => {
  fetchVenues();
});

const searchQuery = ref('');
const searching = ref(false);

const searchVenues = async () => {
  const query = searchQuery.value;
  searching.value = true;
  try {
    const response = await axios.get(`/api/user/SearchVenues?name=${query}`, {
      headers: {
        'Content-Type': 'application/json'
      }
    });
    venues.value = response.data.data;
    total.value = response.data.total || response.data.data.length;
  } catch (error) {
    ElMessage.error("搜索失败，请检查网络或输入内容");
  } finally {
    searching.value = false;
  }
};

</script>

<style scoped>
.table-operations {
  display: flex;
  gap: 8px;
}

.el-tag {
  margin: 2px;
}
.el-table .el-table__header .el-table__cell {
  font-size: 30px; /* 调整为你需要的字号，如 14px/18px 等 */
}
</style>