<template>
  <div class="page-container">
    <!-- 系统集成状态概览 -->
    <el-row :gutter="16" style="margin-bottom:20px">
      <el-col :span="6" v-for="sys in systemCards" :key="sys.key">
        <el-card shadow="hover" class="system-card">
          <div class="system-header">
            <div class="system-icon" :style="{ backgroundColor: sys.color }">{{ sys.icon }}</div>
            <div style="flex:1">
              <div class="system-name">{{ sys.name }}</div>
              <div class="system-desc">{{ sys.desc }}</div>
            </div>
            <el-tag :type="sys.status === 'online' ? 'success' : 'info'" size="small">
              {{ sys.status === 'online' ? '在线' : '配置中' }}
            </el-tag>
          </div>
          <el-divider />
          <div class="system-actions">
            <el-button type="primary" size="small" @click="syncProduct(sys.key)" :loading="syncing[sys.key + '_product']">同步商品</el-button>
            <el-button v-if="sys.key === 'pos'" type="success" size="small" @click="showSection('pos')">接收订单</el-button>
            <el-button v-if="sys.key === 'wms'" type="success" size="small" @click="showSection('wms')">推送单据</el-button>
            <el-button v-if="sys.key === 'yml'" type="success" size="small" @click="showSection('yml')">生产任务</el-button>
          </div>
        </el-card>
      </el-col>
      <!-- OMS监控 -->
      <el-col :span="6">
        <el-card shadow="hover" class="system-card">
          <div class="system-header">
            <div class="system-icon" style="background-color:#9c27b0">OMS</div>
            <div style="flex:1">
              <div class="system-name">OMS 订单中枢</div>
              <div class="system-desc">多平台订单路由与推送管理</div>
            </div>
            <el-tag :type="omsHealth.status === 'healthy' ? 'success' : omsHealth.status === 'warning' ? 'warning' : 'danger'" size="small">
              {{ omsHealth.status === 'healthy' ? '健康' : omsHealth.status === 'warning' ? '告警' : (omsHealth.status ? '异常' : '-') }}
            </el-tag>
          </div>
          <el-divider />
          <div class="system-actions">
            <el-button type="primary" size="small" @click="showSection('oms')">订单监控</el-button>
            <el-button type="warning" size="small" @click="showSection('pull')">拉取订单</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- WMS单据推送 -->
    <el-card v-if="activeSection === 'wms'" style="margin-bottom:16px">
      <template #header>
        <div class="card-header">
          <span>WMS 仓储系统 - 推送单据</span>
          <el-button type="text" @click="activeSection = ''">收起</el-button>
        </div>
      </template>
      <el-tabs>
        <el-tab-pane label="推送入库单">
          <el-form :model="wmsInbound" label-width="110px" style="max-width:500px">
            <el-form-item label="入库单号"><el-input v-model="wmsInbound.inboundNo" /></el-form-item>
            <el-form-item label="仓库编码"><el-input v-model="wmsInbound.warehouseCode" /></el-form-item>
            <el-form-item label="供应商编码"><el-input v-model="wmsInbound.supplierCode" /></el-form-item>
            <el-form-item><el-button type="primary" @click="pushWmsInbound" :loading="syncing.wms_inbound">推送入库单</el-button></el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="推送出库单">
          <el-form :model="wmsOutbound" label-width="110px" style="max-width:500px">
            <el-form-item label="出库单号"><el-input v-model="wmsOutbound.outboundNo" /></el-form-item>
            <el-form-item label="仓库编码"><el-input v-model="wmsOutbound.warehouseCode" /></el-form-item>
            <el-form-item label="客户编码"><el-input v-model="wmsOutbound.customerCode" /></el-form-item>
            <el-form-item><el-button type="primary" @click="pushWmsOutbound" :loading="syncing.wms_outbound">推送出库单</el-button></el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- YML 生产任务 -->
    <el-card v-if="activeSection === 'yml'" style="margin-bottom:16px">
      <template #header>
        <div class="card-header">
          <span>云牧联 - 生产任务管理</span>
          <el-button type="text" @click="activeSection = ''">收起</el-button>
        </div>
      </template>
      <el-tabs v-model="ymlTab">
        <!-- Tab1: 工序任务单列表 -->
        <el-tab-pane label="工序任务单" name="tasks">
          <el-row :gutter="12" style="margin-bottom:12px">
            <el-col :span="4" v-for="s in processTaskStats" :key="s.key">
              <div class="oms-stat-card" :class="s.cls">
                <div class="oms-stat-value">{{ ymlStats[s.key] ?? '-' }}</div>
                <div class="oms-stat-label">{{ s.label }}</div>
              </div>
            </el-col>
          </el-row>
          <el-row :gutter="12" style="margin-bottom:12px">
            <el-col :span="6">
              <el-input v-model="taskQuery.processName" placeholder="工序名称" clearable @change="loadProcessTasks" />
            </el-col>
            <el-col :span="6">
              <el-select v-model="taskQuery.status" placeholder="状态" clearable style="width:100%" @change="loadProcessTasks">
                <el-option label="待执行" :value="0" />
                <el-option label="执行中" :value="1" />
                <el-option label="已完成" :value="2" />
                <el-option label="已取消" :value="3" />
              </el-select>
            </el-col>
            <el-col :span="4">
              <el-button type="primary" @click="loadProcessTasks" :loading="taskLoading">查询</el-button>
              <el-button @click="() => { Object.assign(taskQuery, { processName: '', status: null }); loadProcessTasks() }">重置</el-button>
            </el-col>
          </el-row>
          <el-table :data="processTasks" border stripe size="small" v-loading="taskLoading" max-height="360">
            <el-table-column prop="ymlDocNo" label="云牧联单据号" width="160" show-overflow-tooltip />
            <el-table-column prop="srcDocNo" label="中台关联单据" width="140" show-overflow-tooltip />
            <el-table-column prop="processName" label="工序名称" min-width="120" />
            <el-table-column prop="jgmc" label="机构" width="100" />
            <el-table-column prop="ckmc" label="仓库" width="100" />
            <el-table-column prop="taskDate" label="计划日期" width="110" />
            <el-table-column prop="status" label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="['info','warning','success','danger'][row.status] || 'info'" size="small">
                  {{ ['待执行','执行中','已完成','已取消'][row.status] || '-' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="接收时间" width="160" show-overflow-tooltip />
          </el-table>
          <el-pagination
            v-if="taskTotal > 0"
            style="margin-top:12px;justify-content:flex-end;display:flex"
            :total="taskTotal"
            :page-size="taskPageSize"
            :current-page="taskCurrent"
            layout="total, prev, pager, next"
            @current-change="(p) => { taskCurrent = p; loadProcessTasks() }"
          />
        </el-tab-pane>

        <!-- Tab2: 云牧联商品 -->
        <el-tab-pane label="云牧联商品" name="products">
          <el-row :gutter="12" style="margin-bottom:12px">
            <el-col :span="6">
              <el-input v-model="ymlProductKeyword" placeholder="商品名称/编码搜索" clearable @change="loadYmlProducts" />
            </el-col>
            <el-col :span="4">
              <el-button type="primary" @click="loadYmlProducts" :loading="ymlProductLoading">查询</el-button>
            </el-col>
          </el-row>
          <el-table :data="ymlProducts" border stripe size="small" v-loading="ymlProductLoading" max-height="400">
            <el-table-column prop="sCPBM" label="商品编码" width="130" />
            <el-table-column prop="sCPMC" label="商品名称" min-width="160" show-overflow-tooltip />
            <el-table-column prop="sGG" label="规格" width="120" />
            <el-table-column prop="sCPFL" label="分类" width="110" />
            <el-table-column prop="sDW" label="单位" width="70" />
            <el-table-column prop="sJGMC" label="机构" width="100" />
          </el-table>
          <div style="margin-top:8px;color:#909399;font-size:12px">数据实时从云牧联ERP读取，共 {{ ymlProducts.length }} 条</div>
        </el-tab-pane>

        <!-- Tab3: 推送生产任务 -->
        <el-tab-pane label="推送任务" name="push">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form :model="ymlTask" label-width="110px">
                <el-form-item label="生产任务号"><el-input v-model="ymlTask.taskNo" /></el-form-item>
                <el-form-item label="商品编码"><el-input v-model="ymlTask.productCode" /></el-form-item>
                <el-form-item label="计划数量"><el-input-number v-model="ymlTask.planQty" :min="1" style="width:100%" /></el-form-item>
                <el-form-item label="计划开始时间"><el-date-picker v-model="ymlTask.planStartTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" /></el-form-item>
                <el-form-item label="计划结束时间"><el-date-picker v-model="ymlTask.planEndTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" /></el-form-item>
                <el-form-item><el-button type="primary" @click="pushYmlTask" :loading="syncing.yml_task">推送生产任务</el-button></el-form-item>
              </el-form>
            </el-col>
            <el-col :span="12">
              <div class="tip-box">
                <div class="tip-title">接收生产入库</div>
                <el-form :model="ymlInbound" label-width="110px">
                  <el-form-item label="任务号"><el-input v-model="ymlInbound.taskNo" /></el-form-item>
                  <el-form-item label="入库数量"><el-input-number v-model="ymlInbound.inboundQty" :min="1" style="width:100%" /></el-form-item>
                  <el-form-item label="仓库编码"><el-input v-model="ymlInbound.warehouseCode" /></el-form-item>
                  <el-form-item><el-button type="success" @click="receiveYmlInbound" :loading="syncing.yml_inbound">接收入库单</el-button></el-form-item>
                </el-form>
              </div>
            </el-col>
          </el-row>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 门店POS接收订单 -->
    <el-card v-if="activeSection === 'pos'" style="margin-bottom:16px">
      <template #header>
        <div class="card-header">
          <span>门店POS - 接收门店订单</span>
          <el-button type="text" @click="activeSection = ''">收起</el-button>
        </div>
      </template>
      <el-form :model="posOrder" label-width="110px" style="max-width:500px">
        <el-form-item label="POS单号"><el-input v-model="posOrder.posOrderNo" placeholder="门店POS系统单号" /></el-form-item>
        <el-form-item label="门店编码"><el-input v-model="posOrder.shopCode" placeholder="门店编码" /></el-form-item>
        <el-form-item label="收银员"><el-input v-model="posOrder.cashierName" placeholder="收银员姓名" /></el-form-item>
        <el-form-item label="订单金额"><el-input-number v-model="posOrder.orderAmount" :min="0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item><el-button type="primary" @click="receivePosOrder" :loading="syncing.pos_order">接收订单</el-button></el-form-item>
      </el-form>
    </el-card>

    <!-- OMS 订单监控 -->
    <el-card v-if="activeSection === 'oms'" style="margin-bottom:16px">
      <template #header>
        <div class="card-header">
          <span>OMS 订单监控</span>
          <div>
            <el-button size="small" type="primary" @click="loadOmsStats" :loading="omsLoading">刷新</el-button>
            <el-button type="text" @click="activeSection = ''">收起</el-button>
          </div>
        </div>
      </template>
      <el-row :gutter="16" style="margin-bottom:16px" v-loading="omsLoading">
        <el-col :span="4" v-for="s in omsStatCards" :key="s.key">
          <div class="oms-stat-card" :class="s.cls">
            <div class="oms-stat-value">{{ omsStats[s.key] ?? '-' }}</div>
            <div class="oms-stat-label">{{ s.label }}</div>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="16">
        <el-col :span="12">
          <div class="oms-section-title">待处理订单</div>
          <el-table :data="pendingOrders" border stripe size="small" max-height="280">
            <el-table-column prop="orderId" label="订单ID" width="90" />
            <el-table-column prop="platformOrderNo" label="平台单号" min-width="140" show-overflow-tooltip />
            <el-table-column prop="routingStatus" label="路由状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag size="small" type="warning">{{ row.routingStatus }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="90" align="center">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="processOrder(row.orderId)" :loading="syncing['process_' + row.orderId]">处理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-col>
        <el-col :span="12">
          <div class="oms-section-title">异常订单</div>
          <el-table :data="exceptionOrders" border stripe size="small" max-height="280">
            <el-table-column prop="orderId" label="订单ID" width="90" />
            <el-table-column prop="platformOrderNo" label="平台单号" min-width="140" show-overflow-tooltip />
            <el-table-column prop="exceptionReason" label="异常原因" min-width="120" show-overflow-tooltip />
            <el-table-column label="操作" width="90" align="center">
              <template #default="{ row }">
                <el-button size="small" type="warning" @click="processOrder(row.orderId)" :loading="syncing['process_' + row.orderId]">重处理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-col>
      </el-row>
      <div style="margin-top:12px;display:flex;gap:8px">
        <el-button type="success" @click="batchProcess" :loading="syncing.batch_process">批量处理待处理订单</el-button>
      </div>
    </el-card>

    <!-- 平台订单拉取 -->
    <el-card v-if="activeSection === 'pull'" style="margin-bottom:16px">
      <template #header>
        <div class="card-header">
          <span>多平台订单拉取</span>
          <el-button type="text" @click="activeSection = ''">收起</el-button>
        </div>
      </template>

      <!-- 平台连接状态总览 -->
      <div class="platform-status-section">
        <div class="platform-status-title">平台接入状态</div>
        <div class="platform-status-grid">
          <div
            v-for="p in platforms"
            :key="p.type"
            class="platform-status-card"
            :class="{ configured: platformConfigs[p.type]?.configured }"
          >
            <div class="platform-badge" :style="{ backgroundColor: p.color }">{{ p.name.slice(0,2) }}</div>
            <div class="platform-info">
              <div class="platform-name">{{ p.name }}</div>
              <el-tag
                :type="platformConfigs[p.type]?.configured ? 'success' : 'info'"
                size="small"
              >{{ platformConfigs[p.type]?.configured ? '已配置' : '未配置' }}</el-tag>
            </div>
            <el-button
              size="small"
              :type="platformConfigs[p.type]?.configured ? 'default' : 'primary'"
              @click="openApiKeyDialog(p)"
            >{{ platformConfigs[p.type]?.configured ? '修改Key' : '配置Key' }}</el-button>
          </div>
        </div>
      </div>

      <el-divider />

      <el-tabs>
        <el-tab-pane label="快速拉取（最近24小时）">
          <div class="platform-grid">
            <el-button
              v-for="p in platforms"
              :key="p.type"
              type="primary"
              :style="{ backgroundColor: p.color, borderColor: p.color }"
              @click="quickPull(p.type)"
              :loading="syncing['pull_' + p.type]"
            >
              {{ p.name }}
            </el-button>
          </div>
        </el-tab-pane>
        <el-tab-pane label="手动拉取（指定时间段）">
          <el-form :model="pullForm" label-width="110px" style="max-width:600px">
            <el-form-item label="平台">
              <el-select v-model="pullForm.platformType" placeholder="请选择平台" style="width:100%">
                <el-option v-for="p in platforms" :key="p.type" :label="p.name" :value="p.type" />
                <el-option label="全部平台" value="ALL" />
              </el-select>
            </el-form-item>
            <el-form-item label="时间范围">
              <el-date-picker
                v-model="pullForm.dateRange"
                type="datetimerange"
                range-separator="至"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width:100%"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="manualPull" :loading="syncing.manual_pull">开始拉取</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 生产数据库转发（192.168.50.16 → 192.168.50.13） -->
    <el-card style="margin-bottom:16px">
      <template #header>
        <div class="card-header">
          <span>
            <el-icon style="vertical-align:-2px;margin-right:4px"><Connection /></el-icon>
            生产数据库对接（192.168.50.16 → 192.168.50.13 SQL Server）
          </span>
          <div style="display:flex;gap:8px;align-items:center">
            <el-tag :type="relayStatus === 'ok' ? 'success' : relayStatus === 'error' ? 'danger' : 'info'" size="small">
              {{ relayStatus === 'ok' ? '已连通' : relayStatus === 'error' ? '连接失败' : '未检测' }}
            </el-tag>
            <el-button size="small" type="primary" @click="pingRelay" :loading="relayPinging">连通测试</el-button>
          </div>
        </div>
      </template>

      <!-- 连通测试结果 -->
      <div v-if="relayPingResult" class="relay-ping-result" :class="relayStatus">
        <el-icon v-if="relayStatus === 'ok'"><CircleCheck /></el-icon>
        <el-icon v-else><CircleClose /></el-icon>
        <span>{{ relayPingResult }}</span>
      </div>

      <el-divider v-if="relayStatus === 'ok'" />

      <!-- 连通后展示：表浏览 + SQL查询 -->
      <div v-if="relayStatus === 'ok'">
        <el-tabs v-model="relayTab">
          <!-- Tab1: 数据库表浏览 -->
          <el-tab-pane label="浏览数据表" name="tables">
            <el-row :gutter="12" style="margin-bottom:12px;align-items:center">
              <el-col :span="6">
                <el-select v-model="relayDb" style="width:100%" @change="loadRelayTables">
                  <el-option label="HY_DT（主业务库）" value="hy_dt" />
                  <el-option label="HY_ZD（基础数据库）" value="hy_zd" />
                </el-select>
              </el-col>
              <el-col :span="4">
                <el-button type="primary" size="small" @click="loadRelayTables" :loading="relayTableLoading">获取表列表</el-button>
              </el-col>
              <el-col :span="14" style="color:#909399;font-size:12px" v-if="relayTables.length">
                共 {{ relayTables.length }} 张表，点击表名可查看字段结构和数据
              </el-col>
            </el-row>
            <div v-if="relayTables.length" class="relay-table-grid">
              <el-tag
                v-for="t in relayTables"
                :key="t"
                size="small"
                class="relay-table-tag"
                :type="selectedRelayTable === t ? 'primary' : ''"
                @click="selectRelayTable(t)"
              >{{ t }}</el-tag>
            </div>
            <!-- 表字段 & 数据预览 -->
            <div v-if="selectedRelayTable" style="margin-top:16px">
              <el-row :gutter="16">
                <el-col :span="10">
                  <div class="relay-sub-title">字段结构 — {{ selectedRelayTable }}</div>
                  <el-table :data="relayColumns" border stripe size="small" max-height="300" v-loading="relayColumnLoading">
                    <el-table-column prop="name" label="字段名" min-width="130" show-overflow-tooltip />
                    <el-table-column prop="type" label="类型" width="120" />
                    <el-table-column prop="nullable" label="可空" width="60" align="center">
                      <template #default="{ row }"><el-tag :type="row.nullable ? '' : 'danger'" size="small">{{ row.nullable ? '是' : '否' }}</el-tag></template>
                    </el-table-column>
                  </el-table>
                </el-col>
                <el-col :span="14">
                  <div class="relay-sub-title">
                    数据预览（前100行）
                    <el-button size="small" type="primary" style="margin-left:8px" @click="previewRelayTable" :loading="relayPreviewLoading">查询</el-button>
                  </div>
                  <el-table :data="relayPreviewData" border stripe size="small" max-height="300" v-loading="relayPreviewLoading" show-overflow-tooltip>
                    <el-table-column v-for="col in relayPreviewCols" :key="col" :prop="col" :label="col" min-width="100" show-overflow-tooltip />
                  </el-table>
                  <div style="margin-top:6px;font-size:12px;color:#909399" v-if="relayPreviewTotal > 0">
                    共 {{ relayPreviewTotal }} 行，当前显示前 {{ relayPreviewData.length }} 行
                  </div>
                </el-col>
              </el-row>
            </div>
          </el-tab-pane>

          <!-- Tab2: 自定义SQL -->
          <el-tab-pane label="自定义SQL查询" name="sql">
            <el-row :gutter="12" style="margin-bottom:8px;align-items:center">
              <el-col :span="6">
                <el-select v-model="sqlDb" style="width:100%">
                  <el-option label="HY_DT（主业务库）" value="hy_dt" />
                  <el-option label="HY_ZD（基础数据库）" value="hy_zd" />
                </el-select>
              </el-col>
              <el-col :span="18" style="color:#909399;font-size:12px">仅支持 SELECT 查询，最多返回500行</el-col>
            </el-row>
            <el-input
              v-model="sqlText"
              type="textarea"
              :rows="4"
              placeholder="输入 SELECT 查询语句，例如：SELECT TOP 20 * FROM tb_sales_order ORDER BY id DESC"
              style="font-family:monospace;font-size:13px"
            />
            <div style="margin-top:8px;display:flex;gap:8px">
              <el-button type="primary" @click="runSql" :loading="sqlRunning">执行查询</el-button>
              <el-button @click="sqlText = ''; sqlResult = []; sqlCols = []">清空</el-button>
              <span style="color:#909399;font-size:12px;align-self:center" v-if="sqlTotal > 0">
                查询到 {{ sqlTotal }} 行，显示前 {{ sqlResult.length }} 行
              </span>
            </div>
            <el-table v-if="sqlResult.length" :data="sqlResult" border stripe size="small" max-height="360" style="margin-top:12px" show-overflow-tooltip>
              <el-table-column v-for="col in sqlCols" :key="col" :prop="col" :label="col" min-width="100" show-overflow-tooltip />
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-card>

    <!-- API Key 配置弹框 -->
    <el-dialog
      v-model="apiKeyDialogVisible"
      :title="`配置 ${editingPlatform?.name || ''} API Key`"
      width="460px"
      :close-on-click-modal="false"
    >
      <el-alert
        type="info"
        show-icon
        :closable="false"
        style="margin-bottom:16px"
        description="API Key 仅保存在当前会话中，正式环境请配置到后端服务的环境变量或数据库中。"
      />
      <el-form label-width="100px">
        <el-form-item label="App Key">
          <el-input
            v-model="apiKeyForm.appKey"
            placeholder="请输入平台App Key / Client ID"
            clearable
          />
        </el-form-item>
        <el-form-item label="App Secret">
          <el-input
            v-model="apiKeyForm.appSecret"
            type="password"
            placeholder="请输入平台App Secret / Client Secret"
            show-password
            clearable
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="apiKeyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveApiKey">保存</el-button>
      </template>
    </el-dialog>

    <!-- 操作日志 -->
    <el-card>
      <template #header>
        <div class="card-header">
          <span>操作日志</span>
          <el-button @click="operLogs = []" :icon="Delete" text>清空</el-button>
        </div>
      </template>
      <div class="log-container">
        <div v-if="!operLogs.length" class="log-empty">暂无操作记录，请在上方执行操作</div>
        <div v-for="(log, idx) in operLogs" :key="idx" class="log-item" :class="log.type">
          <span class="log-time">{{ log.time }}</span>
          <span class="log-tag" :class="log.type">{{ log.type === 'success' ? '成功' : '失败' }}</span>
          <span>{{ log.message }}</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import request from '@/utils/request'

const systemCards = [
  { key: 'pos', name: '门店POS系统', desc: '门店销售终端，接收门店订单和会员数据', icon: 'POS', color: '#e91e8c', status: 'online' },
  { key: 'wms', name: 'WMS 仓储系统', desc: '仓储管理系统，推送入/出库单据', icon: '仓', color: '#409eff', status: 'online' },
  { key: 'yml', name: '云牧联（YML）', desc: '生产制造系统，推送生产任务', icon: '云', color: '#67c23a', status: 'online' }
]

const platforms = [
  { type: 'TAOBAO', name: '淘宝/天猫', color: '#ff6900' },
  { type: 'JD', name: '京东', color: '#c0392b' },
  { type: 'PDD', name: '拼多多', color: '#c0392b' },
  { type: 'DOUYIN', name: '抖音', color: '#161823' },
  { type: 'MEITUAN', name: '美团', color: '#f5a623' },
  { type: 'KUAISHOU', name: '快手', color: '#ff4906' },
  { type: 'MINIAPP', name: '微信小程序', color: '#07c160' },
  { type: 'YOUZAN', name: '有赞', color: '#3d73e8' },
  { type: 'WANLINIU', name: '万里牛', color: '#1890ff' }
]

// 平台API Key配置（本地维护，实际可对接后端保存）
const platformConfigs = reactive<Record<string, { appKey: string; appSecret: string; configured: boolean }>>({
  TAOBAO: { appKey: '', appSecret: '', configured: false },
  JD: { appKey: '', appSecret: '', configured: false },
  PDD: { appKey: '', appSecret: '', configured: false },
  DOUYIN: { appKey: '', appSecret: '', configured: false },
  MEITUAN: { appKey: '', appSecret: '', configured: false },
  KUAISHOU: { appKey: '', appSecret: '', configured: false },
  MINIAPP: { appKey: '', appSecret: '', configured: false },
  YOUZAN: { appKey: '', appSecret: '', configured: false },
  WANLINIU: { appKey: '', appSecret: '', configured: false }
})

const apiKeyDialogVisible = ref(false)
const editingPlatform = ref<{ type: string; name: string; color: string } | null>(null)
const apiKeyForm = reactive({ appKey: '', appSecret: '' })

function openApiKeyDialog(p: typeof platforms[0]) {
  editingPlatform.value = p
  const cfg = platformConfigs[p.type]
  apiKeyForm.appKey = cfg?.appKey || ''
  apiKeyForm.appSecret = cfg?.appSecret || ''
  apiKeyDialogVisible.value = true
}

function saveApiKey() {
  if (!editingPlatform.value) return
  const type = editingPlatform.value.type
  platformConfigs[type].appKey = apiKeyForm.appKey
  platformConfigs[type].appSecret = apiKeyForm.appSecret
  platformConfigs[type].configured = !!(apiKeyForm.appKey && apiKeyForm.appSecret)
  apiKeyDialogVisible.value = false
  ElMessage.success(`${editingPlatform.value.name} API Key 已保存`)
  addLog('success', `[配置] ${editingPlatform.value.name} API Key 已更新`)
}

const omsStatCards = [
  { key: 'totalOrders', label: '总订单', cls: '' },
  { key: 'todayOrders', label: '今日新增', cls: 'blue' },
  { key: 'pendingOrders', label: '待处理', cls: 'warning' },
  { key: 'routedOrders', label: '已路由', cls: 'success' },
  { key: 'exceptionOrders', label: '异常', cls: 'danger' },
  { key: 'completedOrders', label: '已完成', cls: 'success' }
]

const processTaskStats = [
  { key: 'total', label: '总任务数', cls: '' },
  { key: 'pending', label: '待执行', cls: 'blue' },
  { key: 'running', label: '执行中', cls: 'warning' },
  { key: 'completed', label: '已完成', cls: 'success' },
  { key: 'cancelled', label: '已取消', cls: 'danger' }
]

const syncing = reactive<Record<string, boolean>>({})
const activeSection = ref('')
const operLogs = ref<any[]>([])

// OMS数据
const omsHealth = reactive<any>({})
const omsStats = reactive<any>({})
const omsLoading = ref(false)
const pendingOrders = ref<any[]>([])
const exceptionOrders = ref<any[]>([])

// 表单
const wmsInbound = reactive({ inboundNo: '', warehouseCode: '', supplierCode: '' })
const wmsOutbound = reactive({ outboundNo: '', warehouseCode: '', customerCode: '' })
const ymlTask = reactive({ taskNo: '', productCode: '', planQty: 1, planStartTime: '', planEndTime: '' })
const ymlInbound = reactive({ taskNo: '', inboundQty: 1, warehouseCode: '' })
const posOrder = reactive({ posOrderNo: '', shopCode: '', cashierName: '', orderAmount: 0 })
const pullForm = reactive({ platformType: '', dateRange: [] as string[] })

// 云牧联 - 工序任务单
const ymlTab = ref('tasks')
const processTasks = ref<any[]>([])
const taskLoading = ref(false)
const taskTotal = ref(0)
const taskCurrent = ref(1)
const taskPageSize = ref(20)
const taskQuery = reactive<{ processName: string; status: number | null }>({ processName: '', status: null })
const ymlStats = reactive<Record<string, number>>({})

// 云牧联 - 商品
const ymlProducts = ref<any[]>([])
const ymlProductLoading = ref(false)
const ymlProductKeyword = ref('')

function addLog(type: 'success' | 'error', message: string) {
  operLogs.value.unshift({ type, message, time: new Date().toLocaleTimeString() })
}

function showSection(s: string) {
  activeSection.value = activeSection.value === s ? '' : s
  if (s === 'yml' && activeSection.value === 'yml') {
    loadProcessTaskStats()
    loadProcessTasks()
  }
}

// ========== 商品同步 ==========
async function syncProduct(system: string) {
  const key = `${system}_product`
  syncing[key] = true
  try {
    await request<any>({ url: `/integration/${system}/products/batch-sync`, method: 'post' })
    addLog('success', `[${system.toUpperCase()}] 批量同步商品成功`)
    ElMessage.success('商品同步成功')
  } catch (e: any) {
    addLog('error', `[${system.toUpperCase()}] 批量同步商品失败`)
    ElMessage.error('同步失败')
  } finally { syncing[key] = false }
}

// ========== WMS ==========
async function pushWmsInbound() {
  syncing['wms_inbound'] = true
  try {
    await request<any>({ url: '/integration/wms/inbounds/create', method: 'post', data: wmsInbound })
    addLog('success', `[WMS] 推送入库单 ${wmsInbound.inboundNo} 成功`)
    ElMessage.success('入库单推送成功')
  } catch {
    addLog('error', '[WMS] 推送入库单失败')
    ElMessage.error('推送失败')
  } finally { syncing['wms_inbound'] = false }
}

async function pushWmsOutbound() {
  syncing['wms_outbound'] = true
  try {
    await request<any>({ url: '/integration/wms/outbounds/create', method: 'post', data: wmsOutbound })
    addLog('success', `[WMS] 推送出库单 ${wmsOutbound.outboundNo} 成功`)
    ElMessage.success('出库单推送成功')
  } catch {
    addLog('error', '[WMS] 推送出库单失败')
    ElMessage.error('推送失败')
  } finally { syncing['wms_outbound'] = false }
}

// ========== YML ==========
async function loadProcessTaskStats() {
  try {
    const res = await request<any>({ url: '/integration/yml/doc/process-tasks/stats', method: 'get' })
    if (res?.data) Object.assign(ymlStats, res.data)
  } catch {}
}

async function loadProcessTasks() {
  taskLoading.value = true
  try {
    const params: any = { current: taskCurrent.value, size: taskPageSize.value }
    if (taskQuery.processName) params.processName = taskQuery.processName
    if (taskQuery.status !== null) params.status = taskQuery.status
    const res = await request<any>({ url: '/integration/yml/doc/process-tasks', method: 'get', params })
    if (res?.data) {
      processTasks.value = res.data.records || []
      taskTotal.value = res.data.total || 0
    }
  } catch { ElMessage.error('加载工序任务单失败') } finally { taskLoading.value = false }
}

async function loadYmlProducts() {
  ymlProductLoading.value = true
  try {
    const params: any = { limit: 100 }
    if (ymlProductKeyword.value) params.keyword = ymlProductKeyword.value
    const res = await request<any>({ url: '/integration/yml/soap/products', method: 'get', params })
    if (res?.data) ymlProducts.value = res.data || []
  } catch { ElMessage.error('读取云牧联商品失败，请确认SOAP服务连接正常') } finally { ymlProductLoading.value = false }
}

async function pushYmlTask() {
  syncing['yml_task'] = true
  try {
    await request<any>({ url: '/integration/yml/production/tasks/push', method: 'post', data: ymlTask })
    addLog('success', `[YML] 推送生产任务 ${ymlTask.taskNo} 成功`)
    ElMessage.success('生产任务推送成功')
  } catch {
    addLog('error', '[YML] 推送生产任务失败')
    ElMessage.error('推送失败')
  } finally { syncing['yml_task'] = false }
}

async function receiveYmlInbound() {
  syncing['yml_inbound'] = true
  try {
    await request<any>({ url: '/integration/yml/production/inbounds/receive', method: 'post', data: ymlInbound })
    addLog('success', `[YML] 接收生产入库单 ${ymlInbound.taskNo} 成功`)
    ElMessage.success('入库单接收成功')
  } catch {
    addLog('error', '[YML] 接收生产入库单失败')
    ElMessage.error('接收失败')
  } finally { syncing['yml_inbound'] = false }
}

// ========== POS ==========
async function receivePosOrder() {
  syncing['pos_order'] = true
  try {
    await request<any>({ url: '/integration/pos/orders/receive', method: 'post', data: posOrder })
    addLog('success', `[POS] 接收门店订单 ${posOrder.posOrderNo} 成功`)
    ElMessage.success('订单接收成功')
  } catch {
    addLog('error', '[POS] 接收门店订单失败')
    ElMessage.error('接收失败')
  } finally { syncing['pos_order'] = false }
}

// ========== OMS 监控 ==========
async function loadOmsHealth() {
  try {
    const res = await request<any>({ url: '/oms/monitor/health', method: 'get' })
    if (res?.data) Object.assign(omsHealth, res.data)
  } catch {}
}

async function loadOmsStats() {
  omsLoading.value = true
  try {
    const [statsRes, pendingRes, exceptionRes] = await Promise.all([
      request<any>({ url: '/oms/monitor/statistics', method: 'get' }),
      request<any>({ url: '/oms/monitor/pending-orders', method: 'get', params: { limit: 20 } }),
      request<any>({ url: '/oms/monitor/exception-orders', method: 'get', params: { limit: 20 } })
    ])
    if (statsRes?.data) Object.assign(omsStats, statsRes.data)
    if (pendingRes?.data) pendingOrders.value = pendingRes.data || []
    if (exceptionRes?.data) exceptionOrders.value = exceptionRes.data || []
  } catch { ElMessage.error('加载OMS数据失败') } finally { omsLoading.value = false }
}

async function processOrder(orderId: number) {
  const key = `process_${orderId}`
  syncing[key] = true
  try {
    await request<any>({ url: `/oms/monitor/process-order/${orderId}`, method: 'post' })
    addLog('success', `[OMS] 订单 ${orderId} 处理成功`)
    ElMessage.success('处理成功')
    loadOmsStats()
  } catch {
    addLog('error', `[OMS] 订单 ${orderId} 处理失败`)
    ElMessage.error('处理失败')
  } finally { syncing[key] = false }
}

async function batchProcess() {
  syncing['batch_process'] = true
  try {
    await request<any>({ url: '/oms/monitor/batch-process-pending', method: 'post' })
    addLog('success', '[OMS] 批量处理待处理订单完成')
    ElMessage.success('批量处理成功')
    loadOmsStats()
  } catch {
    addLog('error', '[OMS] 批量处理失败')
    ElMessage.error('批量处理失败')
  } finally { syncing['batch_process'] = false }
}

// ========== 订单拉取 ==========
async function quickPull(platformType: string) {
  const key = `pull_${platformType}`
  syncing[key] = true
  try {
    await request<any>({ url: `/oms/pull/${platformType}`, method: 'post' })
    addLog('success', `[拉单] ${platformType} 最近24小时订单拉取成功`)
    ElMessage.success('拉取成功')
  } catch {
    addLog('error', `[拉单] ${platformType} 拉取失败`)
    ElMessage.error('拉取失败')
  } finally { syncing[key] = false }
}

async function manualPull() {
  if (!pullForm.platformType) { ElMessage.warning('请选择平台'); return }
  if (!pullForm.dateRange?.length) { ElMessage.warning('请选择时间范围'); return }
  syncing['manual_pull'] = true
  try {
    const url = pullForm.platformType === 'ALL' ? '/oms/pull/all' : '/oms/pull/manual'
    const params: any = { startTime: pullForm.dateRange[0], endTime: pullForm.dateRange[1] }
    if (pullForm.platformType !== 'ALL') params.platformType = pullForm.platformType
    await request<any>({ url, method: 'post', params })
    addLog('success', `[拉单] ${pullForm.platformType} 手动拉取完成（${pullForm.dateRange[0]} ~ ${pullForm.dateRange[1]}）`)
    ElMessage.success('拉取成功')
  } catch {
    addLog('error', '[拉单] 手动拉取失败')
    ElMessage.error('拉取失败')
  } finally { syncing['manual_pull'] = false }
}

onMounted(() => {
  loadOmsHealth()
})

// ========== 生产数据库转发（192.168.50.16） ==========
const relayStatus = ref<'idle' | 'ok' | 'error'>('idle')
const relayPinging = ref(false)
const relayPingResult = ref('')
const relayTab = ref('tables')

// 表浏览
const relayDb = ref('hy_dt')
const relayTables = ref<string[]>([])
const relayTableLoading = ref(false)
const selectedRelayTable = ref('')
const relayColumns = ref<any[]>([])
const relayColumnLoading = ref(false)
const relayPreviewData = ref<any[]>([])
const relayPreviewCols = ref<string[]>([])
const relayPreviewLoading = ref(false)
const relayPreviewTotal = ref(0)

// SQL查询
const sqlDb = ref('hy_dt')
const sqlText = ref('')
const sqlRunning = ref(false)
const sqlResult = ref<any[]>([])
const sqlCols = ref<string[]>([])
const sqlTotal = ref(0)

async function pingRelay() {
  relayPinging.value = true
  relayPingResult.value = ''
  try {
    const res = await request<any>({ url: '/integration/production/ping', method: 'get' })
    relayStatus.value = 'ok'
    const d = res?.data?.data || res?.data || {}
    relayPingResult.value = `连接成功！转发服务版本: ${d.relay_version || '-'}，SQL Server: ${d.sqlserver || d.host || '192.168.50.13'}，响应时间: ${d.latency_ms ?? d.ping_ms ?? '-'}ms`
    addLog('success', '[生产DB] 192.168.50.16 → 192.168.50.13 连通测试成功')
    // 连通成功后自动加载当前选中数据库的表列表
    await loadRelayTables()
  } catch (e: any) {
    relayStatus.value = 'error'
    relayPingResult.value = `连接失败：${e?.message || '转发服务无响应，请检查192.168.50.16:9090是否在线'}`
    addLog('error', '[生产DB] 连通测试失败，请检查SSH隧道和转发服务')
  } finally { relayPinging.value = false }
}

async function loadRelayTables() {
  relayTableLoading.value = true
  selectedRelayTable.value = ''
  relayColumns.value = []
  relayPreviewData.value = []
  relayPreviewCols.value = []
  try {
    const res = await request<any>({ url: '/integration/production/tables', method: 'get', params: { db: relayDb.value } })
    // 实际结构: res.data.data.data = [{TABLE_NAME:'...', TABLE_TYPE:'...'}, ...]
    const payload = res?.data?.data || res?.data || {}
    const rawList: any[] = Array.isArray(payload) ? payload
      : Array.isArray(payload.data) ? payload.data
      : Array.isArray(payload.tables) ? payload.tables
      : []
    // 兼容对象格式 {TABLE_NAME:'xxx'} 和字符串格式 'xxx'
    relayTables.value = rawList.map((t: any) => (typeof t === 'string' ? t : (t.TABLE_NAME || t.name || t.tableName || String(t))))
    addLog('success', `[生产DB] 获取 ${relayDb.value} 表列表成功，共 ${relayTables.value.length} 张表`)
    // 自动选中第一张表
    if (relayTables.value.length > 0) {
      await selectRelayTable(relayTables.value[0])
    }
  } catch (e: any) {
    ElMessage.error('获取表列表失败')
    addLog('error', `[生产DB] 获取表列表失败: ${e?.message || e}`)
  } finally { relayTableLoading.value = false }
}

async function selectRelayTable(tableName: string) {
  selectedRelayTable.value = tableName
  relayColumnLoading.value = true
  relayColumns.value = []
  relayPreviewData.value = []
  relayPreviewCols.value = []
  try {
    const res = await request<any>({ url: `/integration/production/columns/${tableName}`, method: 'get' })
    // 实际结构: res.data.data.data = [{COLUMN_NAME, DATA_TYPE, IS_NULLABLE}, ...]
    const payload = res?.data?.data || res?.data || {}
    const rawList: any[] = Array.isArray(payload) ? payload
      : Array.isArray(payload.data) ? payload.data
      : Array.isArray(payload.columns) ? payload.columns
      : []
    relayColumns.value = rawList.map((c: any) => ({
      name: c.COLUMN_NAME || c.name || c.column_name || c.Field || '',
      type: `${c.DATA_TYPE || c.type || ''}${c.CHARACTER_MAXIMUM_LENGTH ? `(${c.CHARACTER_MAXIMUM_LENGTH})` : ''}`,
      nullable: (c.IS_NULLABLE || c.nullable || 'YES') === 'YES'
    }))
  } catch {
    ElMessage.error('获取字段结构失败')
  } finally { relayColumnLoading.value = false }
}

async function previewRelayTable() {
  if (!selectedRelayTable.value) return
  relayPreviewLoading.value = true
  try {
    const sql = `SELECT TOP 100 * FROM ${selectedRelayTable.value}`
    const res = await request<any>({
      url: '/integration/production/query',
      method: 'post',
      data: { sql, db: relayDb.value, page: 1, pageSize: 100 }
    })
    // 实际结构: res.data.data.data = [...rows]
    const payload = res?.data?.data || res?.data || {}
    const rows: any[] = Array.isArray(payload) ? payload
      : Array.isArray(payload.data) ? payload.data
      : Array.isArray(payload.rows) ? payload.rows
      : []
    relayPreviewData.value = rows
    relayPreviewTotal.value = payload.total || rows.length
    relayPreviewCols.value = rows.length > 0 ? Object.keys(rows[0]) : []
    addLog('success', `[生产DB] 预览 ${selectedRelayTable.value} 成功，共 ${relayPreviewTotal.value} 行`)
  } catch {
    ElMessage.error('查询表数据失败')
    addLog('error', `[生产DB] 预览 ${selectedRelayTable.value} 失败`)
  } finally { relayPreviewLoading.value = false }
}

async function runSql() {
  if (!sqlText.value.trim()) { ElMessage.warning('请输入SQL语句'); return }
  if (!sqlText.value.trim().toUpperCase().startsWith('SELECT')) {
    ElMessage.warning('仅支持 SELECT 查询')
    return
  }
  sqlRunning.value = true
  sqlResult.value = []
  sqlCols.value = []
  sqlTotal.value = 0
  try {
    const res = await request<any>({
      url: '/integration/production/query',
      method: 'post',
      data: { sql: sqlText.value.trim(), db: sqlDb.value, page: 1, pageSize: 500 }
    })
    const payload = res?.data?.data || res?.data || {}
    const rows: any[] = Array.isArray(payload) ? payload
      : Array.isArray(payload.data) ? payload.data
      : Array.isArray(payload.rows) ? payload.rows
      : []
    sqlResult.value = rows
    sqlTotal.value = payload.total || rows.length
    sqlCols.value = rows.length > 0 ? Object.keys(rows[0]) : []
    addLog('success', `[生产DB] SQL查询成功，返回 ${rows.length} 行`)
    ElMessage.success(`查询成功，共 ${sqlTotal.value} 行`)
  } catch (e: any) {
    const msg = e?.message || 'SQL执行失败'
    addLog('error', `[生产DB] SQL查询失败：${msg}`)
    ElMessage.error(msg)
  } finally { sqlRunning.value = false }
}
</script>

<style scoped lang="scss">
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.system-card { cursor: default; }
.system-header { display: flex; align-items: center; gap: 12px; }
.system-icon {
  width: 48px; height: 48px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 18px; font-weight: 700; flex-shrink: 0;
}
.system-name { font-size: 15px; font-weight: 600; color: #303133; }
.system-desc { font-size: 12px; color: #909399; margin-top: 2px; }
.system-actions { display: flex; gap: 8px; flex-wrap: wrap; }

/* OMS统计 */
.oms-stat-card {
  text-align: center; padding: 12px 8px;
  background: #f5f7fa; border-radius: 8px;

  &.blue { background: #ecf5ff; .oms-stat-value { color: #409eff; } }
  &.warning { background: #fdf6ec; .oms-stat-value { color: #e6a23c; } }
  &.success { background: #f0f9eb; .oms-stat-value { color: #67c23a; } }
  &.danger { background: #fef0f0; .oms-stat-value { color: #f56c6c; } }

  .oms-stat-value { font-size: 26px; font-weight: bold; color: #303133; }
  .oms-stat-label { font-size: 12px; color: #909399; margin-top: 4px; }
}
.oms-section-title { font-size: 14px; font-weight: 600; color: #606266; margin-bottom: 8px; }

/* 平台状态总览 */
.platform-status-section { margin-bottom: 4px; }
.platform-status-title { font-size: 14px; font-weight: 600; color: #606266; margin-bottom: 12px; }
.platform-status-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 10px;
}
.platform-status-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: #fafafa;
  transition: border-color .2s;
}
.platform-status-card.configured { border-color: #b3e19d; background: #f0f9eb; }
.platform-badge {
  width: 38px; height: 38px; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 12px; font-weight: 700; flex-shrink: 0;
}
.platform-info { flex: 1; min-width: 0; }
.platform-name { font-size: 13px; font-weight: 600; color: #303133; margin-bottom: 2px; }

/* 平台快速拉取 */
.platform-grid { display: flex; gap: 12px; flex-wrap: wrap; padding: 8px 0; }

/* YML tip */
.tip-box { padding: 12px; background: #f5f7fa; border-radius: 8px; }
.tip-title { font-size: 14px; font-weight: 600; color: #606266; margin-bottom: 12px; }

/* 生产数据库转发 */
.relay-ping-result {
  display: flex; align-items: center; gap: 8px;
  padding: 10px 14px; border-radius: 6px; font-size: 13px;
  &.ok { background: #f0f9eb; color: #67c23a; border: 1px solid #b3e19d; }
  &.error { background: #fef0f0; color: #f56c6c; border: 1px solid #fbc4c4; }
}
.relay-table-grid {
  display: flex; flex-wrap: wrap; gap: 6px; max-height: 200px; overflow-y: auto;
  padding: 8px; background: #f8f9fb; border-radius: 6px;
}
.relay-table-tag { cursor: pointer; }
.relay-sub-title {
  font-size: 13px; font-weight: 600; color: #606266; margin-bottom: 8px;
  display: flex; align-items: center;
}

/* 日志 */
.log-container { max-height: 280px; overflow-y: auto; }
.log-empty { color: #c0c4cc; text-align: center; padding: 40px 0; font-size: 13px; }
.log-item {
  display: flex; align-items: center; gap: 8px;
  padding: 6px 0; border-bottom: 1px solid #f5f5f5; font-size: 13px;
}
.log-time { color: #c0c4cc; min-width: 80px; font-size: 12px; }
.log-tag { padding: 1px 6px; border-radius: 4px; font-size: 11px; min-width: 32px; text-align: center; }
.log-tag.success { background: #f0f9eb; color: #67c23a; }
.log-tag.error { background: #fef0f0; color: #f56c6c; }
</style>
