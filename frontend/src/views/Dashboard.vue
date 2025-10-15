<template>
  <div class="dashboard">
    <h2>Dashboard</h2>

    <!-- Statistics Cards -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ stats.totalTasks }}</div>
            <div class="stat-label">Total Tasks</div>
          </div>
          <el-icon class="stat-icon"><Document /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ stats.runningTasks }}</div>
            <div class="stat-label">Running Tasks</div>
          </div>
          <el-icon class="stat-icon running"><Loading /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ stats.onlineAgents }}</div>
            <div class="stat-label">Online Agents</div>
          </div>
          <el-icon class="stat-icon online"><Connection /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ stats.completedTasks }}</div>
            <div class="stat-label">Completed Tasks</div>
          </div>
          <el-icon class="stat-icon completed"><CircleCheck /></el-icon>
        </el-card>
      </el-col>
    </el-row>

    <!-- Charts and Recent Activities -->
    <el-row :gutter="20" class="content-row">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>Task Status Distribution</span>
            </div>
          </template>
          <div ref="taskChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>Agent Status Distribution</span>
            </div>
          </template>
          <div ref="agentChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Recent Tasks -->
    <el-row class="content-row">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>Recent Tasks</span>
              <el-button type="primary" @click="$router.push('/tasks')">View All</el-button>
            </div>
          </template>
          <el-table :data="recentTasks" style="width: 100%">
            <el-table-column prop="name" label="Task Name" />
            <el-table-column prop="testType" label="Test Type" />
            <el-table-column prop="status" label="Status">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="priority" label="Priority" />
            <el-table-column prop="createdAt" label="Created" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted, nextTick } from 'vue'
import { taskApi, agentApi } from '../services/api'
import { Chart, registerables } from 'chart.js'
import {
  Document,
  Loading,
  Connection,
  CircleCheck
} from '@element-plus/icons-vue'

Chart.register(...registerables)

export default {
  name: 'Dashboard',
  components: {
    Document,
    Loading,
    Connection,
    CircleCheck
  },
  setup() {
    const stats = ref({
      totalTasks: 0,
      runningTasks: 0,
      completedTasks: 0,
      onlineAgents: 0
    })

    const recentTasks = ref([])
    const taskChartRef = ref(null)
    const agentChartRef = ref(null)
    let taskChart = null
    let agentChart = null

    const loadStats = async () => {
      try {
        const [taskStats, agentStats, tasksResponse] = await Promise.all([
          taskApi.getTaskStats(),
          agentApi.getAgentStats(),
          taskApi.getAllTasks()
        ])

        const taskData = taskStats.data
        const agentData = agentStats.data

        stats.value = {
          totalTasks: taskData.total || 0,
          runningTasks: taskData.running || 0,
          completedTasks: taskData.completed || 0,
          onlineAgents: agentData.online || 0
        }

        // Get recent tasks (last 5)
        recentTasks.value = tasksResponse.data
          .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
          .slice(0, 5)

        // Update charts
        await nextTick()
        updateTaskChart(taskData)
        updateAgentChart(agentData)

      } catch (error) {
        console.error('Error loading dashboard stats:', error)
      }
    }

    const updateTaskChart = (data) => {
      if (taskChart) {
        taskChart.destroy()
      }

      const ctx = taskChartRef.value.getContext('2d')
      taskChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
          labels: ['Pending', 'Running', 'Completed', 'Failed'],
          datasets: [{
            data: [
              data.pending || 0,
              data.running || 0,
              data.completed || 0,
              data.failed || 0
            ],
            backgroundColor: [
              '#E6A23C',
              '#409EFF',
              '#67C23A',
              '#F56C6C'
            ]
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              position: 'bottom'
            }
          }
        }
      })
    }

    const updateAgentChart = (data) => {
      if (agentChart) {
        agentChart.destroy()
      }

      const ctx = agentChartRef.value.getContext('2d')
      agentChart = new Chart(ctx, {
        type: 'pie',
        data: {
          labels: ['Online', 'Offline', 'Busy', 'Error'],
          datasets: [{
            data: [
              data.online || 0,
              data.offline || 0,
              data.busy || 0,
              data.error || 0
            ],
            backgroundColor: [
              '#67C23A',
              '#909399',
              '#E6A23C',
              '#F56C6C'
            ]
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              position: 'bottom'
            }
          }
        }
      })
    }

    const getStatusType = (status) => {
      const types = {
        'PENDING': 'warning',
        'RUNNING': 'primary',
        'COMPLETED': 'success',
        'FAILED': 'danger',
        'CANCELLED': 'info'
      }
      return types[status] || 'info'
    }

    onMounted(() => {
      loadStats()
      // Refresh stats every 30 seconds
      setInterval(loadStats, 30000)
    })

    return {
      stats,
      recentTasks,
      taskChartRef,
      agentChartRef,
      getStatusType
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
  position: relative;
}

.stat-content {
  padding: 20px;
}

.stat-number {
  font-size: 2.5rem;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 0.9rem;
  color: #666;
}

.stat-icon {
  position: absolute;
  top: 20px;
  right: 20px;
  font-size: 2rem;
  color: #ccc;
}

.stat-icon.running {
  color: #409EFF;
}

.stat-icon.online {
  color: #67C23A;
}

.stat-icon.completed {
  color: #67C23A;
}

.content-row {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  height: 300px;
  position: relative;
}
</style>