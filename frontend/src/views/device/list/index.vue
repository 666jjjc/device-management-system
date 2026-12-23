<template>
  <div class="page-container">
    <div class="page-title">
      <div class="title-left">
        <h2>设备台账</h2>
        <span class="sub">统一管理机房、教室、宿舍的设备资产</span>
      </div>
      <div class="title-actions">
        <el-button v-perm="'device:list:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>新增设备
        </el-button>
        <el-button v-perm="'device:list:export'" @click="exportCsv">
          <el-icon><Download /></el-icon>导出 CSV
        </el-button>
        <el-button circle @click="loadData"><el-icon><Refresh /></el-icon></el-button>
      </div>
    </div>

    <div class="app-card filter-card">
      <el-form :inline="true" :model="query" class="filter-form">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="设备名称 / 编号 / 场所 / IP" clearable style="width: 240px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="设备分类">
          <el-tree-select
            v-model="query.categoryId"
            :data="categoryTree"
            :props="{ label: 'categoryName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="全部分类"
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="归属班级">
          <el-select v-model="query.deptId" clearable filterable placeholder="全部班级" style="width: 240px">
            <el-option v-for="item in classOptions" :key="item.id" :label="item.deptName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用场所">
          <el-select v-model="query.locationType" clearable placeholder="全部场所" style="width: 140px">
            <el-option label="机房" :value="1" />
            <el-option label="教室" :value="2" />
            <el-option label="宿舍" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部状态" style="width: 140px">
            <el-option label="在用" :value="1" />
            <el-option label="闲置" :value="2" />
            <el-option label="维修中" :value="3" />
            <el-option label="已报废" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="app-card table-card">
      <el-table v-loading="loading" :data="list" style="width: 100%" row-key="id">
        <el-table-column label="设备" min-width="230">
          <template #default="{ row }">
            <div class="device-cell">
              <div class="thumb">
                <img v-if="row.imageUrl" :src="row.imageUrl" :alt="row.deviceName" />
                <el-icon v-else><Monitor /></el-icon>
              </div>
              <div class="device-meta">
                <strong>{{ row.deviceName }}</strong>
                <span>{{ row.deviceCode }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column label="归属班级" min-width="190">
          <template #default="{ row }">
            <div class="dept-cell">
              <span>{{ row.deptName || '-' }}</span>
              <em v-if="row.collegeName">{{ row.collegeName }}</em>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="使用场所" min-width="190">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" :type="locationTag(row.locationType)">
              {{ locationText(row.locationType) }}
            </el-tag>
            <span class="room">{{ row.roomName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="品牌型号" min-width="150">
          <template #default="{ row }">
            <div class="brand-cell">
              <span>{{ row.brand || '-' }}</span>
              <em>{{ row.model || '' }}</em>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" effect="light" size="small">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="购置日期" width="110">
          <template #default="{ row }">{{ row.purchaseDate || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'device:list:detail'" link type="primary" @click="goDetail(row)">详情</el-button>
            <el-button v-perm="'device:list:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'device:list:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-tip">暂无设备数据，点击右上角「新增设备」开始录入</div>
        </template>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑设备' : '新增设备'" width="860px" top="5vh" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="18">
          <el-col :span="12">
            <el-form-item label="设备编号" prop="deviceCode">
              <el-input v-model="form.deviceCode" placeholder="如 SB-2024-0100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备名称" prop="deviceName">
              <el-input v-model="form.deviceName" placeholder="如 教学台式计算机" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备分类" prop="categoryId">
              <el-tree-select
                v-model="form.categoryId"
                :data="categoryTree"
                :props="{ label: 'categoryName', value: 'id', children: 'children' }"
                check-strictly
                placeholder="请选择分类"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="归属班级" prop="deptId">
              <el-select v-model="form.deptId" filterable placeholder="请选择班级" style="width: 100%">
                <el-option v-for="item in classOptions" :key="item.id" :label="item.deptName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="使用场所" prop="locationType">
              <el-radio-group v-model="form.locationType">
                <el-radio-button :value="1">机房</el-radio-button>
                <el-radio-button :value="2">教室</el-radio-button>
                <el-radio-button :value="3">宿舍</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="场所名称">
              <el-input v-model="form.roomName" placeholder="如 实训楼A305机房" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌">
              <el-input v-model="form.brand" placeholder="如 联想" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号">
              <el-input v-model="form.model" placeholder="如 启天M450" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="IP 地址">
              <el-input v-model="form.ip" placeholder="机房设备可填写" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="MAC 地址">
              <el-input v-model="form.mac" placeholder="可选" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购置日期">
              <el-date-picker v-model="form.purchaseDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="在用" :value="1" />
                <el-option label="闲置" :value="2" />
                <el-option label="维修中" :value="3" />
                <el-option label="已报废" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备价格">
              <el-input-number v-model="form.price" :min="0" :precision="2" :step="100" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="设备图片">
              <ImageUpload v-model="form.imageUrl" module="device" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="设备详情">
              <RichEditor v-model="form.detailHtml" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import RichEditor from '@/components/RichEditor.vue'
import { useUserStore } from '@/store/user'
import {
  devicePageApi,
  saveDeviceApi,
  updateDeviceApi,
  deleteDeviceApi,
  exportDeviceApi,
  categoryTreeApi
} from '@/api/device'
import { deptByTypeApi } from '@/api/system'

const router = useRouter()
const store = useUserStore()

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const categoryTree = ref([])
const classOptions = ref([])

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  categoryId: null,
  deptId: null,
  locationType: null,
  status: null
})

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive(defaultForm())

function defaultForm() {
  return {
    id: null,
    deviceCode: '',
    deviceName: '',
    categoryId: null,
    deptId: null,
    locationType: 1,
    roomName: '',
    brand: '',
    model: '',
    ip: '',
    mac: '',
    purchaseDate: '',
    price: 0,
    status: 1,
    imageUrl: '',
    detailHtml: '',
    remark: ''
  }
}

const rules = {
  deviceCode: [{ required: true, message: '请输入设备编号', trigger: 'blur' }],
  deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择设备分类', trigger: 'change' }],
  deptId: [{ required: true, message: '请选择归属班级', trigger: 'change' }],
  locationType: [{ required: true, message: '请选择使用场所', trigger: 'change' }]
}

const statusText = (status) => ['', '在用', '闲置', '维修中', '已报废'][status] || '未知'
const statusTag = (status) => ['', 'success', 'info', 'warning', 'danger'][status] || 'info'
const locationText = (type) => ['', '机房', '教室', '宿舍'][type] || '未知'
const locationTag = (type) => ['', 'primary', 'success', 'warning'][type] || 'info'

const loadData = async () => {
  loading.value = true
  try {
    const data = await devicePageApi(query)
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
  Object.assign(query, { pageNum: 1, keyword: '', categoryId: null, deptId: null, locationType: null, status: null })
  loadData()
}

const openCreate = () => {
  Object.assign(form, defaultForm())
  dialogVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, defaultForm(), row)
  dialogVisible.value = true
}

const submit = async () => {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      if (form.id) {
        await updateDeviceApi(form)
      } else {
        await saveDeviceApi(form)
      }
      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadData()
    } finally {
      saving.value = false
    }
  })
}

const remove = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除设备「${row.deviceName}」吗？删除后不可恢复。`, '删除确认', { type: 'warning' })
    await deleteDeviceApi(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch (e) {
    // 取消
  }
}

const goDetail = (row) => router.push(`/device/detail/${row.id}`)

const exportCsv = async () => {
  if (!store.hasPerm('device:list:export')) {
    ElMessage.warning('没有导出权限')
    return
  }
  const blob = await exportDeviceApi({ keyword: query.keyword, status: query.status, deptId: query.deptId })
  const url = window.URL.createObjectURL(new Blob([blob], { type: 'text/csv;charset=utf-8' }))
  const link = document.createElement('a')
  link.href = url
  link.download = `设备台账_${new Date().toISOString().slice(0, 10)}.csv`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}

onMounted(async () => {
  loadData()
  categoryTree.value = await categoryTreeApi()
  classOptions.value = await deptByTypeApi(3)
})
</script>

<style scoped lang="scss">
.title-actions {
  display: flex;
  gap: 10px;
}

.device-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.thumb {
  width: 42px;
  height: 42px;
  border-radius: 10px;
  background: linear-gradient(135deg, #e0efff, #f0f9ff);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #2563eb;
  font-size: 20px;
  overflow: hidden;
  flex-shrink: 0;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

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

.dept-cell,
.brand-cell {
  display: flex;
  flex-direction: column;

  em {
    font-style: normal;
    font-size: 11px;
    color: #94a3b8;
  }
}

.room {
  margin-left: 6px;
  font-size: 12px;
  color: #64748b;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
