<template>
  <div class="category-container">

    <!-- 顶部说明区域 -->
    <el-alert type="info" :closable="false" class="page-tip">
      <template #default>
        <div class="tip-content">
          <el-icon class="tip-icon"><InfoFilled /></el-icon>
          <div class="tip-text">
            <strong>商品分类的作用：</strong>
            商品分类是整个供应链数据中心的基础分类体系。
            <el-divider direction="vertical" />
            <el-icon style="color:#409EFF;vertical-align:middle"><GoodsFilled /></el-icon>
            <strong style="color:#409EFF"> 商品管理</strong>：每个商品必须归属某个分类（如"Fresh Produce → 蔬菜"），便于商品检索、统计与价格管理。
            <el-divider direction="vertical" />
            <el-icon style="color:#67C23A;vertical-align:middle"><List /></el-icon>
            <strong style="color:#67C23A"> BOM物料清单</strong>：BOM中的物料（原材料/半成品）也通过此分类体系进行归类，便于按分类汇总采购需求和成本核算。
            <el-divider direction="vertical" />
            <span style="color:#909399">点击左侧分类树节点可筛选该分类下的商品/物料。</span>
          </div>
        </div>
      </template>
    </el-alert>

    <el-row :gutter="16" style="height:100%">
      <!-- 左侧树形 -->
      <el-col :span="7">
        <el-card shadow="never" class="tree-card">
          <template #header>
            <div class="card-header">
              <div style="display:flex;align-items:center;gap:6px">
                <el-icon style="color:#409EFF"><Share /></el-icon>
                <span>分类树</span>
                <el-tooltip content="点击节点可筛选右侧列表；L1=顶级分类，L2/L3=子分类" placement="right">
                  <el-icon style="color:#909399;cursor:help"><QuestionFilled /></el-icon>
                </el-tooltip>
              </div>
              <el-button type="primary" size="small" @click="handleCreateTop">
                <el-icon><Plus /></el-icon>新增顶级
              </el-button>
            </div>
          </template>

          <!-- 关联说明 -->
          <div class="tree-relation-tip">
            <div class="relation-item">
              <el-icon color="#409EFF"><GoodsFilled /></el-icon>
              <span>用于<b>商品管理</b>分类归属</span>
            </div>
            <div class="relation-item">
              <el-icon color="#67C23A"><List /></el-icon>
              <span>用于<b>BOM物料</b>分类归类</span>
            </div>
          </div>

          <el-input
            v-model="treeFilter"
            placeholder="搜索分类名称"
            clearable
            prefix-icon="Search"
            class="tree-filter"
          />
          <el-tree
            ref="treeRef"
            :data="treeData"
            :props="{ label: 'categoryName', children: 'children' }"
            :filter-node-method="filterNode"
            node-key="id"
            highlight-current
            default-expand-all
            class="category-tree"
            @node-click="handleNodeClick"
          >
            <template #default="{ node, data }">
              <div class="tree-node">
                <el-icon v-if="data.level === 1" style="color:#409EFF"><FolderOpened /></el-icon>
                <el-icon v-else style="color:#67C23A"><Folder /></el-icon>
                <span class="node-label">{{ node.label }}</span>
                <el-tag size="small" :type="data.status === 1 ? 'success' : 'danger'" class="node-tag">
                  L{{ data.level }}
                </el-tag>
              </div>
            </template>
          </el-tree>
        </el-card>
      </el-col>

      <!-- 右侧列表 -->
      <el-col :span="17">
        <el-card shadow="never" class="table-card">
          <template #header>
            <div class="card-header">
              <div style="display:flex;align-items:center;gap:8px">
                <span>{{ currentNode ? `「${currentNode.categoryName}」的子分类` : '全部分类' }}</span>
                <el-tag v-if="currentNode" type="info" size="small">
                  点击其他节点可切换 | 点击空白处显示全部
                </el-tag>
              </div>
              <div style="display:flex;gap:8px">
                <el-button
                  type="warning"
                  size="small"
                  :loading="importing"
                  @click="handleImportFromErp"
                >
                  <el-icon><Download /></el-icon>从ERP导入分类
                </el-button>
                <el-button
                  v-if="currentNode"
                  type="primary"
                  size="small"
                  @click="handleCreateSub"
                >
                  <el-icon><Plus /></el-icon>新增子分类
                </el-button>
              </div>
            </div>
          </template>

          <!-- 当前节点关联统计提示 -->
          <div v-if="currentNode" class="node-relation-bar">
            <el-icon style="color:#409EFF"><GoodsFilled /></el-icon>
            <span>该分类下的商品可在 <el-link type="primary" @click="goToProduct">商品管理</el-link> 中按此分类筛选</span>
            <el-divider direction="vertical" />
            <el-icon style="color:#67C23A"><List /></el-icon>
            <span>该分类下的物料可在 <el-link type="success" @click="goToBom">BOM物料清单</el-link> 中按此分类筛选</span>
          </div>

          <el-table v-loading="loading" :data="tableData" border stripe>
            <el-table-column prop="id" label="ID" width="70" align="center" />
            <el-table-column prop="categoryCode" label="分类编码" width="130" />
            <el-table-column prop="categoryName" label="分类名称" min-width="150" />
            <el-table-column prop="level" label="层级" width="70" align="center">
              <template #default="{ row }">
                <el-tag size="small" type="info">第{{ row.level }}级</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
            <el-table-column prop="status" label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" min-width="140" show-overflow-tooltip />
            <el-table-column label="关联模块" width="180" align="center">
              <template #default="{ row }">
                <el-tooltip :content="`在商品管理中查看「${row.categoryName}」下的商品`" placement="top">
                  <el-button type="primary" link size="small" @click="goToProductByCategory(row)">
                    <el-icon><GoodsFilled /></el-icon>商品
                  </el-button>
                </el-tooltip>
                <el-divider direction="vertical" />
                <el-tooltip :content="`在BOM物料清单中查看「${row.categoryName}」下的物料`" placement="top">
                  <el-button type="success" link size="small" @click="goToBomByCategory(row)">
                    <el-icon><List /></el-icon>物料
                  </el-button>
                </el-tooltip>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="160" align="center" />
            <el-table-column label="操作" width="130" align="center" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleEdit(row)">
                  <el-icon><Edit /></el-icon>编辑
                </el-button>
                <el-button type="danger" link @click="handleDelete(row)">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :total="pagination.total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            class="pagination"
            @size-change="fetchData"
            @current-change="fetchData"
          />
        </el-card>
      </el-col>
    </el-row>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="父分类">
          <el-input :value="form.parentId === 0 ? '顶级分类' : (parentName || '顶级分类')" disabled />
        </el-form-item>
        <el-form-item label="分类编码" prop="categoryCode">
          <el-input v-model="form.categoryCode" placeholder="请输入分类编码" />
        </el-form-item>
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="图标URL或图标类名" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" style="width:120px" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="分类描述（如：适用于生鲜农产品的商品分类，同时作为BOM物料归类依据）" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div class="dialog-tip">
        <el-icon><InfoFilled /></el-icon>
        <span>该分类创建后可在<b>商品管理</b>和<b>BOM物料清单</b>中作为分类选项使用</span>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import {
  Plus, Edit, Delete, FolderOpened, Folder, Download,
  InfoFilled, GoodsFilled, List, Share, QuestionFilled
} from '@element-plus/icons-vue'
import axios from 'axios'

const BASE_URL = '/api/masterdata/category'
const IMPORT_URL = '/api/integration/yml/import/categories'

const router = useRouter()

// 树
const treeRef = ref(null)
const treeData = ref([])
const treeFilter = ref('')
const currentNode = ref(null)

// 表格
const loading = ref(false)
const tableData = ref([])
const pagination = reactive({ current: 1, size: 10, total: 0 })

// 导入
const importing = ref(false)

// 弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const submitting = ref(false)
const formRef = ref(null)
const parentName = ref('')

const form = reactive({
  id: null,
  parentId: 0,
  categoryCode: '',
  categoryName: '',
  icon: '',
  sortOrder: 0,
  description: '',
  status: 1
})

const rules = {
  categoryCode: [{ required: true, message: '请输入分类编码', trigger: 'blur' }],
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

watch(treeFilter, val => {
  treeRef.value?.filter(val)
})

function filterNode(value, data) {
  if (!value) return true
  return data.categoryName?.includes(value)
}

async function fetchTree() {
  try {
    const res = await axios.get(BASE_URL + '/tree')
    if (res.data.code === 200) {
      treeData.value = buildTree(res.data.data || [])
    }
  } catch (e) {
    // ignore
  }
}

function buildTree(list) {
  const map = {}
  const roots = []
  list.forEach(item => { map[item.id] = { ...item, children: [] } })
  list.forEach(item => {
    if (item.parentId === 0 || !map[item.parentId]) {
      roots.push(map[item.id])
    } else {
      map[item.parentId].children.push(map[item.id])
    }
  })
  return roots
}

async function fetchData() {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      parentId: currentNode.value ? currentNode.value.id : undefined
    }
    const res = await axios.get(BASE_URL + '/page', { params })
    if (res.data.code === 200) {
      tableData.value = res.data.data.records || []
      pagination.total = res.data.data.total || 0
    }
  } catch (e) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

function handleNodeClick(data) {
  currentNode.value = data
  pagination.current = 1
  fetchData()
}

function handleCreateTop() {
  dialogTitle.value = '新增顶级分类'
  resetForm()
  form.parentId = 0
  parentName.value = '顶级分类'
  dialogVisible.value = true
}

function handleCreateSub() {
  dialogTitle.value = '新增子分类'
  resetForm()
  form.parentId = currentNode.value.id
  parentName.value = currentNode.value.categoryName
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑分类'
  resetForm()
  form.id = row.id
  form.parentId = row.parentId
  form.categoryCode = row.categoryCode
  form.categoryName = row.categoryName
  form.icon = row.icon || ''
  form.sortOrder = row.sortOrder || 0
  form.description = row.description || ''
  form.status = row.status
  parentName.value = row.parentId === 0 ? '顶级分类' : ''
  dialogVisible.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除分类「${row.categoryName}」？删除后子分类也将被删除。`, '提示', { type: 'warning' })
  try {
    const res = await axios.delete(`${BASE_URL}/${row.id}`)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchTree()
      fetchData()
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = { ...form }
    let res
    if (form.id) {
      res = await axios.put(BASE_URL, payload)
    } else {
      res = await axios.post(BASE_URL, payload)
    }
    if (res.data.code === 200) {
      ElMessage.success(form.id ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchTree()
      fetchData()
    } else {
      ElMessage.error(res.data.message || '操作失败')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

function resetForm() {
  form.id = null
  form.parentId = 0
  form.categoryCode = ''
  form.categoryName = ''
  form.icon = ''
  form.sortOrder = 0
  form.description = ''
  form.status = 1
  formRef.value?.clearValidate()
}

async function handleImportFromErp() {
  importing.value = true
  try {
    const res = await axios.post(IMPORT_URL)
    if (res.data.code === 200) {
      ElMessage.success('导入成功')
      fetchTree()
      fetchData()
    } else {
      ElMessage.error(res.data.message || '导入失败')
    }
  } catch (e) {
    ElMessage.error('导入失败')
  } finally {
    importing.value = false
  }
}

// 跳转到商品管理（可携带分类ID筛选）
function goToProduct() {
  if (currentNode.value) {
    router.push({ path: '/masterdata/product', query: { categoryId: currentNode.value.id } })
  } else {
    router.push('/masterdata/product')
  }
}

function goToProductByCategory(row) {
  router.push({ path: '/masterdata/product', query: { categoryId: row.id } })
}

// 跳转到BOM物料清单（可携带分类ID筛选）
function goToBom() {
  if (currentNode.value) {
    router.push({ path: '/masterdata/bom', query: { categoryId: currentNode.value.id } })
  } else {
    router.push('/masterdata/bom')
  }
}

function goToBomByCategory(row) {
  router.push({ path: '/masterdata/bom', query: { categoryId: row.id } })
}

onMounted(() => {
  fetchTree()
  fetchData()
})
</script>

<style scoped>
.category-container { padding: 0; }

/* 顶部说明 */
.page-tip { margin-bottom: 12px; border-radius: 6px; }
.tip-content { display: flex; align-items: flex-start; gap: 8px; line-height: 1.8; font-size: 13px; }
.tip-icon { margin-top: 2px; flex-shrink: 0; font-size: 16px; color: #409EFF; }
.tip-text { flex: 1; }

/* 树形关联提示 */
.tree-relation-tip {
  display: flex;
  gap: 12px;
  padding: 6px 10px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 10px;
  font-size: 12px;
  color: #606266;
}
.relation-item { display: flex; align-items: center; gap: 4px; }
.relation-item b { color: #303133; }

/* 节点关联栏 */
.node-relation-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: linear-gradient(135deg, #ecf5ff 0%, #f0f9eb 100%);
  border-radius: 4px;
  margin-bottom: 10px;
  font-size: 12px;
  color: #606266;
  border-left: 3px solid #409EFF;
}

/* 弹窗底部提示 */
.dialog-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  background: #ecf5ff;
  border-radius: 4px;
  margin-top: 8px;
  font-size: 12px;
  color: #409EFF;
}

.tree-card { height: calc(100vh - 230px); overflow-y: auto; }
.table-card { height: calc(100vh - 230px); overflow-y: auto; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.tree-filter { margin-bottom: 10px; }
.category-tree { margin-top: 4px; }
.tree-node { display: flex; align-items: center; gap: 6px; font-size: 13px; }
.node-label { flex: 1; }
.node-tag { margin-left: 4px; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
