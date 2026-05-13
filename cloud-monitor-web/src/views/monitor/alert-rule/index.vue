<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索规则名称" style="width:240px" clearable @clear="fetchData" @keyup.enter="fetchData" />
        <el-button type="primary" @click="showDialog()">新增规则</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="name" label="规则名称" />
        <el-table-column prop="metricType" label="指标类型" width="100">
          <template #default="{row}">{{ {compute:'计算',storage:'存储'}[row.metricType] || row.metricType }}</template>
        </el-table-column>
        <el-table-column prop="metricKey" label="指标" width="140">
          <template #default="{row}">{{ metricsMap[row.metricKey] || row.metricKey }}</template>
        </el-table-column>
        <el-table-column label="阈值条件" width="150">
          <template #default="{row}">{{ row.operator }} {{ row.threshold }}</template>
        </el-table-column>
        <el-table-column prop="severity" label="级别" width="80">
          <template #default="{row}">
            <el-tag :type="{critical:'danger',warn:'warning',info:'info'}[row.severity]">
              {{ {critical:'严重',warn:'警告',info:'提示'}[row.severity] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="enabled" label="状态" width="80">
          <template #default="{row}">
            <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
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

    <el-dialog :title="form.id ? '编辑规则' : '新增规则'" v-model="dialogVisible" width="520px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="规则名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="指标类型" prop="metricType">
          <el-select v-model="form.metricType" style="width:100%">
            <el-option label="计算资源" value="compute" />
            <el-option label="存储资源" value="storage" />
          </el-select>
        </el-form-item>
        <el-form-item label="监控指标" prop="metricKey">
          <el-select v-model="form.metricKey" style="width:100%">
            <el-option label="CPU使用率" value="cpu_usage" />
            <el-option label="CPU分配率" value="cpu_allocation" />
            <el-option label="内存使用率" value="memory_usage" />
            <el-option label="内存分配率" value="memory_allocation" />
            <el-option label="存储使用率" value="storage_usage" />
            <el-option label="读取IOPS" value="iops_read" />
            <el-option label="写入IOPS" value="iops_write" />
            <el-option label="读延迟" value="latency_read" />
            <el-option label="写延迟" value="latency_write" />
            <el-option label="读吞吐量" value="throughput_read" />
            <el-option label="写吞吐量" value="throughput_write" />
          </el-select>
        </el-form-item>
        <el-form-item label="阈值条件">
          <el-row :gutter="8" style="width:100%">
            <el-col :span="8">
              <el-select v-model="form.operator" style="width:100%">
                <el-option label="大于" value=">" />
                <el-option label="大于等于" value=">=" />
                <el-option label="小于" value="<" />
                <el-option label="小于等于" value="<=" />
              </el-select>
            </el-col>
            <el-col :span="8">
              <el-input-number v-model="form.threshold" :precision="1" style="width:100%" />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="告警级别" prop="severity">
          <el-select v-model="form.severity" style="width:100%">
            <el-option label="严重" value="critical" />
            <el-option label="警告" value="warn" />
            <el-option label="提示" value="info" />
          </el-select>
        </el-form-item>
        <el-form-item label="持续时间(秒)">
          <el-input-number v-model="form.durationSeconds" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="通知URL">
          <el-input v-model="form.notifyChannels" placeholder="Webhook URL" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" :active-value="1" :inactive-value="0" />
        </el-form-item>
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
const keyword = ref('')
const tableData = ref([])
const formRef = ref(null)
const form = reactive({
  id: null, name: '', metricType: 'compute', metricKey: 'cpu_usage',
  targetType: 'server', targetId: 0, threshold: 80, operator: '>',
  durationSeconds: 60, severity: 'warn', notifyChannels: '', enabled: 1
})
const rules = { name: [{ required: true, message: '请输入名称', trigger: 'blur' }] }
const metricsMap = {
  cpu_usage: 'CPU使用率', cpu_allocation: 'CPU分配率',
  memory_usage: '内存使用率', memory_allocation: '内存分配率',
  storage_usage: '存储使用率', iops_read: '读取IOPS', iops_write: '写入IOPS',
  latency_read: '读延迟', latency_write: '写延迟',
  throughput_read: '读吞吐量', throughput_write: '写吞吐量'
}

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/monitor/alerts/rules', { params: { page: page.value, size: size.value, keyword: keyword.value } })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function showDialog(row) {
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}

function resetForm() {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: null, name: '', metricType: 'compute', metricKey: 'cpu_usage',
    targetType: 'server', targetId: 0, threshold: 80, operator: '>',
    durationSeconds: 60, severity: 'warn', notifyChannels: '', enabled: 1
  })
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  const api = form.id ? request.put : request.post
  await api('/monitor/alerts/rules', form)
  ElMessage.success(form.id ? '更新成功' : '创建成功')
  dialogVisible.value = false
  fetchData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确认删除该规则？', '提示', { type: 'warning' })
  await request.delete(`/monitor/alerts/rules/${row.id}`)
  ElMessage.success('删除成功')
  fetchData()
}
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; margin-bottom: 16px; }
</style>
