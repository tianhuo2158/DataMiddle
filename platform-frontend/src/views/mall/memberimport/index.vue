<template>
  <div class="import-container">
    <!-- 标题 -->
    <el-card class="header-card">
      <div class="header-row">
        <div>
          <h2 style="margin:0 0 4px">会员档案批量导入</h2>
          <span style="color:#909399;font-size:13px">支持 .xlsx / .xls / .csv 格式，大数据量自动分批处理，无超时问题</span>
        </div>
        <el-button type="primary" plain @click="downloadTemplate">
          <el-icon><Download /></el-icon> 下载导入模板
        </el-button>
      </div>
    </el-card>

    <!-- Step 1: 选择文件 -->
    <el-card class="step-card" v-show="step === 1">
      <template #header><span class="step-title">第一步：选择 Excel 文件</span></template>
      <el-upload
        class="upload-area"
        drag
        :auto-upload="false"
        accept=".xlsx,.xls,.csv"
        :limit="1"
        :on-change="handleFileChange"
        :on-remove="handleFileRemove"
        :file-list="fileList"
      >
        <el-icon class="el-icon--upload" style="font-size:48px;color:#c0c4cc"><Upload /></el-icon>
        <div class="el-upload__text">
          将 Excel 文件拖到此处，或 <em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持 .xlsx / .xls / .csv，文件大小不限；<b>首行为表头</b>，手机号列必填
          </div>
        </template>
      </el-upload>

      <!-- 字段映射说明 -->
      <el-collapse style="margin-top:20px">
        <el-collapse-item title="字段映射说明（点击展开）" name="1">
          <el-table :data="fieldMapping" border size="small" style="margin-top:8px">
            <el-table-column prop="header" label="Excel列头（中文）" width="180" />
            <el-table-column prop="field" label="系统字段名" width="160" />
            <el-table-column prop="required" label="必填" width="70" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.required" type="danger" size="small">必填</el-tag>
                <span v-else style="color:#c0c4cc">-</span>
              </template>
            </el-table-column>
            <el-table-column prop="note" label="说明" />
          </el-table>
        </el-collapse-item>
      </el-collapse>
    </el-card>

    <!-- Step 2: 预览 -->
    <el-card class="step-card" v-show="step === 2">
      <template #header>
        <div style="display:flex;align-items:center;justify-content:space-between">
          <span class="step-title">第二步：数据预览与确认（共 {{ parsedRows.length }} 条）</span>
          <div>
            <el-button @click="step = 1">重新选择</el-button>
            <el-button type="primary" @click="startImport" :disabled="parsedRows.length === 0">
              开始导入 {{ parsedRows.length }} 条
            </el-button>
          </div>
        </div>
      </template>

      <!-- 预览统计 -->
      <el-row :gutter="16" style="margin-bottom:16px">
        <el-col :span="6">
          <el-statistic title="总行数" :value="parsedRows.length" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="有效行（有手机号）" :value="validRows" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="跳过（无手机号）" :value="parsedRows.length - validRows" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="预计分批数" :value="Math.ceil(validRows / BATCH_SIZE)" />
        </el-col>
      </el-row>

      <!-- 数据预览表（前20行） -->
      <el-table :data="previewRows" border stripe size="small" style="max-height:400px;overflow-y:auto">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="companyName" label="单位" width="160" show-overflow-tooltip />
        <el-table-column prop="area" label="地区" width="100" />
        <el-table-column prop="memberType" label="会员性质" width="100" />
        <el-table-column prop="cardNo" label="卡号" width="130" />
        <el-table-column prop="totalAmount" label="累计消费金额" width="120" align="right" />
        <el-table-column prop="totalPoints" label="累计积分" width="100" align="right" />
      </el-table>
      <div v-if="parsedRows.length > 20" style="text-align:center;margin-top:8px;color:#909399;font-size:12px">
        仅显示前20行预览，实际将导入全部 {{ parsedRows.length }} 条
      </div>
    </el-card>

    <!-- Step 3: 导入进度 -->
    <el-card class="step-card" v-show="step === 3">
      <template #header><span class="step-title">第三步：导入进度</span></template>

      <!-- 进度条 -->
      <div style="margin-bottom:24px">
        <div style="display:flex;justify-content:space-between;margin-bottom:8px">
          <span style="font-weight:600">{{ progressLabel }}</span>
          <span style="color:#909399">{{ progressCurrent }} / {{ progressTotal }}</span>
        </div>
        <el-progress
          :percentage="progressPct"
          :status="progressStatus"
          :stroke-width="16"
          striped
          :striped-flow="importing"
        />
      </div>

      <!-- 实时统计 -->
      <el-row :gutter="16" style="margin-bottom:20px">
        <el-col :span="6">
          <el-statistic title="成功" :value="importResult.success">
            <template #suffix><span style="color:#67c23a">条</span></template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="新增" :value="importResult.insert">
            <template #suffix><span style="color:#409eff">条</span></template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="更新" :value="importResult.update">
            <template #suffix><span style="color:#e6a23c">条</span></template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="失败/跳过" :value="importResult.fail + importResult.skip">
            <template #suffix><span style="color:#f56c6c">条</span></template>
          </el-statistic>
        </el-col>
      </el-row>

      <!-- 当前批次信息 -->
      <el-alert
        v-if="importing"
        :title="`正在处理第 ${currentBatch} / ${totalBatches} 批（每批 ${BATCH_SIZE} 条）...`"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom:16px"
      />

      <!-- 完成结果 -->
      <el-result
        v-if="!importing && importDone"
        :icon="importResult.fail > 0 ? 'warning' : 'success'"
        :title="importResult.fail > 0 ? '导入完成（部分失败）' : '导入成功！'"
        :sub-title="`成功 ${importResult.success} 条，新增 ${importResult.insert} 条，更新 ${importResult.update} 条，跳过 ${importResult.skip} 条，失败 ${importResult.fail} 条`"
      >
        <template #extra>
          <el-button type="primary" @click="resetAll">重新导入</el-button>
        </template>
      </el-result>

      <!-- 失败详情 -->
      <div v-if="failReasons.length > 0" style="margin-top:16px">
        <el-divider>失败详情（前10条）</el-divider>
        <el-alert
          v-for="(r, i) in failReasons.slice(0, 10)"
          :key="i"
          :title="r"
          type="error"
          :closable="false"
          style="margin-bottom:4px"
          show-icon
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Upload } from '@element-plus/icons-vue'
import axios from 'axios'
import * as XLSX from 'xlsx'

// ===== 常量 =====
const BATCH_SIZE = 200  // 每批最多200条，异步接口不超时

// ===== 状态 =====
const step = ref(1)
const fileList = ref<any[]>([])
const parsedRows = ref<any[]>([])
const importing = ref(false)
const importDone = ref(false)
const currentBatch = ref(0)
const totalBatches = ref(0)
const failReasons = ref<string[]>([])
const importResult = ref({ success: 0, insert: 0, update: 0, skip: 0, fail: 0 })

// 进度
const progressCurrent = ref(0)
const progressTotal = ref(0)

const validRows = computed(() => parsedRows.value.filter(r => r.phone && r.phone.trim()).length)
const previewRows = computed(() => parsedRows.value.slice(0, 20))
const progressPct = computed(() => {
  if (progressTotal.value === 0) return 0
  return Math.min(100, Math.round(progressCurrent.value / progressTotal.value * 100))
})
const progressLabel = computed(() => {
  if (!importing.value && importDone.value) return '导入完成'
  if (importing.value) return '正在导入...'
  return '准备中'
})
const progressStatus = computed(() => {
  if (!importing.value && importDone.value) {
    return importResult.value.fail > 0 ? 'warning' : 'success'
  }
  return undefined
})

// ===== 字段映射表 =====
const fieldMapping = [
  { header: '会员手机号', field: 'phone', required: true, note: '唯一键，已存在则更新，不存在则新增' },
  { header: '会员姓名', field: 'realName', required: false, note: '' },
  { header: '卡号', field: 'cardNo', required: false, note: '' },
  { header: '地区', field: 'area', required: false, note: '' },
  { header: '单位名称', field: 'companyName', required: false, note: '' },
  { header: '会员性质', field: 'memberType', required: false, note: '' },
  { header: '性别', field: 'gender', required: false, note: '男/1=男，其他=未知' },
  { header: '生日', field: 'birthday', required: false, note: 'YYYY-MM-DD 或 YYYY/MM/DD' },
  { header: '微信联系人', field: 'wechatContact', required: false, note: '' },
  { header: '发卡机构', field: 'cardIssuer', required: false, note: '' },
  { header: '充值总额', field: 'totalRecharge', required: false, note: '数字' },
  { header: '当前余额', field: 'currentBalance', required: false, note: '数字' },
  { header: '累计积分', field: 'totalPoints', required: false, note: '整数' },
  { header: '可用积分合计', field: 'availablePoints', required: false, note: '整数' },
  { header: '累计消费次数', field: 'totalOrders', required: false, note: '整数' },
  { header: '累计消费金额', field: 'totalAmount', required: false, note: '数字' },
  { header: '最近消费机构', field: 'latestConsumeOrg', required: false, note: '' },
  { header: '收件地址', field: 'deliveryAddress', required: false, note: '' },
  { header: '邮箱', field: 'email', required: false, note: '' },
  { header: '其他信息', field: 'otherInfo', required: false, note: '' },
]

// Excel 列头 -> 系统字段名 映射
const HEADER_MAP: Record<string, string> = {
  '会员手机号': 'phone', '手机号': 'phone', 'phone': 'phone',
  '会员姓名': 'realName', '姓名': 'realName', '真实姓名': 'realName',
  '卡号': 'cardNo', '会员卡号': 'cardNo',
  '地区': 'area',
  '单位名称': 'companyName', '单位': 'companyName', '公司名称': 'companyName',
  '会员性质': 'memberType', '性质': 'memberType',
  '性别': 'gender',
  '生日': 'birthday', '出生日期': 'birthday',
  '微信联系人': 'wechatContact', '微信': 'wechatContact',
  '发卡机构': 'cardIssuer',
  '充值总额': 'totalRecharge', '充值金额': 'totalRecharge',
  '当前余额': 'currentBalance', '余额': 'currentBalance',
  '累计积分': 'totalPoints',
  '可用积分合计': 'availablePoints', '可用积分': 'availablePoints',
  '累计消费次数': 'totalOrders', '消费次数': 'totalOrders',
  '累计消费金额': 'totalAmount', '消费金额': 'totalAmount', '消费总额': 'totalAmount',
  '最近消费机构': 'latestConsumeOrg',
  '收件地址': 'deliveryAddress', '地址': 'deliveryAddress',
  '邮箱': 'email',
  '其他信息': 'otherInfo',
  // 年度品类消费
  '2021年高端': 'consume2021Premium', '21年高端': 'consume2021Premium',
  '2021年生鲜': 'consume2021Fresh', '21年生鲜': 'consume2021Fresh',
  '2021年其他': 'consume2021Other', '21年其他': 'consume2021Other',
  '2021年合计': 'consume2021Total', '21年合计': 'consume2021Total',
  '2022年高端': 'consume2022Premium', '22年高端': 'consume2022Premium',
  '2022年生鲜': 'consume2022Fresh', '22年生鲜': 'consume2022Fresh',
  '2022年其他': 'consume2022Other', '22年其他': 'consume2022Other',
  '2022年合计': 'consume2022Total', '22年合计': 'consume2022Total',
  '2023年高端': 'consume2023Premium', '23年高端': 'consume2023Premium',
  '2023年生鲜': 'consume2023Fresh', '23年生鲜': 'consume2023Fresh',
  '2023年其他': 'consume2023Other', '23年其他': 'consume2023Other',
  '2023年合计': 'consume2023Total', '23年合计': 'consume2023Total',
  '2024年高端': 'consume2024Premium', '24年高端': 'consume2024Premium',
  '2024年生鲜': 'consume2024Fresh', '24年生鲜': 'consume2024Fresh',
  '2024年其他': 'consume2024Other', '24年其他': 'consume2024Other',
  '2024年合计': 'consume2024Total', '24年合计': 'consume2024Total',
  // 维系记录
  '2021年维系': 'maintainRecord2021', '维系记录2021': 'maintainRecord2021',
  '2022年维系': 'maintainRecord2022', '维系记录2022': 'maintainRecord2022',
  '2023年维系': 'maintainRecord2023', '维系记录2023': 'maintainRecord2023',
  '2025年维系': 'maintainRecord2025', '维系记录2025': 'maintainRecord2025',
  // 开票信息
  '开票信息1': 'invoiceInfo1', '开票信息2': 'invoiceInfo2',
  '开票信息3': 'invoiceInfo3', '开票信息4': 'invoiceInfo4',
  // 备用地址
  '地址1': 'extAddress1', '备用地址1': 'extAddress1',
  '地址2': 'extAddress2', '备用地址2': 'extAddress2',
  '地址3': 'extAddress3', '备用地址3': 'extAddress3',
  '地址4': 'extAddress4', '备用地址4': 'extAddress4',
}

// ===== 文件处理 =====
const handleFileChange = (file: any) => {
  parseExcel(file.raw)
}
const handleFileRemove = () => {
  parsedRows.value = []
  step.value = 1
}

const parseExcel = (file: File) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    try {
      const data = new Uint8Array(e.target!.result as ArrayBuffer)
      const wb = XLSX.read(data, { type: 'array', cellDates: true })
      const ws = wb.Sheets[wb.SheetNames[0]]
      // 获取原始数据（带表头）
      const rawData: any[][] = XLSX.utils.sheet_to_json(ws, { header: 1, defval: '' })
      if (rawData.length < 2) {
        ElMessage.warning('文件内容为空或格式不正确')
        return
      }

      // 找表头行（第一行或第三行，兼容多行表头）
      let headerRow = 0
      // 如果第1行看起来是"序号"等序号列，尝试找含有"手机"的行
      for (let i = 0; i < Math.min(5, rawData.length); i++) {
        const rowStr = rawData[i].join('|')
        if (rowStr.includes('手机') || rowStr.includes('phone') || rowStr.toLowerCase().includes('phone')) {
          headerRow = i
          break
        }
      }

      const headers: string[] = rawData[headerRow].map((h: any) => String(h || '').trim())
      const rows: any[] = []
      for (let i = headerRow + 1; i < rawData.length; i++) {
        const rowArr = rawData[i]
        const obj: any = {}
        headers.forEach((h, j) => {
          const fieldName = HEADER_MAP[h]
          if (fieldName) {
            let val = rowArr[j]
            if (val !== null && val !== undefined && val !== '') {
              obj[fieldName] = String(val).trim()
            }
          }
        })
        // 至少要有手机号
        if (obj.phone) rows.push(obj)
        else if (Object.keys(obj).length > 0) {
          // 没有手机号但有其他字段，也保留（给用户看），但 phone 为空
          rows.push({ ...obj, phone: '' })
        }
      }

      parsedRows.value = rows
      step.value = 2
      ElMessage.success(`解析完成，共 ${rows.length} 行（有效手机号 ${rows.filter(r => r.phone).length} 条）`)
    } catch (err: any) {
      ElMessage.error('文件解析失败：' + (err.message || err))
    }
  }
  reader.readAsArrayBuffer(file)
}

// ===== 导入逻辑（异步分批）=====
const startImport = async () => {
  const validData = parsedRows.value.filter(r => r.phone && r.phone.trim())
  if (validData.length === 0) { ElMessage.warning('没有有效数据（手机号不能为空）'); return }

  importing.value = true
  importDone.value = false
  step.value = 3
  progressTotal.value = validData.length
  progressCurrent.value = 0
  totalBatches.value = Math.ceil(validData.length / BATCH_SIZE)
  currentBatch.value = 0
  importResult.value = { success: 0, insert: 0, update: 0, skip: 0, fail: 0 }
  failReasons.value = []

  // 分批发送，每批独立请求
  for (let i = 0; i < validData.length; i += BATCH_SIZE) {
    const batch = validData.slice(i, Math.min(i + BATCH_SIZE, validData.length))
    currentBatch.value = Math.floor(i / BATCH_SIZE) + 1
    try {
      const res = await axios.post('/api/mall/member/admin/async-import', batch, {
        timeout: 120000  // 每批120秒超时（100条很快，一般5-10秒）
      })
      if (res.data.code === 200) {
        const taskId = res.data.data?.taskId
        if (taskId) {
          // 轮询进度直到完成
          await pollProgress(taskId, batch.length)
        } else {
          // 兜底：没有taskId直接累加
          progressCurrent.value += batch.length
        }
      } else {
        importResult.value.fail += batch.size
        failReasons.value.push(`第${currentBatch.value}批失败: ${res.data.message}`)
      }
    } catch (err: any) {
      importResult.value.fail += batch.length
      failReasons.value.push(`第${currentBatch.value}批请求失败: ${err.message}`)
    }
  }

  importing.value = false
  importDone.value = true
}

// 轮询单批任务进度
const pollProgress = async (taskId: string, batchSize: number) => {
  const maxPoll = 120  // 最多轮询120次（每次1秒）
  for (let p = 0; p < maxPoll; p++) {
    await sleep(1000)
    try {
      const res = await axios.get(`/api/mall/member/admin/import-progress/${taskId}`)
      if (res.data.code === 200) {
        const state = res.data.data
        if (state.status === 'DONE' || state.status === 'ERROR') {
          // 累加到全局结果
          importResult.value.success += (state.success || 0)
          importResult.value.insert += (state.insert || 0)
          importResult.value.update += (state.update || 0)
          importResult.value.skip += (state.skip || 0)
          importResult.value.fail += (state.fail || 0)
          if (state.failReasons && state.failReasons.length > 0) {
            failReasons.value.push(...state.failReasons)
          }
          progressCurrent.value += batchSize
          return
        }
      }
    } catch { /* 忽略轮询错误，继续等待 */ }
  }
  // 超时兜底
  progressCurrent.value += batchSize
}

const sleep = (ms: number) => new Promise(r => setTimeout(r, ms))

// ===== 重置 =====
const resetAll = () => {
  step.value = 1
  fileList.value = []
  parsedRows.value = []
  importing.value = false
  importDone.value = false
  currentBatch.value = 0
  totalBatches.value = 0
  failReasons.value = []
  importResult.value = { success: 0, insert: 0, update: 0, skip: 0, fail: 0 }
  progressCurrent.value = 0
  progressTotal.value = 0
}

// ===== 下载模板 =====
const downloadTemplate = () => {
  const headers = ['会员手机号', '会员姓名', '卡号', '地区', '单位名称', '会员性质', '性别', '生日', '微信联系人', '发卡机构',
    '充值总额', '当前余额', '累计积分', '可用积分合计', '累计消费次数', '累计消费金额', '最近消费机构', '收件地址', '邮箱', '其他信息',
    '2021年高端', '2021年生鲜', '2021年其他', '2021年合计',
    '2022年高端', '2022年生鲜', '2022年其他', '2022年合计',
    '2023年高端', '2023年生鲜', '2023年其他', '2023年合计',
    '2024年高端', '2024年生鲜', '2024年其他', '2024年合计',
    '2021年维系', '2022年维系', '2023年维系', '2025年维系',
    '开票信息1', '开票信息2', '开票信息3', '开票信息4',
    '地址1', '地址2', '地址3', '地址4']
  const example = ['13800138001', '张三', 'VIP001', '新疆乌鲁木齐', '示例单位', '个人', '男', '1990-01-01', 'wx_zhangsan',
    '总部', '0', '0', '100', '100', '1', '299.00', '总部', '新疆乌鲁木齐市天山区XX路', 'zhang@example.com', '']
  const ws = XLSX.utils.aoa_to_sheet([headers, example])
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '会员导入模板')
  XLSX.writeFile(wb, '会员档案导入模板.xlsx')
}
</script>

<style scoped lang="scss">
.import-container {
  padding: 0;
  max-width: 1200px;
}
.header-card {
  margin-bottom: 16px;
  .header-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
}
.step-card {
  margin-bottom: 16px;
  .step-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
  }
}
.upload-area {
  width: 100%;
  :deep(.el-upload-dragger) {
    width: 100%;
    height: 160px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
  }
}
</style>
