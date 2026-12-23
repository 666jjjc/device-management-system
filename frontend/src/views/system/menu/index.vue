<template>
  <div class="page-container">
    <div class="page-title">
      <div class="title-left">
        <h2>菜单权限</h2>
        <span class="sub">模块 → 目录 → 按钮 三级权限树</span>
      </div>
      <div class="title-actions">
        <el-button v-perm="'system:menu:add'" type="primary" @click="openCreate(null)">
          <el-icon><Plus /></el-icon>新增权限
        </el-button>
        <el-button circle @click="loadData"><el-icon><Refresh /></el-icon></el-button>
      </div>
    </div>

    <div class="app-card table-card">
      <el-table
        v-loading="loading"
        :data="tree"
        row-key="id"
        :tree-props="{ children: 'children' }"
        default-expand-all
        style="width: 100%"
      >
        <el-table-column prop="permName" label="权限名称" min-width="200">
          <template #default="{ row }">
            <div class="perm-name">
              <el-icon v-if="row.icon" :color="typeColor(row.permType)"><component :is="row.icon" /></el-icon>
              <span>{{ row.permName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="typeTag(row.permType)" effect="light">{{ typeText(row.permType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="perms" label="权限标识" min-width="170">
          <template #default="{ row }">
            <code v-if="row.perms">{{ row.perms }}</code>
            <span v-else class="muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由地址" min-width="160">
          <template #default="{ row }">{{ row.path || '-' }}</template>
        </el-table-column>
        <el-table-column prop="component" label="组件路径" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.component || '-' }}</template>
        </el-table-column>
        <el-table-column prop="orderNum" label="排序" width="70" />
        <el-table-column label="显示" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.visible === 0 ? 'success' : 'info'">{{ row.visible === 0 ? '显示' : '隐藏' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.permType < 3" v-perm="'system:menu:add'" link type="primary" @click="openCreate(row)">新增下级</el-button>
            <el-button v-perm="'system:menu:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'system:menu:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑权限' : '新增权限'" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="权限类型" prop="permType">
          <el-radio-group v-model="form.permType" @change="onTypeChange">
            <el-radio-button :value="1">模块</el-radio-button>
            <el-radio-button :value="2">目录</el-radio-button>
            <el-radio-button :value="3">按钮</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.permType > 1" label="上级节点">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            :props="{ label: 'permName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="请选择上级"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="权限名称" prop="permName">
          <el-input v-model="form.permName" placeholder="如 设备台账 / 新增设备" />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="form.perms" placeholder="如 device:list:add（按钮必填）" />
        </el-form-item>
        <el-form-item v-if="form.permType < 3" label="路由地址">
          <el-input v-model="form.path" placeholder="如 /device/list" />
        </el-form-item>
        <el-form-item v-if="form.permType === 2" label="组件路径">
          <el-input v-model="form.component" placeholder="如 device/list/index" />
        </el-form-item>
        <el-form-item v-if="form.permType < 3" label="菜单图标">
          <el-input v-model="form.icon" placeholder="Element Plus 图标名，如 Monitor">
            <template #append>
              <el-icon v-if="form.icon"><component :is="form.icon" /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.orderNum" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="是否显示">
              <el-radio-group v-model="form.visible">
                <el-radio :value="0">显示</el-radio>
                <el-radio :value="1">隐藏</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="0">正常</el-radio>
                <el-radio :value="1">停用</el-radio>
              </el-radio-group>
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { menuTreeApi, saveMenuApi, updateMenuApi, deleteMenuApi } from '@/api/system'

const loading = ref(false)
const saving = ref(false)
const tree = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  parentId: 0,
  permName: '',
  permType: 1,
  perms: '',
  path: '',
  component: '',
  icon: '',
  orderNum: 0,
  visible: 0,
  status: 0
})

const rules = {
  permType: [{ required: true, message: '请选择权限类型', trigger: 'change' }],
  permName: [{ required: true, message: '请输入权限名称', trigger: 'blur' }]
}

const typeText = (t) => ['', '模块', '目录', '按钮'][t] || '未知'
const typeTag = (t) => ['', 'primary', 'success', 'warning'][t] || 'info'
const typeColor = (t) => ['', '#2563eb', '#14b8a6', '#f59e0b'][t] || '#64748b'

const parentOptions = computed(() => [{ id: 0, permName: '顶级节点', children: tree.value }])

const loadData = async () => {
  loading.value = true
  try {
    tree.value = await menuTreeApi()
  } finally {
    loading.value = false
  }
}

const onTypeChange = () => {
  form.parentId = 0
}

const openCreate = (row) => {
  Object.assign(form, {
    id: null,
    parentId: row ? row.id : 0,
    permName: '',
    permType: row ? (row.permType < 3 ? row.permType + 1 : 3) : 1,
    perms: '',
    path: '',
    component: '',
    icon: '',
    orderNum: 0,
    visible: 0,
    status: 0
  })
  dialogVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId,
    permName: row.permName,
    permType: row.permType,
    perms: row.perms,
    path: row.path,
    component: row.component,
    icon: row.icon,
    orderNum: row.orderNum,
    visible: row.visible,
    status: row.status
  })
  dialogVisible.value = true
}

const submit = async () => {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      if (form.id) await updateMenuApi(form)
      else await saveMenuApi(form)
      ElMessage.success('保存成功，重新登录后菜单生效')
      dialogVisible.value = false
      loadData()
    } finally {
      saving.value = false
    }
  })
}

const remove = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除权限「${row.permName}」吗？`, '删除确认', { type: 'warning' })
    await deleteMenuApi(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch (e) {
    // 取消
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.perm-name {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1f2937;
}

code {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 5px;
  background: #f1f5f9;
  color: #0f766e;
}

.muted {
  color: #94a3b8;
}
</style>
