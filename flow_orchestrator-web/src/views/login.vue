<template>
  <div class="login">
    <div class="left">
      <div class="logo">
        <svg width="38" height="38" viewBox="0 0 32 32" fill="none">
          <rect x="2" y="2" width="28" height="28" rx="7" fill="#F5F4EF"/>
          <circle cx="9" cy="16" r="3" fill="#0E7C86"/><circle cx="23" cy="9" r="3" fill="#C86A3B"/><circle cx="23" cy="23" r="3" fill="#0E7C86"/>
          <path d="M12 15L20 10M12 17L20 22" stroke="#0E7C86" stroke-width="1.8"/>
        </svg>
        <div><h1>织流</h1><p>FlowOrchestrator · 流程编排平台</p></div>
      </div>
      <h2>把审批与跨系统自动化<br/>从代码里解放出来</h2>
      <p class="desc">BPMN 2.0 可视化编排 · 版本不可变发布 · Activiti 8 驱动运行 · 8 项引擎与业务对账</p>
      <div class="flow-line"><span>设计编排</span><i>→</i><span>校验发布</span><i>→</i><span>实例运行</span><i>→</i><span>服务集成</span><i>→</i><span>对账治理</span></div>
      <div class="metrics"><div><b>38</b><span>业务扩展表</span></div><div><b>8/8</b><span>对账口径</span></div><div><b>6+29</b><span>菜单与页面</span></div></div>
    </div>
    <div class="right">
      <div class="box">
        <h3>登录工作台</h3>
        <p class="muted">演示账号 admin / 123456</p>
        <el-form :model="form" :rules="rules" ref="formRef" label-position="top" @keyup.enter="submit">
          <el-form-item label="账号" prop="username"><el-input v-model="form.username" placeholder="请输入账号" size="large" /></el-form-item>
          <el-form-item label="密码" prop="password"><el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large" /></el-form-item>
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="submit">登录</el-button>
        </el-form>
        <p class="foot">Spring Boot 3.2 · Activiti 8.7 · Vue 3</p>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { flowApi } from '../api/flow'

const router = useRouter()
const form = ref({ username: 'admin', password: '123456' })
const rules = { username: [{ required: true, message: '请输入账号', trigger: 'blur' }], password: [{ required: true, message: '请输入密码', trigger: 'blur' }] }
const formRef = ref()
const loading = ref(false)

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const d = await flowApi.login(form.value.username, form.value.password)
    localStorage.setItem('flow_token', d.token)
    router.push('/dashboard')
  } finally { loading.value = false }
}
</script>
<style scoped>
.login { height: 100%; display: flex; }
.left { width: 58%; background: #0E7C86; color: #F5F4EF; padding: 56px 64px; display: flex; flex-direction: column; justify-content: center; }
.logo { display: flex; align-items: center; gap: 14px; margin-bottom: 54px; }
.logo h1 { margin: 0; font-size: 26px; letter-spacing: 3px; }
.logo p { margin: 2px 0 0; font-size: 12px; opacity: .8; }
.left h2 { font-size: 34px; line-height: 1.35; margin: 0 0 18px; font-weight: 650; }
.desc { font-size: 14px; opacity: .85; max-width: 520px; }
.flow-line { display: flex; align-items: center; gap: 8px; margin-top: 38px; flex-wrap: wrap; }
.flow-line span { font-size: 12px; padding: 6px 12px; border: 1px solid rgba(245,244,239,.35); border-radius: 99px; }
.flow-line i { font-style: normal; opacity: .7; }
.metrics { display: flex; gap: 48px; margin-top: 52px; }
.metrics b { display: block; font-size: 26px; }
.metrics span { font-size: 12px; opacity: .75; }
.right { flex: 1; display: flex; align-items: center; justify-content: center; background: var(--flow-bg); }
.box { width: 360px; background: #fff; border: 1px solid var(--flow-line); border-radius: 10px; padding: 34px; }
.box h3 { margin: 0 0 4px; font-size: 20px; }
.foot { text-align: center; color: var(--flow-ink-3); font-size: 11px; margin: 20px 0 0; }
</style>
