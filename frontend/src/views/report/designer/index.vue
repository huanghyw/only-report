<template>
  <div class="report-designer">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <el-input v-model="reportName" placeholder="报表名称" style="width: 200px;" />
        <el-button type="primary" :loading="saving" @click="handleSave">
          <el-icon><DocumentChecked /></el-icon>
          保存
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-button @click="handlePreview">
          <el-icon><View /></el-icon>
          预览
        </el-button>
        <el-button type="primary" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
      </div>
    </div>

    <div class="designer-content">
      <!-- 左侧组件面板 -->
      <div class="components-panel">
        <div class="panel-title">图表组件</div>
        <div class="component-list">
          <div
            v-for="chartType in chartTypes"
            :key="chartType.type"
            class="component-item"
            draggable="true"
            @dragstart="onDragStart($event, chartType)"
          >
            <el-icon :size="24"><component :is="chartType.icon" /></el-icon>
            <span>{{ chartType.name }}</span>
          </div>
        </div>
      </div>

      <!-- 中间画布 -->
      <div class="canvas-container" @dragover.prevent @drop="onDrop">
        <div class="canvas" ref="canvasRef">
          <div v-if="charts.length === 0" class="canvas-empty">
            <el-icon size="48"><Plus /></el-icon>
            <p>从左侧拖拽图表组件到此处</p>
          </div>
          
          <div
            v-for="(chart, index) in charts"
            :key="chart.id || `temp-${index}`"
            class="chart-wrapper"
            :class="{ active: selectedChartIndex === index }"
            :style="getChartStyle(chart)"
            @click="selectChart(index)"
            @mousedown="startDrag($event, index)"
          >
            <div class="chart-header">
              <span>{{ chart.title }}</span>
              <div class="chart-actions">
                <el-icon @click.stop="removeChart(index)"><Close /></el-icon>
              </div>
            </div>
            <div class="chart-body">
              <div ref="chartRefs[index]" class="chart-echart" />
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧配置面板 -->
      <div class="config-panel">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="图表配置" name="chart">
            <div v-if="selectedChart" class="config-form">
              <el-form label-width="80px" size="small">
                <el-form-item label="标题">
                  <el-input v-model="selectedChart.title" placeholder="图表标题" />
                </el-form-item>
                
                <el-form-item label="图表类型">
                  <el-select v-model="selectedChart.chartType" style="width: 100%;">
                    <el-option label="折线图" value="line" />
                    <el-option label="柱状图" value="bar" />
                    <el-option label="饼图" value="pie" />
                    <el-option label="雷达图" value="radar" />
                    <el-option label="散点图" value="scatter" />
                  </el-select>
                </el-form-item>
                
                <el-form-item label="尺寸">
                  <el-row :gutter="10">
                    <el-col :span="12">
                      <el-input-number v-model="selectedChart.width" :min="200" :max="1200" />
                    </el-col>
                    <el-col :span="12">
                      <el-input-number v-model="selectedChart.height" :min="150" :max="800" />
                    </el-col>
                  </el-row>
                </el-form-item>
              </el-form>
            </div>
            <el-empty v-else description="请选择图表" />
          </el-tab-pane>
          
          <el-tab-pane label="数据配置" name="data">
            <div v-if="selectedChart" class="config-form">
              <el-form label-width="80px" size="small">
                <el-form-item label="数据源">
                  <el-select v-model="dataConfig.datasourceId" placeholder="选择数据源" style="width: 100%;">
                    <el-option
                      v-for="ds in datasources"
                      :key="ds.id"
                      :label="ds.name"
                      :value="ds.id"
                    />
                  </el-select>
                </el-form-item>
                
                <el-form-item label="SQL">
                  <el-input
                    v-model="dataConfig.sql"
                    type="textarea"
                    :rows="6"
                    placeholder="SELECT x_field, y_field FROM table_name"
                  />
                </el-form-item>
                
                <el-form-item label="X轴字段">
                  <el-input v-model="dataConfig.fieldMapping.xField" placeholder="X轴字段名" />
                </el-form-item>
                
                <el-form-item label="Y轴字段">
                  <el-input v-model="dataConfig.fieldMapping.yField" placeholder="Y轴字段名" />
                </el-form-item>
                
                <el-form-item>
                  <el-button type="primary" :loading="queryLoading" @click="handleQueryData">
                    查询数据
                  </el-button>
                </el-form-item>
              </el-form>
              
              <!-- 数据预览 -->
              <div v-if="queryData.length > 0" class="data-preview">
                <div class="preview-title">数据预览 (前10条)</div>
                <el-table :data="queryData.slice(0, 10)" size="small" max-height="200">
                  <el-table-column
                    v-for="key in getDataKeys()"
                    :key="key"
                    :prop="key"
                    :label="String(key)"
                    min-width="100"
                  />
                </el-table>
              </div>
            </div>
            <el-empty v-else description="请选择图表" />
          </el-tab-pane>
          
          <el-tab-pane label="样式配置" name="style">
            <div v-if="selectedChart" class="config-form">
              <el-form label-width="80px" size="small">
                <el-form-item label="主题">
                  <el-select v-model="styleConfig.colorTheme" style="width: 100%;">
                    <el-option label="默认蓝" value="default" />
                    <el-option label="简约绿" value="green" />
                    <el-option label="活力橙" value="orange" />
                    <el-option label="商务紫" value="purple" />
                  </el-select>
                </el-form-item>
                
                <el-form-item label="图例">
                  <el-switch v-model="styleConfig.showLegend" active-text="显示" inactive-text="隐藏" />
                </el-form-item>
                
                <el-form-item label="网格">
                  <el-switch v-model="styleConfig.showGrid" active-text="显示" inactive-text="隐藏" />
                </el-form-item>
                
                <el-form-item label="动画">
                  <el-switch v-model="styleConfig.animation" active-text="开启" inactive-text="关闭" />
                </el-form-item>
              </el-form>
            </div>
            <el-empty v-else description="请选择图表" />
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 预览弹窗 -->
    <el-dialog v-model="previewVisible" title="报表预览" width="90%">
      <div class="preview-container">
        <div v-for="(chart, index) in charts" :key="index" class="preview-chart">
          <h4>{{ chart.title }}</h4>
          <div ref="`preview-${index}`" style="height: 300px;" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, nextTick, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { ArrowLeft, DocumentChecked, View, Download, Plus, Close, DataLine, Histogram, PieChart, Aim, Odometer } from '@element-plus/icons-vue'
import { getDatasourceList } from '@/api/datasource'
import type { Datasource } from '@/api/datasource'

interface ChartConfig {
  id?: number
  title: string
  chartType: 'line' | 'bar' | 'pie' | 'radar' | 'scatter'
  positionX: number
  positionY: number
  width: number
  height: number
}

const route = useRoute()
const router = useRouter()

// 状态
const reportName = ref('未命名报表')
const saving = ref(false)
const charts = ref<ChartConfig[]>([])
const selectedChartIndex = ref(-1)
const activeTab = ref('chart')
const previewVisible = ref(false)
const queryLoading = ref(false)
const queryData = ref<Record<string, any>[]>([])
const datasources = ref<Datasource[]>([])
const canvasRef = ref<HTMLElement | null>(null)
const chartRefs = ref<any[]>([])

// 配置数据
const dataConfig = reactive({
  datasourceId: null as number | null,
  sql: 'SELECT * FROM ',
  fieldMapping: {
    xField: '',
    yField: ''
  }
})

const styleConfig = reactive({
  colorTheme: 'default',
  showLegend: true,
  showGrid: true,
  animation: true
})

// 图表类型
const chartTypes = [
  { type: 'line', name: '折线图', icon: DataLine },
  { type: 'bar', name: '柱状图', icon: Histogram },
  { type: 'pie', name: '饼图', icon: PieChart },
  { type: 'radar', name: '雷达图', icon: Aim },
  { type: 'scatter', name: '散点图', icon: Odometer }
]

// 计算属性
const selectedChart = computed(() => {
  if (selectedChartIndex.value >= 0 && selectedChartIndex.value < charts.value.length) {
    return charts.value[selectedChartIndex.value]
  }
  return null
})

// 颜色主题
const colorThemes: Record<string, string[]> = {
  default: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de'],
  green: ['#67e0e3', '#32c5e9', '#9fe6b8', '#ffdb5c', '#ff9f7f'],
  orange: ['#ff9f7f', '#ffd85c', '#9fe6b8', '#67e0e3', '#32c5e9'],
  purple: ['#ba7ec2', '#8b91c2', '#c2ba8b', '#91c2ba', '#c29191']
}

// 加载数据源
async function loadDatasources() {
  try {
    datasources.value = await getDatasourceList()
  } catch (e: any) {
    console.error('加载数据源失败:', e)
  }
}

// 返回
function goBack() {
  router.push('/report')
}

// 保存报表
async function handleSave() {
  saving.value = true
  try {
    // TODO: 调用保存API
    ElMessage.success('保存成功')
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

// 预览
function handlePreview() {
  previewVisible.value = true
  nextTick(() => {
    // 渲染预览图表
  })
}

// 导出
function handleExport() {
  ElMessage.info('导出功能开发中...')
}

// 拖拽开始
function onDragStart(e: DragEvent, chartType: any) {
  e.dataTransfer?.setData('chartType', chartType.type)
}

// 拖拽放置
function onDrop(e: DragEvent) {
  const chartType = e.dataTransfer?.getData('chartType')
  if (chartType) {
    const rect = canvasRef.value?.getBoundingClientRect()
    if (rect) {
      charts.value.push({
        title: `${chartType.toUpperCase()}图`,
        chartType: chartType as any,
        positionX: e.clientX - rect.left - 100,
        positionY: e.clientY - rect.top - 50,
        width: 400,
        height: 300
      })
      selectedChartIndex.value = charts.value.length - 1
    }
  }
}

// 选择图表
function selectChart(index: number) {
  selectedChartIndex.value = index
}

// 删除图表
function removeChart(index: number) {
  charts.value.splice(index, 1)
  selectedChartIndex.value = -1
}

// 拖拽移动
let isDragging = false
let dragIndex = -1
let dragOffset = { x: 0, y: 0 }

function startDrag(e: MouseEvent, index: number) {
  isDragging = true
  dragIndex = index
  dragOffset = {
    x: e.clientX - charts.value[index].positionX,
    y: e.clientY - charts.value[index].positionY
  }
  
  document.addEventListener('mousemove', onDrag)
  document.addEventListener('mouseup', stopDrag)
}

function onDrag(e: MouseEvent) {
  if (!isDragging) return
  
  const rect = canvasRef.value?.getBoundingClientRect()
  if (rect && dragIndex >= 0) {
    charts.value[dragIndex].positionX = Math.max(0, Math.min(e.clientX - dragOffset.x, rect.width - charts.value[dragIndex].width))
    charts.value[dragIndex].positionY = Math.max(0, Math.min(e.clientY - dragOffset.y, rect.height - charts.value[dragIndex].height))
  }
}

function stopDrag() {
  isDragging = false
  dragIndex = -1
  document.removeEventListener('mousemove', onDrag)
  document.removeEventListener('mouseup', stopDrag)
}

// 获取图表样式
function getChartStyle(chart: ChartConfig) {
  return {
    left: `${chart.positionX}px`,
    top: `${chart.positionY}px`,
    width: `${chart.width}px`,
    height: `${chart.height}px`
  }
}

// 查询数据
async function handleQueryData() {
  if (!dataConfig.datasourceId) {
    ElMessage.warning('请选择数据源')
    return
  }
  if (!dataConfig.sql) {
    ElMessage.warning('请输入SQL语句')
    return
  }
  
  queryLoading.value = true
  try {
    // TODO: 调用查询API
    // queryData.value = await queryData(dataConfig.datasourceId, dataConfig.sql)
    ElMessage.success('查询成功')
  } catch (e: any) {
    ElMessage.error(e.message || '查询失败')
  } finally {
    queryLoading.value = false
  }
}

// 获取数据字段
function getDataKeys() {
  if (queryData.value.length > 0) {
    return Object.keys(queryData.value[0])
  }
  return []
}

// 渲染图表
function renderChart(index: number) {
  nextTick(() => {
    const el = chartRefs.value[index]
    if (el && charts.value[index]) {
      const chart = charts.value[index]
      const colors = colorThemes[styleConfig.colorTheme] || colorThemes.default
      
      const option: echarts.EChartsOption = {
        color: colors,
        tooltip: { trigger: 'axis' },
        legend: { show: styleConfig.showLegend },
        grid: { show: styleConfig.showGrid },
        xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五'] },
        yAxis: { type: 'value' },
        series: [{
          type: chart.chartType,
          data: [120, 200, 150, 80, 70],
          smooth: true,
          animation: styleConfig.animation
        }]
      }
      
      // 饼图特殊处理
      if (chart.chartType === 'pie') {
        option.xAxis = undefined
        option.series = [{
          type: 'pie',
          radius: '60%',
          data: [
            { value: 1048, name: '搜索引擎' },
            { value: 735, name: '直接访问' },
            { value: 580, name: '邮件营销' }
          ]
        }]
      }
      
      const chartInstance = echarts.init(el)
      chartInstance.setOption(option)
    }
  })
}

// 监听配置变化，重新渲染
watch([() => selectedChart.value?.chartType, () => styleConfig], () => {
  if (selectedChartIndex.value >= 0) {
    renderChart(selectedChartIndex.value)
  }
}, { deep: true })

onMounted(() => {
  loadDatasources()
})
</script>

<style scoped lang="scss">
.report-designer {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.toolbar {
  height: 50px;
  padding: 0 16px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.toolbar-left,
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.designer-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.components-panel {
  width: 200px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  
  .panel-title {
    padding: 12px 16px;
    font-weight: 600;
    border-bottom: 1px solid #e4e7ed;
  }
}

.component-list {
  padding: 12px;
}

.component-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  margin-bottom: 8px;
  background: #f5f7fa;
  border-radius: 4px;
  cursor: grab;
  
  &:hover {
    background: #e4e7ed;
  }
}

.canvas-container {
  flex: 1;
  padding: 20px;
  overflow: auto;
}

.canvas {
  position: relative;
  min-width: 100%;
  min-height: 100%;
  background: #fff;
  border: 2px dashed #dcdfe6;
  border-radius: 4px;
}

.canvas-empty {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: #909399;
  
  p {
    margin-top: 12px;
  }
}

.chart-wrapper {
  position: absolute;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  cursor: move;
  
  &.active {
    border-color: #409eff;
    box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
  }
  
  .chart-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 12px;
    border-bottom: 1px solid #e4e7ed;
    background: #fafafa;
    
    span {
      font-weight: 500;
    }
    
    .chart-actions {
      display: none;
    }
  }
  
  &:hover .chart-actions {
    display: block;
  }
  
  .chart-body {
    padding: 8px;
  }
  
  .chart-echart {
    height: calc(100% - 40px);
  }
}

.config-panel {
  width: 320px;
  background: #fff;
  border-left: 1px solid #e4e7ed;
}

.config-form {
  padding: 16px;
}

.data-preview {
  margin-top: 16px;
  
  .preview-title {
    font-weight: 500;
    margin-bottom: 8px;
  }
}

.preview-container {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  
  .preview-chart {
    h4 {
      margin-bottom: 12px;
    }
  }
}
</style>
