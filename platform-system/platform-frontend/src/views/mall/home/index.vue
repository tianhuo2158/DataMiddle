<template>
  <div class="mall-home">
    <!-- Search Bar -->
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="Search products..."
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
        <template #append>
          <el-button @click="handleSearch">Search</el-button>
        </template>
      </el-input>
    </div>

    <!-- Categories -->
    <el-card class="categories-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>Categories</span>
        </div>
      </template>
      <div class="categories">
        <el-button
          v-for="(category, index) in categories"
          :key="index"
          :type="selectedCategory === category ? 'primary' : 'default'"
          @click="handleCategoryClick(category)"
        >
          {{ category }}
        </el-button>
      </div>
    </el-card>

    <!-- Hot Products -->
    <el-card v-if="hotProducts.length > 0" class="products-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span><el-icon><Promotion /></el-icon> Hot Products</span>
          <el-button text type="primary" @click="viewAll('hot')">View All →</el-button>
        </div>
      </template>
      <div class="products-grid">
        <div
          v-for="product in hotProducts.slice(0, 4)"
          :key="product.id"
          class="product-card"
          @click="handleProductClick(product)"
        >
          <div class="product-image">
            <el-image
              :src="product.image || '/placeholder.png'"
              fit="cover"
              style="width: 100%; height: 100%;"
            />
            <div v-if="product.stock <= 0" class="out-of-stock">Out of Stock</div>
          </div>
          <div class="product-info">
            <div class="product-name">{{ product.productName }}</div>
            <div class="product-spec">{{ product.specification }}</div>
            <div class="product-footer">
              <div class="product-price">¥{{ product.salePrice }}</div>
              <el-button
                type="primary"
                size="small"
                @click.stop="handleAddToCart(product)"
                :disabled="product.stock <= 0"
              >
                <el-icon><ShoppingCart /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- New Products -->
    <el-card v-if="newProducts.length > 0" class="products-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span><el-icon><Star /></el-icon> New Arrivals</span>
          <el-button text type="primary" @click="viewAll('new')">View All →</el-button>
        </div>
      </template>
      <div class="products-grid">
        <div
          v-for="product in newProducts.slice(0, 4)"
          :key="product.id"
          class="product-card"
          @click="handleProductClick(product)"
        >
          <div class="product-image">
            <el-image
              :src="product.image || '/placeholder.png'"
              fit="cover"
              style="width: 100%; height: 100%;"
            />
            <div class="new-badge">NEW</div>
            <div v-if="product.stock <= 0" class="out-of-stock">Out of Stock</div>
          </div>
          <div class="product-info">
            <div class="product-name">{{ product.productName }}</div>
            <div class="product-spec">{{ product.specification }}</div>
            <div class="product-footer">
              <div class="product-price">¥{{ product.salePrice }}</div>
              <el-button
                type="primary"
                size="small"
                @click.stop="handleAddToCart(product)"
                :disabled="product.stock <= 0"
              >
                <el-icon><ShoppingCart /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- All Products -->
    <el-card class="products-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>All Products</span>
        </div>
      </template>
      <div class="products-grid">
        <div
          v-for="product in products"
          :key="product.id"
          class="product-card"
          @click="handleProductClick(product)"
        >
          <div class="product-image">
            <el-image
              :src="product.image || '/placeholder.png'"
              fit="cover"
              style="width: 100%; height: 100%;"
            />
            <div v-if="product.stock <= 0" class="out-of-stock">Out of Stock</div>
          </div>
          <div class="product-info">
            <div class="product-name">{{ product.productName }}</div>
            <div class="product-spec">{{ product.specification }}</div>
            <div class="product-footer">
              <div class="product-price">¥{{ product.salePrice }}</div>
              <el-button
                type="primary"
                size="small"
                @click.stop="handleAddToCart(product)"
                :disabled="product.stock <= 0"
              >
                <el-icon><ShoppingCart /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadProducts"
        @current-change="loadProducts"
        style="margin-top: 20px; justify-content: center;"
      />
    </el-card>

    <!-- Product Detail Dialog -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="currentProduct?.productName"
      width="800px"
    >
      <div v-if="currentProduct" class="product-detail">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-image
              :src="currentProduct.image || '/placeholder.png'"
              fit="contain"
              style="width: 100%; height: 400px;"
            />
          </el-col>
          <el-col :span="12">
            <div class="detail-info">
              <h3>{{ currentProduct.productName }}</h3>
              <div class="detail-price">¥{{ currentProduct.salePrice }}</div>
              <div class="detail-row">
                <span class="label">Product Code:</span>
                <span>{{ currentProduct.productCode }}</span>
              </div>
              <div class="detail-row">
                <span class="label">Specification:</span>
                <span>{{ currentProduct.specification || 'N/A' }}</span>
              </div>
              <div class="detail-row">
                <span class="label">Unit:</span>
                <span>{{ currentProduct.unit || 'N/A' }}</span>
              </div>
              <div class="detail-row">
                <span class="label">Stock:</span>
                <el-tag :type="currentProduct.stock > 0 ? 'success' : 'danger'">
                  {{ currentProduct.stock > 0 ? `${currentProduct.stock} available` : 'Out of Stock' }}
                </el-tag>
              </div>

              <div class="quantity-selector">
                <span class="label">Quantity:</span>
                <el-input-number
                  v-model="selectedQuantity"
                  :min="1"
                  :max="currentProduct.stock"
                  :disabled="currentProduct.stock <= 0"
                />
              </div>

              <el-button
                type="primary"
                size="large"
                @click="handleAddToCartFromDetail"
                :disabled="currentProduct.stock <= 0"
                style="width: 100%; margin-top: 20px;"
              >
                <el-icon><ShoppingCart /></el-icon> Add to Cart
              </el-button>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Promotion, Star, ShoppingCart } from '@element-plus/icons-vue'
import {
  getProductList,
  getHotProducts,
  getNewProducts,
  getCategories,
  searchProducts,
  addToCart
} from '@/api/mall'
import type { MallProductList } from '@/types'

const router = useRouter()

// Search
const searchKeyword = ref('')
const selectedCategory = ref('')

// Categories
const categories = ref<string[]>([])

// Products
const hotProducts = ref<MallProductList[]>([])
const newProducts = ref<MallProductList[]>([])
const products = ref<MallProductList[]>([])

// Pagination
const pagination = ref({
  current: 1,
  size: 12,
  total: 0
})

// Product Detail
const detailDialogVisible = ref(false)
const currentProduct = ref<MallProductList | null>(null)
const selectedQuantity = ref(1)

// Load Data
const loadCategories = async () => {
  try {
    const res = await getCategories()
    if (res.code === 200 && res.data) {
      categories.value = res.data
    }
  } catch (error) {
    console.error('Failed to load categories:', error)
  }
}

const loadHotProducts = async () => {
  try {
    const res = await getHotProducts(8)
    if (res.code === 200 && res.data) {
      hotProducts.value = res.data
    }
  } catch (error) {
    console.error('Failed to load hot products:', error)
  }
}

const loadNewProducts = async () => {
  try {
    const res = await getNewProducts(8)
    if (res.code === 200 && res.data) {
      newProducts.value = res.data
    }
  } catch (error) {
    console.error('Failed to load new products:', error)
  }
}

const loadProducts = async () => {
  try {
    const res = await getProductList({
      current: pagination.value.current,
      size: pagination.value.size,
      keyword: searchKeyword.value || undefined
    })
    if (res.code === 200 && res.data) {
      products.value = res.data.records
      pagination.value.total = res.data.total
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to load products')
  }
}

// Search
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    loadProducts()
    return
  }

  try {
    const res = await searchProducts(searchKeyword.value, 50)
    if (res.code === 200 && res.data) {
      products.value = res.data
      pagination.value.total = res.data.length
      ElMessage.success(`Found ${res.data.length} products`)
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Search failed')
  }
}

// Category
const handleCategoryClick = (category: string) => {
  selectedCategory.value = category
  ElMessage.info(`Category: ${category} (Feature coming soon)`)
}

// View All
const viewAll = (type: string) => {
  ElMessage.info(`View all ${type} products (Feature coming soon)`)
}

// Product Click
const handleProductClick = (product: MallProductList) => {
  currentProduct.value = product
  selectedQuantity.value = 1
  detailDialogVisible.value = true
}

// Add to Cart
const handleAddToCart = async (product: MallProductList) => {
  if (product.stock <= 0) {
    ElMessage.warning('Product is out of stock')
    return
  }

  try {
    const res = await addToCart({
      productId: product.id,
      productName: product.productName,
      productPrice: product.salePrice,
      quantity: 1,
      selected: 1,
      specification: product.specification,
      stock: product.stock
    } as any)

    if (res.code === 200) {
      ElMessage.success('Added to cart successfully')
    } else {
      ElMessage.error(res.message || 'Failed to add to cart')
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to add to cart')
  }
}

const handleAddToCartFromDetail = async () => {
  if (!currentProduct.value) return
  
  try {
    const res = await addToCart({
      productId: currentProduct.value.id,
      productName: currentProduct.value.productName,
      productPrice: currentProduct.value.salePrice,
      quantity: selectedQuantity.value,
      selected: 1,
      specification: currentProduct.value.specification,
      stock: currentProduct.value.stock
    } as any)

    if (res.code === 200) {
      ElMessage.success('Added to cart successfully')
      detailDialogVisible.value = false
    } else {
      ElMessage.error(res.message || 'Failed to add to cart')
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to add to cart')
  }
}

onMounted(() => {
  loadCategories()
  loadHotProducts()
  loadNewProducts()
  loadProducts()
})
</script>

<style scoped>
.mall-home {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.search-bar {
  margin-bottom: 20px;
}

.categories-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.categories {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.products-card {
  margin-bottom: 20px;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
}

.product-card {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
}

.product-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-4px);
}

.product-image {
  position: relative;
  width: 100%;
  height: 200px;
  background: #f5f5f5;
}

.new-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background: #ff4d4f;
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.out-of-stock {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 600;
}

.product-info {
  padding: 16px;
}

.product-name {
  font-size: 16px;
  font-weight: 600;
  color: #262626;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-spec {
  font-size: 12px;
  color: #8c8c8c;
  margin-bottom: 12px;
}

.product-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.product-price {
  font-size: 20px;
  font-weight: 700;
  color: #ff4d4f;
}

.product-detail {
  padding: 20px 0;
}

.detail-info h3 {
  font-size: 24px;
  margin-bottom: 16px;
}

.detail-price {
  font-size: 32px;
  font-weight: 700;
  color: #ff4d4f;
  margin-bottom: 20px;
}

.detail-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.detail-row .label {
  font-weight: 600;
  color: #595959;
  min-width: 120px;
}

.quantity-selector {
  display: flex;
  align-items: center;
  margin-top: 20px;
}

.quantity-selector .label {
  font-weight: 600;
  margin-right: 16px;
}
</style>
