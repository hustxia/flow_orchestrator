<template>
  <div>
    <div class="page-head"><div><h2>表单设计器</h2><div class="sub">字段列转行，新增字段零 DDL</div></div>
      <el-button type="primary" @click="dialog=true">新建表单模板</el-button></div>
    <div class="grid">
      <div class="card">
        <div class="sec-title">表单模板</div>
        <el-table :data="forms" size="small" highlight-current-row @current-change="r => r && selectForm(r.id)">
          <el-table-column prop="formCode" label="编码" width="130" />
          <el-table-column prop="formName" label="名称" />
          <el-table-column prop="formType" label="阶段" width="90" />
          <el-table-column prop="enabled" label="启用" width="70" />
        </el-table>
      </div>
      <div class="card">
        <div class="sec-title">字段定义（{{ formName }}）<el-button v-if="formId" size="small" type="primary" @click="addField">新增字段</el-button></div>
        <el-table :data="fields" size="small" empty-text="请选择左侧表单模板">
          <el-table-column prop="fieldCode" label="字段编码" width="140" />
          <el-table-column prop="fieldName" label="字段名称" width="140" />
          <el-table-column prop="fieldType" label="类型" width="100" />
          <el-table-column label="必填" width="70"><template #default="{ row }">{{ row.required ? '是' : '否' }}</template></el-table-column>
          <el-table-column prop="validateRules" label="校验规则" show-overflow-tooltip />
          <el-table-column prop="sortNo" label="排序" width="70" />
        </el-table>
      </div>
    </div>
    <el-dialog v-model="dialog" title="新建表单模板" width="420px">
      <el-form :model="newForm" label-width="90px">
        <el-form-item label="表单编码"><el-input v-model="newForm.formCode" /></el-form-item>
        <el-form-item label="表单名称"><el-input v-model="newForm.formName" /></el-form-item>
        <el-form-item label="表单类型"><el-select v-model="newForm.formType" style="width:100%"><el-option label="发起表单" value="START" /><el-option label="审批表单" value="APPROVE" /></el-select></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="createForm">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { flowApi } from '../../api/flow'

const forms = ref([]), fields = ref([]), formId = ref(null), formName = ref('')
const dialog = ref(false), newForm = ref({ formCode: '', formName: '', formType: 'START' })
async function load() { forms.value = (await flowApi.pageForms({ pageNum: 1, pageSize: 100 })).records }
async function selectForm(id) { formId.value = id; formName.value = forms.value.find(f => f.id === id)?.formName; fields.value = await flowApi.formFields(id) }
async function createForm() { await flowApi.createForm(newForm.value); ElMessage.success('已创建'); dialog.value = false; load() }
async function addField() {
  const code = 'field_' + (fields.value.length + 1)
  fields.value.push({ fieldCode: code, fieldName: '新字段' + (fields.value.length + 1), fieldType: 'STRING', required: 0, sortNo: (fields.value.length + 1) * 10 })
  await flowApi.saveFormFields(formId.value, fields.value)
  ElMessage.success('字段已保存（无需 DDL）')
}
onMounted(load)
</script>
<style scoped>
.grid { display: grid; grid-template-columns: 1fr 1.5fr; gap: 14px; }
.sec-title { font-weight: 650; margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center; }
</style>
