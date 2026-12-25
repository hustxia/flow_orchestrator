<template>
  <div>
    <div class="page-head"><div><h2>对账报告</h2><div class="sub">引擎 ACT_* 与业务 wf_* 8 项口径核对，演示基线单独披露</div></div>
      <el-button type="primary" :loading="loading" @click="run">一键对账</el-button></div>
    <div v-if="report" class="summary">
      <el-tag :type="report.allPass ? 'success' : 'danger'" size="large">{{ report.allPass ? '8/8 PASS' : '存在 FAIL' }}</el-tag>
      <span class="muted">批次 {{ report.batchNo }} · 演示基线 {{ report.seedDemoCount }} 行（不计入引擎差异）· {{ report.reconcileTime }}</span>
    </div>
    <div class="card">
      <el-table :data="items" size="small" empty-text="点击「一键对账」生成报告">
        <el-table-column prop="index" label="#" width="50" />
        <el-table-column prop="name" label="对账项" width="170" />
        <el-table-column prop="biz" label="业务侧口径" show-overflow-tooltip />
        <el-table-column prop="engine" label="引擎侧口径" show-overflow-tooltip />
        <el-table-column prop="bizCount" label="业务数" width="80" />
        <el-table-column prop="engineCount" label="引擎数" width="80" />
        <el-table-column prop="diff" label="差异" width="70" />
        <el-table-column label="结果" width="100"><template #default="{ row }"><el-tag size="small" :type="statusType(row.result)">{{ statusLabel(row.result) }}</el-tag></template></el-table-column>
      </el-table>
    </div>
    <div class="card" style="margin-top:14px"><div class="sec-t">历史对账批次</div>
      <el-table :data="batches" size="small" empty-text="暂无历史批次">
        <el-table-column prop="batchNo" label="批次" width="220" />
        <el-table-column prop="bizInstanceCount" label="业务实例" width="100" />
        <el-table-column prop="engineInstanceCount" label="引擎实例" width="100" />
        <el-table-column label="结果" width="100"><template #default="{ row }"><el-tag size="small" :type="statusType(row.reconcileResult)">{{ statusLabel(row.reconcileResult) }}</el-tag></template></el-table-column>
        <el-table-column prop="reconcileTime" label="对账时间" width="160" />
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { computed, onMounted, ref } from 'vue'
import { flowApi } from '../../api/flow'
import { statusLabel, statusType } from '../../config/enums'

const report = ref(null), batches = ref([]), loading = ref(false)
const items = computed(() => report.value ? Object.entries(report.value).filter(([k]) => /^[1-8]$/.test(k)).map(([k, v]) => ({ index: k, ...v })) : [])
async function run() { loading.value = true; try { report.value = await flowApi.reconcileRun(); batches.value = await flowApi.reconcileBatches() } finally { loading.value = false } }
onMounted(async () => { batches.value = await flowApi.reconcileBatches(); await run() })
</script>
<style scoped>
.summary { display: flex; align-items: center; gap: 14px; margin-bottom: 14px; }
.sec-t { font-weight: 650; margin-bottom: 10px; }
</style>
