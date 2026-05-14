<template>
  <div class="page-container">
    <div class="page-header">
      <h2>应付账款</h2>
    </div>
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">本月应付总额</div><div class="stat-value red">¥ 1,285,600</div></div></el-card></el-col>
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">已付金额</div><div class="stat-value green">¥ 986,400</div></div></el-card></el-col>
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">未付金额</div><div class="stat-value orange">¥ 299,200</div></div></el-card></el-col>
      <el-col :span="6"><el-card shadow="hover"><div class="stat-item"><div class="stat-label">逾期账款</div><div class="stat-value red">¥ 45,800</div></div></el-card></el-col>
    </el-row>
    <el-card>
      <el-table :data="tableData" stripe border style="width:100%">
        <el-table-column prop="supplierName" label="供应商" min-width="160" />
        <el-table-column prop="invoiceNo" label="发票号" width="140" />
        <el-table-column prop="amount" label="应付金额" width="130" align="right">
          <template #default="{ row }">¥{{ row.amount }}</template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="已付金额" width="130" align="right">
          <template #default="{ row }"><span style="color:#67c23a">¥{{ row.paidAmount }}</span></template>
        </el-table-column>
        <el-table-column prop="balance" label="未付余额" width="130" align="right">
          <template #default="{ row }"><span style="color:#f56c6c">¥{{ row.balance }}</span></template>
        </el-table-column>
        <el-table-column prop="dueDate" label="到期日" width="110" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '已结清' ? 'success' : row.status === '逾期' ? 'danger' : 'warning'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const tableData = ref([
  { supplierName: '北京肉类供应商', invoiceNo: 'INV-2026020001', amount: '285,600', paidAmount: '285,600', balance: '0', dueDate: '2026-02-28', status: '已结清' },
  { supplierName: '上海水产贸易公司', invoiceNo: 'INV-2026020002', amount: '198,400', paidAmount: '150,000', balance: '48,400', dueDate: '2026-03-15', status: '未结清' },
  { supplierName: '广州蔬果批发中心', invoiceNo: 'INV-2026020003', amount: '125,800', paidAmount: '125,800', balance: '0', dueDate: '2026-03-01', status: '已结清' },
  { supplierName: '成都调味品供应商', invoiceNo: 'INV-2026020004', amount: '86,200', paidAmount: '40,400', balance: '45,800', dueDate: '2026-02-20', status: '逾期' },
  { supplierName: '杭州冷链物流公司', invoiceNo: 'INV-2026020005', amount: '156,000', paidAmount: '156,000', balance: '0', dueDate: '2026-03-10', status: '已结清' },
])
</script>

<style scoped>
.page-container { padding: 0; }
.page-header { margin-bottom: 16px; }
.page-header h2 { margin: 0; font-size: 18px; color: #303133; }
.stat-item { text-align: center; padding: 8px 0; }
.stat-label { font-size: 13px; color: #909399; margin-bottom: 6px; }
.stat-value { font-size: 22px; font-weight: 700; }
.stat-value.red { color: #f56c6c; }
.stat-value.green { color: #67c23a; }
.stat-value.orange { color: #e6a23c; }
</style>
