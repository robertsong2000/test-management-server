import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  timeout: 10000
})

// Request interceptor
api.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// Response interceptor
api.interceptors.response.use(
  response => {
    return response
  },
  error => {
    console.error('API Error:', error)
    return Promise.reject(error)
  }
)

// Task API
export const taskApi = {
  getAllTasks() {
    return api.get('/tasks')
  },
  getTaskById(id) {
    return api.get(`/tasks/${id}`)
  },
  createTask(task) {
    return api.post('/tasks', task)
  },
  updateTask(id, task) {
    return api.put(`/tasks/${id}`, task)
  },
  deleteTask(id) {
    return api.delete(`/tasks/${id}`)
  },
  cancelTask(id) {
    return api.post(`/tasks/${id}/cancel`)
  },
  getTaskStats() {
    return api.get('/tasks/stats')
  },
  getTasksByStatus(status) {
    return api.get(`/tasks/status/${status}`)
  },
  getPendingTasks() {
    return api.get('/tasks/pending')
  }
}

// Agent API
export const agentApi = {
  getAllAgents() {
    return api.get('/agents')
  },
  getAgentById(id) {
    return api.get(`/agents/${id}`)
  },
  createAgent(agent) {
    return api.post('/agents', agent)
  },
  updateAgent(id, agent) {
    return api.put(`/agents/${id}`, agent)
  },
  deleteAgent(id) {
    return api.delete(`/agents/${id}`)
  },
  heartbeat(id) {
    return api.post(`/agents/${id}/heartbeat`)
  },
  getAgentStats() {
    return api.get('/agents/stats')
  },
  getActiveAgents() {
    return api.get('/agents/active')
  }
}

export default api