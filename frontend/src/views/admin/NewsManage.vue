<template>
  <div class="admin-news">
    <div class="page-header">
      <h2>资讯管理</h2>
      <el-button type="primary" @click="openDialog()">+ 新增资讯</el-button>
    </div>

    <el-table :data="newsList" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="配图" width="80">
        <template #default="{ row }">
          <el-image v-if="row.picUrl" :src="row.picUrl" style="width: 50px; height: 30px" fit="cover" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="280" show-overflow-tooltip />
      <el-table-column prop="category" label="分类" width="100">
        <template #default="{ row }">
          <el-tag size="small" effect="plain">{{ row.category || '-' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="source" label="来源" width="100" />
      <el-table-column prop="publishTime" label="发布时间" width="160">
        <template #default="{ row }">{{ formatTime(row.publishTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="deleteNews(row.id)">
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
      @current-change="loadNews"
    />

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑资讯' : '新增资讯'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category" style="width: 100%">
            <el-option label="行业新闻" value="行业新闻" />
            <el-option label="新游上线" value="新游上线" />
            <el-option label="电竞赛事" value="电竞赛事" />
            <el-option label="攻略技巧" value="攻略技巧" />
          </el-select>
        </el-form-item>
        <el-form-item label="来源">
          <el-input v-model="form.source" />
        </el-form-item>
        <el-form-item label="原文链接">
          <el-input v-model="form.url" />
        </el-form-item>
        <el-form-item label="配图URL">
          <el-input v-model="form.picUrl" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveNews" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminGetNews, adminAddNews, adminUpdateNews, adminDeleteNews } from '@/api/admin'

const loading = ref(false)
const newsList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 20

const dialogVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const form = reactive({ title: '', category: '', source: '', url: '', picUrl: '', content: '' })

onMounted(() => loadNews())

const loadNews = async () => {
  loading.value = true
  try {
    const res = await adminGetNews({ pageNum: pageNum.value, pageSize })
    newsList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {} finally { loading.value = false }
}

const openDialog = (row) => {
  if (row) {
    editingId.value = row.id
    Object.assign(form, { title: row.title, category: row.category, source: row.source, url: row.url, picUrl: row.picUrl, content: row.content })
  } else {
    editingId.value = null
    Object.assign(form, { title: '', category: '', source: '', url: '', picUrl: '', content: '' })
  }
  dialogVisible.value = true
}

const saveNews = async () => {
  saving.value = true
  try {
    if (editingId.value) {
      await adminUpdateNews(editingId.value, form)
    } else {
      await adminAddNews(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadNews()
  } catch {} finally { saving.value = false }
}

const deleteNews = async (id) => {
  try {
    await adminDeleteNews(id)
    ElMessage.success('删除成功')
    loadNews()
  } catch {}
}

const formatTime = (t) => t ? t.substring(0, 16).replace('T', ' ') : '-'
</script>

<style scoped>
.admin-news {
  color: #333 !important;
}
.admin-news h2 {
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
