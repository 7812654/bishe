<template>
    <div class="card" style="padding: 10px">
      <!-- 搜索区域 -->
      <div class="filter-container">
        <el-input
            v-model="searchQuery"
          style="width: 300px; margin-right: 10px"
          placeholder="请输入赛事名称查询"
        >
          <template #prefix>
            <el-icon><search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="searchMatches">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
    </div>

      <!-- 数据表格 -->
      <el-table 
        :data="matches" 
        stripe 
        v-loading="loading" 
        style="width: 100%"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="赛事名称" prop="matchName" min-width="180">
          <template #default="{ row }">
            <el-tag type="info">{{ row.matchName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="赛事类型" prop="matchType" width="120">
          <template #default="{ row }">
            <el-tag :type="getMatchTypeStyle(row.matchType)">
              {{ row.matchType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="主办方" prop="organizer" width="150" />
        <el-table-column label="比赛地点" prop="location" width="150" />
        <el-table-column label="报名截止" prop="registrationDeadline" width="250">
          <template #default="{ row }">
            {{ formatDate(row.registrationDeadline) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.registrationDeadline)">
              {{ getStatus(row.registrationDeadline) }}
          </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" >
          <template #default="{ row }">
            <el-button size="small" @click="viewMatch(row)">查看</el-button>
            <el-button 
              size="small" 
              type="info" 
              @click="viewResults(row)"
            >查看结果</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 查看详情对话框 -->
    <el-dialog
        title="赛事详情" 
        v-model="detailVisible" 
        width="600px" 
        :close-on-click-modal="false"
    >
        <el-descriptions :column="1" border>
          <el-descriptions-item label="赛事名称">{{ currentMatch.matchName }}</el-descriptions-item>
          <el-descriptions-item label="赛事类型">
            <el-tag :type="getMatchTypeStyle(currentMatch.matchType)">
              {{ currentMatch.matchType }}
              </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="主办方">{{ currentMatch.organizer }}</el-descriptions-item>
          <el-descriptions-item label="比赛地点">{{ currentMatch.location }}</el-descriptions-item>
          <el-descriptions-item label="报名截止">{{ formatDate(currentMatch.registrationDeadline) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentMatch.registrationDeadline)">
              {{ getStatus(currentMatch.registrationDeadline) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="报名要求">
            <div style="white-space: pre-line;">{{ currentMatch.participationRequirements }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="比赛规则">
            <div style="white-space: pre-line;">{{ currentMatch.competitionRules }}</div>
          </el-descriptions-item>
        </el-descriptions>
  
        <template #footer>
          <el-button type="primary" @click="detailVisible = false">关闭</el-button>
          <el-button 
            type="success" 
            @click="registerMatch(currentMatch)"
            :disabled="!isRegistrationOpen(currentMatch.registrationDeadline) || isAlreadyRegistered(currentMatch)"
          >
            {{ isAlreadyRegistered(currentMatch) ? '已报名' : '立即报名' }}
          </el-button>
        </template>
    </el-dialog>

    <!-- 赛事结果对话框 -->
    <el-dialog
      title="赛事结果"
      v-model="resultsDialogVisible"
      width="700px"
    >
      <div class="results-list">
        <p v-if="!matchResults.length" class="no-data">暂无赛事结果</p>
        <div v-else>
          <!-- 排名区域 -->
          <div v-if="hasFinalMatch" class="ranking-section">
            <h3 class="ranking-title">最终排名</h3>
            <el-table :data="rankings" stripe style="width: 100%">
              <el-table-column label="排名" width="80" align="center">
                <template #default="{ $index }">
                  <el-tag :type="getRankingTagType($index + 1)" effect="dark">
                    第{{ $index + 1 }}名
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="选手" prop="player" />
            </el-table>
          </div>

          <!-- 比赛结果时间轴 -->
          <div class="results-content">
            <el-timeline>
              <el-timeline-item
                v-for="(result, index) in matchResults"
                :key="index"
                :timestamp="formatDate(result.matchTime).split(' ')[0]"
                placement="top"
                :type="getResultType(result.stage)"
              >
                <el-card class="result-card">
                  <div class="result-header">
                    <el-tag :type="getStageType(result.stage)" size="small">
                      {{ result.stage }}
                    </el-tag>
                    <span class="venue-name">比赛场地：{{ result.venueName }}</span>
                  </div>
                  <div class="result-body">
                    <div class="match-info">
                      <div class="team-info">
                        <span class="team-name">{{ result.teamAId }}</span>
                        <el-tag :type="getScoreType(result.teamAScore)" class="score-tag" size="small">
                          {{ result.teamAScore }}
                        </el-tag>
                      </div>
                      <div class="vs">VS</div>
                      <div class="team-info">
                        <el-tag :type="getScoreType(result.teamBScore)" class="score-tag" size="small">
                          {{ result.teamBScore }}
                        </el-tag>
                        <span class="team-name">{{ result.teamBId }}</span>
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { formatDate } from '@/utils/date'
import { Search } from '@element-plus/icons-vue';


// 响应式数据
const loading = ref(false)
const matches = ref([])
const searchQuery = ref('')
const detailVisible = ref(false)
const currentMatch = ref({
  id: null,
  matchName: '',
  matchType: '',
  organizer: '',
  registrationDeadline: '',
  location: '',
  participationRequirements: '',
  competitionRules: '',
  groupResult: '',
  halfResult: '',
  finalResult: ''
})
const resultsDialogVisible = ref(false)
const matchResults = ref([])

// 获取数据
const fetchData = async () => {
  try {
    loading.value = true
    const response = await axios.get('/api/user/SearchSolo', {
      params: {
        name: searchQuery.value
      }
    })
    matches.value = response.data.data || []
  } catch (error) {
    ElMessage.error('数据加载失败')
  } finally {
    loading.value = false
  }
}

// 搜索赛事
const searchMatches = () => {
  fetchData()
}

// 重置搜索
const resetSearch = () => {
  searchQuery.value = ''
  fetchData()
}

// 获取状态
const getStatus = (deadline) => {
  const now = new Date()
  const end = new Date(deadline)
  return end > now ? '报名中' : '已截止'
}

const getStatusType = (deadline) => {
  const now = new Date()
  const end = new Date(deadline)
  return end > now ? 'success' : 'info'
}

// 赛事类型样式
const getMatchTypeStyle = (type) => {
  const typeMap = {
    '对抗赛': '',
    '表演赛': 'warning',
    '扣篮赛': 'success'
  }
  return typeMap[type] || 'info'
}

// 检查报名是否开放
const isRegistrationOpen = (deadline) => {
  const now = new Date()
  const end = new Date(deadline)
  return end > now
}

// 查看赛事详情
const viewMatch = (row) => {
  currentMatch.value = { ...row }
  detailVisible.value = true
}

// 查看赛事结果
const viewResults = async (row) => {
  try {
    const response = await axios.get('/api/user/schedule/generate/list', {
      params: {
        competitionId: row.id
      }
    })
    matchResults.value = response.data.data || []
    resultsDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取赛事结果失败')
  }
}

// 报名赛事
const registerMatch = async (match) => {
  try {
    if (!isRegistrationOpen(match.registrationDeadline)) {
      ElMessage.warning('该赛事报名已截止')
      return
    }

    if (isAlreadyRegistered(match)) {
      ElMessage.info('您已经报名过该赛事')
      return
    }

    await ElMessageBox.confirm(`确定要报名【${match.matchName}】吗？`, '报名确认', {
      confirmButtonText: '确认报名',
      cancelButtonText: '取消',
      type: 'warning'
    })

    // 这里调用报名API
    const response = await axios.put('/api/user/registerSolo', match)

    if (response.data.status === 200) {
      ElMessage.success('报名成功')
      // 可以刷新数据或做其他处理
      fetchData()
    } else {
      throw new Error(response.data.message || '报名失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '报名过程中出现错误')
    }
  }
}

// 在 script setup 部分添加
const isAlreadyRegistered = (match) => {
  if (!match.registeredParticipants) return false;
  // 假设当前用户ID存储在 localStorage 或 Vuex 中
  const currentUserId = localStorage.getItem('username');
  return match.registeredParticipants.includes(currentUserId);
}

// 获取比赛阶段标签类型
const getStageType = (stage) => {
  const typeMap = {
    '小组赛': 'info',
    '四分之一决赛': 'warning',
    '半决赛': 'success',
    '决赛': 'danger'
  }
  return typeMap[stage] || 'info'
}

// 获取时间线节点类型
const getResultType = (stage) => {
  const typeMap = {
    '小组赛': 'primary',
    '四分之一决赛': 'warning',
    '半决赛': 'success',
    '决赛': 'danger'
  }
  return typeMap[stage] || 'info'
}

// 获取比分标签类型
const getScoreType = (score) => {
  return score === '胜' ? 'success' : 'danger'
}

// 计算是否有决赛
const hasFinalMatch = computed(() => {
  return matchResults.value.some(result => result.stage === '决赛')
})

// 计算排名
const rankings = computed(() => {
  const results = [...matchResults.value]
  const rankingList = []

  // 找到决赛结果
  const finalMatch = results.find(result => result.stage === '决赛')
  if (finalMatch) {
    // 决赛胜者为第一名
    if (finalMatch.teamAScore === '胜') {
      rankingList.push({ player: finalMatch.teamAId })
      rankingList.push({ player: finalMatch.teamBId })
    } else {
      rankingList.push({ player: finalMatch.teamBId })
      rankingList.push({ player: finalMatch.teamAId })
    }

    // 找到半决赛结果
    const semiWinnerMatch = results.find(result => result.stage === '半决赛-胜方')
    const semiLoserMatch = results.find(result => result.stage === '半决赛-败方')

    // 处理半决赛胜方比赛
    if (semiWinnerMatch) {
      const winner = semiWinnerMatch.teamAScore === '胜' ? semiWinnerMatch.teamAId : semiWinnerMatch.teamBId
      const loser = semiWinnerMatch.teamAScore === '胜' ? semiWinnerMatch.teamBId : semiWinnerMatch.teamAId
      
      // 如果胜者不在排名中，则为第三名
      if (!rankingList.some(r => r.player === winner)) {
        rankingList.push({ player: winner })
      }
      // 如果败者不在排名中，则为第四名
      if (!rankingList.some(r => r.player === loser)) {
        rankingList.push({ player: loser })
      }
    }

    // 处理半决赛败方比赛
    if (semiLoserMatch) {
      const winner = semiLoserMatch.teamAScore === '胜' ? semiLoserMatch.teamAId : semiLoserMatch.teamBId
      const loser = semiLoserMatch.teamAScore === '胜' ? semiLoserMatch.teamBId : semiLoserMatch.teamAId
      
      // 败方比赛的胜者为第三名
      if (!rankingList.some(r => r.player === winner)) {
        rankingList.push({ player: winner })
      }
      // 败方比赛的败者为第四名
      if (!rankingList.some(r => r.player === loser)) {
        rankingList.push({ player: loser })
      }
    }

    // 处理小组赛败方-胜方比赛
    const groupLoserWinnerMatch = results.find(result => result.stage === '小组赛-败方-胜方')
    if (groupLoserWinnerMatch) {
      const winner = groupLoserWinnerMatch.teamAScore === '胜' ? groupLoserWinnerMatch.teamAId : groupLoserWinnerMatch.teamBId
      const loser = groupLoserWinnerMatch.teamAScore === '胜' ? groupLoserWinnerMatch.teamBId : groupLoserWinnerMatch.teamAId
      
      // 败方比赛的胜者为第五名
      if (!rankingList.some(r => r.player === winner)) {
        rankingList.push({ player: winner })
      }
      // 败方比赛的败者为第六名
      if (!rankingList.some(r => r.player === loser)) {
        rankingList.push({ player: loser })
      }
    }

    // 处理小组赛败方-败方比赛
    const groupLoserLoserMatch = results.find(result => result.stage === '小组赛-败方-败方')
    if (groupLoserLoserMatch) {
      const winner = groupLoserLoserMatch.teamAScore === '胜' ? groupLoserLoserMatch.teamAId : groupLoserLoserMatch.teamBId
      const loser = groupLoserLoserMatch.teamAScore === '胜' ? groupLoserLoserMatch.teamBId : groupLoserLoserMatch.teamAId
      
      // 败方-败方比赛的胜者为第七名
      if (!rankingList.some(r => r.player === winner)) {
        rankingList.push({ player: winner })
      }
      // 败方-败方比赛的败者为第八名
      if (!rankingList.some(r => r.player === loser)) {
        rankingList.push({ player: loser })
      }
    }
  }

  return rankingList
})

// 获取排名标签类型
const getRankingTagType = (rank) => {
  const typeMap = {
    1: 'danger',    // 第一名
    2: 'warning',   // 第二名
    3: 'success',   // 第三名
    4: 'info',      // 第四名
    5: 'primary',   // 第五名
    6: 'info',      // 第六名
    7: 'primary',   // 第七名
    8: 'info'       // 第八名
  }
  return typeMap[rank] || 'info'
}

// 生命周期钩子
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
  .filter-container {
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

.matches-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.match-card {
  transition: all 0.3s ease;
  border-radius: 8px;
}

.match-card:hover {
  transform: translateY(-2px);
}

.match-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.match-title-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.match-type-tag {
  font-size: 12px;
}

.match-title {
  margin: 0;
  font-size: 18px;
  color: #303133;
  font-weight: 600;
}

.status-tag {
  font-size: 12px;
}

.match-info {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  color: #606266;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.label {
  color: #909399;
  font-size: 14px;
}

.view-more {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 16px;
  color: #409EFF;
  font-size: 14px;
  cursor: pointer;
}

.match-detail-dialog :deep(.el-dialog__body) {
  padding: 20px 30px;
}

.detail-section {
  margin-bottom: 24px;
}

.detail-section h4 {
  color: #303133;
  margin-bottom: 16px;
  font-size: 18px;
  border-left: 4px solid #409EFF;
  padding-left: 10px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-label {
  color: #909399;
  font-size: 14px;
  min-width: 80px;
}

.requirements ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.requirements li {
  position: relative;
  padding-left: 20px;
  margin-bottom: 12px;
  line-height: 1.6;
  color: #606266;
}

.requirements li::before {
  content: "•";
  color: #409EFF;
  position: absolute;
  left: 0;
  font-size: 18px;
}

.rules, .schedule {
  color: #606266;
  line-height: 1.8;
  white-space: pre-line;
  background-color: #f8f9fa;
  padding: 16px;
  border-radius: 4px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .solo-container {
    padding: 15px;
  }
  
  .match-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .match-title {
    font-size: 16px;
  }
  
  .match-info {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .detail-grid {
    grid-template-columns: 1fr;
  }
  
  .match-detail-dialog {
    width: 90% !important;
  }
}

.results-list {
  padding: 20px;
}

.results-content {
  max-height: 600px;
  overflow-y: auto;
  padding: 0 20px;
}

.result-card {
  margin-bottom: 15px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.venue-name {
  color: #909399;
  font-size: 13px;
}

.result-body {
  padding: 5px 0;
}

.match-info {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  padding: 5px 0;
}

.team-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.team-name {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  white-space: nowrap;
}

.score-tag {
  min-width: 36px;
  text-align: center;
  font-size: 12px;
}

.vs {
  color: #909399;
  font-size: 13px;
  font-weight: bold;
  margin: 0 8px;
}

.el-timeline-item__node {
  width: 12px;
  height: 12px;
}

.el-timeline-item__wrapper {
  padding-left: 28px;
}

:deep(.el-card__body) {
  padding: 12px;
}

.ranking-section {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.ranking-title {
  margin: 0 0 15px 0;
  color: #303133;
  font-size: 16px;
  font-weight: 500;
}

:deep(.el-table) {
  --el-table-border-color: #ebeef5;
  --el-table-header-bg-color: #f5f7fa;
}

:deep(.el-table th) {
  font-weight: 500;
}

:deep(.el-table td) {
  padding: 8px 0;
}
</style> 