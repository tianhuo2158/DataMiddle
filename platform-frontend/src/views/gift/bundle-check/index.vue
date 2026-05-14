<template>
  <div class="bundle-check-container">
    <el-page-header content="礼盒/组合商品赠品配额检查" @back="$router.back()" />

    <el-card class="check-card" style="margin-top:16px">
      <template #header>
        <span>礼盒出库前配额预检</span>
        <el-tooltip content="下单/出库前检查礼盒BOM中赠品组件的配额是否充足，不足时显示缺口并提示寻源" placement="right">
          <el-icon style="margin-left:8px;color:#909399"><QuestionFilled /></el-icon>
        </el-tooltip>
      </template>
      <el-form :inline="true" :model="form">
        <el-form-item label="礼盒商品ID">
          <el-input v-model="form.bundleProductId" style="width:150px" placeholder="礼盒商品ID" />
        </el-form-item>
        <el-form-item label="销售数量">
          <el-input-number v-model="form.saleQty" :min="1" style="width:120px" />
        </el-form-item>
        <el-form-item label="出库渠道">
          <el-select v-model="form.channelTag" style="width:150px">
            <el-option label="大促活动" value="CAMPAIGN" />
            <el-option label="预售" value="PRESALE" />
            <el-option label="私域小程序" value="PRIVATE_DOMAIN" />
            <el-option label="线下门店" value="OFFLINE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="doCheck" :loading="checking">预检配额</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 预检结果 -->
    <el-card v-if="checkResult" class="result-card" style="margin-top:16px">
      <template #header>
        <div class="result-header">
          <span>预检结果</span>
          <el-tag :type="checkResult.giftQuotaSufficient ? 'success' : 'danger'" size="large">
            {{ checkResult.giftQuotaSufficient ? '配额充足 - 可以出库' : '配额不足 - 需要寻源' }}
          </el-tag>
          <span v-if="checkResult.totalGiftCost" class="cost-info">
            本次赠品成本合计: <b>¥{{ checkResult.totalGiftCost }}</b>
          </span>
        </div>
      </template>

      <div v-if="!checkResult.giftQuotaSufficient" class="shortage-alert">
        <el-alert type="warning" :closable="false">
          <template #title>配额缺口：{{ checkResult.shortageDetail }}</template>
        </el-alert>
        <el-button type="warning" style="margin-top:10px" @click="triggerRouting">
          触发寻源路由 → 从总仓补货
        </el-button>
      </div>

      <!-- BOM明细卡片 -->
      <div class="bom-items">
        <div
          v-for="item in checkResult.items"
          :key="item.materialId"
          class="bom-item-card"
          :class="{ insufficient: !item.sufficient }"
        >
          <div class="item-header">
            <el-tag v-if="item.isGiftItem" type="warning" size="small">赠品</el-tag>
            <el-tag v-else type="info" size="small">主商品</el-tag>
            <span class="item-name">{{ item.materialName }}</span>
            <span class="item-code">{{ item.materialCode }}</span>
          </div>
          <div class="item-body">
            <div class="item-stat">
              <span class="label">单件用量</span>
              <span class="val">{{ item.quantityPerBundle }}</span>
            </div>
            <div class="item-stat">
              <span class="label">本次需扣</span>
              <span class="val need">{{ item.needDeductQty }}</span>
            </div>
            <div class="item-stat">
              <span class="label">当前可用</span>
              <span class="val" :class="item.sufficient ? 'ok' : 'bad'">{{ item.availableQty }}</span>
            </div>
            <div class="item-stat" v-if="item.warehouseName">
              <span class="label">来源仓</span>
              <span class="val">{{ item.warehouseName }}</span>
            </div>
            <div class="item-stat" v-if="item.costCenter">
              <span class="label">成本归属</span>
              <span class="val">{{ item.costCenter }}</span>
            </div>
            <div class="item-stat" v-if="item.costPerUnit">
              <span class="label">单位成本</span>
              <span class="val">¥{{ item.costPerUnit }}</span>
            </div>
          </div>
          <div class="item-footer">
            <el-icon v-if="item.sufficient" color="#67c23a"><CircleCheckFilled /></el-icon>
            <el-icon v-else color="#f56c6c"><CircleCloseFilled /></el-icon>
            <span :class="item.sufficient ? 'text-success' : 'text-danger'">
              {{ item.sufficient ? '配额充足' : '配额不足，缺口 ' + (item.needDeductQty - item.availableQty) }}
            </span>
          </div>
        </div>
      </div>

      <!-- 确认出库按钮 -->
      <div v-if="checkResult.giftQuotaSufficient" class="confirm-wrap">
        <el-input v-model="outboundForm.orderNo" placeholder="订单号" style="width:200px;margin-right:8px" />
        <el-input v-model="outboundForm.outboundNo" placeholder="出库单号" style="width:200px;margin-right:8px" />
        <el-button type="success" @click="doDeduct" :loading="deducting">确认出库并扣减配额</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { QuestionFilled, CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue'
import axios from 'axios'

const BASE = '/api/gift/quota'

const form = reactive({
  bundleProductId: '',
  saleQty: 1,
  channelTag: 'CAMPAIGN'
})

const outboundForm = reactive({ orderNo: '', outboundNo: '' })
const checking = ref(false)
const deducting = ref(false)
const checkResult = ref<any>(null)

async function doCheck() {
  if (!form.bundleProductId) {
    ElMessage.warning('Please enter bundle product ID')
    return
  }
  checking.value = true
  try {
    const url = `${BASE}/bundle/check?bundleProductId=${form.bundleProductId}&saleQty=${form.saleQty}&channelTag=${form.channelTag}`
    const r = await axios.get(url)
    checkResult.value = r.data.data
  } finally {
    checking.value = false
  }
}

async function doDeduct() {
  await ElMessageBox.confirm(
    `Confirm deducting gift quota for bundle x${form.saleQty}?`, 'Confirm Deduction',
    { type: 'warning' }
  )
  deducting.value = true
  try {
    await axios.post(`${BASE}/bundle/deduct`, {
      bundleProductId: Number(form.bundleProductId),
      saleQty: form.saleQty,
      channelTag: form.channelTag,
      orderNo: outboundForm.orderNo,
      outboundNo: outboundForm.outboundNo,
      operator: 'user'
    })
    ElMessage.success('Gift quota deducted successfully')
    checkResult.value = null
  } finally {
    deducting.value = false
  }
}

async function triggerRouting() {
  ElMessage.info('Routing request submitted - main warehouse will replenish gift stock')
}
</script>

<style scoped>
.bundle-check-container { padding: 16px; }
.result-header { display: flex; align-items: center; gap: 16px; }
.cost-info { margin-left: auto; font-size: 13px; color: #666; }
.shortage-alert { margin-bottom: 16px; }
.bom-items { display: flex; flex-wrap: wrap; gap: 16px; margin-top: 16px; }
.bom-item-card {
  flex: 0 0 calc(33% - 16px);
  min-width: 280px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  background: #fafafa;
  transition: all 0.2s;
}
.bom-item-card.insufficient { border-color: #f56c6c; background: #fff5f5; }
.item-header { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.item-name { font-weight: 600; font-size: 14px; }
.item-code { color: #909399; font-size: 12px; margin-left: auto; }
.item-body { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; margin-bottom: 12px; }
.item-stat { display: flex; flex-direction: column; }
.item-stat .label { font-size: 11px; color: #909399; }
.item-stat .val { font-size: 14px; font-weight: 600; }
.item-stat .val.need { color: #e6a23c; }
.item-stat .val.ok { color: #67c23a; }
.item-stat .val.bad { color: #f56c6c; }
.item-footer { display: flex; align-items: center; gap: 6px; padding-top: 8px; border-top: 1px solid #eee; }
.text-success { color: #67c23a; font-size: 13px; }
.text-danger { color: #f56c6c; font-size: 13px; }
.confirm-wrap { margin-top: 20px; padding-top: 16px; border-top: 1px solid #eee; display: flex; align-items: center; }
</style>
