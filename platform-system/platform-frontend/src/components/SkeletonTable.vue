<template>
  <div class="skeleton-table">
    <!-- 表头骨架 -->
    <div class="skeleton-header">
      <div 
        v-for="col in columns" 
        :key="col"
        class="skeleton-header-cell"
        :style="{ width: col.width || 'auto' }"
      >
        <el-skeleton :rows="1" animated />
      </div>
    </div>
    
    <!-- 表格内容骨架 -->
    <div class="skeleton-body">
      <div 
        v-for="row in rows" 
        :key="row" 
        class="skeleton-row"
      >
        <div 
          v-for="col in columns" 
          :key="col"
          class="skeleton-cell"
          :style="{ width: col.width || 'auto' }"
        >
          <el-skeleton :rows="1" animated />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  rows?: number
  columns?: number
}

const props = withDefaults(defineProps<Props>(), {
  rows: 10,
  columns: 6
})
</script>

<style scoped lang="scss">
.skeleton-table {
  padding: 20px;
  
  .skeleton-header {
    display: flex;
    gap: 10px;
    margin-bottom: 16px;
    padding: 12px;
    background: #f5f7fa;
    border-radius: 4px;
    
    .skeleton-header-cell {
      flex: 1;
    }
  }
  
  .skeleton-body {
    .skeleton-row {
      display: flex;
      gap: 10px;
      margin-bottom: 12px;
      padding: 12px;
      background: white;
      border: 1px solid #ebeef5;
      border-radius: 4px;
      
      .skeleton-cell {
        flex: 1;
      }
    }
  }
}
</style>
