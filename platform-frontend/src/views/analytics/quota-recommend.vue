<template>
  <div class="quota-recommend-page">

    <!-- 页头 -->
    <div class="page-header">
      <div class="page-title">
        <el-icon class="title-icon"><MagicStick /></el-icon>
        <span>D4 · 配额智能推荐</span>
        <el-tag type="info" size="small" style="margin-left:10px">数据中心建议 → 运营确认 → 系统执行</el-tag>
      </div>
      <div class="page-actions">
        <el-button :icon="Refresh" @click="loadList" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="8">
        <div class="stat-card stat-pending">
          <div class="stat-num">{{ stats.pending }}</div>
          <div class="stat-label">待处理</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card stat-approved">
          <div class="stat-num">{{ stats.approved }}</div>
          <div class="stat-label">已确认执行</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card stat-rejected">
          <div class="stat-num">{{ stats.rejected }}</div>
          <div class="stat-label">已拒绝</div>
        </div>
      </el-col>
    </el-row>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-select v-model="filterStatus" placeholder="全部状态" clearable style="width:140px" @change="loadList">
        <el-option label="待处理" value="PENDING" />
        <el-option label="已确认" value="APPROVED" />
        <el-option label="已拒绝" value="REJECTED" />
      </el-select>
      <el-input
        v-model="filterFestival"
        placeholder="节日代码，如 GURBAN_2026"
        clearable
        style="width:220px;margin-left:10px"
        @keyup.enter="loadList"
        @clear="loadList"
      />
      <el-button type="primary" @click="loadList" style="margin-left:8px">查询</el-button>
    </div>

    <!-- 推荐列表 -->
    <div v-loading="loading" class="card-list" v-if="list.length > 0">
      <div
        v-for="item in list"
        :key="item.id"
        class="recommend-card"
        :class="'card-' + item.status.toLowerCase()"
      >
        <!-- 卡片头 -->
        <div class="card-header">
          <div class="card-title">
            <el-tag :type="statusTagType(item.status)" size="small">{{ statusLabel(item.status) }}</el-tag>
            <span class="activity-name">{{ item.activityName || '-' }}</span>
            <span class="festival-tag">{{ item.festivalName || item.festivalCode }}</span>
          </div>
          <div class="card-confidence">
            <span class="conf-label">置信度</span>
            <el-progress
              :percentage="Math.round((item.confidence || 0) * 100)"
              :color="confColor(item.confidence)"
              :stroke-width="8"
              style="width:100px;display:inline-block"
            />
            <span class="conf-value">{{ Math.round((item.confidence || 0) * 100) }}%</span>
          </div>
        </div>

        <!-- 配额变化主体 -->
        <div class="card-body">
          <div class="warehouse-info">
            <el-icon><House /></el-icon>
            {{ item.warehouseName || ('仓库ID: ' + item.warehouseId) }}
          </div>
          <div class="quota-change">
            <div class="quota-item">
              <div class="quota-num">{{ item.currentQuota ?? '-' }}</div>
              <div class="quota-desc">当前配额</div>
            </div>
            <div class="quota-arrow">
              <el-icon :size="28" :color="item.delta > 0 ? '#67c23a' : item.delta < 0 ? '#f56c6c' : '#909399'">
                <component :is="item.delta > 0 ? 'Top' : item.delta < 0 ? 'Bottom' : 'Right'" />
              </el-icon>
              <div class="delta-text" :class="item.delta > 0 ? 'delta-up' : item.delta < 0 ? 'delta-down' : ''">
                {{ item.delta > 0 ? '+' : '' }}{{ item.delta ?? 0 }}
              </div>
            </div>
            <div class="quota-item quota-recommend-item">
              <div class="quota-num quota-num-highlight">{{ item.recommendedQuota ?? '-' }}</div>
              <div class="quota-desc">推荐配额</div>
            </div>
          </div>
          <div class="reason-text">
            <el-icon><InfoFilled /></el-icon>
            {{ item.reason || '暂无推荐理由' }}
          </div>
        </div>

        <!-- 操作人信息（已处理时显示） -->
        <div class="card-operator" v-if="item.status !== 'PENDING'">
          <el-icon><User /></el-icon>
          操作人：{{ item.operatorName || '-' }}
          <span v-if="item.operatorRemark" style="margin-left:12px;color:#909399">备注：{{ item.operatorRemark }}</span>
        </div>

        <!-- 操作按钮（待处理时显示） -->
        <div class="card-footer" v-if="item.status === 'PENDING'">
          <el-button
            type="success"
            size="small"
            :icon="Check"
            :loading="item._approving"
            @click="handleApprove(item)"
          >确认执行</el-button>
          <el-button
            type="danger"
            size="small"
            :icon="Close"
            :loading="item._rejecting"
            @click="handleReject(item)"
          >拒绝</el-button>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-else-if="!loading" description="暂无推荐数据" style="margin-top:60px" />

    <!-- 确认/拒绝 Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="420px">
      <el-form :model="dialogForm" label-width="80px">
        <el-form-item label="操作人">
          <el-input v-model="dialogForm.operatorName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="dialogForm.remark" type="textarea" :rows="3" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button :type="dialogAction === 'approve' ? 'success' : 'danger'" @click="submitDialog" :loading="submitting">
          {{ dialogAction === 'approve' ? '确认执行' : '确认拒绝' }}
        </el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Refresh, Check, Close, House, InfoFilled, User,
  MagicStick, Top, Bottom, Right
} from '@element-plus/icons-vue'
import axios from 'axios'

// ---------- 数据 ----------
const loading = ref(false)
const list = ref<any[]>([])
const filterStatus = ref('')
const filterFestival = ref('')

const dialogVisible = ref(false)
const dialogAction = ref<'approve' | 'reject'>('approve')
const dialogTitle = ref('')
const dialogForm = ref({ operatorName: '', remark: '' })
const currentItem = ref<any>(null)
const submitting = ref(false)

// ---------- 统计 ----------
const stats = computed(() => ({
  pending:  list.value.filter(i => i.status === 'PENDING').length,
  approved: list.value.filter(i => i.status === 'APPROVED').length,
  rejected: list.value.filter(i => i.status === 'REJECTED').length,
}))

// ---------- 加载列表 ----------
async function loadList() {
  loading.value = true
  try {
    const params: any = {}
    if (filterStatus.value)  params.status = filterStatus.value
    if (filterFestival.value) params.festivalCode = filterFestival.value
    const res = await axios.get('/api/analytics/quota/recommend', { params })
    list.value = (res.data?.data || []).map((item: any) => ({
      ...item,
      _approving: false,
      _rejecting: false,
    }))
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// ---------- 打开确认/拒绝弹窗 ----------
function handleApprove(item: any) {
  currentItem.value = item
  dialogAction.value = 'approve'
  dialogTitle.value = '确认执行配额推荐'
  dialogForm.value = { operatorName: '', remark: '' }
  dialogVisible.value = true
}
function handleReject(item: any) {
  currentItem.value = item
  dialogAction.value = 'reject'
  dialogTitle.value = '拒绝配额推荐'
  dialogForm.value = { operatorName: '', remark: '' }
  dialogVisible.value = true
}

// ---------- 提交 ----------
async function submitDialog() {
  if (!dialogForm.value.operatorName.trim()) {
    ElMessage.warning('请填写操作人姓名')
    return
  }
  submitting.value = true
  const id = currentItem.value.id
  const url = `/api/analytics/quota/recommend/${id}/${dialogAction.value}`
  try {
    await axios.put(url, {
      operatorName: dialogForm.value.operatorName,
      remark: dialogForm.value.remark,
    })
    ElMessage.success(dialogAction.value === 'approve' ? '已确认执行，配额将更新' : '已拒绝该推荐')
    dialogVisible.value = false
    loadList()
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

// ---------- 辅助函数 ----------
function statusLabel(status: string) {
  return { PENDING: '待处理', APPROVED: '已确认', REJECTED: '已拒绝' }[status] || status
}
function statusTagType(status: string) {
  return { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }[status] || 'info'
}
function confColor(conf: number) {
  if (conf >= 0.8) return '#67c23a'
  if (conf >= 0.6) return '#e6a23c'
  return '#f56c6c'
}

onMounted(loadList)
</script>

<style scoped>
.quota-recommend-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100%;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}
.page-title {
  display: flex;
  align-items: center;
  font-size: 20px;
  font-weight: 600;
  color: #1a2340;
  gap: 8px;
}
.title-icon { color: #409eff; font-size: 22px; }

/* 统计卡片 */
.stat-row { margin-bottom: 20px; }
.stat-card {
  border-radius: 10px;
  padding: 18px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.stat-pending  { background: linear-gradient(135deg, #fff8e8, #fffbe6); border-left: 4px solid #e6a23c; }
.stat-approved { background: linear-gradient(135deg, #f0fff4, #e8fef2); border-left: 4px solid #67c23a; }
.stat-rejected { background: linear-gradient(135deg, #fff5f5, #fff0f0); border-left: 4px solid #f56c6c; }
.stat-num  { font-size: 32px; font-weight: 700; color: #1a2340; }
.stat-label { font-size: 13px; color: #606266; margin-top: 4px; }

/* 筛选栏 */
.filter-bar {
  background: #fff;
  border-radius: 8px;
  padding: 14px 20px;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

/* 推荐卡片列表 */
.card-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(420px, 1fr));
  gap: 16px;
}
.recommend-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.07);
  border-top: 4px solid #dcdfe6;
  transition: box-shadow 0.2s;
}
.recommend-card:hover { box-shadow: 0 4px 18px rgba(0,0,0,0.12); }
.card-pending  { border-top-color: #e6a23c; }
.card-approved { border-top-color: #67c23a; }
.card-rejected { border-top-color: #f56c6c; opacity: 0.85; }

/* 卡片头 */
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.card-title { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.activity-name { font-size: 15px; font-weight: 600; color: #1a2340; }
.festival-tag {
  font-size: 12px;
  color: #909399;
  background: #f4f4f5;
  border-radius: 4px;
  padding: 2px 6px;
}
.card-confidence { display: flex; align-items: center; gap: 6px; }
.conf-label { font-size: 12px; color: #909399; white-space: nowrap; }
.conf-value { font-size: 13px; font-weight: 600; color: #303133; }

/* 配额变化 */
.card-body { margin-bottom: 14px; }
.warehouse-info {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  color: #606266;
  margin-bottom: 14px;
}
.quota-change {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24px;
  margin-bottom: 14px;
  background: #f8f9fb;
  border-radius: 8px;
  padding: 16px;
}
.quota-item { text-align: center; }
.quota-num {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
}
.quota-num-highlight { color: #409eff; }
.quota-desc { font-size: 12px; color: #909399; margin-top: 4px; }
.quota-arrow { display: flex; flex-direction: column; align-items: center; gap: 2px; }
.delta-text { font-size: 13px; font-weight: 600; color: #606266; }
.delta-up   { color: #67c23a; }
.delta-down { color: #f56c6c; }

/* 推荐理由 */
.reason-text {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 13px;
  color: #606266;
  background: #f0f7ff;
  border-radius: 6px;
  padding: 8px 12px;
  line-height: 1.6;
}

/* 操作人 */
.card-operator {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  color: #909399;
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;
  margin-top: 12px;
}

/* 操作按钮 */
.card-footer {
  display: flex;
  gap: 10px;
  border-top: 1px solid #f0f0f0;
  padding-top: 14px;
  margin-top: 14px;
}
</style>
