<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6" v-for="card in cards" :key="card.label">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value" :style="{color:card.color}">{{ card.value }}{{ card.unit }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top:20px">
      <template #header><span>资源池计算资源分配详情</span></template>
      <el-table :data="overview?.poolDetails || []" border stripe>
        <el-table-column prop="poolName" label="资源池" />
        <el-table-column prop="serverCount" label="服务器数" width="100" />
        <el-table-column label="CPU(已分配/总量)" width="200">
          <template #default="{row}">
            {{ row.cpuAllocated }} / {{ row.cpuTotal }} 核
            <el-progress :percentage="row.cpuTotal ? +(row.cpuAllocated/row.cpuTotal*100).toFixed(1) : 0" :stroke-width="6" />
          </template>
        </el-table-column>
        <el-table-column label="内存(已分配/总量)" width="220">
          <template #default="{row}">
            {{ row.memoryAllocated }} / {{ row.memoryTotal }} GB
            <el-progress :percentage="row.memoryTotal ? +(row.memoryAllocated/row.memoryTotal*100).toFixed(1) : 0" :stroke-width="6" />
          </template>
        </el-table-column>
        <el-table-column label="CPU分配率" width="120">
          <template #default="{row}">
            <el-tag :type="rateType(row.cpuTotal ? row.cpuAllocated/row.cpuTotal*100 : 0)">
              {{ row.cpuTotal ? (row.cpuAllocated/row.cpuTotal*100).toFixed(1) : 0 }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="内存分配率" width="120">
          <template #default="{row}">
            <el-tag :type="rateType(row.memoryTotal ? row.memoryAllocated/row.memoryTotal*100 : 0)">
              {{ row.memoryTotal ? (row.memoryAllocated/row.memoryTotal*100).toFixed(1) : 0 }}%
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/api/request'

const overview = ref(null)
const cards = ref([
  { label: 'CPU总核数', value: 0, unit: '核', color: '#409eff' },
  { label: 'CPU已分配', value: 0, unit: '核', color: '#67c23a' },
  { label: '内存总量', value: 0, unit: 'GB', color: '#e6a23c' },
  { label: '内存已分配', value: 0, unit: 'GB', color: '#f56c6c' }
])

onMounted(async () => {
  const res = await request.get('/operation/compute/overview')
  overview.value = res.data
  if (res.data) {
    cards.value[0].value = res.data.totalCpu
    cards.value[1].value = res.data.allocatedCpu
    cards.value[2].value = res.data.totalMemory
    cards.value[3].value = res.data.allocatedMemory
  }
})

function rateType(v) {
  if (v > 80) return 'danger'
  if (v > 60) return 'warning'
  return 'success'
}
</script>

<style scoped>
.stat-card { text-align: center; padding: 16px 0; }
.stat-value { font-size: 28px; font-weight: bold; }
.stat-label { font-size: 14px; color: #909399; margin-top: 8px; }
</style>
