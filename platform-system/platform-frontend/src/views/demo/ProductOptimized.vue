<template>
  <div class="product-optimized-container">
    <!-- Search Form with Debounce -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="Product Name">
          <el-input
            v-model="queryParams.productName"
            placeholder="Enter product name"
            clearable
            @input="debouncedSearch"
          />
        </el-form-item>
        <el-form-item label="Product Type">
          <el-input
            v-model="queryParams.productType"
            placeholder="Enter product type"
            clearable
            @input="debouncedSearch"
          />
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="queryParams.status" placeholder="Select status" clearable @change="handleQuery">
            <el-option label="All" :value="undefined" />
            <el-option label="Enabled" :value="1" />
            <el-option label="Disabled" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">Search</el-button>
          <el-button :icon="Refresh" @click="resetQuery">Reset</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Skeleton Loading -->
    <SkeletonTable v-if="loading && productList.length === 0" :rows="10" :columns="8" />

    <!-- Data Table (with loading overlay for refresh) -->
    <el-card v-else shadow="never">
      <el-table
        v-loading="loading"
        :data="productList"
        @selection-change="handleSelectionChange"
        border
        stripe
        :height="600"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="productCode" label="Product Code" width="150" />
        <el-table-column prop="productName" label="Product Name" min-width="200" show-overflow-tooltip />
        <el-table-column prop="productType" label="Type" width="120" />
        <el-table-column prop="category" label="Category" width="120" />
        <el-table-column label="Image" width="100" align="center">
          <template #default="{ row }">
            <img 
              v-if="row.imageUrl"
              v-lazy="row.imageUrl"
              alt="product"
              style="width: 60px; height: 60px; object-fit: cover; border-radius: 4px;"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="salePrice" label="Sale Price" width="120" align="right">
          <template #default="{ row }">
            <span v-if="row.salePrice">¥{{ row.salePrice.toFixed(2) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="Status" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">View</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">Edit</el-button>
            <el-button link type="danger" size="small" v-throttle:1000="() => handleDelete(row)">Delete</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- Loading Overlay for Export -->
    <LoadingOverlay :visible="exportLoading" text="Exporting..." subText="Please wait..." />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { useDebounce, usePagination } from '@/composables'
import SkeletonTable from '@/components/SkeletonTable.vue'
import LoadingOverlay from '@/components/LoadingOverlay.vue'

// Types
interface Product {
  id?: number
  productCode: string
  productName: string
  productType?: string
  category?: string
  imageUrl?: string
  salePrice?: number
  status: number
}

// Query parameters
const queryParams = reactive({
  productName: undefined,
  productType: undefined,
  status: undefined
})

// Pagination
const pagination = usePagination(10)

// Data
const loading = ref(false)
const exportLoading = ref(false)
const productList = ref<Product[]>([])
const selectedIds = ref<number[]>([])

// Debounced search function
const debouncedSearch = useDebounce(() => {
  handleQuery()
}, 500)

// Load product list with caching
const loadProductList = async () => {
  loading.value = true
  try {
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 800))
    
    // Mock data
    productList.value = Array.from({ length: pagination.pageSize }, (_, i) => ({
      id: i + 1 + (pagination.currentPage - 1) * pagination.pageSize,
      productCode: `PROD${String(i + 1).padStart(4, '0')}`,
      productName: `Product ${i + 1}`,
      productType: 'Electronics',
      category: 'Category A',
      imageUrl: `https://via.placeholder.com/60?text=P${i + 1}`,
      salePrice: 99.99 + i,
      status: 1
    }))
    
    pagination.setTotal(100)
    
    console.log('[Performance] Product list loaded')
  } catch (error) {
    ElMessage.error('Failed to load product list')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// Query
const handleQuery = () => {
  pagination.reset()
  loadProductList()
}

// Reset query
const resetQuery = () => {
  queryParams.productName = undefined
  queryParams.productType = undefined
  queryParams.status = undefined
  handleQuery()
}

// Selection change
const handleSelectionChange = (selection: Product[]) => {
  selectedIds.value = selection.map(item => item.id!).filter(id => id !== undefined)
}

// View product
const handleView = (row: Product) => {
  console.log('View product:', row)
  ElMessage.info('View product: ' + row.productName)
}

// Edit product
const handleEdit = (row: Product) => {
  console.log('Edit product:', row)
  ElMessage.info('Edit product: ' + row.productName)
}

// Delete product (with throttle via directive)
const handleDelete = (row: Product) => {
  ElMessageBox.confirm(
    `Are you sure to delete product "${row.productName}"?`,
    'Warning',
    {
      confirmButtonText: 'Confirm',
      cancelButtonText: 'Cancel',
      type: 'warning'
    }
  ).then(() => {
    ElMessage.success('Product deleted successfully')
    loadProductList()
  })
}

// Status change (with throttle)
const handleStatusChange = async (row: Product) => {
  try {
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 300))
    ElMessage.success('Status updated successfully')
  } catch (error) {
    ElMessage.error('Failed to update status')
    row.status = row.status === 1 ? 0 : 1
    console.error(error)
  }
}

// Lifecycle
onMounted(() => {
  loadProductList()
})
</script>

<style scoped lang="scss">
.product-optimized-container {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;
  }

  .search-form {
    .el-form-item {
      margin-bottom: 0;
    }
  }
}
</style>
