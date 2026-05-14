<template>
  <div class="product-container">
    <!-- Search Form -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="Product Name">
          <el-input
            v-model="queryParams.productName"
            placeholder="Enter product name"
            clearable
            @clear="handleQuery"
          />
        </el-form-item>
        <el-form-item label="Product Type">
          <el-input
            v-model="queryParams.productType"
            placeholder="Enter product type"
            clearable
            @clear="handleQuery"
          />
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="queryParams.status" placeholder="Select status" clearable @clear="handleQuery">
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

    <!-- Toolbar -->
    <el-card shadow="never" class="toolbar-card">
      <el-row :gutter="10">
        <el-col :span="1.5">
          <el-button type="primary" :icon="Plus" @click="handleCreate">Add Product</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="success"
            :icon="Upload"
            @click="showImportDialog = true"
            :disabled="loading"
          >
            Import
          </el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="info"
            :icon="Download"
            @click="handleExport"
            :loading="exportLoading"
          >
            Export
          </el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="warning"
            :icon="Edit"
            :disabled="selectedIds.length === 0"
            @click="showBatchCategoryDialog = true"
          >
            Batch Category
          </el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="danger"
            :icon="Delete"
            :disabled="selectedIds.length === 0"
            @click="handleBatchDelete"
          >
            Batch Delete
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- Data Table -->
    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="productList"
        @selection-change="handleSelectionChange"
        border
        stripe
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="productCode" label="Product Code" width="150" />
        <el-table-column prop="productName" label="Product Name" min-width="200" show-overflow-tooltip />
        <el-table-column prop="productType" label="Type" width="120" />
        <el-table-column prop="category" label="Category" width="120" />
        <el-table-column prop="productSpec" label="Specification" width="150" show-overflow-tooltip />
        <el-table-column prop="unit" label="Unit" width="80" align="center" />
        <el-table-column prop="purchasePrice" label="Purchase Price" width="120" align="right">
          <template #default="{ row }">
            <span v-if="row.purchasePrice">¥{{ row.purchasePrice.toFixed(2) }}</span>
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
        <el-table-column prop="createTime" label="Create Time" width="180" />
        <el-table-column label="Actions" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">View</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">Edit</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">Delete</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- Create/Edit Dialog -->
    <el-dialog
      v-model="showDialog"
      :title="dialogTitle"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="130px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Product Code" prop="productCode">
              <el-input v-model="formData.productCode" placeholder="Enter product code" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Product Name" prop="productName">
              <el-input v-model="formData.productName" placeholder="Enter product name" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Product Type" prop="productType">
              <el-input v-model="formData.productType" placeholder="e.g., Raw Material, Finished Product" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Category" prop="category">
              <el-input v-model="formData.category" placeholder="Enter category" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Specification" prop="productSpec">
              <el-input v-model="formData.productSpec" placeholder="Enter specification" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Unit" prop="unit">
              <el-input v-model="formData.unit" placeholder="e.g., pcs, kg, box" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Purchase Price" prop="purchasePrice">
              <el-input-number
                v-model="formData.purchasePrice"
                :precision="2"
                :step="0.01"
                :min="0"
                placeholder="0.00"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Sale Price" prop="salePrice">
              <el-input-number
                v-model="formData.salePrice"
                :precision="2"
                :step="0.01"
                :min="0"
                placeholder="0.00"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="Status" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">Enabled</el-radio>
            <el-radio :label="0">Disabled</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showDialog = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          Confirm
        </el-button>
      </template>
    </el-dialog>

    <!-- View Dialog -->
    <el-dialog v-model="showViewDialog" title="Product Details" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="Product Code">{{ viewData.productCode }}</el-descriptions-item>
        <el-descriptions-item label="Product Name">{{ viewData.productName }}</el-descriptions-item>
        <el-descriptions-item label="Product Type">{{ viewData.productType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Category">{{ viewData.category || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Specification">{{ viewData.productSpec || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Unit">{{ viewData.unit || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Purchase Price">
          <span v-if="viewData.purchasePrice">¥{{ viewData.purchasePrice.toFixed(2) }}</span>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="Sale Price">
          <span v-if="viewData.salePrice">¥{{ viewData.salePrice.toFixed(2) }}</span>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="viewData.status === 1 ? 'success' : 'danger'">
            {{ viewData.status === 1 ? 'Enabled' : 'Disabled' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Create Time">{{ viewData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="Update Time">{{ viewData.updateTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Created By">{{ viewData.createBy || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Updated By">{{ viewData.updateBy || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- Import Dialog -->
    <el-dialog v-model="showImportDialog" title="Import Products" width="500px">
      <el-form label-width="120px">
        <el-form-item label="Download Template">
          <el-button type="primary" :icon="Download" @click="handleDownloadTemplate">
            Download Excel Template
          </el-button>
        </el-form-item>
        <el-form-item label="Upload File">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :limit="1"
            accept=".xlsx,.xls"
            :on-change="handleFileChange"
          >
            <el-button type="primary" :icon="Upload">Select File</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showImportDialog = false">Cancel</el-button>
        <el-button type="primary" @click="handleImport" :loading="importLoading">
          Import
        </el-button>
      </template>
    </el-dialog>

    <!-- Batch Category Dialog -->
    <el-dialog v-model="showBatchCategoryDialog" title="Batch Update Category" width="400px">
      <el-form label-width="100px">
        <el-form-item label="Category">
          <el-input v-model="batchCategory" placeholder="Enter category" />
        </el-form-item>
        <el-alert
          :title="`${selectedIds.length} products selected`"
          type="info"
          :closable="false"
          style="margin-top: 10px"
        />
      </el-form>
      <template #footer>
        <el-button @click="showBatchCategoryDialog = false">Cancel</el-button>
        <el-button type="primary" @click="handleBatchCategory" :loading="submitLoading">
          Confirm
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type UploadInstance, type UploadFile } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Download, Upload } from '@element-plus/icons-vue'
import type { Product, ProductQueryParams } from '@/types'
import {
  getProductPage,
  getProductById,
  createProduct,
  updateProduct,
  deleteProduct,
  batchDeleteProducts,
  batchUpdateCategory,
  exportProducts,
  downloadTemplate,
  importProducts
} from '@/api/masterdata/product'

// Query parameters
const queryParams = reactive<ProductQueryParams>({
  current: 1,
  size: 10,
  productName: undefined,
  productType: undefined,
  status: undefined
})

// Data
const loading = ref(false)
const productList = ref<Product[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])

// Dialog
const showDialog = ref(false)
const showViewDialog = ref(false)
const showImportDialog = ref(false)
const showBatchCategoryDialog = ref(false)
const dialogTitle = ref('')
const submitLoading = ref(false)
const exportLoading = ref(false)
const importLoading = ref(false)

// Form
const formRef = ref<FormInstance>()
const uploadRef = ref<UploadInstance>()
const formData = reactive<Product>({
  productCode: '',
  productName: '',
  productType: '',
  productSpec: '',
  unit: '',
  category: '',
  purchasePrice: undefined,
  salePrice: undefined,
  status: 1
})

const viewData = ref<Product>({} as Product)
const batchCategory = ref('')
const uploadFile = ref<File>()

// Form validation rules
const formRules = {
  productCode: [{ required: true, message: 'Product code is required', trigger: 'blur' }],
  productName: [{ required: true, message: 'Product name is required', trigger: 'blur' }]
}

// Load product list
const loadProductList = async () => {
  loading.value = true
  try {
    const res = await getProductPage(queryParams)
    if (res.code === 200 && res.data) {
      productList.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    ElMessage.error('Failed to load product list')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// Query
const handleQuery = () => {
  queryParams.current = 1
  loadProductList()
}

// Reset query
const resetQuery = () => {
  queryParams.current = 1
  queryParams.size = 10
  queryParams.productName = undefined
  queryParams.productType = undefined
  queryParams.status = undefined
  loadProductList()
}

// Selection change
const handleSelectionChange = (selection: Product[]) => {
  selectedIds.value = selection.map(item => item.id!).filter(id => id !== undefined)
}

// Create product
const handleCreate = () => {
  dialogTitle.value = 'Add Product'
  resetForm()
  showDialog.value = true
}

// View product
const handleView = async (row: Product) => {
  try {
    const res = await getProductById(row.id!)
    if (res.code === 200 && res.data) {
      viewData.value = res.data
      showViewDialog.value = true
    }
  } catch (error) {
    ElMessage.error('Failed to load product details')
    console.error(error)
  }
}

// Edit product
const handleEdit = async (row: Product) => {
  try {
    const res = await getProductById(row.id!)
    if (res.code === 200 && res.data) {
      Object.assign(formData, res.data)
      dialogTitle.value = 'Edit Product'
      showDialog.value = true
    }
  } catch (error) {
    ElMessage.error('Failed to load product details')
    console.error(error)
  }
}

// Delete product
const handleDelete = (row: Product) => {
  ElMessageBox.confirm(
    `Are you sure to delete product "${row.productName}"?`,
    'Warning',
    {
      confirmButtonText: 'Confirm',
      cancelButtonText: 'Cancel',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await deleteProduct(row.id!)
      if (res.code === 200) {
        ElMessage.success('Product deleted successfully')
        loadProductList()
      }
    } catch (error) {
      ElMessage.error('Failed to delete product')
      console.error(error)
    }
  })
}

// Batch delete
const handleBatchDelete = () => {
  ElMessageBox.confirm(
    `Are you sure to delete ${selectedIds.value.length} products?`,
    'Warning',
    {
      confirmButtonText: 'Confirm',
      cancelButtonText: 'Cancel',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await batchDeleteProducts(selectedIds.value)
      if (res.code === 200) {
        ElMessage.success('Products deleted successfully')
        selectedIds.value = []
        loadProductList()
      }
    } catch (error) {
      ElMessage.error('Failed to delete products')
      console.error(error)
    }
  })
}

// Status change
const handleStatusChange = async (row: Product) => {
  try {
    const res = await updateProduct(row)
    if (res.code === 200) {
      ElMessage.success('Status updated successfully')
    } else {
      // Revert status if failed
      row.status = row.status === 1 ? 0 : 1
    }
  } catch (error) {
    ElMessage.error('Failed to update status')
    row.status = row.status === 1 ? 0 : 1
    console.error(error)
  }
}

// Submit form
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        const isEdit = !!formData.id
        const res = isEdit 
          ? await updateProduct(formData)
          : await createProduct(formData)
        
        if (res.code === 200) {
          ElMessage.success(isEdit ? 'Product updated successfully' : 'Product created successfully')
          showDialog.value = false
          loadProductList()
        }
      } catch (error) {
        ElMessage.error(formData.id ? 'Failed to update product' : 'Failed to create product')
        console.error(error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// Reset form
const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    productCode: '',
    productName: '',
    productType: '',
    productSpec: '',
    unit: '',
    category: '',
    purchasePrice: undefined,
    salePrice: undefined,
    status: 1
  })
  formRef.value?.clearValidate()
}

// Batch update category
const handleBatchCategory = async () => {
  if (!batchCategory.value) {
    ElMessage.warning('Please enter category')
    return
  }

  submitLoading.value = true
  try {
    const res = await batchUpdateCategory(selectedIds.value, batchCategory.value)
    if (res.code === 200) {
      ElMessage.success('Category updated successfully')
      showBatchCategoryDialog.value = false
      batchCategory.value = ''
      selectedIds.value = []
      loadProductList()
    }
  } catch (error) {
    ElMessage.error('Failed to update category')
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

// Export
const handleExport = async () => {
  exportLoading.value = true
  try {
    const res = await exportProducts({
      productName: queryParams.productName,
      productType: queryParams.productType,
      status: queryParams.status
    })
    
    // Create download link
    const blob = new Blob([res as any], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `products_${new Date().getTime()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('Export successful')
  } catch (error) {
    ElMessage.error('Failed to export')
    console.error(error)
  } finally {
    exportLoading.value = false
  }
}

// Download template
const handleDownloadTemplate = async () => {
  try {
    const res = await downloadTemplate()
    
    const blob = new Blob([res as any], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'product_import_template.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('Template downloaded successfully')
  } catch (error) {
    ElMessage.error('Failed to download template')
    console.error(error)
  }
}

// File change
const handleFileChange = (file: UploadFile) => {
  uploadFile.value = file.raw
}

// Import
const handleImport = async () => {
  if (!uploadFile.value) {
    ElMessage.warning('Please select a file')
    return
  }

  importLoading.value = true
  try {
    const res = await importProducts(uploadFile.value)
    if (res.code === 200) {
      ElMessage.success(res.data || 'Import successful')
      showImportDialog.value = false
      uploadFile.value = undefined
      uploadRef.value?.clearFiles()
      loadProductList()
    }
  } catch (error) {
    ElMessage.error('Failed to import')
    console.error(error)
  } finally {
    importLoading.value = false
  }
}

// Lifecycle
onMounted(() => {
  loadProductList()
})
</script>

<style scoped lang="scss">
.product-container {
  padding: 20px;

  .search-card,
  .toolbar-card {
    margin-bottom: 20px;
  }

  .search-form {
    .el-form-item {
      margin-bottom: 0;
    }
  }
}
</style>
