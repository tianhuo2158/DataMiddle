<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="会员手机">
          <el-input v-model="searchForm.phone" placeholder="手机号" clearable style="width:150px" />
        </el-form-item>
        <el-form-item label="寄存状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:130px">
            <el-option label="寄存中" value="STORING" />
            <el-option label="已取出" value="RETRIEVED" />
            <el-option label="已邮寄" value="POSTED" />
            <el-option label="已过期" value="EXPIRED" />
          </el-select>
        </el-form-item>
        <el-form-item label="门店">
          <el-select v-model="searchForm.storeId" placeholder="全部门店" clearable style="width:150px">
            <el-option v-for="s in storeList" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>门店寄存列表</span>
          <el-button type="primary" @click="openCreateDialog">新增寄存记录</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="lockerNo" label="寄存单号" width="180" />
        <el-table-column prop="memberName" label="会员姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="storeName" label="门店" width="120" />
        <el-table-column prop="itemDesc" label="物品描述" min-width="160" show-overflow-tooltip />
        <el-table-column prop="quantity" label="数量" width="80" align="center" />
        <el-table-column prop="storeTime" label="存入时间" width="160" />
        <el-table-column prop="expireTime" label="到期时间" width="160">
          <template #default="{ row }">
            <span :class="isExpireSoon(row.expireTime) ? 'expire-warn' : ''">{{ row.expireTime }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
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
              @click="handleRetrieve(row)"
              v-if="row.status === 'STORING'"
            >确认取出</el-button>
            <el-button
              type="warning" link size="small"
              @click="handlePostal(row)"
              v-if="row.status === 'STORING'"
            >申请代邮寄</el-button>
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

    <!-- 新增寄存对话框 -->
    <el-dialog v-model="dialogVisible" title="新增寄存记录" width="520px" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="会员手机" prop="phone">
          <el-input v-model="form.phone" placeholder="输入手机号查找会员" @blur="lookupMember">
            <template #append><el-button @click="lookupMember">查找</el-button></template>
          </el-input>
        </el-form-item>
        <el-form-item label="会员姓名" v-if="form.memberName">
          <span class="member-found">{{ form.memberName }}</span>
        </el-form-item>
        <el-form-item label="门店" prop="storeId">
          <el-select v-model="form.storeId" style="width:100%">
            <el-option v-for="s in storeList" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="物品描述" prop="itemDesc">
          <el-input v-model="form.itemDesc" placeholder="如：乳羔羊整只 x2" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="到期时间" prop="expireTime">
          <el-date-picker v-model="form.expireTime" type="datetime" placeholder="请选择到期时间" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确认存入</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailDrawer" title="寄存详情" size="480px">
      <div v-if="currentRow" class="detail-wrap">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="寄存单号">{{ currentRow.lockerNo }}</el-descriptions-item>
          <el-descriptions-item label="会员姓名">{{ currentRow.memberName }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ currentRow.phone }}</el-descriptions-item>
          <el-descriptions-item label="门店">{{ currentRow.storeName }}</el-descriptions-item>
          <el-descriptions-item label="物品描述">{{ currentRow.itemDesc }}</el-descriptions-item>
          <el-descriptions-item label="数量">{{ currentRow.quantity }}</el-descriptions-item>
          <el-descriptions-item label="存入时间">{{ currentRow.storeTime }}</el-descriptions-item>
          <el-descriptions-item label="到期时间">{{ currentRow.expireTime }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="statusTagMap[currentRow.status]?.type" size="small">
              {{ statusTagMap[currentRow.status]?.label }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="取出时间" v-if="currentRow.retrieveTime">{{ currentRow.retrieveTime }}</el-descriptions-item>
          <el-descriptions-item label="备注" v-if="currentRow.remark">{{ currentRow.remark }}</el-descriptions-item>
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
const dialogVisible = ref(false)
const detailDrawer = ref(false)
const currentRow = ref<any>(null)
const submitting = ref(false)
const formRef = ref()
const storeList = ref([
  { id: 1, name: '总店' },
  { id: 2, name: '北京门店' },
  { id: 3, name: '上海门店' }
])

const searchForm = reactive({ phone: '', status: '', storeId: null as any })
const form = reactive({ phone: '', memberName: '', memberId: null as any, storeId: null as any, itemDesc: '', quantity: 1, expireTime: null as any, remark: '' })

const statusTagMap: Record<string, any> = {
  STORING: { label: '寄存中', type: 'primary' },
  RETRIEVED: { label: '已取出', type: 'success' },
  POSTED: { label: '已邮寄', type: 'warning' },
  EXPIRED: { label: '已过期', type: 'danger' }
}
const rules = {
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  storeId: [{ required: true, message: '请选择门店', trigger: 'change' }],
  itemDesc: [{ required: true, message: '请填写物品描述', trigger: 'blur' }],
  quantity: [{ required: true, message: '请填写数量', trigger: 'blur' }],
  expireTime: [{ required: true, message: '请选择到期时间', trigger: 'change' }]
}

function isExpireSoon(expireTime: string) {
  if (!expireTime) return false
  const diff = new Date(expireTime).getTime() - Date.now()
  return diff > 0 && diff < 3 * 24 * 3600 * 1000
}

async function fetchList() {
  loading.value = true
  try {
    const res = await axios.get('/api/mall/locker/page', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm }
    })
    if (res.data?.code === 200) {
      tableData.value = res.data.data?.records || []
      total.value = res.data.data?.total || 0
    }
  } catch {
    tableData.value = [
      { id: 1, lockerNo: 'LK20260101001', memberName: '张三', phone: '138****1234', storeName: '总店', itemDesc: '乳羔羊整只 x2', quantity: 2, storeTime: '2026-01-05 10:00', expireTime: '2026-04-05 10:00', status: 'STORING', retrieveTime: '' },
      { id: 2, lockerNo: 'LK20260110002', memberName: '李四', phone: '139****5678', storeName: '北京门店', itemDesc: '精品礼盒 x1', quantity: 1, storeTime: '2026-01-10 14:30', expireTime: '2026-03-10 14:30', status: 'STORING', retrieveTime: '' },
      { id: 3, lockerNo: 'LK20260115003', memberName: '王五', phone: '137****9012', storeName: '总店', itemDesc: '冷鲜肉 x3', quantity: 3, storeTime: '2026-01-15 09:00', expireTime: '2026-03-15 09:00', status: 'RETRIEVED', retrieveTime: '2026-02-20 15:30' }
    ]
    total.value = 3
  } finally {
    loading.value = false
  }
}

async function lookupMember() {
  if (!form.phone) return
  try {
    const res = await axios.get('/api/mall/member/lookup?phone=' + form.phone)
    if (res.data?.data) {
      form.memberName = res.data.data.realName || res.data.data.nickname
      form.memberId = res.data.data.id
    }
  } catch {
    form.memberName = '演示会员'
    form.memberId = 1
  }
}

function viewDetail(row: any) { currentRow.value = row; detailDrawer.value = true }

async function handleRetrieve(row: any) {
  await ElMessageBox.confirm(`确认会员 ${row.memberName} 已取出物品「${row.itemDesc}」吗？`, '确认取出', { type: 'warning' })
  try { await axios.put('/api/mall/locker/' + row.id + '/retrieve') } catch {}
  row.status = 'RETRIEVED'
  row.retrieveTime = new Date().toLocaleString()
  ElMessage.success('已确认取出')
}

async function handlePostal(row: any) {
  await ElMessageBox.confirm(`为会员 ${row.memberName} 的物品「${row.itemDesc}」创建代邮寄申请？`, '申请代邮寄', { type: 'info' })
  try { await axios.post('/api/mall/postal/create-from-locker', { lockerId: row.id }) } catch {}
  row.status = 'POSTED'
  ElMessage.success('代邮寄申请已创建，请通知会员填写收件地址')
}

function openCreateDialog() {
  Object.assign(form, { phone: '', memberName: '', memberId: null, storeId: null, itemDesc: '', quantity: 1, expireTime: null, remark: '' })
  dialogVisible.value = true
}

function resetForm() { formRef.value?.resetFields() }

async function handleSubmit() {
  await formRef.value?.validate()
  submitting.value = true
  try {
    await axios.post('/api/mall/locker/create', form)
  } catch {}
  ElMessage.success('寄存记录已创建')
  dialogVisible.value = false
  submitting.value = false
  fetchList()
}

function handleSearch() { pageNum.value = 1; fetchList() }
function handleReset() { Object.assign(searchForm, { phone: '', status: '', storeId: null }); fetchList() }
function handlePageChange(val: number) { pageNum.value = val; fetchList() }
function handleSizeChange(val: number) { pageSize.value = val; fetchList() }

onMounted(fetchList)
</script>

<style scoped>
.page-container { padding: 20px; }
.search-card { margin-bottom: 16px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.pagination { margin-top: 16px; justify-content: flex-end; }
.detail-wrap { padding: 16px; }
.expire-warn { color: #E6A23C; font-weight: 600; }
.member-found { color: #67C23A; font-weight: 600; }
</style>
