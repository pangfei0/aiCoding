<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value" style="color:#409eff">{{ overview?.totalSsd || 0 }} GB</div>
            <div class="stat-label">SSD 总量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value" style="color:#67c23a">{{ overview?.totalHdd || 0 }} GB</div>
            <div class="stat-label">HDD 总量</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top:20px">
      <template #header><span>资源池存储资源详情</span></template>
      <el-table :data="overview?.poolDetails || []" border stripe>
        <el-table-column prop="poolName" label="资源池" />
        <el-table-column prop="totalStorage" label="总存储(GB)" />
        <el-table-column prop="ssdStorage" label="SSD(GB)" />
        <el-table-column prop="hddStorage" label="HDD(GB)" />
        <el-table-column prop="usedStorage" label="已使用(GB)" />
        <el-table-column label="使用率" width="180">
          <template #default="{row}">
            <el-progress :percentage="row.usageRate" :stroke-width="10"
              :color="row.usageRate > 80 ? '#f56c6c' : row.usageRate > 60 ? '#e6a23c' : '#67c23a'" />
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

onMounted(async () => {
  const res = await request.get('/operation/storage/overview')
  overview.value = res.data
})
</script>

<style scoped>
.stat-card { text-align: center; padding: 16px 0; }
.stat-value { font-size: 28px; font-weight: bold; }
.stat-label { font-size: 14px; color: #909399; margin-top: 8px; }
</style>
