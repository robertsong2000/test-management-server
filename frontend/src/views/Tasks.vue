<template>
  <div class="tasks">
    <div class="page-header">
      <h2>Test Tasks</h2>
      <el-button type="primary" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        Create Task
      </el-button>
    </div>

    <!-- Filters -->
    <el-card class="filter-card">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-select v-model="filters.status" placeholder="Status" clearable>
            <el-option label="All" value="" />
            <el-option label="Pending" value="PENDING" />
            <el-option label="Running" value="RUNNING" />
            <el-option label="Completed" value="COMPLETED" />
            <el-option label="Failed" value="FAILED" />
            <el-option label="Cancelled" value="CANCELLED" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-input v-model="filters.projectId" placeholder="Project ID" clearable />
        </el-col>
        <el-col :span="6">
          <el-input v-model="filters.testType" placeholder="Test Type" clearable />
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="loadTasks">Search</el-button>
          <el-button @click="resetFilters">Reset</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- Tasks Table -->
    <el-card>
      <el-table :data="tasks" v-loading="loading" style="width: 100%">
        <el-table-column prop="name" label="Task Name" min-width="150" />
        <el-table-column prop="projectId" label="Project ID" width="120" />
        <el-table-column prop="testType" label="Test Type" width="120" />
        <el-table-column prop="status" label="Status" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="Priority" width="80" />
        <el-table-column prop="createdBy" label="Created By" width="120" />
        <el-table-column prop="createdAt" label="Created" width="160">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="200">
          <template #default="scope">
            <el-button size="small" @click="viewTask(scope.row)">View</el-button>
            <el-button
              size="small"
              type="danger"
              @click="cancelTask(scope.row)"
              :disabled="scope.row.status === 'COMPLETED' || scope.row.status === 'CANCELLED'"
            >
              Cancel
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
          @size-change="loadTasks"
          @current-change="loadTasks"
        />
      </div>
    </el-card>

    <!-- Create Task Dialog -->
    <el-dialog v-model="showCreateDialog" title="Create Test Task" width="600px">
      <el-form :model="newTask" :rules="taskRules" ref="taskFormRef" label-width="120px">
        <el-form-item label="Task Name" prop="name">
          <el-input v-model="newTask.name" />
        </el-form-item>
        <el-form-item label="Description" prop="description">
          <el-input v-model="newTask.description" type="textarea" rows="3" />
        </el-form-item>
        <el-form-item label="Project ID" prop="projectId">
          <el-input v-model="newTask.projectId" />
        </el-form-item>
        <el-form-item label="Test Type" prop="testType">
          <el-select v-model="newTask.testType" placeholder="Select test type">
            <el-option label="Unit Test" value="UNIT_TEST" />
            <el-option label="Integration Test" value="INTEGRATION_TEST" />
            <el-option label="System Test" value="SYSTEM_TEST" />
            <el-option label="HIL Test" value="HIL_TEST" />
            <el-option label="Regression Test" value="REGRESSION_TEST" />
          </el-select>
        </el-form-item>
        <el-form-item label="Priority" prop="priority">
          <el-input-number v-model="newTask.priority" :min="0" :max="10" />
        </el-form-item>
        <el-form-item label="Created By" prop="createdBy">
          <el-input v-model="newTask.createdBy" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">Cancel</el-button>
        <el-button type="primary" @click="createTask">Create</el-button>
      </template>
    </el-dialog>

    <!-- Task Details Dialog -->
    <el-dialog v-model="showDetailsDialog" title="Task Details" width="800px">
      <el-descriptions v-if="selectedTask" :column="2" border>
        <el-descriptions-item label="Task ID">{{ selectedTask.id }}</el-descriptions-item>
        <el-descriptions-item label="Name">{{ selectedTask.name }}</el-descriptions-item>
        <el-descriptions-item label="Description">{{ selectedTask.description || 'N/A' }}</el-descriptions-item>
        <el-descriptions-item label="Project ID">{{ selectedTask.projectId }}</el-descriptions-item>
        <el-descriptions-item label="Test Type">{{ selectedTask.testType }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="getStatusType(selectedTask.status)">{{ selectedTask.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Priority">{{ selectedTask.priority }}</el-descriptions-item>
        <el-descriptions-item label="Created By">{{ selectedTask.createdBy }}</el-descriptions-item>
        <el-descriptions-item label="Created At">{{ formatDate(selectedTask.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="Updated At">{{ formatDate(selectedTask.updatedAt) }}</el-descriptions-item>
      </el-descriptions>

      <div v-if="selectedTask?.assignment" class="task-section">
        <h4>Assignment Information</h4>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="Agent ID">{{ selectedTask.assignment.agentId || 'N/A' }}</el-descriptions-item>
          <el-descriptions-item label="Agent Name">{{ selectedTask.assignment.agentName || 'N/A' }}</el-descriptions-item>
          <el-descriptions-item label="Assigned At">{{ formatDate(selectedTask.assignment.assignedAt) }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div v-if="selectedTask?.result" class="task-section">
        <h4>Test Results</h4>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="Status">{{ selectedTask.result.status }}</el-descriptions-item>
          <el-descriptions-item label="Message">{{ selectedTask.result.message || 'N/A' }}</el-descriptions-item>
          <el-descriptions-item label="Completed At">{{ formatDate(selectedTask.result.completedAt) }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { taskApi } from '../services/api'

export default {
  name: 'Tasks',
  components: {
    Plus
  },
  setup() {
    const loading = ref(false)
    const tasks = ref([])
    const showCreateDialog = ref(false)
    const showDetailsDialog = ref(false)
    const selectedTask = ref(null)
    const taskFormRef = ref(null)

    const filters = reactive({
      status: '',
      projectId: '',
      testType: ''
    })

    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    const newTask = reactive({
      name: '',
      description: '',
      projectId: '',
      testType: '',
      priority: 0,
      createdBy: 'user' // Default user
    })

    const taskRules = {
      name: [{ required: true, message: 'Please enter task name', trigger: 'blur' }],
      projectId: [{ required: true, message: 'Please enter project ID', trigger: 'blur' }],
      testType: [{ required: true, message: 'Please select test type', trigger: 'change' }],
      createdBy: [{ required: true, message: 'Please enter creator', trigger: 'blur' }]
    }

    const loadTasks = async () => {
      loading.value = true
      try {
        const response = await taskApi.getAllTasks()
        let filteredTasks = response.data

        // Apply filters
        if (filters.status) {
          filteredTasks = filteredTasks.filter(task => task.status === filters.status)
        }
        if (filters.projectId) {
          filteredTasks = filteredTasks.filter(task => task.projectId.includes(filters.projectId))
        }
        if (filters.testType) {
          filteredTasks = filteredTasks.filter(task => task.testType.includes(filters.testType))
        }

        pagination.total = filteredTasks.length

        // Apply pagination
        const start = (pagination.currentPage - 1) * pagination.pageSize
        const end = start + pagination.pageSize
        tasks.value = filteredTasks.slice(start, end)

      } catch (error) {
        ElMessage.error('Failed to load tasks')
        console.error('Error loading tasks:', error)
      } finally {
        loading.value = false
      }
    }

    const createTask = async () => {
      if (!taskFormRef.value) return

      try {
        await taskFormRef.value.validate()
        await taskApi.createTask(newTask)

        ElMessage.success('Task created successfully')
        showCreateDialog.value = false
        resetNewTask()
        loadTasks()

      } catch (error) {
        if (error.response?.data) {
          ElMessage.error(error.response.data.message || 'Failed to create task')
        } else {
          ElMessage.error('Failed to create task')
        }
        console.error('Error creating task:', error)
      }
    }

    const cancelTask = async (task) => {
      try {
        await ElMessageBox.confirm(
          `Are you sure you want to cancel task "${task.name}"?`,
          'Confirm Cancel',
          {
            confirmButtonText: 'Cancel Task',
            cancelButtonText: 'No',
            type: 'warning'
          }
        )

        await taskApi.cancelTask(task.id)
        ElMessage.success('Task cancelled successfully')
        loadTasks()

      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('Failed to cancel task')
          console.error('Error cancelling task:', error)
        }
      }
    }

    const viewTask = (task) => {
      selectedTask.value = task
      showDetailsDialog.value = true
    }

    const resetFilters = () => {
      filters.status = ''
      filters.projectId = ''
      filters.testType = ''
      pagination.currentPage = 1
      loadTasks()
    }

    const resetNewTask = () => {
      newTask.name = ''
      newTask.description = ''
      newTask.projectId = ''
      newTask.testType = ''
      newTask.priority = 0
      newTask.createdBy = 'user'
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

    const formatDate = (dateString) => {
      if (!dateString) return 'N/A'
      return new Date(dateString).toLocaleString()
    }

    onMounted(() => {
      loadTasks()
    })

    return {
      loading,
      tasks,
      filters,
      pagination,
      newTask,
      taskRules,
      showCreateDialog,
      showDetailsDialog,
      selectedTask,
      taskFormRef,
      loadTasks,
      createTask,
      cancelTask,
      viewTask,
      resetFilters,
      getStatusType,
      formatDate
    }
  }
}
</script>

<style scoped>
.tasks {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}

.task-section {
  margin-top: 20px;
}

.task-section h4 {
  margin-bottom: 10px;
  color: #409EFF;
}
</style>