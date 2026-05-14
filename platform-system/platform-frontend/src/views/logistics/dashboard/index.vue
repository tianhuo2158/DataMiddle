<template>
  <div class="logistics-dashboard">
    <el-card class="stats-card">
      <div class="stats-row">
        <div class="stat-item">
          <div class="stat-icon" style="background: #e6f7ff;">
            <el-icon :size="24" color="#1890ff"><Van /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalDeliveries }}</div>
            <div class="stat-label">Total Deliveries</div>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon" style="background: #fff7e6;">
            <el-icon :size="24" color="#fa8c16"><Clock /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.inTransit }}</div>
            <div class="stat-label">In Transit</div>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon" style="background: #f6ffed;">
            <el-icon :size="24" color="#52c41a"><CircleCheck /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.delivered }}</div>
            <div class="stat-label">Delivered</div>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon" style="background: #fff2e8;">
            <el-icon :size="24" color="#ff4d4f"><WarningFilled /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.problem }}</div>
            <div class="stat-label">Problem</div>
          </div>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card header="Quick Track">
          <el-form :model="trackForm" label-width="120px">
            <el-form-item label="Tracking No">
              <el-input v-model="trackForm.trackingNo" placeholder="Enter tracking number" />
            </el-form-item>
            <el-form-item label="Company">
              <el-select v-model="trackForm.companyCode" placeholder="Select company" style="width: 100%;">
                <el-option v-for="company in companies" :key="company.companyCode" 
                  :label="company.companyName" :value="company.companyCode" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleQuickTrack" :loading="trackLoading">
                <el-icon><Search /></el-icon> Track Now
              </el-button>
              <el-button @click="handleTestTrack">
                <el-icon><DataAnalysis /></el-icon> Test (Mock Data)
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card header="Logistics Companies">
          <div class="company-list">
            <div v-for="company in companies" :key="company.id" class="company-item">
              <el-tag :type="company.isEnabled ? 'success' : 'info'">
                {{ company.companyName }}
              </el-tag>
              <span class="company-code">{{ company.companyCode }}</span>
            </div>
          </div>
          <el-button text type="primary" @click="$router.push('/logistics/company')" style="margin-top: 10px;">
            View All Companies →
          </el-button>
        </el-card>
      </el-col>
    </el-row>

    <el-card header="Recent Deliveries" style="margin-top: 20px;">
      <el-table :data="deliveries" style="width: 100%;">
        <el-table-column prop="deliveryNo" label="Delivery No" width="180" />
        <el-table-column prop="orderNo" label="Order No" width="160" />
        <el-table-column prop="logisticsCompany" label="Company" width="120" />
        <el-table-column prop="logisticsNo" label="Tracking No" width="180" />
        <el-table-column label="Status" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryTime" label="Delivery Time" width="180" />
        <el-table-column label="Actions" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewTrack(row)">
              <el-icon><Location /></el-icon> Track
            </el-button>
            <el-button link type="success" @click="handleViewDetail(row)">
              <el-icon><View /></el-icon> Detail
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Track Dialog -->
    <el-dialog v-model="trackDialogVisible" title="Logistics Tracking" width="800px">
      <div v-if="currentTrack" class="track-content">
        <div class="track-header">
          <div class="track-info">
            <div class="info-row">
              <span class="label">Tracking No:</span>
              <span class="value">{{ currentTrack.trackingNo }}</span>
            </div>
            <div class="info-row">
              <span class="label">Company:</span>
              <span class="value">{{ currentTrack.companyName }}</span>
            </div>
            <div class="info-row">
              <span class="label">Status:</span>
              <el-tag :type="getTrackStatusType(currentTrack.logisticsState)">
                {{ currentTrack.logisticsStateDesc }}
              </el-tag>
            </div>
          </div>
        </div>

        <el-divider />

        <el-timeline v-if="currentTrack.details && currentTrack.details.length > 0">
          <el-timeline-item
            v-for="(detail, index) in currentTrack.details"
            :key="index"
            :timestamp="detail.traceTime"
            :type="index === 0 ? 'primary' : 'default'"
          >
            <div class="timeline-content">
              <div class="trace-desc">{{ detail.traceDesc }}</div>
              <div class="trace-location" v-if="detail.traceLocation">
                <el-icon><Location /></el-icon> {{ detail.traceLocation }}
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>

        <el-empty v-else description="No tracking information available" />
      </div>

      <template #footer>
        <el-button @click="trackDialogVisible = false">Close</el-button>
        <el-button type="primary" @click="handleRefreshTrack" :loading="refreshLoading">
          <el-icon><Refresh /></el-icon> Refresh
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Van, Clock, CircleCheck, WarningFilled, Search, DataAnalysis,
  Location, View, Refresh
} from '@element-plus/icons-vue'
import {
  getEnabledCompanies,
  getAllDeliveries,
  queryTrack,
  getTrackByDelivery,
  refreshTrack,
  testTrack
} from '@/api/logistics'
import type { LogisticsCompany, SalesDelivery, LogisticsTrack } from '@/types'

// Stats
const stats = ref({
  totalDeliveries: 0,
  inTransit: 0,
  delivered: 0,
  problem: 0
})

// Quick Track Form
const trackForm = ref({
  trackingNo: '',
  companyCode: ''
})
const trackLoading = ref(false)

// Companies
const companies = ref<LogisticsCompany[]>([])

// Deliveries
const deliveries = ref<SalesDelivery[]>([])

// Track Dialog
const trackDialogVisible = ref(false)
const currentTrack = ref<LogisticsTrack | null>(null)
const refreshLoading = ref(false)

// Load Data
const loadCompanies = async () => {
  try {
    const res = await getEnabledCompanies()
    if (res.code === 200 && res.data) {
      companies.value = res.data
    }
  } catch (error) {
    console.error('Failed to load companies:', error)
  }
}

const loadDeliveries = async () => {
  try {
    const res = await getAllDeliveries()
    if (res.code === 200 && res.data) {
      deliveries.value = res.data.slice(0, 10) // Recent 10
      
      // Calculate stats
      stats.value.totalDeliveries = res.data.length
      stats.value.inTransit = res.data.filter((d: SalesDelivery) => d.status === 3).length
      stats.value.delivered = res.data.filter((d: SalesDelivery) => d.status === 4).length
      stats.value.problem = res.data.filter((d: SalesDelivery) => d.status === 9).length
    }
  } catch (error) {
    console.error('Failed to load deliveries:', error)
  }
}

// Quick Track
const handleQuickTrack = async () => {
  if (!trackForm.value.trackingNo || !trackForm.value.companyCode) {
    ElMessage.warning('Please enter tracking number and select company')
    return
  }

  trackLoading.value = true
  try {
    const res = await queryTrack({
      trackingNo: trackForm.value.trackingNo,
      companyCode: trackForm.value.companyCode
    })
    if (res.code === 200 && res.data) {
      currentTrack.value = res.data
      trackDialogVisible.value = true
    } else {
      ElMessage.error(res.message || 'Failed to query tracking')
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to query tracking')
  } finally {
    trackLoading.value = false
  }
}

// Test Track (Mock Data)
const handleTestTrack = async () => {
  if (!trackForm.value.trackingNo) {
    trackForm.value.trackingNo = 'SF1234567890'
  }
  
  trackLoading.value = true
  try {
    const res = await testTrack(trackForm.value.trackingNo)
    if (res.code === 200 && res.data) {
      currentTrack.value = res.data
      trackDialogVisible.value = true
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to test tracking')
  } finally {
    trackLoading.value = false
  }
}

// View Track
const handleViewTrack = async (row: SalesDelivery) => {
  if (!row.id) return
  
  try {
    const res = await getTrackByDelivery(row.id)
    if (res.code === 200 && res.data) {
      currentTrack.value = res.data
      trackDialogVisible.value = true
    } else {
      ElMessage.warning('No tracking information found')
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to load tracking')
  }
}

// Refresh Track
const handleRefreshTrack = async () => {
  if (!currentTrack.value?.trackingNo) return
  
  refreshLoading.value = true
  try {
    const res = await refreshTrack(currentTrack.value.trackingNo)
    if (res.code === 200) {
      ElMessage.success('Tracking refreshed successfully')
      // Reload track data
      const trackRes = await getTrackByDelivery(currentTrack.value.deliveryId!)
      if (trackRes.code === 200 && trackRes.data) {
        currentTrack.value = trackRes.data
      }
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to refresh tracking')
  } finally {
    refreshLoading.value = false
  }
}

// View Detail
const handleViewDetail = (row: SalesDelivery) => {
  ElMessage.info(`View detail for delivery: ${row.deliveryNo}`)
}

// Status Helpers
const getStatusType = (status: number) => {
  const types: Record<number, any> = {
    1: 'info',
    2: 'warning',
    3: 'primary',
    4: 'success',
    9: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status: number) => {
  const texts: Record<number, string> = {
    1: 'Pending',
    2: 'Shipped',
    3: 'In Transit',
    4: 'Delivered',
    9: 'Cancelled'
  }
  return texts[status] || 'Unknown'
}

const getTrackStatusType = (state: string) => {
  const types: Record<string, any> = {
    NO_TRACK: 'info',
    RECEIVED: 'warning',
    IN_TRANSIT: 'primary',
    DELIVERING: 'primary',
    DELIVERED: 'success',
    PROBLEM: 'danger'
  }
  return types[state] || 'info'
}

onMounted(() => {
  loadCompanies()
  loadDeliveries()
})
</script>

<style scoped>
.logistics-dashboard {
  padding: 20px;
}

.stats-card {
  margin-bottom: 20px;
}

.stats-row {
  display: flex;
  gap: 20px;
}

.stat-item {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #262626;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #8c8c8c;
  margin-top: 4px;
}

.company-list {
  max-height: 200px;
  overflow-y: auto;
}

.company-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.company-item:last-child {
  border-bottom: none;
}

.company-code {
  font-size: 12px;
  color: #8c8c8c;
}

.track-content {
  padding: 10px 0;
}

.track-header {
  background: #fafafa;
  padding: 16px;
  border-radius: 8px;
}

.track-info .info-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.track-info .info-row:last-child {
  margin-bottom: 0;
}

.track-info .label {
  font-weight: 600;
  color: #595959;
  min-width: 100px;
}

.track-info .value {
  color: #262626;
}

.timeline-content {
  padding: 4px 0;
}

.trace-desc {
  font-size: 14px;
  color: #262626;
  margin-bottom: 4px;
}

.trace-location {
  font-size: 12px;
  color: #8c8c8c;
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
