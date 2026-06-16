<template>
  <div class="admin-users">
    <div class="page-header">
      <h2>用户管理</h2>
      <el-input v-model="keyword" placeholder="搜索用户名..." prefix-icon="Search" clearable style="width: 240px" @keyup.enter="loadUsers" @clear="loadUsers" />
    </div>

    <el-table :data="users" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="用户名" width="160" />
      <el-table-column prop="email" label="邮箱" width="200" />
      <el-table-column prop="role" label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'" size="small">{{ row.role }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '正常' : '已禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="注册时间" width="180">
        <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" text type="warning" size="small" @click="toggleStatus(row.id, 0)">禁用</el-button>
          <el-button v-else text type="success" size="small" @click="toggleStatus(row.id, 1)">启用</el-button>
          <el-popconfirm title="确定重置密码为 123456？" @confirm="resetPwd(row.id)">
            <template #reference>
              <el-button text type="info" size="small">重置密码</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-if="total > pageSize"
      style="margin-top: 16px; justify-content: center"
      v-model:current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      layout="prev, pager, next"
      @current-change="loadUsers"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminGetUsers, adminToggleUserStatus, adminResetPassword } from '@/api/admin'

const loading = ref(false)
const users = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 20
const keyword = ref('')

onMounted(() => loadUsers())

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await adminGetUsers({ pageNum: pageNum.value, pageSize, keyword: keyword.value })
    users.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {} finally { loading.value = false }
}

const toggleStatus = async (id, status) => {
  try {
    await adminToggleUserStatus(id, status)
    ElMessage.success(status === 1 ? '已启用' : '已禁用')
    loadUsers()
  } catch {}
}

const resetPwd = async (id) => {
  try {
    await adminResetPassword(id)
    ElMessage.success('密码已重置为 123456')
  } catch {}
}

const formatTime = (t) => t ? t.substring(0, 16).replace('T', ' ') : '-'
</script>

<style scoped>
.admin-users {
  color: #333 !important;
}
.admin-users h2 {
  margin: 0 0 16px 0;
  color: #333 !important;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
</style>
