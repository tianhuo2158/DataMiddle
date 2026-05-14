<template>
  <div class="member-tag-container">

    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="s in statCards" :key="s.label">
        <el-card class="stat-card" shadow="never">
          <div class="stat-content">
            <div class="stat-value" :style="{ color: s.color }">{{ s.value }}</div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
          <el-icon class="stat-icon" :style="{ color: s.color }">
            <component :is="s.icon" />
          </el-icon>
        </el-card>
      </el-col>
    </el-row>

    <!-- Tab 主体 -->
    <el-card class="main-card" shadow="never">
      <el-tabs v-model="activeTab" @tab-change="onTabChange">

        <!-- ===== Tab1: 标签定义管理 ===== -->
        <el-tab-pane label="标签定义管理" name="tags">
          <div class="tab-toolbar">
            <div class="toolbar-left">
              <el-select v-model="filterLevel" placeholder="全部层级" clearable style="width:130px" @change="loadTags">
                <el-option label="L1 系统自动" value="L1" />
                <el-option label="L2 RFM分层" value="L2" />
                <el-option label="L3 运营手动" value="L3" />
              </el-select>
            </div>
            <el-button type="primary" :icon="Plus" @click="openTagDialog()">新建标签</el-button>
          </div>

          <!-- 按层级分组展示 -->
          <div v-for="group in groupedTags" :key="group.level" class="tag-group">
            <div class="group-header">
              <el-tag :type="levelTagType(group.level)" size="large" effect="dark">
                {{ group.level }}
              </el-tag>
              <span class="group-title">{{ levelTitle(group.level) }}</span>
              <el-tag type="info" size="small" round>{{ group.items.length }} 个标签</el-tag>
            </div>
            <div class="tag-grid">
              <el-card
                v-for="tag in group.items"
                :key="tag.id"
                class="tag-card"
                shadow="hover"
                :body-style="{ padding: '14px' }"
              >
                <div class="tag-card-top">
                  <el-tag :color="tag.tagColor" effect="dark" size="default" class="tag-badge">
                    {{ tag.tagName }}
                  </el-tag>
                  <el-switch
                    v-model="tag.isEnabled"
                    :active-value="1"
                    :inactive-value="0"
                    size="small"
                    @change="toggleTag(tag)"
                  />
                </div>
                <div class="tag-code">{{ tag.tagCode }}</div>
                <div class="tag-desc">{{ tag.description || '-' }}</div>
                <div class="tag-actions">
                  <el-tooltip content="查看会员">
                    <el-button
                      size="small"
                      text
                      :icon="User"
                      @click="viewTagMembers(tag)"
                    >{{ tagMemberCount(tag.tagCode) }}</el-button>
                  </el-tooltip>
                  <el-button size="small" text :icon="Edit" @click="openTagDialog(tag)">编辑</el-button>
                  <el-button size="small" text :icon="Delete" type="danger" @click="handleDeleteTag(tag)">删除</el-button>
                </div>
              </el-card>
            </div>
          </div>
          <el-empty v-if="!allTags.length" description="暂无标签" />
        </el-tab-pane>

        <!-- ===== Tab2: 会员打标 ===== -->
        <el-tab-pane label="会员打标管理" name="member">
          <div class="tab-toolbar">
            <el-input
              v-model="memberIdInput"
              placeholder="输入会员ID查询标签"
              style="width:220px"
              clearable
              @keyup.enter="loadMemberTags"
            />
            <el-button type="primary" :icon="Search" @click="loadMemberTags">查询</el-button>
            <el-divider direction="vertical" />
            <el-button type="success" :icon="Plus" @click="openAddTagDialog" :disabled="!memberIdInput">手动打标</el-button>
            <el-button type="warning" :icon="Lightning" @click="triggerAutoTagging">触发自动打标</el-button>
          </div>

          <div v-if="memberTags.length" class="member-tag-result">
            <div class="member-id-label">会员 ID：<strong>{{ currentMemberId }}</strong> 的标签列表</div>
            <el-table :data="memberTags" stripe border size="small" class="mt-12">
              <el-table-column label="标签编码" prop="tagCode" width="200">
                <template #default="{ row }">
                  <el-tag :color="getTagColor(row.tagCode)" effect="dark">{{ row.tagCode }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="标签值" prop="tagValue" width="120">
                <template #default="{ row }">
                  <el-tag v-if="row.tagValue" type="info" size="small">{{ row.tagValue }}</el-tag>
                  <span v-else class="text-gray">-</span>
                </template>
              </el-table-column>
              <el-table-column label="来源" prop="source" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.source === 'AUTO' ? 'primary' : 'warning'" size="small">
                    {{ row.source === 'AUTO' ? '自动' : '手动' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作人" prop="operator" width="120" />
              <el-table-column label="打标时间" prop="createTime" width="160" />
              <el-table-column label="过期时间" prop="expireTime" width="160">
                <template #default="{ row }">
                  <span :class="{ 'text-orange': isExpiringSoon(row.expireTime) }">
                    {{ row.expireTime || '永久有效' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" fixed="right">
                <template #default="{ row }">
                  <el-button size="small" text type="danger" @click="handleRemoveTag(row)">移除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <el-empty v-else-if="memberIdInput && memberSearched" description="该会员暂无标签" />
          <el-empty v-else description="请输入会员ID查询" />
        </el-tab-pane>

        <!-- ===== Tab3: 标签统计 ===== -->
        <el-tab-pane label="标签统计" name="statistics">
          <div class="tab-toolbar">
            <el-button :icon="Refresh" @click="loadStatistics">刷新数据</el-button>
          </div>
          <el-table :data="statistics" stripe border size="default" class="statistics-table">
            <el-table-column type="index" label="#" width="50" />
            <el-table-column label="标签层级" prop="tagLevel" width="120">
              <template #default="{ row }">
                <el-tag :type="levelTagType(row.tagLevel)" effect="plain">{{ row.tagLevel }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="标签分类" prop="tagCategory" width="130" />
            <el-table-column label="标签编码" prop="tagCode" />
            <el-table-column label="标签名称" prop="tagName">
              <template #default="{ row }">
                <el-tag :color="row.tagColor" effect="dark" size="small">{{ row.tagName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="会员数量" prop="memberCount" width="120" sortable>
              <template #default="{ row }">
                <span class="count-num">{{ row.memberCount }}</span>
              </template>
            </el-table-column>
            <el-table-column label="占比" width="200">
              <template #default="{ row }">
                <el-progress
                  :percentage="calcPercent(row.memberCount)"
                  :stroke-width="10"
                  status="success"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

      </el-tabs>
    </el-card>

    <!-- ===== 新建/编辑标签 Dialog ===== -->
    <el-dialog
      v-model="tagDialogVisible"
      :title="editingTag.id ? '编辑标签' : '新建标签'"
      width="520px"
      destroy-on-close
    >
      <el-form :model="editingTag" :rules="tagRules" ref="tagFormRef" label-width="90px">
        <el-form-item label="标签编码" prop="tagCode">
          <el-input v-model="editingTag.tagCode" placeholder="如 BIG_CUSTOMER" :disabled="!!editingTag.id" />
        </el-form-item>
        <el-form-item label="标签名称" prop="tagName">
          <el-input v-model="editingTag.tagName" placeholder="如 大客户" />
        </el-form-item>
        <el-form-item label="标签层级" prop="tagLevel">
          <el-select v-model="editingTag.tagLevel" style="width:100%">
            <el-option label="L1 系统自动" value="L1" />
            <el-option label="L2 RFM分层" value="L2" />
            <el-option label="L3 运营手动" value="L3" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签分类" prop="tagCategory">
          <el-select v-model="editingTag.tagCategory" style="width:100%">
            <el-option label="CONSUMPTION 消费能力" value="CONSUMPTION" />
            <el-option label="FREQUENCY 消费频次" value="FREQUENCY" />
            <el-option label="LIFECYCLE 生命周期" value="LIFECYCLE" />
            <el-option label="RFM 分层" value="RFM" />
            <el-option label="FESTIVAL 节日偏好" value="FESTIVAL" />
            <el-option label="MANUAL 手动" value="MANUAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签颜色">
          <el-color-picker v-model="editingTag.tagColor" show-alpha />
          <span class="color-preview ml-8">
            <el-tag :color="editingTag.tagColor" effect="dark">预览</el-tag>
          </span>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editingTag.description" type="textarea" :rows="2" placeholder="标签说明（可选）" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="editingTag.sortOrder" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="tagDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitTagForm">保存</el-button>
      </template>
    </el-dialog>

    <!-- ===== 手动打标 Dialog ===== -->
    <el-dialog v-model="addTagDialogVisible" title="手动打标" width="440px" destroy-on-close>
      <el-form :model="addTagForm" label-width="80px">
        <el-form-item label="会员ID">
          <el-input v-model="addTagForm.memberId" disabled />
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="addTagForm.tagCode" placeholder="选择标签" filterable style="width:100%">
            <el-option
              v-for="t in l3Tags"
              :key="t.tagCode"
              :label="t.tagName + ' (' + t.tagCode + ')'"
              :value="t.tagCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="标签值">
          <el-input v-model="addTagForm.tagValue" placeholder="可选，如 HIGH/VIP" />
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="addTagForm.operator" placeholder="运营人员姓名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addTagDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitAddTag">确认打标</el-button>
      </template>
    </el-dialog>

    <!-- ===== 标签会员列表 Dialog ===== -->
    <el-dialog v-model="tagMembersDialogVisible" :title="'「' + viewingTagName + '」会员列表'" width="500px">
      <div class="member-id-list">
        <el-tag v-for="id in tagMemberIds" :key="id" class="member-id-tag" type="info">{{ id }}</el-tag>
        <el-empty v-if="!tagMemberIds.length" description="暂无会员" />
      </div>
      <template #footer>
        <el-button @click="tagMembersDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import {
  Plus, Edit, Delete, Search, Refresh, User
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const BASE = '/api/mall/member-tag'

// ===== 状态 =====
const activeTab = ref('tags')
const filterLevel = ref('')
const allTags = ref<any[]>([])
const statistics = ref<any[]>([])
const memberTags = ref<any[]>([])
const memberIdInput = ref('')
const currentMemberId = ref<number | null>(null)
const memberSearched = ref(false)

// 统计：tagCode → memberCount
const tagCountMap = ref<Record<string, number>>({})

// 标签 Dialog
const tagDialogVisible = ref(false)
const editingTag = ref<any>({})
const tagFormRef = ref<any>()
const saving = ref(false)

// 打标 Dialog
const addTagDialogVisible = ref(false)
const addTagForm = ref<any>({ memberId: '', tagCode: '', tagValue: '', operator: 'admin' })

// 查看会员 Dialog
const tagMembersDialogVisible = ref(false)
const viewingTagName = ref('')
const tagMemberIds = ref<number[]>([])

const tagRules = {
  tagCode: [{ required: true, message: '请填写标签编码' }],
  tagName: [{ required: true, message: '请填写标签名称' }],
  tagLevel: [{ required: true, message: '请选择层级' }],
  tagCategory: [{ required: true, message: '请选择分类' }]
}

// Lightning icon fallback
const Lightning = {
  name: 'Lightning',
  render() {
    return {
      type: 'svg',
      props: { viewBox: '0 0 24 24', fill: 'currentColor', width: '1em', height: '1em' },
      children: [{ type: 'path', props: { d: 'M13 2L3 14h9l-1 8 10-12h-9z' } }]
    }
  }
}

// ===== 统计卡片 =====
const statCards = computed(() => {
  const total = allTags.value.length
  const l1 = allTags.value.filter(t => t.tagLevel === 'L1').length
  const l2 = allTags.value.filter(t => t.tagLevel === 'L2').length
  const l3 = allTags.value.filter(t => t.tagLevel === 'L3').length
  return [
    { label: '标签总数', value: total, color: '#409EFF', icon: 'Collection' },
    { label: 'L1 系统自动', value: l1, color: '#67C23A', icon: 'Cpu' },
    { label: 'L2 RFM分层', value: l2, color: '#E6A23C', icon: 'TrendCharts' },
    { label: 'L3 运营手动', value: l3, color: '#F56C6C', icon: 'EditPen' },
  ]
})

// ===== 分组标签 =====
const groupedTags = computed(() => {
  const levels = filterLevel.value ? [filterLevel.value] : ['L1', 'L2', 'L3']
  return levels.map(level => ({
    level,
    items: allTags.value.filter(t => t.tagLevel === level)
  })).filter(g => g.items.length > 0)
})

// L3 标签（用于手动打标）
const l3Tags = computed(() => allTags.value.filter(t => t.tagLevel === 'L3'))

// ===== 加载数据 =====
async function loadTags() {
  try {
    const url = filterLevel.value
      ? `${BASE}/by-level?level=${filterLevel.value}`
      : `${BASE}/list`
    const { data } = await axios.get(url)
    allTags.value = data.data || []
  } catch {
    ElMessage.error('加载标签失败')
  }
}

async function loadStatistics() {
  try {
    const { data } = await axios.get(`${BASE}/statistics`)
    statistics.value = data.data || []
    // 更新 tagCountMap
    statistics.value.forEach((s: any) => {
      tagCountMap.value[s.tagCode] = s.memberCount
    })
  } catch {
    ElMessage.error('加载统计失败')
  }
}

async function loadMemberTags() {
  if (!memberIdInput.value) return
  try {
    const id = parseInt(memberIdInput.value)
    const { data } = await axios.get(`${BASE}/member/${id}`)
    memberTags.value = data.data || []
    currentMemberId.value = id
    memberSearched.value = true
  } catch {
    ElMessage.error('查询会员标签失败')
  }
}

function onTabChange(tab: string) {
  if (tab === 'statistics') loadStatistics()
}

// ===== 标签管理 =====
function openTagDialog(tag?: any) {
  editingTag.value = tag
    ? { ...tag }
    : { tagCode: '', tagName: '', tagLevel: 'L3', tagCategory: 'MANUAL', tagColor: '#409EFF', sortOrder: 0 }
  tagDialogVisible.value = true
}

async function submitTagForm() {
  await tagFormRef.value?.validate()
  saving.value = true
  try {
    if (editingTag.value.id) {
      await axios.put(`${BASE}/update`, editingTag.value)
      ElMessage.success('更新成功')
    } else {
      await axios.post(`${BASE}/create`, editingTag.value)
      ElMessage.success('创建成功')
    }
    tagDialogVisible.value = false
    await loadTags()
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || '操作失败')
  } finally {
    saving.value = false
  }
}

async function toggleTag(tag: any) {
  try {
    await axios.put(`${BASE}/update`, { id: tag.id, isEnabled: tag.isEnabled })
    ElMessage.success(tag.isEnabled ? '已启用' : '已禁用')
  } catch {
    tag.isEnabled = tag.isEnabled === 1 ? 0 : 1
    ElMessage.error('操作失败')
  }
}

async function handleDeleteTag(tag: any) {
  await ElMessageBox.confirm(`确认删除标签「${tag.tagName}」？`, '警告', { type: 'warning' })
  try {
    await axios.delete(`${BASE}/${tag.id}`)
    ElMessage.success('删除成功')
    await loadTags()
  } catch {
    ElMessage.error('删除失败')
  }
}

// ===== 查看标签会员 =====
async function viewTagMembers(tag: any) {
  viewingTagName.value = tag.tagName
  try {
    const { data } = await axios.get(`${BASE}/members-by-tag?tagCode=${tag.tagCode}`)
    tagMemberIds.value = data.data || []
    tagMembersDialogVisible.value = true
  } catch {
    ElMessage.error('查询失败')
  }
}

// ===== 手动打标 =====
function openAddTagDialog() {
  addTagForm.value = {
    memberId: memberIdInput.value,
    tagCode: '',
    tagValue: '',
    operator: 'admin'
  }
  addTagDialogVisible.value = true
}

async function submitAddTag() {
  if (!addTagForm.value.tagCode) { ElMessage.warning('请选择标签'); return }
  saving.value = true
  try {
    await axios.post(`${BASE}/add`, {
      memberId: String(addTagForm.value.memberId),
      tagCode: addTagForm.value.tagCode,
      tagValue: addTagForm.value.tagValue,
      operator: addTagForm.value.operator
    })
    ElMessage.success('打标成功')
    addTagDialogVisible.value = false
    await loadMemberTags()
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || '打标失败')
  } finally {
    saving.value = false
  }
}

async function handleRemoveTag(row: any) {
  await ElMessageBox.confirm(`确认移除标签「${row.tagCode}」？`, '提示', { type: 'warning' })
  try {
    await axios.delete(`${BASE}/remove?memberId=${currentMemberId.value}&tagCode=${row.tagCode}`)
    ElMessage.success('已移除')
    await loadMemberTags()
  } catch {
    ElMessage.error('移除失败')
  }
}

// ===== 触发自动打标 =====
async function triggerAutoTagging() {
  try {
    await ElMessageBox.confirm('将触发全量自动打标任务（消费能力/RFM/生命周期），可能需要较长时间，确认执行？', '确认', { type: 'warning' })
    const { data } = await axios.post(`${BASE}/trigger-auto-tagging`)
    ElMessage.success('自动打标任务已触发，后台执行中')
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error('触发失败')
  }
}

// ===== 工具函数 =====
function levelTagType(level: string) {
  const map: Record<string, any> = { L1: 'success', L2: 'warning', L3: 'danger' }
  return map[level] || 'info'
}

function levelTitle(level: string) {
  const map: Record<string, string> = {
    L1: '系统自动标签（消费能力 / 生命周期）',
    L2: 'RFM 自动分层标签',
    L3: '运营手动标签（节日偏好 / 客户性质）'
  }
  return map[level] || ''
}

function tagMemberCount(tagCode: string) {
  return tagCountMap.value[tagCode] ?? '-'
}

function getTagColor(tagCode: string) {
  const tag = allTags.value.find(t => t.tagCode === tagCode)
  return tag?.tagColor || '#409EFF'
}

function isExpiringSoon(expireTime: string | null) {
  if (!expireTime) return false
  const diff = new Date(expireTime).getTime() - Date.now()
  return diff > 0 && diff < 7 * 24 * 3600 * 1000
}

const maxMemberCount = computed(() => {
  const counts = statistics.value.map((s: any) => s.memberCount || 0)
  return Math.max(...counts, 1)
})

function calcPercent(count: number) {
  return Math.round((count / maxMemberCount.value) * 100)
}

// ===== 初始化 =====
onMounted(async () => {
  await loadTags()
  await loadStatistics()
})
</script>

<style scoped>
.member-tag-container {
  padding: 16px;
}

/* 统计卡片 */
.stat-row {
  margin-bottom: 16px;
}
.stat-card {
  position: relative;
  overflow: hidden;
}
.stat-content {
  position: relative;
  z-index: 1;
}
.stat-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
}
.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}
.stat-icon {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 40px;
  opacity: 0.15;
}

/* 主 Card */
.main-card {
  min-height: 500px;
}

/* 工具栏 */
.tab-toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.toolbar-left {
  flex: 1;
  display: flex;
  gap: 10px;
}

/* 标签分组 */
.tag-group {
  margin-bottom: 24px;
}
.group-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
}
.group-title {
  font-size: 13px;
  color: #606266;
  flex: 1;
}
.tag-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 12px;
}
.tag-card {
  transition: transform 0.2s;
}
.tag-card:hover {
  transform: translateY(-2px);
}
.tag-card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.tag-badge {
  font-size: 13px;
  font-weight: 600;
}
.tag-code {
  font-size: 11px;
  color: #909399;
  font-family: monospace;
  margin-bottom: 4px;
}
.tag-desc {
  font-size: 12px;
  color: #606266;
  min-height: 18px;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.tag-actions {
  display: flex;
  align-items: center;
  gap: 0;
  border-top: 1px solid #f0f0f0;
  padding-top: 8px;
}

/* 会员标签结果 */
.member-tag-result {
  margin-top: 8px;
}
.member-id-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}
.mt-12 {
  margin-top: 12px;
}
.text-gray { color: #c0c4cc; }
.text-orange { color: #E6A23C; }

/* 统计表 */
.statistics-table {
  margin-top: 8px;
}
.count-num {
  font-size: 16px;
  font-weight: 600;
  color: #409EFF;
}

/* 颜色选择器 */
.color-preview {
  margin-left: 10px;
}
.ml-8 {
  margin-left: 8px;
}

/* 会员ID列表 */
.member-id-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  min-height: 60px;
  padding: 4px;
}
.member-id-tag {
  cursor: default;
}
</style>
