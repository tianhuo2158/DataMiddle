<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="用户ID">
          <el-input v-model="searchForm.userId" placeholder="请输入用户ID" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="等级代码">
          <el-input v-model="searchForm.levelCode" placeholder="如 GOLD / SILVER" clearable style="width:160px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadList">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="table-card">
      <div class="table-toolbar">
        <span class="toolbar-title">会员积分列表</span>
        <el-button type="primary" size="small" @click="openAdjustDialog(null)">手动调整积分</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:12px">
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="levelCode" label="会员等级" width="120">
          <template #default="{ row }">
            <el-tag :type="levelTagType(row.levelCode)" size="small">{{ row.levelCode || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalPoints" label="累计积分" width="120" align="right" />
        <el-table-column prop="availablePoints" label="可用积分" width="120" align="right">
          <template #default="{ row }">
            <span class="text-success">{{ row.availablePoints }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="frozenPoints" label="冻结积分" width="110" align="right">
          <template #default="{ row }">
            <span class="text-warning">{{ row.frozenPoints }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="usedPoints" label="已用积分" width="110" align="right" />
        <el-table-column prop="expiredPoints" label="已过期积分" width="120" align="right">
          <template #default="{ row }">
            <span class="text-danger">{{ row.expiredPoints }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" min-width="170" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openAdjustDialog(row)">调整积分</el-button>
            <el-button size="small" @click="viewDetail(row)">积分流水</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        style="margin-top:16px;justify-content:flex-end"
        @current-change="loadList"
        @size-change="loadList"
      />
    </el-card>

    <!-- 调整积分弹窗 -->
    <el-dialog v-model="adjustVisible" :title="adjustForm.userId ? '调整积分 - 用户' + adjustForm.userId : '手动调整积分'" width="460px">
      <el-form :model="adjustForm" :rules="adjustRules" ref="adjustFormRef" label-width="90px">
        <el-form-item label="用户ID" prop="userId">
          <el-input v-model.number="adjustForm.userId" placeholder="请输入用户ID" :disabled="!!adjustForm._locked" />
        </el-form-item>
        <el-form-item label="操作类型" prop="action">
          <el-radio-group v-model="adjustForm.action">
            <el-radio value="add">增加积分</el-radio>
            <el-radio value="deduct">扣减积分</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="积分数量" prop="points">
          <el-input-number v-model="adjustForm.points" :min="1" :max="999999" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="adjustForm.remark" type="textarea" :rows="3" placeholder="请输入操作原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adjustVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitAdjust">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const router = useRouter()

const searchForm = reactive({ userId: '', levelCode: '' })
const loading = ref(false)
const tableData = ref<any[]>([])
const pagination = reactive({ current: 1, size: 10, total: 0 })

const adjustVisible = ref(false)
const submitting = ref(false)
const adjustFormRef = ref()
const adjustForm = reactive({
  userId: null as number | null,
  action: 'add',
  points: 100,
  remark: '',
  _locked: false
})
const adjustRules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  points: [{ required: true, message: '请输入积分数量', trigger: 'blur' }],
  remark: [{ required: true, message: '请输入备注', trigger: 'blur' }]
}

function levelTagType(code: string) {
  if (!code) return 'info'
  const map: Record<string, string> = { DIAMOND: 'danger', GOLD: 'warning', SILVER: '', BRONZE: 'info' }
  return map[code.toUpperCase()] ?? 'info'
}

async function loadList() {
  loading.value = true
  try {
    const params: any = { current: pagination.current, size: pagination.size }
    if (searchForm.userId) params.userId = searchForm.userId
    if (searchForm.levelCode) params.levelCode = searchForm.levelCode
    const res = await axios.get('/api/mall/points-management/page', { params })
    if (res.data?.code === 200) {
      const page = res.data.data
      tableData.value = page.records || []
      pagination.total = page.total || 0
    }
  } finally {
    loading.value = false
  }
}

function resetSearch() {
  searchForm.userId = ''
  searchForm.levelCode = ''
  pagination.current = 1
  loadList()
}

function openAdjustDialog(row: any) {
  Object.assign(adjustForm, { userId: null, action: 'add', points: 100, remark: '', _locked: false })
  if (row) {
    adjustForm.userId = row.userId
    adjustForm._locked = true
  }
  adjustVisible.value = true
}

async function submitAdjust() {
  await adjustFormRef.value?.validate()
  submitting.value = true
  try {
    const api = adjustForm.action === 'add' ? '/api/mall/points-management/add' : '/api/mall/points-management/deduct'
    const res = await axios.post(api, null, {
      params: { userId: adjustForm.userId, points: adjustForm.points, remark: adjustForm.remark }
    })
    if (res.data?.code === 200) {
      ElMessage.success(adjustForm.action === 'add' ? '积分增加成功' : '积分扣减成功')
      adjustVisible.value = false
      loadList()
    } else {
      ElMessage.error(res.data?.message || '操作失败')
    }
  } catch {
    ElMessage.error('请求失败，请检查服务状态')
  } finally {
    submitting.value = false
  }
}

function viewDetail(row: any) {
  router.push(`/mall/points-log?userId=${row.userId}`)
}

onMounted(loadList)
</script>

<style scoped>
.page-container { padding: 20px; }
.search-card { margin-bottom: 16px; }
.table-card {}
.table-toolbar { display: flex; justify-content: space-between; align-items: center; }
.toolbar-title { font-size: 15px; font-weight: 600; color: #303133; }
.text-success { color: #67c23a; font-weight: 600; }
.text-warning { color: #e6a23c; }
.text-danger { color: #f56c6c; }
</style>
