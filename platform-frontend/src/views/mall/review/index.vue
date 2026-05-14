<template>
  <div class="page-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="商品ID">
          <el-input-number v-model="searchForm.productId" :min="1" placeholder="商品ID" clearable style="width:140px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>商品评价管理</span>
          <el-tag type="info" v-if="reviewStat">好评率：{{ reviewStat.positiveRate || '-' }}% | 共{{ reviewStat.totalCount || 0 }}条</el-tag>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="userId" label="用户ID" width="80" align="center" />
        <el-table-column prop="productId" label="商品ID" width="80" align="center" />
        <el-table-column prop="rating" label="评分" width="130" align="center">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled size="small" />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="likeCount" label="点赞数" width="80" align="center" />
        <el-table-column prop="isAnonymous" label="匿名" width="70" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isAnonymous ? 'info' : ''" size="small">{{ row.isAnonymous ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="replyContent" label="商家回复" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.replyContent" style="color:#409eff">{{ row.replyContent }}</span>
            <span v-else style="color:#ccc">未回复</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评价时间" width="155">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleReply(row)">{{ row.replyContent ? '修改回复' : '回复' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyVisible" title="商家回复" width="500px">
      <div v-if="currentReview" style="margin-bottom:12px;padding:12px;background:#f5f7fa;border-radius:6px">
        <div style="font-size:13px;color:#666;margin-bottom:4px">用户评价（{{ currentReview.rating }}星）：</div>
        <div style="color:#333">{{ currentReview.content }}</div>
      </div>
      <el-form label-width="80px">
        <el-form-item label="回复内容">
          <el-input v-model="replyContent" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReply" :loading="actionLoading">发布回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const actionLoading = ref(false)
const tableData = ref<any[]>([])
const replyVisible = ref(false)
const currentReview = ref<any>(null)
const reviewStat = ref<any>(null)
const replyContent = ref('')

const searchForm = reactive({ productId: null as number | null })
const pagination = reactive({ current: 1, size: 10, total: 0 })

const formatTime = (t: string) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  if (!searchForm.productId) {
    ElMessage.warning('请输入商品ID进行查询')
    return
  }
  loading.value = true
  try {
    const [listRes, statRes] = await Promise.all([
      axios.get(`/api/mall/review/list/${searchForm.productId}`, {
        params: { pageNum: pagination.current, pageSize: pagination.size }
      }),
      axios.get(`/api/mall/review/stat/${searchForm.productId}`)
    ])
    if (listRes.data.code === 200) {
      const data = listRes.data.data
      if (Array.isArray(data)) {
        tableData.value = data
        pagination.total = data.length
      } else {
        tableData.value = data.records || data.list || []
        pagination.total = data.total || 0
      }
    }
    if (statRes.data.code === 200) reviewStat.value = statRes.data.data
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleReset = () => { searchForm.productId = null; tableData.value = []; reviewStat.value = null }

const handleReply = (row: any) => {
  currentReview.value = row
  replyContent.value = row.replyContent || ''
  replyVisible.value = true
}

const confirmReply = async () => {
  if (!replyContent.value) { ElMessage.warning('请填写回复内容'); return }
  actionLoading.value = true
  try {
    const res = await axios.post(`/api/mall/review/reply/${currentReview.value.reviewId || currentReview.value.id}`, {
      replyContent: replyContent.value
    })
    if (res.data.code === 200) { ElMessage.success('回复成功'); replyVisible.value = false; loadData() }
    else ElMessage.error(res.data.message)
  } catch { ElMessage.error('操作失败') }
  finally { actionLoading.value = false }
}

onMounted(() => {})
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
