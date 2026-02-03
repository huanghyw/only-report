<template>
  <div class="datasource-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>数据源管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增数据源
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="名称" min-width="120" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">{{ getTypeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="host" label="主机" min-width="150">
          <template #default="{ row }">
            {{ row.host ? `${row.host}:${row.port}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="databaseName" label="数据库" min-width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
        <el-table-column prop="createdTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleTest(row)">测试</el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑数据源' : '新增数据源'"
      width="600px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入数据源名称" />
        </el-form-item>
        
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="选择数据源类型" style="width: 100%;">
            <el-option label="MySQL" value="mysql" />
            <el-option label="PostgreSQL" value="postgresql" />
            <el-option label="API" value="api" />
          </el-select>
        </el-form-item>

        <!-- 数据库配置 -->
        <template v-if="form.type === 'mysql' || form.type === 'postgresql'">
          <el-form-item label="主机" prop="host">
            <el-input v-model="form.host" placeholder="请输入主机地址" />
          </el-form-item>
          <el-form-item label="端口" prop="port">
            <el-input-number v-model="form.port" :min="1" :max="65535" style="width: 100%;" />
          </el-form-item>
          <el-form-item label="数据库" prop="databaseName">
            <el-input v-model="form.databaseName" placeholder="请输入数据库名称" />
          </el-form-item>
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
          </el-form-item>
        </template>

        <!-- API配置 -->
        <template v-if="form.type === 'api'">
          <el-form-item label="API地址" prop="apiUrl">
            <el-input v-model="form.apiUrl" placeholder="请输入API地址" />
          </el-form-item>
          <el-form-item label="请求方法" prop="apiMethod">
            <el-select v-model="form.apiMethod" style="width: 100%;">
              <el-option label="GET" value="GET" />
              <el-option label="POST" value="POST" />
            </el-select>
          </el-form-item>
        </template>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import type { Datasource, DatasourceForm } from '@/api/datasource'
import { getDatasourceList, createDatasource, updateDatasource, deleteDatasource, testConnection } from '@/api/datasource'

const loading = ref(false)
const tableData = ref<Datasource[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

const form = reactive<DatasourceForm>({
  name: '',
  type: 'mysql',
  host: '',
  port: 3306,
  databaseName: '',
  username: '',
  password: '',
  apiUrl: '',
  apiMethod: 'GET',
  status: 1
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  host: [{ required: true, message: '请输入主机', trigger: 'blur' }],
  port: [{ required: true, message: '请输入端口', trigger: 'blur' }],
  databaseName: [{ required: true, message: '请输入数据库', trigger: 'blur' }]
}

function getTypeName(type: string) {
  const map: Record<string, string> = {
    mysql: 'MySQL',
    postgresql: 'PostgreSQL',
    api: 'API'
  }
  return map[type] || type
}

function getTypeTag(type: string) {
  const map: Record<string, string> = {
    mysql: '',
    postgresql: 'success',
    api: 'warning'
  }
  return map[type] || ''
}

async function loadData() {
  loading.value = true
  try {
    tableData.value = await getDatasourceList()
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, {
    id: undefined,
    name: '',
    type: 'mysql',
    host: '',
    port: 3306,
    databaseName: '',
    username: '',
    password: '',
    apiUrl: '',
    apiMethod: 'GET',
    status: 1
  })
  dialogVisible.value = true
}

function handleEdit(row: Datasource) {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

async function handleTest(row: Datasource) {
  try {
    const res = await testConnection({
      id: row.id,
      name: row.name,
      type: row.type as any,
      host: row.host,
      port: row.port,
      databaseName: row.databaseName
    })
    if (res.success) {
      ElMessage.success(`连接成功 (${res.time}ms)`)
    } else {
      ElMessage.error(res.message)
    }
  } catch (e: any) {
    ElMessage.error(e.message || '测试失败')
  }
}

async function handleDelete(row: Datasource) {
  try {
    await ElMessageBox.confirm('确定要删除该数据源吗？', '提示', { type: 'warning' })
    await deleteDatasource(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

async function handleSubmit() {
  await formRef.value?.validate()
  
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateDatasource(form.id!, form)
      ElMessage.success('更新成功')
    } else {
      await createDatasource(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e: any) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.datasource-page {
  padding: 0;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
