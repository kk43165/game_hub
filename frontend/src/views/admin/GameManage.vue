<template>
  <div class="admin-games">
    <div class="page-header">
      <h2>游戏管理</h2>
      <div class="header-actions">
        <el-input v-model="keyword" placeholder="搜索游戏..." prefix-icon="Search" clearable style="width: 240px" @keyup.enter="loadGames" @clear="loadGames" />
        <el-upload :show-file-list="false" accept=".csv" :before-upload="handleImport">
          <el-button type="success" :loading="importing">📥 导入 CSV</el-button>
        </el-upload>
        <el-button type="primary" @click="showAddDialog = true">+ 新增游戏</el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="games" v-loading="loading" stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="封面" width="80">
        <template #default="{ row }">
          <el-image v-if="row.coverUrl" :src="row.coverUrl" style="width: 50px; height: 30px" fit="cover" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="游戏名称" min-width="200" show-overflow-tooltip />
      <el-table-column prop="metacritic" label="评分" width="80" sortable />
      <el-table-column prop="price" label="价格" width="80">
        <template #default="{ row }">{{ row.price > 0 ? '¥' + row.price : '免费' }}</template>
      </el-table-column>
      <el-table-column prop="releaseDate" label="发售日期" width="120" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="editGame(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="deleteGame(row.id)">
            <template #reference>
              <el-button text type="danger" size="small">删除</el-button>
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
      @current-change="loadGames"
    />

    <!-- 导入结果对话框 -->
    <el-dialog v-model="showImportResult" title="导入结果" width="400px">
      <p>总计：{{ importResult.total }} 条</p>
      <p style="color: #52c41a">成功导入：{{ importResult.imported }} 条</p>
      <p style="color: #999">跳过（重复）：{{ importResult.skipped }} 条</p>
      <template #footer>
        <el-button type="primary" @click="showImportResult = false; loadGames()">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="showAddDialog" :title="editingId ? '编辑游戏' : '新增游戏'" width="500px">
      <el-form :model="gameForm" label-width="80px">
        <el-form-item label="AppID">
          <el-input v-model.number="gameForm.appid" />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="gameForm.name" />
        </el-form-item>
        <el-form-item label="评分">
          <el-input-number v-model="gameForm.metacritic" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="gameForm.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="封面URL">
          <el-input v-model="gameForm.coverUrl" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveGame" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminGetGames, adminAddGame, adminUpdateGame, adminDeleteGame, adminImportGames } from '@/api/admin'

const loading = ref(false)
const games = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 20
const keyword = ref('')

const showAddDialog = ref(false)
const editingId = ref(null)
const saving = ref(false)
const gameForm = reactive({ appid: null, name: '', metacritic: null, price: 0, coverUrl: '' })

const importing = ref(false)
const showImportResult = ref(false)
const importResult = ref({})

onMounted(() => loadGames())

const loadGames = async () => {
  loading.value = true
  try {
    const res = await adminGetGames({ pageNum: pageNum.value, pageSize, keyword: keyword.value })
    games.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {} finally { loading.value = false }
}

const editGame = (row) => {
  editingId.value = row.id
  Object.assign(gameForm, { appid: row.appid, name: row.name, metacritic: row.metacritic, price: row.price?.toString(), coverUrl: row.coverUrl })
  showAddDialog.value = true
}

const saveGame = async () => {
  saving.value = true
  try {
    if (editingId.value) {
      await adminUpdateGame(editingId.value, gameForm)
    } else {
      await adminAddGame(gameForm)
    }
    ElMessage.success('保存成功')
    showAddDialog.value = false
    editingId.value = null
    loadGames()
  } catch {} finally { saving.value = false }
}

const deleteGame = async (id) => {
  try {
    await adminDeleteGame(id)
    ElMessage.success('删除成功')
    loadGames()
  } catch {}
}

const handleImport = async (file) => {
  importing.value = true
  try {
    const res = await adminImportGames(file)
    importResult.value = res.data
    showImportResult.value = true
  } catch (e) {
    ElMessage.error('导入失败')
  } finally { importing.value = false }
  return false // prevent default upload
}
</script>

<style scoped>
.admin-games {
  color: #333 !important;
}
.admin-games h2 {
  margin: 0 0 16px 0;
  color: #333 !important;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}
.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}
</style>
