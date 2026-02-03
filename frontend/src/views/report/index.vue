<template>
  <div class="report-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>报表管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新建报表
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="报表名称" min-width="150" />
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column prop="chartCount" label="图表数" width="100" align="center" />
        <el-table-column prop="viewCount" label="浏览数" width="100" align="center" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handlePreview(row)">预览</el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-dropdown trigger="click" @command="(cmd) => handleExport(row, cmd)">
              <el-button type="primary" link size="small">导出</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="pdf">PDF</el-dropdown-item>
                  <el-dropdown-item command="excel">Excel</el-dropdown-item>
                  <el-dropdown-item command="image">图片</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 预览弹窗 -->
    <el-dialog v-model="previewVisible" title="报表预览" width="80%">
      <div class="preview-content">
        <h2>{{ currentReport?.name }}</h2>
        <p v-if="currentReport?.description">{{ currentReport.description }}</p>
        <div class="preview-placeholder">
          <el-empty description="报表设计器开发中..." />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import type { Report } from '@/api/report'
import { getReportList, deleteReport } from '@/api/report'
import { exportPdf, exportExcel, exportImage, downloadFile } from '@/api/export'

const router = useRouter()
const loading = ref(false)
const tableData = ref<Report[]>([])
const previewVisible = ref(false)
const currentReport = ref<Report | null>(null)

async function loadData() {
  loading.value = true
  try {
    tableData.value = await getReportList()
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  router.push('/report/designer')
}

function handlePreview(row: Report) {
  currentReport.value = row
  previewVisible.value = true
}

function handleEdit(row: Report) {
  router.push(`/report/designer/${row.id}`)
}

async function handleExport(row: Report, type: string) {
  try {
    let blob
    let ext
    switch (type) {
      case 'pdf':
        blob = await exportPdf(row.id)
        ext = 'pdf'
        break
      case 'excel':
        blob = await exportExcel(row.id)
        ext = 'xlsx'
        break
      case 'image':
        blob = await exportImage(row.id)
        ext = 'png'
        break
      default:
        return
    }
    const fileName = `${row.name}_${Date.now()}.${ext}`
    downloadFile(blob, fileName)
    ElMessage.success('导出成功')
  } catch (e: any) {
    ElMessage.error(e.message || '导出失败')
  }
}

async function handleDelete(row: Report) {
  try {
    await ElMessageBox.confirm('确定要删除该报表吗？', '提示', { type: 'warning' })
    await deleteReport(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.report-page {
  padding: 0;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.preview-content {
  padding: 20px;
  
  h2 {
    margin-bottom: 10px;
  }
  
  p {
    color: #666;
    margin-bottom: 20px;
  }
}

.preview-placeholder {
  padding: 60px 0;
}
</style>
