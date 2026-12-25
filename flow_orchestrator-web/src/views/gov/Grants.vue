<template>
  <div>
    <div class="page-head"><div><h2>{{ tab === 'delegation' ? '委托代理' : '流程授权' }}</h2><div class="sub">流程发起权限与委托期限，不复制组织主数据</div></div></div>
    <div class="card">
      <el-table :data="rows" size="small" empty-text="暂无数据">
        <template v-if="tab === 'delegation'">
          <el-table-column prop="delegatorId" label="委托人" width="120" />
          <el-table-column prop="delegateId" label="代理人" width="120" />
          <el-table-column prop="processDefinitionId" label="流程定义ID" width="130" />
          <el-table-column prop="startTime" label="开始时间" width="160" />
          <el-table-column prop="endTime" label="结束时间" width="160" />
          <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag size="small" :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
          <el-table-column prop="reason" label="原因" show-overflow-tooltip />
        </template>
        <template v-else>
          <el-table-column prop="processDefinitionId" label="流程定义ID" width="130" />
          <el-table-column prop="grantType" label="授权对象类型" width="140" />
          <el-table-column prop="grantTargetId" label="授权对象ID" width="160" />
          <el-table-column prop="permissionType" label="权限类型" width="130" />
          <el-table-column prop="effectiveFrom" label="生效时间" width="160" />
          <el-table-column prop="effectiveTo" label="失效时间" width="160" />
        </template>
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { flowApi } from '../../api/flow'
import { statusLabel, statusType } from '../../config/enums'
const props = defineProps({ tab: { type: String, default: 'grants' } })
const rows = ref([])
onMounted(async () => { rows.value = props.tab === 'delegation' ? await flowApi.delegations() : await flowApi.grants() })
</script>
