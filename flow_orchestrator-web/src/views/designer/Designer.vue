<template>
  <div>
    <div class="page-head"><div><h2>流程设计器</h2><div class="sub">BPMN 2.0 可视化编排 · 节点扩展配置 · 发布前 7 项校验</div></div>
      <div><el-select v-model="defId" placeholder="选择流程定义" style="width:200px" @change="loadVersions">
        <el-option v-for="d in definitions" :key="d.id" :label="d.processName" :value="d.id" />
      </el-select>
      <el-button type="primary" style="margin-left:8px" @click="validate">发布前校验</el-button>
      <el-button type="success" :disabled="!versionId" @click="publish">发布版本</el-button></div></div>
    <div class="designer">
      <div class="palette">
        <div class="pal-title">BPMN 组件库</div>
        <div v-for="n in palette" :key="n.type" class="pal-item" @click="addNode(n)"><span class="pal-icon">{{ n.icon }}</span>{{ n.label }}</div>
        <div class="pal-tip">点击节点在右侧配置审批策略、会签比例、SLA 与字段权限；节点配置与 BPMN 通过 bpmn_node_id 对齐。</div>
      </div>
      <div class="canvas">
        <div class="canvas-hd">proc_contract · v1 <span class="muted">版本发布即不可变，在途实例锁定原版本</span></div>
        <svg viewBox="0 0 900 360" class="bpmn-svg">
          <defs><marker id="arr" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#8C9A9E"/></marker></defs>
          <template v-for="(n, i) in nodes" :key="n.id">
            <line v-if="i < nodes.length - 1" :x1="n.x + n.w" y1="170" :x2="nodes[i+1].x" y2="170" stroke="#8C9A9E" stroke-width="1.8" marker-end="url(#arr)" />
            <g :class="{ selected: selectedId === n.id }" @click="selectedId = n.id" style="cursor:pointer">
              <rect v-if="n.type === 'USER_TASK'" :x="n.x" y="130" :width="n.w" height="80" rx="10" :fill="selectedId === n.id ? '#E6F2F3' : '#FFF'" :stroke="selectedId === n.id ? '#0E7C86' : '#B8C4C4'" stroke-width="2" />
              <rect v-else-if="n.type === 'SERVICE_TASK'" :x="n.x" y="130" :width="n.w" height="80" rx="10" fill="#FDF3E7" stroke="#C88A3B" stroke-width="2" />
              <circle v-else :cx="n.x + n.w/2" cy="170" r="26" :fill="n.type === 'START_EVENT' ? '#E8F5EE' : '#FBECEC'" :stroke="n.type === 'START_EVENT' ? '#1F8A5B' : '#C64949'" stroke-width="2" />
              <text :x="n.x + n.w/2" y="166" text-anchor="middle" font-size="12" font-weight="650" fill="#1C2A2E">{{ n.label }}</text>
              <text :x="n.x + n.w/2" y="185" text-anchor="middle" font-size="10" fill="#8C9A9E">{{ n.id }}</text>
            </g>
          </template>
        </svg>
      </div>
      <div class="inspector">
        <div class="insp-hd">节点属性配置</div>
        <div v-if="current" class="insp-body">
          <div class="field"><label>节点ID</label><el-input :model-value="current.id" size="small" disabled /></div>
          <div class="field"><label>节点名称</label><el-input v-model="current.label" size="small" /></div>
          <div class="field"><label>审批人策略</label><el-select v-model="curCfg.assigneeStrategy" size="small" style="width:100%">
            <el-option label="按角色/组织组" value="GROUP" /><el-option label="指定用户" value="USER" /><el-option label="表达式" value="EXPRESSION" />
          </el-select></div>
          <div class="field"><label>候选组 / 连接器</label><el-input v-model="curCfg.candidateExpr" size="small" placeholder="如 ROLE_DEPT_MANAGER" /></div>
          <div class="field"><label>会签通过比例(%)</label><el-input-number v-model="curCfg.signRatio" :min="0" :max="100" size="small" style="width:100%" /></div>
          <div class="field"><label>SLA 超时(分钟)</label><el-input-number v-model="curCfg.timeoutMinutes" :min="1" size="small" style="width:100%" /></div>
          <div class="field"><label>驳回目标节点</label><el-input v-model="curCfg.rejectTargetNode" size="small" placeholder="如 start" /></div>
          <el-button size="small" type="primary" style="width:100%" @click="saveNodeConfig">保存节点配置</el-button>
        </div>
        <div v-else class="muted" style="padding:16px">点击画布节点查看属性</div>
      </div>
    </div>
    <el-dialog v-model="reportVisible" title="发布前校验报告（7 项）" width="560px">
      <div class="report-item" v-for="it in report.items" :key="it.name">
        <el-tag size="small" :type="it.pass ? 'success' : 'danger'">{{ it.pass ? '通过' : '不通过' }}</el-tag>
        <b>{{ it.name }}</b><span class="muted">{{ it.message }}</span>
      </div>
      <div class="muted" style="margin-top:12px">版本发布后不可修改；新版本只影响新发起的实例。</div>
      <template #footer><el-button @click="reportVisible=false">关闭</el-button><el-button v-if="report.allPass" type="success" @click="publish">确认发布</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { flowApi } from '../../api/flow'

const route = useRoute()
const definitions = ref([]), versions = ref([]), defId = ref(null), versionId = ref(null)
const reportVisible = ref(false), report = ref({ items: [] })
const palette = [
  { type: 'USER_TASK', label: '用户审批任务', icon: '⧉' },
  { type: 'SERVICE_TASK', label: '服务任务(HTTP)', icon: '⚙' },
  { type: 'EXCLUSIVE_GATEWAY', label: '条件网关', icon: '◇' }
]
const nodes = ref([
  { id: 'start', label: '发起', type: 'START_EVENT', x: 20, w: 56 },
  { id: 'deptApprove', label: '部门经理审批', type: 'USER_TASK', x: 130, w: 140 },
  { id: 'erpBudgetCheck', label: 'ERP预算校验', type: 'SERVICE_TASK', x: 330, w: 140 },
  { id: 'financeApprove', label: '财务总监审批', type: 'USER_TASK', x: 530, w: 140 },
  { id: 'end', label: '结束', type: 'END_EVENT', x: 750, w: 56 }
])
const selectedId = ref('deptApprove')
const curCfg = reactive({ assigneeStrategy: 'GROUP', candidateExpr: 'ROLE_DEPT_MANAGER', signRatio: 100, timeoutMinutes: 120, rejectTargetNode: 'start' })
const current = computed(() => nodes.value.find(n => n.id === selectedId.value))

function addNode(n) {
  const id = n.type.toLowerCase() + (nodes.value.length + 1)
  nodes.value.splice(nodes.value.length - 1, 0, { id, label: n.label, type: n.type, x: 120 + (nodes.value.length - 2) * 150, w: 130 })
  selectedId.value = id
}
async function loadVersions() {
  if (!defId.value) return
  versions.value = await flowApi.versions(defId.value)
  versionId.value = versions.value.find(v => v.publishStatus === 'DRAFT')?.id || versions.value[0]?.id
  if (versionId.value) {
    const cfgs = await flowApi.nodeConfigs(versionId.value)
    const c = cfgs.find(x => x.bpmnNodeId === selectedId.value)
    if (c) Object.assign(curCfg, c)
  }
}
async function saveNodeConfig() {
  const payload = [{ bpmnNodeId: selectedId.value, nodeName: current.value.label, nodeType: current.value.type, ...curCfg }]
  await flowApi.saveNodes(versionId.value, payload)
  ElMessage.success('节点配置已保存')
}
async function validate() {
  const bpmnXml = `<definitions xmlns='http://www.omg.org/spec/BPMN/20100524/MODEL' targetNamespace='http://flow-orchestrator.com/bpmn'><process id='p' isExecutable='true'><startEvent id='start'/><endEvent id='end'/></process></definitions>`
  const allNodes = nodes.value.filter(n => n.type === 'USER_TASK').map(n => ({ bpmnNodeId: n.id }))
  report.value = await flowApi.validateVersion({ bpmnXml, nodes: allNodes })
  reportVisible.value = true
}
async function publish() {
  await flowApi.publishVersion(versionId.value, '从设计器发布')
  ElMessage.success('发布成功'); reportVisible.value = false; loadVersions()
}
onMounted(async () => {
  definitions.value = (await flowApi.pageDefinitions({ pageNum: 1, pageSize: 100 })).records
  defId.value = Number(route.query.defId) || definitions.value[0]?.id || null
  await loadVersions()
})
</script>
<style scoped>
.designer { display: grid; grid-template-columns: 180px 1fr 270px; height: calc(100vh - 155px); min-height: 500px; background: var(--flow-surface); border: 1px solid var(--flow-line); border-radius: 8px; overflow: hidden; }
.palette { border-right: 1px solid var(--flow-line); padding: 12px; }
.pal-title { font-weight: 700; margin-bottom: 10px; font-size: 13px; }
.pal-item { padding: 9px 10px; border: 1px solid var(--flow-line); border-radius: 6px; margin-bottom: 8px; cursor: pointer; font-size: 12px; }
.pal-item:hover { border-color: var(--flow-primary); background: #E6F2F3; }
.pal-icon { margin-right: 6px; color: var(--flow-primary); }
.pal-tip { margin-top: 18px; font-size: 11px; color: var(--flow-ink-3); line-height: 1.6; }
.canvas { background-color: #FAF9F6; background-image: radial-gradient(#D5DDDC 1px, transparent 1px); background-size: 18px 18px; overflow: auto; }
.canvas-hd { padding: 12px 16px; font-weight: 650; border-bottom: 1px solid var(--flow-line); background: #fff; }
.bpmn-svg { display: block; margin: auto; width: 100%; min-width: 820px; }
.inspector { border-left: 1px solid var(--flow-line); }
.insp-hd { padding: 12px 14px; font-weight: 700; font-size: 13px; border-bottom: 1px solid var(--flow-line); white-space: nowrap; }
.insp-body { padding: 14px; }
.field { margin-bottom: 12px; }
.field label { display: block; font-size: 11px; color: var(--flow-ink-2); margin-bottom: 4px; }
.report-item { display: flex; align-items: center; gap: 10px; padding: 8px 0; border-bottom: 1px solid var(--flow-line); font-size: 13px; }
</style>
