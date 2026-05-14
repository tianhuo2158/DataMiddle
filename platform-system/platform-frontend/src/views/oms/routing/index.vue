<template>
  <div class="routing-page">
    <el-row :gutter="20">
      <!-- 左侧：路由模拟器 -->
      <el-col :span="10">
        <el-card class="sim-card">
          <template #header>
            <div class="card-header">
              <el-icon><Position /></el-icon>
              <span>路由模拟器（Phase E）</span>
              <el-tag type="success" size="small" style="margin-left:8px">Haversine精确距离</el-tag>
            </div>
          </template>

          <el-form :model="simForm" label-width="100px" size="default">
            <el-form-item label="业务场景">
              <el-select v-model="simForm.businessScene" style="width:100%">
                <el-option label="普通订单 NORMAL" value="NORMAL"/>
                <el-option label="秒杀订单 SECKILL" value="SECKILL"/>
                <el-option label="预售订单 PRESALE" value="PRESALE"/>
                <el-option label="节日订单 FESTIVAL" value="FESTIVAL"/>
                <el-option label="大促订单 CAMPAIGN" value="CAMPAIGN"/>
              </el-select>
            </el-form-item>
            <el-form-item label="收货省份">
              <el-input v-model="simForm.receiverProvince" placeholder="如：广东省"/>
            </el-form-item>
            <el-form-item label="收货城市">
              <el-input v-model="simForm.receiverCity" placeholder="如：广州市"/>
            </el-form-item>
            <el-form-item label="收货区县">
              <el-input v-model="simForm.receiverDistrict" placeholder="如：天河区"/>
            </el-form-item>
            <el-form-item label="收货纬度">
              <el-input v-model.number="simForm.receiverLatitude" placeholder="如：23.1291"/>
            </el-form-item>
            <el-form-item label="收货经度">
              <el-input v-model.number="simForm.receiverLongitude" placeholder="如：113.2644"/>
            </el-form-item>
            <el-form-item label="商品编码">
              <el-input v-model="productCodesInput" placeholder="多个用逗号分隔"/>
            </el-form-item>
            <el-form-item label="总重量(kg)">
              <el-input-number v-model="simForm.totalWeight" :min="0.1" :step="0.5" style="width:100%"/>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="runSimulation" :loading="simLoading" style="width:100%">
                <el-icon><VideoPlay /></el-icon> 执行路由模拟
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 右侧：路由结果 -->
      <el-col :span="14">
        <el-card v-if="routingResult" class="result-card">
          <template #header>
            <div class="card-header">
              <el-icon><CircleCheck /></el-icon>
              <span>路由结果</span>
              <el-tag :type="routingResult.success ? 'success' : 'danger'" style="margin-left:8px">
                {{ routingResult.success ? '路由成功' : '路由失败' }}
              </el-tag>
            </div>
          </template>
          <div v-if="routingResult.success">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="目标仓库">
                <strong>{{ routingResult.warehouseName }}</strong>
              </el-descriptions-item>
              <el-descriptions-item label="仓库编码">
                {{ routingResult.warehouseCode }}
              </el-descriptions-item>
              <el-descriptions-item label="精确距离">
                <el-tag type="primary">{{ routingResult.estimatedDistance }} km</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="预估运费">
                <el-tag type="warning">¥{{ routingResult.estimatedFreight }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="路由评分">
                {{ routingResult.routingScore?.toFixed(2) }}
              </el-descriptions-item>
              <el-descriptions-item label="法人主体ID">
                {{ routingResult.legalEntityId || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="路由原因" :span="2">
                <el-tag>{{ routingResult.routingReason }}</el-tag>
              </el-descriptions-item>
            </el-descriptions>

            <!-- 候选仓库列表 -->
            <div v-if="routingResult.alternatives && routingResult.alternatives.length > 0" style="margin-top:16px">
              <div class="section-title">候选仓库列表</div>
              <el-table :data="routingResult.alternatives" stripe size="small">
                <el-table-column prop="warehouseName" label="仓库名称"/>
                <el-table-column label="距离(km)">
                  <template #default="{row}">{{ row.distance?.toFixed(2) }}</template>
                </el-table-column>
                <el-table-column label="运费(¥)">
                  <template #default="{row}">{{ row.freight }}</template>
                </el-table-column>
                <el-table-column label="综合评分">
                  <template #default="{row}">{{ row.score?.toFixed(2) }}</template>
                </el-table-column>
                <el-table-column label="库存">
                  <template #default="{row}">
                    <el-tag :type="row.hasStock ? 'success' : 'danger'" size="small">
                      {{ row.hasStock ? '充足' : '不足' }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
          <el-alert v-else :title="routingResult.errorMessage" type="error" show-icon/>
        </el-card>

        <!-- 算法说明卡片 -->
        <el-card class="algo-card" :style="routingResult ? 'margin-top:16px' : ''">
          <template #header>
            <div class="card-header">
              <el-icon><DataAnalysis /></el-icon>
              <span>路由策略说明（Phase E）</span>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item color="#409EFF" timestamp="优先级 1">
              <strong>虚拟仓感知</strong>：秒杀/预售/节日/大促订单 → 优先匹配对应虚拟仓，检查配额
            </el-timeline-item>
            <el-timeline-item color="#67C23A" timestamp="优先级 2">
              <strong>前置仓优先</strong>：普通订单 → 在服务半径内查找前置仓，有库存则优先选择（得分×0.7加成）
            </el-timeline-item>
            <el-timeline-item color="#E6A23C" timestamp="优先级 3">
              <strong>物理仓兜底</strong>：前置仓无货或超出服务半径 → 匹配物理仓发货
            </el-timeline-item>
            <el-timeline-item color="#F56C6C" timestamp="距离算法">
              <strong>Haversine精确距离</strong>：仓库有经纬度时使用球面公式精确计算（精度≤10m），缺失时降级为省市区字符串匹配
            </el-timeline-item>
          </el-timeline>
          <div class="score-formula">
            评分公式：前置仓 = (距离×0.6 + 运费×0.4) × 0.7 | 物理仓 = 距离×0.6 + 运费×0.4（分越低越优）
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 路由日志 -->
    <el-card style="margin-top:20px">
      <template #header>
        <div class="card-header">
          <el-icon><List /></el-icon>
          <span>订单路由记录</span>
          <el-button type="primary" link @click="loadRoutingLogs" style="margin-left:auto">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
        </div>
      </template>

      <!-- 路由统计 -->
      <el-row :gutter="16" style="margin-bottom:16px">
        <el-col :span="6" v-for="stat in routingStats" :key="stat.label">
          <div class="stat-box" :style="{ borderColor: stat.color }">
            <div class="stat-value" :style="{ color: stat.color }">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </el-col>
      </el-row>

      <el-table :data="routingLogs" stripe v-loading="logsLoading">
        <el-table-column prop="omsOrderId" label="订单ID" width="100"/>
        <el-table-column prop="warehouseName" label="路由仓库"/>
        <el-table-column prop="warehouseCode" label="仓库编码" width="120"/>
        <el-table-column label="距离(km)" width="100">
          <template #default="{row}">{{ row.estimatedDistance?.toFixed(2) || '-' }}</template>
        </el-table-column>
        <el-table-column label="运费(¥)" width="100">
          <template #default="{row}">{{ row.estimatedFreight || '-' }}</template>
        </el-table-column>
        <el-table-column prop="routingReason" label="路由原因" show-overflow-tooltip/>
        <el-table-column label="状态" width="90">
          <template #default="{row}">
            <el-tag :type="row.success ? 'success' : 'danger'" size="small">
              {{ row.success ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <!-- 批量路由 -->
      <div style="margin-top:16px;display:flex;gap:12px;align-items:center">
        <el-input v-model="batchOrderIds" placeholder="输入订单ID，逗号分隔（如 1,2,3）" style="flex:1"/>
        <el-button type="warning" @click="batchRoute" :loading="batchLoading">
          <el-icon><Operation /></el-icon> 批量路由
        </el-button>
        <el-button type="danger" plain @click="showSplitDialog = true">
          <el-icon><SwitchButton /></el-icon> 多仓拆单路由
        </el-button>
      </div>
    </el-card>

    <!-- 多仓拆单弹窗 -->
    <el-dialog v-model="showSplitDialog" title="多仓拆单路由" width="500px">
      <el-form>
        <el-form-item label="OMS订单ID">
          <el-input v-model="splitOrderId" placeholder="输入要拆单的订单ID"/>
        </el-form-item>
        <el-form-item label="应用结果">
          <el-switch v-model="splitApply" active-text="立即应用" inactive-text="仅模拟"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSplitDialog = false">取消</el-button>
        <el-button type="primary" @click="runSplitRoute" :loading="splitLoading">执行拆单路由</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const BASE = '/api'

// 模拟器表单
const simForm = reactive({
  businessScene: 'NORMAL',
  receiverProvince: '广东省',
  receiverCity: '广州市',
  receiverDistrict: '天河区',
  receiverLatitude: 23.1291,
  receiverLongitude: 113.2644,
  totalWeight: 2.0,
  productCodes: [] as string[]
})
const productCodesInput = ref('P001')
const simLoading = ref(false)
const routingResult = ref<any>(null)

// 路由日志
const routingLogs = ref<any[]>([])
const logsLoading = ref(false)

// 批量路由
const batchOrderIds = ref('')
const batchLoading = ref(false)

// 拆单路由
const showSplitDialog = ref(false)
const splitOrderId = ref('')
const splitApply = ref(false)
const splitLoading = ref(false)

// 统计
const routingStats = computed(() => [
  { label: '总路由次数', value: routingLogs.value.length, color: '#409EFF' },
  { label: '前置仓命中', value: routingLogs.value.filter(r => r.routingReason?.includes('Forward')).length, color: '#67C23A' },
  { label: '虚拟仓命中', value: routingLogs.value.filter(r => r.routingReason?.includes('虚拟仓')).length, color: '#E6A23C' },
  { label: '路由失败', value: routingLogs.value.filter(r => !r.success).length, color: '#F56C6C' }
])

async function runSimulation() {
  simLoading.value = true
  simForm.productCodes = productCodesInput.value
    .split(',')
    .map(s => s.trim())
    .filter(Boolean)
  try {
    const { data } = await axios.post(`${BASE}/oms/routing/route-with-scene`, simForm)
    if (data.code === 200) {
      routingResult.value = data.data
      ElMessage.success(data.message || '路由执行完成')
      // 将本次模拟结果加入日志
      routingLogs.value.unshift({ ...data.data, omsOrderId: 'SIM-' + Date.now() })
    } else {
      ElMessage.error(data.message || '路由失败')
    }
  } catch (e: any) {
    ElMessage.error('请求失败：' + e.message)
  } finally {
    simLoading.value = false
  }
}

async function loadRoutingLogs() {
  logsLoading.value = true
  // 若后端有路由日志接口则调用；无则保持本地列表
  await new Promise(r => setTimeout(r, 300))
  logsLoading.value = false
}

async function batchRoute() {
  const ids = batchOrderIds.value.split(',').map(s => Number(s.trim())).filter(Boolean)
  if (!ids.length) { ElMessage.warning('请输入订单ID'); return }
  batchLoading.value = true
  try {
    const { data } = await axios.post(`${BASE}/oms/routing/batch-route`, ids)
    if (data.code === 200) {
      const r = data.data
      ElMessage.success(`批量路由完成：成功${r.successCount}，失败${r.failCount}`)
    } else {
      ElMessage.error(data.message)
    }
  } catch (e: any) {
    ElMessage.error('批量路由失败：' + e.message)
  } finally {
    batchLoading.value = false
  }
}

async function runSplitRoute() {
  if (!splitOrderId.value) { ElMessage.warning('请输入订单ID'); return }
  splitLoading.value = true
  try {
    const url = `${BASE}/oms/routing/route-with-split/${splitOrderId.value}?applyResult=${splitApply.value}`
    const { data } = await axios.post(url)
    if (data.code === 200) {
      const r = data.data
      ElMessage.success(r.needSplit ? `已拆分为${r.splitCount}个子订单` : '单仓可满足，无需拆单')
      showSplitDialog.value = false
    } else {
      ElMessage.error(data.message)
    }
  } catch (e: any) {
    ElMessage.error(e.message)
  } finally {
    splitLoading.value = false
  }
}

onMounted(() => { loadRoutingLogs() })
</script>

<style scoped>
.routing-page { padding: 20px; }
.card-header { display: flex; align-items: center; gap: 8px; font-weight: 600; }
.sim-card, .result-card, .algo-card { height: fit-content; }
.section-title { font-weight: 600; margin-bottom: 8px; color: #303133; }
.score-formula {
  margin-top: 12px;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
  color: #606266;
}
.stat-box {
  text-align: center;
  padding: 16px;
  border: 2px solid #409EFF;
  border-radius: 8px;
  background: #fff;
}
.stat-value { font-size: 28px; font-weight: 700; }
.stat-label { font-size: 12px; color: #909399; margin-top: 4px; }
</style>
