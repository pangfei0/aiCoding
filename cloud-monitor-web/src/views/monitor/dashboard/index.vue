<template>
  <div>
    <div class="toolbar">
      <el-radio-group v-model="timeRange" @change="fetchData">
        <el-radio-button value="1h">1小时</el-radio-button>
        <el-radio-button value="6h">6小时</el-radio-button>
        <el-radio-button value="24h">24小时</el-radio-button>
        <el-radio-button value="7d">7天</el-radio-button>
      </el-radio-group>
      <el-select v-model="filterPoolId" placeholder="选择资源池" clearable style="width:200px" @change="fetchData">
        <el-option v-for="p in pools" :key="p.id" :label="p.name" :value="p.id" />
      </el-select>
    </div>

    <el-row :gutter="20" style="margin-top:16px">
      <el-col :span="12">
        <el-card header="CPU 使用率 / 分配率">
          <v-chart :option="cpuChartOption" style="height:300px" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="内存 使用率 / 分配率">
          <v-chart :option="memChartOption" style="height:300px" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <el-card header="存储 IOPS">
          <v-chart :option="iopsChartOption" style="height:300px" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="存储 延迟 (ms)">
          <v-chart :option="latencyChartOption" style="height:300px" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin:20px 0">
      <el-col :span="12">
        <el-card header="存储 吞吐量 (MB/s)">
          <v-chart :option="throughputChartOption" style="height:300px" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="存储 使用率">
          <v-chart :option="storageChartOption" style="height:300px" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import request from '@/api/request'

use([CanvasRenderer, LineChart, BarChart, GridComponent, TooltipComponent, LegendComponent])

const timeRange = ref('1h')
const filterPoolId = ref(null)
const pools = ref([])
const computeData = ref(null)
const storageData = ref(null)

onMounted(async () => {
  const res = await request.get('/resource/pools/all')
  pools.value = res.data
  fetchData()
})

async function fetchData() {
  const [cRes, sRes] = await Promise.all([
    request.get('/monitor/metrics/compute', { params: { poolId: filterPoolId.value, timeRange: timeRange.value } }),
    request.get('/monitor/metrics/storage', { params: { poolId: filterPoolId.value, timeRange: timeRange.value } })
  ])
  computeData.value = cRes.data
  storageData.value = sRes.data
}

function makeChartOption(series, yName) {
  const allTimes = new Set()
  const sList = []
  const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#9254de']
  let idx = 0
  for (const [key, points] of Object.entries(series || {})) {
    const times = points.map(p => p.time)
    const values = points.map(p => p.value)
    times.forEach(t => allTimes.add(t))
    sList.push({ name: key, data: values, type: 'line', smooth: true, color: colors[idx % colors.length] })
    idx++
  }
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: sList.map(s => s.name), bottom: 0 },
    grid: { top: 20, right: 20, bottom: 40, left: 50 },
    xAxis: { type: 'category', data: [...allTimes].slice(-60), boundaryGap: false },
    yAxis: { type: 'value', name: yName },
    series: sList
  }
}

const cpuChartOption = computed(() => {
  const s = { ...computeData.value?.series }
  delete s?.memory_usage
  delete s?.memory_allocation
  return makeChartOption(s, '%')
})

const memChartOption = computed(() => {
  const s = { ...computeData.value?.series }
  delete s?.cpu_usage
  delete s?.cpu_allocation
  return makeChartOption(s, '%')
})

const iopsChartOption = computed(() => {
  const s = { ...storageData.value?.series }
  const filtered = {}
  if (s?.iops_read) filtered['读IOPS'] = s.iops_read
  if (s?.iops_write) filtered['写IOPS'] = s.iops_write
  return makeChartOption(filtered, 'IOPS')
})

const latencyChartOption = computed(() => {
  const s = { ...storageData.value?.series }
  const filtered = {}
  if (s?.latency_read) filtered['读延迟'] = s.latency_read
  if (s?.latency_write) filtered['写延迟'] = s.latency_write
  return makeChartOption(filtered, 'ms')
})

const throughputChartOption = computed(() => {
  const s = { ...storageData.value?.series }
  const filtered = {}
  if (s?.throughput_read) filtered['读吞吐'] = s.throughput_read
  if (s?.throughput_write) filtered['写吞吐'] = s.throughput_write
  return makeChartOption(filtered, 'MB/s')
})

const storageChartOption = computed(() => {
  const s = { ...storageData.value?.series }
  const filtered = {}
  if (s?.storage_usage) filtered['使用率'] = s.storage_usage
  return makeChartOption(filtered, '%')
})
</script>

<style scoped>
.toolbar { display: flex; gap: 16px; align-items: center; }
</style>
