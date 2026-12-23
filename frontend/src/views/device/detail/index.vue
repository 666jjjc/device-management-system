<template>
  <div v-loading="loading" class="page-container detail-page">
    <div class="detail-head">
      <el-button link @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>返回列表
      </el-button>
    </div>

    <div class="hero-card">
      <div class="hero-media">
        <img v-if="device.imageUrl" :src="device.imageUrl" :alt="device.deviceName" />
        <div v-else class="media-empty">
          <el-icon><Monitor /></el-icon>
          <span>暂无设备图片</span>
        </div>
      </div>

      <div class="hero-info">
        <div class="hero-top">
          <el-tag :type="statusTag(device.status)" effect="dark" size="large">{{ statusText(device.status) }}</el-tag>
          <el-tag effect="plain" type="info">{{ device.deviceCode }}</el-tag>
          <el-tag effect="plain" :type="locationTag(device.locationType)">{{ locationText(device.locationType) }}</el-tag>
        </div>
        <h1>{{ device.deviceName || '设备详情' }}</h1>
        <div class="hero-meta">
          <span><el-icon><Files /></el-icon>{{ device.categoryName || '未分类' }}</span>
          <span><el-icon><School /></el-icon>{{ device.collegeName || '-' }} / {{ device.deptName || '-' }}</span>
          <span><el-icon><Location /></el-icon>{{ device.roomName || '未填写场所' }}</span>
          <span><el-icon><Calendar /></el-icon>购置于 {{ device.purchaseDate || '未登记' }}</span>
        </div>

        <div class="hero-actions">
          <el-button v-perm="'device:list:edit'" type="primary" @click="openEdit">
            <el-icon><Edit /></el-icon>编辑设备
          </el-button>
          <el-button v-perm="'device:repair:add'" type="warning" plain @click="openRepair">
            <el-icon><Tools /></el-icon>提交报修
          </el-button>
          <el-button @click="printPage"><el-icon><Printer /></el-icon>打印档案</el-button>
        </div>
      </div>

      <div class="hero-stats">
        <div class="mini-stat">
          <span>品牌</span>
          <strong>{{ device.brand || '-' }}</strong>
        </div>
        <div class="mini-stat">
          <span>型号</span>
          <strong>{{ device.model || '-' }}</strong>
        </div>
        <div class="mini-stat">
          <span>IP 地址</span>
          <strong>{{ device.ip || '-' }}</strong>
        </div>
        <div class="mini-stat">
          <span>设备价值</span>
          <strong>{{ device.price ? '¥ ' + device.price : '-' }}</strong>
        </div>
      </div>
    </div>

    <div class="content-grid">
      <div class="app-card info-card">
        <div class="section-head">
          <h3>资产档案</h3>
          <span>设备基础信息</span>
        </div>
        <el-descriptions :column="2" border size="default">
          <el-descriptions-item label="设备编号">{{ device.deviceCode }}</el-descriptions-item>
          <el-descriptions-item label="设备名称">{{ device.deviceName }}</el-descriptions-item>
          <el-descriptions-item label="设备分类">{{ device.categoryName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="归属班级">{{ device.deptName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="所属学院">{{ device.collegeName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="使用场所">{{ locationText(device.locationType) }} · {{ device.roomName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="品牌 / 型号">{{ (device.brand || '-') + ' / ' + (device.model || '-') }}</el-descriptions-item>
          <el-descriptions-item label="IP / MAC">{{ (device.ip || '-') + ' / ' + (device.mac || '-') }}</el-descriptions-item>
          <el-descriptions-item label="购置日期">{{ device.purchaseDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="设备价格">{{ device.price ? '¥ ' + device.price : '-' }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="statusTag(device.status)" size="small">{{ statusText(device.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="登记时间">{{ formatDateTime(device.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ device.remark || '无' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="app-card repair-card">
        <div class="section-head">
          <h3>维修记录</h3>
          <span>共 {{ repairs.length }} 条</span>
        </div>
        <el-empty v-if="!repairs.length" description="该设备暂无维修记录" :image-size="90" />
        <el-timeline v-else class="repair-timeline">
          <el-timeline-item
            v-for="item in repairs"
            :key="item.id"
            :timestamp="formatDateTime(item.createTime)"
            :color="timelineColor(item.repairStatus)"
          >
            <div class="repair-item">
              <div class="repair-head">
                <strong>{{ item.faultDesc }}</strong>
                <el-tag size="small" :type="repairTag(item.repairStatus)">{{ repairText(item.repairStatus) }}</el-tag>
              </div>
              <p>报修人：{{ item.reporter || '-' }} · 维修人：{{ item.repairer || '待指派' }}</p>
              <p v-if="item.result">处理结果：{{ item.result }}</p>
              <p v-if="item.cost">维修费用：¥ {{ item.cost }}</p>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </div>

    <div class="app-card detail-html-card">
      <div class="section-head">
        <h3>设备详情说明</h3>
        <span>富文本记录：配置、使用说明、维护要求</span>
      </div>
      <div v-if="device.detailHtml" class="rich-content" v-html="sanitizeHtml(device.detailHtml)"></div>
      <el-empty v-else description="暂无富文本说明，点击「编辑设备」补充设备配置与使用说明" :image-size="110" />
    </div>

    <el-dialog v-model="editVisible" title="编辑设备" width="860px" top="5vh" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="18">
          <el-col :span="12">
            <el-form-item label="设备编号" prop="deviceCode"><el-input v-model="form.deviceCode" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备名称" prop="deviceName"><el-input v-model="form.deviceName" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备分类" prop="categoryId">
              <el-tree-select
                v-model="form.categoryId"
                :data="categoryTree"
                :props="{ label: 'categoryName', value: 'id', children: 'children' }"
                check-strictly
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="归属班级" prop="deptId">
              <el-select v-model="form.deptId" filterable style="width: 100%">
                <el-option v-for="item in classOptions" :key="item.id" :label="item.deptName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="使用场所">
              <el-radio-group v-model="form.locationType">
                <el-radio-button :value="1">机房</el-radio-button>
                <el-radio-button :value="2">教室</el-radio-button>
                <el-radio-button :value="3">宿舍</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="场所名称"><el-input v-model="form.roomName" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌"><el-input v-model="form.brand" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号"><el-input v-model="form.model" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="IP 地址"><el-input v-model="form.ip" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="MAC 地址"><el-input v-model="form.mac" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购置日期">
              <el-date-picker v-model="form.purchaseDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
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
              <el-input-number v-model="form.price" :min="0" :precision="2" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="设备图片"><ImageUpload v-model="form.imageUrl" module="device" /></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="设备详情"><RichEditor v-model="form.detailHtml" /></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="repairVisible" title="提交设备报修" width="520px">
      <el-form ref="repairFormRef" :model="repairForm" :rules="repairRules" label-width="90px">
        <el-form-item label="设备">
          <el-input :model-value="device.deviceName" disabled />
        </el-form-item>
        <el-form-item label="故障描述" prop="faultDesc">
          <el-input v-model="repairForm.faultDesc" type="textarea" :rows="4" placeholder="请描述故障现象，例如：开机无显示、系统频繁蓝屏" />
        </el-form-item>
        <el-form-item label="报修人" prop="reporter">
          <el-input v-model="repairForm.reporter" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="repairVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitRepair">提交报修</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import RichEditor from '@/components/RichEditor.vue'
import { sanitizeHtml, formatDateTime } from '@/utils/common'
import { useUserStore } from '@/store/user'
import {
  deviceDetailApi,
  deviceRepairsApi,
  updateDeviceApi,
  saveRepairApi,
  categoryTreeApi
} from '@/api/device'
import { deptByTypeApi } from '@/api/system'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const loading = ref(false)
const saving = ref(false)
const device = ref({})
const repairs = ref([])
const categoryTree = ref([])
const classOptions = ref([])

const editVisible = ref(false)
const formRef = ref(null)
const form = reactive({})
const rules = {
  deviceCode: [{ required: true, message: '请输入设备编号', trigger: 'blur' }],
  deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择设备分类', trigger: 'change' }],
  deptId: [{ required: true, message: '请选择归属班级', trigger: 'change' }]
}

const repairVisible = ref(false)
const repairFormRef = ref(null)
const repairForm = reactive({ deviceId: null, faultDesc: '', reporter: '' })
const repairRules = {
  faultDesc: [{ required: true, message: '请填写故障描述', trigger: 'blur' }],
  reporter: [{ required: true, message: '请填写报修人', trigger: 'blur' }]
}

const statusText = (s) => ['', '在用', '闲置', '维修中', '已报废'][s] || '未知'
const statusTag = (s) => ['', 'success', 'info', 'warning', 'danger'][s] || 'info'
const locationText = (t) => ['', '机房', '教室', '宿舍'][t] || '未知'
const locationTag = (t) => ['', 'primary', 'success', 'warning'][t] || 'info'
const repairText = (s) => ['待处理', '维修中', '已完成'][s] || '待处理'
const repairTag = (s) => ['warning', 'primary', 'success'][s] || 'info'
const timelineColor = (s) => ['#f59e0b', '#2563eb', '#14b8a6'][s] || '#94a3b8'

const loadData = async () => {
  loading.value = true
  try {
    const id = route.params.id
    device.value = await deviceDetailApi(id)
    repairs.value = await deviceRepairsApi(id)
  } finally {
    loading.value = false
  }
}

const openEdit = () => {
  Object.assign(form, device.value)
  delete form.children
  editVisible.value = true
}

const submitEdit = async () => {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await updateDeviceApi(form)
      ElMessage.success('设备信息已更新')
      editVisible.value = false
      loadData()
    } finally {
      saving.value = false
    }
  })
}

const openRepair = () => {
  repairForm.deviceId = device.value.id
  repairForm.faultDesc = ''
  repairForm.reporter = store.nickname || ''
  repairVisible.value = true
}

const submitRepair = async () => {
  await repairFormRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await saveRepairApi({
        deviceId: device.value.id,
        deptId: device.value.deptId,
        faultDesc: repairForm.faultDesc,
        reporter: repairForm.reporter
      })
      ElMessage.success('报修已提交，设备状态已更新为「维修中」')
      repairVisible.value = false
      loadData()
    } finally {
      saving.value = false
    }
  })
}

const printPage = () => window.print()

onMounted(async () => {
  await loadData()
  categoryTree.value = await categoryTreeApi()
  classOptions.value = await deptByTypeApi(3)
})
</script>

<style scoped lang="scss">
.detail-head {
  margin-bottom: 14px;
}

.hero-card {
  display: grid;
  grid-template-columns: 260px 1fr 220px;
  gap: 26px;
  padding: 24px 26px;
  border-radius: 18px;
  background: linear-gradient(120deg, #ffffff 0%, #f4f9ff 100%);
  border: 1px solid #e6eef9;
  box-shadow: 0 14px 30px rgba(23, 43, 77, 0.07);
}

.hero-media {
  width: 260px;
  height: 190px;
  border-radius: 14px;
  overflow: hidden;
  background: #eef4fb;
  display: flex;
  align-items: center;
  justify-content: center;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .media-empty {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    color: #94a3b8;

    .el-icon {
      font-size: 40px;
      color: #bfdbfe;
    }

    span {
      font-size: 12px;
    }
  }
}

.hero-info {
  .hero-top {
    display: flex;
    gap: 8px;
    margin-bottom: 12px;
  }

  h1 {
    margin: 0 0 14px;
    font-size: 26px;
    color: #0f2a5c;
    letter-spacing: 1px;
  }

  .hero-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 18px;
    color: #64748b;
    font-size: 13px;

    span {
      display: flex;
      align-items: center;
      gap: 6px;
    }

    .el-icon {
      color: #2563eb;
    }
  }

  .hero-actions {
    margin-top: 22px;
    display: flex;
    gap: 10px;
  }
}

.hero-stats {
  display: grid;
  grid-template-columns: 1fr;
  gap: 10px;
  align-content: center;
  border-left: 1px dashed #e2e8f0;
  padding-left: 22px;
}

.mini-stat {
  span {
    display: block;
    font-size: 11px;
    color: #94a3b8;
  }

  strong {
    font-size: 14px;
    color: #1f2937;
  }
}

.content-grid {
  display: grid;
  grid-template-columns: 1.6fr 1fr;
  gap: 18px;
  margin-top: 18px;
}

.info-card,
.repair-card,
.detail-html-card {
  padding: 18px 20px;
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;

  h3 {
    margin: 0;
    font-size: 15px;
    color: #0f2a5c;
    padding-left: 12px;
    position: relative;

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 2px;
      bottom: 2px;
      width: 4px;
      border-radius: 4px;
      background: linear-gradient(180deg, #2563eb, #14b8a6);
    }
  }

  span {
    font-size: 12px;
    color: #94a3b8;
  }
}

.repair-timeline {
  padding-left: 4px;
  max-height: 430px;
  overflow-y: auto;
}

.repair-item {
  .repair-head {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 4px;

    strong {
      font-size: 13px;
      color: #1f2937;
    }
  }

  p {
    margin: 2px 0;
    font-size: 12px;
    color: #64748b;
  }
}

.detail-html-card {
  margin-top: 18px;
  padding-bottom: 26px;
}

@media (max-width: 1200px) {
  .hero-card {
    grid-template-columns: 1fr;
  }

  .hero-media {
    width: 100%;
    height: 240px;
  }

  .hero-stats {
    grid-template-columns: repeat(2, 1fr);
    border-left: none;
    padding-left: 0;
  }

  .content-grid {
    grid-template-columns: 1fr;
  }
}
</style>
