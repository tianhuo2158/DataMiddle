<template>
  <div class="page-container">
    <el-card class="table-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>会员等级管理</span>
          <el-button type="primary" @click="handleAdd">新增等级</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="levelCode" label="等级代码" width="120" />
        <el-table-column prop="levelName" label="等级名称" width="120" />
        <el-table-column prop="minPoints" label="最小积分" width="100" align="right" />
        <el-table-column prop="maxPoints" label="最大积分" width="100" align="right">
          <template #default="{ row }">{{ row.maxPoints ?? '不限' }}</template>
        </el-table-column>
        <el-table-column prop="discountRate" label="折扣率" width="90" align="right">
          <template #default="{ row }">{{ row.discountRate ? (row.discountRate * 100).toFixed(0) + '%' : '-' }}</template>
        </el-table-column>
        <el-table-column prop="pointsRatio" label="积分倍率" width="90" align="right" />
        <el-table-column prop="freeShipping" label="免运费" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.freeShipping ? 'success' : 'info'" size="small">{{ row.freeShipping ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="birthdayBonus" label="生日奖励" width="90" align="right" />
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑会员等级' : '新增会员等级'" width="520px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="等级代码" prop="levelCode">
          <el-input v-model="form.levelCode" placeholder="如：SILVER" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="等级名称" prop="levelName">
          <el-input v-model="form.levelName" placeholder="如：银卡会员" />
        </el-form-item>
        <el-form-item label="最小积分" prop="minPoints">
          <el-input-number v-model="form.minPoints" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="最大积分">
          <el-input-number v-model="form.maxPoints" :min="0" placeholder="不填表示不限" style="width:100%" />
        </el-form-item>
        <el-form-item label="折扣率">
          <el-input-number v-model="form.discountRate" :min="0" :max="1" :step="0.01" :precision="2" placeholder="0.95表示95折" style="width:100%" />
        </el-form-item>
        <el-form-item label="积分倍率">
          <el-input-number v-model="form.pointsRatio" :min="1" :step="0.1" :precision="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="免运费">
          <el-switch v-model="form.freeShipping" />
        </el-form-item>
        <el-form-item label="生日奖励">
          <el-input-number v-model="form.birthdayBonus" :min="0" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<any[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive({
  id: null, levelCode: '', levelName: '', minPoints: 0, maxPoints: null as number | null,
  discountRate: 1.0, pointsRatio: 1.0, freeShipping: false, birthdayBonus: 0
})
const rules = {
  levelCode: [{ required: true, message: '请输入等级代码', trigger: 'blur' }],
  levelName: [{ required: true, message: '请输入等级名称', trigger: 'blur' }],
  minPoints: [{ required: true, message: '请输入最小积分', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/mall/level-management/page', {
      params: { pageNum: pagination.current, pageSize: pagination.size }
    })
    if (res.data.code === 200) {
      const page = res.data.data
      tableData.value = page.records || page.list || []
      pagination.total = page.total || 0
    }
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, levelCode: '', levelName: '', minPoints: 0, maxPoints: null, discountRate: 1.0, pointsRatio: 1.0, freeShipping: false, birthdayBonus: 0 })
  dialogVisible.value = true
}
const handleEdit = (row: any) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}
const handleDelete = async (row: any) => {
  await ElMessageBox.confirm(`确定删除等级"${row.levelName}"？`, '提示', { type: 'warning' })
  try {
    const res = await axios.delete(`/api/mall/level-management/delete/${row.id}`)
    if (res.data.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('删除失败') }
}
const handleSubmit = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    const url = isEdit.value ? '/api/mall/level-management/update' : '/api/mall/level-management/create'
    const method = isEdit.value ? 'put' : 'post'
    const res = await axios[method](url, form)
    if (res.data.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('保存失败') }
  finally { submitLoading.value = false }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.table-card { }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
