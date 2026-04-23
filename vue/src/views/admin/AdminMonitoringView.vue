<template>
  <AdminLayout>
    <template #content>
        <div class="page-header">
          <h2 class="page-title">系统监控</h2>
          <p class="page-desc">查看学习数据统计、用户活跃度分析和系统运行状态监控。</p>
        </div>

        <!-- 标签页 -->
        <el-tabs v-model="activeTab" type="card">
          <!-- 学习数据统计 -->
          <el-tab-pane label="学习数据统计" name="learning-stats">
            <div class="stats-cards">
              <el-card class="stats-card">
                <div class="stats-card-content">
                  <div class="stats-card-icon" style="background-color: #e6f7ff; color: #1890ff;">
                    <el-icon :size="32"><Collection /></el-icon>
                  </div>
                  <div class="stats-card-details">
                    <div class="stats-card-title">总词库数</div>
                    <div class="stats-card-value">{{ totalLibraries }}</div>
                  </div>
                </div>
              </el-card>

              <el-card class="stats-card">
                <div class="stats-card-content">
                  <div class="stats-card-icon" style="background-color: #f6ffed; color: #52c41a;">
                    <el-icon :size="32"><Document /></el-icon>
                  </div>
                  <div class="stats-card-details">
                    <div class="stats-card-title">总单词量</div>
                    <div class="stats-card-value">{{ totalWords }}</div>
                  </div>
                </div>
              </el-card>

              <el-card class="stats-card">
                <div class="stats-card-content">
                  <div class="stats-card-icon" style="background-color: #fff7e6; color: #fa8c16;">
                    <el-icon :size="32"><RefreshRight /></el-icon>
                  </div>
                  <div class="stats-card-details">
                    <div class="stats-card-title">今日学习次数</div>
                    <div class="stats-card-value">{{ todayStudyCount }}</div>
                  </div>
                </div>
              </el-card>

              <el-card class="stats-card">
                <div class="stats-card-content">
                  <div class="stats-card-icon" style="background-color: #f9f0ff; color: #722ed1;">
                    <el-icon :size="32"><Histogram /></el-icon>
                  </div>
                  <div class="stats-card-details">
                    <div class="stats-card-title">总点赞数</div>
                    <div class="stats-card-value">{{ totalLikes }}</div>
                  </div>
                </div>
              </el-card>
            </div>

            <el-row :gutter="20">
              <el-col :span="24">
                <el-card class="chart-card">
                  <div class="chart-header">
                    <h3 class="chart-title">近期学习活跃度趋势</h3>
                    <el-date-picker
                      v-model="dateRange"
                      type="daterange"
                      range-separator="至"
                      start-placeholder="开始日期"
                      end-placeholder="结束日期"
                      @change="onDateRangeChange"
                      style="width: 240px;"
                    />
                  </div>
                  <div class="chart-container">
                    <div ref="studyTrendChartRef" style="width: 100%; height: 300px;"></div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </el-tab-pane>

          <!-- 用户活跃度分析 -->
          <el-tab-pane label="用户活跃度分析" name="user-activity">
            <el-card class="chart-card">
              <div class="chart-header">
                <h3 class="chart-title">用户活跃度分布</h3>
              </div>
              <div class="chart-container">
                <div ref="userActivityChartRef" style="width: 100%; height: 300px;"></div>
              </div>
            </el-card>

            <el-row :gutter="20" style="margin-top: 20px;">
              <el-col :span="12">
                <el-card class="chart-card">
                  <div class="chart-header">
                    <h3 class="chart-title">新增用户趋势</h3>
                  </div>
                  <div class="chart-container">
                    <div ref="newUserChartRef" style="width: 100%; height: 300px;"></div>
                  </div>
                </el-card>
              </el-col>

              <el-col :span="12">
                <el-card class="chart-card">
                  <div class="chart-header">
                    <h3 class="chart-title">活跃时间段分布</h3>
                  </div>
                  <div class="chart-container">
                    <div ref="activeTimeChartRef" style="width: 100%; height: 300px;">
                      <div v-if="loading" class="loading-container">
                        <el-skeleton :rows="5" animated />
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </el-tab-pane>

          <!-- 系统运行状态 -->
          <el-tab-pane label="系统运行状态" name="system-status">
              <div class="status-grid">
                <el-card class="status-card">
                  <div class="status-card-header">
                    <h3 class="status-card-title">服务器状态</h3>
                  </div>
                  <div class="status-card-body">
                    <div class="status-item">
                      <div class="status-label">CPU使用率:</div>
                      <div class="status-value">
                        <span class="usage-percentage">{{ systemStatus.cpuUsage }}%</span>
                        <el-progress
                          :percentage="systemStatus.cpuUsage"
                          :color="getProgressColor(systemStatus.cpuUsage)"
                          :show-text="false"
                          height="8"
                          style="margin-top: 8px;"
                        />
                      </div>
                    </div>
                    <div class="status-item">
                      <div class="status-label">内存使用率:</div>
                      <div class="status-value">
                        <span class="usage-percentage">{{ systemStatus.memoryUsage }}%</span>
                        <el-progress
                          :percentage="systemStatus.memoryUsage"
                          :color="getProgressColor(systemStatus.memoryUsage)"
                          :show-text="false"
                          height="8"
                          style="margin-top: 8px;"
                        />
                      </div>
                    </div>
                    <div class="status-item">
                      <div class="status-label">磁盘使用率:</div>
                      <div class="status-value">
                        <span class="usage-percentage">{{ systemStatus.diskUsage }}%</span>
                        <el-progress
                          :percentage="systemStatus.diskUsage"
                          :color="getProgressColor(systemStatus.diskUsage)"
                          :show-text="false"
                          height="8"
                          style="margin-top: 8px;"
                        />
                      </div>
                    </div>
                    <div class="status-item">
                      <div class="status-label">服务器时间:</div>
                      <div class="status-value server-time">{{ formatServerTime(systemStatus.serverTime) }}</div>
                    </div>
                    <div class="status-item">
                      <div class="status-label">运行时间:</div>
                      <div class="status-value">{{ systemStatus.uptime }}</div>
                    </div>
                  </div>
                </el-card>

                <el-card class="status-card">
                  <div class="status-card-header">
                    <h3 class="status-card-title">数据库状态</h3>
                  </div>
                  <div class="status-card-body">
                    <div class="status-item">
                      <div class="status-label">连接状态:</div>
                      <div class="status-value">
                        <el-tag :type="dbStatus.connected ? 'success' : 'danger'">
                          {{ dbStatus.connected ? '正常' : '异常' }}
                        </el-tag>
                      </div>
                    </div>
                    <div class="status-item">
                      <div class="status-label">查询次数:</div>
                      <div class="status-value">{{ dbStatus.queryCount }}</div>
                    </div>
                    <div class="status-item">
                      <div class="status-label">平均响应时间:</div>
                      <div class="status-value">{{ dbStatus.avgResponseTime }}ms</div>
                    </div>
                  </div>
                </el-card>
              </div>
            </el-tab-pane>
        </el-tabs>
    </template>
  </AdminLayout>
</template>
<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Histogram, Document, RefreshRight } from '@element-plus/icons-vue'
import AdminLayout from '@/components/AdminLayout.vue'

// 路由和状态
const router = useRouter()
const loading = ref(false)

// 图表引用
const studyTrendChartRef = ref(null)
const userActivityChartRef = ref(null)
const newUserChartRef = ref(null)
const activeTimeChartRef = ref(null)

// 当前活动标签
const activeTab = ref('learning-stats')

// 日期范围
const dateRange = ref([])

// 统计数据
const totalLibraries = ref(157)
const totalWords = ref(24532)
const todayStudyCount = ref(236)
const totalLikes = ref(1432)

// 系统状态
const systemStatus = reactive({
  cpuUsage: 23.5,
  memoryUsage: 47.8,
  diskUsage: 62.3,
  serverTime: new Date(),
  uptime: '23天6小时42分钟'
})

// 数据库状态
const dbStatus = reactive({
  connected: true,
  queryCount: 38456,
  avgResponseTime: 12.5
})

// 初始化
onMounted(() => {
  // 设置默认日期范围（过去30天）
  const end = new Date()
  const start = new Date()
  start.setDate(end.getDate() - 30)
  dateRange.value = [start, end]
  
  // 初始化图表
  nextTick(() => {
    initCharts()
  })
  
  // 模拟定时更新服务器时间
  setInterval(() => {
    systemStatus.serverTime = new Date()
  }, 1000)
})

// 初始化图表
const initCharts = () => {
  // 准备使用 ECharts 等图表库
  console.log('初始化图表')
}

// 日期范围变化处理
const onDateRangeChange = (value) => {
  if (value) {
    // 实际项目中应该根据日期范围重新加载数据
    ElMessage.success('日期范围已更新，重新加载数据')
    // 模拟加载数据
    loading.value = true
    setTimeout(() => {
      loading.value = false
    }, 1000)
  }
}

// 获取进度条颜色
const getProgressColor = (percentage) => {
  if (percentage < 50) return '#67c23a'
  if (percentage < 80) return '#e6a23c'
  return '#f56c6c'
}

// 格式化服务器时间
const formatServerTime = (date) => {
  return new Date(date).toLocaleString('zh-CN')
}
</script>

<style scoped>
.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.stats-card {
  transition: all 0.3s ease;
}

.stats-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.stats-card-content {
  display: flex;
  align-items: center;
}

.stats-card-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 60px;
  height: 60px;
  border-radius: 12px;
  margin-right: 16px;
}

.stats-card-details {
  flex: 1;
}

.stats-card-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.stats-card-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.chart-card {
  margin-bottom: 20px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.chart-container {
  height: 300px;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
}

.status-card {
  height: 100%;
}

.status-card-header {
  margin-bottom: 16px;
}

.status-card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.status-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
  align-items: flex-start;
}

.status-label {
  font-size: 14px;
  color: #606266;
  width: 100px;
}

.status-value {
  flex: 1;
  text-align: right;
}

.usage-percentage {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  display: block;
  margin-bottom: 4px;
}

.server-time {
  font-family: 'Courier New', monospace;
  font-size: 14px;
}

.loading-container {
  padding: 20px 0;
}

.page-header {
  margin-bottom: 30px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 10px 0;
}

.page-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}
</style>