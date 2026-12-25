<template>
  <div>
    <div class="page-head"><div><h2>{{ titleText }}</h2><div class="sub">任务视图由 wf_task + wf_task_candidate + ACT_RU_TASK 实时查询，不建冗余表</div></div></div>
    <div class="card">
      <el-table :data="rows" size="small" v-loading="loading" empty-text="暂无记录">
        <el-table-column prop="taskTitle" label="任务标题" show-overflow-tooltip />
        <el-table-column prop="nodeName" label="节点名称" width="150" />
        <el-table-column prop="instanceId" label="实例ID" width="110" />
        <el-table-column label="状态" width="110"><template #default="{ row }"><el-tag size="small" :type="statusType(row.taskStatus)">{{ statusLabel(row.taskStatus) }}</el-tag></template></el-table-column>
        <el-table-column prop="assigneeId" label="处理人" width="90" />
        <el-table-column prop="arriveTime" label="到达时间" width="160" />
        <el-table-column prop="finishTime" label="完成时间" width="160" />
        <el-table-column label="操作" width="100" fixed="right"><template #default="{ row }"><el-button link type="primary" @click="$router.push({ path: '/monitor/trace', query: { id: row.instanceId } })">追踪</el-button></template></el-table-column>
      </el-table>
      <div class="pager"><el-pagination v-model:current-page="q.pageNum" v-model:page-size="q.pageSize" :total="total" layout="total,prev,pager,next" @current-change="load" /></div>
    </div>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { flowApi } from '../../api/flow'
import { statusLabel, statusType } from '../../config/enums'

const props = defineProps({ api: { type: String, default: 'done' }, titleText: { type: String, default: '我已处理' } })
const rows = ref([]), total = ref(0), loading = ref(false)
const q = reactive({ pageNum: 1, pageSize: 10, operatorId: 'U1001', keyword: '' })
async function load() {
  loading.value = true
  try { const d = await flowApi.pageTasks(props.api, q); rows.value = d.records; total.value = d.total } finally { loading.value = false }
}
onMounted(load)
</script>
