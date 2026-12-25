<template>
  <div>
    <div class="page-head"><div><h2>{{ tab === 'http' ? 'HTTP 配置' : '连接器目录' }}</h2><div class="sub">服务任务外部调用配置与幂等执行日志</div></div></div>
    <div v-if="tab !== 'http'" class="card">
      <div class="sec-t">连接器目录</div>
      <el-table :data="connectors" size="small" empty-text="暂无连接器">
        <el-table-column prop="connectorCode" label="编码" width="140" />
        <el-table-column prop="connectorName" label="名称" />
        <el-table-column prop="connectorType" label="类型" width="120" />
        <el-table-column prop="authType" label="认证" width="100" />
        <el-table-column prop="timeoutMs" label="超时(ms)" width="100" />
        <el-table-column prop="enabled" label="启用" width="80" />
      </el-table>
    </div>
    <div class="card" style="margin-top:14px">
      <div class="sec-t">连接器实例配置</div>
      <el-table :data="configs" size="small" empty-text="暂无配置">
        <el-table-column prop="configCode" label="配置编码" width="160" />
        <el-table-column prop="configName" label="名称" width="160" />
        <el-table-column prop="targetUrl" label="目标地址" show-overflow-tooltip />
        <el-table-column prop="retryCount" label="重试次数" width="90" />
        <el-table-column prop="idempotencyPolicy" label="幂等策略" width="100" />
      </el-table>
    </div>
    <div class="card" style="margin-top:14px">
      <div class="sec-t">服务任务调用日志</div>
      <el-table :data="executions" size="small" empty-text="暂无调用日志">
        <el-table-column prop="bpmnNodeId" label="节点" width="150" />
        <el-table-column prop="instanceId" label="实例" width="90" />
        <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag size="small" :type="statusType(row.execStatus)">{{ statusLabel(row.execStatus) }}</el-tag></template></el-table-column>
        <el-table-column prop="durationMs" label="耗时(ms)" width="90" />
        <el-table-column prop="idempotencyKey" label="幂等键" show-overflow-tooltip />
        <el-table-column prop="errorMsg" label="错误" show-overflow-tooltip />
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { flowApi } from '../../api/flow'
import { statusLabel, statusType } from '../../config/enums'

const props = defineProps({ tab: { type: String, default: 'connectors' } })
const connectors = ref([]), configs = ref([]), executions = ref([])
onMounted(async () => {
  connectors.value = (await flowApi.pageConnectors({ pageNum: 1, pageSize: 100 })).records
  configs.value = (await flowApi.pageConfigs({ pageNum: 1, pageSize: 100 })).records
  executions.value = (await flowApi.pageExecutions({ pageNum: 1, pageSize: 100 })).records
})
</script>
<style scoped>.sec-t { font-weight: 650; margin-bottom: 10px; }</style>
