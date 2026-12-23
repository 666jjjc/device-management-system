<template>
  <div class="page-container">
    <div class="page-title">
      <div class="title-left">
        <h2>用户管理</h2>
        <span class="sub">账号、所属班级、角色与数据范围</span>
      </div>
      <div class="title-actions">
        <el-button v-perm="'system:user:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>新增用户
        </el-button>
        <el-button circle @click="loadData"><el-icon><Refresh /></el-icon></el-button>
      </div>
    </div>

    <div class="app-card filter-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="账号 / 姓名 / 手机号" clearable style="width: 220px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="所属部门">
          <el-tree-select
            v-model="query.deptId"
            :data="deptTree"
            :props="{ label: 'deptName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="全部部门"
            style="width: 230px"
          />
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
        <el-table-column label="用户" min-width="200">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="38" :src="row.avatar || undefined">{{ (row.nickname || row.username || '?').slice(0, 1) }}</el-avatar>
              <div class="user-meta">
                <strong>{{ row.nickname || row.username }}</strong>
                <span>{{ row.username }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="所属部门" min-width="190">
          <template #default="{ row }">{{ row.deptName || '-' }}</template>
        </el-table-column>
        <el-table-column label="角色" min-width="180">
          <template #default="{ row }">
            <div class="role-tags">
              <el-tag v-for="name in row.roleNames || []" :key="name" size="small" effect="plain" type="primary">{{ name }}</el-tag>
              <span v-if="!(row.roleNames || []).length" class="muted">未分配</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="140">
          <template #default="{ row }">{{ row.phone || '-' }}</template>
        </el-table-column>
        <el-table-column label="性别" width="80">
          <template #default="{ row }">{{ ['未知', '男', '女'][row.gender] || '未知' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 0 ? 'success' : 'danger'">{{ row.status === 0 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'system:user:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'system:user:reset'" link type="warning" @click="openReset(row)">重置密码</el-button>
            <el-button v-perm="'system:user:delete'" link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '新增用户'" width="720px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="18">
          <el-col :span="12">
            <el-form-item label="登录账号" prop="username">
              <el-input v-model="form.username" :disabled="!!form.id" placeholder="如 student03" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="nickname">
              <el-input v-model="form.nickname" placeholder="真实姓名" />
            </el-form-item>
          </el-col>
          <el-col v-if="!form.id" :span="12">
            <el-form-item label="初始密码" prop="password">
              <el-input v-model="form.password" type="password" show-password placeholder="至少 6 位" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属部门" prop="deptId">
              <el-tree-select
                v-model="form.deptId"
                :data="deptTree"
                :props="{ label: 'deptName', value: 'id', children: 'children' }"
                check-strictly
                placeholder="学院 / 专业 / 班级"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色" prop="roleIds">
              <el-select v-model="form.roleIds" multiple placeholder="请分配角色" style="width: 100%">
                <el-option v-for="item in roles" :key="item.id" :label="item.roleName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号">
              <el-input v-model="form.phone" placeholder="选填" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="选填" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
                <el-radio :value="0">未知</el-radio>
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
          <el-col :span="24">
            <el-form-item label="头像">
              <ImageUpload v-model="form.avatar" avatar :size="96" tip="建议上传 1:1 正方形图片，不超过 10MB" />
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

    <el-dialog v-model="resetVisible" title="重置密码" width="420px">
      <el-form label-width="80px">
        <el-form-item label="用户">
          <el-input :model-value="resetUser.nickname" disabled />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="resetPassword" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitReset">确认重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { formatDateTime } from '@/utils/common'
import {
  userPageApi,
  userDetailApi,
  saveUserApi,
  updateUserApi,
  deleteUserApi,
  resetPasswordApi,
  deptTreeApi,
  roleOptionsApi
} from '@/api/system'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const deptTree = ref([])
const roles = ref([])

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', deptId: null, status: null })

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive(defaultForm())

function defaultForm() {
  return {
    id: null,
    username: '',
    nickname: '',
    password: '',
    deptId: null,
    roleIds: [],
    phone: '',
    email: '',
    gender: 0,
    status: 0,
    avatar: '',
    remark: ''
  }
}

const rules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入初始密码', trigger: 'blur' }, { min: 6, message: '密码至少 6 位', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属部门', trigger: 'change' }],
  roleIds: [{ required: true, message: '请至少分配一个角色', trigger: 'change' }]
}

const resetVisible = ref(false)
const resetUser = ref({})
const resetPassword = ref('123456')

const loadData = async () => {
  loading.value = true
  try {
    const data = await userPageApi(query)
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
  Object.assign(query, { pageNum: 1, keyword: '', deptId: null, status: null })
  loadData()
}

const openCreate = () => {
  Object.assign(form, defaultForm())
  dialogVisible.value = true
}

const openEdit = async (row) => {
  const detail = await userDetailApi(row.id)
  Object.assign(form, defaultForm(), detail, { password: '' })
  dialogVisible.value = true
}

const submit = async () => {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      if (form.id) await updateUserApi(form)
      else await saveUserApi(form)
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
    await ElMessageBox.confirm(`确定删除用户「${row.nickname}」吗？`, '删除确认', { type: 'warning' })
    await deleteUserApi(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch (e) {
    // 取消
  }
}

const openReset = (row) => {
  resetUser.value = row
  resetPassword.value = '123456'
  resetVisible.value = true
}

const submitReset = async () => {
  saving.value = true
  try {
    await resetPasswordApi(resetUser.value.id, resetPassword.value)
    ElMessage.success('密码已重置')
    resetVisible.value = false
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  loadData()
  deptTree.value = await deptTreeApi()
  roles.value = await roleOptionsApi()
})
</script>

<style scoped lang="scss">
.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-meta {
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

.role-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.muted {
  color: #94a3b8;
  font-size: 12px;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
