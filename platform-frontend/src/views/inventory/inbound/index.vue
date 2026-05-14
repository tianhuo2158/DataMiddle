<template>
  <div class="inbound-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="入库单号">
          <el-input
            v-model="searchForm.inboundNo"
            placeholder="请输入入库单号"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部状态"
            clearable
            style="width: 130px"
          >
            <el-option label="待审批" value="PENDING" />
            <el-option label="已审批" value="APPROVED" />
            <el-option label="已入库" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="toolbar-card" shadow="never">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新建入库单
      </el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="inboundNo" label="入库单号" min-width="160" show-overflow-tooltip />
        <el-table-column prop="supplierName" label="供应商" min-width="150" show-overflow-tooltip />
        <el-table-column prop="warehouseName" label="仓库" width="130" show-overflow-tooltip />
        <el-table-column prop="totalQty" label="总数量" width="90" align="center" />
        <el-table-column prop="totalAmount" label="总金额" width="110" align="center">
          <template #default="{ row }">
            <span v-if="row.totalAmount">¥{{ row.totalAmount }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approver" label="审批人" width="100" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="170" align="center" />
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button
              v-if="row.status === 'PENDING'"
              type="success"
              link
              @click="handleApprove(row)"
            >
              <el-icon><Check /></el-icon>
              审批
            </el-button>
            <el-button
              v-if="row.status === 'APPROVED'"
              type="warning"
              link
              @click="handleExecute(row)"
            >
              <el-icon><Upload /></el-icon>
              执行入库
            </el-button>
            <el-button
              v-if="row.status === 'PENDING'"
              type="danger"
              link
              @click="handleCancel(row)"
            >
              <el-icon><Close /></el-icon>
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新建入库单对话框 -->
    <el-dialog v-model="createDialogVisible" title="新建采购入库单" width="700px" @close="resetCreateForm">
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商ID" prop="supplierId">
              <el-input-number
                v-model="createForm.supplierId"
                :min="1"
                controls-position="right"
                style="width: 100%"
                placeholder="供应商ID"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="仓库ID" prop="warehouseId">
              <el-input-number
                v-model="createForm.warehouseId"
                :min="1"
                controls-position="right"
                style="width: 100%"
                placeholder="仓库ID"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="createForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider>入库明细</el-divider>
        <div v-for="(item, idx) in createForm.items" :key="idx" class="item-row">
          <el-row :gutter="10" align="middle">
            <el-col :span="6">
              <el-input-number v-model="item.productId" :min="1" controls-position="right" style="width: 100%" placeholder="商品ID" />
            </el-col>
            <el-col :span="5">
              <el-input v-model="item.unit" placeholder="单位" />
            </el-col>
            <el-col :span="5">
              <el-input-number v-model="item.planQty" :min="1" controls-position="right" style="width: 100%" placeholder="计划数量" />
            </el-col>
            <el-col :span="5">
              <el-input-number v-model="item.unitPrice" :min="0" :precision="2" controls-position="right" style="width: 100%" placeholder="单价" />
            </el-col>
            <el-col :span="3">
              <el-button type="danger" link @click="removeItem(idx)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </el-col>
          </el-row>
        </div>
        <el-button type="dashed" @click="addItem" style="width: 100%; margin-top: 8px;">
          <el-icon><Plus /></el-icon> 添加明细
        </el-button>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="入库单详情" width="800px">
      <el-descriptions :column="2" border v-if="currentDetail">
        <el-descriptions-item label="入库单号">{{ currentDetail.inboundNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(currentDetail.status)" size="small">
            {{ statusLabel(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="供应商">{{ currentDetail.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ currentDetail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="总数量">{{ currentDetail.totalQty }}</el-descriptions-item>
        <el-descriptions-item label="总金额">{{ currentDetail.totalAmount ? '¥' + currentDetail.totalAmount : '-' }}</el-descriptions-item>
        <el-descriptions-item label="审批人">{{ currentDetail.approver || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审批时间">{{ currentDetail.approveTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentDetail.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentDetail.createTime }}</el-descriptions-item>
      </el-descriptions>
      <el-table v-if="currentDetail?.items?.length" :data="currentDetail.items" border style="margin-top: 16px;">
        <el-table-column prop="productCode" label="商品编码" />
        <el-table-column prop="productName" label="商品名称" />
        <el-table-column prop="unit" label="单位" width="70" align="center" />
        <el-table-column prop="planQty" label="计划数量" width="100" align="center" />
        <el-table-column prop="actualQty" label="实际数量" width="100" align="center" />
        <el-table-column prop="unitPrice" label="单价" width="100" align="center" />
        <el-table-column prop="amount" label="金额" width="110" align="center" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus, View, Check, Upload, Close, Delete } from '@element-plus/icons-vue'
import request from '@/utils/request'
import type { PurchaseInbound } from '@/types/system'

const searchForm = reactive({ inboundNo: '', status: '' })
const tableData = ref<PurchaseInbound[]>([])
const loading = ref(false)
const pagination = reactive({ page: 1, size: 10, total: 0 })

const createDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const submitLoading = ref(false)
const createFormRef = ref<FormInstance>()
const currentDetail = ref<PurchaseInbound | null>(null)

const createForm = reactive({
  supplierId: undefined as number | undefined,
  warehouseId: undefined as number | undefined,
  remark: '',
  items: [] as any[]
})

const createRules: FormRules = {
  supplierId: [{ required: true, message: '请输入供应商ID', trigger: 'blur' }],
  warehouseId: [{ required: true, message: '请输入仓库ID', trigger: 'blur' }]
}

const statusLabel = (status: string) => {
  const map: Record<string, string> = {
    PENDING: '待审批', APPROVED: '已审批', COMPLETED: '已入库', CANCELLED: '已取消'
  }
  return map[status] || status
}

const statusType = (status: string): any => {
  const map: Record<string, string> = {
    PENDING: 'warning', APPROVED: 'primary', COMPLETED: 'success', CANCELLED: 'info'
  }
  return map[status] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: pagination.page, size: pagination.size }
    if (searchForm.inboundNo) params.inboundNo = searchForm.inboundNo
    if (searchForm.status) params.status = searchForm.status
    const res = await request<any>({ url: '/purchase/inbound/list', method: 'get', params })
    if (res && res.data) {
      const data = res.data
      if (Array.isArray(data)) {
        tableData.value = data
        pagination.total = data.length
      } else {
        tableData.value = data.records || data.list || []
        pagination.total = data.total || 0
      }
    }
  } catch {
    ElMessage.error('加载入库数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => {
  searchForm.inboundNo = ''
  searchForm.status = ''
  pagination.page = 1
  loadData()
}
const handleSizeChange = (size: number) => { pagination.size = size; pagination.page = 1; loadData() }
const handleCurrentChange = (page: number) => { pagination.page = page; loadData() }

const handleCreate = () => {
  createForm.supplierId = undefined
  createForm.warehouseId = undefined
  createForm.remark = ''
  createForm.items = []
  createDialogVisible.value = true
}

const addItem = () => {
  createForm.items.push({ productId: undefined, unit: '', planQty: 1, unitPrice: 0 })
}
const removeItem = (idx: number) => { createForm.items.splice(idx, 1) }

const resetCreateForm = () => { createFormRef.value?.resetFields() }

const handleCreateSubmit = async () => {
  if (!createFormRef.value) return
  try {
    await createFormRef.value.validate()
    submitLoading.value = true
    await request({ url: '/purchase/inbound/create', method: 'post', data: createForm })
    ElMessage.success('创建成功')
    createDialogVisible.value = false
    loadData()
  } catch (e: any) {
    if (e !== false) ElMessage.error('创建失败')
  } finally {
    submitLoading.value = false
  }
}

const handleDetail = async (row: PurchaseInbound) => {
  try {
    const res = await request<PurchaseInbound>({ url: `/purchase/inbound/${row.id}`, method: 'get' })
    currentDetail.value = res.data
    detailDialogVisible.value = true
  } catch {
    ElMessage.error('获取详情失败')
  }
}

const handleApprove = async (row: PurchaseInbound) => {
  try {
    await ElMessageBox.confirm('确定审批通过该入库单？', '审批确认', {
      confirmButtonText: '通过', cancelButtonText: '取消', type: 'warning'
    })
    await request({
      url: `/purchase/inbound/${row.id}/approve`,
      method: 'post',
      data: { auditorName: '管理员', remark: '审批通过' }
    })
    ElMessage.success('审批成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('审批失败')
  }
}

const handleExecute = async (row: PurchaseInbound) => {
  try {
    await ElMessageBox.confirm('确定执行入库操作？', '执行入库', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await request({ url: `/purchase/inbound/${row.id}/execute`, method: 'post' })
    ElMessage.success('入库成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('执行失败')
  }
}

const handleCancel = async (row: PurchaseInbound) => {
  try {
    await ElMessageBox.confirm('确定取消该入库单？', '取消确认', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await request({ url: `/purchase/inbound/${row.id}/cancel`, method: 'post', data: { reason: '手动取消' } })
    ElMessage.success('取消成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('取消失败')
  }
}

onMounted(() => { loadData() })
</script>

<style scoped lang="scss">
.inbound-container {
  padding: 20px;
}

.search-card,
.toolbar-card,
.table-card {
  margin-bottom: 16px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.item-row {
  margin-bottom: 8px;
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
}
</style>
