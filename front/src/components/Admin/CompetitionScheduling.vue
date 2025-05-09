<template>
  <div class="scheduling-container">
    <!-- 赛事基本信息表单 -->
    <el-card class="info-card">
      <template #header>
        <div class="card-header">赛事基本信息</div>
      </template>

      <el-form ref="infoForm" :model="formData" label-width="120px" size="small">
        <!-- 赛事名称 -->
        <el-form-item label="赛事名称" required>
          <el-input v-model="formData.competitionName" placeholder="请输入赛事名称" />
        </el-form-item>

        <!-- 时间段选择 -->
        <el-form-item label="赛事时间" required>
          <el-date-picker
              v-model="formData.timeRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              :picker-options="dateOptions"
              style="width: 100%"
          />
        </el-form-item>

        <!-- 参赛队伍选择 -->
        <el-form-item label="参赛队伍" required>
          <el-select
              v-model="formData.selectedTeams"
              multiple
              placeholder="请选择参赛队伍（至少2支，偶数）"
              style="width: 100%"
          >
            <el-option
                v-for="team in teamList"
                :key="team.id"
                :label="team.team_name"
            :value="team.id"
            />
          </el-select>
        </el-form-item>

        <!-- 可用场地选择 -->
        <el-form-item label="可用场地" required>
          <el-select
              v-model="formData.selectedVenues"
              multiple
              placeholder="请选择比赛场地（至少1个）"
              style="width: 100%"
          >
            <el-option
                v-for="venue in venueList"
                :key="venue.id"
                :label="venue.name"
                :value="venue.id"
            />
          </el-select>
        </el-form-item>

        <!-- 操作按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleIntelligentSchedule">智能编排</el-button>
          <el-button type="success" :disabled="!scheduleList.length" @click="handleSaveSchedule">保存赛程</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 赛程展示与编辑表格 -->
    <el-card class="schedule-card" v-if="scheduleList.length">
      <template #header>
        <div class="card-header">智能编排结果（可手动调整）</div>
      </template>

      <el-table
          :data="scheduleList"
          border
          stripe
          style="width: 100%"
          :row-class-name="getRowClass"
      >
        <el-table-column prop="stage" label="比赛阶段" width="120" />
        <el-table-column label="对阵双方" width="240">
          <template #default="{ row }">
            <span class="team-name">{{ getTeamName(row.teamAId) }} vs {{ getTeamName(row.teamBId) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="比赛场地" width="180">
          <template #default="{ row }">
            <el-select
                v-model="row.venueId"
                v-if="row.editable"
                placeholder="选择场地"
                style="width: 100%"
            >
              <el-option
                  v-for="venue in venueList"
                  :key="venue.id"
                  :label="venue.name"
                  :value="venue.id"
              />
            </el-select>
            <span v-else>{{ getVenueName(row.venueId) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="比赛时间" width="220">
          <template #default="{ row }">
            <el-date-picker
                v-model="row.matchTime"
                v-if="row.editable"
                type="datetime"
                placeholder="选择时间"
                style="width: 100%"
            />
            <span v-else>{{ row.matchTime | formatTime }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button
                type="text"
                size="small"
                v-if="!row.editable"
                @click="row.editable = true"
            >
              编辑
            </el-button>
            <el-button
                type="text"
                size="small"
                v-else
                @click="saveRow(row)"
            >
              保存
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import axios from 'axios';

// 初始化表单数据
const formData = reactive({
  competitionName: '',
  timeRange: [], // [startTime, endTime]
  selectedTeams: [], // 选中的队伍ID数组
  selectedVenues: [] // 选中的场地ID数组
});

// 响应式数据
const teamList = ref([]); // 参赛队伍列表（从后端获取）
const venueList = ref([]); // 可用场地列表（从后端获取）
const scheduleList = ref([]); // 编排后的赛程列表

// 日期选择限制（只能选未来日期）
const dateOptions = {
  disabledDate(time) {
    return time.getTime() < Date.now() - 8.64e7; // 禁止选择今天之前的日期
  }
};

// 生命周期：加载队伍和场地数据
onMounted(async () => {
  try {
    // 获取队伍列表（后端接口：/api/team/list）
    const teamRes = await axios.get('/api/team/list');
    if (teamRes.data.code !== 200) throw new Error(teamRes.data.msg);
    teamList.value = teamRes.data.data; // 从Result对象中提取data字段

    // 获取场地列表（后端接口：/api/admin/GetVenues）
    const venueRes = await axios.get('/api/admin/GetVenues');
    if (venueRes.data.status !== 200) throw new Error(venueRes.data.message);
    venueList.value = venueRes.data.data; // 从RestBean对象中提取data字段
  } catch (err) {
    ElMessage.error('初始化数据失败：' + err.message || '网络错误');
  }
});

// 智能编排核心逻辑（调用后端贪心算法接口）
const handleIntelligentSchedule = async () => {
  // 表单验证
  if (!validateForm()) return;

  try {
    // 调用后端智能编排接口（假设接口：/api/schedule/generate）
    const res = await axios.post('/api/schedule/generate', {
      competitionName: formData.competitionName,
      startTime: formData.timeRange[0],
      endTime: formData.timeRange[1],
      teamIds: formData.selectedTeams,
      venueIds: formData.selectedVenues
    });

    if (res.data.code !== 200) throw new Error(res.data.msg);
    scheduleList.value = res.data.data.map(item => ({
      ...item,
      editable: false // 初始不可编辑
    }));

    ElMessage.success('智能编排完成！可手动调整后保存');
  } catch (err) {
    ElMessage.error('智能编排失败：' + err.message || '未知错误');
  }
};

// 保存所有赛程到数据库
const handleSaveSchedule = async () => {
  try {
    const saveData = scheduleList.value.map(item => ({
      competitionId: item.competitionId,
      stage: item.stage,
      teamAId: item.teamAId,
      teamBId: item.teamBId,
      venueId: item.venueId,
      matchTime: item.matchTime,
      status: 0
    }));

    const res = await axios.post('/api/schedule/save', saveData);
    if (res.data.code !== 200) throw new Error(res.data.msg);
    ElMessage.success('赛程保存成功！');
  } catch (err) {
    ElMessage.error('保存失败：' + err.message || '网络错误');
  }
};

// 表单验证函数
const validateForm = () => {
  if (!formData.competitionName) {
    ElMessage.warning('请输入赛事名称');
    return false;
  }
  if (formData.timeRange.length !== 2) {
    ElMessage.warning('请选择完整的赛事时间段');
    return false;
  }
  if (formData.selectedTeams.length < 2 || formData.selectedTeams.length % 2 !== 0) {
    ElMessage.warning('参赛队伍需为偶数（至少2支）');
    return false;
  }
  if (formData.selectedVenues.length === 0) {
    ElMessage.warning('请至少选择1个比赛场地');
    return false;
  }
  return true;
};

// 工具函数：获取队伍名称
const getTeamName = (teamId) => {
  return teamList.value.find(t => t.id === teamId)?.team_name || '未知队伍'; // 修正：使用team_name字段
};

// 工具函数：获取场地名称
const getVenueName = (venueId) => {
  return venueList.value.find(v => v.id === venueId)?.name || '未知场地';
};

// 行样式（区分比赛阶段）
const getRowClass = ({ row }) => {
  return row.stage === '总决赛' ? 'final-row' : row.stage === '半决赛' ? 'semi-row' : '';
};

// 时间格式化过滤器（需要注册全局过滤器或使用计算属性，此处简化）
const formatTime = (time) => {
  return new Date(time).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};
</script>

<style scoped>
/* 样式保持不变 */
</style>