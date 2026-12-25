<template>
  <div>
    <div class="page-head"><div><h2>{{ tab === 'duration' ? '节点耗时' : '实例列表' }}</h2><div class="sub">运行态实例与业务主档同一本地事务，版本锁定</div></div></div>
    <div class="card">
      <div class="toolbar"><el-input v-model="q.keyword" placeholder="标题/业务单据" clearable style="width:220px" @keyup.enter="load" />
        <el-select v-model="q.status" placeholder="全部状态" clearable style="width:140px"><el-option v-for="(v,k) in statusOptions" :key="k" :label="v" :value="k" /></el-select>
        <el-button type="primary" @click="load">查询</el-button></div>
      <el-table :data="rows" size="small" v-loading="loading" empty-text="暂无实例">
        <el-table-column prop="title" label="实例标题" show-overflow-tooltip />
        <el-table-column prop="businessKey" label="业务键" width="170" />
        <el-table-column prop="currentNodeKey" label="当前节点" width="140" />
        <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag size="small" :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
        <el-table-column prop="slaDeadline" label="SLA 截止" width="160" />
        <el-table-column prop="createTime" label="发起时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push({ path: '/monitor/trace', query: { id: row.id } })">追踪</el-button>
            <el-button link type="primary" @click="detail(row.id)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager"><el-pagination v-model:current-page="q.pageNum" v-model:page-size="q.pageSize" :total="total" layout="total,prev,pager,next" @current-change="load" /></div>
    </div>
    <el-drawer v-model="drawer" title="实例详情" size="620px">
      <el-tabs v-if="detailData.instance" v-model="tabName">
        <el-tab-pane label="变量快照" name="vars"><el-table :data="detailData.variables" size="small"><el-table-column prop="varKey" label="变量键" /><el-table-column prop="valueText" label="变量值" /><el-table-column prop="source" label="来源" width="100" /></el-table></el-tab-pane>
        <el-tab-pane label="任务" name="tasks"><el-table :data="detailData.tasks" size="small"><el-table-column prop="nodeName" label="节点" /><el-table-column prop="taskStatus" label="状态" /><el-table-column prop="assigneeId" label="处理人" /><el-table-column prop="arriveTime" label="到达" /><el-table-column prop="finishTime" label="完成" /></el-table></el-tab-pane>
        <el-tab-pane label="服务执行" name="svc"><el-table :data="detailData.serviceExecutions" size="small"><el-table-column prop="bpmnNodeId" label="节点" /><el-table-column prop="execStatus" label="状态" /><el-table-column prop="durationMs" label="耗时ms" /><el-table-column prop="idempotencyKey" label="幂等键" show-overflow-tooltip /></el-table></el-tab-pane>
        <el-tab-pane label="审计" name="audit"><el-table :data="detailData.audits" size="small"><el-table-column prop="actionType" label="动作" /><el-table-column prop="operatorId" label="操作人" /><el-table-column prop="actionTime" label="时间" /></el-table></el-tab-pane>
      </el-tabs>
    </el-drawer>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { flowApi } from '../../api/flow'
import { statusLabel, statusType } from '../../config/enums'

const props = defineProps({ tab: { type: String, default: 'instances' } })
const statusOptions = { RUNNING: '运行中', COMPLETED: '已完成', REJECTED: '已驳回', WITHDRAWN: '已撤回' }
const rows = ref([]), total = ref(0), loading = ref(false), drawer = ref(false), tabName = ref('vars'), detailData = ref({})
const q = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '' })
async function load() {
  loading.value = true
  try { const d = await flowApi.pageInstances(q); rows.value = d.records; total.value = d.total } finally { loading.value = false }
}
async function detail(id) { detailData.value = await flowApi.instanceDetail(id); drawer.value = true }
onMounted(load)
</script>
