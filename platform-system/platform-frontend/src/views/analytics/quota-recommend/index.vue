<template>
  <div class="quota-recommend">
    <div class="page-header">
      <h2>配额智能推荐 (D4)</h2>
      <div class="header-actions">
        <el-tag type="info">数据中心建议 → 运营确认 → 系统执行</el-tag>
        <el-button type="primary" :loading="loading" @click="loadAll">刷新推荐</el-button>
      </div>
    </div>

    <!-- 推荐摘要 -->
    <el-row :gutter="16" style="margin-bottom:20px">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-num" style="color:#f56c6c">{{ pendingCount }}</div>
          <div class="stat-label">待确认推荐</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-num" style="color:#67c23a">{{ approvedCount }}</div>
          <div class="stat-label">已确认执行</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-num" style="color:#409eff">{{ totalRecommendQty.toLocaleString() }}</div>
          <div class="stat-label">推荐总配额(件)</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-num" style="color:#e6a23c">{{ avgConfidence }}%</div>
          <div class="stat-label">平均置信度</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 推荐列表 -->
    <el-card>
      <template #header>
        <div class="card-head">
          <span>智能配额推荐列表</span>
          <div>
            <el-select v-model="filterStatus" size="small" style="width:120px;margin-right:8px" @change="loadAll">
              <el-option label="全部" value="" />
              <el-option label="待确认" value="PENDING" />
              <el-option label="已确认" value="APPROVED" />
              <el-option label="已拒绝" value="REJECTED" />
            </el-select>
            <el-select v-model="filterFestival" size="small" style="width:150px" placeholder="全部节日" clearable @change="loadAll">
              <el-option label="古尔邦节" value="GURBAN_2026" />
              <el-option label="那达慕" value="NADAM_2026" />
              <el-option label="火把节" value="TORCH_2026" />
            </el-select>
          </div>
        </div>
      </template>
      <el-table :data="allList" border stripe v-loading="loading">
        <el-table-column prop="festivalName" label="目标节日" width="120" />
        <el-table-column prop="activityName" label="预售活动" min-width="160" />
        <el-table-column prop="warehouseName" label="目标仓库" width="140" />
        <el-table-column prop="currentQuota" label="当前配额" width="100" />
        <el-table-column prop="recommendedQuota" label="推荐配额" width="100">
          <template #default="{ row }">
            <strong style="color:#409eff">{{ row.recommendedQuota }}</strong>
          </template>
        </el-table-column>
        <el-table-column label="增量" width="90">
          <template #default="{ row }">
            <el-tag :type="row.delta > 0 ? 'success' : 'warning'">
              {{ row.delta > 0 ? '+' : '' }}{{ row.delta }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="推荐理由" min-width="200" show-overflow-tooltip />
        <el-table-column prop="confidence" label="置信度" width="90">
          <template #default="{ row }">
            <el-progress :percentage="Math.round((row.confidence || 0.8) * 100)" :stroke-width="6" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'APPROVED' ? 'success' : row.status === 'REJECTED' ? 'danger' : 'warning'">
              {{ row.status === 'APPROVED' ? '已确认' : row.status === 'REJECTED' ? '已拒绝' : '待确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button size="small" type="success" @click="approve(row)">确认执行</el-button>
              <el-button size="small" type="danger" @click="reject(row)">拒绝</el-button>
            </template>
            <span v-else style="color:#999;font-size:12px">{{ row.operatorName || '-' }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 确认弹框 -->
    <el-dialog v-model="confirmDialog" title="确认执行配额推荐" width="500px">
      <div v-if="selectedRow">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="预售活动">{{ selectedRow.activityName }}</el-descriptions-item>
          <el-descriptions-item label="目标仓库">{{ selectedRow.warehouseName }}</el-descriptions-item>
          <el-descriptions-item label="当前配额">{{ selectedRow.currentQuota }}</el-descriptions-item>
          <el-descriptions-item label="推荐配额">{{ selectedRow.recommendedQuota }}</el-descriptions-item>
          <el-descriptions-item label="增量" :span="2">
            <el-tag :type="selectedRow.delta > 0 ? 'success' : 'warning'">
              {{ selectedRow.delta > 0 ? '+' : '' }}{{ selectedRow.delta }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="推荐理由" :span="2">{{ selectedRow.reason }}</el-descriptions-item>
        </el-descriptions>
        <el-form style="margin-top:16px">
          <el-form-item label="备注">
            <el-input v-model="approveRemark" placeholder="可填写确认备注（可选）" type="textarea" :rows="2" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="confirmDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="doApprove">确认执行</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const BASE = '/api/analytics/quota/recommend'

const loading = ref(false)
const submitting = ref(false)
const filterStatus = ref('')
const filterFestival = ref('')
const confirmDialog = ref(false)
const selectedRow = ref<any>(null)
const approveRemark = ref('')

const allList = ref<any[]>([])

const pendingCount = computed(() => allList.value.filter(r => r.status === 'PENDING').length)
const approvedCount = computed(() => allList.value.filter(r => r.status === 'APPROVED').length)
const totalRecommendQty = computed(() => allList.value.reduce((s, r) => s + (r.recommendedQuota || 0), 0))
const avgConfidence = computed(() => {
  if (!allList.value.length) return 0
  const avg = allList.value.reduce((s, r) => s + (Number(r.confidence) || 0.8), 0) / allList.value.length
  return Math.round(avg * 100)
})

async function loadAll() {
  loading.value = true
  try {
    const params: Record<string, string> = {}
    if (filterStatus.value) params.status = filterStatus.value
    if (filterFestival.value) params.festivalCode = filterFestival.value
    const res = await axios.get(BASE, { params })
    if (res.data?.code === 200) {
      allList.value = res.data.data || []
    } else {
      ElMessage.error(res.data?.message || '加载失败')
    }
  } catch (e: any) {
    ElMessage.error('接口请求失败: ' + (e.message || e))
  } finally {
    loading.value = false
  }
}

function approve(row: any) {
  selectedRow.value = row
  approveRemark.value = ''
  confirmDialog.value = true
}

async function doApprove() {
  if (!selectedRow.value) return
  submitting.value = true
  try {
    const res = await axios.put(`${BASE}/${selectedRow.value.id}/approve`, {
      operatorName: '运营: 当前用户',
      remark: approveRemark.value,
    })
    if (res.data?.code === 200) {
      ElMessage.success(`配额已确认执行：${selectedRow.value.activityName} 配额 → ${selectedRow.value.recommendedQuota}`)
      confirmDialog.value = false
      await loadAll()
    } else {
      ElMessage.error(res.data?.message || '操作失败')
    }
  } catch (e: any) {
    ElMessage.error('操作失败: ' + (e.message || e))
  } finally {
    submitting.value = false
  }
}

async function reject(row: any) {
  try {
    await ElMessageBox.confirm(`确认拒绝此配额推荐？\n活动：${row.activityName}`, '拒绝推荐', {
      confirmButtonText: '确认拒绝', cancelButtonText: '取消', type: 'warning'
    })
    const res = await axios.put(`${BASE}/${row.id}/reject`, {
      operatorName: '运营: 当前用户',
      remark: '',
    })
    if (res.data?.code === 200) {
      ElMessage.warning('已拒绝该配额推荐')
      await loadAll()
    } else {
      ElMessage.error(res.data?.message || '操作失败')
    }
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error('操作失败: ' + (e.message || e))
  }
}

onMounted(() => loadAll())
</script>

<style scoped>
.quota-recommend { padding: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h2 { margin: 0; font-size: 20px; color: #303133; }
.header-actions { display: flex; gap: 12px; align-items: center; }
.stat-card .el-card__body { text-align: center; padding: 20px; }
.stat-num { font-size: 28px; font-weight: 700; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.card-head { display: flex; justify-content: space-between; align-items: center; }
</style>
