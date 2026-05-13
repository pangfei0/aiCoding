<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-select v-model="filterStatus" placeholder="告警状态" clearable style="width:160px" @change="fetchData">
          <el-option label="触发中" value="firing" />
          <el-option label="已确认" value="acknowledged" />
          <el-option label="已恢复" value="resolved" />
        </el-select>
        <el-button @click="fetchData">刷新</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="message" label="告警内容" show-overflow-tooltip />
        <el-table-column label="告警值" width="100">
          <template #default="{row}">{{ row.metricValue }} / {{ row.threshold }}</template>
        </el-table-column>
        <el-table-column label="级别" width="80">
          <template #default="{row}">
            <el-tag :type="{critical:'danger',warn:'warning',info:'info'}[row.severity]" size="small">
              {{ {critical:'严重',warn:'警告',info:'提示'}[row.severity] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{row}">
            <el-tag :type="{firing:'danger',acknowledged:'warning',resolved:'success'}[row.status]" size="small">
              {{ {firing:'触发中',acknowledged:'已确认',resolved:'已恢复'}[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="触发时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{row}">
            <el-button v-if="row.status==='firing'" text type="warning" size="small" @click="acknowledge(row)">确认</el-button>
            <el-button v-if="row.status!=='resolved'" text type="success" size="small" @click="resolve(row)">恢复</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="page" v-model:page-size="size"
        :total="total" layout="total, prev, pager, next"
        @change="fetchData" style="margin-top:16px;justify-content:flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const loading = ref(false)
const page = ref(1), size = ref(10), total = ref(0)
const filterStatus = ref('')
const tableData = ref([])

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/monitor/alerts/records', {
      params: { page: page.value, size: size.value, status: filterStatus.value }
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

async function acknowledge(row) {
  await request.put(`/monitor/alerts/records/${row.id}/acknowledge`)
  ElMessage.success('已确认')
  fetchData()
}

async function resolve(row) {
  await request.put(`/monitor/alerts/records/${row.id}/resolve`)
  ElMessage.success('已恢复')
  fetchData()
}
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; margin-bottom: 16px; }
</style>
