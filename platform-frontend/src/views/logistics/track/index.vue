<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="快递单号">
          <el-input v-model="searchForm.trackingNo" placeholder="请输入快递单号" clearable style="width:200px" />
        </el-form-item>
        <el-form-item label="物流公司">
          <el-input v-model="searchForm.companyCode" placeholder="公司编码" clearable style="width:150px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQueryTrack" :loading="queryLoading">实时查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 查询结果 -->
    <el-card v-if="trackResult" class="track-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>物流轨迹 — {{ trackResult.trackingNo }}</span>
          <el-button type="primary" size="small" @click="handleRefresh" :loading="refreshLoading">
            刷新轨迹
          </el-button>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="8">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="快递单号">{{ trackResult.trackingNo }}</el-descriptions-item>
            <el-descriptions-item label="物流公司">{{ trackResult.companyName || trackResult.companyCode }}</el-descriptions-item>
            <el-descriptions-item label="物流状态">
              <el-tag :type="getStateType(trackResult.logisticsState)">
                {{ getStateLabel(trackResult.logisticsState) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="最新状态">{{ trackResult.lastTraceDesc || '-' }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ formatTime(trackResult.lastTraceTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-col>
        <el-col :span="16">
          <div class="timeline-title">物流轨迹</div>
          <el-timeline v-if="trackResult.traceList && trackResult.traceList.length">
            <el-timeline-item
              v-for="(item, idx) in trackResult.traceList"
              :key="idx"
              :timestamp="item.acceptTime || item.time"
              :color="idx === 0 ? '#409eff' : '#909399'"
              placement="top"
            >
              <p style="margin:0">{{ item.acceptStation || item.desc }}</p>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无轨迹信息" />
        </el-col>
      </el-row>
    </el-card>

    <!-- 空状态提示 -->
    <el-card v-if="!trackResult" class="empty-card">
      <el-empty description="请输入快递单号查询物流轨迹" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const queryLoading = ref(false)
const refreshLoading = ref(false)
const trackResult = ref<any>(null)

const searchForm = reactive({ trackingNo: '', companyCode: '' })

const getStateType = (state: string) => {
  const map: any = { NO_TRACK: 'info', RECEIVED: 'primary', IN_TRANSIT: 'warning', DELIVERING: 'warning', DELIVERED: 'success', PROBLEM: 'danger' }
  return map[state] || 'info'
}
const getStateLabel = (state: string) => {
  const map: any = { NO_TRACK: '无轨迹', RECEIVED: '已揽收', IN_TRANSIT: '运输中', DELIVERING: '派送中', DELIVERED: '已签收', PROBLEM: '问题件' }
  return map[state] || state
}
const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const handleQueryTrack = async () => {
  if (!searchForm.trackingNo) { ElMessage.warning('请输入快递单号'); return }
  queryLoading.value = true
  try {
    // 先尝试实时查询，失败则从缓存查
    const res = await axios.post('/api/logistics/track/query', {
      trackingNo: searchForm.trackingNo,
      companyCode: searchForm.companyCode || undefined
    })
    if (res.data.code === 200) {
      trackResult.value = res.data.data
    } else {
      // 尝试从缓存查
      const cacheRes = await axios.get(`/api/logistics/track/${searchForm.trackingNo}`)
      if (cacheRes.data.code === 200) {
        trackResult.value = cacheRes.data.data
      } else {
        ElMessage.error(res.data.message || '查询失败')
      }
    }
  } catch (e: any) {
    // 回退到缓存查询
    try {
      const cacheRes = await axios.get(`/api/logistics/track/${searchForm.trackingNo}`)
      if (cacheRes.data.code === 200 && cacheRes.data.data) {
        trackResult.value = cacheRes.data.data
      } else {
        ElMessage.error('查询失败，请检查快递单号')
      }
    } catch {
      ElMessage.error('查询失败')
    }
  } finally {
    queryLoading.value = false
  }
}

const handleRefresh = async () => {
  if (!searchForm.trackingNo) return
  refreshLoading.value = true
  try {
    const res = await axios.post(`/api/logistics/track/refresh/${searchForm.trackingNo}`)
    if (res.data.code === 200) {
      ElMessage.success('刷新成功')
      await handleQueryTrack()
    } else {
      ElMessage.error(res.data.message || '刷新失败')
    }
  } catch {
    ElMessage.error('刷新失败')
  } finally {
    refreshLoading.value = false
  }
}

const handleReset = () => {
  searchForm.trackingNo = ''
  searchForm.companyCode = ''
  trackResult.value = null
}
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card, .track-card, .empty-card { margin-bottom: 16px; }
.timeline-title { font-weight: 600; margin-bottom: 16px; color: #303133; }
</style>
