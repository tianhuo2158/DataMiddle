<template>
  <div class="presale-config-container">
    <!-- 顶部筛选 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="预售活动">
          <el-select
            v-model="searchForm.activityId"
            placeholder="选择活动"
            clearable
            filterable
            style="width: 220px"
            @focus="loadActivities"
          >
            <el-option
              v-for="a in activityOptions"
              :key="a.id"
              :label="`${a.activityNo} - ${a.activityName}`"
              :value="a.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="商品关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="商品名称/编码"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
          <el-button type="success" @click="openCreateDialog">
            <el-icon><Plus /></el-icon> 新增商品配置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="activityId" label="活动ID" width="90" align="center" />
        <el-table-column prop="productCode" label="商品编码" width="130" show-overflow-tooltip />
        <el-table-column prop="productName" label="商品名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="presalePrice" label="预售价" width="110" align="right">
          <template #default="{ row }">
            <span class="price">¥{{ row.presalePrice }}</span>
          </template>
        </el-table-column>
        <el-table-column label="定金" width="130" align="right">
          <template #default="{ row }">
            <div v-if="row.depositAmount">¥{{ row.depositAmount }}</div>
            <div v-else-if="row.depositRatio" class="text-gray">{{ (row.depositRatio * 100).toFixed(0) }}%</div>
            <div v-else class="text-gray">-</div>
          </template>
        </el-table-column>
        <el-table-column prop="balanceAmount" label="尾款" width="110" align="right">
          <template #default="{ row }">
            <span v-if="row.balanceAmount">¥{{ row.balanceAmount }}</span>
            <span v-else class="text-gray">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="estimatedShipDate" label="预计发货" width="120" align="center" />
        <el-table-column label="已售/上限" width="120" align="center">
          <template #default="{ row }">
            <span :class="{ 'sold-warn': row.soldQty >= row.presaleQtyLimit && row.presaleQtyLimit > 0 }">
              {{ row.soldQty }} / {{ row.presaleQtyLimit || '不限' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="limitPerUser" label="限购/人" width="90" align="center">
          <template #default="{ row }">{{ row.limitPerUser || '不限' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'" size="small">
              {{ row.status === 'ACTIVE' ? '有效' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openEditDialog(row)">编辑</el-button>
            <el-button
              v-if="row.status === 'ACTIVE'"
              size="small"
              type="warning"
              @click="handleDeactivate(row)"
            >停用</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑预售商品配置' : '新增预售商品配置'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-form-item label="预售活动" prop="activityId">
              <el-select
                v-model="form.activityId"
                placeholder="选择预售活动"
                filterable
                style="width: 100%"
                :disabled="isEdit"
                @focus="loadActivities"
              >
                <el-option
                  v-for="a in activityOptions"
                  :key="a.id"
                  :label="`${a.activityNo} - ${a.activityName}`"
                  :value="a.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="商品" prop="productId">
              <el-select
                v-model="form.productId"
                placeholder="搜索商品（输入名称/编码）"
                filterable
                remote
                :remote-method="searchProducts"
                :loading="productLoading"
                style="width: 100%"
                :disabled="isEdit"
              >
                <el-option
                  v-for="p in productOptions"
                  :key="p.id"
                  :label="`[${p.productCode}] ${p.productName}`"
                  :value="p.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预售价" prop="presalePrice">
              <el-input-number
                v-model="form.presalePrice"
                :min="0"
                :precision="2"
                style="width: 100%"
                @change="calcBalance"
              >
                <template #prefix>¥</template>
              </el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="定金模式">
              <el-radio-group v-model="depositMode" @change="onDepositModeChange">
                <el-radio value="amount">固定金额</el-radio>
                <el-radio value="ratio">百分比</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="depositMode === 'amount' ? '定金金额' : '定金比例'">
              <el-input-number
                v-if="depositMode === 'amount'"
                v-model="form.depositAmount"
                :min="0"
                :precision="2"
                style="width: 100%"
                @change="calcBalance"
              >
                <template #prefix>¥</template>
              </el-input-number>
              <el-input-number
                v-else
                v-model="depositRatioPercent"
                :min="1"
                :max="100"
                :precision="0"
                style="width: 100%"
                @change="onRatioChange"
              >
                <template #suffix>%</template>
              </el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="尾款金额">
              <el-input-number
                v-model="form.balanceAmount"
                :precision="2"
                style="width: 100%"
                disabled
              >
                <template #prefix>¥</template>
              </el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计发货日">
              <el-date-picker
                v-model="form.estimatedShipDate"
                type="date"
                placeholder="选择日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最晚发货日">
              <el-date-picker
                v-model="form.latestShipDate"
                type="date"
                placeholder="选择日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预售上限">
              <el-input-number
                v-model="form.presaleQtyLimit"
                :min="0"
                style="width: 100%"
                placeholder="0=不限"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="每人限购">
              <el-input-number
                v-model="form.limitPerUser"
                :min="0"
                style="width: 100%"
                placeholder="0=不限"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input
                v-model="form.remark"
                type="textarea"
                :rows="2"
                placeholder="选填"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ isEdit ? '保存修改' : '确认创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import request from '@/utils/request'

// ===================== 列表 =====================
const searchForm = reactive({ activityId: undefined as number | undefined, keyword: '' })
const tableData = ref<any[]>([])
const loading = ref(false)
const pagination = reactive({ current: 1, size: 10, total: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.activityId) params.activityId = searchForm.activityId
    if (searchForm.keyword) params.keyword = searchForm.keyword
    const res = await request<any>({ url: '/presale/product-config/page', method: 'get', params })
    if (res?.data) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => {
  searchForm.activityId = undefined; searchForm.keyword = ''
  pagination.current = 1; loadData()
}
const handleSizeChange = (size: number) => { pagination.size = size; pagination.current = 1; loadData() }
const handleCurrentChange = (page: number) => { pagination.current = page; loadData() }

const handleDeactivate = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确认停用「${row.productName}」的预售配置？`, '确认停用', { type: 'warning' })
    await request({ url: `/presale/product-config/${row.id}/deactivate`, method: 'post' })
    ElMessage.success('已停用')
    loadData()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

// ===================== 活动选项 =====================
const activityOptions = ref<any[]>([])
const loadActivities = async () => {
  if (activityOptions.value.length) return
  try {
    const res = await request<any>({
      url: '/presale/activity/page',
      method: 'get',
      params: { pageNum: 1, pageSize: 100 }
    })
    activityOptions.value = res?.data?.records || []
  } catch {}
}

// ===================== 商品搜索 =====================
const productOptions = ref<any[]>([])
const productLoading = ref(false)
const searchProducts = async (query: string) => {
  if (!query) return
  productLoading.value = true
  try {
    const res = await request<any>({
      url: '/masterdata/product/page',
      method: 'get',
      params: { pageNum: 1, pageSize: 20, keyword: query }
    })
    productOptions.value = res?.data?.records || []
  } catch {} finally {
    productLoading.value = false
  }
}

// ===================== 新增/编辑 =====================
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const depositMode = ref<'amount' | 'ratio'>('ratio')
const depositRatioPercent = ref(30)

const form = reactive({
  id: undefined as number | undefined,
  activityId: undefined as number | undefined,
  productId: undefined as number | undefined,
  presalePrice: undefined as number | undefined,
  depositAmount: undefined as number | undefined,
  depositRatio: undefined as number | undefined,
  balanceAmount: undefined as number | undefined,
  estimatedShipDate: '',
  latestShipDate: '',
  presaleQtyLimit: 0,
  limitPerUser: 0,
  remark: ''
})

const rules: FormRules = {
  activityId: [{ required: true, message: '请选择预售活动', trigger: 'change' }],
  productId: [{ required: true, message: '请选择商品', trigger: 'change' }],
  presalePrice: [{ required: true, message: '请输入预售价', trigger: 'blur' }]
}

const onDepositModeChange = () => {
  form.depositAmount = undefined
  form.depositRatio = undefined
  form.balanceAmount = undefined
}

const onRatioChange = (val: number) => {
  form.depositRatio = val / 100
  calcBalance()
}

const calcBalance = () => {
  const price = form.presalePrice
  if (!price) { form.balanceAmount = undefined; return }
  let deposit: number | undefined
  if (depositMode.value === 'amount' && form.depositAmount != null) {
    deposit = form.depositAmount
  } else if (depositMode.value === 'ratio' && form.depositRatio != null) {
    deposit = parseFloat((price * form.depositRatio).toFixed(2))
    form.depositAmount = deposit
  }
  if (deposit != null) {
    form.balanceAmount = parseFloat((price - deposit).toFixed(2))
  }
}

const openCreateDialog = () => {
  isEdit.value = false
  Object.assign(form, {
    id: undefined, activityId: searchForm.activityId, productId: undefined,
    presalePrice: undefined, depositAmount: undefined, depositRatio: 0.3,
    balanceAmount: undefined, estimatedShipDate: '', latestShipDate: '',
    presaleQtyLimit: 0, limitPerUser: 0, remark: ''
  })
  depositMode.value = 'ratio'
  depositRatioPercent.value = 30
  productOptions.value = []
  loadActivities()
  dialogVisible.value = true
}

const openEditDialog = (row: any) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    activityId: row.activityId,
    productId: row.productId,
    presalePrice: row.presalePrice,
    depositAmount: row.depositAmount,
    depositRatio: row.depositRatio,
    balanceAmount: row.balanceAmount,
    estimatedShipDate: row.estimatedShipDate || '',
    latestShipDate: row.latestShipDate || '',
    presaleQtyLimit: row.presaleQtyLimit || 0,
    limitPerUser: row.limitPerUser || 0,
    remark: row.remark || ''
  })
  depositMode.value = row.depositRatio ? 'ratio' : 'amount'
  depositRatioPercent.value = row.depositRatio ? Math.round(row.depositRatio * 100) : 30
  // 回填商品选项
  productOptions.value = [{ id: row.productId, productCode: row.productCode, productName: row.productName }]
  loadActivities()
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload: any = { ...form }
    if (depositMode.value === 'ratio') {
      payload.depositAmount = undefined
      payload.depositRatio = depositRatioPercent.value / 100
    } else {
      payload.depositRatio = undefined
    }
    if (isEdit.value) {
      await request({ url: '/presale/product-config/update', method: 'put', data: payload })
      ElMessage.success('修改成功')
    } else {
      await request({ url: '/presale/product-config/create', method: 'post', data: payload })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadActivities()
  loadData()
})
</script>

<style scoped lang="scss">
.presale-config-container { padding: 20px; }
.search-card, .table-card { margin-bottom: 16px; }
.pagination-container { margin-top: 20px; display: flex; justify-content: flex-end; }
.price { font-weight: 600; color: #e6a23c; }
.sold-warn { color: #f56c6c; font-weight: 600; }
.text-gray { color: #c0c4cc; font-size: 13px; }
</style>
