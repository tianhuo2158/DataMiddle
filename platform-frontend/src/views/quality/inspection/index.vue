<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="质检类型">
          <el-select v-model="searchForm.inspectionType" placeholder="全部" clearable style="width:130px">
            <el-option label="采购入库" :value="1" />
            <el-option label="生产入库" :value="2" />
            <el-option label="退货入库" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.inspectionStatus" placeholder="全部" clearable style="width:120px">
            <el-option label="待质检" :value="1" />
            <el-option label="质检中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已审核" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品编码">
          <el-input v-model="searchForm.productCode" placeholder="商品编码" clearable style="width:150px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card class="table-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>质检单列表</span>
          <el-button type="primary" @click="handleAdd">新建质检单</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="inspectionNo" label="质检单号" width="170" />
        <el-table-column prop="productCode" label="商品编码" width="120" />
        <el-table-column prop="productName" label="商品名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="batchNo" label="批次号" width="130" />
        <el-table-column prop="inspectionType" label="质检类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="[,'primary','success','warning'][row.inspectionType]">
              {{ { 1:'采购入库', 2:'生产入库', 3:'退货入库' }[row.inspectionType] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inspectionQty" label="质检数量" width="90" align="right" />
        <el-table-column prop="qualifiedQty" label="合格数量" width="90" align="right">
          <template #default="{ row }">
            <span style="color:#67c23a">{{ row.qualifiedQty ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="unqualifiedQty" label="不合格" width="80" align="right">
          <template #default="{ row }">
            <span style="color:#f56c6c">{{ row.unqualifiedQty ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="inspectionStatus" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="statusType(row.inspectionStatus)">
              {{ statusLabel(row.inspectionStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inspectorName" label="质检员" width="90" />
        <el-table-column prop="createTime" label="创建时间" width="155">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.inspectionStatus === 1" type="warning" link @click="handleExecute(row)">执行质检</el-button>
            <el-button v-if="row.inspectionStatus === 3" type="success" link @click="handleAudit(row)">审核</el-button>
            <el-button v-if="row.inspectionStatus === 1" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新建质检单弹窗 -->
    <el-dialog v-model="createVisible" title="新建质检单" width="580px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="100px">
        <el-form-item label="商品ID" prop="productId">
          <el-input-number v-model="createForm.productId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="商品编码" prop="productCode">
          <el-input v-model="createForm.productCode" />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="createForm.productName" />
        </el-form-item>
        <el-form-item label="批次号">
          <el-input v-model="createForm.batchNo" />
        </el-form-item>
        <el-form-item label="质检类型" prop="inspectionType">
          <el-select v-model="createForm.inspectionType" style="width:100%">
            <el-option label="采购入库" :value="1" />
            <el-option label="生产入库" :value="2" />
            <el-option label="退货入库" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="质检数量" prop="inspectionQty">
          <el-input-number v-model="createForm.inspectionQty" :min="0.01" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="质检员">
          <el-input v-model="createForm.inspectorName" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate" :loading="submitLoading">创建</el-button>
      </template>
    </el-dialog>

    <!-- 执行质检弹窗 -->
    <el-dialog v-model="executeVisible" :title="`执行质检 — ${currentRow.inspectionNo}`" width="700px">
      <el-alert type="info" :closable="false" style="margin-bottom:16px">
        商品：{{ currentRow.productName }} | 批次：{{ currentRow.batchNo || '-' }} | 质检数量：{{ currentRow.inspectionQty }}
      </el-alert>
      <el-form label-width="80px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="合格数量">
              <el-input-number v-model="executeForm.qualifiedQty" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="不合格数">
              <el-input-number v-model="executeForm.unqualifiedQty" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div style="font-weight:600;margin-bottom:12px">质检项明细</div>
      <el-table :data="inspectionItems" border size="small">
        <el-table-column prop="itemName" label="质检项" />
        <el-table-column prop="standardValue" label="标准值" width="120" />
        <el-table-column label="实测值" width="140">
          <template #default="{ row }">
            <el-input v-model="row.actualValue" size="small" placeholder="填写实测值" />
          </template>
        </el-table-column>
        <el-table-column label="是否合格" width="110" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.isQualified" :active-value="1" :inactive-value="0" active-text="合格" inactive-text="不合格" />
          </template>
        </el-table-column>
        <el-table-column label="备注" width="130">
          <template #default="{ row }">
            <el-input v-model="row.remark" size="small" placeholder="备注" />
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="executeVisible = false">取消</el-button>
        <el-button type="primary" @click="submitExecute" :loading="submitLoading">提交质检结果</el-button>
      </template>
    </el-dialog>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" :title="`审核质检单 — ${currentRow.inspectionNo}`" width="480px">
      <el-form :model="auditForm" label-width="90px">
        <el-form-item label="审核结论">
          <el-radio-group v-model="auditForm.auditResult">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">不通过</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核人">
          <el-input v-model="auditForm.auditorName" placeholder="请输入审核人姓名" />
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input v-model="auditForm.auditRemark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit" :loading="submitLoading">提交审核</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="质检单详情" width="680px">
      <template v-if="detailData">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="质检单号" :span="2">{{ detailData.inspectionNo }}</el-descriptions-item>
          <el-descriptions-item label="商品编码">{{ detailData.productCode }}</el-descriptions-item>
          <el-descriptions-item label="商品名称">{{ detailData.productName }}</el-descriptions-item>
          <el-descriptions-item label="批次号">{{ detailData.batchNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="质检类型">
            {{ { 1:'采购入库', 2:'生产入库', 3:'退货入库' }[detailData.inspectionType] }}
          </el-descriptions-item>
          <el-descriptions-item label="质检数量">{{ detailData.inspectionQty }}</el-descriptions-item>
          <el-descriptions-item label="合格数量">
            <span style="color:#67c23a;font-weight:600">{{ detailData.qualifiedQty ?? '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="不合格数量">
            <span style="color:#f56c6c;font-weight:600">{{ detailData.unqualifiedQty ?? '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(detailData.inspectionStatus)">{{ statusLabel(detailData.inspectionStatus) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="质检员">{{ detailData.inspectorName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="质检时间">{{ formatTime(detailData.inspectionTime) }}</el-descriptions-item>
          <el-descriptions-item label="审核结果">
            <span v-if="detailData.auditResult">{{ detailData.auditResult === 1 ? '通过' : '不通过' }}</span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="审核人">{{ detailData.auditorName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核时间">{{ formatTime(detailData.auditTime) }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
        </el-descriptions>
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<any[]>([])
const createVisible = ref(false)
const executeVisible = ref(false)
const auditVisible = ref(false)
const detailVisible = ref(false)
const currentRow = ref<any>({})
const detailData = ref<any>(null)
const inspectionItems = ref<any[]>([])
const createFormRef = ref()

const searchForm = reactive({ inspectionType: null, inspectionStatus: null, productCode: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const createForm = reactive({
  productId: null, productCode: '', productName: '', batchNo: '',
  inspectionType: 1, inspectionQty: 1, inspectorName: '', remark: ''
})
const createRules = {
  productId: [{ required: true, message: '请输入商品ID', trigger: 'blur' }],
  productCode: [{ required: true, message: '请输入商品编码', trigger: 'blur' }],
  productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  inspectionType: [{ required: true, message: '请选择质检类型', trigger: 'change' }],
  inspectionQty: [{ required: true, message: '请输入质检数量', trigger: 'blur' }]
}
const executeForm = reactive({ qualifiedQty: 0, unqualifiedQty: 0 })
const auditForm = reactive({ auditResult: 1, auditorName: '', auditorId: 1, auditRemark: '' })

const statusType = (s: number) => ({ 1: 'warning', 2: 'primary', 3: 'success', 4: 'success' }[s] || 'info') as any
const statusLabel = (s: number) => ({ 1: '待质检', 2: '质检中', 3: '已完成', 4: '已审核' }[s] || '-')
const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.inspectionType) params.inspectionType = searchForm.inspectionType
    if (searchForm.inspectionStatus) params.inspectionStatus = searchForm.inspectionStatus
    if (searchForm.productCode) params.productCode = searchForm.productCode
    const res = await axios.get('/api/quality/inspection/page', { params })
    if (res.data.code === 200) {
      const page = res.data.data
      tableData.value = page.records || page.list || []
      pagination.total = page.total || 0
    }
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { Object.assign(searchForm, { inspectionType: null, inspectionStatus: null, productCode: '' }); pagination.current = 1; loadData() }

const handleAdd = () => {
  Object.assign(createForm, { productId: null, productCode: '', productName: '', batchNo: '', inspectionType: 1, inspectionQty: 1, inspectorName: '', remark: '' })
  createVisible.value = true
}

const submitCreate = async () => {
  await createFormRef.value?.validate()
  submitLoading.value = true
  try {
    const res = await axios.post('/api/quality/inspection/create', createForm)
    if (res.data.code === 200) { ElMessage.success('创建成功'); createVisible.value = false; loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('创建失败') }
  finally { submitLoading.value = false }
}

const handleExecute = async (row: any) => {
  currentRow.value = row
  executeForm.qualifiedQty = 0
  executeForm.unqualifiedQty = 0
  // 加载质检项配置
  try {
    const res = await axios.get('/api/quality/config/active')
    if (res.data.code === 200) {
      inspectionItems.value = (res.data.data || []).map((item: any) => ({
        configId: item.configId,
        itemName: item.itemName,
        itemType: item.itemType,
        standardValue: item.standardDesc || '',
        actualValue: '',
        isQualified: 1,
        remark: ''
      }))
    }
  } catch {
    inspectionItems.value = []
  }
  executeVisible.value = true
}

const submitExecute = async () => {
  submitLoading.value = true
  try {
    // 先执行质检录入项目明细
    const items = inspectionItems.value.map(item => ({
      configId: item.configId,
      itemName: item.itemName,
      itemType: item.itemType,
      standardValue: item.standardValue,
      actualValue: item.actualValue,
      isQualified: item.isQualified,
      remark: item.remark,
      inspectionResult: item.isQualified === 1 ? '合格' : '不合格'
    }))
    const res = await axios.post(`/api/quality/inspection/execute/${currentRow.value.inspectionId}`, items)
    if (res.data.code === 200) {
      ElMessage.success('质检结果提交成功')
      executeVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.data.message || '提交失败')
    }
  } catch { ElMessage.error('提交失败') }
  finally { submitLoading.value = false }
}

const handleAudit = (row: any) => {
  currentRow.value = row
  Object.assign(auditForm, { auditResult: 1, auditorName: '', auditorId: 1, auditRemark: '' })
  auditVisible.value = true
}

const submitAudit = async () => {
  if (!auditForm.auditorName) { ElMessage.warning('请输入审核人姓名'); return }
  submitLoading.value = true
  try {
    const res = await axios.post(`/api/quality/inspection/audit/${currentRow.value.inspectionId}`, null, {
      params: {
        auditResult: auditForm.auditResult,
        auditorId: auditForm.auditorId,
        auditorName: auditForm.auditorName,
        auditRemark: auditForm.auditRemark
      }
    })
    if (res.data.code === 200) { ElMessage.success('审核成功'); auditVisible.value = false; loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('审核失败') }
  finally { submitLoading.value = false }
}

const handleDetail = async (row: any) => {
  try {
    const res = await axios.get(`/api/quality/inspection/${row.inspectionId}`)
    if (res.data.code === 200) {
      detailData.value = res.data.data
      detailVisible.value = true
    }
  } catch { ElMessage.error('查询失败') }
}

const handleDelete = async (row: any) => {
  await ElMessageBox.confirm(`确定删除质检单 ${row.inspectionNo}？`, '提示', { type: 'warning' })
  try {
    const res = await axios.delete(`/api/quality/inspection/${row.inspectionId}`)
    if (res.data.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('删除失败') }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
