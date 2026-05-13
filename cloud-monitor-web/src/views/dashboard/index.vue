<template>
  <div>
    <h3>工作台</h3>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value" :style="{ color: stat.color }">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/api/request'

const stats = ref([
  { label: '服务器总数', value: 0, color: '#409eff' },
  { label: '资源池数量', value: 0, color: '#67c23a' },
  { label: '云电脑实例', value: 0, color: '#e6a23c' },
  { label: '活跃告警', value: 0, color: '#f56c6c' }
])

onMounted(async () => {
  try {
    const [servers, pools, instances, alerts] = await Promise.all([
      request.get('/resource/servers?size=1'),
      request.get('/resource/pools?size=1'),
      request.get('/operation/instances?size=1'),
      request.get('/monitor/alerts/records?status=firing&size=1')
    ])
    stats.value[0].value = servers.data?.total || 0
    stats.value[1].value = pools.data?.total || 0
    stats.value[2].value = instances.data?.total || 0
    stats.value[3].value = alerts.data?.total || 0
  } catch {}
})
</script>

<style scoped>
.stat-card { text-align: center; padding: 20px 0; }
.stat-value { font-size: 32px; font-weight: bold; }
.stat-label { font-size: 14px; color: #909399; margin-top: 8px; }
</style>
