<template>
  <div class="results">
    <div class="page-header">
      <h2>Test Results</h2>
      <el-button type="primary" @click="loadResults">
        <el-icon><Refresh /></el-icon>
        Refresh
      </el-button>
    </div>

    <!-- Results Statistics -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ stats.total }}</div>
            <div class="stat-label">Total Results</div>
          </div>
          <el-icon class="stat-icon"><DataAnalysis /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ stats.pass }}</div>
            <div class="stat-label">Passed</div>
          </div>
          <el-icon class="stat-icon pass"><CircleCheck /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ stats.fail }}</div>
            <div class="stat-label">Failed</div>
          </div>
          <el-icon class="stat-icon fail"><CircleClose /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ calculatePassRate() }}%</div>
            <div class="stat-label">Pass Rate</div>
          </div>
          <el-icon class="stat-icon"><TrendCharts /></el-icon>
        </el-card>
      </el-col>
    </el-row>

    <!-- Filters -->
    <el-card class="filter-card">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-select v-model="filters.status" placeholder="Status" clearable>
            <el-option label="All" value="" />
            <el-option label="Pass" value="PASS" />
            <el-option label="Fail" value="FAIL" />
            <el-option label="Error" value="ERROR" />
            <el-option label="In Progress" value="IN_PROGRESS" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-input v-model="filters.taskId" placeholder="Task ID" clearable />
        </el-col>
        <el-col :span="6">
          <el-input v-model="filters.agentId" placeholder="Agent ID" clearable />
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="loadResults">Search</el-button>
          <el-button @click="resetFilters">Reset</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- Results Table -->
    <el-card>
      <el-table :data="results" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="Result ID" width="250" />
        <el-table-column prop="taskId" label="Task ID" width="250" />
        <el-table-column prop="agentId" label="Agent ID" width="250" />
        <el-table-column prop="status" label="Status" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Summary" min-width="200">
          <template #default="scope">
            <div v-if="scope.row.summary">
              <div v-if="scope.row.summary.status">Status: {{ scope.row.summary.status }}</div>
              <div v-if="scope.row.summary.message" class="summary-message">
                {{ scope.row.summary.message }}
              </div>
            </div>
            <span v-else class="text-muted">No summary available</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="Created" width="160">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="200">
          <template #default="scope">
            <el-button size="small" @click="viewResult(scope.row)">View</el-button>
            <el-button
              size="small"
              type="primary"
              @click="downloadResult(scope.row)"
              :disabled="!scope.row.details"
            >
              Download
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
          @size-change="loadResults"
          @current-change="loadResults"
        />
      </div>
    </el-card>

    <!-- Result Details Dialog -->
    <el-dialog v-model="showDetailsDialog" title="Test Result Details" width="900px">
      <el-descriptions v-if="selectedResult" :column="2" border>
        <el-descriptions-item label="Result ID">{{ selectedResult.id }}</el-descriptions-item>
        <el-descriptions-item label="Task ID">{{ selectedResult.taskId }}</el-descriptions-item>
        <el-descriptions-item label="Agent ID">{{ selectedResult.agentId }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getStatusType(selectedResult.status)">{{ selectedResult.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Created At">{{ formatDate(selectedResult.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="Updated At">{{ formatDate(selectedResult.updatedAt) }}</el-descriptions-item>
      </el-descriptions>

      <div v-if="selectedResult?.summary" class="result-section">
        <h4>Test Summary</h4>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="Status">{{ selectedResult.summary.status }}</el-descriptions-item>
          <el-descriptions-item label="Message">{{ selectedResult.summary.message || 'N/A' }}</el-descriptions-item>
          <el-descriptions-item v-if="selectedResult.summary.completedAt" label="Completed At">
            {{ formatDate(selectedResult.summary.completedAt) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <div v-if="selectedResult?.details" class="result-section">
        <h4>Test Details</h4>
        <pre class="json-content">{{ JSON.stringify(selectedResult.details, null, 2) }}</pre>
      </div>

      <div v-if="selectedResult?.artifacts" class="result-section">
        <h4>Test Artifacts</h4>
        <div v-if="Array.isArray(selectedResult.artifacts)">
          <el-tag v-for="artifact in selectedResult.artifacts" :key="artifact" class="artifact-tag">
            {{ artifact }}
          </el-tag>
        </div>
        <pre v-else class="json-content">{{ JSON.stringify(selectedResult.artifacts, null, 2) }}</pre>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, DataAnalysis, CircleCheck, CircleClose, TrendCharts } from '@element-plus/icons-vue'
import { taskApi } from '../services/api'

export default {
  name: 'Results',
  components: {
    Refresh,
    DataAnalysis,
    CircleCheck,
    CircleClose,
    TrendCharts
  },
  setup() {
    const loading = ref(false)
    const results = ref([])
    const stats = ref({
      total: 0,
      pass: 0,
      fail: 0,
      error: 0
    })
    const showDetailsDialog = ref(false)
    const selectedResult = ref(null)

    const filters = reactive({
      status: '',
      taskId: '',
      agentId: ''
    })

    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    // Mock data for MVP - in a real implementation, this would come from a results API
    const mockResults = [
      {
        id: 'result-001',
        taskId: 'task-001',
        agentId: 'agent-001',
        status: 'PASS',
        summary: {
          status: 'PASS',
          message: 'All test cases executed successfully',
          completedAt: new Date().toISOString()
        },
        details: {
          testCases: [
            { name: 'TC001', status: 'PASS', duration: 120 },
            { name: 'TC002', status: 'PASS', duration: 95 },
            { name: 'TC003', status: 'PASS', duration: 150 }
          ],
          totalDuration: 365,
          environment: 'HIL-Bench-01'
        },
        artifacts: ['test_report.pdf', 'logs.zip'],
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      },
      {
        id: 'result-002',
        taskId: 'task-002',
        agentId: 'agent-002',
        status: 'FAIL',
        summary: {
          status: 'FAIL',
          message: 'Test case TC005 failed: Timeout error',
          completedAt: new Date().toISOString()
        },
        details: {
          testCases: [
            { name: 'TC004', status: 'PASS', duration: 80 },
            { name: 'TC005', status: 'FAIL', duration: 300, error: 'Timeout' },
            { name: 'TC006', status: 'SKIP', duration: 0 }
          ],
          totalDuration: 380,
          environment: 'HIL-Bench-02'
        },
        artifacts: ['error_report.pdf', 'logs.zip'],
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      }
    ]

    const loadResults = async () => {
      loading.value = true
      try {
        // For MVP, use mock data. In a real implementation, this would be:
        // const response = await resultsApi.getAllResults()
        let filteredResults = mockResults

        // Apply filters
        if (filters.status) {
          filteredResults = filteredResults.filter(result => result.status === filters.status)
        }
        if (filters.taskId) {
          filteredResults = filteredResults.filter(result =>
            result.taskId.toLowerCase().includes(filters.taskId.toLowerCase())
          )
        }
        if (filters.agentId) {
          filteredResults = filteredResults.filter(result =>
            result.agentId.toLowerCase().includes(filters.agentId.toLowerCase())
          )
        }

        pagination.total = filteredResults.length

        // Apply pagination
        const start = (pagination.currentPage - 1) * pagination.pageSize
        const end = start + pagination.pageSize
        results.value = filteredResults.slice(start, end)

        // Calculate stats
        stats.value = {
          total: mockResults.length,
          pass: mockResults.filter(r => r.status === 'PASS').length,
          fail: mockResults.filter(r => r.status === 'FAIL').length,
          error: mockResults.filter(r => r.status === 'ERROR').length
        }

      } catch (error) {
        ElMessage.error('Failed to load results')
        console.error('Error loading results:', error)
      } finally {
        loading.value = false
      }
    }

    const viewResult = (result) => {
      selectedResult.value = result
      showDetailsDialog.value = true
    }

    const downloadResult = (result) => {
      if (!result.details) {
        ElMessage.warning('No details available for download')
        return
      }

      try {
        const dataStr = JSON.stringify(result, null, 2)
        const dataBlob = new Blob([dataStr], { type: 'application/json' })
        const url = URL.createObjectURL(dataBlob)
        const link = document.createElement('a')
        link.href = url
        link.download = `test-result-${result.id}.json`
        link.click()
        URL.revokeObjectURL(url)

        ElMessage.success('Result downloaded successfully')
      } catch (error) {
        ElMessage.error('Failed to download result')
        console.error('Error downloading result:', error)
      }
    }

    const resetFilters = () => {
      filters.status = ''
      filters.taskId = ''
      filters.agentId = ''
      pagination.currentPage = 1
      loadResults()
    }

    const calculatePassRate = () => {
      if (stats.value.total === 0) return 0
      return Math.round((stats.value.pass / stats.value.total) * 100)
    }

    const getStatusType = (status) => {
      const types = {
        'PASS': 'success',
        'FAIL': 'danger',
        'ERROR': 'danger',
        'IN_PROGRESS': 'warning'
      }
      return types[status] || 'info'
    }

    const formatDate = (dateString) => {
      if (!dateString) return 'N/A'
      return new Date(dateString).toLocaleString()
    }

    onMounted(() => {
      loadResults()
    })

    return {
      loading,
      results,
      stats,
      filters,
      pagination,
      showDetailsDialog,
      selectedResult,
      loadResults,
      viewResult,
      downloadResult,
      resetFilters,
      calculatePassRate,
      getStatusType,
      formatDate
    }
  }
}
</script>

<style scoped>
.results {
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

.stat-icon.pass {
  color: #67C23A;
}

.stat-icon.fail {
  color: #F56C6C;
}

.filter-card {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}

.result-section {
  margin-top: 20px;
}

.result-section h4 {
  margin-bottom: 10px;
  color: #409EFF;
}

.json-content {
  background-color: #f5f5f5;
  padding: 10px;
  border-radius: 4px;
  font-size: 12px;
  max-height: 300px;
  overflow-y: auto;
}

.artifact-tag {
  margin-right: 8px;
  margin-bottom: 8px;
}

.summary-message {
  font-size: 0.9em;
  color: #666;
  margin-top: 4px;
}

.text-muted {
  color: #999;
}
</style>