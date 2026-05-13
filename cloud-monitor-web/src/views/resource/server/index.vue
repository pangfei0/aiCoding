<template>
  <div class="page">
    <el-card>
      <div class="toolbar">
        <div class="toolbar-left">
          <el-select v-model="filterPoolId" placeholder="选择资源池" clearable style="width:180px" @change="fetchData">
            <el-option v-for="p in pools" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
          <el-input v-model="keyword" placeholder="搜索名称/IP" style="width:240px" clearable @clear="fetchData" @keyup.enter="fetchData">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>
        <el-button type="primary" @click="showDialog()">新增服务器</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="hostname" label="主机名" />
        <el-table-column prop="cpuCores" label="CPU(核)" width="90" />
        <el-table-column prop="memoryGb" label="内存(GB)" width="90" />
        <el-table-column prop="storageGb" label="存储(GB)" width="90" />
        <el-table-column prop="os" label="操作系统" width="100" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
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

    <el-dialog :title="form.id ? '编辑服务器' : '新增服务器'" v-model="dialogVisible" width="560px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主机名"><el-input v-model="form.hostname" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="IP地址" prop="ip"><el-input v-model="form.ip" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="资源池" prop="poolId">
              <el-select v-model="form.poolId" style="width:100%">
                <el-option v-for="p in pools" :key="p.id" :label="p.name" :value="p.id" />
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
            <el-form-item label="存储(GB)"><el-input-number v-model="form.storageGb" :min="0" :precision="1" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="操作系统"><el-input v-model="form.os" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="服务器类型">
              <el-select v-model="form.serverType" style="width:100%">
                <el-option label="物理机" value="physical" />
                <el-option label="虚拟机" value="virtual" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width:100%">
                <el-option label="在线" value="online" />
                <el-option label="离线" value="offline" />
                <el-option label="维护中" value="maintenance" />
                <el-option label="已退役" value="decommissioned" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="标签"><el-input v-model="form.tags" /></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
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
const page = ref(1)
const size = ref(10)
const total = ref(0)
const keyword = ref('')
const filterPoolId = ref(null)
const tableData = ref([])
const pools = ref([])
const formRef = ref(null)
const form = reactive({
  id: null, poolId: null, name: '', hostname: '', ip: '',
  cpuCores: 0, memoryGb: 0, storageGb: 0, os: '', serverType: 'virtual',
  status: 'online', tags: '', remark: ''
})
const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  ip: [{ required: true, message: '请输入IP', trigger: 'blur' }],
  poolId: [{ required: true, message: '请选择资源池', trigger: 'change' }]
}

onMounted(() => { fetchPools(); fetchData() })

async function fetchPools() {
  const res = await request.get('/resource/pools/all')
  pools.value = res.data
}

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/resource/servers', {
      params: { page: page.value, size: size.value, poolId: filterPoolId.value, keyword: keyword.value }
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function statusType(s) { return { online: 'success', offline: 'info', maintenance: 'warning', decommissioned: 'danger' }[s] }
function statusText(s) { return { online: '在线', offline: '离线', maintenance: '维护中', decommissioned: '已退役' }[s] }

function showDialog(row) {
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}

function resetForm() {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: null, poolId: null, name: '', hostname: '', ip: '',
    cpuCores: 0, memoryGb: 0, storageGb: 0, os: '', serverType: 'virtual',
    status: 'online', tags: '', remark: ''
  })
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  const api = form.id ? request.put : request.post
  await api('/resource/servers', form)
  ElMessage.success(form.id ? '更新成功' : '创建成功')
  dialogVisible.value = false
  fetchData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确认删除该服务器？', '提示', { type: 'warning' })
  await request.delete(`/resource/servers/${row.id}`)
  ElMessage.success('删除成功')
  fetchData()
}
</script>

<style scoped>
.page { padding: 0; }
.toolbar { display: flex; justify-content: space-between; margin-bottom: 16px; }
.toolbar-left { display: flex; gap: 12px; }
</style>
