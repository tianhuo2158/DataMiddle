<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="门店名称">
          <el-input v-model="searchForm.storeName" placeholder="请输入门店名称" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="门店类型">
          <el-select v-model="searchForm.storeType" placeholder="全部" clearable style="width:120px">
            <el-option label="自营" value="SELF" />
            <el-option label="加盟" value="FRANCHISE" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:100px">
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>门店列表</span>
          <el-button type="primary" @click="handleAdd">新增门店</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="storeCode" label="门店编码" width="130" />
        <el-table-column prop="storeName" label="门店名称" min-width="140" />
        <el-table-column prop="storeType" label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.storeType === 'SELF' ? 'primary' : 'warning'" size="small">
              {{ row.storeType === 'SELF' ? '自营' : '加盟' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contactName" label="联系人" width="90" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column label="地址" min-width="160">
          <template #default="{ row }">
            {{ [row.province, row.city, row.district, row.address].filter(Boolean).join('') || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="appId" label="AppID" width="160" show-overflow-tooltip />
        <el-table-column prop="pointsRatio" label="积分倍率" width="90" align="center">
          <template #default="{ row }">{{ row.pointsRatio || '1.00' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="(val: number) => handleToggleStatus(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="70" align="center" />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑门店' : '新增门店'" width="700px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="门店编码" prop="storeCode">
              <el-input v-model="form.storeCode" placeholder="如: store_001" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="门店名称" prop="storeName">
              <el-input v-model="form.storeName" placeholder="请输入门店名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="门店类型" prop="storeType">
              <el-select v-model="form.storeType" style="width:100%">
                <el-option label="自营" value="SELF" />
                <el-option label="加盟" value="FRANCHISE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="form.sort" :min="0" style="width:100%" />
            </el-form-item>
          </el-col>

          <el-col :span="24"><el-divider content-position="left">小程序配置</el-divider></el-col>
          <el-col :span="12">
            <el-form-item label="AppID">
              <el-input v-model="form.appId" placeholder="wx开头的AppID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="AppSecret">
              <el-input v-model="form.appSecret" placeholder="AppSecret（加密存储）" show-password />
            </el-form-item>
          </el-col>

          <el-col :span="24"><el-divider content-position="left">微信支付（服务商）</el-divider></el-col>
          <el-col :span="12">
            <el-form-item label="子商户号">
              <el-input v-model="form.subMchId" placeholder="微信支付子商户号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="子商户名称">
              <el-input v-model="form.subMchName" placeholder="子商户名称" />
            </el-form-item>
          </el-col>

          <el-col :span="24"><el-divider content-position="left">联系 & 地址</el-divider></el-col>
          <el-col :span="12">
            <el-form-item label="联系人">
              <el-input v-model="form.contactName" placeholder="联系人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.contactPhone" placeholder="手机号/座机" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="省">
              <el-input v-model="form.province" placeholder="省份" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="市">
              <el-input v-model="form.city" placeholder="城市" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区">
              <el-input v-model="form.district" placeholder="区/县" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="详细地址">
              <el-input v-model="form.address" placeholder="街道/楼栋等" />
            </el-form-item>
          </el-col>

          <el-col :span="24"><el-divider content-position="left">运营配置</el-divider></el-col>
          <el-col :span="12">
            <el-form-item label="积分倍率">
              <el-input-number v-model="form.pointsRatio" :min="0" :precision="2" :step="0.1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主题色">
              <el-color-picker v-model="form.themeColor" />
              <el-input v-model="form.themeColor" placeholder="#FF6B35" style="width:120px;margin-left:8px" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Logo URL">
              <el-input v-model="form.logoUrl" placeholder="https://..." />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="运费规则JSON">
              <el-input v-model="form.freightRule" placeholder='{"free_threshold":99,"default_freight":10}' />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStorePage, createStore, updateStore, toggleStoreStatus, deleteStore } from '../../../api/mall/store'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<any[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const searchForm = reactive({ storeName: '', storeType: '', status: '' as number | string })
const pagination = reactive({ current: 1, size: 10, total: 0 })

const defaultForm = () => ({
  id: null as number | null,
  storeCode: '',
  storeName: '',
  storeType: 'SELF',
  appId: '',
  appSecret: '',
  subMchId: '',
  subMchName: '',
  contactName: '',
  contactPhone: '',
  province: '',
  city: '',
  district: '',
  address: '',
  logoUrl: '',
  themeColor: '#FF6B35',
  freightRule: '',
  pointsRatio: 1.00,
  status: 1,
  sort: 0,
  remark: ''
})
const form = reactive(defaultForm())

const rules = {
  storeCode: [{ required: true, message: '请输入门店编码', trigger: 'blur' }],
  storeName: [{ required: true, message: '请输入门店名称', trigger: 'blur' }],
  storeType: [{ required: true, message: '请选择门店类型', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.storeName) params.storeName = searchForm.storeName
    if (searchForm.storeType) params.storeType = searchForm.storeType
    if (searchForm.status !== '') params.status = searchForm.status
    const res = await getStorePage(params)
    if (res.data.code === 200) {
      const page = res.data.data
      tableData.value = page.records || page.list || []
      pagination.total = page.total || 0
    } else {
      ElMessage.error(res.data.message || '加载失败')
    }
  } catch {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => {
  Object.assign(searchForm, { storeName: '', storeType: '', status: '' })
  pagination.current = 1
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, defaultForm())
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  Object.assign(form, { ...defaultForm(), ...row })
  dialogVisible.value = true
}

const handleToggleStatus = async (row: any, val: number) => {
  try {
    const res = await toggleStoreStatus(row.id, val)
    if (res.data.code === 200) {
      row.status = val
      ElMessage.success(val === 1 ? '门店已启用' : '门店已停用')
    } else {
      ElMessage.error(res.data.message)
    }
  } catch {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row: any) => {
  await ElMessageBox.confirm(`确定删除门店"${row.storeName}"？删除后不可恢复。`, '提示', { type: 'warning' })
  try {
    const res = await deleteStore(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    } else {
      ElMessage.error(res.data.message)
    }
  } catch {
    ElMessage.error('删除失败')
  }
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    let res
    if (isEdit.value) {
      res = await updateStore(form.id!, form)
    } else {
      res = await createStore(form)
    }
    if (res.data.code === 200) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.data.message || '保存失败')
    }
  } catch {
    ElMessage.error('保存失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
