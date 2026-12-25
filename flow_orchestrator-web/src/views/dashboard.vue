<template>
  <div>
    <div class="page-head"><div><h2>工作台首页</h2><div class="sub">织流 · 流程编排运行总览</div></div>
      <el-button type="primary" @click="$router.push('/design/designer')">新建流程编排</el-button></div>
    <div class="cards">
      <div v-for="c in cards" :key="c.label" class="stat card" @click="$router.push(c.path)">
        <span>{{ c.label }}</span><b>{{ c.value }}</b><small>{{ c.hint }}</small>
      </div>
    </div>
    <div class="grid">
      <div class="card">
        <div class="sec-title">最近发起的实例 <el-button link type="primary" @click="$router.push('/monitor/instances')">查看全部</el-button></div>
        <el-table :data="data.recentInstances || []" size="small" v-loading="loading" empty-text="暂无实例">
          <el-table-column prop="title" label="实例标题" show-overflow-tooltip />
          <el-table-column prop="bizId" label="业务单据" width="150" />
          <el-table-column prop="starterId" label="发起人" width="90" />
          <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag size="small" :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
          <el-table-column prop="createTime" label="发起时间" width="160" />
        </el-table>
      </div>
      <div class="card">
        <div class="sec-title">快捷入口</div>
        <div class="quick">
          <div v-for="q in quicks" :key="q.path" @click="$router.push(q.path)"><b>{{ q.title }}</b><span>{{ q.desc }}</span></div>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup>
import { computed, onMounted, ref } from 'vue'
import { flowApi } from '../api/flow'
import { statusLabel, statusType } from '../config/enums'

const data = ref({})
const loading = ref(false)
const cards = computed(() => [
  { label: '运行中实例', value: data.value.running ?? '-', hint: '当前在途流程', path: '/monitor/instances' },
  { label: '我的待办', value: data.value.pendingTasks ?? '-', hint: '待处理审批任务', path: '/work/todo' },
  { label: '已办结实例', value: data.value.completed ?? '-', hint: '累计完成流程', path: '/work/done' },
  { label: '驳回率', value: (data.value.rejectRate ?? '-') + '%', hint: '实时口径统计', path: '/gov/metrics' }
])
const quicks = [
  { title: 'BPMN 流程设计器', desc: '拖拽编排并校验发布', path: '/design/designer' },
  { title: '发起采购合同审批', desc: '幂等发起并跟踪实例', path: '/work/started' },
  { title: '8 项引擎对账', desc: '一键核对业务与引擎', path: '/gov/reconcile' },
  { title: 'HTTP 连接器配置', desc: '配置外部服务任务', path: '/integrate/http' }
]
onMounted(async () => { loading.value = true; try { data.value = await flowApi.dashboard() } finally { loading.value = false } })
</script>
<style scoped>
.cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; margin-bottom: 16px; }
.stat { cursor: pointer; }
.stat span { color: var(--flow-ink-2); font-size: 12px; }
.stat b { display: block; font-size: 28px; margin: 6px 0 2px; color: var(--flow-primary); }
.stat small { color: var(--flow-ink-3); font-size: 11px; }
.grid { display: grid; grid-template-columns: 1.6fr 1fr; gap: 14px; }
.sec-title { font-weight: 650; margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center; }
.quick div { padding: 11px 12px; border: 1px solid var(--flow-line); border-radius: 6px; margin-bottom: 8px; cursor: pointer; }
.quick div:hover { border-color: var(--flow-primary); background: #E6F2F3; }
.quick b { display: block; font-size: 13px; }
.quick span { color: var(--flow-ink-3); font-size: 11px; }
</style>
