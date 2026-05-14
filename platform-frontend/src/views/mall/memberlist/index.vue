<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="会员昵称">
          <el-input v-model="searchForm.nickname" placeholder="请输入" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="会员等级">
          <el-select v-model="searchForm.levelCode" placeholder="全部" clearable style="width:130px">
            <el-option label="普通会员" value="NORMAL" />
            <el-option label="银卡会员" value="SILVER" />
            <el-option label="金卡会员" value="GOLD" />
            <el-option label="铂金会员" value="PLATINUM" />
            <el-option label="钻石会员" value="DIAMOND" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header><span>会员列表</span></template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="userId" label="用户ID" width="90" align="center" />
        <el-table-column prop="nickname" label="昵称" width="130" />
        <el-table-column prop="avatarUrl" label="头像" width="70" align="center">
          <template #default="{ row }">
            <el-avatar :size="36" :src="row.avatarUrl" v-if="row.avatarUrl" />
            <el-avatar :size="36" v-else>{{ (row.nickname || 'U')[0] }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="levelCode" label="会员等级" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.levelCode)" size="small">{{ getLevelLabel(row.levelCode) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="availablePoints" label="可用积分" width="100" align="right">
          <template #default="{ row }">
            <span style="color:#FF6B35;font-weight:600">{{ row.availablePoints || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalPoints" label="累计积分" width="100" align="right" />
        <el-table-column prop="gender" label="性别" width="70" align="center">
          <template #default="{ row }">{{ { 0: '未知', 1: '男', 2: '女' }[row.gender] || '未知' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button type="warning" link @click="handleAdjustPoints(row)">调整积分</el-button>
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

    <!-- 会员详情弹窗 -->
    <el-dialog v-model="detailVisible" title="会员详情" width="700px">
      <template v-if="currentMember">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户ID">{{ currentMember.userId }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ currentMember.nickname }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ currentMember.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="会员等级">
            <el-tag :type="getLevelType(currentMember.levelCode)">{{ getLevelLabel(currentMember.levelCode) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="可用积分">
            <span style="color:#FF6B35;font-weight:600">{{ currentMember.availablePoints || 0 }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="累计积分">{{ currentMember.totalPoints || 0 }}</el-descriptions-item>
          <el-descriptions-item label="已用积分">{{ currentMember.usedPoints || 0 }}</el-descriptions-item>
          <el-descriptions-item label="冻结积分">{{ currentMember.frozenPoints || 0 }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ { 0: '未知', 1: '男', 2: '女' }[currentMember.gender] || '未知' }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatTime(currentMember.createTime) }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="memberPoints" style="margin-top:16px">
          <el-divider>积分明细（最近10条）</el-divider>
          <el-table :data="memberPoints" border size="small">
            <el-table-column prop="changeType" label="类型" width="100" />
            <el-table-column prop="changePoints" label="变动积分" width="100" align="right">
              <template #default="{ row }">
                <span :style="{ color: row.changePoints > 0 ? '#67c23a' : '#f56c6c' }">
                  {{ row.changePoints > 0 ? '+' : '' }}{{ row.changePoints }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="afterPoints" label="变动后积分" width="110" align="right" />
            <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
            <el-table-column prop="createTime" label="时间" width="155">
              <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
            </el-table-column>
          </el-table>
        </div>
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 积分调整弹窗 -->
    <el-dialog v-model="pointsVisible" title="积分调整" width="440px">
      <el-form :model="pointsForm" label-width="90px">
        <el-form-item label="调整积分">
          <el-input-number v-model="pointsForm.points" placeholder="正数为增加，负数为扣减" style="width:100%" />
        </el-form-item>
        <el-form-item label="调整原因">
          <el-input v-model="pointsForm.remark" placeholder="请填写调整原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pointsVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAdjustPoints" :loading="actionLoading">确认调整</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const actionLoading = ref(false)
const tableData = ref<any[]>([])
const detailVisible = ref(false)
const pointsVisible = ref(false)
const currentMember = ref<any>(null)
const memberPoints = ref<any[]>([])

const searchForm = reactive({ nickname: '', phone: '', levelCode: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const pointsForm = reactive({ userId: 0, points: 0, remark: '' })

const getLevelType = (l: string) => ({ NORMAL: '', SILVER: 'info', GOLD: 'warning', PLATINUM: 'success', DIAMOND: 'danger' }[l] || '')
const getLevelLabel = (l: string) => ({ NORMAL: '普通会员', SILVER: '银卡会员', GOLD: '金卡会员', PLATINUM: '铂金会员', DIAMOND: '钻石会员' }[l] || l)
const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { pageNum: pagination.current, pageSize: pagination.size }
    if (searchForm.nickname) params.keyword = searchForm.nickname
    if (searchForm.phone) params.keyword = searchForm.phone
    if (searchForm.levelCode) params.levelCode = searchForm.levelCode
    const res = await axios.get('/api/mall/member/admin/page', { params })
    if (res.data.code === 200) {
      const page = res.data.data
      tableData.value = page.records || page.list || []
      pagination.total = page.total || 0
    }
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { searchForm.nickname = ''; searchForm.phone = ''; searchForm.levelCode = ''; pagination.current = 1; loadData() }

const handleDetail = async (row: any) => {
  try {
    const [memberRes, pointsRes] = await Promise.all([
      axios.get(`/api/mall/member/admin/${row.id || row.userId}`),
      axios.get(`/api/mall/points-record/page/user/${row.id || row.userId}`, { params: { current: 1, size: 10 } })
    ])
    if (memberRes.data.code === 200) currentMember.value = { ...row, ...memberRes.data.data }
    else currentMember.value = row
    if (pointsRes.data.code === 200) memberPoints.value = pointsRes.data.data?.records || pointsRes.data.data || []
    detailVisible.value = true
  } catch {
    currentMember.value = row
    detailVisible.value = true
  }
}

const handleAdjustPoints = (row: any) => {
  pointsForm.userId = row.userId
  pointsForm.points = 0
  pointsForm.remark = ''
  pointsVisible.value = true
}

const confirmAdjustPoints = async () => {
  if (!pointsForm.points) { ElMessage.warning('请填写调整积分数量'); return }
  actionLoading.value = true
  try {
    const res = await axios.post('/api/mall/points-log/manual-adjust', null, {
      params: {
        memberId: pointsForm.userId,
        pointsChange: pointsForm.points,
        operatorId: 1,
        operatorName: 'admin',
        reason: pointsForm.remark || '管理员手动调整'
      }
    })
    if (res.data.code === 200) { ElMessage.success('积分调整成功'); pointsVisible.value = false; loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
  finally { actionLoading.value = false }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
