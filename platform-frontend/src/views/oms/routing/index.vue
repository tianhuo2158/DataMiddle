<template>
  <div class="routing-simulator">
    <div class="page-header">
      <h2 class="page-title">路由模拟器</h2>
      <p class="page-desc">模拟订单智能路由，测试不同场景下的最优仓库选择策略</p>
    </div>

    <el-row :gutter="20">
      <!-- 左侧：输入参数 -->
      <el-col :span="10">
        <el-card class="form-card">
          <template #header>
            <div class="card-header">
              <el-icon><MapLocation /></el-icon>
              <span>路由参数配置</span>
            </div>
          </template>

          <el-form :model="form" label-width="110px" class="routing-form">
            <el-divider content-position="left">业务场景</el-divider>
            <el-form-item label="业务场景">
              <el-select v-model="form.businessScene" style="width:100%">
                <el-option label="普通订单 (NORMAL)" value="NORMAL" />
                <el-option label="秒杀订单 (SECKILL)" value="SECKILL" />
                <el-option label="预售订单 (PRESALE)" value="PRESALE" />
                <el-option label="节日大促 (FESTIVAL)" value="FESTIVAL" />
                <el-option label="大促活动 (CAMPAIGN)" value="CAMPAIGN" />
              </el-select>
            </el-form-item>

            <el-divider content-position="left">收货地址</el-divider>
            <el-form-item label="省份">
              <el-input v-model="form.receiverProvince" placeholder="如：新疆维吾尔自治区" />
            </el-form-item>
            <el-form-item label="城市">
              <el-input v-model="form.receiverCity" placeholder="如：乌鲁木齐市" />
            </el-form-item>
            <el-form-item label="区县">
              <el-input v-model="form.receiverDistrict" placeholder="如：天山区" />
            </el-form-item>

            <el-divider content-position="left">坐标（精确距离计算）</el-divider>
            <el-form-item label="纬度">
              <el-input-number v-model="form.receiverLatitude" :precision="6" :step="0.1" style="width:100%" />
            </el-form-item>
            <el-form-item label="经度">
              <el-input-number v-model="form.receiverLongitude" :precision="6" :step="0.1" style="width:100%" />
            </el-form-item>

            <el-divider content-position="left">快捷城市</el-divider>
            <el-form-item label="快速填入">
              <div class="quick-cities">
                <el-button
                  v-for="city in quickCities"
                  :key="city.name"
                  size="small"
                  @click="fillCity(city)"
                >{{ city.name }}</el-button>
              </div>
            </el-form-item>

            <el-divider content-position="left">商品信息</el-divider>
            <el-form-item label="商品编码">
              <el-input
                v-model="form.productCodesStr"
                placeholder="多个用逗号分隔，如：P001,P002"
              />
            </el-form-item>
            <el-form-item label="订单重量(kg)">
              <el-input-number v-model="form.totalWeight" :min="0.1" :max="1000" :precision="1" style="width:100%" />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :loading="loading" @click="doRoute" style="width:100%">
                <el-icon><Position /></el-icon>
                开始路由模拟
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 右侧：路由结果 -->
      <el-col :span="14">
        <!-- 路由结果主卡 -->
        <el-card v-if="result" class="result-card" :class="result.success ? 'success' : 'fail'">
          <template #header>
            <div class="card-header">
              <el-icon v-if="result.success"><SuccessFilled /></el-icon>
              <el-icon v-else><CircleCloseFilled /></el-icon>
              <span>路由结果</span>
              <el-tag :type="result.success ? 'success' : 'danger'" style="margin-left:auto">
                {{ result.success ? '路由成功' : '路由失败' }}
              </el-tag>
            </div>
          </template>

          <div v-if="result.success" class="result-detail">
            <!-- 主仓库信息 -->
            <div class="warehouse-main">
              <div class="wh-icon"><el-icon size="36"><House /></el-icon></div>
              <div class="wh-info">
                <div class="wh-name">{{ result.warehouseName }}</div>
                <div class="wh-code">编码：{{ result.warehouseCode }}</div>
              </div>
              <div class="wh-score">
                <div class="score-val">{{ (result.routingScore || 0).toFixed(2) }}</div>
                <div class="score-label">路由得分</div>
              </div>
            </div>

            <el-divider />

            <el-descriptions :column="2" border size="small">
              <el-descriptions-item label="路由原因">{{ result.routingReason || '-' }}</el-descriptions-item>
              <el-descriptions-item label="预计距离">
                {{ result.estimatedDistance != null ? result.estimatedDistance.toFixed(1) + ' km' : '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="预计运费">
                {{ result.estimatedFreight != null ? '¥' + result.estimatedFreight : '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="法人主体ID">{{ result.legalEntityId || '-' }}</el-descriptions-item>
            </el-descriptions>

            <!-- 备选仓库 -->
            <div v-if="result.alternatives && result.alternatives.length" class="alternatives">
              <div class="alt-title">备选仓库（{{ result.alternatives.length }}个）</div>
              <el-table :data="result.alternatives" size="small" stripe>
                <el-table-column prop="warehouseName" label="仓库名称" />
                <el-table-column label="距离" width="90">
                  <template #default="{ row }">{{ row.distance != null ? row.distance.toFixed(1) + 'km' : '-' }}</template>
                </el-table-column>
                <el-table-column label="运费" width="80">
                  <template #default="{ row }">{{ row.freight != null ? '¥' + row.freight : '-' }}</template>
                </el-table-column>
                <el-table-column label="得分" width="70">
                  <template #default="{ row }">{{ row.score != null ? row.score.toFixed(2) : '-' }}</template>
                </el-table-column>
                <el-table-column label="有库存" width="70">
                  <template #default="{ row }">
                    <el-tag :type="row.hasStock ? 'success' : 'danger'" size="small">{{ row.hasStock ? '是' : '否' }}</el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>

          <div v-else class="result-fail">
            <el-icon size="48" color="#f56c6c"><CircleCloseFilled /></el-icon>
            <div class="fail-msg">{{ result.errorMessage || '路由失败，请检查参数' }}</div>
          </div>
        </el-card>

        <!-- 场景说明卡片 -->
        <el-card class="scene-card" style="margin-top:16px">
          <template #header>
            <div class="card-header">
              <el-icon><InfoFilled /></el-icon>
              <span>路由策略说明</span>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item color="#e6a23c" timestamp="优先级 1">
              <strong>虚拟仓（特殊场景）</strong>
              <p>秒杀→CAMPAIGN虚拟仓；预售→PRESALE虚拟仓；节日大促→FESTIVAL虚拟仓</p>
            </el-timeline-item>
            <el-timeline-item color="#409eff" timestamp="优先级 2">
              <strong>前置仓（距离最近）</strong>
              <p>使用Haversine公式精确计算球面距离，选择服务半径内最近且有库存的前置仓</p>
            </el-timeline-item>
            <el-timeline-item color="#67c23a" timestamp="优先级 3">
              <strong>实体总仓（兜底）</strong>
              <p>按仓库优先级（iYXJ字段）和地区匹配度综合评分，选择最优总仓发货</p>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import {
  MapLocation, Position, SuccessFilled, CircleCloseFilled,
  House, InfoFilled
} from '@element-plus/icons-vue'

const loading = ref(false)
const result = ref<any>(null)

const form = reactive({
  businessScene: 'NORMAL',
  receiverProvince: '',
  receiverCity: '',
  receiverDistrict: '',
  receiverLatitude: 43.793601,
  receiverLongitude: 87.627704,
  productCodesStr: '',
  totalWeight: 5.0
})

const quickCities = [
  { name: '乌鲁木齐', province: '新疆维吾尔自治区', city: '乌鲁木齐市', district: '天山区', lat: 43.793601, lng: 87.627704 },
  { name: '喀什', province: '新疆维吾尔自治区', city: '喀什地区', district: '喀什市', lat: 39.470400, lng: 75.989800 },
  { name: '伊犁', province: '新疆维吾尔自治区', city: '伊犁哈萨克自治州', district: '伊宁市', lat: 43.908800, lng: 81.327700 },
  { name: '北京', province: '北京市', city: '北京市', district: '朝阳区', lat: 39.921984, lng: 116.441619 },
  { name: '上海', province: '上海市', city: '上海市', district: '浦东新区', lat: 31.228100, lng: 121.474500 },
  { name: '成都', province: '四川省', city: '成都市', district: '锦江区', lat: 30.657490, lng: 104.065995 },
]

function fillCity(city: any) {
  form.receiverProvince = city.province
  form.receiverCity = city.city
  form.receiverDistrict = city.district
  form.receiverLatitude = city.lat
  form.receiverLongitude = city.lng
}

async function doRoute() {
  if (!form.receiverCity) {
    ElMessage.warning('请填写收货城市')
    return
  }
  loading.value = true
  result.value = null
  try {
    const payload: any = {
      businessScene: form.businessScene,
      receiverProvince: form.receiverProvince,
      receiverCity: form.receiverCity,
      receiverDistrict: form.receiverDistrict,
      receiverLatitude: form.receiverLatitude,
      receiverLongitude: form.receiverLongitude,
      totalWeight: form.totalWeight,
      forceRouting: false
    }
    if (form.productCodesStr.trim()) {
      payload.productCodes = form.productCodesStr.split(',').map((s: string) => s.trim()).filter(Boolean)
    }
    const res = await axios.post('/api/oms/routing/route-with-scene', payload)
    result.value = res.data?.data || res.data
    if (result.value?.success) {
      ElMessage.success('路由成功：' + (result.value.warehouseName || ''))
    } else {
      ElMessage.warning('路由失败：' + (result.value?.errorMessage || '未知原因'))
    }
  } catch (e: any) {
    ElMessage.error('请求失败：' + (e.response?.data?.message || e.message))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.routing-simulator { padding: 24px; }
.page-header { margin-bottom: 24px; }
.page-title { font-size: 22px; font-weight: 700; color: #1f2d3d; margin: 0 0 6px; }
.page-desc { color: #909399; font-size: 14px; margin: 0; }

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 15px;
}

.quick-cities {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.result-card.success { border-top: 3px solid #67c23a; }
.result-card.fail { border-top: 3px solid #f56c6c; }

.warehouse-main {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f0f9eb;
  border-radius: 8px;
  margin-bottom: 16px;
}
.wh-icon { color: #67c23a; }
.wh-info { flex: 1; }
.wh-name { font-size: 18px; font-weight: 700; color: #1f2d3d; }
.wh-code { font-size: 12px; color: #909399; margin-top: 4px; }
.wh-score { text-align: center; }
.score-val { font-size: 28px; font-weight: 700; color: #409eff; }
.score-label { font-size: 11px; color: #909399; }

.alternatives { margin-top: 16px; }
.alt-title { font-size: 13px; font-weight: 600; color: #606266; margin-bottom: 8px; }

.result-fail {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px;
  gap: 16px;
}
.fail-msg { font-size: 16px; color: #f56c6c; text-align: center; }

.scene-card :deep(.el-timeline-item__content) p {
  margin: 4px 0 0;
  font-size: 12px;
  color: #909399;
}
</style>
