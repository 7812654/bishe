<template>
  <div class="competition-scheduling">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>赛事排程管理</span>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <!-- 单人赛事标签页 -->
        <el-tab-pane label="单人赛事" name="individual">
          <div class="table-container">
            <el-table :data="individualData" style="width: 100%" v-loading="loading">
              <!-- <el-table-column prop="id" label="编号" width="80" /> -->
              <el-table-column label="序号" type="index" width="80"></el-table-column>
              <el-table-column prop="matchName" label="比赛名称"  />
              <el-table-column prop="matchType" label="比赛类型"  />
              <el-table-column prop="location" label="比赛地点" />
              <el-table-column label="参赛人员" width="220">
                <template #default="{ row }">
                  <div class="participants-grid">
                    <div v-for="(participant, index) in getParticipantsList(row.registeredParticipants)" :key="index" class="participant-item">
                      <el-avatar :size="24" :src="getAvatarUrl(participant)" />
                      <span>{{ participant }}</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="300">
                <template #default="{ row }">
                  <el-button type="primary" size="default" @click="handleSchedule(row)">
                    <el-icon><Calendar /></el-icon>赛程安排
                  </el-button>
                  <!-- <el-button type="success" size="small" @click="handleResult(row)">
                    <el-icon><Document /></el-icon>结果录入
                  </el-button> -->
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 团体赛事标签页 -->
        <el-tab-pane label="团体赛事" name="team">
          <div class="table-container">
            <el-table :data="teamData" style="width: 100%" v-loading="loading">
              <el-table-column label="序号" type="index" width="80"></el-table-column>
              <el-table-column prop="matchName" label="比赛名称" />
              <el-table-column prop="matchType" label="比赛类型" />
              <el-table-column prop="location" label="比赛地点" />
              <el-table-column label="参赛队伍" width="220">
                <template #default="{ row }">
                  <div class="participants-grid">
                    <div v-for="(participant, index) in getParticipantsList(row.registeredParticipants)" :key="index" class="participant-item">
                      <el-avatar :size="24" :src="getAvatarUrl(participant)" />
                      <span>{{ participant }}</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="300">
                <template #default="{ row }">
                  <el-button type="primary" size="small" @click="handleTeamSchedule(row)">
                    <el-icon><Calendar /></el-icon>赛程安排
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 赛程安排弹框 -->
    <el-dialog
      v-model="scheduleDialogVisible"
      title="赛程安排"
      width="80%"
      :before-close="handleClose"
    >
      <el-form label-width="120px">
        <!-- 报名人员 -->
        <el-form-item label="报名人员">
          <div class="participants-grid">
            <div v-for="(participant, index) in participantsList" :key="index" class="participant-item">
              <el-avatar :size="32" :src="getAvatarUrl(participant)" />
              <span>{{ participant }}</span>
            </div>
          </div>
        </el-form-item>

        <!-- 首轮赛程 -->
        <el-form-item label="小组赛赛程">
          <div class="schedule-date">
            <span class="date-label">比赛开始日期：</span>
            <el-date-picker
              v-model="scheduleData.groupStartDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </div>
          <div class="schedule-input-group">
            <el-table :data="scheduleData.groupScheduleList" style="width: 100%">
              <el-table-column  min-width="300">
                <template #default="{ row }">
                  {{ row.venueName }}: {{ formatDate(row.matchTime) }} {{ row.teamAId }} VS {{ row.teamBId }}
                </template>
              </el-table-column>
            </el-table>
            <el-button type="primary" @click="generateGroupSchedule">生成赛程</el-button>
            <el-button type="success" @click="saveGroupSchedule">保存赛程</el-button>
          </div>
        </el-form-item>

        <!-- 首轮参赛方 -->
        <el-form-item label="半决赛参赛方">
          <el-input
            v-model="scheduleData.groupResults"
            placeholder="请输入半决赛参赛方"
          />
        </el-form-item>

        <!-- 半决赛赛程 -->
        <el-form-item label="半决赛赛程">
          <div class="schedule-date">
            <span class="date-label">比赛开始日期：</span>
            <el-date-picker
              v-model="scheduleData.semiStartDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </div>
          <div class="schedule-input-group">
            <el-table :data="scheduleData.semiScheduleList" style="width: 100%">
              <el-table-column  min-width="300">
                <template #default="{ row }">
                  {{ row.venueName }}: {{ formatDate(row.matchTime) }} {{ row.teamAId }} VS {{ row.teamBId }}
                </template>
              </el-table-column>
            </el-table>
            <el-button type="primary" @click="generateSemiSchedule">生成赛程</el-button>
            <el-button type="success" @click="saveSemiSchedule">保存赛程</el-button>
          </div>
        </el-form-item>

        <!-- 半决赛结果 -->
        <el-form-item label="决赛参赛方">
          <el-input
            v-model="scheduleData.semiResults"
            placeholder="请输入决赛参赛方"
          />
        </el-form-item>

        <!-- 决赛赛程 -->
        <el-form-item label="决赛赛程">
          <div class="schedule-date">
            <span class="date-label">比赛开始日期：</span>
            <el-date-picker
              v-model="scheduleData.finalStartDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </div>
          <div class="schedule-input-group">
            <el-table :data="scheduleData.finalScheduleList" style="width: 100%">
              <el-table-column  min-width="300">
                <template #default="{ row }">
                  {{ row.venueName }}: {{ formatDate(row.matchTime) }} {{ row.teamAId }} VS {{ row.teamBId }}
                </template>
              </el-table-column>
            </el-table>
            <el-button type="primary" @click="generateFinalSchedule">生成赛程</el-button>
            <el-button type="success" @click="saveFinalSchedule">保存赛程</el-button>
          </div>
        </el-form-item>

        <!-- 决赛结果 -->
        <!-- <el-form-item label="决赛参赛方">
          <el-input
            v-model="scheduleData.finalResults"
            placeholder="请输入决赛参赛方"
          />
        </el-form-item> -->

        <!-- <el-form-item>
          <el-button type="primary" @click="saveSchedule">保存</el-button>
        </el-form-item> -->
      </el-form>
    </el-dialog>

    <!-- 团体赛赛程安排弹框 -->
    <el-dialog
      v-model="teamScheduleDialogVisible"
      title="团体赛赛程安排"
      width="80%"
      :before-close="handleTeamClose"
    >
      <el-form label-width="120px">
        <!-- 报名队伍 -->
        <el-form-item label="报名队伍">
          <div class="participants-grid">
            <div v-for="(participant, index) in teamParticipantsList" :key="index" class="participant-item">
              <el-avatar :size="32" :src="getAvatarUrl(participant)" />
              <span>{{ participant }}</span>
            </div>
          </div>
        </el-form-item>

        <!-- 团队小组赛赛程 -->
        <el-form-item label="团队小组赛赛程">
          <div class="schedule-date">
            <span class="date-label">比赛开始日期：</span>
            <el-date-picker
              v-model="teamScheduleData.groupStartDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </div>
          <div class="schedule-input-group">
            <el-table :data="teamScheduleData.groupScheduleList" style="width: 100%">
              <el-table-column min-width="300">
                <template #default="{ row }">
                  {{ row.venueName }}: {{ formatDate(row.matchTime) }} {{ row.teamAId }} VS {{ row.teamBId }}
                </template>
              </el-table-column>
            </el-table>
            <el-button type="primary" @click="generateTeamGroupSchedule">生成赛程</el-button>
            <el-button type="success" @click="saveTeamGroupSchedule">保存赛程</el-button>
          </div>
        </el-form-item>

        <!-- 团队半决赛参赛方 -->
        <el-form-item label="团队半决赛参赛方">
          <el-input
            v-model="teamScheduleData.groupResults"
            placeholder="请输入团队半决赛参赛方"
          />
        </el-form-item>

        <!-- 团队半决赛赛程 -->
        <el-form-item label="团队半决赛赛程">
          <div class="schedule-date">
            <span class="date-label">比赛开始日期：</span>
            <el-date-picker
              v-model="teamScheduleData.semiStartDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </div>
          <div class="schedule-input-group">
            <el-table :data="teamScheduleData.semiScheduleList" style="width: 100%">
              <el-table-column min-width="300">
                <template #default="{ row }">
                  {{ row.venueName }}: {{ formatDate(row.matchTime) }} {{ row.teamAId }} VS {{ row.teamBId }}
                </template>
              </el-table-column>
            </el-table>
            <el-button type="primary" @click="generateTeamSemiSchedule">生成赛程</el-button>
            <el-button type="success" @click="saveTeamSemiSchedule">保存赛程</el-button>
          </div>
        </el-form-item>

        <!-- 团队半决赛参赛方 -->
        <el-form-item label="团队决赛参赛方">
          <el-input
            v-model="teamScheduleData.semiResults"
            placeholder="请输入团队决赛参赛方"
          />
        </el-form-item>

        <!-- 团队决赛赛程 -->
        <el-form-item label="团队决赛赛程">
          <div class="schedule-date">
            <span class="date-label">比赛开始日期：</span>
            <el-date-picker
              v-model="teamScheduleData.finalStartDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </div>
          <div class="schedule-input-group">
            <el-table :data="teamScheduleData.finalScheduleList" style="width: 100%">
              <el-table-column min-width="300">
                <template #default="{ row }">
                  {{ row.venueName }}: {{ formatDate(row.matchTime) }} {{ row.teamAId }} VS {{ row.teamBId }}
                </template>
              </el-table-column>
            </el-table>
            <el-button type="primary" @click="generateTeamFinalSchedule">生成赛程</el-button>
            <el-button type="success" @click="saveTeamFinalSchedule">保存赛程</el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar } from '@element-plus/icons-vue'

const router = useRouter()
const activeTab = ref('individual')
const loading = ref(false)

// 获取单人赛事数据
const individualData = ref([])

const fetchIndividualData = async () => {
  try {
    loading.value = true
    const response = await axios.get('/api/admin/GetSolo')
    individualData.value = response.data.data || []
  } catch (error) {
    ElMessage.error('数据加载失败')
  } finally {
    loading.value = false
  }
}

// 查看报名人员
const viewParticipants = (row) => {
  // TODO: 实现查看报名人员功能
}

// 生命周期钩子
onMounted(() => {
  fetchIndividualData()
})

// 获取团体赛事数据
const teamData = ref([])

const fetchTeamData = async () => {
  try {
    loading.value = true
    const response = await axios.get('/api/admin/GetTeam')
    teamData.value = response.data.data || []
  } catch (error) {
    ElMessage.error('数据加载失败')
  } finally {
    loading.value = false
  }
}

// 赛程安排相关数据
const scheduleDialogVisible = ref(false)
const currentParticipants = ref('')
const currentMatchId = ref('')
const currentStage = ref('') // 当前阶段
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

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 处理赛程安排
const handleSchedule = (row) => {
  router.push({
    name: 'SoloSchedule',
    params: {
      id: row.id,
      participants: row.registeredParticipants || ''
    },
    query: {
      participants: row.registeredParticipants || ''
    }
  })
}

// 获取已保存的赛程
const fetchSavedSchedules = async () => {
  try {
    // 获取小组赛赛程
    const groupResponse = await axios.get('/api/admin/schedule/generate/list', {
      params: {
        competitionId: currentMatchId.value,
        stage: '小组赛'
      }
    })
    if (groupResponse.data.data) {
      scheduleData.value.groupScheduleList = groupResponse.data.data
    }

    // 获取半决赛赛程
    const semiResponse = await axios.get('/api/admin/schedule/generate/list', {
      params: {
        competitionId: currentMatchId.value,
        stage: '半决赛'
      }
    })
    if (semiResponse.data.data) {
      scheduleData.value.semiScheduleList = semiResponse.data.data
    }

    // 获取决赛赛程
    const finalResponse = await axios.get('/api/admin/schedule/generate/list', {
      params: {
        competitionId: currentMatchId.value,
        stage: '决赛'
      }
    })
    if (finalResponse.data.data) {
      scheduleData.value.finalScheduleList = finalResponse.data.data
    }
  } catch (error) {
    ElMessage.error('获取已保存赛程失败')
  }
}

// 保存赛程数据
const saveSchedule = async () => {
  try {
    let schedulesToSave = []
    let stageName = ''
    
    // 根据当前阶段确定要保存的数据
    switch (currentStage.value) {
      case '小组赛':
        if (!scheduleData.value.groupScheduleList.length) {
          ElMessage.warning('请先生成小组赛赛程')
          return
        }
        schedulesToSave = scheduleData.value.groupScheduleList
        stageName = '小组赛'
        break
      case '半决赛':
        if (!scheduleData.value.semiScheduleList.length) {
          ElMessage.warning('请先生成半决赛赛程')
          return
        }
        if (!scheduleData.value.groupResults) {
          ElMessage.warning('请先填写半决赛参赛方')
          return
        }
        schedulesToSave = scheduleData.value.semiScheduleList
        stageName = '半决赛'
        break
      case '决赛':
        if (!scheduleData.value.finalScheduleList.length) {
          ElMessage.warning('请先生成决赛赛程')
          return
        }
        if (!scheduleData.value.semiResults) {
          ElMessage.warning('请先填写半决赛参赛方')
          return
        }
        schedulesToSave = scheduleData.value.finalScheduleList
        stageName = '决赛'
        break
    }

    // 提交到后端
    await axios.post('/api/admin/schedule/generate/add', schedulesToSave)
    
    ElMessage.success(`${stageName}赛程保存成功`)
    
    // 如果是首轮或半决赛，更新到下一阶段
    if (currentStage.value === '小组赛') {
      currentStage.value = '半决赛'
    } else if (currentStage.value === '半决赛') {
      currentStage.value = '决赛'
    } else {
      scheduleDialogVisible.value = false
    }
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// 处理关闭弹框
const handleClose = (done) => {
  ElMessageBox.confirm('确认关闭？')
    .then(() => {
      done()
    })
    .catch(() => {})
}

// 处理编辑赛程
const handleEditSchedule = (row) => {
  // TODO: 实现编辑赛程功能
}

// 处理编辑结果
const handleEditResult = (row) => {
  // TODO: 实现编辑结果功能
}

// 生成赛程的函数
const generateGroupSchedule = async () => {
  try {
    if (!scheduleData.value.groupStartDate) {
      ElMessage.warning('请选择小组赛开始日期')
      return
    }
    const response = await axios.post('/api/admin/schedule/generate/groupSolo', {
      id: currentMatchId.value,
      registeredParticipants: currentParticipants.value,
      startDate: scheduleData.value.groupStartDate
    })
    scheduleData.value.groupScheduleList = response.data.data || []
    ElMessage.success('小组赛赛程生成成功')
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

// 保存小组赛赛程
const saveGroupSchedule = async () => {
  try {
    if (!scheduleData.value.groupScheduleList.length) {
      ElMessage.warning('请先生成小组赛赛程')
      return
    }
    await axios.post('/api/admin/schedule/generate/add', scheduleData.value.groupScheduleList)
    ElMessage.success('小组赛赛程保存成功')
    currentStage.value = '半决赛'
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// 保存半决赛赛程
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

// 保存决赛赛程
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
    scheduleDialogVisible.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// 团体赛相关数据
const teamScheduleDialogVisible = ref(false)
const currentTeamParticipants = ref('')
const currentTeamMatchId = ref('')
const teamScheduleData = ref({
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

// 处理团体赛赛程安排
const handleTeamSchedule = (row) => {
  router.push({
    name: 'TeamSchedule',
    params: {
      id: row.id,
      participants: row.registeredParticipants || ''
    },
    query: {
      participants: row.registeredParticipants || ''
    }
  })
}

// 获取已保存的团体赛赛程
const fetchTeamSavedSchedules = async () => {
  try {
    // 获取团队小组赛赛程
    const groupResponse = await axios.get('/api/admin/schedule/generate/list', {
      params: {
        competitionId: currentTeamMatchId.value,
        stage: '团队小组赛'
      }
    })
    if (groupResponse.data.data) {
      teamScheduleData.value.groupScheduleList = groupResponse.data.data
    }

    // 获取团队半决赛赛程
    const semiResponse = await axios.get('/api/admin/schedule/generate/list', {
      params: {
        competitionId: currentTeamMatchId.value,
        stage: '团队半决赛'
      }
    })
    if (semiResponse.data.data) {
      teamScheduleData.value.semiScheduleList = semiResponse.data.data
    }

    // 获取团队决赛赛程
    const finalResponse = await axios.get('/api/admin/schedule/generate/list', {
      params: {
        competitionId: currentTeamMatchId.value,
        stage: '团队决赛'
      }
    })
    if (finalResponse.data.data) {
      teamScheduleData.value.finalScheduleList = finalResponse.data.data
    }
  } catch (error) {
    ElMessage.error('获取已保存赛程失败')
  }
}

// 处理关闭团体赛弹框
const handleTeamClose = (done) => {
  ElMessageBox.confirm('确认关闭？')
    .then(() => {
      done()
    })
    .catch(() => {})
}

// 生成团体赛赛程的函数
const generateTeamGroupSchedule = async () => {
  try {
    if (!teamScheduleData.value.groupStartDate) {
      ElMessage.warning('请选择团队小组赛开始日期')
      return
    }
    const response = await axios.post('/api/admin/schedule/generate/groupTeam', {
      id: currentTeamMatchId.value,
      registeredParticipants: currentTeamParticipants.value,
      startDate: teamScheduleData.value.groupStartDate
    })
    teamScheduleData.value.groupScheduleList = response.data.data || []
    ElMessage.success('团队小组赛赛程生成成功')
  } catch (error) {
    ElMessage.error('生成赛程失败')
  }
}

const generateTeamSemiSchedule = async () => {
  try {
    if (!teamScheduleData.value.semiStartDate) {
      ElMessage.warning('请选择团队半决赛开始日期')
      return
    }
    if (!teamScheduleData.value.groupResults) {
      ElMessage.warning('请先填写团队半决赛参赛方')
      return
    }
    const response = await axios.post('/api/admin/schedule/generate/semiTeam', {
      id: currentTeamMatchId.value,
      registeredParticipants: teamScheduleData.value.groupResults,
      startDate: teamScheduleData.value.semiStartDate
    })
    teamScheduleData.value.semiScheduleList = response.data.data || []
    ElMessage.success('团队半决赛赛程生成成功')
  } catch (error) {
    ElMessage.error('生成赛程失败')
  }
}

const generateTeamFinalSchedule = async () => {
  try {
    if (!teamScheduleData.value.finalStartDate) {
      ElMessage.warning('请选择团队决赛开始日期')
      return
    }
    if (!teamScheduleData.value.semiResults) {
      ElMessage.warning('请先填写团队决赛参赛方')
      return
    }
    const response = await axios.post('/api/admin/schedule/generate/finalTeam', {
      id: currentTeamMatchId.value,
      registeredParticipants: teamScheduleData.value.semiResults,
      startDate: teamScheduleData.value.finalStartDate
    })
    teamScheduleData.value.finalScheduleList = response.data.data || []
    ElMessage.success('团队决赛赛程生成成功')
  } catch (error) {
    ElMessage.error('生成赛程失败')
  }
}

// 保存团体赛赛程
const saveTeamGroupSchedule = async () => {
  try {
    if (!teamScheduleData.value.groupScheduleList.length) {
      ElMessage.warning('请先生成团队小组赛赛程')
      return
    }
    await axios.post('/api/admin/schedule/generate/add', teamScheduleData.value.groupScheduleList)
    ElMessage.success('团队小组赛赛程保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const saveTeamSemiSchedule = async () => {
  try {
    if (!teamScheduleData.value.semiScheduleList.length) {
      ElMessage.warning('请先生成团队半决赛赛程')
      return
    }
    if (!teamScheduleData.value.groupResults) {
      ElMessage.warning('请先填写团队半决赛参赛方')
      return
    }
    await axios.post('/api/admin/schedule/generate/add', teamScheduleData.value.semiScheduleList)
    ElMessage.success('团队半决赛赛程保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const saveTeamFinalSchedule = async () => {
  try {
    if (!teamScheduleData.value.finalScheduleList.length) {
      ElMessage.warning('请先生成团队决赛赛程')
      return
    }
    if (!teamScheduleData.value.semiResults) {
      ElMessage.warning('请先填写团队半决赛参赛方')
      return
    }
    await axios.post('/api/admin/schedule/generate/add', teamScheduleData.value.finalScheduleList)
    ElMessage.success('团队决赛赛程保存成功')
    teamScheduleDialogVisible.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// 生命周期钩子
onMounted(() => {
  fetchIndividualData()
  fetchTeamData()
})

// 处理参赛人员列表
const participantsList = computed(() => {
  if (!currentParticipants.value) return []
  // 处理逗号分隔的字符串，去除空格
  return currentParticipants.value.split(',')
    .map(p => p.trim())
    .filter(p => p) // 过滤空值
})

// 处理参赛队伍列表
const teamParticipantsList = computed(() => {
  if (!currentTeamParticipants.value) return []
  // 处理逗号分隔的字符串，去除空格
  return currentTeamParticipants.value.split(',')
    .map(p => p.trim())
    .filter(p => p) // 过滤空值
})

// 获取头像URL
const getAvatarUrl = (name) => {
  // 使用默认头像，确保每个参赛人员都有头像显示
  return `https://api.dicebear.com/7.x/avataaars/svg?seed=${encodeURIComponent(name)}&backgroundColor=b6e3f4&radius=50`
}

// 处理参赛人员列表
const getParticipantsList = (participants) => {
  if (!participants) return []
  // 处理逗号分隔的字符串，去除空格
  return participants.split(',')
    .map(p => p.trim())
    .filter(p => p) // 过滤空值
}
</script>

<style scoped>
.competition-scheduling {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-container {
  margin-top: 20px;
}

.el-dialog {
  margin-top: 5vh !important;
}

.el-tabs {
  margin-top: 20px;
}

.schedule-input-group {
  display: flex;
  gap: 10px;
  align-items: flex-start;
  width: 100%;
}

.schedule-input-group .el-table {
  flex: 1;
  min-width: 500px;
}

.schedule-input-group .el-button {
  margin-top: 0;
  width: 100px;
  flex-shrink: 0;
}

/* 调整弹窗宽度 */
:deep(.el-dialog) {
  width: 80% !important;
  max-width: 1000px;
}

/* 调整表单项宽度 */
:deep(.el-form-item__content) {
  width: 100%;
}

/* 调整文本域宽度 */
:deep(.el-textarea__inner) {
  min-height: 120px;
}

.schedule-date {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.date-label {
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
}

.schedule-date :deep(.el-date-editor) {
  width: 200px;
}

.participants-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 4px;
}

.participant-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 2px 6px;
  background-color: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
}

.participant-item span {
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 80px;
}
</style>
