<template>
  <div>
    <div class="page-head"><div><h2>指标看板</h2><div class="sub">发起量、办结量、驳回率与快照趋势</div></div></div>
    <div class="cards">
      <div v-for="c in cards" :key="c.label" class="card stat"><span>{{ c.label }}</span><b>{{ c.value }}</b></div>
    </div>
    <div class="card"><div class="sec-t">按流程定义统计（发起 vs 办结）</div><div ref="chartEl" style="height:320px"></div></div>
  </div>
</template>
<script setup>
import { computed, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { flowApi } from '../../api/flow'

const data = ref({}), chartEl = ref()
const cards = computed(() => [
  { label: '实例总数', value: data.value.instanceTotal ?? '-' },
  { label: '运行中', value: data.value.running ?? '-' },
  { label: '已完成', value: data.value.completed ?? '-' },
  { label: '驳回率(%)', value: data.value.rejectRate ?? '-' }
])
onMounted(async () => {
  data.value = await flowApi.metrics()
  const snaps = data.value.snapshots || []
  const names = snaps.map(s => '流程 ' + s.processDefinitionId)
  const chart = echarts.init(chartEl.value)
  chart.setOption({
    tooltip: { trigger: 'axis' }, legend: { data: ['发起数', '完成数'] },
    grid: { left: 50, right: 20, top: 40, bottom: 30 },
    xAxis: { type: 'category', data: names }, yAxis: { type: 'value' },
    series: [
      { name: '发起数', type: 'bar', data: snaps.map(s => s.startCount), itemStyle: { color: '#0E7C86' } },
      { name: '完成数', type: 'bar', data: snaps.map(s => s.finishCount), itemStyle: { color: '#1F8A5B' } }
    ]
  })
})
</script>
<style scoped>
.cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; margin-bottom: 14px; }
.stat span { color: var(--flow-ink-2); font-size: 12px; }
.stat b { display: block; font-size: 26px; color: var(--flow-primary); margin-top: 4px; }
.sec-t { font-weight: 650; margin-bottom: 10px; }
</style>
