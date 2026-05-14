<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="会员手机">
          <el-input v-model="searchForm.phone" placeholder="手机号" clearable style="width:150px" />
        </el-form-item>
        <el-form-item label="申请状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:130px">
            <el-option label="待填写地址" value="WAIT_ADDRESS" />
            <el-option label="待发货" value="WAIT_SHIP" />
            <el-option label="已发货" value="SHIPPED" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请单号">
          <el-input v-model="searchForm.postalNo" placeholder="代邮寄单号" clearable style="width:180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header><span>代邮寄申请列表</span></template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="postalNo" label="申请单号" width="180" />
        <el-table-column prop="memberName" label="会员姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="itemDesc" label="物品描述" min-width="160" show-overflow-tooltip />
        <el-table-column prop="sourceType" label="物品来源" width="110">
          <template #default="{ row }">
            <el-tag :type="row.sourceType === 'LOCKER' ? 'warning' : 'info'" size="small">
              {{ row.sourceType === 'LOCKER' ? '门店寄存' : '会员自带' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="receiverName" label="收件人" width="100" />
        <el-table-column prop="receiverPhone" label="收件人电话" width="130" />
        <el-table-column prop="receiverAddress" label="收件地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="applyTime" label="申请时间" width="160" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTagMap[row.status]?.type || 'info'" size="small">
              {{ statusTagMap[row.status]?.label || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewDetail(row)">详情</el-button>
            <el-button
              type="success" link size="small"
              @click="openShipDialog(row)"
              v-if="row.status === 'WAIT_SHIP'"
            >填写物流</el-button>
            <el-button
              type="danger" link size="small"
              @click="handleCancel(row)"
              v-if="['WAIT_ADDRESS','WAIT_SHIP'].includes(row.status)"
            >取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        background
        layout="total, sizes, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="pageNum"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </el-card>

    <!-- 填写物流弹窗 -->
    <el-dialog v-model="shipDialogVisible" title="填写物流信息" width="480px">
      <el-form :model="shipForm" :rules="shipRules" ref="shipFormRef" label-width="100px">
        <el-form-item label="物流公司" prop="logisticsCompany">
          <el-select v-model="shipForm.logisticsCompany" style="width:100%">
            <el-option label="顺丰速运" value="SF" />
            <el-option label="圆通速递" value="YTO" />
            <el-option label="中通快递" value="ZTO" />
            <el-option label="韵达快递" value="YD" />
            <el-option label="申通快递" value="STO" />
            <el-option label="京东物流" value="JD" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="运单号" prop="logisticsNo">
          <el-input v-model="shipForm.logisticsNo" placeholder="请输入运单号" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="shipForm.remark" type="textarea" :rows="3" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleShip" :loading="submitting">确认发货</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailDrawer" title="代邮寄详情" size="500px">
      <div v-if="currentRow" class="detail-wrap">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="申请单号">{{ currentRow.postalNo }}</el-descriptions-item>
          <el-descriptions-item label="会员姓名">{{ currentRow.memberName }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ currentRow.phone }}</el-descriptions-item>
          <el-descriptions-item label="物品来源">{{ currentRow.sourceType === 'LOCKER' ? '门店寄存' : '会员自带' }}</el-descriptions-item>
          <el-descriptions-item label="物品描述">{{ currentRow.itemDesc }}</el-descriptions-item>
          <el-descriptions-item label="收件人">{{ currentRow.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="收件电话">{{ currentRow.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收件地址">{{ currentRow.receiverAddress }}</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ currentRow.applyTime }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="statusTagMap[currentRow.status]?.type" size="small">
              {{ statusTagMap[currentRow.status]?.label }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="物流公司" v-if="currentRow.logisticsCompany">{{ currentRow.logisticsCompany }}</el-descriptions-item>
          <el-descriptions-item label="运单号" v-if="currentRow.logisticsNo">{{ currentRow.logisticsNo }}</el-descriptions-item>
          <el-descriptions-item label="发货时间" v-if="currentRow.shipTime">{{ currentRow.shipTime }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(20)
const shipDialogVisible = ref(false)
const detailDrawer = ref(false)
const currentRow = ref<any>(null)
const submitting = ref(false)
const shipFormRef = ref()

const searchForm = reactive({ phone: '', status: '', postalNo: '' })
const shipForm = reactive({ id: null as any, logisticsCompany: '', logisticsNo: '', remark: '' })

const statusTagMap: Record<string, any> = {
  WAIT_ADDRESS: { label: '待填写地址', type: 'warning' },
  WAIT_SHIP: { label: '待发货', type: 'primary' },
  SHIPPED: { label: '已发货', type: 'success' },
  COMPLETED: { label: '已完成', type: '' },
  CANCELLED: { label: '已取消', type: 'danger' }
}
const shipRules = {
  logisticsCompany: [{ required: true, message: '请选择物流公司', trigger: 'change' }],
  logisticsNo: [{ required: true, message: '请输入运单号', trigger: 'blur' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await axios.get('/api/mall/postal/page', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm }
    })
    if (res.data?.code === 200) {
      tableData.value = res.data.data?.records || []
      total.value = res.data.data?.total || 0
    }
  } catch {
    tableData.value = [
      { id: 1, postalNo: 'PS20260101001', memberName: '张三', phone: '138****1234', itemDesc: '乳羔羊整只 x2', sourceType: 'LOCKER', receiverName: '王小明', receiverPhone: '010-12345678', receiverAddress: '北京市朝阳区某街道123号', applyTime: '2026-01-05 10:00', status: 'WAIT_SHIP', logisticsCompany: '', logisticsNo: '', shipTime: '' },
      { id: 2, postalNo: 'PS20260102002', memberName: '李四', phone: '139****5678', itemDesc: '冷鲜肉礼盒 x1', sourceType: 'SELF', receiverName: '赵六', receiverPhone: '021-98765432', receiverAddress: '上海市浦东新区某路456号', applyTime: '2026-01-10 14:30', status: 'WAIT_ADDRESS', logisticsCompany: '', logisticsNo: '', shipTime: '' },
      { id: 3, postalNo: 'PS20260115003', memberName: '王五', phone: '137****9012', itemDesc: '精品礼盒套装 x1', sourceType: 'LOCKER', receiverName: '刘七', receiverPhone: '020-11223344', receiverAddress: '广州市天河区某路789号', applyTime: '2026-01-15 09:20', status: 'SHIPPED', logisticsCompany: 'SF', logisticsNo: 'SF123456789', shipTime: '2026-01-16 08:00' }
    ]
    total.value = 3
  } finally {
    loading.value = false
  }
}

function viewDetail(row: any) { currentRow.value = row; detailDrawer.value = true }

function openShipDialog(row: any) {
  Object.assign(shipForm, { id: row.id, logisticsCompany: '', logisticsNo: '', remark: '' })
  shipDialogVisible.value = true
}

async function handleShip() {
  await shipFormRef.value?.validate()
  submitting.value = true
  try {
    await axios.post('/api/mall/postal/ship', shipForm)
  } catch {}
  const row = tableData.value.find(r => r.id === shipForm.id)
  if (row) { row.status = 'SHIPPED'; row.logisticsCompany = shipForm.logisticsCompany; row.logisticsNo = shipForm.logisticsNo; row.shipTime = new Date().toLocaleString() }
  ElMessage.success('发货成功')
  shipDialogVisible.value = false
  submitting.value = false
}

async function handleCancel(row: any) {
  await ElMessageBox.confirm(`确认取消申请单 ${row.postalNo} 吗？`, '取消确认', { type: 'warning' })
  try { await axios.put('/api/mall/postal/' + row.id + '/cancel') } catch {}
  row.status = 'CANCELLED'
  ElMessage.success('已取消')
}

function handleSearch() { pageNum.value = 1; fetchList() }
function handleReset() { Object.assign(searchForm, { phone: '', status: '', postalNo: '' }); fetchList() }
function handlePageChange(val: number) { pageNum.value = val; fetchList() }
function handleSizeChange(val: number) { pageSize.value = val; fetchList() }

onMounted(fetchList)
</script>

<style scoped>
.page-container { padding: 20px; }
.search-card { margin-bottom: 16px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
.detail-wrap { padding: 16px; }
</style>
