<template>
  <div class="page-container">
    <div class="page-title">
      <div class="title-left">
        <h2>操作日志</h2>
        <span class="sub">记录系统关键操作，便于审计追溯</span>
      </div>
      <div class="title-actions">
        <el-button circle @click="loadData"><el-icon><Refresh /></el-icon></el-button>
      </div>
    </div>

    <div class="app-card filter-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="操作人 / 操作模块" clearable style="width: 240px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="结果">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="成功" :value="0" />
            <el-option label="失败" :value="1" />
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
        <el-table-column prop="title" label="操作模块" min-width="140" />
        <el-table-column prop="operName" label="操作人" width="120" />
        <el-table-column prop="deptName" label="部门" min-width="160">
          <template #default="{ row }">{{ row.deptName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="requestMethod" label="请求方式" width="100">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" type="info">{{ row.requestMethod }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operUrl" label="请求地址" min-width="220" show-overflow-tooltip />
        <el-table-column prop="operIp" label="IP" width="140" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 0 ? 'success' : 'danger'">{{ row.status === 0 ? '成功' : '失败' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="耗时" width="90">
          <template #default="{ row }">{{ row.costTime != null ? row.costTime + ' ms' : '-' }}</template>
        </el-table-column>
        <el-table-column label="操作时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.operTime) }}</template>
        </el-table-column>
        <el-table-column prop="errorMsg" label="异常信息" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.errorMsg || '-' }}</template>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { formatDateTime } from '@/utils/common'
import { operLogPageApi } from '@/api/log'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: null })

const loadData = async () => {
  loading.value = true
  try {
    const data = await operLogPageApi(query)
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

onMounted(loadData)
</script>

<style scoped>
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
