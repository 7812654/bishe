<template>
  <div class="solo-schedule">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span class="current-stage">当前阶段：{{ currentStage }}</span>
            <el-button @click="goBack">返回</el-button>
          </div>
          <!-- <div class="header-right">
            <el-button type="primary" @click="goToNextStage" v-if="showNextStageButton">下一阶段</el-button>
          </div> -->
        </div>
      </template>

      <div class="schedule-content">
        <!-- 参赛人员 -->
        <div class="participants-section">
          <div class="section-title">参赛人员</div>
          <div class="participants-list">
            <div v-for="(participant, index) in participantsList" :key="index" class="participant-item">
              <el-avatar :size="32" :src="getAvatarUrl(participant)" />
              <span>{{ participant }}</span>
            </div>
          </div>
        </div>

        <!-- 赛程信息 -->
        <div class="schedule-info">
          <div class="schedule-date-section">
            <div class="section-title">比赛日期</div>
            <div class="date-picker-wrapper">
              <el-date-picker
                v-model="scheduleData.groupStartDate"
                type="date"
                placeholder="选择日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </div>
          </div>


          <!-- 操作按钮 -->
          <div class="action-buttons">
            <el-button type="primary" @click="generateGroupSchedule">赛程编排</el-button>
            <el-button type="success" @click="saveGroupSchedule">保存</el-button>
          </div>

          <div class="schedule-table">
            <el-table :data="scheduleData.groupScheduleList" style="width: 100%">
              <el-table-column min-width="400">
                <template #default="{ row }">
                  <div class="schedule-item">
                    <div class="info-column">
                      <div class="info-row">
                        <span class="label">比赛场地：</span>
                        <span class="value">{{ row.venueName }}</span>
                      </div>
                      <div class="info-row time-row">
                        <span class="label">比赛时间：</span>
                        <span class="value">{{ formatDate(row.matchTime) }}</span>
                      </div>
                    </div>
                    <div class="match-column">
                      <div class="match-teams">
                        <div class="team-row">
                          <span class="team">{{ row.teamAId }}</span>
                          <template v-if="!row.teamAScore">
                            <el-radio-group v-model="row.teamAScore" size="small" @change="handleResultChange(row)" class="result-radio">
                              <el-radio :label="'胜'">胜</el-radio>
                              <el-radio :label="'负'">负</el-radio>
                            </el-radio-group>
                          </template>
                          <template v-else>
                            <span class="result-tag" :class="row.teamAScore === '胜' ? 'win' : 'lose'">
                              {{ row.teamAScore }}
                            </span>
                          </template>
                        </div>
                        <div class="vs-row">
                          <span class="label match-label">对阵：</span>
                          <span class="vs">vs</span>
                        </div>
                        <div class="team-row">
                          <span class="team">{{ row.teamBId }}</span>
                          <span class="result-tag" :class="getOpponentResult(row) === '胜' ? 'win' : 'lose'" v-if="row.teamAScore">
                            {{ getOpponentResult(row) }}
                          </span>
                        </div>
                      </div>
                    </div>
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>

      <!-- 底部按钮 -->
      <div class="bottom-buttons" style="display: flex; justify-content: center; align-items: center; gap: 20px;" v-if="showBottomButtons">
        <el-radio-group v-model="scheduleType" class="schedule-type-radio">
          <el-radio label="winner">胜方编排</el-radio>
          <el-radio label="loser">败方编排</el-radio>
        </el-radio-group>
        <el-button type="primary" @click="goToNextStage" v-if="showNextStageButton">下一阶段</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const currentParticipants = ref('')
const currentMatchId = ref('')
const currentStage = ref('小组赛')
const scheduleType = ref('winner') // 默认胜方编排
const scheduleData = ref({
  groupStartDate: '',
  groupScheduleList: [],
  groupResults: '',
  semiStartDate: '',
  semiScheduleList: [],
  semiResults: '',
  finalStartDate: '',
  finalScheduleList: [],
  finalResults: ''
})

// 添加一个变量来记录每个阶段的参赛人员
const stageParticipants = ref({
  '小组赛': '',
  '小组赛-败方': '',
  '小组赛-败方-胜方': '',
  '小组赛-败方-败方': '',
  '半决赛': '',
  '半决赛-败方': '',
  '决赛': ''
})

// 计算是否显示下一阶段按钮
const showNextStageButton = computed(() => {
  return currentStage.value !== '决赛'
})

// 计算是否显示底部按钮区域
const showBottomButtons = computed(() => {
  return participantsList.value.length > 2
})

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 获取上一阶段
const getPreviousStage = (currentStage) => {
  switch (currentStage) {
    case '小组赛':
      return null // 返回列表页
    case '小组赛-败方':
      return '小组赛'
    case '小组赛-败方-胜方':
    case '小组赛-败方-败方':
      return '小组赛-败方'
    case '半决赛':
      return '小组赛' // 半决赛直接返回小组赛
    case '半决赛-败方':
      return '半决赛'
    case '决赛':
      return '半决赛'
    default:
      return null
  }
}

// 添加一个变量来记录进入半决赛前的阶段
const previousStageBeforeSemi = ref('')

// 返回上一页
const goBack = async () => {
  const previousStage = getPreviousStage(currentStage.value)
  
  if (!previousStage) {
    // 如果没有上一阶段，返回列表页
    router.push('/CompetitionScheduling')
    return
  }

  // 更新当前阶段
  currentStage.value = previousStage
  
  // 恢复上一阶段的参赛人员
  currentParticipants.value = stageParticipants.value[currentStage.value]
  
  // 清空当前赛程数据
  scheduleData.value.groupScheduleList = []
  scheduleData.value.groupStartDate = ''

  // 获取上一阶段的赛程数据
  await fetchSavedSchedules()
}

// 获取已保存的赛程
const fetchSavedSchedules = async () => {
  try {
    // 根据当前阶段获取赛程
    const response = await axios.get('/api/admin/schedule/generate/list', {
      params: {
        competitionId: currentMatchId.value,
        stage: currentStage.value
      }
    })
    if (response.data.data) {
      scheduleData.value.groupScheduleList = response.data.data
    } else {
      scheduleData.data.groupScheduleList = []
    }
  } catch (error) {
    ElMessage.error('获取已保存赛程失败')
  }
}

// 获取下一阶段的参赛人员
const getNextStageParticipants = (scheduleList) => {
  if (!scheduleList || !scheduleList.length) return []
  
  const participants = new Set()
  scheduleList.forEach(match => {
    if (scheduleType.value === 'winner') {
      // 胜方编排：选择获胜的队伍
      if (match.teamAScore === '胜') {
        participants.add(match.teamAId)
      } else if (match.teamBScore === '胜') {
        participants.add(match.teamBId)
      }
    } else {
      // 败方编排：选择失败的队伍
      if (match.teamAScore === '负') {
        participants.add(match.teamAId)
      } else if (match.teamBScore === '负') {
        participants.add(match.teamBId)
      }
    }
  })
  return Array.from(participants)
}

// 进入下一阶段
const goToNextStage = async () => {
  // 保存当前阶段的参赛人员
  stageParticipants.value[currentStage.value] = currentParticipants.value

  // 获取当前阶段的参赛人员
  const nextParticipants = getNextStageParticipants(scheduleData.value.groupScheduleList)
  
  // 清空当前赛程数据
  scheduleData.value.groupScheduleList = []
  scheduleData.value.groupStartDate = ''

  // 记录进入半决赛前的阶段
  if (currentStage.value === '小组赛-败方-胜方' || currentStage.value === '小组赛-败方-败方') {
    previousStageBeforeSemi.value = currentStage.value
  }

  switch (currentStage.value) {
    case '小组赛':
      if (scheduleType.value === 'winner') {
        currentStage.value = '半决赛'
      } else {
        currentStage.value = '小组赛-败方'
      }
      break
    case '小组赛-败方':
      if (scheduleType.value === 'winner') {
        currentStage.value = '小组赛-败方-胜方'
      } else {
        currentStage.value = '小组赛-败方-败方'
      }
      break
    case '小组赛-败方-胜方':
    case '小组赛-败方-败方':
      currentStage.value = '半决赛'
      break
    case '半决赛':
      if (scheduleType.value === 'winner') {
        currentStage.value = '决赛'
      } else {
        currentStage.value = '半决赛-败方'
      }
      break
    case '半决赛-败方':
      currentStage.value = '决赛'
      break
    case '决赛':
      router.push('/admin/CompetitionScheduling')
      break
  }

  // 更新参赛人员
  currentParticipants.value = nextParticipants.join(',')

  // 获取新阶段的赛程数据
  await fetchSavedSchedules()
}

// 生成赛程的函数
const generateGroupSchedule = async () => {
  try {
    if (!scheduleData.value.groupStartDate) {
      ElMessage.warning('请选择比赛开始日期')
      return
    }
    if (!currentParticipants.value) {
      ElMessage.warning('没有参赛人员')
      return
    }
    const response = await axios.post('/api/admin/schedule/generate/groupSolo', {
      id: currentMatchId.value,
      registeredParticipants: currentParticipants.value,
      startDate: scheduleData.value.groupStartDate,
      scheduleType: scheduleType.value
    })
    scheduleData.value.groupScheduleList = response.data.data || []
    ElMessage.success('赛程生成成功')
  } catch (error) {
    ElMessage.error('生成赛程失败')
  }
}

const generateSemiSchedule = async () => {
  try {
    if (!scheduleData.value.semiStartDate) {
      ElMessage.warning('请选择半决赛开始日期')
      return
    }
    if (!scheduleData.value.groupResults) {
      ElMessage.warning('请先填写半决赛参赛方')
      return
    }
    const response = await axios.post('/api/admin/schedule/generate/semiSolo', {
      id: currentMatchId.value,
      registeredParticipants: scheduleData.value.groupResults,
      startDate: scheduleData.value.semiStartDate
    })
    scheduleData.value.semiScheduleList = response.data.data || []
    ElMessage.success('半决赛赛程生成成功')
  } catch (error) {
    ElMessage.error('生成赛程失败')
  }
}

const generateFinalSchedule = async () => {
  try {
    if (!scheduleData.value.finalStartDate) {
      ElMessage.warning('请选择决赛开始日期')
      return
    }
    if (!scheduleData.value.semiResults) {
      ElMessage.warning('请先填写决赛参赛方')
      return
    }
    const response = await axios.post('/api/admin/schedule/generate/finalSolo', {
      id: currentMatchId.value,
      registeredParticipants: scheduleData.value.semiResults,
      startDate: scheduleData.value.finalStartDate
    })
    scheduleData.value.finalScheduleList = response.data.data || []
    ElMessage.success('决赛赛程生成成功')
  } catch (error) {
    ElMessage.error('生成赛程失败')
  }
}

// 保存赛程
const saveGroupSchedule = async () => {
  try {
    if (!scheduleData.value.groupScheduleList.length) {
      ElMessage.warning('请先生成赛程')
      return
    }

    // 在保存前设置所有比赛的 teamBScore，只有当 teamAScore 有值时才设置
    const scheduleList = scheduleData.value.groupScheduleList.map(match => ({
      ...match,
      teamBScore: match.teamAScore ? (match.teamAScore === '胜' ? '负' : '胜') : undefined,
      stage: currentStage.value // 添加当前阶段
    }))

    await axios.post('/api/admin/schedule/generate/add', scheduleList)
    ElMessage.success('赛程保存成功')
    
    // 重新获取当前阶段的赛程数据
    await fetchSavedSchedules()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const saveSemiSchedule = async () => {
  try {
    if (!scheduleData.value.semiScheduleList.length) {
      ElMessage.warning('请先生成半决赛赛程')
      return
    }
    if (!scheduleData.value.groupResults) {
      ElMessage.warning('请先填写半决赛参赛方')
      return
    }
    await axios.post('/api/admin/schedule/generate/add', scheduleData.value.semiScheduleList)
    ElMessage.success('半决赛赛程保存成功')
    currentStage.value = '决赛'
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const saveFinalSchedule = async () => {
  try {
    if (!scheduleData.value.finalScheduleList.length) {
      ElMessage.warning('请先生成决赛赛程')
      return
    }
    if (!scheduleData.value.semiResults) {
      ElMessage.warning('请先填写半决赛参赛方')
      return
    }
    await axios.post('/api/admin/schedule/generate/add', scheduleData.value.finalScheduleList)
    ElMessage.success('决赛赛程保存成功')
    router.push('/admin/CompetitionScheduling')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// 处理败方编排
const handleLoserSchedule = async () => {
  try {
    if (!scheduleData.value.groupStartDate) {
      ElMessage.warning('请选择比赛开始日期')
      return
    }
    await generateGroupSchedule()
    ElMessage.success('败方编排生成成功')
  } catch (error) {
    ElMessage.error('败方编排生成失败')
  }
}

// 处理胜方编排
const handleWinnerSchedule = async () => {
  try {
    if (!scheduleData.value.groupStartDate) {
      ElMessage.warning('请选择比赛开始日期')
      return
    }
    await generateGroupSchedule()
    ElMessage.success('胜方编排生成成功')
  } catch (error) {
    ElMessage.error('胜方编排生成失败')
  }
}

// 处理参赛人员列表
const participantsList = computed(() => {
  if (!currentParticipants.value) return []
  // 处理逗号分隔的字符串，去除空格
  return currentParticipants.value.split(',')
    .map(p => p.trim())
    .filter(p => p) // 过滤空值
})

// 获取头像URL
const getAvatarUrl = (name) => {
  // 使用默认头像，确保每个参赛人员都有头像显示
  return `https://api.dicebear.com/7.x/avataaars/svg?seed=${encodeURIComponent(name)}&backgroundColor=b6e3f4&radius=50`
}

// 获取对手结果
const getOpponentResult = (row) => {
  return row.teamAScore === '胜' ? '负' : '胜'
}

// 处理结果变更
const handleResultChange = (row) => {
  // 这里可以添加保存到后端的逻辑
  ElMessage.success('比赛结果已提交')
}

onMounted(() => {
  // 从路由参数中获取数据
  currentMatchId.value = route.params.id
  // 优先使用 query 参数，如果没有则使用 params
  currentParticipants.value = route.query.participants || route.params.participants || ''
  // 保存小组赛的参赛人员
  stageParticipants.value['小组赛'] = currentParticipants.value
  currentStage.value = '小组赛'
  
  // 获取已保存的赛程
  fetchSavedSchedules()
})
</script>

<style scoped>
.solo-schedule {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.current-stage {
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
}

.schedule-content {
  margin: 10px 0;
}

.schedule-form {
  max-width: 800px;
  margin: 0 auto;
}

.schedule-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: 800px;
  margin: 10px auto;
}

.schedule-date-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 12px;
  width: 100%;
}

.date-picker-wrapper {
  background-color: #f5f7fa;
  padding: 12px;
  border-radius: 8px;
  width: 100%;
  display: flex;
  justify-content: center;
}

.date-picker-wrapper :deep(.el-date-editor) {
  width: 200px;
}

.schedule-table {
  width: 100%;
  margin-top: 12px;
}

.bottom-buttons {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 30px;
  padding: 20px 40px;
  border-top: 1px solid #EBEEF5;
}

.participants-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin: 10px 0;
}

.section-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
}

.participants-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 8px;
  justify-content: center;
  max-width: 800px;
  width: 100%;
}

.participant-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.participant-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.participant-item span {
  font-size: 14px;
  color: #303133;
}

.schedule-item {
  display: flex;
  align-items: flex-start;
  gap: 30px;
  padding: 8px 0;
}

.info-column {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 200px;
}

.match-column {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-left: 20px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 6px;
}

.match-teams {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
}

.team-row {
  padding-left: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.vs-row {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 2px 0;
  margin-left: -30px;
}

.match-label {
  margin-right: 4px;
}

.schedule-item .label {
  color: #606266;
  font-size: 14px;
  white-space: nowrap;
}

.schedule-item .value {
  color: #303133;
  font-size: 14px;
}

.schedule-item .team {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
}

.schedule-item .vs {
  color: #909399;
  font-size: 12px;
  font-weight: 500;
}

.time-row {
  margin-top: 12px;
}

.score {
  color: #409EFF;
  font-weight: bold;
  font-size: 16px;
}

.result-row {
  margin-top: 8px;
  padding-left: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.result-label {
  color: #606266;
  font-size: 14px;
}

.result-value {
  color: #67C23A;
  font-weight: 500;
  font-size: 14px;
}

.result-tag {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 500;
  margin-left: 30px;
}

.result-tag.win {
  background-color: #67C23A;
  color: #fff;
}

.result-tag.lose {
  background-color: #F56C6C;
  color: #fff;
}

.result-radio {
  margin-left: 30px;
}

.result-radio :deep(.el-radio) {
  margin-right: 15px;
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.3s;
}

.result-radio :deep(.el-radio.is-checked) {
  background-color: #ecf5ff;
}

.result-radio :deep(.el-radio__label) {
  color: inherit;
}

.result-radio :deep(.el-radio.is-checked .el-radio__label) {
  color: inherit;
}

.result-radio :deep(.el-radio[data-value="负"].is-checked) {
  background-color: #FEF0F0;
  border-color: #F56C6C;
}

.result-radio :deep(.el-radio[data-value="负"].is-checked .el-radio__label) {
  color: #F56C6C;
}

.action-buttons {
  display: flex;
  justify-content: flex-start;
  gap: 16px;
  margin: 12px 0;
  padding-left: 20px;
}

.action-buttons.spaced {
  justify-content: space-between;
  gap: 0;
  padding: 0 40px;
}

.schedule-type-section {
  margin: 20px 0;
  padding-left: 20px;
}

.schedule-type-radio {
  display: flex;
  gap: 20px;
}
</style> 