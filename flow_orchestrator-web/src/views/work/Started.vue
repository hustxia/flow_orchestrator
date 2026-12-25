<template>
  <div>
    <div class="page-head"><div><h2>{{ tab === 'draft' ? '草稿箱' : '我的发起' }}</h2><div class="sub">幂等发起流程实例，表单字段列转行写入变量快照</div></div>
      <el-button type="primary" @click="openStart">发起流程</el-button></div>
    <div class="card">
      <div class="toolbar"><el-input v-model="q.keyword" placeholder="实例标题/业务单据" clearable style="width:240px" @keyup.enter="load" />
        <el-select v-model="q.status" placeholder="全部状态" clearable style="width:140px"><el-option v-for="(v,k) in statusOptions" :key="k" :label="v" :value="k" /></el-select>
        <el-button type="primary" @click="load">查询</el-button></div>
      <el-table :data="rows" size="small" v-loading="loading" empty-text="暂无发起实例">
        <el-table-column prop="title" label="实例标题" show-overflow-tooltip />
        <el-table-column prop="bizType" label="业务类型" width="100" />
        <el-table-column prop="bizId" label="业务单据" width="150" />
        <el-table-column prop="currentNodeKey" label="当前节点" width="140" />
        <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag size="small" :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
        <el-table-column prop="starterId" label="发起人" width="90" />
        <el-table-column prop="createTime" label="发起时间" width="160" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push({ path: '/monitor/trace', query: { id: row.id } })">追踪</el-button>
            <el-button v-if="row.status === 'RUNNING' && row.starterId === 'U1001'" link type="danger" @click="withdraw(row)">撤回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager"><el-pagination v-model:current-page="q.pageNum" v-model:page-size="q.pageSize" :total="total" layout="total,prev,pager,next" @current-change="load" /></div>
    </div>
    <el-dialog v-model="dialog" title="发起流程实例" width="560px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="流程类型" required><el-select v-model="form.processCode" style="width:100%" @change="loadFormFields">
          <el-option v-for="d in definitions" :key="d.processCode" :label="d.processName + ' (' + d.processCode + ')'" :value="d.processCode" />
        </el-select></el-form-item>
        <el-form-item label="实例标题" required><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="业务类型" required><el-input v-model="form.bizType" placeholder="CONTRACT / EXPENSE" /></el-form-item>
        <el-form-item label="业务单据ID" required><el-input v-model="form.bizId" /></el-form-item>
        <el-divider content-position="left">发起表单字段（列转行）</el-divider>
        <el-form-item v-for="f in formFields" :key="f.fieldCode" :label="f.fieldName" :required="!!f.required">
          <el-input v-if="f.fieldType === 'STRING'" v-model="form.formData[f.fieldCode]" />
          <el-input-number v-else-if="f.fieldType === 'DECIMAL' || f.fieldType === 'NUMBER'" v-model="form.formData[f.fieldCode]" :min="0" :precision="2" style="width:100%" />
          <el-input v-else v-model="form.formData[f.fieldCode]" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" :loading="saving" @click="submitStart">提交发起</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { flowApi } from '../../api/flow'
import { statusLabel, statusType } from '../../config/enums'

const props = defineProps({ tab: { type: String, default: 'started' } })
const statusOptions = { RUNNING: '运行中', COMPLETED: '已完成', REJECTED: '已驳回', WITHDRAWN: '已撤回' }
const rows = ref([]), total = ref(0), loading = ref(false), definitions = ref([]), formFields = ref([])
const q = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '' })
const dialog = ref(false), saving = ref(false)
const form = ref({ processCode: 'PROC_CONTRACT', title: '', bizType: 'CONTRACT', bizId: '', formData: {} })

async function load() {
  loading.value = true
  try { const d = await flowApi.pageInstances(q); rows.value = d.records; total.value = d.total } finally { loading.value = false }
}
async function loadFormFields() {
  const def = definitions.value.find(d => d.processCode === form.value.processCode)
  formFields.value = def?.formTemplateId ? await flowApi.formFields(def.formTemplateId) : []
  form.value.formData = {}
}
function openStart() {
  const no = Date.now().toString().slice(-8)
  form.value = { processCode: definitions.value[0]?.processCode || 'PROC_CONTRACT', title: '', bizType: 'CONTRACT', bizId: 'PO-' + no, formData: {} }
  dialog.value = true
  loadFormFields()
}
async function submitStart() {
  saving.value = true
  try {
    await flowApi.startInstance({ ...form.value, idempotencyKey: 'IDEM-UI-' + Date.now() + '-' + Math.random().toString(36).slice(2, 6), operatorId: 'U1001' })
    ElMessage.success('流程已发起'); dialog.value = false; load()
  } finally { saving.value = false }
}
async function withdraw(row) {
  await ElMessageBox.confirm('确认撤回实例「' + row.title + '」？仅无已完成审批节点时可撤回。', '提示', { type: 'warning' })
  await flowApi.withdrawInstance(row.id, { operatorId: 'U1001', comment: '发起人主动撤回' })
  ElMessage.success('已撤回'); load()
}
onMounted(async () => {
  definitions.value = (await flowApi.pageDefinitions({ pageNum: 1, pageSize: 100 })).records
  await load()
})
</script>
