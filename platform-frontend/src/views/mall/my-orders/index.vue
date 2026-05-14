<template>
  <div class="orders-container">
    <div class="orders-header">
      <h2 class="orders-title">我的订单</h2>
    </div>

    <!-- 状态筛选 tabs -->
    <el-tabs v-model="activeStatus" @tab-change="handleTabChange" class="status-tabs">
      <el-tab-pane label="全部" name="" />
      <el-tab-pane label="待支付" name="PENDING" />
      <el-tab-pane label="待发货" name="PAID" />
      <el-tab-pane label="已发货" name="SHIPPED" />
      <el-tab-pane label="已完成" name="COMPLETED" />
      <el-tab-pane label="已取消" name="CANCELLED" />
    </el-tabs>

    <!-- 订单列表 -->
    <div v-loading="loading">
      <div v-if="orderList.length === 0 && !loading" class="empty-orders">
        <el-empty :description="activeStatus ? '该状态下暂无订单' : '暂无订单记录'" />
      </div>

      <div class="order-card" v-for="order in orderList" :key="order.id">
        <!-- 卡片头 -->
        <div class="order-card-header">
          <div class="order-meta">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <span class="order-time">{{ formatTime(order.createTime) }}</span>
          </div>
          <el-tag :type="getStatusType(order.status)" size="small">
            {{ getStatusLabel(order.status) }}
          </el-tag>
        </div>

        <!-- 商品列表 -->
        <div class="order-items">
          <div
            class="order-item"
            v-for="item in (order.orderItems || [])"
            :key="item.id"
          >
            <img
              :src="item.productImage || '/placeholder-product.png'"
              class="item-img"
              @error="(e) => ((e.target as HTMLImageElement).src = '/placeholder-product.png')"
            />
            <div class="item-info">
              <div class="item-name">{{ item.productName || '商品' }}</div>
              <div class="item-spec" v-if="item.specification">{{ item.specification }}</div>
            </div>
            <div class="item-price-qty">
              <span>¥{{ formatPrice(item.productPrice) }}</span>
              <span class="qty">× {{ item.quantity }}</span>
            </div>
          </div>
          <!-- 没有明细时显示简要信息 -->
          <div v-if="!order.orderItems || order.orderItems.length === 0" class="order-brief">
            <span>共 {{ order.itemCount || '?' }} 件商品</span>
          </div>
        </div>

        <!-- 卡片底：金额 + 操作 -->
        <div class="order-card-footer">
          <div class="order-amount">
            <span class="amount-label">实付金额：</span>
            <span class="amount-value">¥{{ formatPrice(order.payAmount || order.totalAmount) }}</span>
          </div>
          <div class="order-actions">
            <!-- 待支付 -->
            <template v-if="order.status === 'PENDING'">
              <el-button type="primary" size="small" @click="handlePay(order)">立即支付</el-button>
              <el-button size="small" @click="handleCancel(order)">取消订单</el-button>
            </template>
            <!-- 待发货（已支付） -->
            <template v-if="order.status === 'PAID'">
              <el-button size="small" @click="handleUrge(order)">催发货</el-button>
            </template>
            <!-- 已发货 -->
            <template v-if="order.status === 'SHIPPED'">
              <el-button type="success" size="small" @click="handleReceive(order)">确认收货</el-button>
              <el-button size="small" @click="handleTrack(order)">查看物流</el-button>
            </template>
            <!-- 已完成 -->
            <template v-if="order.status === 'COMPLETED'">
              <el-button size="small" @click="handleAfterSale(order)">申请售后</el-button>
            </template>
            <!-- 详情按钮（所有状态都有） -->
            <el-button link size="small" @click="handleDetail(order)">订单详情</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadOrders"
      />
    </div>

    <!-- 物流弹窗 -->
    <el-dialog v-model="showTrackDialog" title="物流信息" width="420px">
      <div v-if="trackOrder">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="物流公司">
            {{ trackOrder.logisticsCompany || '暂未填写' }}
          </el-descriptions-item>
          <el-descriptions-item label="快递单号">
            {{ trackOrder.logisticsNo || '暂未填写' }}
          </el-descriptions-item>
          <el-descriptions-item label="发货时间">
            {{ formatTime(trackOrder.shipTime) || '暂未发货' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="showDetailDialog" title="订单详情" width="600px">
      <div v-if="detailOrder" v-loading="detailLoading">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号" :span="2">{{ detailOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(detailOrder.status)">{{ getStatusLabel(detailOrder.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ formatTime(detailOrder.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ detailOrder.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ detailOrder.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">
            {{ detailOrder.receiverProvince }}{{ detailOrder.receiverCity }}{{ detailOrder.receiverDistrict }}{{ detailOrder.receiverAddress }}
          </el-descriptions-item>
          <el-descriptions-item label="商品金额">¥{{ formatPrice(detailOrder.totalAmount) }}</el-descriptions-item>
          <el-descriptions-item label="优惠金额">-¥{{ formatPrice(detailOrder.discountAmount) }}</el-descriptions-item>
          <el-descriptions-item label="积分抵扣">-¥{{ formatPrice(detailOrder.pointsDiscountAmount) }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">
            <span style="color:#f56c6c;font-weight:600">¥{{ formatPrice(detailOrder.payAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ detailOrder.remark || '无' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 商品明细 -->
        <div style="margin-top:16px">
          <div style="font-weight:600;margin-bottom:8px;color:#333">商品明细</div>
          <div
            class="detail-item"
            v-for="item in (detailOrder.orderItems || [])"
            :key="item.id"
          >
            <img :src="item.productImage || '/placeholder-product.png'" class="detail-img" />
            <div class="detail-info">
              <div>{{ item.productName }}</div>
              <div style="color:#999;font-size:12px">{{ item.specification }}</div>
            </div>
            <div style="color:#f56c6c;white-space:nowrap">
              ¥{{ formatPrice(item.productPrice) }} × {{ item.quantity }}
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../../api/request'

const loading = ref(false)
const detailLoading = ref(false)
const activeStatus = ref('')
const orderList = ref<any[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const showTrackDialog = ref(false)
const showDetailDialog = ref(false)
const trackOrder = ref<any>(null)
const detailOrder = ref<any>(null)

const formatPrice = (val: any) => {
  const n = parseFloat(val || 0)
  return isNaN(n) ? '0.00' : n.toFixed(2)
}

const formatTime = (t: string) => {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 19)
}

const getStatusLabel = (s: string) => {
  const map: Record<string, string> = {
    PENDING: '待支付', PAID: '待发货', SHIPPED: '已发货',
    COMPLETED: '已完成', CANCELLED: '已取消'
  }
  return map[s] || s
}

const getStatusType = (s: string) => {
  const map: Record<string, string> = {
    PENDING: 'warning', PAID: 'primary', SHIPPED: 'success',
    COMPLETED: '', CANCELLED: 'info'
  }
  return (map[s] || 'info') as any
}

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/mall/order/page',
      method: 'get',
      params: {
        current: currentPage.value,
        size: pageSize.value,
        status: activeStatus.value || undefined
      }
    })
    const page = res.data || {}
    orderList.value = page.records || []
    total.value = page.total || 0
  } catch (e: any) {
    ElMessage.error('加载订单失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = (name: string) => {
  activeStatus.value = name
  currentPage.value = 1
  loadOrders()
}

// 立即支付（模拟）
const handlePay = async (order: any) => {
  await ElMessageBox.confirm(`确认支付订单 ${order.orderNo}？（模拟支付）`, '支付确认', { type: 'info' })
  try {
    await request({ url: `/mall/order/confirm-pay/${order.orderNo}`, method: 'put' })
    ElMessage.success('支付成功！')
    loadOrders()
  } catch (e: any) {
    ElMessage.error('支付失败：' + (e?.message || ''))
  }
}

// 取消订单
const handleCancel = async (order: any) => {
  const { value: reason } = await ElMessageBox.prompt('请输入取消原因（选填）', '取消订单', {
    inputPlaceholder: '取消原因',
    confirmButtonText: '确认取消',
    cancelButtonText: '返回',
    type: 'warning'
  })
  try {
    await request({
      url: `/mall/order/cancel/${order.orderNo}`,
      method: 'put',
      params: { cancelReason: reason || '' }
    })
    ElMessage.success('订单已取消')
    loadOrders()
  } catch (e: any) {
    ElMessage.error('取消失败：' + (e?.message || ''))
  }
}

// 确认收货
const handleReceive = async (order: any) => {
  await ElMessageBox.confirm('确认已收到货物？', '确认收货', { type: 'success' })
  try {
    await request({ url: `/mall/order/${order.orderNo}/receive`, method: 'post' })
    ElMessage.success('确认收货成功，积分已到账！')
    loadOrders()
  } catch (e: any) {
    ElMessage.error('操作失败：' + (e?.message || ''))
  }
}

// 催发货
const handleUrge = async (order: any) => {
  try {
    await request({ url: `/mall/order/${order.orderNo}/urge`, method: 'post' })
    ElMessage.success('催货通知已发送')
  } catch (e: any) {
    ElMessage.error('操作失败：' + (e?.message || ''))
  }
}

// 查看物流
const handleTrack = (order: any) => {
  trackOrder.value = order
  showTrackDialog.value = true
}

// 申请售后
const handleAfterSale = (order: any) => {
  ElMessage.info('售后申请功能开发中，请联系客服')
}

// 订单详情
const handleDetail = async (order: any) => {
  showDetailDialog.value = true
  detailLoading.value = true
  detailOrder.value = null
  try {
    const res = await request({ url: `/mall/order/detail/${order.orderNo}`, method: 'get' })
    detailOrder.value = res.data
  } catch {
    detailOrder.value = order
  } finally {
    detailLoading.value = false
  }
}

onMounted(loadOrders)
</script>

<style scoped>
.orders-container {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.orders-header { margin-bottom: 16px; }
.orders-title { font-size: 20px; font-weight: 700; color: #1a2a4a; margin: 0; }

.status-tabs { margin-bottom: 16px; }

.empty-orders { padding: 60px 0; text-align: center; }

.order-card {
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.07);
  margin-bottom: 16px;
  overflow: hidden;
}

.order-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-bottom: 1px solid #eee;
}

.order-meta { display: flex; align-items: center; gap: 16px; }
.order-no { font-size: 13px; color: #333; font-weight: 500; }
.order-time { font-size: 12px; color: #999; }

.order-items { padding: 12px 16px; }

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
}

.order-item:last-child { border-bottom: none; }

.item-img {
  width: 56px;
  height: 56px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #eee;
  flex-shrink: 0;
}

.item-info { flex: 1; min-width: 0; }
.item-name { font-size: 14px; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.item-spec { font-size: 12px; color: #999; margin-top: 2px; }

.item-price-qty {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #555;
  white-space: nowrap;
}

.qty { color: #999; }

.order-brief { font-size: 13px; color: #999; padding: 8px 0; }

.order-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-top: 1px solid #f0f0f0;
}

.amount-label { font-size: 13px; color: #666; }
.amount-value { font-size: 18px; font-weight: 700; color: #f56c6c; }

.order-actions { display: flex; align-items: center; gap: 8px; }

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}
.detail-item:last-child { border-bottom: none; }
.detail-img {
  width: 48px;
  height: 48px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #eee;
  flex-shrink: 0;
}
.detail-info { flex: 1; font-size: 13px; color: #333; }
</style>
