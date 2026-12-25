<template>
  <div>
    <div class="page-head"><div><h2>审批矩阵</h2><div class="sub">金额分级条件驱动审批组路由，阈值 decimal(18,4)</div></div></div>
    <div class="card">
      <el-table :data="rows" size="small" v-loading="loading" empty-text="暂无矩阵规则">
        <el-table-column prop="processDefinitionId" label="流程定义ID" width="120" />
        <el-table-column prop="bizDomain" label="业务域" width="120" />
        <el-table-column prop="conditionField" label="条件字段" width="150" />
        <el-table-column prop="operator" label="运算符" width="90" />
        <el-table-column prop="threshold" label="阈值" width="130" />
        <el-table-column prop="targetNodeKey" label="目标节点" width="150" />
        <el-table-column prop="approvalGroupId" label="审批组" width="180" />
        <el-table-column prop="priority" label="优先级" width="90" />
        <el-table-column prop="enabled" label="启用" width="80" />
      </el-table>
      <div class="pager"><el-pagination v-model:current-page="q.pageNum" v-model:page-size="q.pageSize" :total="total" layout="total,prev,pager,next" @current-change="load" /></div>
    </div>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { flowApi } from '../../api/flow'
const rows = ref([]), total = ref(0), loading = ref(false)
const q = reactive({ pageNum: 1, pageSize: 20, keyword: '' })
async function load() { loading.value = true; try { const d = await flowApi.pageMatrices(q); rows.value = d.records; total.value = d.total } finally { loading.value = false } }
onMounted(load)
</script>
