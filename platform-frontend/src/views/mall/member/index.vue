<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="用户ID">
          <el-input-number v-model="searchForm.userId" :min="1" placeholder="用户ID" style="width:150px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 会员详情卡片 -->
    <template v-if="memberInfo">
      <el-row :gutter="16" style="margin-bottom:16px">
        <el-col :span="8">
          <el-card>
            <template #header><span>基本信息</span></template>
            <div class="member-avatar-wrap">
              <el-avatar :size="64" :src="memberInfo.avatar">
                <el-icon :size="32"><User /></el-icon>
              </el-avatar>
              <div class="member-name">{{ memberInfo.nickname || memberInfo.username }}</div>
              <el-tag type="warning">{{ memberInfo.levelCode || '普通会员' }}</el-tag>
            </div>
            <el-descriptions :column="1" size="small" style="margin-top:16px">
              <el-descriptions-item label="手机号">{{ memberInfo.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="性别">{{ memberInfo.gender === 1 ? '男' : memberInfo.gender === 2 ? '女' : '未知' }}</el-descriptions-item>
              <el-descriptions-item label="注册时间">{{ formatTime(memberInfo.createTime) }}</el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <template #header><span>积分信息</span></template>
            <template v-if="pointsInfo">
              <el-statistic label="可用积分" :value="pointsInfo.availablePoints" style="margin-bottom:12px" />
              <el-descriptions :column="1" size="small">
                <el-descriptions-item label="累计积分">{{ pointsInfo.totalPoints }}</el-descriptions-item>
                <el-descriptions-item label="已使用">{{ pointsInfo.usedPoints }}</el-descriptions-item>
                <el-descriptions-item label="已冻结">{{ pointsInfo.frozenPoints }}</el-descriptions-item>
                <el-descriptions-item label="已过期">{{ pointsInfo.expiredPoints }}</el-descriptions-item>
              </el-descriptions>
            </template>
            <el-empty v-else description="暂无积分信息" :image-size="60" />
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <template #header><span>收货地址</span></template>
            <div v-if="addressList.length">
              <div v-for="addr in addressList" :key="addr.id" class="address-item">
                <div class="addr-name">
                  {{ addr.receiverName }} {{ addr.receiverPhone }}
                  <el-tag v-if="addr.isDefault === 1" type="success" size="small">默认</el-tag>
                </div>
                <div class="addr-detail">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detailAddress }}</div>
              </div>
            </div>
            <el-empty v-else description="暂无收货地址" :image-size="60" />
          </el-card>
        </el-col>
      </el-row>

      <!-- 积分明细 -->
      <el-card>
        <template #header>
          <div style="display:flex;justify-content:space-between;align-items:center">
            <span>积分明细</span>
            <el-button type="primary" size="small" @click="loadPoints">刷新</el-button>
          </div>
        </template>
        <el-table :data="pointsRecords" v-loading="pointsLoading" border stripe size="small">
          <el-table-column prop="changeType" label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="row.changePoints > 0 ? 'success' : 'danger'" size="small">
                {{ row.changeType }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="changePoints" label="变动积分" width="100" align="right">
            <template #default="{ row }">
              <span :style="{ color: row.changePoints > 0 ? '#67c23a' : '#f56c6c', fontWeight: '600' }">
                {{ row.changePoints > 0 ? '+' : '' }}{{ row.changePoints }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="beforePoints" label="变动前" width="90" align="right" />
          <el-table-column prop="afterPoints" label="变动后" width="90" align="right" />
          <el-table-column prop="remark" label="备注" />
          <el-table-column prop="createTime" label="时间" width="160">
            <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
          </el-table-column>
        </el-table>
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="pointsPagination.current"
            v-model:page-size="pointsPagination.size"
            :total="pointsPagination.total"
            layout="total, prev, pager, next"
            @current-change="loadPoints"
          />
        </div>
      </el-card>
    </template>

    <!-- 初始提示 -->
    <el-card v-if="!memberInfo && !loading">
      <el-empty description="请输入用户ID查询会员信息" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const pointsLoading = ref(false)
const memberInfo = ref<any>(null)
const pointsInfo = ref<any>(null)
const addressList = ref<any[]>([])
const pointsRecords = ref<any[]>([])

const searchForm = reactive({ userId: null as number | null })
const pointsPagination = reactive({ current: 1, size: 10, total: 0 })

// 需要管理员Token访问 mall 接口，这里使用后台管理接口（需配合Token拦截器）
const getHeaders = () => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
}

const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const handleSearch = () => {
  if (!searchForm.userId) { ElMessage.warning('请输入用户ID'); return }
  loadMemberInfo()
}
const handleReset = () => {
  searchForm.userId = null
  memberInfo.value = null
  pointsInfo.value = null
  addressList.value = []
  pointsRecords.value = []
}

const loadMemberInfo = async () => {
  loading.value = true
  try {
    const uid = searchForm.userId
    const memberRes = await axios.get(`/api/mall/member/admin/${uid}`)
    if (memberRes.data.code === 200) {
      memberInfo.value = memberRes.data.data
      // 从会员信息中提取积分
      loadPointsInfo()
      // 加载收货地址（使用管理端接口，通过userId查询）
      try {
        const addrRes = await axios.get('/api/mall/member/address/list', {
          params: { userId: uid }
        })
        if (addrRes.data.code === 200) addressList.value = addrRes.data.data || []
      } catch { addressList.value = [] }
      await loadPoints()
    } else {
      ElMessage.error(memberRes.data.message || '会员不存在')
    }
  } catch {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

const loadPointsInfo = async () => {
  // 积分信息从 member/info 中获取或从 points API 获取
  if (memberInfo.value) {
    pointsInfo.value = {
      availablePoints: memberInfo.value.availablePoints || 0,
      totalPoints: memberInfo.value.totalPoints || 0,
      usedPoints: memberInfo.value.usedPoints || 0,
      frozenPoints: memberInfo.value.frozenPoints || 0,
      expiredPoints: memberInfo.value.expiredPoints || 0
    }
  }
}

const loadPoints = async () => {
  pointsLoading.value = true
  try {
    const res = await axios.get(`/api/mall/points-record/page/user/${searchForm.userId}`, {
      params: { current: pointsPagination.current, size: pointsPagination.size }
    })
    if (res.data.code === 200) {
      const page = res.data.data
      pointsRecords.value = page.records || page.list || []
      pointsPagination.total = page.total || 0
    }
  } catch {
    // 忽略
  } finally {
    pointsLoading.value = false
  }
}
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.member-avatar-wrap {
  display: flex; flex-direction: column; align-items: center; padding: 8px 0;
  .member-name { font-size: 16px; font-weight: 600; margin: 8px 0 4px; }
}
.address-item {
  padding: 8px 0; border-bottom: 1px solid #f0f0f0;
  &:last-child { border-bottom: none; }
  .addr-name { font-weight: 600; margin-bottom: 4px; font-size: 13px; }
  .addr-detail { font-size: 12px; color: #909399; }
}
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 12px; }
</style>
