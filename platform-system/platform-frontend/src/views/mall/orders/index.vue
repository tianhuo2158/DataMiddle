<template>
  <div class="mall-orders">
    <el-card>
      <template #header>
        <div class="orders-header">
          <span>My Orders</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="All" name="all" />
        <el-tab-pane label="Pending Payment" name="PENDING" />
        <el-tab-pane label="Paid" name="PAID" />
        <el-tab-pane label="Shipped" name="SHIPPED" />
        <el-tab-pane label="Completed" name="COMPLETED" />
        <el-tab-pane label="Cancelled" name="CANCELLED" />
      </el-tabs>

      <el-empty v-if="orders.length === 0" description="No orders found" />

      <div v-else class="orders-list">
        <div v-for="order in orders" :key="order.id" class="order-card">
          <div class="order-header">
            <span class="order-no">Order: {{ order.orderNo }}</span>
            <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
          </div>

          <div class="order-info">
            <div class="info-row">
              <span class="label">Receiver:</span>
              <span>{{ order.receiverName }} - {{ order.receiverPhone }}</span>
            </div>
            <div class="info-row">
              <span class="label">Address:</span>
              <span>{{ order.receiverAddress }}</span>
            </div>
            <div class="info-row">
              <span class="label">Order Time:</span>
              <span>{{ order.createTime }}</span>
            </div>
            <div v-if="order.payTime" class="info-row">
              <span class="label">Pay Time:</span>
              <span>{{ order.payTime }}</span>
            </div>
          </div>

          <div class="order-amount">
            <div class="amount-row">
              <span>Total Amount:</span>
              <span class="amount">¥{{ order.totalAmount }}</span>
            </div>
            <div v-if="order.memberDiscount && order.memberDiscount > 0" class="amount-row discount">
              <span>Member Discount:</span>
              <span>-¥{{ order.memberDiscount }}</span>
            </div>
            <div v-if="order.couponDiscount && order.couponDiscount > 0" class="amount-row discount">
              <span>Coupon Discount:</span>
              <span>-¥{{ order.couponDiscount }}</span>
            </div>
            <div v-if="order.pointsDiscount && order.pointsDiscount > 0" class="amount-row discount">
              <span>Points Discount:</span>
              <span>-¥{{ order.pointsDiscount }}</span>
            </div>
            <div class="amount-row final">
              <span>Pay Amount:</span>
              <span class="pay-amount">¥{{ order.payAmount }}</span>
            </div>
          </div>

          <div class="order-actions">
            <el-button size="small" @click="handleViewDetail(order)">
              View Detail
            </el-button>
            <el-button
              v-if="order.status === 'PENDING'"
              type="primary"
              size="small"
              @click="handlePay(order)"
            >
              Pay Now
            </el-button>
            <el-button
              v-if="order.status === 'PENDING' || order.status === 'PAID'"
              type="danger"
              size="small"
              @click="handleCancel(order)"
            >
              Cancel
            </el-button>
            <el-button
              v-if="order.status === 'SHIPPED'"
              type="success"
              size="small"
              @click="handleComplete(order)"
            >
              Confirm Receipt
            </el-button>
          </div>
        </div>
      </div>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadOrders"
        @current-change="loadOrders"
        style="margin-top: 20px; justify-content: center;"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getOrderPage,
  cancelOrder,
  confirmPay,
  completeOrder
} from '@/api/mall'
import type { MallOrder } from '@/types'

// Active Tab
const activeTab = ref('all')

// Orders
const orders = ref<MallOrder[]>([])

// Pagination
const pagination = ref({
  current: 1,
  size: 10,
  total: 0
})

// Load Orders
const loadOrders = async () => {
  try {
    const res = await getOrderPage({
      current: pagination.value.current,
      size: pagination.value.size,
      status: activeTab.value === 'all' ? undefined : activeTab.value
    })
    if (res.code === 200 && res.data) {
      orders.value = res.data.records
      pagination.value.total = res.data.total
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to load orders')
  }
}

// Tab Change
const handleTabChange = () => {
  pagination.value.current = 1
  loadOrders()
}

// View Detail
const handleViewDetail = (order: MallOrder) => {
  ElMessage.info(`View detail for order: ${order.orderNo} (Feature coming soon)`)
}

// Pay
const handlePay = async (order: MallOrder) => {
  try {
    await ElMessageBox.confirm('Confirm payment?', 'Payment', {
      type: 'info',
      confirmButtonText: 'Pay',
      cancelButtonText: 'Cancel'
    })

    const res = await confirmPay(order.orderNo)
    if (res.code === 200) {
      ElMessage.success('Payment successful!')
      loadOrders()
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || 'Payment failed')
    }
  }
}

// Cancel
const handleCancel = async (order: MallOrder) => {
  try {
    const { value } = await ElMessageBox.prompt('Cancel reason (optional)', 'Cancel Order', {
      confirmButtonText: 'Confirm',
      cancelButtonText: 'Cancel',
      inputPattern: /.*/
    })

    const res = await cancelOrder(order.orderNo, value || undefined)
    if (res.code === 200) {
      ElMessage.success('Order cancelled')
      loadOrders()
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || 'Failed to cancel order')
    }
  }
}

// Complete
const handleComplete = async (order: MallOrder) => {
  try {
    await ElMessageBox.confirm('Confirm receipt?', 'Confirm', {
      type: 'success'
    })

    const res = await completeOrder(order.orderNo)
    if (res.code === 200) {
      ElMessage.success('Order completed! You earned points.')
      loadOrders()
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || 'Failed to complete order')
    }
  }
}

// Status Helpers
const getStatusType = (status: string) => {
  const types: Record<string, any> = {
    PENDING: 'warning',
    PAID: 'primary',
    SHIPPED: 'info',
    COMPLETED: 'success',
    CANCELLED: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status: string) => {
  const texts: Record<string, string> = {
    PENDING: 'Pending Payment',
    PAID: 'Paid',
    SHIPPED: 'Shipped',
    COMPLETED: 'Completed',
    CANCELLED: 'Cancelled'
  }
  return texts[status] || status
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.mall-orders {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.orders-header {
  font-size: 18px;
  font-weight: 600;
}

.orders-list {
  margin-top: 20px;
}

.order-card {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.order-no {
  font-size: 16px;
  font-weight: 600;
}

.order-info {
  margin-bottom: 16px;
}

.info-row {
  display: flex;
  margin-bottom: 8px;
  font-size: 14px;
}

.info-row .label {
  font-weight: 600;
  color: #595959;
  min-width: 100px;
}

.order-amount {
  background: #f5f5f5;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
}

.amount-row:last-child {
  margin-bottom: 0;
}

.amount-row.discount {
  color: #52c41a;
}

.amount-row.final {
  font-size: 18px;
  font-weight: 700;
  padding-top: 8px;
  border-top: 1px solid #d9d9d9;
  margin-top: 8px;
}

.pay-amount {
  color: #ff4d4f;
}

.order-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}
</style>
