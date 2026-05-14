<template>
  <div class="supplier-container">
    <!-- Search Bar -->
    <el-card class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="Supplier Name">
          <el-input
            v-model="queryParams.supplierName"
            placeholder="Enter supplier name"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="Supplier Type">
          <el-select
            v-model="queryParams.supplierType"
            placeholder="Select type"
            clearable
            style="width: 150px"
          >
            <el-option label="Raw Material" :value="1" />
            <el-option label="Factory" :value="2" />
            <el-option label="Other" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="Status">
          <el-select
            v-model="queryParams.status"
            placeholder="Select status"
            clearable
            style="width: 120px"
          >
            <el-option label="Enabled" :value="1" />
            <el-option label="Disabled" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">Search</el-button>
          <el-button :icon="Refresh" @click="handleReset">Reset</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Action Buttons -->
    <el-card class="action-card">
      <el-row :gutter="10">
        <el-col :span="1.5">
          <el-button type="primary" :icon="Plus" @click="handleAdd">Add Supplier</el-button>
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
        <el-col :span="1.5">
          <el-button type="success" :icon="Download" @click="handleExport">Export</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button type="warning" :icon="Upload" @click="handleImport">Import</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button :icon="Download" @click="handleDownloadTemplate">Download Template</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- Data Table -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="supplierList"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="Supplier Code" prop="supplierCode" width="150" />
        <el-table-column label="Supplier Name" prop="supplierName" min-width="180" />
        <el-table-column label="Type" prop="supplierType" width="130" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.supplierType === 1" type="primary">Raw Material</el-tag>
            <el-tag v-else-if="row.supplierType === 2" type="success">Factory</el-tag>
            <el-tag v-else type="info">Other</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Contact Person" prop="contactPerson" width="120" />
        <el-table-column label="Contact Phone" prop="contactPhone" width="140" />
        <el-table-column label="Credit Rating" prop="creditRating" width="120" align="center">
          <template #default="{ row }">
            <el-rate v-model="row.creditRating" disabled show-score text-color="#ff9900" />
          </template>
        </el-table-column>
        <el-table-column label="Payment Terms" prop="paymentTerms" width="150" show-overflow-tooltip />
        <el-table-column label="Status" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="Create Time" prop="createTime" width="180" />
        <el-table-column label="Actions" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="handleView(row)">View</el-button>
            <el-button link type="primary" :icon="Edit" @click="handleEdit(row)">Edit</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">Delete</el-button>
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
      />
    </el-card>

    <!-- Add/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="140px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Supplier Code" prop="supplierCode">
              <el-input v-model="formData.supplierCode" placeholder="Enter supplier code" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Supplier Name" prop="supplierName">
              <el-input v-model="formData.supplierName" placeholder="Enter supplier name" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Supplier Type" prop="supplierType">
              <el-select v-model="formData.supplierType" placeholder="Select type" style="width: 100%">
                <el-option label="Raw Material" :value="1" />
                <el-option label="Factory" :value="2" />
                <el-option label="Other" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Status" prop="status">
              <el-radio-group v-model="formData.status">
                <el-radio :label="1">Enabled</el-radio>
                <el-radio :label="0">Disabled</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Contact Person">
              <el-input v-model="formData.contactPerson" placeholder="Enter contact person" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Contact Phone" prop="contactPhone">
              <el-input v-model="formData.contactPhone" placeholder="Enter contact phone" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="Contact Address">
          <el-input
            v-model="formData.contactAddress"
            type="textarea"
            :rows="2"
            placeholder="Enter contact address"
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Bank Name">
              <el-input v-model="formData.bankName" placeholder="Enter bank name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Bank Account">
              <el-input v-model="formData.bankAccount" placeholder="Enter bank account" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Payment Terms">
              <el-input v-model="formData.paymentTerms" placeholder="e.g., Net 30, COD" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Credit Rating">
              <el-rate v-model="formData.creditRating" show-text />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="Sync to WDT">
          <el-switch v-model="formData.syncToWdt" :active-value="1" :inactive-value="0" />
        </el-form-item>

        <el-form-item label="Remark">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="3"
            placeholder="Enter remark"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmit">Confirm</el-button>
      </template>
    </el-dialog>

    <!-- View Dialog -->
    <el-dialog v-model="viewDialogVisible" title="Supplier Details" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="Supplier Code">{{ viewData.supplierCode }}</el-descriptions-item>
        <el-descriptions-item label="Supplier Name">{{ viewData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="Supplier Type">
          <el-tag v-if="viewData.supplierType === 1" type="primary">Raw Material</el-tag>
          <el-tag v-else-if="viewData.supplierType === 2" type="success">Factory</el-tag>
          <el-tag v-else type="info">Other</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="viewData.status === 1 ? 'success' : 'danger'">
            {{ viewData.status === 1 ? 'Enabled' : 'Disabled' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Contact Person">{{ viewData.contactPerson || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Contact Phone">{{ viewData.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Bank Name">{{ viewData.bankName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Bank Account">{{ viewData.bankAccount || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Payment Terms">{{ viewData.paymentTerms || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Credit Rating">
          <el-rate v-model="viewData.creditRating" disabled show-score />
        </el-descriptions-item>
        <el-descriptions-item label="Contact Address" :span="2">
          {{ viewData.contactAddress || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="Remark" :span="2">
          {{ viewData.remark || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="Create Time">{{ viewData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="Update Time">{{ viewData.updateTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- Import Dialog -->
    <el-dialog v-model="importDialogVisible" title="Import Suppliers" width="500px">
      <el-upload
        ref="uploadRef"
        action="#"
        :auto-upload="false"
        :on-change="handleFileChange"
        :limit="1"
        accept=".xlsx,.xls"
      >
        <el-button type="primary" :icon="Upload">Select File</el-button>
        <template #tip>
          <div class="el-upload__tip">Only xlsx/xls files are supported</div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="importDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleImportSubmit">Import</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type UploadInstance } from 'element-plus'
import { Search, Refresh, Plus, Delete, Download, Upload, View, Edit } from '@element-plus/icons-vue'
import type { Supplier, SupplierQueryParams } from '@/types'
import {
  getSupplierPage,
  getSupplierById,
  createSupplier,
  updateSupplier,
  deleteSupplier,
  batchDeleteSuppliers,
  updateSupplierStatus,
  exportSuppliers,
  downloadSupplierTemplate,
  importSuppliers
} from '@/api/masterdata/supplier'

// State
const loading = ref(false)
const supplierList = ref<Supplier[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])

const queryParams = reactive<SupplierQueryParams>({
  current: 1,
  size: 10,
  supplierName: '',
  supplierType: undefined,
  status: undefined
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const formData = reactive<Supplier>({
  supplierCode: '',
  supplierName: '',
  supplierType: 1,
  status: 1,
  contactPerson: '',
  contactPhone: '',
  contactAddress: '',
  bankName: '',
  bankAccount: '',
  paymentTerms: '',
  creditRating: 3,
  syncToWdt: 0,
  remark: ''
})

const formRules = {
  supplierCode: [{ required: true, message: 'Supplier code is required', trigger: 'blur' }],
  supplierName: [{ required: true, message: 'Supplier name is required', trigger: 'blur' }],
  supplierType: [{ required: true, message: 'Supplier type is required', trigger: 'change' }],
  contactPhone: [
    { pattern: /^1[3-9]\d{9}$/, message: 'Invalid phone format', trigger: 'blur' }
  ]
}

const viewDialogVisible = ref(false)
const viewData = ref<Supplier>({} as Supplier)

const importDialogVisible = ref(false)
const uploadRef = ref<UploadInstance>()
const uploadFile = ref<File | null>(null)

// Methods
const handleQuery = () => {
  loading.value = true
  getSupplierPage(queryParams)
    .then((res) => {
      supplierList.value = res.data.records
      total.value = res.data.total
    })
    .catch(() => {
      ElMessage.error('Failed to load supplier list')
    })
    .finally(() => {
      loading.value = false
    })
}

const handleReset = () => {
  queryParams.current = 1
  queryParams.size = 10
  queryParams.supplierName = ''
  queryParams.supplierType = undefined
  queryParams.status = undefined
  handleQuery()
}

const handleAdd = () => {
  dialogTitle.value = 'Add Supplier'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: Supplier) => {
  dialogTitle.value = 'Edit Supplier'
  getSupplierById(row.id!).then((res) => {
    Object.assign(formData, res.data)
    dialogVisible.value = true
  })
}

const handleView = (row: Supplier) => {
  getSupplierById(row.id!).then((res) => {
    viewData.value = res.data
    viewDialogVisible.value = true
  })
}

const handleDelete = (row: Supplier) => {
  ElMessageBox.confirm('Are you sure to delete this supplier?', 'Warning', {
    type: 'warning'
  }).then(() => {
    deleteSupplier(row.id!).then(() => {
      ElMessage.success('Delete successful')
      handleQuery()
    })
  })
}

const handleBatchDelete = () => {
  ElMessageBox.confirm('Are you sure to delete selected suppliers?', 'Warning', {
    type: 'warning'
  }).then(() => {
    batchDeleteSuppliers(selectedIds.value).then(() => {
      ElMessage.success('Delete successful')
      handleQuery()
    })
  })
}

const handleStatusChange = (row: Supplier) => {
  updateSupplierStatus(row.id!, row.status).then(() => {
    ElMessage.success('Status updated')
  }).catch(() => {
    row.status = row.status === 1 ? 0 : 1
  })
}

const handleSelectionChange = (selection: Supplier[]) => {
  selectedIds.value = selection.map((item) => item.id!)
}

const handleSubmit = () => {
  formRef.value?.validate((valid) => {
    if (valid) {
      const api = formData.id ? updateSupplier : createSupplier
      api(formData).then(() => {
        ElMessage.success('Operation successful')
        dialogVisible.value = false
        handleQuery()
      })
    }
  })
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  resetForm()
}

const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    supplierCode: '',
    supplierName: '',
    supplierType: 1,
    status: 1,
    contactPerson: '',
    contactPhone: '',
    contactAddress: '',
    bankName: '',
    bankAccount: '',
    paymentTerms: '',
    creditRating: 3,
    syncToWdt: 0,
    remark: ''
  })
}

const handleExport = () => {
  exportSuppliers(queryParams).then((res) => {
    const blob = new Blob([res.data])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `Supplier-Export-${Date.now()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('Export successful')
  })
}

const handleDownloadTemplate = () => {
  downloadSupplierTemplate().then((res) => {
    const blob = new Blob([res.data])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'Supplier-Import-Template.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
  })
}

const handleImport = () => {
  importDialogVisible.value = true
}

const handleFileChange = (file: any) => {
  uploadFile.value = file.raw
}

const handleImportSubmit = () => {
  if (!uploadFile.value) {
    ElMessage.warning('Please select a file')
    return
  }
  importSuppliers(uploadFile.value).then(() => {
    ElMessage.success('Import successful')
    importDialogVisible.value = false
    uploadFile.value = null
    uploadRef.value?.clearFiles()
    handleQuery()
  })
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped lang="scss">
.supplier-container {
  padding: 20px;

  .search-card,
  .action-card,
  .table-card {
    margin-bottom: 20px;
  }

  .el-pagination {
    margin-top: 20px;
    justify-content: flex-end;
  }
}
</style>
