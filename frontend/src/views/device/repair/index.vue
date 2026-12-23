<template>
  <div class="page-container">
    <div class="page-title">
      <div class="title-left">
        <h2>维修工单</h2>
        <span class="sub">跟踪设备故障报修与处理进度</span>
      </div>
      <div class="title-actions">
        <el-button v-perm="'device:repair:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>新建报修
        </el-button>
        <el-button circle @click="loadData"><el-icon><Refresh /></el-icon></el-button>
      </div>
    </div>

    <div class="app-card filter-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="设备名称 / 故障描述 / 报修人" clearable style="width: 260px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="query.repairStatus" clearable placeholder="全部状态" style="width: 150px">
            <el-option label="待处理" :value="0" />
            <el-option label="维修中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="app-card table-card">
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column label="设备" min-width="210">
          <template #default="{ row }">
            <div class="device-meta">
              <strong>{{ row.deviceName || '设备 #' + row.deviceId }}</strong>
              <span>{{ row.deviceCode }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="归属班级" min-width="170" show-overflow-tooltip />
        <el-table-column prop="faultDesc" label="故障描述" min-width="230" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="repairTag(row.repairStatus)" size="small">{{ repairText(row.repairStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reporter" label="报修人" width="110" />
        <el-table-column prop="repairer" label="维修人" width="110">
          <template #default="{ row }">{{ row.repairer || '-' }}</template>
        </el-table-column>
        <el-table-column label="费用" width="100">
          <template #default="{ row }">{{ row.cost ? '¥ ' + row.cost : '-' }}</template>
        </el-table-column>
        <el-table-column label="报修时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'device:repair:edit'" link type="primary" @click="openProcess(row)">
              {{ row.repairStatus === 2 ? '查看' : '处理' }}
            </el-button>
            <el-button v-perm="'device:repair:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-tip">暂无维修工单</div>
        </template>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <el-dialog v-model="createVisible" title="新建报修" width="520px">
      <el-form ref="createRef" :model="createForm" :rules="createRules" label-width="90px" v-loading="devicesLoading">
        <el-form-item label="报修设备" prop="deviceId">
          <el-select v-model="createForm.deviceId" filterable placeholder="请选择设备" style="width: 100%">
            <el-option v-for="item in devices" :key="item.id" :label="`${item.deviceName}（${item.deviceCode}）`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="故障描述" prop="faultDesc">
          <el-input v-model="createForm.faultDesc" type="textarea" :rows="4" placeholder="描述故障现象" />
        </el-form-item>
        <el-form-item label="报修人" prop="reporter">
          <el-input v-model="createForm.reporter" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitCreate">提交报修</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="processVisible" title="处理维修工单" width="560px">
      <el-form ref="processRef" :model="processForm" label-width="90px">
        <el-form-item label="设备">
          <el-input :model-value="processForm.deviceName" disabled />
        </el-form-item>
        <el-form-item label="故障描述">
          <el-input :model-value="processForm.faultDesc" type="textarea" :rows="2" disabled />
        </el-form-item>
        <el-form-item label="处理状态">
          <el-radio-group v-model="processForm.repairStatus">
            <el-radio-button :value="0">待处理</el-radio-button>
            <el-radio-button :value="1">维修中</el-radio-button>
            <el-radio-button :value="2">已完成</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="维修人">
          <el-input v-model="processForm.repairer" placeholder="填写维修人员姓名" />
        </el-form-item>
        <el-form-item label="维修费用">
          <el-input-number v-model="processForm.cost" :min="0" :precision="2" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="维修结果">
          <el-input v-model="processForm.result" type="textarea" :rows="3" placeholder="如：更换内存条，测试恢复正常" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitProcess">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/common'
import { useUserStore } from '@/store/user'
import { repairPageApi, saveRepairApi, updateRepairApi, deleteRepairApi, devicePageApi } from '@/api/device'

const store = useUserStore()

const loading = ref(false)
const saving = ref(false)
const devicesLoading = ref(false)
const list = ref([])
const total = ref(0)
const devices = ref([])

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', repairStatus: null })

const createVisible = ref(false)
const createRef = ref(null)
const createForm = reactive({ deviceId: null, deptId: null, faultDesc: '', reporter: '' })
const createRules = {
  deviceId: [{ required: true, message: '请选择报修设备', trigger: 'change' }],
  faultDesc: [{ required: true, message: '请填写故障描述', trigger: 'blur' }],
  reporter: [{ required: true, message: '请填写报修人', trigger: 'blur' }]
}

const processVisible = ref(false)
const processRef = ref(null)
const processForm = reactive({ id: null, deviceName: '', faultDesc: '', repairStatus: 0, repairer: '', cost: 0, result: '' })

const repairText = (s) => ['待处理', '维修中', '已完成'][s] || '待处理'
const repairTag = (s) => ['warning', 'primary', 'success'][s] || 'info'

const loadData = async () => {
  loading.value = true
  try {
    const data = await repairPageApi(query)
    list.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const search = () => {
  query.pageNum = 1
  loadData()
}

const resetQuery = () => {
  Object.assign(query, { pageNum: 1, keyword: '', repairStatus: null })
  loadData()
}

const loadDevices = async () => {
  devicesLoading.value = true
  try {
    const data = await devicePageApi({ pageNum: 1, pageSize: 1000 })
    devices.value = data.records || []
  } finally {
    devicesLoading.value = false
  }
}

const openCreate = async () => {
  Object.assign(createForm, { deviceId: null, deptId: null, faultDesc: '', reporter: store.nickname || '' })
  await loadDevices()
  createVisible.value = true
}

const submitCreate = async () => {
  await createRef.value.validate(async (valid) => {
    if (!valid) return
    const device = devices.value.find((d) => d.id === createForm.deviceId)
    saving.value = true
    try {
      await saveRepairApi({ ...createForm, deptId: device ? device.deptId : null })
      ElMessage.success('报修已提交')
      createVisible.value = false
      loadData()
    } finally {
      saving.value = false
    }
  })
}

const openProcess = (row) => {
  Object.assign(processForm, {
    id: row.id,
    deviceName: row.deviceName,
    faultDesc: row.faultDesc,
    repairStatus: row.repairStatus,
    repairer: row.repairer || '',
    cost: row.cost || 0,
    result: row.result || ''
  })
  processVisible.value = true
}

const submitProcess = async () => {
  saving.value = true
  try {
    await updateRepairApi({
      id: processForm.id,
      repairStatus: processForm.repairStatus,
      repairer: processForm.repairer,
      cost: processForm.cost,
      result: processForm.result
    })
    ElMessage.success('工单已更新')
    processVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

const remove = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该维修工单吗？', '删除确认', { type: 'warning' })
    await deleteRepairApi(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch (e) {
    // 取消
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.device-meta {
  display: flex;
  flex-direction: column;

  strong {
    font-size: 13px;
    color: #1f2937;
  }

  span {
    font-size: 11px;
    color: #94a3b8;
    font-family: Consolas, monospace;
  }
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
