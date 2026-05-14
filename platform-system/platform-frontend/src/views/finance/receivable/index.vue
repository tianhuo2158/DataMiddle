<template>
  <div class="page-container">
    <div class="page-header">
      <h2>应收账款</h2>
    </div>
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">本月应收总额</div><div class="stat-value blue">¥ 2,568,000</div></div></el-card></el-col>
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">已收金额</div><div class="stat-value green">¥ 2,102,400</div></div></el-card></el-col>
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">未收金额</div><div class="stat-value orange">¥ 465,600</div></div></el-card></el-col>
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">坏账风险</div><div class="stat-value red">¥ 28,000</div></div></el-card></el-col>
    </el-row>
    <el-card>
      <el-table :data="tableData" stripe border style="width:100%">
        <el-table-column prop="customerName" label="客户名称" min-width="160" />
        <el-table-column prop="orderNo" label="订单号" width="150" />
        <el-table-column prop="amount" label="应收金额" width="130" align="right">
          <template #default="{ row }">¥{{ row.amount }}</template>
        </el-table-column>
        <el-table-column prop="receivedAmount" label="已收金额" width="130" align="right">
          <template #default="{ row }"><span style="color:#67c23a">¥{{ row.receivedAmount }}</span></template>
        </el-table-column>
        <el-table-column prop="balance" label="未收余额" width="130" align="right">
          <template #default="{ row }"><span style="color:#f56c6c">¥{{ row.balance }}</span></template>
        </el-table-column>
        <el-table-column prop="dueDate" label="到期日" width="110" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '已收清' ? 'success' : row.status === '逾期' ? 'danger' : 'warning'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const tableData = ref([
  { customerName: '深圳连锁超市集团', orderNo: 'SO-2026020001', amount: '568,000', receivedAmount: '568,000', balance: '0', dueDate: '2026-02-28', status: '已收清' },
  { customerName: '广州餐饮连锁公司', orderNo: 'SO-2026020002', amount: '328,400', receivedAmount: '200,000', balance: '128,400', dueDate: '2026-03-15', status: '未收清' },
  { customerName: '北京商贸有限公司', orderNo: 'SO-2026020003', amount: '425,600', receivedAmount: '425,600', balance: '0', dueDate: '2026-03-01', status: '已收清' },
  { customerName: '上海零售连锁店', orderNo: 'SO-2026020004', amount: '186,000', receivedAmount: '158,000', balance: '28,000', dueDate: '2026-02-15', status: '逾期' },
  { customerName: '成都批发市场', orderNo: 'SO-2026020005', amount: '309,000', receivedAmount: '309,000', balance: '0', dueDate: '2026-03-10', status: '已收清' },
])
</script>

<style scoped>
.page-container { padding: 0; }
.page-header { margin-bottom: 16px; }
.page-header h2 { margin: 0; font-size: 18px; color: #303133; }
.stat-item { text-align: center; padding: 8px 0; }
.stat-label { font-size: 13px; color: #909399; margin-bottom: 6px; }
.stat-value { font-size: 22px; font-weight: 700; }
.stat-value.blue { color: #409eff; }
.stat-value.green { color: #67c23a; }
.stat-value.orange { color: #e6a23c; }
.stat-value.red { color: #f56c6c; }
</style>
