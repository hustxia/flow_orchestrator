<template>
  <div>
    <div class="page-head"><div><h2>{{ tab === 'logs' ? '通知日志' : '通知模板' }}</h2><div class="sub">站内/邮件/短信/企微多渠道模板，幂等发送</div></div></div>
    <div class="card">
      <div class="sec-t">{{ tab === 'logs' ? '发送日志' : '模板目录' }}</div>
      <el-table :data="rows" size="small" empty-text="暂无数据">
        <template v-if="tab === 'logs'">
          <el-table-column prop="receiverId" label="接收人" width="100" />
          <el-table-column prop="channel" label="渠道" width="100" />
          <el-table-column prop="sendStatus" label="状态" width="100" />
          <el-table-column prop="sendTime" label="发送时间" width="160" />
          <el-table-column prop="idempotencyKey" label="幂等键" show-overflow-tooltip />
        </template>
        <template v-else>
          <el-table-column prop="templateCode" label="模板编码" width="160" />
          <el-table-column prop="templateName" label="名称" width="150" />
          <el-table-column prop="channel" label="渠道" width="100" />
          <el-table-column prop="triggerEvent" label="触发事件" width="140" />
          <el-table-column prop="titleTemplate" label="标题模板" show-overflow-tooltip />
        </template>
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { flowApi } from '../../api/flow'
const props = defineProps({ tab: { type: String, default: 'templates' } })
const rows = ref([])
onMounted(async () => { rows.value = props.tab === 'logs' ? await flowApi.notificationLogs() : await flowApi.notificationTemplates() })
</script>
<style scoped>.sec-t { font-weight: 650; margin-bottom: 10px; }</style>
