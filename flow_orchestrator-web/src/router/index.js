import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/index.vue'

const designer = () => import('../views/designer/Designer.vue')
const definitions = () => import('../views/designer/Definitions.vue')
const forms = () => import('../views/designer/Forms.vue')
const versions = () => import('../views/designer/Versions.vue')
const todo = () => import('../views/work/Todo.vue')
const started = () => import('../views/work/Started.vue')
const simpleTable = () => import('../views/common/SimpleTable.vue')
const instances = () => import('../views/monitor/Instances.vue')
const trace = () => import('../views/monitor/Trace.vue')
const sla = () => import('../views/monitor/Sla.vue')
const connectors = () => import('../views/integrate/Connectors.vue')
const callbacks = () => import('../views/integrate/Callbacks.vue')
const matrices = () => import('../views/rules/Matrices.vue')
const rules = () => import('../views/rules/Rules.vue')
const notifications = () => import('../views/rules/Notifications.vue')
const grants = () => import('../views/gov/Grants.vue')
const audits = () => import('../views/gov/Audits.vue')
const reconcile = () => import('../views/gov/Reconcile.vue')
const metrics = () => import('../views/gov/Metrics.vue')

export const GROUPS = [
  { id: 'design', name: '流程设计', desc: '编排 BPMN、表单与版本发布' },
  { id: 'work', name: '工作中心', desc: '发起、待办、已办与抄送' },
  { id: 'monitor', name: '流程监控', desc: '实例追踪、SLA 与异常重试' },
  { id: 'integrate', name: '集成配置', desc: '连接器、Webhook 与调用日志' },
  { id: 'rules', name: '规则中心', desc: '审批矩阵、路由与通知模板' },
  { id: 'gov', name: '系统治理', desc: '授权、审计、对账与指标' }
]

const routes = [
  { path: '/login', component: () => import('../views/login.vue'), meta: { title: '登录' } },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: () => import('../views/dashboard.vue'), meta: { title: '工作台首页', group: 'dashboard' } },
      // 流程设计 5
      { path: 'design/categories', component: definitions, meta: { title: '流程分类', group: 'design', tab: 'category' } },
      { path: 'design/definitions', component: definitions, meta: { title: '流程定义', group: 'design', tab: 'definition' } },
      { path: 'design/designer', component: designer, meta: { title: '流程设计器', group: 'design' } },
      { path: 'design/forms', component: forms, meta: { title: '表单设计器', group: 'design' } },
      { path: 'design/versions', component: versions, meta: { title: '版本管理与发布', group: 'design' } },
      // 工作中心 5
      { path: 'work/started', component: started, meta: { title: '我的发起', group: 'work' } },
      { path: 'work/todo', component: todo, meta: { title: '我的待办', group: 'work' } },
      { path: 'work/done', component: simpleTable, meta: { title: '我已处理', group: 'work', api: 'done', titleText: '我已处理' } },
      { path: 'work/cc', component: simpleTable, meta: { title: '抄送给我', group: 'work', api: 'cc', titleText: '抄送给我' } },
      { path: 'work/drafts', component: started, meta: { title: '草稿箱', group: 'work', tab: 'draft' } },
      // 流程监控 5
      { path: 'monitor/instances', component: instances, meta: { title: '实例列表', group: 'monitor' } },
      { path: 'monitor/trace', component: trace, meta: { title: '实例追踪', group: 'monitor' } },
      { path: 'monitor/duration', component: instances, meta: { title: '节点耗时', group: 'monitor', tab: 'duration' } },
      { path: 'monitor/sla', component: sla, meta: { title: 'SLA 超时', group: 'monitor' } },
      { path: 'monitor/retry', component: sla, meta: { title: '异常重试', group: 'monitor', tab: 'retry' } },
      // 集成配置 4
      { path: 'integrate/connectors', component: connectors, meta: { title: '连接器目录', group: 'integrate' } },
      { path: 'integrate/http', component: connectors, meta: { title: 'HTTP 配置', group: 'integrate', tab: 'http' } },
      { path: 'integrate/webhook', component: callbacks, meta: { title: 'Webhook 订阅', group: 'integrate', tab: 'webhook' } },
      { path: 'integrate/logs', component: callbacks, meta: { title: '调用日志', group: 'integrate', tab: 'logs' } },
      // 规则中心 4
      { path: 'rules/matrices', component: matrices, meta: { title: '审批矩阵', group: 'rules' } },
      { path: 'rules/routing', component: rules, meta: { title: '动态路由', group: 'rules', tab: 'routing' } },
      { path: 'rules/conditions', component: rules, meta: { title: '网关条件', group: 'rules', tab: 'conditions' } },
      { path: 'rules/notifications', component: notifications, meta: { title: '通知模板', group: 'rules' } },
      // 系统治理 6
      { path: 'gov/grants', component: grants, meta: { title: '流程授权', group: 'gov' } },
      { path: 'gov/delegations', component: grants, meta: { title: '委托代理', group: 'gov', tab: 'delegation' } },
      { path: 'gov/audit', component: audits, meta: { title: '操作审计', group: 'gov' } },
      { path: 'gov/reconcile', component: reconcile, meta: { title: '对账报告', group: 'gov' } },
      { path: 'gov/metrics', component: metrics, meta: { title: '指标看板', group: 'gov' } },
      { path: 'gov/notify-logs', component: notifications, meta: { title: '通知日志', group: 'gov', tab: 'logs' } }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })
router.beforeEach((to) => {
  if (to.path === '/login') return true
  if (!localStorage.getItem('flow_token')) return '/login'
  return true
})
export default router
