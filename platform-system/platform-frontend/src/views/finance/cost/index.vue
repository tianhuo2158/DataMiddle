<template>
  <div class="page-container">
    <div class="page-header">
      <h2>成本管理</h2>
    </div>
    <el-card>
      <el-table :data="tableData" stripe border style="width:100%">
        <el-table-column prop="productName" label="商品名称" min-width="180" />
        <el-table-column prop="productCode" label="商品编码" width="140" />
        <el-table-column prop="purchasePrice" label="采购成本" width="120" align="right">
          <template #default="{ row }">¥{{ row.purchasePrice }}</template>
        </el-table-column>
        <el-table-column prop="logisticsCost" label="物流成本" width="120" align="right">
          <template #default="{ row }">¥{{ row.logisticsCost }}</template>
        </el-table-column>
        <el-table-column prop="storageCost" label="仓储成本" width="120" align="right">
          <template #default="{ row }">¥{{ row.storageCost }}</template>
        </el-table-column>
        <el-table-column prop="totalCost" label="总成本" width="120" align="right">
          <template #default="{ row }"><span style="color:#f56c6c;font-weight:600">¥{{ row.totalCost }}</span></template>
        </el-table-column>
        <el-table-column prop="grossMargin" label="毛利率" width="100" align="center">
          <template #default="{ row }"><el-tag :type="row.grossMargin >= 30 ? 'success' : 'warning'">{{ row.grossMargin }}%</el-tag></template>
        </el-table-column>
        <el-table-column prop="month" label="统计月份" width="110" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const tableData = ref([
  { productName: '牛肉（冷鲜）', productCode: 'P001', purchasePrice: '58.00', logisticsCost: '3.20', storageCost: '1.50', totalCost: '62.70', grossMargin: 28, month: '2026-02' },
  { productName: '猪肉（排骨）', productCode: 'P002', purchasePrice: '32.00', logisticsCost: '2.10', storageCost: '1.20', totalCost: '35.30', grossMargin: 35, month: '2026-02' },
  { productName: '羊肉卷', productCode: 'P003', purchasePrice: '45.00', logisticsCost: '2.80', storageCost: '1.40', totalCost: '49.20', grossMargin: 22, month: '2026-02' },
  { productName: '鸡胸肉', productCode: 'P004', purchasePrice: '18.50', logisticsCost: '1.60', storageCost: '0.90', totalCost: '21.00', grossMargin: 40, month: '2026-02' },
  { productName: '三文鱼', productCode: 'P005', purchasePrice: '88.00', logisticsCost: '5.50', storageCost: '2.20', totalCost: '95.70', grossMargin: 31, month: '2026-02' },
])
</script>

<style scoped>
.page-container { padding: 0; }
.page-header { margin-bottom: 16px; }
.page-header h2 { margin: 0; font-size: 18px; color: #303133; }
</style>
