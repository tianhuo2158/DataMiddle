<template>
  <div class="cart-container">
    <!-- 顶部 -->
    <div class="cart-header">
      <h2 class="cart-title">购物车</h2>
      <el-tag v-if="cartList.length" type="info" size="small">共 {{ cartList.length }} 件商品</el-tag>
    </div>

    <!-- 空购物车 -->
    <div v-if="!loading && cartList.length === 0" class="empty-cart">
      <el-empty description="购物车是空的，快去选购吧~">
        <el-button type="primary" @click="$router.push('/mall/product')">去选购</el-button>
      </el-empty>
    </div>

    <!-- 购物车列表 -->
    <div v-else class="cart-content">
      <el-card class="cart-list-card" v-loading="loading">
        <!-- 表头 -->
        <div class="cart-list-header">
          <el-checkbox v-model="allSelected" :indeterminate="isIndeterminate" @change="handleSelectAll">
            全选
          </el-checkbox>
          <span class="header-product">商品信息</span>
          <span class="header-price">单价</span>
          <span class="header-qty">数量</span>
          <span class="header-subtotal">小计</span>
          <span class="header-action">操作</span>
        </div>

        <!-- 购物车条目 -->
        <div class="cart-item" v-for="item in cartList" :key="item.id">
          <el-checkbox
            :model-value="item.selected === 1"
            @change="(val) => handleSelectOne(item, val)"
          />
          <div class="item-product">
            <img
              :src="item.productImage || '/placeholder-product.png'"
              class="item-img"
              @error="(e) => ((e.target as HTMLImageElement).src = '/placeholder-product.png')"
            />
            <div class="item-info">
              <div class="item-name">{{ item.productName || '商品' + item.productId }}</div>
              <div class="item-spec" v-if="item.specification">{{ item.specification }}</div>
            </div>
          </div>
          <div class="item-price">¥{{ formatPrice(item.price) }}</div>
          <div class="item-qty">
            <el-input-number
              :model-value="item.quantity"
              :min="1"
              :max="99"
              size="small"
              controls-position="right"
              @change="(val) => handleQtyChange(item, val)"
            />
          </div>
          <div class="item-subtotal">
            ¥{{ formatPrice((item.price || 0) * item.quantity) }}
          </div>
          <div class="item-action">
            <el-button type="danger" link @click="handleDelete(item)">删除</el-button>
          </div>
        </div>
      </el-card>

      <!-- 结算栏 -->
      <div class="cart-footer">
        <div class="footer-left">
          <el-checkbox v-model="allSelected" :indeterminate="isIndeterminate" @change="handleSelectAll">
            全选
          </el-checkbox>
          <el-button type="danger" link @click="handleBatchDelete" :disabled="selectedCount === 0">
            删除选中 ({{ selectedCount }})
          </el-button>
          <el-button link @click="handleClearCart" class="clear-btn">清空购物车</el-button>
        </div>
        <div class="footer-right">
          <div class="selected-info">
            已选 <span class="highlight">{{ selectedCount }}</span> 件商品
          </div>
          <div class="total-price">
            合计：<span class="total-amount">¥{{ totalPrice }}</span>
          </div>
          <el-button
            type="primary"
            size="large"
            class="checkout-btn"
            :disabled="selectedCount === 0"
            @click="handleCheckout"
          >
            去结算 ({{ selectedCount }})
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getCartList,
  updateQuantity,
  deleteCartItem,
  clearCart,
  selectItems
} from '../../../api/mall/cart'

const router = useRouter()
const loading = ref(false)
const cartList = ref<any[]>([])

// 加载购物车
const loadCart = async () => {
  loading.value = true
  try {
    const res = await getCartList()
    cartList.value = res.data || []
  } catch (e) {
    ElMessage.error('加载购物车失败')
  } finally {
    loading.value = false
  }
}

// 格式化价格
const formatPrice = (val: any) => {
  const n = parseFloat(val || 0)
  return isNaN(n) ? '0.00' : n.toFixed(2)
}

// 全选状态
const allSelected = computed({
  get: () => cartList.value.length > 0 && cartList.value.every(i => i.selected === 1),
  set: () => {}
})

const isIndeterminate = computed(() => {
  const sel = cartList.value.filter(i => i.selected === 1).length
  return sel > 0 && sel < cartList.value.length
})

const selectedCount = computed(() => cartList.value.filter(i => i.selected === 1).length)

const totalPrice = computed(() => {
  const total = cartList.value
    .filter(i => i.selected === 1)
    .reduce((sum, i) => sum + (i.price || 0) * i.quantity, 0)
  return total.toFixed(2)
})

// 全选/取消全选
const handleSelectAll = async (val: boolean) => {
  await selectItems(null, val ? 1 : 0)
  cartList.value.forEach(i => (i.selected = val ? 1 : 0))
}

// 单选
const handleSelectOne = async (item: any, val: boolean) => {
  item.selected = val ? 1 : 0
  await selectItems([item.id], val ? 1 : 0)
}

// 修改数量
const handleQtyChange = async (item: any, val: number) => {
  if (!val || val < 1) return
  try {
    await updateQuantity(item.id, val)
    item.quantity = val
  } catch (e) {
    ElMessage.error('更新数量失败')
  }
}

// 删除单个
const handleDelete = async (item: any) => {
  await ElMessageBox.confirm('确认删除该商品？', '提示', { type: 'warning' })
  await deleteCartItem(item.id)
  ElMessage.success('已删除')
  cartList.value = cartList.value.filter(i => i.id !== item.id)
}

// 批量删除选中
const handleBatchDelete = async () => {
  const selected = cartList.value.filter(i => i.selected === 1)
  if (!selected.length) return
  await ElMessageBox.confirm(`确认删除选中的 ${selected.length} 件商品？`, '提示', { type: 'warning' })
  for (const item of selected) {
    await deleteCartItem(item.id)
  }
  cartList.value = cartList.value.filter(i => i.selected !== 1)
  ElMessage.success('批量删除成功')
}

// 清空购物车
const handleClearCart = async () => {
  if (!cartList.value.length) return
  await ElMessageBox.confirm('确认清空购物车？', '提示', { type: 'warning' })
  await clearCart()
  cartList.value = []
  ElMessage.success('购物车已清空')
}

// 去结算
const handleCheckout = () => {
  const selectedItems = cartList.value.filter(i => i.selected === 1)
  if (!selectedItems.length) {
    ElMessage.warning('请先选择商品')
    return
  }
  const ids = selectedItems.map(i => i.id).join(',')
  router.push({ path: '/mall/checkout', query: { cartItemIds: ids } })
}

onMounted(loadCart)
</script>

<style scoped>
.cart-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.cart-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.cart-title {
  font-size: 20px;
  font-weight: 700;
  color: #1a2a4a;
  margin: 0;
}

.empty-cart {
  padding: 60px 0;
  text-align: center;
}

.cart-list-card {
  margin-bottom: 16px;
}

.cart-list-header {
  display: grid;
  grid-template-columns: 32px 1fr 100px 130px 100px 80px;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 6px;
  font-size: 13px;
  color: #666;
  margin-bottom: 8px;
  gap: 8px;
}

.cart-item {
  display: grid;
  grid-template-columns: 32px 1fr 100px 130px 100px 80px;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  gap: 8px;
  transition: background 0.2s;
}

.cart-item:hover { background: #fafafa; }
.cart-item:last-child { border-bottom: none; }

.item-product {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.item-img {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #eee;
  flex-shrink: 0;
}

.item-name {
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 200px;
}

.item-spec {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.item-price { font-size: 14px; color: #666; text-align: center; }

.item-subtotal {
  font-size: 15px;
  font-weight: 600;
  color: #f56c6c;
  text-align: center;
}

.item-action { text-align: center; }

.cart-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  position: sticky;
  bottom: 16px;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.clear-btn { color: #999; }

.footer-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.selected-info { font-size: 14px; color: #666; }
.highlight { color: #409eff; font-weight: 600; }

.total-price { font-size: 15px; color: #333; }
.total-amount {
  font-size: 22px;
  font-weight: 700;
  color: #f56c6c;
}

.checkout-btn {
  min-width: 140px;
  font-size: 15px;
}
</style>
