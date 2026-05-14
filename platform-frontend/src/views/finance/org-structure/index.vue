<template>
  <div class="org-structure-page">
    <!-- 顶部工具栏 -->
    <div class="page-toolbar">
      <div class="toolbar-left">
        <h2 class="page-title">
          <el-icon><OfficeBuilding /></el-icon>
          组织架构管理
        </h2>
        <el-tag type="info" size="small" class="ml-8">{{ lockedPlatforms.size }}个平台已锁定</el-tag>
      </div>
      <div class="toolbar-right">
        <el-tooltip content="拖拽说明：未锁定状态下，股东/法人可跨平台、跨公司自由拖拽；锁定后只能在平台内拖拽">
          <el-button :icon="QuestionFilled" circle size="small" />
        </el-tooltip>
        <el-tag v-if="hasUnsaved" type="warning" size="small" class="unsaved-tag">有未保存的修改</el-tag>
        <el-button type="success" :icon="Check" :loading="saving" @click="saveToServer">保存</el-button>
        <el-button type="primary" :icon="Plus" @click="openAddMember(null, null)">新建成员</el-button>
        <el-button :icon="Refresh" @click="loadData">刷新</el-button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-mask">
      <el-icon class="loading-icon"><Loading /></el-icon>
      <span>加载中...</span>
    </div>

    <!-- 平台列表 -->
    <div v-else class="platforms-container">
      <div
        v-for="platform in platforms"
        :key="platform.id"
        class="platform-card"
        :class="{ locked: lockedPlatforms.has(platform.id) }"
      >
        <!-- 平台头部 -->
        <div class="platform-header">
          <div class="platform-title-area">
            <span class="platform-code">{{ platform.code }}</span>
            <span class="platform-name">{{ platform.name }}</span>
            <el-tag size="small" class="company-count">{{ platform.companies.length }}家公司</el-tag>
          </div>
          <div class="platform-actions">
            <el-tooltip :content="lockedPlatforms.has(platform.id) ? '点击解锁（允许跨平台拖拽）' : '点击锁定（仅允许平台内拖拽）'">
              <el-button
                :type="lockedPlatforms.has(platform.id) ? 'danger' : 'success'"
                size="small"
                :icon="lockedPlatforms.has(platform.id) ? Lock : Unlock"
                @click="toggleLock(platform.id)"
              >
                {{ lockedPlatforms.has(platform.id) ? '已锁定' : '未锁定' }}
              </el-button>
            </el-tooltip>
            <el-button size="small" :icon="Plus" @click="openAddCompany(platform)">添加公司</el-button>
          </div>
        </div>

        <!-- 公司列表 -->
        <div class="companies-row">
          <div
            v-for="company in platform.companies"
            :key="company.id"
            class="company-card"
          >
            <div class="company-header">
              <div class="company-name-area">
                <span class="company-code">{{ company.code }}</span>
                <el-tooltip :content="company.name" placement="top">
                  <span class="company-name">{{ truncate(company.name, 10) }}</span>
                </el-tooltip>
                <el-tag size="small" type="info">{{ company.type || '有限责任公司' }}</el-tag>
              </div>
              <div class="company-btn-group">
                <el-button size="small" link :icon="EditPen" @click="editCompany(platform, company)" />
                <el-button size="small" link type="danger" :icon="Delete" @click="deleteCompany(platform, company)" />
                <el-button size="small" link :icon="Plus" @click="openAddMember(platform, company)" />
              </div>
            </div>

            <!-- 法人区域 -->
            <div class="legal-person-zone zone-box">
              <div class="zone-label"><el-icon><User /></el-icon> 法人</div>
              <draggable
                :list="company.legalPersons"
                :group="getDragGroup(platform)"
                :item-key="(item) => item.id"
                class="drag-area legal-drag"
                ghost-class="ghost-item"
                chosen-class="chosen-item"
                filter=".no-drag"
                :prevent-on-filter="false"
                @start="onDragStart($event, platform, company, 'legal')"
                @add="onDragAdd($event, platform, company, 'legal')"
              >
                <template #item="{ element }">
                  <div class="member-tag member-legal" :data-member-id="element.id">
                    <el-icon class="drag-icon"><Rank /></el-icon>
                    <span class="member-name">{{ element.name }}</span>
                    <div class="member-actions no-drag">
                      <el-icon class="action-icon" @click.stop="editMember(element, platform, company, 'legal')"><EditPen /></el-icon>
                      <el-icon class="action-icon danger" @click.stop="deleteMember(element, platform, company, 'legal')"><Delete /></el-icon>
                    </div>
                  </div>
                </template>
                <template #footer>
                  <div v-if="company.legalPersons.length === 0" class="empty-drop-hint">拖入法人</div>
                </template>
              </draggable>
            </div>

            <!-- 股东区域 -->
            <div class="shareholders-zone zone-box">
              <div class="zone-label"><el-icon><UserFilled /></el-icon> 股东</div>
              <draggable
                :list="company.shareholders"
                :group="getDragGroup(platform)"
                :item-key="(item) => item.id"
                class="drag-area shareholder-drag"
                ghost-class="ghost-item"
                chosen-class="chosen-item"
                filter=".no-drag"
                :prevent-on-filter="false"
                @start="onDragStart($event, platform, company, 'shareholder')"
                @add="onDragAdd($event, platform, company, 'shareholder')"
              >
                <template #item="{ element }">
                  <div class="member-tag member-shareholder" :data-member-id="element.id">
                    <el-icon class="drag-icon"><Rank /></el-icon>
                    <span class="member-name">{{ element.name }}</span>
                    <span v-if="element.ratio" class="member-ratio">{{ element.ratio }}</span>
                    <div class="member-actions no-drag">
                      <el-icon class="action-icon" @click.stop="editMember(element, platform, company, 'shareholder')"><EditPen /></el-icon>
                      <el-icon class="action-icon danger" @click.stop="deleteMember(element, platform, company, 'shareholder')"><Delete /></el-icon>
                    </div>
                  </div>
                </template>
                <template #footer>
                  <div v-if="company.shareholders.length === 0" class="empty-drop-hint">拖入股东</div>
                </template>
              </draggable>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-if="platform.companies.length === 0" class="no-company">
            <el-empty description="暂无公司，点击添加" :image-size="50" />
          </div>
        </div>
      </div>
    </div>

    <!-- 新建/编辑成员对话框 -->
    <el-dialog v-model="memberDialogVisible" :title="memberDialogTitle" width="480px" destroy-on-close>
      <el-form :model="memberForm" :rules="memberRules" ref="memberFormRef" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="memberForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="类型" prop="role">
          <el-radio-group v-model="memberForm.role">
            <el-radio value="shareholder">股东</el-radio>
            <el-radio value="legal">法人</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="memberForm.role === 'shareholder'" label="持股比例">
          <el-input v-model="memberForm.ratio" placeholder="如：60% 或 60.00%" />
        </el-form-item>
        <el-form-item label="所属平台">
          <el-select v-model="memberForm.platformId" placeholder="选择平台" @change="onPlatformChange">
            <el-option v-for="p in platforms" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属公司">
          <el-select v-model="memberForm.companyId" placeholder="选择公司">
            <el-option v-for="c in currentPlatformCompanies" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="memberForm.remark" type="textarea" :rows="2" placeholder="备注信息（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="memberDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveMember">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新建/编辑公司对话框 -->
    <el-dialog v-model="companyDialogVisible" :title="companyDialogTitle" width="520px" destroy-on-close>
      <el-form :model="companyForm" :rules="companyRules" ref="companyFormRef" label-width="80px">
        <el-form-item label="公司代码" prop="code">
          <el-input v-model="companyForm.code" placeholder="如 0101" />
        </el-form-item>
        <el-form-item label="公司名称" prop="name">
          <el-input v-model="companyForm.name" placeholder="公司全称" />
        </el-form-item>
        <el-form-item label="公司性质">
          <el-select v-model="companyForm.type" placeholder="选择公司性质">
            <el-option label="有限责任公司" value="有限责任公司" />
            <el-option label="合作社" value="合作社" />
            <el-option label="个体工商户" value="个体工商户" />
            <el-option label="分公司" value="分公司" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="主营业务">
          <el-input v-model="companyForm.business" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="companyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCompany">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import draggable from 'vuedraggable'
import {
  OfficeBuilding, Plus, Refresh, Lock, Unlock, EditPen, Delete,
  User, UserFilled, Rank, QuestionFilled, Check, Loading
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// ==================== 数据类型 ====================
interface Member {
  id: string
  name: string
  ratio?: string
  remark?: string
}

interface Company {
  id: string
  code: string
  name: string
  type: string
  business?: string
  legalPersons: Member[]
  shareholders: Member[]
}

interface Platform {
  id: string
  code: string
  name: string
  companies: Company[]
}

// ==================== API ====================
const API_BASE = '/api/finance/org-structure'

async function fetchOrgData(): Promise<Platform[]> {
  const res = await axios.get(`${API_BASE}/list`)
  if (res.data && res.data.code === 200) {
    return res.data.data || []
  }
  throw new Error(res.data?.message || '加载失败')
}

async function postSaveOrgData(data: Platform[]): Promise<void> {
  const res = await axios.post(`${API_BASE}/save`, { platforms: data })
  if (!res.data || res.data.code !== 200) {
    throw new Error(res.data?.message || '保存失败')
  }
}

// ==================== 响应式状态 ====================
const loading = ref(false)
const saving = ref(false)
const hasUnsaved = ref(false)
const platforms = reactive<Platform[]>([])
const lockedPlatforms = reactive<Set<string>>(new Set())

// 拖拽事件记录
const dragSourcePlatformId = ref<string | null>(null)

// ==================== 加载数据 ====================
async function loadData() {
  loading.value = true
  try {
    const data = await fetchOrgData()
    platforms.splice(0, platforms.length, ...data)
    hasUnsaved.value = false
    ElMessage.success('数据已加载')
  } catch (e: any) {
    ElMessage.error('加载失败：' + (e.message || '网络错误'))
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})

// ==================== 保存到服务器 ====================
async function saveToServer() {
  saving.value = true
  try {
    await postSaveOrgData(platforms)
    hasUnsaved.value = false
    ElMessage.success('已保存到服务器')
  } catch (e: any) {
    ElMessage.error('保存失败：' + (e.message || '网络错误'))
  } finally {
    saving.value = false
  }
}

// ==================== 拖拽处理 ====================
function getDragGroup(platform: Platform) {
  const isLocked = lockedPlatforms.has(platform.id)
  const groupName = isLocked ? `members-platform-${platform.id}` : 'members-global'
  return { name: groupName, pull: true, put: true }
}

function onDragStart(evt: any, sourcePlatform: Platform, sourceCompany: Company, zone: 'legal' | 'shareholder') {
  dragSourcePlatformId.value = sourcePlatform.id
  hasUnsaved.value = true
}

function onDragAdd(evt: any, targetPlatform: Platform, targetCompany: Company, zone: 'legal' | 'shareholder') {
  hasUnsaved.value = true
  if (dragSourcePlatformId.value && dragSourcePlatformId.value !== targetPlatform.id) {
    ElMessage.success(`已移动到 ${targetPlatform.name}`)
  }
}

// ==================== 锁定/解锁 ====================
function toggleLock(platformId: string) {
  if (lockedPlatforms.has(platformId)) {
    lockedPlatforms.delete(platformId)
    ElMessage.success('平台已解锁，成员可跨平台拖拽')
  } else {
    lockedPlatforms.add(platformId)
    ElMessage.success('平台已锁定，成员仅限平台内拖拽')
  }
}

// ==================== ID生成（新增时临时ID） ====================
let _idSeq = Date.now()
const genTempId = () => `tmp_${++_idSeq}`

// ==================== 成员对话框 ====================
const memberDialogVisible = ref(false)
const memberDialogTitle = ref('新建成员')
const memberFormRef = ref()
const memberForm = reactive({
  id: '',
  name: '',
  role: 'shareholder' as 'shareholder' | 'legal',
  ratio: '',
  platformId: '',
  companyId: '',
  remark: '',
  _editTarget: null as any
})
const memberRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择类型', trigger: 'change' }]
}

const currentPlatformCompanies = computed(() => {
  const p = platforms.find(x => x.id === memberForm.platformId)
  return p ? p.companies : []
})

function onPlatformChange() {
  memberForm.companyId = ''
}

function openAddMember(platform: Platform | null, company: Company | null) {
  memberDialogTitle.value = '新建成员'
  memberForm.id = ''
  memberForm.name = ''
  memberForm.role = 'shareholder'
  memberForm.ratio = ''
  memberForm.platformId = platform?.id || ''
  memberForm.companyId = company?.id || ''
  memberForm.remark = ''
  memberForm._editTarget = null
  memberDialogVisible.value = true
}

function editMember(member: Member, platform: Platform, company: Company, zone: 'legal' | 'shareholder') {
  memberDialogTitle.value = '编辑成员'
  memberForm.id = member.id
  memberForm.name = member.name
  memberForm.role = zone === 'legal' ? 'legal' : 'shareholder'
  memberForm.ratio = member.ratio || ''
  memberForm.platformId = platform.id
  memberForm.companyId = company.id
  memberForm.remark = member.remark || ''
  memberForm._editTarget = { member, platform, company, zone }
  memberDialogVisible.value = true
}

function saveMember() {
  memberFormRef.value?.validate((valid: boolean) => {
    if (!valid) return
    if (memberForm._editTarget) {
      // 编辑
      const { member, platform, company, zone } = memberForm._editTarget
      member.name = memberForm.name
      member.ratio = memberForm.ratio
      member.remark = memberForm.remark
      // 如果切换了公司/平台，移动成员
      if (memberForm.companyId !== company.id || memberForm.platformId !== platform.id) {
        const arr = zone === 'legal' ? company.legalPersons : company.shareholders
        const idx = arr.findIndex((m: Member) => m.id === member.id)
        if (idx !== -1) arr.splice(idx, 1)
        const newPlatform = platforms.find(p => p.id === memberForm.platformId)
        const newCompany = newPlatform?.companies.find(c => c.id === memberForm.companyId)
        if (newCompany) {
          const newMember: Member = { id: member.id, name: memberForm.name, ratio: memberForm.ratio, remark: memberForm.remark }
          if (memberForm.role === 'legal') newCompany.legalPersons.push(newMember)
          else newCompany.shareholders.push(newMember)
        }
      }
      hasUnsaved.value = true
      ElMessage.success('成员已更新，请点击"保存"提交')
    } else {
      // 新建
      const targetPlatform = platforms.find(p => p.id === memberForm.platformId)
      const targetCompany = targetPlatform?.companies.find(c => c.id === memberForm.companyId)
      const newMember: Member = {
        id: genTempId(), name: memberForm.name,
        ratio: memberForm.ratio, remark: memberForm.remark
      }
      if (targetCompany) {
        if (memberForm.role === 'legal') targetCompany.legalPersons.push(newMember)
        else targetCompany.shareholders.push(newMember)
        hasUnsaved.value = true
        ElMessage.success('成员已添加，请点击"保存"提交')
      } else {
        ElMessage.warning('请选择所属公司')
        return
      }
    }
    memberDialogVisible.value = false
  })
}

function deleteMember(member: Member, platform: Platform, company: Company, zone: 'legal' | 'shareholder') {
  ElMessageBox.confirm(`确定删除成员 "${member.name}" 吗？`, '提示', {
    type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消'
  }).then(() => {
    const arr = zone === 'legal' ? company.legalPersons : company.shareholders
    const idx = arr.findIndex(m => m.id === member.id)
    if (idx !== -1) arr.splice(idx, 1)
    hasUnsaved.value = true
    ElMessage.success('已删除，请点击"保存"提交')
  }).catch(() => {})
}

// ==================== 公司对话框 ====================
const companyDialogVisible = ref(false)
const companyDialogTitle = ref('添加公司')
const companyFormRef = ref()
const companyForm = reactive({
  id: '', code: '', name: '', type: '有限责任公司', business: '',
  _editPlatform: null as Platform | null,
  _editCompany: null as Company | null
})
const companyRules = {
  name: [{ required: true, message: '请输入公司名称', trigger: 'blur' }]
}

function openAddCompany(platform: Platform) {
  companyDialogTitle.value = '添加公司'
  companyForm.id = ''
  companyForm.code = `${platform.code}${String(platform.companies.length + 1).padStart(2, '0')}`
  companyForm.name = ''
  companyForm.type = '有限责任公司'
  companyForm.business = ''
  companyForm._editPlatform = platform
  companyForm._editCompany = null
  companyDialogVisible.value = true
}

function editCompany(platform: Platform, company: Company) {
  companyDialogTitle.value = '编辑公司'
  companyForm.id = company.id
  companyForm.code = company.code
  companyForm.name = company.name
  companyForm.type = company.type
  companyForm.business = company.business || ''
  companyForm._editPlatform = platform
  companyForm._editCompany = company
  companyDialogVisible.value = true
}

function saveCompany() {
  companyFormRef.value?.validate((valid: boolean) => {
    if (!valid) return
    if (companyForm._editCompany) {
      companyForm._editCompany.code = companyForm.code
      companyForm._editCompany.name = companyForm.name
      companyForm._editCompany.type = companyForm.type
      companyForm._editCompany.business = companyForm.business
      hasUnsaved.value = true
      ElMessage.success('公司已更新，请点击"保存"提交')
    } else if (companyForm._editPlatform) {
      const newCompany: Company = {
        id: `c_${Date.now()}`, code: companyForm.code, name: companyForm.name,
        type: companyForm.type, business: companyForm.business,
        legalPersons: [], shareholders: []
      }
      companyForm._editPlatform.companies.push(newCompany)
      hasUnsaved.value = true
      ElMessage.success('公司已添加，请点击"保存"提交')
    }
    companyDialogVisible.value = false
  })
}

function deleteCompany(platform: Platform, company: Company) {
  ElMessageBox.confirm(`确定删除公司 "${company.name}" 及其所有成员吗？`, '警告', {
    type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消'
  }).then(() => {
    const idx = platform.companies.findIndex(c => c.id === company.id)
    if (idx !== -1) platform.companies.splice(idx, 1)
    hasUnsaved.value = true
    ElMessage.success('已删除，请点击"保存"提交')
  }).catch(() => {})
}

// ==================== 工具函数 ====================
function truncate(str: string, len: number) {
  return str.length > len ? str.slice(0, len) + '…' : str
}
</script>

<style scoped>
.org-structure-page {
  padding: 20px;
  background: #f0f2f5;
  min-height: 100vh;
}

/* 加载遮罩 */
.loading-mask {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  gap: 12px;
  color: #666;
  font-size: 14px;
}
.loading-icon {
  font-size: 32px;
  color: #409eff;
  animation: spin 1s linear infinite;
}
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }

/* 工具栏 */
.page-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: #fff;
  padding: 14px 20px;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.toolbar-left { display: flex; align-items: center; gap: 10px; }
.page-title { margin: 0; font-size: 18px; font-weight: 600; color: #1a1a2e; display: flex; align-items: center; gap: 6px; }
.toolbar-right { display: flex; align-items: center; gap: 8px; }
.ml-8 { margin-left: 8px; }
.unsaved-tag { animation: blink 1.2s ease-in-out infinite; }
@keyframes blink { 0%,100% { opacity:1; } 50% { opacity:0.5; } }

/* 平台容器 */
.platforms-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 平台卡片 */
.platform-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  border: 2px solid transparent;
  transition: border-color 0.2s;
}
.platform-card.locked {
  border-color: #f56c6c;
}

.platform-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  color: #fff;
}
.platform-title-area { display: flex; align-items: center; gap: 10px; }
.platform-code { font-size: 13px; opacity: 0.7; font-family: monospace; }
.platform-name { font-size: 16px; font-weight: 600; }
.company-count { background: rgba(255,255,255,0.2); border: none; color: #fff; }
.platform-actions { display: flex; gap: 8px; }

/* 公司行 */
.companies-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 16px;
  background: #fafafa;
}

/* 公司卡片 */
.company-card {
  background: #fff;
  border: 1px solid #e8ecf0;
  border-radius: 8px;
  width: 220px;
  min-width: 180px;
  flex-shrink: 0;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  transition: box-shadow 0.2s;
}
.company-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.12); }

.company-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 10px;
  border-bottom: 1px solid #f0f0f0;
  background: linear-gradient(135deg, #f8f9ff 0%, #eef0ff 100%);
  border-radius: 8px 8px 0 0;
  flex-wrap: wrap;
  gap: 4px;
}
.company-name-area { display: flex; align-items: center; gap: 4px; flex-wrap: wrap; }
.company-code { font-size: 11px; color: #999; font-family: monospace; }
.company-name { font-size: 13px; font-weight: 600; color: #333; cursor: default; }
.company-btn-group { display: flex; align-items: center; }

/* 区域（法人/股东） */
.zone-box {
  padding: 8px 8px 6px;
  border-bottom: 1px solid #f5f5f5;
}
.zone-box:last-child { border-bottom: none; }
.zone-label {
  font-size: 11px;
  color: #888;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  gap: 3px;
}

/* 拖拽区域 */
.drag-area {
  min-height: 32px;
  border-radius: 4px;
  padding: 2px;
  transition: background 0.15s;
}
.drag-area:hover { background: #f5f7ff; }
.legal-drag { min-height: 36px; }
.shareholder-drag { min-height: 36px; }

.empty-drop-hint {
  text-align: center;
  color: #bbb;
  font-size: 11px;
  padding: 4px 0;
  border: 1px dashed #e0e0e0;
  border-radius: 3px;
  cursor: default;
}

/* 成员标签 */
.member-tag {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 3px 6px;
  border-radius: 4px;
  margin-bottom: 3px;
  cursor: grab;
  font-size: 12px;
  transition: background 0.15s;
  position: relative;
  user-select: none;
}
.member-tag:active { cursor: grabbing; }
.member-tag:hover .member-actions { opacity: 1; }

.member-legal {
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border: 1px solid #a5d6a7;
  color: #2e7d32;
}
.member-shareholder {
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
  border: 1px solid #90caf9;
  color: #1565c0;
}
.member-tag.ghost-item {
  opacity: 0.4;
  background: #e0e0e0 !important;
  border: 1px dashed #aaa !important;
}

.drag-icon { font-size: 12px; opacity: 0.5; flex-shrink: 0; }
.member-name { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 90px; }
.member-ratio { font-size: 10px; opacity: 0.75; flex-shrink: 0; }

.member-actions {
  display: flex;
  gap: 2px;
  opacity: 0;
  transition: opacity 0.15s;
  flex-shrink: 0;
}
.action-icon {
  font-size: 12px;
  cursor: pointer;
  color: #666;
  padding: 1px;
  border-radius: 2px;
}
.action-icon:hover { color: #409eff; background: rgba(64,158,255,0.1); }
.action-icon.danger:hover { color: #f56c6c; background: rgba(245,108,108,0.1); }

.no-company {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px 0;
}

/* 拖拽状态样式 */
.member-tag.chosen-item {
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
  transform: scale(1.02);
  z-index: 9999;
}
</style>
