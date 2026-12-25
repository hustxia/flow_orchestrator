import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({ baseURL: '/api', timeout: 15000 })
http.interceptors.request.use(cfg => {
  const token = localStorage.getItem('flow_token')
  if (token) cfg.headers.Authorization = 'Bearer ' + token
  return cfg
})
http.interceptors.response.use(res => {
  const body = res.data
  if (!body || body.code !== 200) {
    ElMessage.error((body && body.msg) || '请求失败')
    return Promise.reject(body)
  }
  return body.data
}, err => {
  ElMessage.error(err.response?.data?.msg || err.message || '网络异常')
  return Promise.reject(err)
})

const post = (url, data = {}) => http.post(url, data)
const get = (url, params) => http.get(url, { params })
const put = (url, data) => http.put(url, data)
const del = (url) => http.delete(url)

export const flowApi = {
  login: (username, password) => post('/auth/login', { username, password }),
  categories: () => get('/wf/categories'),
  pageDefinitions: (q) => post('/wf/definitions/page', q),
  createDefinition: (d) => post('/wf/definitions', d),
  updateDefinition: (id, d) => put(`/wf/definitions/${id}`, d),
  deleteDefinition: (id) => del(`/wf/definitions/${id}`),
  versions: (defId) => get(`/wf/definitions/${defId}/versions`),
  saveVersion: (d) => post('/wf/versions', d),
  validateVersion: (d) => post('/wf/versions/validate', d),
  publishVersion: (id, changeNote) => post(`/wf/versions/${id}/publish`, { changeNote }),
  saveNodes: (id, nodes) => post(`/wf/versions/${id}/nodes`, nodes),
  nodeConfigs: (id) => get(`/wf/versions/${id}/nodes`),
  pageForms: (q) => post('/wf/forms/page', q),
  createForm: (d) => post('/wf/forms', d),
  formFields: (id) => get(`/wf/forms/${id}/fields`),
  saveFormFields: (id, fields) => post(`/wf/forms/${id}/fields`, fields),
  startInstance: (d) => post('/wf/instances/start', d),
  pageInstances: (q) => post('/wf/instances/page', q),
  instanceDetail: (id) => get(`/wf/instances/${id}`),
  instanceTrace: (id) => get(`/wf/instances/${id}/trace`),
  withdrawInstance: (id, d) => post(`/wf/instances/${id}/withdraw`, d),
  pageTasks: (type, q) => post(`/wf/tasks/${type}`, q),
  completeTask: (id, d) => post(`/wf/tasks/${id}/complete`, d),
  rejectTask: (id, d) => post(`/wf/tasks/${id}/reject`, d),
  transferTask: (id, d) => post(`/wf/tasks/${id}/transfer`, d),
  addSignTask: (id, d) => post(`/wf/tasks/${id}/add-sign`, d),
  commentTask: (id, d) => post(`/wf/tasks/${id}/comment`, d),
  pageConnectors: (q) => post('/wf/connectors/page', q),
  pageConfigs: (q) => post('/wf/connector-configs/page', q),
  pageExecutions: (q) => post('/wf/service-executions/page', q),
  callback: (token, d) => post(`/wf/callbacks/${token}`, d),
  pageMatrices: (q) => post('/wf/matrices/page', q),
  pageRoutingRules: (q) => post('/wf/routing-rules/page', q),
  pageConditionRules: (q) => post('/wf/condition-rules/page', q),
  pageSlaPolicies: (q) => post('/wf/sla/policies/page', q),
  slaBreaches: () => get('/wf/sla/breaches'),
  runSlaScan: () => post('/wf/sla/scan'),
  notificationTemplates: () => get('/wf/notifications/templates'),
  notificationLogs: () => get('/wf/notifications/logs'),
  audits: (instanceId) => get('/wf/audit', instanceId ? { instanceId } : undefined),
  metrics: () => get('/wf/metrics'),
  grants: () => get('/wf/grants'),
  delegations: () => get('/wf/delegations'),
  reconcileRun: () => post('/wf/reconcile/run'),
  reconcileBatches: () => get('/wf/reconcile/batches'),
  errorRetries: () => post('/wf/error-retry/page', { pageNum: 1, pageSize: 100 }),
  subscriptions: () => post('/wf/webhook-subscriptions/page', { pageNum: 1, pageSize: 100 }),
  messageEvents: () => post('/wf/message-events/page', { pageNum: 1, pageSize: 100 }),
  dashboard: () => get('/wf/dashboard')
}
