<template>
  <div>
    <div class="page-head"><div><h2>实例追踪</h2><div class="sub">BPMN 图按已完成 / 当前 / 驳回高亮，节点耗时与审计时间线</div></div>
      <el-select v-model="instanceId" placeholder="选择实例" style="width:320px" @change="load">
        <el-option v-for="i in instances" :key="i.id" :label="i.title + ' [' + statusLabel(i.status) + ']'" :value="i.id" />
      </el-select></div>
    <div v-if="data.instance" class="card">
      <div class="trace-hd"><b>{{ data.instance.title }}</b>
        <el-tag size="small" :type="statusType(data.instance.status)">{{ statusLabel(data.instance.status) }}</el-tag>
        <span class="muted">实例 {{ data.instance.id }} · 版本 {{ data.instance.processVersionId }} · 引擎 {{ data.instance.activitiInstanceId }}</span></div>
      <svg viewBox="0 0 900 220" class="trace-svg">
        <defs><marker id="tarr" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#8C9A9E"/></marker></defs>
        <template v-for="(n, i) in traceNodes" :key="n.id">
          <line v-if="i < traceNodes.length - 1" :x1="n.x + 140" y1="110" :x2="traceNodes[i+1].x" y2="110" stroke="#8C9A9E" stroke-width="1.8" marker-end="url(#tarr)" />
          <rect :x="n.x" y="70" width="140" height="80" rx="10" :fill="fillOf(n.state)" :stroke="strokeOf(n.state)" stroke-width="2" />
          <text :x="n.x + 70" y="104" text-anchor="middle" font-size="12" font-weight="650" fill="#1C2A2E">{{ n.label }}</text>
          <text :x="n.x + 70" y="126" text-anchor="middle" font-size="10" fill="#5D6C70">{{ stateLabel(n.state) }}</text>
        </template>
      </svg>
      <div class="grid">
        <div><div class="sec-t">审计时间线</div>
          <el-timeline v-if="data.audits?.length"><el-timeline-item v-for="a in data.audits" :key="a.id" :timestamp="a.actionTime" placement="top">
            {{ a.actionType }} · {{ a.operatorId }} <span class="muted">{{ a.traceId }}</span></el-timeline-item></el-timeline>
          <div v-else class="muted">暂无审计记录</div>
        </div>
        <div><div class="sec-t">变量快照</div>
          <el-table :data="data.variables || []" size="small"><el-table-column prop="varKey" label="变量键" /><el-table-column prop="valueText" label="值" /></el-table>
        </div>
      </div>
    </div>
    <el-empty v-else description="请选择一个流程实例" />
  </div>
</template>
<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { flowApi } from '../../api/flow'
import { statusLabel, statusType } from '../../config/enums'

const route = useRoute()
const instances = ref([]), instanceId = ref(null), data = ref({})
const traceNodes = computed(() => {
  const st = data.value.nodeStatus || {}
  const keys = ['start', 'deptApprove', 'erpBudgetCheck', 'financeApprove', 'end']
  const labels = { start: '发起', deptApprove: '部门经理审批', erpBudgetCheck: 'ERP预算校验', financeApprove: '财务总监审批', end: '结束' }
  return keys.map((k, i) => ({ id: k, label: labels[k], x: 20 + i * 175, state: st[k] || (k === 'start' ? 'DONE' : 'DONE') }))
})
function fillOf(s) { return s === 'CURRENT' ? '#E6F2F3' : s === 'REJECTED' ? '#FBECEC' : '#E8F5EE' }
function strokeOf(s) { return s === 'CURRENT' ? '#0E7C86' : s === 'REJECTED' ? '#C64949' : '#1F8A5B' }
function stateLabel(s) { return s === 'CURRENT' ? '当前节点' : s === 'REJECTED' ? '已驳回' : '已完成' }
async function load() {
  if (!instanceId.value) return
  data.value = await flowApi.instanceTrace(instanceId.value)
}
onMounted(async () => {
  instances.value = (await flowApi.pageInstances({ pageNum: 1, pageSize: 100 })).records
  instanceId.value = Number(route.query.id) || instances.value[0]?.id || null
  await load()
})
</script>
<style scoped>
.trace-hd { display: flex; align-items: center; gap: 10px; margin-bottom: 10px; }
.trace-svg { width: 100%; min-width: 820px; background: #FAF9F6; border: 1px solid var(--flow-line); border-radius: 6px; }
.grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-top: 16px; }
.sec-t { font-weight: 650; margin-bottom: 10px; }
</style>
