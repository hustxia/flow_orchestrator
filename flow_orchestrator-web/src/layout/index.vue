<template>
  <div class="shell">
    <header class="topbar">
      <div class="brand" @click="go('/dashboard')">
        <svg width="26" height="26" viewBox="0 0 32 32" fill="none">
          <rect x="2" y="2" width="28" height="28" rx="7" fill="#0E7C86"/>
          <circle cx="9" cy="16" r="3" fill="#F5F4EF"/><circle cx="23" cy="9" r="3" fill="#C86A3B"/><circle cx="23" cy="23" r="3" fill="#F5F4EF"/>
          <path d="M12 15L20 10M12 17L20 22" stroke="#F5F4EF" stroke-width="1.8"/>
        </svg>
        <div><b>织流</b><span>FlowOrchestrator</span></div>
      </div>
      <nav class="systems">
        <button v-for="g in GROUPS" :key="g.id" :class="{ active: activeGroup === g.id }" @click="switchGroup(g.id)">
          {{ g.name }}
        </button>
      </nav>
      <div class="top-actions">
        <el-badge :value="pendingCount" :hidden="!pendingCount">
          <el-button text @click="go('/work/todo')">待办</el-button>
        </el-badge>
        <el-button text @click="drawer = true">页面索引</el-button>
        <span class="user">林致远 · 流程管理员</span>
        <el-button size="small" text @click="logout">退出</el-button>
      </div>
    </header>
    <div class="body">
      <aside class="sidebar">
        <div class="side-title">{{ groupName }}<small>{{ groupDesc }}</small></div>
        <div v-for="item in menu" :key="item.path" class="side-item"
             :class="{ active: $route.path === item.path }" @click="go(item.path)">
          <span class="dot" />{{ item.meta.title }}
        </div>
      </aside>
      <main class="main"><router-view /></main>
    </div>
    <el-drawer v-model="drawer" title="全站页面索引" size="320px" direction="rtl">
      <div v-for="g in GROUPS" :key="g.id" class="drawer-group">
        <div class="drawer-title">{{ g.name }}</div>
        <div v-for="item in pagesOf(g.id)" :key="item.path" class="drawer-item" @click="go(item.path); drawer=false">
          {{ item.meta.title }}
        </div>
      </div>
    </el-drawer>
  </div>
</template>
<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { GROUPS } from '../router'
import { flowApi } from '../api/flow'

const route = useRoute()
const router = useRouter()
const drawer = ref(false)
const pendingCount = ref(0)
const activeGroup = ref(route.meta.group && route.meta.group !== 'dashboard' ? route.meta.group : 'design')
const allPages = router.getRoutes().filter(r => r.meta && r.meta.group && r.meta.group !== 'dashboard')

const menu = computed(() => allPages.filter(r => r.meta.group === activeGroup.value))
const groupName = computed(() => GROUPS.find(g => g.id === activeGroup.value)?.name || '')
const groupDesc = computed(() => GROUPS.find(g => g.id === activeGroup.value)?.desc || '')

function pagesOf(gid) { return allPages.filter(r => r.meta.group === gid) }
function switchGroup(gid) {
  activeGroup.value = gid
  const first = pagesOf(gid)[0]
  if (first) go(first.path)
}
function go(path) { router.push(path) }
function logout() { localStorage.removeItem('flow_token'); router.push('/login') }

onMounted(async () => {
  try {
    const d = await flowApi.dashboard()
    pendingCount.value = d.pendingTasks || 0
  } catch (e) { /* token 失效由拦截器处理 */ }
})
</script>
<style scoped>
.shell { height: 100%; display: flex; flex-direction: column; }
.topbar { height: 56px; background: #0E7C86; color: #F5F4EF; display: flex; align-items: center; padding: 0 18px; gap: 24px; flex-shrink: 0; }
.brand { display: flex; align-items: center; gap: 9px; cursor: pointer; min-width: 156px; }
.brand b { display: block; font-size: 16px; line-height: 1.1; letter-spacing: 1px; }
.brand span { display: block; font-size: 10px; opacity: .75; }
.systems { display: flex; gap: 4px; flex: 1; }
.systems button { border: 0; background: transparent; color: rgba(245,244,239,.82); padding: 8px 13px; border-radius: 6px; cursor: pointer; font-size: 13px; }
.systems button:hover { background: rgba(255,255,255,.12); }
.systems button.active { background: #F5F4EF; color: #0E7C86; font-weight: 650; }
.top-actions { display: flex; align-items: center; gap: 10px; font-size: 12px; }
.top-actions :deep(.el-button) { color: #F5F4EF; }
.top-actions .user { opacity: .85; padding-left: 6px; border-left: 1px solid rgba(255,255,255,.25); }
.body { flex: 1; display: flex; min-height: 0; }
.sidebar { width: 188px; background: var(--flow-surface); border-right: 1px solid var(--flow-line); flex-shrink: 0; overflow-y: auto; }
.side-title { padding: 16px 16px 10px; font-weight: 700; font-size: 14px; border-bottom: 1px solid var(--flow-line); }
.side-title small { display: block; font-weight: 400; color: var(--flow-ink-3); font-size: 11px; margin-top: 3px; }
.side-item { padding: 10px 16px; font-size: 13px; color: var(--flow-ink-2); cursor: pointer; display: flex; align-items: center; gap: 8px; border-left: 3px solid transparent; }
.side-item:hover { background: var(--flow-bg); }
.side-item.active { color: var(--flow-primary); background: #E6F2F3; border-left-color: var(--flow-primary); font-weight: 600; }
.side-item .dot { width: 5px; height: 5px; border-radius: 50%; background: currentColor; opacity: .6; }
.main { flex: 1; padding: 18px; overflow: auto; }
.drawer-title { font-weight: 700; color: var(--flow-primary); margin: 14px 0 6px; }
.drawer-item { padding: 6px 10px; cursor: pointer; border-radius: 4px; font-size: 13px; }
.drawer-item:hover { background: #E6F2F3; }
</style>
