<template>
  <div class="page-container">
    <div class="page-header">
      <h2>资金流水</h2>
    </div>
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">本月收入</div><div class="stat-value green">¥ 3,256,800</div></div></el-card></el-col>
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">本月支出</div><div class="stat-value red">¥ 2,186,400</div></div></el-card></el-col>
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">净现金流</div><div class="stat-value blue">¥ 1,070,400</div></div></el-card></el-col>
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">账户余额</div><div class="stat-value">¥ 5,892,600</div></div></el-card></el-col>
    </el-row>
    <el-card>
      <div style="margin-bottom:12px">
        <el-radio-group v-model="flowType" size="small">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="IN">收入</el-radio-button>
          <el-radio-button value="OUT">支出</el-radio-button>
        </el-radio-group>
      </div>
      <el-table :data="filteredData" stripe border style="width:100%">
        <el-table-column prop="transactionDate" label="交易日期" width="120" />
        <el-table-column prop="type" label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === 'IN' ? 'success' : 'danger'" size="small">{{ row.type === 'IN' ? '收入' : '支出' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="description" label="摘要" min-width="200" />
        <el-table-column prop="amount" label="金额" width="140" align="right">
          <template #default="{ row }">
            <span :style="{ color: row.type === 'IN' ? '#67c23a' : '#f56c6c', fontWeight: 600 }">
              {{ row.type === 'IN' ? '+' : '-' }}¥{{ row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="balance" label="账户余额" width="140" align="right">
          <template #default="{ row }">¥{{ row.balance }}</template>
        </el-table-column>
        <el-table-column prop="account" label="账户" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

const flowType = ref('')

const tableData = ref([
  { transactionDate: '2026-02-28', type: 'IN', category: '销售回款', description: '深圳连锁超市2月货款', amount: '568,000', balance: '5,892,600', account: '工商银行' },
  { transactionDate: '2026-02-27', type: 'OUT', category: '采购付款', description: '北京肉类供应商2月货款', amount: '285,600', balance: '5,324,600', account: '工商银行' },
  { transactionDate: '2026-02-26', type: 'IN', category: '销售回款', description: '北京商贸2月货款', amount: '425,600', balance: '5,610,200', account: '建设银行' },
  { transactionDate: '2026-02-25', type: 'OUT', category: '物流费用', description: '2月冷链物流费', amount: '156,000', balance: '5,184,600', account: '建设银行' },
  { transactionDate: '2026-02-24', type: 'IN', category: '销售回款', description: '成都批发市场2月货款', amount: '309,000', balance: '5,340,600', account: '工商银行' },
  { transactionDate: '2026-02-23', type: 'OUT', category: '仓储费用', description: '2月冷库租金', amount: '86,400', balance: '5,031,600', account: '建设银行' },
  { transactionDate: '2026-02-22', type: 'OUT', category: '人工成本', description: '2月员工薪资', amount: '358,000', balance: '5,118,000', account: '工商银行' },
  { transactionDate: '2026-02-20', type: 'IN', category: '其他收入', description: '废旧包装材料回收', amount: '12,800', balance: '5,476,000', account: '建设银行' },
])

const filteredData = computed(() => {
  if (!flowType.value) return tableData.value
  return tableData.value.filter(r => r.type === flowType.value)
})
</script>

<style scoped>
.page-container { padding: 0; }
.page-header { margin-bottom: 16px; }
.page-header h2 { margin: 0; font-size: 18px; color: #303133; }
.stat-item { text-align: center; padding: 8px 0; }
.stat-label { font-size: 13px; color: #909399; margin-bottom: 6px; }
.stat-value { font-size: 22px; font-weight: 700; color: #303133; }
.stat-value.green { color: #67c23a; }
.stat-value.red { color: #f56c6c; }
.stat-value.blue { color: #409eff; }
</style>
