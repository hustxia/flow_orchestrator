<template>
  <div>
    <div class="page-head"><div><h2>{{ tab === 'category' ? '流程分类' : '流程定义' }}</h2><div class="sub">分类树与流程主档，绑定表单与默认 SLA 策略</div></div>
      <el-button v-if="tab === 'definition'" type="primary" @click="openCreate">新建流程定义</el-button></div>
    <div v-if="tab === 'category'" class="card">
      <el-table :data="categories" v-loading="loading" size="small" row-key="id" default-expand-all>
        <el-table-column prop="categoryCode" label="分类编码" width="140" />
        <el-table-column prop="categoryName" label="分类名称" />
        <el-table-column prop="sortNo" label="排序号" width="90" />
        <el-table-column label="末级" width="90"><template #default="{ row }">{{ row.isLeaf ? '是' : '否' }}</template></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
      </el-table>
    </div>
    <div v-else class="card">
      <div class="toolbar">
        <el-input v-model="q.keyword" placeholder="流程编码/名称" clearable style="width:220px" @keyup.enter="load" />
        <el-select v-model="q.categoryId" placeholder="全部分类" clearable style="width:160px">
          <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
      </div>
      <el-table :data="rows" v-loading="loading" size="small">
        <el-table-column prop="processCode" label="流程编码" width="150" />
        <el-table-column prop="processName" label="流程名称" />
        <el-table-column prop="categoryId" label="分类ID" width="90" />
        <el-table-column prop="ownerId" label="负责人" width="90" />
        <el-table-column prop="formTemplateId" label="表单模板ID" width="110" />
        <el-table-column label="启用" width="80"><template #default="{ row }"><el-tag size="small" :type="row.enabled === 1 ? 'success' : 'info'">{{ row.enabled === 1 ? '启用' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column prop="description" label="说明" show-overflow-tooltip />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push({ path: '/design/designer', query: { defId: row.id } })">设计</el-button>
            <el-button link type="primary" @click="$router.push({ path: '/design/versions', query: { defId: row.id } })">版本</el-button>
            <el-button link type="primary" @click="edit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager"><el-pagination v-model:current-page="q.pageNum" v-model:page-size="q.pageSize" :total="total" layout="total,prev,pager,next" @current-change="load" /></div>
    </div>
    <el-dialog v-model="dialog" :title="form.id ? '编辑流程定义' : '新建流程定义'" width="520px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="流程编码" required><el-input v-model="form.processCode" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="流程名称" required><el-input v-model="form.processName" /></el-form-item>
        <el-form-item label="流程分类" required><el-select v-model="form.categoryId" style="width:100%"><el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" /></el-select></el-form-item>
        <el-form-item label="负责人"><el-input v-model="form.ownerId" /></el-form-item>
        <el-form-item label="表单模板"><el-select v-model="form.formTemplateId" clearable style="width:100%"><el-option v-for="f in forms" :key="f.id" :label="f.formName" :value="f.id" /></el-select></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { flowApi } from '../../api/flow'

const props = defineProps({ tab: { type: String, default: 'definition' } })
const categories = ref([]), forms = ref([]), rows = ref([]), total = ref(0), loading = ref(false)
const q = reactive({ pageNum: 1, pageSize: 10, keyword: '', categoryId: null })
const dialog = ref(false), form = ref({})

async function load() {
  loading.value = true
  try {
    categories.value = await flowApi.categories()
    if (props.tab === 'definition') {
      const d = await flowApi.pageDefinitions(q)
      rows.value = d.records; total.value = d.total
      forms.value = (await flowApi.pageForms({ pageNum: 1, pageSize: 100 })).records
    }
  } finally { loading.value = false }
}
function openCreate() { form.value = { categoryId: categories.value.find(c => c.isLeaf)?.id }; dialog.value = true }
function edit(row) { form.value = { ...row }; dialog.value = true }
async function save() {
  if (form.value.id) await flowApi.updateDefinition(form.value.id, form.value)
  else await flowApi.createDefinition(form.value)
  ElMessage.success('保存成功'); dialog.value = false; load()
}
async function remove(row) {
  await ElMessageBox.confirm('确认删除流程定义「' + row.processName + '」？', '提示', { type: 'warning' })
  await flowApi.deleteDefinition(row.id); ElMessage.success('已删除'); load()
}
onMounted(load)
</script>
