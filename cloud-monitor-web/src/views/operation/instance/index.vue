<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="4" v-for="s in statusList" :key="s.key">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value" :style="{color:s.color}">{{ stats?.statusCount?.[s.key] || 0 }}</div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top:20px">
      <div class="toolbar">
        <div class="toolbar-left">
          <el-select v-model="filterPoolId" placeholder="选择资源池" clearable style="width:180px" @change="fetchData">
            <el-option v-for="p in pools" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
          <el-select v-model="filterStatus" placeholder="选择状态" clearable style="width:140px" @change="fetchData">
            <el-option v-for="s in statusList" :key="s.key" :label="s.label" :value="s.key" />
          </el-select>
          <el-input v-model="keyword" placeholder="搜索实例" style="width:220px" clearable @clear="fetchData" @keyup.enter="fetchData" />
        </div>
        <el-button type="primary" @click="showDialog()">新增实例</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="instanceId" label="实例ID" width="160" />
        <el-table-column prop="instanceName" label="实例名称" />
        <el-table-column prop="cpuCores" label="CPU(核)" width="80" />
        <el-table-column prop="memoryGb" label="内存(GB)" width="90" />
        <el-table-column prop="systemDiskGb" label="系统盘(GB)" width="100" />
        <el-table-column prop="dataDiskGb" label="数据盘(GB)" width="100" />
        <el-table-column prop="osType" label="OS" width="80" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{row}">
            <el-tag :type="statusTag(row.status)">{{ statusMap[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP" width="140" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{row}">
            <el-button text type="primary" size="small" @click="showDialog(row)">编辑</el-button>
            <el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="page" v-model:page-size="size"
        :total="total" layout="total, prev, pager, next"
        @change="fetchData" style="margin-top:16px;justify-content:flex-end"
      />
    </el-card>

    <el-dialog :title="form.id ? '编辑实例' : '新增实例'" v-model="dialogVisible" width="560px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="实例ID" prop="instanceId"><el-input v-model="form.instanceId" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实例名称"><el-input v-model="form.instanceName" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="资源池" prop="poolId">
              <el-select v-model="form.poolId" style="width:100%">
                <el-option v-for="p in pools" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width:100%">
                <el-option v-for="s in statusList" :key="s.key" :label="s.label" :value="s.key" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="CPU(核)"><el-input-number v-model="form.cpuCores" :min="0" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="内存(GB)"><el-input-number v-model="form.memoryGb" :min="0" :precision="1" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="OS"><el-input v-model="form.osType" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="系统盘(GB)"><el-input-number v-model="form.systemDiskGb" :min="0" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数据盘(GB)"><el-input-number v-model="form.dataDiskGb" :min="0" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="IP"><el-input v-model="form.ip" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户名"><el-input v-model="form.userName" /></el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api/request'

const loading = ref(false)
const dialogVisible = ref(false)
const page = ref(1), size = ref(10), total = ref(0)
const keyword = ref(''), filterPoolId = ref(null), filterStatus = ref('')
const tableData = ref([]), pools = ref([]), stats = ref(null)
const formRef = ref(null)
const form = reactive({
  id: null, poolId: null, instanceId: '', instanceName: '',
  cpuCores: 4, memoryGb: 8, systemDiskGb: 50, dataDiskGb: 100,
  osType: 'Windows', status: 'running', ip: '', userName: ''
})
const rules = {
  instanceId: [{ required: true, message: '请输入实例ID', trigger: 'blur' }],
  poolId: [{ required: true, message: '请选择资源池', trigger: 'change' }]
}
const statusList = [
  { key: 'running', label: '运行中', color: '#67c23a' },
  { key: 'stopped', label: '已停止', color: '#909399' },
  { key: 'creating', label: '创建中', color: '#409eff' },
  { key: 'starting', label: '启动中', color: '#e6a23c' },
  { key: 'stopping', label: '停止中', color: '#e6a23c' },
  { key: 'released', label: '已释放', color: '#f56c6c' }
]
const statusMap = Object.fromEntries(statusList.map(s => [s.key, s.label]))
const statusTag = (s) => ({ running: 'success', stopped: 'info', creating: '', starting: 'warning', stopping: 'warning', released: 'danger' }[s] || '')

onMounted(() => { fetchPools(); fetchData(); fetchStats() })

async function fetchPools() {
  const res = await request.get('/resource/pools/all')
  pools.value = res.data
}

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/operation/instances', {
      params: { page: page.value, size: size.value, poolId: filterPoolId.value, status: filterStatus.value, keyword: keyword.value }
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

async function fetchStats() {
  const res = await request.get('/operation/instances/stats')
  stats.value = res.data
}

function showDialog(row) {
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}

function resetForm() {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: null, poolId: null, instanceId: '', instanceName: '',
    cpuCores: 4, memoryGb: 8, systemDiskGb: 50, dataDiskGb: 100,
    osType: 'Windows', status: 'running', ip: '', userName: ''
  })
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  const api = form.id ? request.put : request.post
  await api('/operation/instances', form)
  ElMessage.success(form.id ? '更新成功' : '创建成功')
  dialogVisible.value = false
  fetchData()
  fetchStats()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确认删除该实例？', '提示', { type: 'warning' })
  await request.delete(`/operation/instances/${row.id}`)
  ElMessage.success('删除成功')
  fetchData()
  fetchStats()
}
</script>

<style scoped>
.stat-card { text-align: center; padding: 12px 0; }
.stat-value { font-size: 24px; font-weight: bold; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.toolbar { display: flex; justify-content: space-between; margin-bottom: 16px; }
.toolbar-left { display: flex; gap: 12px; }
</style>
