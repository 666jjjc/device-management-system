<template>
  <div class="page-container">
    <div class="page-title">
      <div class="title-left">
        <h2>角色管理</h2>
        <span class="sub">角色决定数据范围，权限决定按钮可用性</span>
      </div>
      <div class="title-actions">
        <el-button v-perm="'system:role:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>新增角色
        </el-button>
        <el-button circle @click="loadData"><el-icon><Refresh /></el-icon></el-button>
      </div>
    </div>

    <div class="app-card filter-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="角色名称 / 标识" clearable style="width: 220px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="正常" :value="0" />
            <el-option label="停用" :value="1" />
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
        <el-table-column label="角色" min-width="200">
          <template #default="{ row }">
            <div class="role-cell">
              <div class="role-icon"><el-icon><Avatar /></el-icon></div>
              <div>
                <strong>{{ row.roleName }}</strong>
                <span>{{ row.roleKey }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="数据范围" width="160">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" :type="scopeTag(row.dataScope)">{{ scopeText(row.dataScope) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderNum" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 0 ? 'success' : 'info'">{{ row.status === 0 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'system:role:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'system:role:edit'" link type="success" @click="openPerm(row)">分配权限</el-button>
            <el-button v-perm="'system:role:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑角色' : '新增角色'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="角色名称" prop="roleName">
              <el-input v-model="form.roleName" placeholder="如 设备管理员" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色标识" prop="roleKey">
              <el-input v-model="form.roleKey" placeholder="如 device_admin" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数据范围">
              <el-select v-model="form.dataScope" style="width: 100%">
                <el-option label="全部数据" :value="1" />
                <el-option label="本部门及以下" :value="2" />
                <el-option label="本部门" :value="3" />
                <el-option label="仅本人" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="form.orderNum" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="0">正常</el-radio>
                <el-radio :value="1">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="permVisible" :title="`分配权限 · ${currentRole.roleName || ''}`" width="620px" destroy-on-close>
      <div class="perm-tip">勾选模块 / 目录 / 按钮，按钮级权限将控制页面内操作按钮是否显示。</div>
      <el-scrollbar height="430px">
        <el-tree
          ref="permTreeRef"
          :data="menuTree"
          show-checkbox
          node-key="id"
          default-expand-all
          :props="{ label: 'permName', children: 'children' }"
          class="perm-tree"
        >
          <template #default="{ data }">
            <div class="perm-node">
              <span>{{ data.permName }}</span>
              <el-tag v-if="data.permType === 1" size="small" type="primary" effect="plain">模块</el-tag>
              <el-tag v-else-if="data.permType === 2" size="small" type="success" effect="plain">目录</el-tag>
              <el-tag v-else size="small" type="warning" effect="plain">按钮</el-tag>
              <em v-if="data.perms">{{ data.perms }}</em>
            </div>
          </template>
        </el-tree>
      </el-scrollbar>
      <template #footer>
        <el-button @click="permVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitPerm">保存权限</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/common'
import {
  rolePageApi,
  rolePermsApi,
  saveRoleApi,
  updateRoleApi,
  deleteRoleApi,
  menuTreeApi
} from '@/api/system'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const menuTree = ref([])

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: null })

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, roleName: '', roleKey: '', dataScope: 1, orderNum: 0, status: 0, remark: '' })
const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

const permVisible = ref(false)
const permTreeRef = ref(null)
const currentRole = ref({})

const scopeText = (s) => ['', '全部数据', '本部门及以下', '本部门', '仅本人'][s] || '全部数据'
const scopeTag = (s) => ['', 'danger', 'warning', 'success', 'info'][s] || 'info'

const loadData = async () => {
  loading.value = true
  try {
    const data = await rolePageApi(query)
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
  Object.assign(query, { pageNum: 1, keyword: '', status: null })
  loadData()
}

const openCreate = () => {
  Object.assign(form, { id: null, roleName: '', roleKey: '', dataScope: 1, orderNum: 0, status: 0, remark: '' })
  dialogVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const submit = async () => {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      if (form.id) await updateRoleApi(form)
      else await saveRoleApi(form)
      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadData()
    } finally {
      saving.value = false
    }
  })
}

const openPerm = async (row) => {
  currentRole.value = row
  if (!menuTree.value.length) menuTree.value = await menuTreeApi()
  const ids = await rolePermsApi(row.id)
  permVisible.value = true
  // 等树渲染完成再回填
  setTimeout(() => {
    permTreeRef.value.setCheckedKeys(ids || [], false)
  }, 120)
}

const submitPerm = async () => {
  const checked = permTreeRef.value.getCheckedKeys()
  const half = permTreeRef.value.getHalfCheckedKeys()
  saving.value = true
  try {
    await updateRoleApi({
      id: currentRole.value.id,
      roleName: currentRole.value.roleName,
      roleKey: currentRole.value.roleKey,
      dataScope: currentRole.value.dataScope,
      orderNum: currentRole.value.orderNum,
      status: currentRole.value.status,
      remark: currentRole.value.remark,
      permissionIds: [...new Set([...checked, ...half])]
    })
    ElMessage.success('权限已保存，重新登录后菜单生效')
    permVisible.value = false
  } finally {
    saving.value = false
  }
}

const remove = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除角色「${row.roleName}」吗？`, '删除确认', { type: 'warning' })
    await deleteRoleApi(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch (e) {
    // 取消
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.role-cell {
  display: flex;
  align-items: center;
  gap: 12px;

  .role-icon {
    width: 38px;
    height: 38px;
    border-radius: 10px;
    background: linear-gradient(135deg, #e0f2fe, #eff6ff);
    color: #2563eb;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
  }

  strong {
    display: block;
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

.perm-tip {
  margin-bottom: 12px;
  padding: 8px 12px;
  border-radius: 8px;
  background: #f0f7ff;
  color: #2563eb;
  font-size: 12px;
}

.perm-node {
  display: flex;
  align-items: center;
  gap: 8px;

  em {
    font-style: normal;
    color: #94a3b8;
    font-size: 11px;
  }
}
</style>
