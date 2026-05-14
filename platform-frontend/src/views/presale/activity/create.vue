<template>
  <div class="create-activity-container">
    <div class="page-header">
      <el-button @click="router.back()" :icon="ArrowLeft" plain>返回</el-button>
      <span class="page-title">新建预售活动</span>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      class="activity-form"
    >
      <!-- 基本信息 -->
      <el-card shadow="never" class="form-section">
        <template #header><span class="section-title">基本信息</span></template>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="活动名称" prop="activityName">
              <el-input v-model="form.activityName" placeholder="请输入活动名称" maxlength="100" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="活动类型" prop="activityType">
              <el-select v-model="form.activityType" placeholder="请选择" style="width: 100%">
                <el-option label="普通预售" value="NORMAL" />
                <el-option label="节日预售" value="FESTIVAL" />
                <el-option label="捆绑预售" value="BUNDLE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="form.activityType === 'FESTIVAL'">
            <el-form-item label="节日标签" prop="festivalTag">
              <el-select v-model="form.festivalTag" placeholder="请选择节日" style="width: 100%">
                <el-option label="古尔邦节" value="GURBAN" />
                <el-option label="藏历新年" value="TIBETAN_NY" />
                <el-option label="火把节" value="TORCH" />
                <el-option label="那达慕" value="NAADAM" />
                <el-option label="傣历新年" value="DAI_NY" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="虚拟仓" prop="virtualWarehouseId">
              <el-select
                v-model="form.virtualWarehouseId"
                placeholder="请选择虚拟仓"
                style="width: 100%"
                @focus="loadWarehouses"
              >
                <el-option
                  v-for="w in warehouseList"
                  :key="w.id"
                  :label="w.warehouseName"
                  :value="w.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="总预售配额" prop="totalPresaleQty">
              <el-input-number
                v-model="form.totalPresaleQty"
                :min="1"
                :max="999999"
                style="width: 100%"
                placeholder="请输入总配额数量"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="每人限购" prop="maxOrderQty">
              <el-input-number
                v-model="form.maxOrderQty"
                :min="0"
                style="width: 100%"
                placeholder="0表示不限"
              />
              <div class="form-tip">0 或不填表示不限制</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="24">
            <el-form-item label="活动描述">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="3"
                placeholder="请输入活动描述（选填）"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <!-- 定金配置 -->
      <el-card shadow="never" class="form-section">
        <template #header><span class="section-title">定金配置</span></template>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="定金金额" prop="depositAmount">
              <el-input-number
                v-model="form.depositAmount"
                :min="0"
                :precision="2"
                style="width: 100%"
                placeholder="0表示免定金"
              >
                <template #prefix>¥</template>
              </el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="定金膨胀倍率" prop="depositMultiplier">
              <el-input-number
                v-model="form.depositMultiplier"
                :min="1"
                :max="10"
                :precision="1"
                :step="0.5"
                style="width: 100%"
              />
              <div class="form-tip">定金抵扣尾款的倍率，如2倍表示100元定金抵200元</div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <!-- 时间配置 -->
      <el-card shadow="never" class="form-section">
        <template #header><span class="section-title">时间配置</span></template>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="预售开始时间" prop="presaleStartTime">
              <el-date-picker
                v-model="form.presaleStartTime"
                type="datetime"
                placeholder="选择预售开始时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预售截止时间" prop="presaleEndTime">
              <el-date-picker
                v-model="form.presaleEndTime"
                type="datetime"
                placeholder="选择预售截止时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="尾款截止时间" prop="balanceDeadline">
              <el-date-picker
                v-model="form.balanceDeadline"
                type="datetime"
                placeholder="选择尾款截止时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计发货时间" prop="expectedShipTime">
              <el-date-picker
                v-model="form.expectedShipTime"
                type="datetime"
                placeholder="选择预计发货时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <!-- 节日模板快速填充 -->
      <el-card v-if="form.activityType === 'FESTIVAL'" shadow="never" class="form-section">
        <template #header>
          <span class="section-title">节日模板参考</span>
          <span class="section-tip">选择节日模板后可一键填充推荐配置</span>
        </template>
        <div class="template-list" v-if="festivalTemplates.length">
          <el-card
            v-for="t in festivalTemplates"
            :key="t.festivalCode"
            class="template-item"
            shadow="hover"
            @click="applyTemplate(t)"
          >
            <div class="template-name">{{ t.festivalName }}</div>
            <div class="template-info">预售提前 {{ Math.abs(t.presaleStartOffset) }} 天 · 发货前 {{ Math.abs(t.shipStartOffset) }} 天</div>
            <div class="template-region">适用地区: {{ t.regionTags || '全国' }}</div>
          </el-card>
        </div>
        <el-empty v-else description="暂无节日模板" :image-size="60" />
      </el-card>

      <!-- 提交按钮 -->
      <div class="form-actions">
        <el-button @click="router.back()">取消</el-button>
        <el-button type="info" @click="handleSaveDraft" :loading="submitting">保存草稿</el-button>
        <el-button type="primary" @click="handleSubmitAndActivate" :loading="submitting">创建并激活</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)
const warehouseList = ref<any[]>([])
const festivalTemplates = ref<any[]>([])

const form = reactive({
  activityName: '',
  activityType: 'NORMAL',
  festivalTag: '',
  virtualWarehouseId: undefined as number | undefined,
  totalPresaleQty: 100,
  maxOrderQty: 0,
  description: '',
  depositAmount: 0,
  depositMultiplier: 1.0,
  presaleStartTime: '',
  presaleEndTime: '',
  balanceDeadline: '',
  expectedShipTime: ''
})

const rules: FormRules = {
  activityName: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  activityType: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  virtualWarehouseId: [{ required: true, message: '请选择虚拟仓', trigger: 'change' }],
  totalPresaleQty: [{ required: true, message: '请输入总配额', trigger: 'blur' }],
  presaleStartTime: [{ required: true, message: '请选择预售开始时间', trigger: 'change' }],
  presaleEndTime: [{ required: true, message: '请选择预售截止时间', trigger: 'change' }],
  balanceDeadline: [{ required: true, message: '请选择尾款截止时间', trigger: 'change' }],
  expectedShipTime: [{ required: true, message: '请选择预计发货时间', trigger: 'change' }]
}

const loadWarehouses = async () => {
  if (warehouseList.value.length) return
  try {
    const res = await request<any>({ url: '/system/warehouse/list', method: 'get', params: { warehouseCategory: 'VIRTUAL' } })
    warehouseList.value = res?.data || []
  } catch {}
}

const loadFestivalTemplates = async () => {
  try {
    const res = await request<any>({ url: '/presale/quota/festival/templates', method: 'get' })
    festivalTemplates.value = res?.data || []
  } catch {}
}

const applyTemplate = (t: any) => {
  form.festivalTag = t.festivalCode
  ElMessage.success(`已应用「${t.festivalName}」模板`)
}

const handleSaveDraft = async () => {
  await formRef.value?.validate()
  submitting.value = true
  try {
    await request({ url: '/presale/activity/create', method: 'post', data: { ...form, status: 'DRAFT' } })
    ElMessage.success('草稿已保存')
    router.back()
  } catch {
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

const handleSubmitAndActivate = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const res = await request<any>({ url: '/presale/activity/create', method: 'post', data: { ...form, status: 'DRAFT' } })
    const id = res?.data?.id
    if (id) {
      await request({ url: `/presale/activity/${id}/activate`, method: 'post' })
    }
    ElMessage.success('活动创建并激活成功')
    router.push('/presale/activity')
  } catch {
    ElMessage.error('创建失败')
  } finally {
    submitting.value = false
  }
}

watch(() => form.activityType, (val) => {
  if (val === 'FESTIVAL') loadFestivalTemplates()
})

onMounted(() => { loadWarehouses() })
</script>

<style scoped lang="scss">
.create-activity-container { padding: 20px; }
.page-header {
  display: flex; align-items: center; gap: 16px; margin-bottom: 20px;
  .page-title { font-size: 18px; font-weight: 600; color: #303133; }
}
.form-section { margin-bottom: 16px; }
.section-title { font-size: 15px; font-weight: 600; color: #303133; }
.section-tip { font-size: 12px; color: #909399; margin-left: 12px; }
.form-tip { font-size: 12px; color: #909399; margin-top: 4px; }
.form-actions {
  display: flex; justify-content: center; gap: 16px; padding: 24px 0;
}
.template-list {
  display: flex; gap: 12px; flex-wrap: wrap;
  .template-item {
    width: 200px; cursor: pointer; transition: all 0.2s;
    &:hover { border-color: #409eff; transform: translateY(-2px); }
    .template-name { font-size: 14px; font-weight: 600; margin-bottom: 6px; }
    .template-info { font-size: 12px; color: #606266; margin-bottom: 4px; }
    .template-region { font-size: 12px; color: #909399; }
  }
}
</style>
