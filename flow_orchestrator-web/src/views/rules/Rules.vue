<template>
  <div>
    <div class="page-head"><div><h2>{{ tab === 'conditions' ? '网关条件' : '动态路由' }}</h2><div class="sub">候选人与分支条件按表达式求值，零 DDL 扩展</div></div></div>
    <div class="card">
      <div class="sec-t">{{ tab === 'conditions' ? '网关条件规则' : '动态审批人路由' }}</div>
      <el-table :data="rows" size="small" empty-text="暂无规则">
        <template v-if="tab === 'conditions'">
          <el-table-column prop="processVersionId" label="版本ID" width="110" />
          <el-table-column prop="bpmnNodeId" label="网关节点" width="150" />
          <el-table-column prop="branchId" label="分支ID" width="150" />
          <el-table-column prop="conditionExpr" label="条件表达式" />
          <el-table-column prop="priority" label="优先级" width="90" />
        </template>
        <template v-else>
          <el-table-column prop="processVersionId" label="版本ID" width="110" />
          <el-table-column prop="bpmnNodeId" label="节点" width="150" />
          <el-table-column prop="ruleName" label="规则名称" width="180" />
          <el-table-column prop="expression" label="条件表达式" />
          <el-table-column prop="candidateGroupId" label="候选组" width="180" />
          <el-table-column prop="fallbackStrategy" label="回退策略" width="110" />
        </template>
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { flowApi } from '../../api/flow'
const props = defineProps({ tab: { type: String, default: 'routing' } })
const rows = ref([])
onMounted(async () => { rows.value = props.tab === 'conditions' ? await flowApi.pageConditionRules({ pageNum: 1, pageSize: 100 }) : await flowApi.pageRoutingRules({ pageNum: 1, pageSize: 100 }); rows.value = rows.value.records })
</script>
<style scoped>.sec-t { font-weight: 650; margin-bottom: 10px; }</style>
