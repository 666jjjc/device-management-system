<template>
  <div class="page-container">
    <div class="page-title">
      <div class="title-left">
        <h2>组织架构</h2>
        <span class="sub">学院 → 专业 → 班级 三级部门树</span>
      </div>
      <div class="title-actions">
        <el-button v-perm="'system:dept:add'" type="primary" @click="openCreate(null)">
          <el-icon><Plus /></el-icon>新增下级
        </el-button>
        <el-button circle @click="loadData"><el-icon><Refresh /></el-icon></el-button>
      </div>
    </div>

    <div class="app-card table-card">
      <el-table
        v-loading="loading"
        :data="tree"
        row-key="id"
        default-expand-all
        :tree-props="{ children: 'children' }"
        style="width: 100%"
      >
        <el-table-column prop="deptName" label="部门名称" min-width="260">
          <template #default="{ row }">
            <div class="dept-name">
              <el-icon :color="typeColor(row.deptType)">
                <OfficeBuilding v-if="row.deptType === 1" />
                <Collection v-else-if="row.deptType === 2" />
                <School v-else />
              </el-icon>
              <span>{{ row.deptName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="typeTag(row.deptType)" effect="light">{{ typeText(row.deptType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="leader" label="负责人" width="120">
          <template #default="{ row }">{{ row.leader || '-' }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="150">
          <template #default="{ row }">{{ row.phone || '-' }}</template>
        </el-table-column>
        <el-table-column prop="orderNum" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 0 ? 'success' : 'info'">{{ row.status === 0 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.deptType < 3" v-perm="'system:dept:add'" link type="primary" @click="openCreate(row)">
              添加下级
            </el-button>
            <el-button v-perm="'system:dept:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'system:dept:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑部门' : '新增部门'" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="部门类型" prop="deptType">
          <el-radio-group v-model="form.deptType" @change="onTypeChange">
            <el-radio-button :value="1">学院</el-radio-button>
            <el-radio-button :value="2">专业</el-radio-button>
            <el-radio-button :value="3">班级</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.deptType > 1" label="上级部门" prop="parentId">
          <el-select v-model="form.parentId" filterable placeholder="请选择上级部门" style="width: 100%">
            <el-option v-for="item in parentOptions" :key="item.id" :label="item.deptName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" :placeholder="namePlaceholder" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.leader" placeholder="选填" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" placeholder="选填" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.orderNum" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deptTreeApi, deptByTypeApi, saveDeptApi, updateDeptApi, deleteDeptApi } from '@/api/system'

const loading = ref(false)
const saving = ref(false)
const tree = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)
const parentOptions = ref([])

const form = reactive({
  id: null,
  parentId: 0,
  deptName: '',
  deptType: 1,
  leader: '',
  phone: '',
  orderNum: 0,
  status: 0
})

const rules = {
  deptType: [{ required: true, message: '请选择部门类型', trigger: 'change' }],
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
  parentId: [{ required: true, message: '请选择上级部门', trigger: 'change' }]
}

const typeText = (t) => ['', '学院', '专业', '班级'][t] || '未知'
const typeTag = (t) => ['', 'primary', 'success', 'warning'][t] || 'info'
const typeColor = (t) => ['', '#2563eb', '#14b8a6', '#f59e0b'][t] || '#64748b'

const namePlaceholder = computed(() => {
  if (form.deptType === 1) return '如 计算机学院'
  if (form.deptType === 2) return '如 计算机科学与技术'
  return '如 24级计算机科学与技术1班'
})

const loadData = async () => {
  loading.value = true
  try {
    tree.value = await deptTreeApi()
  } finally {
    loading.value = false
  }
}

const loadParents = async (type) => {
  parentOptions.value = type > 1 ? await deptByTypeApi(type - 1) : []
}

const onTypeChange = async (type) => {
  form.parentId = 0
  await loadParents(type)
}

const openCreate = async (row) => {
  Object.assign(form, {
    id: null,
    parentId: row ? row.id : 0,
    deptName: '',
    deptType: row ? row.deptType + 1 : 1,
    leader: '',
    phone: '',
    orderNum: 0,
    status: 0
  })
  await loadParents(form.deptType)
  dialogVisible.value = true
}

const openEdit = async (row) => {
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId,
    deptName: row.deptName,
    deptType: row.deptType,
    leader: row.leader,
    phone: row.phone,
    orderNum: row.orderNum,
    status: row.status
  })
  await loadParents(form.deptType)
  dialogVisible.value = true
}

const submit = async () => {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      const payload = { ...form, parentId: form.deptType === 1 ? 0 : form.parentId }
      if (form.id) await updateDeptApi(payload)
      else await saveDeptApi(payload)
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
    await ElMessageBox.confirm(`确定删除「${row.deptName}」吗？其下级部门将一并删除。`, '删除确认', { type: 'warning' })
    await deleteDeptApi(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch (e) {
    // 取消
  }
}

onMounted(loadData)
</script>

<style scoped>
.dept-name {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1f2937;
}
</style>
