<template>
  <div>
    <div class="page-head"><div><h2>{{ tab === 'retry' ? '异常重试' : 'SLA 超时' }}</h2><div class="sub">超时按任务+策略唯一性提醒，不重复升级</div></div>
      <el-button v-if="tab !== 'retry'" type="primary" @click="scan">执行超时扫描</el-button></div>
    <div v-if="tab !== 'retry'" class="grid">
      <div class="card"><div class="sec-t">SLA 策略</div>
        <el-table :data="policies" size="small" empty-text="暂无策略">
          <el-table-column prop="policyCode" label="策略编码" width="150" />
          <el-table-column prop="policyName" label="策略名称" />
          <el-table-column prop="warnMinutes" label="预警(分)" width="90" />
          <el-table-column prop="timeoutMinutes" label="超时(分)" width="90" />
          <el-table-column prop="timeoutAction" label="超时动作" width="130" />
        </el-table>
      </div>
      <div class="card"><div class="sec-t">超时记录</div>
        <el-table :data="breaches" size="small" empty-text="暂无超时">
          <el-table-column prop="instanceId" label="实例" width="90" />
          <el-table-column prop="taskId" label="任务" width="90" />
          <el-table-column prop="overdueMinutes" label="超时分钟" width="90" />
          <el-table-column prop="handleAction" label="处理动作" width="130" />
          <el-table-column prop="detectedTime" label="发现时间" width="160" />
        </el-table>
      </div>
    </div>
    <div v-else class="card"><div class="sec-t">异常重试队列</div>
      <el-table :data="retries" size="small" empty-text="暂无异常重试">
        <el-table-column prop="refType" label="关联类型" width="110" />
        <el-table-column prop="refId" label="关联ID" width="110" />
        <el-table-column prop="failReason" label="失败原因" show-overflow-tooltip />
        <el-table-column prop="retryCount" label="已重试" width="80" />
        <el-table-column prop="nextRetryTime" label="下次重试" width="160" />
        <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag size="small" :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { flowApi } from '../../api/flow'
import { statusLabel, statusType } from '../../config/enums'

const props = defineProps({ tab: { type: String, default: 'sla' } })
const policies = ref([]), breaches = ref([]), retries = ref([])
async function load() {
  if (props.tab === 'retry') retries.value = (await flowApi.errorRetries()).records
  else {
    policies.value = (await flowApi.pageSlaPolicies({ pageNum: 1, pageSize: 100 })).records
    breaches.value = await flowApi.slaBreaches()
  }
}
async function scan() { const d = await flowApi.runSlaScan(); ElMessage.success('新增超时记录 ' + d.created + ' 条'); load() }
onMounted(load)
</script>
<style scoped>
.grid { display: grid; grid-template-columns: 1.2fr 1fr; gap: 14px; }
.sec-t { font-weight: 650; margin-bottom: 12px; }
</style>
