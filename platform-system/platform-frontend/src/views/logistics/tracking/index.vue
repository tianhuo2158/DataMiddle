<template>
  <div class="logistics-tracking">
    <el-card>
      <el-tabs v-model="activeTab">
        <!-- Quick Track -->
        <el-tab-pane label="Quick Track" name="quick">
          <el-form :model="trackForm" label-width="140px" style="max-width: 600px;">
            <el-form-item label="Tracking Number" required>
              <el-input v-model="trackForm.trackingNo" placeholder="Enter tracking number" clearable />
            </el-form-item>
            <el-form-item label="Logistics Company" required>
              <el-select v-model="trackForm.companyCode" placeholder="Select company" style="width: 100%;">
                <el-option v-for="company in companies" :key="company.companyCode"
                  :label="company.companyName" :value="company.companyCode" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleTrack" :loading="trackLoading">
                <el-icon><Search /></el-icon> Track Now
              </el-button>
              <el-button @click="handleTestTrack">
                <el-icon><DataAnalysis /></el-icon> Test (Mock Data)
              </el-button>
              <el-button @click="handleSubscribe">
                <el-icon><Bell /></el-icon> Subscribe
              </el-button>
            </el-form-item>
          </el-form>

          <!-- Track Result -->
          <el-card v-if="trackResult" style="margin-top: 20px;" shadow="hover">
            <template #header>
              <div style="display: flex; align-items: center; justify-content: space-between;">
                <span>Tracking Result</span>
                <el-button type="primary" size="small" @click="handleRefresh" :loading="refreshLoading">
                  <el-icon><Refresh /></el-icon> Refresh
                </el-button>
              </div>
            </template>

            <div class="track-info">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="Tracking No">{{ trackResult.trackingNo }}</el-descriptions-item>
                <el-descriptions-item label="Company">{{ trackResult.companyName }}</el-descriptions-item>
                <el-descriptions-item label="Status" :span="2">
                  <el-tag :type="getStatusType(trackResult.logisticsState)" size="large">
                    {{ trackResult.logisticsStateDesc }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="Last Update" :span="2">
                  {{ trackResult.lastTraceTime }}
                </el-descriptions-item>
                <el-descriptions-item label="Last Trace" :span="2">
                  {{ trackResult.lastTraceDesc }}
                </el-descriptions-item>
              </el-descriptions>
            </div>

            <el-divider />

            <div class="track-timeline">
              <h4>Tracking History</h4>
              <el-timeline v-if="trackResult.details && trackResult.details.length > 0">
                <el-timeline-item
                  v-for="(detail, index) in trackResult.details"
                  :key="index"
                  :timestamp="detail.traceTime"
                  :type="index === 0 ? 'primary' : 'default'"
                  :hollow="index !== 0"
                >
                  <div class="timeline-item">
                    <div class="trace-desc">{{ detail.traceDesc }}</div>
                    <div class="trace-meta">
                      <span v-if="detail.traceLocation" class="trace-location">
                        <el-icon><Location /></el-icon> {{ detail.traceLocation }}
                      </span>
                      <span v-if="detail.operator" class="trace-operator">
                        <el-icon><User /></el-icon> {{ detail.operator }}
                      </span>
                    </div>
                  </div>
                </el-timeline-item>
              </el-timeline>
              <el-empty v-else description="No tracking history available" />
            </div>
          </el-card>
        </el-tab-pane>

        <!-- Batch Track -->
        <el-tab-pane label="Batch Track" name="batch">
          <el-alert
            title="Batch Tracking"
            type="info"
            description="Enter multiple tracking numbers (one per line) to track in batch"
            :closable="false"
            style="margin-bottom: 20px;"
          />

          <el-form :model="batchForm" label-width="140px">
            <el-form-item label="Tracking Numbers">
              <el-input
                v-model="batchForm.trackingNos"
                type="textarea"
                :rows="10"
                placeholder="Enter tracking numbers, one per line"
              />
            </el-form-item>
            <el-form-item label="Logistics Company">
              <el-select v-model="batchForm.companyCode" placeholder="Select company" style="width: 300px;">
                <el-option v-for="company in companies" :key="company.companyCode"
                  :label="company.companyName" :value="company.companyCode" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleBatchTrack" :loading="batchLoading">
                <el-icon><Search /></el-icon> Track All
              </el-button>
              <el-button @click="handleClearBatch">Clear</el-button>
            </el-form-item>
          </el-form>

          <!-- Batch Results -->
          <el-table v-if="batchResults.length > 0" :data="batchResults" style="margin-top: 20px;">
            <el-table-column prop="trackingNo" label="Tracking No" width="180" />
            <el-table-column prop="companyName" label="Company" width="120" />
            <el-table-column label="Status" width="150">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.logisticsState)">
                  {{ row.logisticsStateDesc }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="lastTraceTime" label="Last Update" width="180" />
            <el-table-column prop="lastTraceDesc" label="Last Trace" min-width="200" show-overflow-tooltip />
            <el-table-column label="Actions" fixed="right" width="120">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleViewDetail(row)">
                  <el-icon><View /></el-icon> Detail
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search, DataAnalysis, Bell, Refresh, Location, User, View
} from '@element-plus/icons-vue'
import {
  getEnabledCompanies,
  queryTrack,
  refreshTrack,
  subscribeTrack,
  testTrack
} from '@/api/logistics'
import type { LogisticsCompany, LogisticsTrack } from '@/types'

// Active Tab
const activeTab = ref('quick')

// Companies
const companies = ref<LogisticsCompany[]>([])

// Track Form
const trackForm = ref({
  trackingNo: '',
  companyCode: ''
})
const trackLoading = ref(false)
const trackResult = ref<LogisticsTrack | null>(null)

// Refresh
const refreshLoading = ref(false)

// Batch Form
const batchForm = ref({
  trackingNos: '',
  companyCode: ''
})
const batchLoading = ref(false)
const batchResults = ref<LogisticsTrack[]>([])

// Load Companies
const loadCompanies = async () => {
  try {
    const res = await getEnabledCompanies()
    if (res.code === 200 && res.data) {
      companies.value = res.data
      if (companies.value.length > 0) {
        trackForm.value.companyCode = companies.value[0].companyCode
        batchForm.value.companyCode = companies.value[0].companyCode
      }
    }
  } catch (error) {
    console.error('Failed to load companies:', error)
  }
}

// Track
const handleTrack = async () => {
  if (!trackForm.value.trackingNo || !trackForm.value.companyCode) {
    ElMessage.warning('Please enter tracking number and select company')
    return
  }

  trackLoading.value = true
  trackResult.value = null

  try {
    const res = await queryTrack({
      trackingNo: trackForm.value.trackingNo,
      companyCode: trackForm.value.companyCode
    })
    if (res.code === 200 && res.data) {
      trackResult.value = res.data
      ElMessage.success('Tracking query successful')
    } else {
      ElMessage.error(res.message || 'Failed to query tracking')
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to query tracking')
  } finally {
    trackLoading.value = false
  }
}

// Test Track
const handleTestTrack = async () => {
  if (!trackForm.value.trackingNo) {
    trackForm.value.trackingNo = 'SF1234567890'
  }

  trackLoading.value = true
  trackResult.value = null

  try {
    const res = await testTrack(trackForm.value.trackingNo)
    if (res.code === 200 && res.data) {
      trackResult.value = res.data
      ElMessage.success('Mock tracking data loaded')
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to load mock data')
  } finally {
    trackLoading.value = false
  }
}

// Refresh
const handleRefresh = async () => {
  if (!trackResult.value?.trackingNo) return

  refreshLoading.value = true
  try {
    const res = await refreshTrack(trackResult.value.trackingNo)
    if (res.code === 200) {
      ElMessage.success('Tracking refreshed successfully')
      // Reload track data
      handleTrack()
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to refresh tracking')
  } finally {
    refreshLoading.value = false
  }
}

// Subscribe
const handleSubscribe = async () => {
  if (!trackForm.value.trackingNo || !trackForm.value.companyCode) {
    ElMessage.warning('Please enter tracking number and select company')
    return
  }

  try {
    const res = await subscribeTrack({
      trackingNo: trackForm.value.trackingNo,
      companyCode: trackForm.value.companyCode
    })
    if (res.code === 200) {
      ElMessage.success('Subscribed successfully! You will receive push notifications.')
    } else {
      ElMessage.error(res.message || 'Failed to subscribe')
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to subscribe')
  }
}

// Batch Track
const handleBatchTrack = async () => {
  if (!batchForm.value.trackingNos || !batchForm.value.companyCode) {
    ElMessage.warning('Please enter tracking numbers and select company')
    return
  }

  const trackingNos = batchForm.value.trackingNos.split('\n').filter(no => no.trim())
  if (trackingNos.length === 0) {
    ElMessage.warning('No tracking numbers entered')
    return
  }

  batchLoading.value = true
  batchResults.value = []

  try {
    const promises = trackingNos.map(no =>
      queryTrack({
        trackingNo: no.trim(),
        companyCode: batchForm.value.companyCode
      }).catch(err => {
        console.error(`Failed to track ${no}:`, err)
        return null
      })
    )

    const results = await Promise.all(promises)
    batchResults.value = results
      .filter(res => res && res.code === 200 && res.data)
      .map(res => res!.data)

    ElMessage.success(`Successfully tracked ${batchResults.value.length} / ${trackingNos.length} shipments`)
  } catch (error: any) {
    ElMessage.error(error.message || 'Batch tracking failed')
  } finally {
    batchLoading.value = false
  }
}

// Clear Batch
const handleClearBatch = () => {
  batchForm.value.trackingNos = ''
  batchResults.value = []
}

// View Detail
const handleViewDetail = (row: LogisticsTrack) => {
  trackResult.value = row
  activeTab.value = 'quick'
}

// Status Type Helper
const getStatusType = (state: string) => {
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
})
</script>

<style scoped>
.logistics-tracking {
  padding: 20px;
}

.track-info {
  margin-bottom: 20px;
}

.track-timeline h4 {
  margin-bottom: 16px;
  color: #262626;
}

.timeline-item {
  padding: 4px 0;
}

.trace-desc {
  font-size: 14px;
  color: #262626;
  font-weight: 500;
  margin-bottom: 6px;
}

.trace-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #8c8c8c;
}

.trace-location,
.trace-operator {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
