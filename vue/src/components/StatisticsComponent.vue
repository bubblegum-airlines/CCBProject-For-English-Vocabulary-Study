<template>
  <div class="statistics-container">
    <!-- 标题栏 -->
    <div class="statistics-header">
      <h2>学习统计</h2>
    </div>
    
    <!-- 统计卡片部分 -->
    <div class="stats-cards">
      <!-- 今日统计卡片 -->
      <div class="stats-card">
        <div class="card-header">
          <h3>今日学习</h3>
          <el-icon class="card-icon"><Timer /></el-icon>
        </div>
        <div class="card-content">
          <div class="stat-item">
            <span class="stat-label">学习单词</span>
            <span class="stat-value">{{ todayStats.learnCount || 0 }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">学习时长</span>
            <span class="stat-value">{{ formatLearningTime(todayStats.learningTime || 0) }}</span>
          </div>
        </div>
      </div>
      
      <!-- 总统计卡片 -->
      <div class="stats-card">
        <div class="card-header">
          <h3>总体统计</h3>
          <el-icon class="card-icon"><DataAnalysis /></el-icon>
        </div>
        <div class="card-content">
          <div class="stat-item">
            <span class="stat-label">已学习单词</span>
            <span class="stat-value">{{ totalStats.totalLearned || 0 }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">总学习时长</span>
            <span class="stat-value">{{ formatLearningTime(totalStats.totalLearningTime || 0) }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 柱状图部分 -->
    <div class="chart-container">
      <h3>学习趋势</h3>
      <div ref="chartContainer" class="chart"></div>
    </div>
  </div>
</template>

<script>
import { Timer, DataAnalysis } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

export default {
  name: 'StatisticsComponent',
  components: {
    Timer,
    DataAnalysis
  },
  props: {
    todayStats: {
      type: Object,
      default: () => ({})
    },
    totalStats: {
      type: Object,
      default: () => ({})
    },
    weeklyData: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      chartInstance: null
    }
  },
  mounted() {
    // 初始化图表
    setTimeout(() => {
      this.initChart()
    }, 100)
    
    // 监听窗口大小变化
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    // 清理资源
    window.removeEventListener('resize', this.handleResize)
    if (this.chartInstance) {
      this.chartInstance.dispose()
    }
  },
  watch: {
    // 监听数据变化，更新图表
    weeklyData: {
      handler() {
        this.updateChart()
      },
      deep: true
    }
  },
  methods: {
    // 初始化图表
    initChart() {
      try {
        const chartDom = this.$refs.chartContainer
        if (!chartDom) {
          console.error('图表容器不存在')
          return
        }
        
        // 检查是否已存在实例，如果存在则先销毁
        const existingInstance = echarts.getInstanceByDom(chartDom)
        if (existingInstance) {
          existingInstance.dispose()
        }
        
        // 创建图表实例
        this.chartInstance = echarts.init(chartDom)
        
        // 更新图表
        this.updateChart()
      } catch (error) {
        console.error('图表初始化失败:', error)
      }
    },
    
    // 更新图表
    updateChart() {
      try {
        if (!this.chartInstance) {
          // 如果图表实例不存在，尝试重新初始化
          this.initChart()
          return
        }
        
        // 准备图表数据，确保有默认值
        let days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
        let learnCounts = [15, 25, 20, 30, 35, 40, 35]
        let learningTimes = [10, 20, 15, 25, 30, 35, 25]
        
        // 如果有有效的周数据，则使用实际数据
        if (this.weeklyData && this.weeklyData.length > 0) {
          days = this.weeklyData.map(item => item.day || '')
          learnCounts = this.weeklyData.map(item => item.learnCount || 0)
          learningTimes = this.weeklyData.map(item => item.learningTime || 0)
        }
        
        // 图表配置
        const option = {
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'cross'
            }
          },
          legend: {
            data: ['学习单词数', '学习时长(分钟)'],
            top: 0
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: [
            {
              type: 'category',
              data: days,
              axisPointer: {
                type: 'shadow'
              }
            }
          ],
          yAxis: [
            {
              type: 'value',
              name: '单词数',
              min: 0
            },
            {
              type: 'value',
              name: '时长(分钟)',
              min: 0
            }
          ],
          series: [
            {
              name: '学习单词数',
              type: 'bar',
              data: learnCounts,
              itemStyle: {
                color: '#409EFF'
              }
            },
            {
              name: '学习时长(分钟)',
              type: 'line',
              yAxisIndex: 1,
              data: learningTimes,
              smooth: true,
              itemStyle: {
                color: '#67C23A'
              },
              lineStyle: {
                width: 3
              }
            }
          ]
        }
        
        // 应用配置
        this.chartInstance.setOption(option)
      } catch (error) {
        console.error('更新图表失败:', error)
      }
    },
    
    // 处理窗口大小变化
    handleResize() {
      if (this.chartInstance) {
        this.chartInstance.resize()
      }
    },
    
    // 格式化学习时长
    formatLearningTime(minutes) {
      if (!minutes) return '0分钟'
      const hours = Math.floor(minutes / 60)
      const mins = minutes % 60
      if (hours > 0) {
        return `${hours}小时${mins}分钟`
      }
      return `${mins}分钟`
    }
  }
}
</script>

<style scoped>
/* 原有样式保持不变 */
.statistics-container {
  background: #f5f7fa;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.statistics-header {
  margin-bottom: 20px;
}

.statistics-header h2 {
  margin: 0;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stats-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.stats-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-header h3 {
  margin: 0;
  color: #606266;
  font-size: 16px;
  font-weight: 500;
}

.card-icon {
  font-size: 20px;
  color: #409EFF;
}

.card-content {
  display: flex;
  gap: 24px;
}

.stat-item {
  flex: 1;
}

.stat-label {
  display: block;
  color: #909399;
  font-size: 14px;
  margin-bottom: 8px;
}

.stat-value {
  display: block;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.chart-container {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.chart-container h3 {
  margin: 0 0 20px 0;
  color: #606266;
  font-size: 16px;
  font-weight: 500;
}

.chart {
  width: 100%;
  height: 300px;
  min-height: 300px;
}

/* 新增：骨架屏加载状态 */
.chart-skeleton {
  width: 100%;
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.skeleton-bar {
  width: 90%;
  height: 80%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: loading 1.5s infinite;
  border-radius: 8px;
}

/* 新增：错误状态 */
.chart-error {
  width: 100%;
  height: 300px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #f56c6c;
  text-align: center;
}

.retry-btn {
  margin-top: 16px;
  padding: 8px 16px;
  background-color: #409EFF;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.retry-btn:hover {
  background-color: #66b1ff;
}

/* 新增：动画 */
@keyframes loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .statistics-container {
    padding: 16px;
  }
  
  .stats-cards {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .card-content {
    gap: 16px;
  }
  
  .stat-value {
    font-size: 20px;
  }
  
  .chart, .chart-skeleton, .chart-error {
    height: 250px;
    min-height: 250px;
  }
}

@media (max-width: 480px) {
  .statistics-header h2 {
    font-size: 18px;
  }
  
  .card-header h3 {
    font-size: 14px;
  }
  
  .stat-label {
    font-size: 12px;
  }
  
  .stat-value {
    font-size: 18px;
  }
  
  .chart, .chart-skeleton, .chart-error {
    height: 200px;
    min-height: 200px;
  }
}
</style>

<style scoped>
.statistics-container {
  background: #f5f7fa;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.statistics-header {
  margin-bottom: 20px;
}

.statistics-header h2 {
  margin: 0;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stats-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.stats-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-header h3 {
  margin: 0;
  color: #606266;
  font-size: 16px;
  font-weight: 500;
}

.card-icon {
  font-size: 20px;
  color: #409EFF;
}

.card-content {
  display: flex;
  gap: 24px;
}

.stat-item {
  flex: 1;
}

.stat-label {
  display: block;
  color: #909399;
  font-size: 14px;
  margin-bottom: 8px;
}

.stat-value {
  display: block;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.chart-container {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.chart-container h3 {
  margin: 0 0 20px 0;
  color: #606266;
  font-size: 16px;
  font-weight: 500;
}

.chart {
  width: 100%;
  height: 300px;
  min-height: 300px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .statistics-container {
    padding: 16px;
  }
  
  .stats-cards {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .card-content {
    gap: 16px;
  }
  
  .stat-value {
    font-size: 20px;
  }
  
  .chart {
    height: 250px;
    min-height: 250px;
  }
}

@media (max-width: 480px) {
  .statistics-header h2 {
    font-size: 18px;
  }
  
  .card-header h3 {
    font-size: 14px;
  }
  
  .stat-label {
    font-size: 12px;
  }
  
  .stat-value {
    font-size: 18px;
  }
  
  .chart {
    height: 200px;
    min-height: 200px;
  }
}
</style>