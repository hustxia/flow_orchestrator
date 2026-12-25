<template>
  <div>
    <div class="page-head"><div><h2>{{ tab === 'webhook' ? 'Webhook 订阅' : '调用日志' }}</h2><div class="sub">一次性订阅令牌回调，按 idempotency_key 去重</div></div></div>
    <div class="card">
      <div class="sec-t">订阅令牌</div>
      <el-table :data="subscriptions" size="small" empty-text="暂无订阅">
        <el-table-column prop="subscribeToken" label="订阅令牌" width="200" />
        <el-table-column prop="instanceId" label="实例" width="100" />
        <el-table-column prop="nodeKey" label="节点" width="150" />
        <el-table-column prop="callbackUrl" label="回调地址" show-overflow-tooltip />
        <el-table-column prop="expireTime" label="过期时间" width="160" />
        <el-table-column prop="callbackCount" label="回调次数" width="90" />
        <el-table-column label="操作" width="110" fixed="right"><template #default="{ row }"><el-button link type="primary" @click="simulate(row)">模拟回调</el-button></template></el-table-column>
      </el-table>
    </div>
    <div class="card" style="margin-top:14px">
      <div class="sec-t">消息事件与调用日志</div>
      <el-table :data="messages" size="small" empty-text="暂无消息事件">
        <el-table-column prop="messageName" label="消息名" width="160" />
        <el-table-column prop="bizKey" label="业务键" width="160" />
        <el-table-column prop="consumeStatus" label="消费状态" width="110" />
        <el-table-column prop="consumeTime" label="消费时间" width="160" />
        <el-table-column prop="idempotencyKey" label="幂等键" show-overflow-tooltip />
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { flowApi } from '../../api/flow'

const props = defineProps({ tab: { type: String, default: 'webhook' } })
const subscriptions = ref([]), messages = ref([])
async function load() {
  subscriptions.value = (await flowApi.subscriptions()).records || []
  messages.value = (await flowApi.messageEvents()).records || []
}
async function simulate(row) {
  await flowApi.callback(row.subscribeToken, { status: 'SUCCESS', payload: { source: 'UI模拟回调' } })
  ElMessage.success('回调已消费（幂等去重）'); load()
}
onMounted(load)
</script>
<style scoped>.sec-t { font-weight: 650; margin-bottom: 10px; }</style>
