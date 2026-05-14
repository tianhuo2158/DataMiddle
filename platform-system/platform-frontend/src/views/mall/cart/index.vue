<template>
  <div class="mall-cart">
    <el-card>
      <template #header>
        <div class="cart-header">
          <span>Shopping Cart ({{ cartList.length }} items)</span>
          <el-button v-if="cartList.length > 0" text type="danger" @click="handleClearCart">
            Clear All
          </el-button>
        </div>
      </template>

      <el-empty v-if="cartList.length === 0" description="Your cart is empty">
        <el-button type="primary" @click="$router.push('/mall/home')">
          Start Shopping
        </el-button>
      </el-empty>

      <div v-else>
        <div v-for="item in cartList" :key="item.id" class="cart-item">
          <el-checkbox v-model="item.selected" :true-label="1" :false-label="0" @change="handleSelectChange" />
          
          <div class="item-image">
            <el-image :src="item.productImage || '/placeholder.png'" fit="cover" />
          </div>

          <div class="item-info">
            <div class="item-name">{{ item.productName }}</div>
            <div class="item-spec">{{ item.specification }}</div>
            <div class="item-stock">
              <el-tag v-if="item.stock && item.stock > 0" type="success" size="small">
                Stock: {{ item.stock }}
              </el-tag>
              <el-tag v-else type="danger" size="small">Out of Stock</el-tag>
            </div>
          </div>

          <div class="item-price">¥{{ item.productPrice }}</div>

          <div class="item-quantity">
            <el-input-number
              v-model="item.quantity"
              :min="1"
              :max="item.stock || 999"
              @change="(val) => handleQuantityChange(item, val)"
            />
          </div>

          <div class="item-total">¥{{ (item.productPrice * item.quantity).toFixed(2) }}</div>

          <el-button
            text
            type="danger"
            @click="handleDeleteItem(item)"
          >
            <el-icon><Delete /></el-icon> Remove
          </el-button>
        </div>

        <el-divider />

        <div class="cart-summary">
          <div class="summary-row">
            <span>Selected Items:</span>
            <span class="summary-value">{{ selectedCount }}</span>
          </div>
          <div class="summary-row">
            <span>Subtotal:</span>
            <span class="summary-value">¥{{ subtotal.toFixed(2) }}</span>
          </div>
          <div class="summary-row total">
            <span>Total:</span>
            <span class="summary-value">¥{{ total.toFixed(2) }}</span>
          </div>
        </div>

        <div class="cart-actions">
          <el-checkbox v-model="selectAll" @change="handleSelectAll">Select All</el-checkbox>
          <el-button
            type="primary"
            size="large"
            :disabled="selectedCount === 0"
            @click="handleCheckout"
          >
            Checkout ({{ selectedCount }})
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import {
  getCartList,
  updateCartQuantity,
  deleteCartItem,
  clearCart
} from '@/api/mall'
import type { MallCart } from '@/types'

const router = useRouter()

// Cart List
const cartList = ref<MallCart[]>([])

// Select All
const selectAll = computed({
  get: () => cartList.value.length > 0 && cartList.value.every(item => item.selected === 1),
  set: (val: boolean) => {
    cartList.value.forEach(item => {
      item.selected = val ? 1 : 0
    })
  }
})

// Selected Count
const selectedCount = computed(() => {
  return cartList.value.filter(item => item.selected === 1).length
})

// Subtotal
const subtotal = computed(() => {
  return cartList.value
    .filter(item => item.selected === 1)
    .reduce((sum, item) => sum + item.productPrice * item.quantity, 0)
})

// Total
const total = computed(() => subtotal.value)

// Load Cart
const loadCart = async () => {
  try {
    const res = await getCartList()
    if (res.code === 200 && res.data) {
      cartList.value = res.data
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to load cart')
  }
}

// Select Change
const handleSelectChange = () => {
  // Update select state (handled by v-model)
}

// Select All
const handleSelectAll = () => {
  // Handled by computed property
}

// Quantity Change
const handleQuantityChange = async (item: MallCart, quantity: number) => {
  if (!item.id) return

  try {
    const res = await updateCartQuantity(item.id, quantity)
    if (res.code === 200) {
      ElMessage.success('Quantity updated')
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to update quantity')
    loadCart() // Reload to restore original quantity
  }
}

// Delete Item
const handleDeleteItem = async (item: MallCart) => {
  if (!item.id) return

  try {
    await ElMessageBox.confirm('Remove this item from cart?', 'Confirm', {
      type: 'warning'
    })

    const res = await deleteCartItem(item.id)
    if (res.code === 200) {
      ElMessage.success('Item removed')
      loadCart()
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || 'Failed to remove item')
    }
  }
}

// Clear Cart
const handleClearCart = async () => {
  try {
    await ElMessageBox.confirm('Clear all items from cart?', 'Confirm', {
      type: 'warning'
    })

    const res = await clearCart()
    if (res.code === 200) {
      ElMessage.success('Cart cleared')
      cartList.value = []
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || 'Failed to clear cart')
    }
  }
}

// Checkout
const handleCheckout = () => {
  const selectedItems = cartList.value.filter(item => item.selected === 1)
  if (selectedItems.length === 0) {
    ElMessage.warning('Please select items to checkout')
    return
  }

  router.push({
    name: 'MallCheckout',
    state: { selectedItems }
  })
}

onMounted(() => {
  loadCart()
})
</script>

<style scoped>
.mall-cart {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.cart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  margin-bottom: 16px;
}

.item-image {
  width: 100px;
  height: 100px;
  flex-shrink: 0;
}

.item-image :deep(.el-image) {
  width: 100%;
  height: 100%;
  border-radius: 8px;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
}

.item-spec {
  font-size: 14px;
  color: #8c8c8c;
  margin-bottom: 8px;
}

.item-stock {
  margin-top: 8px;
}

.item-price {
  font-size: 18px;
  font-weight: 600;
  color: #ff4d4f;
  min-width: 100px;
  text-align: center;
}

.item-quantity {
  min-width: 120px;
}

.item-total {
  font-size: 20px;
  font-weight: 700;
  color: #262626;
  min-width: 120px;
  text-align: right;
}

.cart-summary {
  background: #f5f5f5;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-size: 16px;
}

.summary-row:last-child {
  margin-bottom: 0;
}

.summary-row.total {
  font-size: 20px;
  font-weight: 700;
  color: #ff4d4f;
  padding-top: 12px;
  border-top: 2px solid #d9d9d9;
}

.summary-value {
  font-weight: 600;
}

.cart-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
