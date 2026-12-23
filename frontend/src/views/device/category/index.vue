<template>
  <div class="page-container">
    <div class="page-title">
      <div class="title-left">
        <h2>设备分类</h2>
        <span class="sub">按类别维护机房、教室、宿舍设备</span>
      </div>
      <div class="title-actions">
        <el-button v-perm="'device:category:add'" type="primary" @click="openCreate(null)">
          <el-icon><Plus /></el-icon>新增分类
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
        <el-table-column prop="categoryName" label="分类名称" min-width="240">
          <template #default="{ row }">
            <div class="cat-name">
              <el-icon><FolderOpened /></el-icon>
              <span>{{ row.categoryName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="orderNum" label="排序" width="90" />
        <el-table-column prop="remark" label="备注" min-width="260" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'device:category:add'" link type="primary" @click="openCreate(row)">添加子类</el-button>
            <el-button v-perm="'device:category:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'device:category:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !tree.length" description="暂无分类数据" />
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="上级分类">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            :props="{ label: 'categoryName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="不选则为顶级分类"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="如 机房计算机 / 投影设备" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.orderNum" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="选填" />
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
import { formatDateTime } from '@/utils/common'
import { categoryTreeApi, saveCategoryApi, updateCategoryApi, deleteCategoryApi } from '@/api/device'

const loading = ref(false)
const saving = ref(false)
const tree = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)

const form = reactive({ id: null, parentId: null, categoryName: '', orderNum: 0, remark: '' })
const rules = { categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }] }

const parentOptions = computed(() => [
  { id: 0, categoryName: '顶级分类', children: tree.value }
])

const loadData = async () => {
  loading.value = true
  try {
    tree.value = await categoryTreeApi()
  } finally {
    loading.value = false
  }
}

const reset = (parentId) => {
  Object.assign(form, { id: null, parentId: parentId ?? null, categoryName: '', orderNum: 0, remark: '' })
}

const openCreate = (parent) => {
  reset(parent ? parent.id : null)
  dialogVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, { id: row.id, parentId: row.parentId, categoryName: row.categoryName, orderNum: row.orderNum, remark: row.remark })
  dialogVisible.value = true
}

const submit = async () => {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      const payload = { ...form, parentId: form.parentId || 0 }
      if (form.id) await updateCategoryApi(payload)
      else await saveCategoryApi(payload)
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
    await ElMessageBox.confirm(`确定删除分类「${row.categoryName}」吗？`, '删除确认', { type: 'warning' })
    await deleteCategoryApi(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch (e) {
    // 取消
  }
}

onMounted(loadData)
</script>

<style scoped>
.cat-name {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1f2937;
}

.cat-name .el-icon {
  color: #2563eb;
}
</style>
