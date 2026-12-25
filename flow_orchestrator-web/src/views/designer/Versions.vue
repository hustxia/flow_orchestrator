<template>
  <div>
    <div class="page-head"><div><h2>版本管理与发布</h2><div class="sub">按 bpmn_node_id 维度对比节点配置，发布即不可变</div></div>
      <el-select v-model="defId" placeholder="选择流程定义" style="width:220px" @change="load">
        <el-option v-for="d in definitions" :key="d.id" :label="d.processName" :value="d.id" />
      </el-select></div>
    <div class="card">
      <el-table :data="versions" size="small" v-loading="loading">
        <el-table-column prop="versionNo" label="版本" width="70" />
        <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag size="small" :type="statusType(row.publishStatus)">{{ statusLabel(row.publishStatus) }}</el-tag></template></el-table-column>
        <el-table-column prop="processDefKey" label="流程KEY" width="150" />
        <el-table-column prop="bpmnSha256" label="BPMN 摘要" width="180" show-overflow-tooltip />
        <el-table-column prop="activitiDeploymentId" label="部署ID" width="180" show-overflow-tooltip />
        <el-table-column prop="changeNote" label="变更说明" show-overflow-tooltip />
        <el-table-column prop="publishedTime" label="发布时间" width="160" />
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }"><el-button v-if="row.publishStatus !== 'PUBLISHED'" link type="success" @click="publish(row)">发布</el-button>
            <el-button link type="primary" @click="diff(row)">配置 diff</el-button></template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="diffVisible" title="节点配置 diff（按 bpmn_node_id）" width="600px">
      <el-table :data="diffRows" size="small"><el-table-column prop="field" label="对比项" width="150" /><el-table-column prop="old" label="旧版本" /><el-table-column prop="cur" label="当前版本" /></el-table>
    </el-dialog>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { flowApi } from '../../api/flow'
import { statusLabel, statusType } from '../../config/enums'

const route = useRoute()
const definitions = ref([]), versions = ref([]), defId = ref(null), loading = ref(false)
const diffVisible = ref(false), diffRows = ref([])
async function load() {
  if (!defId.value) return
  loading.value = true
  try { versions.value = await flowApi.versions(defId.value) } finally { loading.value = false }
}
async function publish(row) { await flowApi.publishVersion(row.id, row.changeNote); ElMessage.success('版本已发布'); load() }
async function diff(row) {
  const cfgs = await flowApi.nodeConfigs(row.id)
  diffRows.value = cfgs.map(c => ({ field: c.bpmnNodeId + ' / ' + c.nodeName, old: '—', cur: `${c.assigneeStrategy} · ${c.candidateExpr || '—'} · SLA ${c.timeoutMinutes || '—'}分` }))
  diffVisible.value = true
}
onMounted(async () => {
  definitions.value = (await flowApi.pageDefinitions({ pageNum: 1, pageSize: 100 })).records
  defId.value = Number(route.query.defId) || definitions.value[0]?.id || null
  await load()
})
</script>
