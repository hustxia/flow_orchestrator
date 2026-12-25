<template>
  <div>
    <div class="page-head"><div><h2>操作审计</h2><div class="sub">不可变审计快照，含操作前后 JSON 与请求追踪 ID</div></div></div>
    <div class="card">
      <el-table :data="rows" size="small" v-loading="loading" empty-text="暂无审计">
        <el-table-column prop="actionType" label="操作类型" width="150" />
        <el-table-column prop="instanceId" label="实例ID" width="100" />
        <el-table-column prop="taskId" label="任务ID" width="100" />
        <el-table-column prop="operatorId" label="操作人" width="100" />
        <el-table-column prop="traceId" label="追踪ID" width="180" />
        <el-table-column prop="afterSnapshot" label="操作后快照" show-overflow-tooltip />
        <el-table-column prop="actionTime" label="操作时间" width="160" />
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { flowApi } from '../../api/flow'
const rows = ref([]), loading = ref(false)
onMounted(async () => { loading.value = true; try { rows.value = await flowApi.audits() } finally { loading.value = false } })
</script>
