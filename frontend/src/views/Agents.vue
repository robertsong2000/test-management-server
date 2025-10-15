<template>
  <div class="agents">
    <div class="page-header">
      <h2>Test Agents</h2>
      <el-button type="primary" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        Register Agent
      </el-button>
    </div>

    <!-- Agent Statistics -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ stats.total }}</div>
            <div class="stat-label">Total Agents</div>
          </div>
          <el-icon class="stat-icon"><Monitor /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ stats.online }}</div>
            <div class="stat-label">Online</div>
          </div>
          <el-icon class="stat-icon online"><Connection /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ stats.busy }}</div>
            <div class="stat-label">Busy</div>
          </div>
          <el-icon class="stat-icon busy"><Loading /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ stats.offline }}</div>
            <div class="stat-label">Offline</div>
          </div>
          <el-icon class="stat-icon offline"><CloseBold /></el-icon>
        </el-card>
      </el-col>
    </el-row>

    <!-- Filters -->
    <el-card class="filter-card">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-select v-model="filters.status" placeholder="Status" clearable>
            <el-option label="All" value="" />
            <el-option label="Online" value="ONLINE" />
            <el-option label="Offline" value="OFFLINE" />
            <el-option label="Busy" value="BUSY" />
            <el-option label="Error" value="ERROR" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-input v-model="filters.name" placeholder="Agent Name" clearable />
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="loadAgents">Search</el-button>
          <el-button @click="resetFilters">Reset</el-button>
        </el-col>
        <el-col :span="6" class="text-right">
          <el-button type="success" @click="refreshAgents" :loading="refreshing">
            <el-icon><Refresh /></el-icon>
            Refresh
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- Agents Table -->
    <el-card>
      <el-table :data="agents" v-loading="loading" style="width: 100%">
        <el-table-column prop="name" label="Agent Name" min-width="150" />
        <el-table-column prop="description" label="Description" min-width="200" />
        <el-table-column prop="status" label="Status" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Current Task" width="200">
          <template #default="scope">
            <div v-if="scope.row.currentTask">
              <div>{{ scope.row.currentTask.taskName }}</div>
              <small class="text-muted">Progress: {{ scope.row.currentTask.progress }}%</small>
            </div>
            <span v-else class="text-muted">Idle</span>
          </template>
        </el-table-column>
        <el-table-column prop="lastHeartbeat" label="Last Heartbeat" width="160">
          <template #default="scope">
            {{ formatDate(scope.row.lastHeartbeat) }}
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="200">
          <template #default="scope">
            <el-button size="small" @click="viewAgent(scope.row)">View</el-button>
            <el-button
              size="small"
              type="success"
              @click="sendHeartbeat(scope.row)"
              :disabled="scope.row.status === 'ONLINE'"
            >
              Heartbeat
            </el-button>
            <el-button
              size="small"
              type="danger"
              @click="deleteAgent(scope.row)"
            >
              Delete
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadAgents"
          @current-change="loadAgents"
        />
      </div>
    </el-card>

    <!-- Create Agent Dialog -->
    <el-dialog v-model="showCreateDialog" title="Register Test Agent" width="600px">
      <el-form :model="newAgent" :rules="agentRules" ref="agentFormRef" label-width="120px">
        <el-form-item label="Agent Name" prop="name">
          <el-input v-model="newAgent.name" />
        </el-form-item>
        <el-form-item label="Description" prop="description">
          <el-input v-model="newAgent.description" type="textarea" rows="3" />
        </el-form-item>
        <el-form-item label="Capabilities">
          <el-input v-model="newAgent.capabilitiesText" type="textarea" rows="4"
            placeholder="Enter agent capabilities in JSON format" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">Cancel</el-button>
        <el-button type="primary" @click="createAgent">Register</el-button>
      </template>
    </el-dialog>

    <!-- Agent Details Dialog -->
    <el-dialog v-model="showDetailsDialog" title="Agent Details" width="800px">
      <el-descriptions v-if="selectedAgent" :column="2" border>
        <el-descriptions-item label="Agent ID">{{ selectedAgent.id }}</el-descriptions-item>
        <el-descriptions-item label="Name">{{ selectedAgent.name }}</el-descriptions-item>
        <el-descriptions-item label="Description">{{ selectedAgent.description || 'N/A' }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getStatusType(selectedAgent.status)">{{ selectedAgent.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Last Heartbeat">{{ formatDate(selectedAgent.lastHeartbeat) }}</el-descriptions-item>
        <el-descriptions-item label="Created At">{{ formatDate(selectedAgent.createdAt) }}</el-descriptions-item>
      </el-descriptions>

      <div v-if="selectedAgent?.capabilities" class="agent-section">
        <h4>Capabilities</h4>
        <pre class="json-content">{{ JSON.stringify(selectedAgent.capabilities, null, 2) }}</pre>
      </div>

      <div v-if="selectedAgent?.currentTask" class="agent-section">
        <h4>Current Task</h4>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="Task ID">{{ selectedAgent.currentTask.taskId }}</el-descriptions-item>
          <el-descriptions-item label="Task Name">{{ selectedAgent.currentTask.taskName }}</el-descriptions-item>
          <el-descriptions-item label="Started At">{{ formatDate(selectedAgent.currentTask.startedAt) }}</el-descriptions-item>
          <el-descriptions-item label="Progress">{{ selectedAgent.currentTask.progress }}%</el-descriptions-item>
        </el-descriptions>
      </div>

      <div v-if="selectedAgent?.metrics" class="agent-section">
        <h4>Performance Metrics</h4>
        <pre class="json-content">{{ JSON.stringify(selectedAgent.metrics, null, 2) }}</pre>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Monitor, Connection, Loading, CloseBold, Refresh } from '@element-plus/icons-vue'
import { agentApi } from '../services/api'

export default {
  name: 'Agents',
  components: {
    Plus,
    Monitor,
    Connection,
    Loading,
    CloseBold,
    Refresh
  },
  setup() {
    const loading = ref(false)
    const refreshing = ref(false)
    const agents = ref([])
    const stats = ref({
      total: 0,
      online: 0,
      offline: 0,
      busy: 0,
      error: 0
    })
    const showCreateDialog = ref(false)
    const showDetailsDialog = ref(false)
    const selectedAgent = ref(null)
    const agentFormRef = ref(null)

    const filters = reactive({
      status: '',
      name: ''
    })

    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    const newAgent = reactive({
      name: '',
      description: '',
      capabilitiesText: ''
    })

    const agentRules = {
      name: [{ required: true, message: 'Please enter agent name', trigger: 'blur' }],
      description: [{ required: true, message: 'Please enter description', trigger: 'blur' }]
    }

    const loadAgents = async () => {
      loading.value = true
      try {
        const [agentsResponse, statsResponse] = await Promise.all([
          agentApi.getAllAgents(),
          agentApi.getAgentStats()
        ])

        let filteredAgents = agentsResponse.data

        // Apply filters
        if (filters.status) {
          filteredAgents = filteredAgents.filter(agent => agent.status === filters.status)
        }
        if (filters.name) {
          filteredAgents = filteredAgents.filter(agent =>
            agent.name.toLowerCase().includes(filters.name.toLowerCase())
          )
        }

        pagination.total = filteredAgents.length

        // Apply pagination
        const start = (pagination.currentPage - 1) * pagination.pageSize
        const end = start + pagination.pageSize
        agents.value = filteredAgents.slice(start, end)

        // Update stats
        stats.value = statsResponse.data

      } catch (error) {
        ElMessage.error('Failed to load agents')
        console.error('Error loading agents:', error)
      } finally {
        loading.value = false
      }
    }

    const loadStats = async () => {
      try {
        const response = await agentApi.getAgentStats()
        stats.value = response.data
      } catch (error) {
        console.error('Error loading agent stats:', error)
      }
    }

    const createAgent = async () => {
      if (!agentFormRef.value) return

      try {
        await agentFormRef.value.validate()

        const agentData = {
          name: newAgent.name,
          description: newAgent.description,
          status: 'OFFLINE'
        }

        // Parse capabilities if provided
        if (newAgent.capabilitiesText.trim()) {
          try {
            agentData.capabilities = JSON.parse(newAgent.capabilitiesText)
          } catch (e) {
            ElMessage.error('Invalid JSON format for capabilities')
            return
          }
        }

        await agentApi.createAgent(agentData)

        ElMessage.success('Agent registered successfully')
        showCreateDialog.value = false
        resetNewAgent()
        loadAgents()
        loadStats()

      } catch (error) {
        if (error.response?.data) {
          ElMessage.error(error.response.data.message || 'Failed to register agent')
        } else {
          ElMessage.error('Failed to register agent')
        }
        console.error('Error creating agent:', error)
      }
    }

    const sendHeartbeat = async (agent) => {
      try {
        await agentApi.heartbeat(agent.id)
        ElMessage.success('Heartbeat sent successfully')
        loadAgents()
        loadStats()
      } catch (error) {
        ElMessage.error('Failed to send heartbeat')
        console.error('Error sending heartbeat:', error)
      }
    }

    const deleteAgent = async (agent) => {
      try {
        await ElMessageBox.confirm(
          `Are you sure you want to delete agent "${agent.name}"?`,
          'Confirm Delete',
          {
            confirmButtonText: 'Delete',
            cancelButtonText: 'Cancel',
            type: 'warning'
          }
        )

        await agentApi.deleteAgent(agent.id)
        ElMessage.success('Agent deleted successfully')
        loadAgents()
        loadStats()

      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('Failed to delete agent')
          console.error('Error deleting agent:', error)
        }
      }
    }

    const viewAgent = (agent) => {
      selectedAgent.value = agent
      showDetailsDialog.value = true
    }

    const refreshAgents = async () => {
      refreshing.value = true
      try {
        await Promise.all([loadAgents(), loadStats()])
        ElMessage.success('Agents refreshed successfully')
      } catch (error) {
        ElMessage.error('Failed to refresh agents')
      } finally {
        refreshing.value = false
      }
    }

    const resetFilters = () => {
      filters.status = ''
      filters.name = ''
      pagination.currentPage = 1
      loadAgents()
    }

    const resetNewAgent = () => {
      newAgent.name = ''
      newAgent.description = ''
      newAgent.capabilitiesText = ''
    }

    const getStatusType = (status) => {
      const types = {
        'ONLINE': 'success',
        'OFFLINE': 'info',
        'BUSY': 'warning',
        'ERROR': 'danger'
      }
      return types[status] || 'info'
    }

    const formatDate = (dateString) => {
      if (!dateString) return 'N/A'
      return new Date(dateString).toLocaleString()
    }

    onMounted(() => {
      loadAgents()
      // Refresh agents every 30 seconds
      setInterval(() => {
        loadAgents()
        loadStats()
      }, 30000)
    })

    return {
      loading,
      refreshing,
      agents,
      stats,
      filters,
      pagination,
      newAgent,
      agentRules,
      showCreateDialog,
      showDetailsDialog,
      selectedAgent,
      agentFormRef,
      loadAgents,
      createAgent,
      sendHeartbeat,
      deleteAgent,
      viewAgent,
      refreshAgents,
      resetFilters,
      getStatusType,
      formatDate
    }
  }
}
</script>

<style scoped>
.agents {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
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

.stat-icon.online {
  color: #67C23A;
}

.stat-icon.busy {
  color: #E6A23C;
}

.stat-icon.offline {
  color: #909399;
}

.filter-card {
  margin-bottom: 20px;
}

.text-right {
  text-align: right;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}

.agent-section {
  margin-top: 20px;
}

.agent-section h4 {
  margin-bottom: 10px;
  color: #409EFF;
}

.json-content {
  background-color: #f5f5f5;
  padding: 10px;
  border-radius: 4px;
  font-size: 12px;
  max-height: 200px;
  overflow-y: auto;
}

.text-muted {
  color: #999;
}
</style>