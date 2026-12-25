<template>
  <div>
    <div class="page-head"><div><h2>我的待办</h2><div class="sub">审批动作与 Activiti 引擎同事务，意见与审计留痕</div></div></div>
    <div class="card">
      <div class="toolbar"><el-input v-model="q.keyword" placeholder="任务标题" clearable style="width:240px" @keyup.enter="load" />
        <el-button type="primary" @click="load">查询</el-button><span class="spacer" />
        <span class="muted">共 {{ total }} 条待办任务</span></div>
      <el-table :data="rows" size="small" v-loading="loading" empty-text="暂无待办">
        <el-table-column prop="taskTitle" label="任务标题" show-overflow-tooltip />
        <el-table-column prop="nodeName" label="节点名称" width="150" />
        <el-table-column prop="instanceId" label="实例ID" width="110" />
        <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag size="small" :type="statusType(row.taskStatus)">{{ statusLabel(row.taskStatus) }}</el-tag></template></el-table-column>
        <el-table-column prop="assigneeId" label="签收人" width="90" />
        <el-table-column prop="arriveTime" label="到达时间" width="160" />
        <el-table-column label="操作" width="110" fixed="right"><template #default="{ row }"><el-button link type="primary" @click="open(row)">审批</el-button></template></el-table-column>
      </el-table>
      <div class="pager"><el-pagination v-model:current-page="q.pageNum" v-model:page-size="q.pageSize" :total="total" layout="total,prev,pager,next" @current-change="load" /></div>
    </div>
    <el-drawer v-model="drawer" title="审批处理" size="520px">
      <div v-if="current">
        <div class="sec"><b>{{ current.taskTitle }}</b><div class="muted">实例 {{ current.instanceId }} · 节点 {{ current.nodeKey }}</div></div>
        <div v-if="detail.variables?.length" class="sec"><div class="sec-t">实例变量快照</div>
          <div v-for="v in detail.variables" :key="v.id" class="kv"><span>{{ v.varKey }}</span><b>{{ v.valueText }}</b></div>
        </div>
        <div v-if="detail.audits?.length" class="sec"><div class="sec-t">审计时间线</div>
          <div v-for="a in detail.audits.slice(-5)" :key="a.id" class="muted">· {{ a.actionType }} · {{ a.operatorId }} · {{ a.actionTime }}</div>
        </div>
        <el-form label-width="80px">
          <el-form-item label="审批意见"><el-input v-model="action.comment" type="textarea" :rows="3" placeholder="请输入审批意见" /></el-form-item>
          <el-form-item label="转办/加签人"><el-input v-model="action.targetUserId" placeholder="如 U1005，用于转办或加签" /></el-form-item>
        </el-form>
        <div class="actions">
          <el-button type="success" :loading="busy" @click="doAction('complete')">同意</el-button>
          <el-button type="danger" :loading="busy" @click="doAction('reject')">驳回</el-button>
          <el-button :loading="busy" @click="doAction('transfer')">转办</el-button>
          <el-button :loading="busy" @click="doAction('add-sign')">加签</el-button>
          <el-button text @click="doAction('comment')">仅评论</el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { flowApi } from '../../api/flow'
import { statusLabel, statusType } from '../../config/enums'

const rows = ref([]), total = ref(0), loading = ref(false), drawer = ref(false), busy = ref(false)
const q = reactive({ pageNum: 1, pageSize: 10, keyword: '', operatorId: 'U1001' })
const current = ref(null), detail = ref({}), action = reactive({ comment: '', targetUserId: '' })

async function load() {
  loading.value = true
  try { const d = await flowApi.pageTasks('mine', q); rows.value = d.records; total.value = d.total } finally { loading.value = false }
}
async function open(row) {
  current.value = row; action.comment = ''; action.targetUserId = ''; drawer.value = true
  detail.value = await flowApi.instanceDetail(row.instanceId)
}
async function doAction(type) {
  busy.value = true
  try {
    const payload = { operatorId: 'U1001', comment: action.comment, targetUserId: action.targetUserId || undefined }
    if (type === 'complete') await flowApi.completeTask(current.value.id, payload)
    else if (type === 'reject') await flowApi.rejectTask(current.value.id, payload)
    else if (type === 'transfer') await flowApi.transferTask(current.value.id, payload)
    else if (type === 'add-sign') await flowApi.addSignTask(current.value.id, payload)
    else await flowApi.commentTask(current.value.id, payload)
    ElMessage.success('操作成功'); drawer.value = false; load()
  } finally { busy.value = false }
}
onMounted(load)
</script>
<style scoped>
.sec { margin-bottom: 16px; padding-bottom: 12px; border-bottom: 1px solid var(--flow-line); }
.sec-t { font-weight: 650; margin-bottom: 8px; }
.kv { display: flex; gap: 12px; font-size: 12px; padding: 3px 0; }
.kv span { color: var(--flow-ink-3); width: 140px; }
.actions { display: flex; gap: 8px; flex-wrap: wrap; }
</style>
