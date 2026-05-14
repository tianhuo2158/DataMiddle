<template>
  <div class="checkout-container">
    <div class="checkout-header">
      <el-button link @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回购物车
      </el-button>
      <h2 class="checkout-title">确认订单</h2>
    </div>

    <div class="checkout-body" v-loading="loading">
      <!-- 左侧：地址 + 商品 + 备注 -->
      <div class="checkout-left">
        <!-- 收货地址 -->
        <el-card class="section-card">
          <template #header>
            <div class="section-header">
              <span>收货地址</span>
              <el-button type="primary" link @click="showAddressDialog = true">
                + 新增地址
              </el-button>
            </div>
          </template>

          <div v-if="addressList.length === 0" class="no-address">
            <el-empty description="暂无收货地址" :image-size="60">
              <el-button type="primary" size="small" @click="showAddressDialog = true">立即添加</el-button>
            </el-empty>
          </div>

          <div v-else class="address-list">
            <div
              v-for="addr in addressList"
              :key="addr.id"
              class="address-item"
              :class="{ selected: selectedAddressId === addr.id }"
              @click="selectedAddressId = addr.id"
            >
              <el-radio :model-value="selectedAddressId" :label="addr.id" @click.prevent />
              <div class="addr-detail">
                <div class="addr-name-phone">
                  <span class="addr-name">{{ addr.receiverName }}</span>
                  <span class="addr-phone">{{ addr.receiverPhone }}</span>
                  <el-tag v-if="addr.isDefault === 1" size="small" type="danger">默认</el-tag>
                </div>
                <div class="addr-text">
                  {{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detailAddress }}
                </div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 商品清单 -->
        <el-card class="section-card">
          <template #header><span>商品清单</span></template>
          <div class="order-items">
            <div class="order-item" v-for="item in orderItems" :key="item.id">
              <img
                :src="item.productImage || '/placeholder-product.png'"
                class="item-img"
                @error="(e) => ((e.target as HTMLImageElement).src = '/placeholder-product.png')"
              />
              <div class="item-info">
                <div class="item-name">{{ item.productName || '商品' + item.productId }}</div>
                <div class="item-spec" v-if="item.specification">{{ item.specification }}</div>
              </div>
              <div class="item-price-qty">
                <span class="price">¥{{ formatPrice(item.price) }}</span>
                <span class="qty">× {{ item.quantity }}</span>
              </div>
              <div class="item-subtotal">¥{{ formatPrice((item.price || 0) * item.quantity) }}</div>
            </div>
          </div>
        </el-card>

        <!-- 备注 -->
        <el-card class="section-card">
          <template #header><span>订单备注</span></template>
          <el-input
            v-model="remark"
            type="textarea"
            :rows="3"
            placeholder="选填，给商家的备注信息"
            maxlength="200"
            show-word-limit
          />
        </el-card>
      </div>

      <!-- 右侧：优惠 + 积分 + 价格汇总 -->
      <div class="checkout-right">
        <!-- 优惠券 -->
        <el-card class="section-card">
          <template #header><span>优惠券</span></template>
          <el-select
            v-model="selectedCouponId"
            placeholder="不使用优惠券"
            clearable
            style="width:100%"
            @change="calcTotal"
          >
            <el-option :value="null" label="不使用优惠券" />
            <el-option
              v-for="c in availableCoupons"
              :key="c.id"
              :label="couponLabel(c)"
              :value="c.id"
            />
          </el-select>
          <div v-if="selectedCouponId" class="coupon-discount">
            减免：<span style="color:#f56c6c">-¥{{ couponDiscount.toFixed(2) }}</span>
          </div>
        </el-card>

        <!-- 积分抵扣 -->
        <el-card class="section-card">
          <template #header>
            <div class="section-header">
              <span>积分抵扣</span>
              <el-tag v-if="availablePoints > 0" type="success" size="small">
                可用积分：{{ availablePoints }}
              </el-tag>
            </div>
          </template>
          <div v-if="availablePoints > 0">
            <el-switch v-model="usePointsSwitch" @change="calcTotal" />
            <span class="points-text">
              使用全部积分（{{ availablePoints }} 积分 = -¥{{ pointsDiscount.toFixed(2) }}）
            </span>
          </div>
          <div v-else class="no-points">暂无可用积分</div>
        </el-card>

        <!-- 价格汇总 -->
        <el-card class="section-card summary-card">
          <div class="price-row">
            <span>商品小计</span>
            <span>¥{{ subtotal.toFixed(2) }}</span>
          </div>
          <div class="price-row" v-if="couponDiscount > 0">
            <span>优惠券减免</span>
            <span style="color:#f56c6c">-¥{{ couponDiscount.toFixed(2) }}</span>
          </div>
          <div class="price-row" v-if="pointsDiscount > 0">
            <span>积分抵扣</span>
            <span style="color:#f56c6c">-¥{{ pointsDiscount.toFixed(2) }}</span>
          </div>
          <div class="price-row freight">
            <span>运费</span>
            <span style="color:#52c41a">免运费</span>
          </div>
          <el-divider style="margin:12px 0" />
          <div class="price-row total">
            <span>应付金额</span>
            <span class="total-amount">¥{{ finalAmount.toFixed(2) }}</span>
          </div>
        </el-card>

        <el-button
          type="primary"
          size="large"
          class="submit-btn"
          :loading="submitting"
          :disabled="!selectedAddressId || orderItems.length === 0"
          @click="handleSubmit"
        >
          提交订单
        </el-button>
      </div>
    </div>

    <!-- 新增地址弹窗 -->
    <el-dialog v-model="showAddressDialog" title="新增收货地址" width="480px" :close-on-click-modal="false">
      <el-form :model="addressForm" :rules="addressRules" ref="addrFormRef" label-width="80px">
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="addressForm.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="receiverPhone">
          <el-input v-model="addressForm.receiverPhone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="省市区" prop="province">
          <div style="display:flex;gap:8px">
            <el-input v-model="addressForm.province" placeholder="省" style="width:30%" />
            <el-input v-model="addressForm.city" placeholder="市" style="width:30%" />
            <el-input v-model="addressForm.district" placeholder="区" style="width:30%" />
          </div>
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="addressForm.detailAddress" type="textarea" :rows="2" placeholder="街道、楼号、门牌号等" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addressForm.isDefaultBool" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddressDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveAddress">保存</el-button>
      </template>
    </el-dialog>

    <!-- 提交成功弹窗 -->
    <el-dialog v-model="showSuccessDialog" title="订单提交成功" width="400px" :close-on-click-modal="false">
      <div class="success-content">
        <el-result icon="success" title="订单已提交！" :sub-title="'订单号：' + createdOrderNo">
          <template #extra>
            <el-button type="primary" @click="goToOrders">查看我的订单</el-button>
            <el-button @click="goToSimPay">模拟支付</el-button>
          </template>
        </el-result>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getCartList } from '../../../api/mall/cart'
import request from '../../../api/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const orderItems = ref<any[]>([])
const addressList = ref<any[]>([])
const selectedAddressId = ref<number | null>(null)
const availableCoupons = ref<any[]>([])
const selectedCouponId = ref<number | null>(null)
const availablePoints = ref(0)
const usePointsSwitch = ref(false)
const remark = ref('')
const showAddressDialog = ref(false)
const showSuccessDialog = ref(false)
const createdOrderNo = ref('')

const addrFormRef = ref()
const addressForm = ref({
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefaultBool: false
})
const addressRules = {
  receiverName: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
  receiverPhone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const formatPrice = (val: any) => {
  const n = parseFloat(val || 0)
  return isNaN(n) ? '0.00' : n.toFixed(2)
}

const subtotal = computed(() =>
  orderItems.value.reduce((s, i) => s + (i.price || 0) * i.quantity, 0)
)

const couponDiscount = computed(() => {
  if (!selectedCouponId.value) return 0
  const c = availableCoupons.value.find(c => c.id === selectedCouponId.value)
  if (!c) return 0
  if (c.couponType === 'FIXED') return parseFloat(c.couponAmount || 0)
  if (c.couponType === 'PERCENT') {
    return subtotal.value * (1 - parseFloat(c.couponAmount || 1))
  }
  return parseFloat(c.discountAmount || 0)
})

const pointsDiscount = computed(() => {
  if (!usePointsSwitch.value) return 0
  return Math.min(availablePoints.value / 100, subtotal.value - couponDiscount.value)
})

const finalAmount = computed(() => {
  const v = subtotal.value - couponDiscount.value - pointsDiscount.value
  return Math.max(0, v)
})

const couponLabel = (c: any) => {
  if (c.couponType === 'FIXED') return `满${c.minimumAmount}减${c.couponAmount}`
  if (c.couponType === 'PERCENT') return `${(parseFloat(c.couponAmount) * 10).toFixed(1)}折优惠`
  return `优惠券-${c.couponName}`
}

const calcTotal = () => {}

// 加载结算数据
const loadCheckoutData = async () => {
  loading.value = true
  try {
    const cartItemIds = (route.query.cartItemIds as string)?.split(',').map(Number)
    const allCart = await getCartList()
    const all: any[] = allCart.data || []
    orderItems.value = cartItemIds
      ? all.filter(i => cartItemIds.includes(i.id))
      : all.filter(i => i.selected === 1)

    // 地址
    const addrRes = await request({ url: '/mall/member/address/list', method: 'get' })
    addressList.value = addrRes.data || []
    const defaultAddr = addressList.value.find(a => a.isDefault === 1)
    if (defaultAddr) selectedAddressId.value = defaultAddr.id
    else if (addressList.value.length) selectedAddressId.value = addressList.value[0].id

    // 积分
    const pointsRes = await request({ url: '/mall/member/info', method: 'get' })
    availablePoints.value = pointsRes.data?.availablePoints || 0

    // 优惠券（查询订单可用的）
    try {
      const couponRes = await request({
        url: '/mall/my-coupon/available-for-order',
        method: 'get',
        params: { totalAmount: subtotal.value || 0 }
      })
      availableCoupons.value = couponRes.data || []
    } catch {
      availableCoupons.value = []
    }
  } catch (e: any) {
    ElMessage.error('加载结算数据失败：' + (e?.message || ''))
  } finally {
    loading.value = false
  }
}

// 保存新地址
const handleSaveAddress = async () => {
  await addrFormRef.value.validate()
  const addr = {
    ...addressForm.value,
    isDefault: addressForm.value.isDefaultBool ? 1 : 0
  }
  const res = await request({ url: '/mall/member/address/add', method: 'post', data: addr })
  const newId = res.data
  await loadCheckoutData()
  selectedAddressId.value = newId
  showAddressDialog.value = false
  ElMessage.success('地址已保存')
}

// 提交订单
const handleSubmit = async () => {
  if (!selectedAddressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  const addr = addressList.value.find(a => a.id === selectedAddressId.value)
  if (!addr) {
    ElMessage.error('收货地址信息异常')
    return
  }
  submitting.value = true
  try {
    const cartItemIds = orderItems.value.map(i => i.id)
    const usePoints = usePointsSwitch.value ? availablePoints.value : undefined
    const res = await request({
      url: '/mall/order/create',
      method: 'post',
      data: {
        cartItemIds,
        userCouponId: selectedCouponId.value || undefined,
        usePoints,
        remark: remark.value || undefined,
        addressInfo: {
          receiverName: addr.receiverName,
          receiverPhone: addr.receiverPhone,
          province: addr.province,
          city: addr.city,
          district: addr.district,
          detailAddress: addr.detailAddress
        }
      }
    })
    createdOrderNo.value = res.data?.orderNo || ''
    showSuccessDialog.value = true
  } catch (e: any) {
    ElMessage.error('提交订单失败：' + (e?.message || ''))
  } finally {
    submitting.value = false
  }
}

const goToOrders = () => {
  showSuccessDialog.value = false
  router.push('/mall/my-orders')
}

const goToSimPay = async () => {
  if (!createdOrderNo.value) return
  try {
    await request({ url: `/mall/order/confirm-pay/${createdOrderNo.value}`, method: 'put' })
    ElMessage.success('支付成功！')
    showSuccessDialog.value = false
    router.push('/mall/my-orders')
  } catch (e: any) {
    ElMessage.error('支付失败：' + (e?.message || ''))
  }
}

onMounted(loadCheckoutData)
</script>

<style scoped>
.checkout-container {
  padding: 20px;
  max-width: 1100px;
  margin: 0 auto;
}

.checkout-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.checkout-title {
  font-size: 20px;
  font-weight: 700;
  color: #1a2a4a;
  margin: 0;
}

.checkout-body {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 20px;
  align-items: start;
}

.section-card { margin-bottom: 16px; }

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.address-list { display: flex; flex-direction: column; gap: 10px; }

.address-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  border: 2px solid #eee;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.address-item:hover { border-color: #c6e0ff; background: #f0f7ff; }
.address-item.selected { border-color: #409eff; background: #ecf5ff; }

.addr-name-phone {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.addr-name { font-weight: 600; font-size: 14px; }
.addr-phone { color: #666; font-size: 13px; }
.addr-text { font-size: 13px; color: #555; line-height: 1.5; }

.order-items { display: flex; flex-direction: column; gap: 12px; }

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.order-item:last-child { border-bottom: none; }

.item-img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #eee;
  flex-shrink: 0;
}

.item-info { flex: 1; min-width: 0; }
.item-name { font-size: 14px; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.item-spec { font-size: 12px; color: #999; margin-top: 2px; }

.item-price-qty { display: flex; align-items: center; gap: 8px; font-size: 13px; color: #666; white-space: nowrap; }
.price { color: #333; }

.item-subtotal { font-weight: 600; font-size: 15px; color: #f56c6c; white-space: nowrap; }

.coupon-discount { margin-top: 8px; font-size: 13px; color: #666; }

.points-text { font-size: 13px; color: #555; margin-left: 8px; }
.no-points { font-size: 13px; color: #bbb; }

.summary-card .price-row {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #555;
  margin-bottom: 8px;
}

.summary-card .price-row.total {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-top: 4px;
}

.total-amount {
  font-size: 22px;
  font-weight: 700;
  color: #f56c6c;
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  margin-top: 8px;
}

.no-address { text-align: center; padding: 16px 0; }
</style>
