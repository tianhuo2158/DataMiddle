<template>
  <div class="bi-multi-dimension">
    <!-- 顶部快讯栏 -->
    <div class="snapshot-bar">
      <div class="snapshot-title">
        <el-icon class="title-icon"><DataBoard /></el-icon>
        <span>多维度自由拖拽分析平台</span>
        <el-tag class="year-tag" type="warning" size="small">管理年度 2026.04-2027.03</el-tag>
      </div>
      <div class="snapshot-kpis" v-loading="snapshotLoading">
        <div class="kpi-card" v-for="kpi in snapshotKpis" :key="kpi.label">
          <div class="kpi-label">{{ kpi.label }}</div>
          <div class="kpi-value" :style="{ color: kpi.color }">{{ kpi.value }}</div>
          <div class="kpi-sub" v-if="kpi.sub">{{ kpi.sub }}</div>
        </div>
      </div>
      <div class="snapshot-actions">
        <el-button size="small" type="primary" plain @click="refreshAll">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
        <el-button size="small" type="primary" plain @click="exportToExcel">
          <el-icon><Download /></el-icon> 导出
        </el-button>
      </div>
    </div>

    <!-- 主体区域 -->
    <div class="bi-main">
      <!-- 左侧维度控制面板（可拖拽排序） -->
      <div class="dim-panel" :class="{ collapsed: dimPanelCollapsed }">
        <div class="panel-header">
          <span class="panel-title" v-show="!dimPanelCollapsed">
            <el-icon><Setting /></el-icon> 维度控制台
          </span>
          <el-button text size="small" @click="dimPanelCollapsed = !dimPanelCollapsed">
            <el-icon><DArrowLeft v-if="!dimPanelCollapsed" /><DArrowRight v-else /></el-icon>
          </el-button>
        </div>

        <template v-if="!dimPanelCollapsed">
          <!-- 时间维度 -->
          <div class="dim-section">
            <div class="dim-section-title">
              <el-icon><Calendar /></el-icon>
              <span>时间维度</span>
              <el-switch v-model="filters.timeEnabled" size="small" style="margin-left:auto" />
            </div>
            <div v-if="filters.timeEnabled" class="time-level-chips">
              <div v-for="tl in timeLevelOptions" :key="tl.value" class="time-chip"
                :class="{ active: selectedTimeLevel === tl.value }"
                @click="selectTimeLevel(tl.value)">
                <span class="tl-icon">{{ tl.icon }}</span>
                <span class="tl-label">{{ tl.label }}</span>
              </div>
            </div>
            <!-- 时间范围选择 -->
            <div v-if="filters.timeEnabled" class="time-range-select">
              <el-select v-if="selectedTimeLevel === 1" v-model="selectedYear" placeholder="选择年度"
                size="small" style="width:100%" @change="onFilterChange">
                <el-option label="2026年度" value="2026" />
                <el-option label="2027年度" value="2027" />
              </el-select>
              <el-select v-else-if="selectedTimeLevel === 2" v-model="selectedQuarters" multiple collapse-tags
                placeholder="选择季度" size="small" style="width:100%" @change="onFilterChange">
                <el-option v-for="q in quarterOptions" :key="q.value" :label="q.label" :value="q.value" />
              </el-select>
              <el-select v-else-if="selectedTimeLevel === 3" v-model="selectedMonths" multiple collapse-tags
                placeholder="选择月份" size="small" style="width:100%" @change="onFilterChange">
                <el-option v-for="m in monthOptions" :key="m.value" :label="m.label" :value="m.value" />
              </el-select>
              <el-date-picker v-else-if="selectedTimeLevel >= 4" v-model="dateRange" type="daterange"
                range-separator="至" start-placeholder="开始" end-placeholder="结束"
                value-format="YYYY-MM-DD" size="small" style="width:100%"
                @change="onFilterChange" />
            </div>
          </div>

          <!-- 渠道维度（支持拖拽排序） -->
          <div class="dim-section">
            <div class="dim-section-title">
              <el-icon><Shop /></el-icon>
              <span>渠道选择</span>
              <el-switch v-model="filters.channelEnabled" size="small" style="margin-left:auto" />
            </div>
            <div v-if="filters.channelEnabled" class="dim-actions">
              <el-button text size="small" @click="selectAllChannels">
                <el-icon><Select /></el-icon> 全选
              </el-button>
              <el-button text size="small" @click="clearAllChannels">
                <el-icon><Close /></el-icon> 清空
              </el-button>
              <el-button text size="small" type="primary" @click="sortByTarget">
                <el-icon><Bottom /></el-icon> 按目标
              </el-button>
            </div>
            <div v-if="filters.channelEnabled" class="drag-container"
              @dragover.prevent="onDragOver"
              @drop="onDrop"
              @dragleave="onDragLeave">
              <div v-for="(ch, idx) in channels" :key="ch.code"
                class="channel-item"
                :class="{
                  selected: selectedChannels.includes(ch.code),
                  dragging: dragState.sourceIdx === idx,
                  'drag-over': dragState.targetIdx === idx,
                  'type-offline': ch.type === 'offline',
                  'type-online': ch.type === 'online'
                }"
                draggable="true"
                @dragstart="onDragStart($event, idx)"
                @dragend="onDragEnd"
                @click="toggleChannel(ch.code)">
                <el-icon class="drag-icon"><Rank /></el-icon>
                <span class="ch-name">{{ ch.name }}</span>
                <span class="ch-target">{{ fmtW(ch.annualTarget) }}</span>
                <el-icon v-if="selectedChannels.includes(ch.code)" class="check-icon"><Check /></el-icon>
              </div>
            </div>
          </div>

          <!-- 品类维度 -->
          <div class="dim-section">
            <div class="dim-section-title">
              <el-icon><Goods /></el-icon>
              <span>品类维度</span>
              <el-switch v-model="filters.categoryEnabled" size="small" style="margin-left:auto" />
            </div>
            <div v-if="filters.categoryEnabled" class="category-grid">
              <div v-for="cat in categories" :key="cat.code"
                class="category-card"
                :class="{ selected: selectedCategories.includes(cat.code) }"
                :style="selectedCategories.includes(cat.code) ? {
                  background: cat.color + '20',
                  borderColor: cat.color
                } : {}"
                @click="toggleCategory(cat.code)">
                <div class="cat-name">{{ cat.name }}</div>
                <div class="cat-pct" :style="{ color: cat.color }">{{ (cat.pct * 100).toFixed(1) }}%</div>
                <div class="cat-target">{{ fmtW(cat.annualTarget) }}</div>
              </div>
            </div>
          </div>

          <!-- SKU维度 -->
          <div class="dim-section">
            <div class="dim-section-title">
              <el-icon><Box /></el-icon>
              <span>SKU钻取</span>
              <el-switch v-model="filters.skuEnabled" size="small" style="margin-left:auto" />
            </div>
            <div v-if="filters.skuEnabled" class="sku-filter">
              <el-select v-model="selectedSkuCategory" placeholder="按品类筛选" clearable size="small"
                style="width:100%;margin-bottom:8px" @change="filterSkuByCategory">
                <el-option label="全部品类" value="" />
                <el-option v-for="cat in categories" :key="cat.code" :label="cat.name" :value="cat.code" />
              </el-select>
              <el-select v-model="selectedSkus" multiple collapse-tags collapse-tags-tooltip
                placeholder="选择SKU(可多选)" size="small" style="width:100%" @change="onFilterChange">
                <el-option v-for="sku in filteredSkus" :key="sku.code"
                  :label="sku.name" :value="sku.code">
                  <span>{{ sku.name }}</span>
                  <span style="float:right;color:#aaa;font-size:11px">{{ fmtW(sku.annualAmount) }}</span>
                </el-option>
              </el-select>
            </div>
          </div>

          <!-- 预警阈值 -->
          <div class="dim-section">
            <div class="dim-section-title">
              <el-icon><Warning /></el-icon>
              <span>预警阈值</span>
            </div>
            <div class="threshold-control">
              <el-slider v-model="alertThreshold" :min="50" :max="100" :step="5" show-stops />
              <div class="threshold-legend">
                <span class="t-red">红 &lt;70%</span>
                <span class="t-orange">橙 70-{{ alertThreshold }}%</span>
                <span class="t-green">绿 ≥{{ alertThreshold }}%</span>
              </div>
            </div>
          </div>

          <!-- 重置按钮 -->
          <div class="dim-section">
            <el-button type="danger" plain size="small" style="width:100%" @click="resetAllFilters">
              <el-icon><RefreshLeft /></el-icon> 重置全部筛选
            </el-button>
          </div>
        </template>
      </div>

      <!-- 右侧内容区 -->
      <div class="content-area">
        <!-- Tab导航 -->
        <div class="tab-bar">
          <div v-for="tab in tabs" :key="tab.key"
            class="tab-item"
            :class="{ active: activeTab === tab.key }"
            @click="switchTab(tab.key)">
            <el-icon><component :is="tab.icon" /></el-icon>
            <span>{{ tab.label }}</span>
            <el-badge v-if="tab.key === 'alert' && alertCount > 0" :value="alertCount" type="danger" />
          </div>
        </div>

        <!-- Tab内容 -->
        <div class="tab-content">
          <!-- 1. 穿透下钻 -->
          <div v-show="activeTab === 'drilldown'" class="drilldown-tab">
            <!-- KPI汇总行 -->
            <div class="kpi-row" v-loading="drillLoading">
              <div class="big-kpi" v-for="kpi in drillKpis" :key="kpi.label"
                :style="{ borderTopColor: kpi.color || '#409EFF' }">
                <div class="bk-label">{{ kpi.label }}</div>
                <div class="bk-value" :style="{ color: kpi.color }">{{ kpi.value }}</div>
                <div class="bk-sub" v-if="kpi.sub">{{ kpi.sub }}</div>
                <div v-if="kpi.progress !== undefined" class="bk-progress">
                  <el-progress :percentage="Math.min(100, kpi.progress * 100)"
                    :color="kpi.color" :show-text="false" :stroke-width="6" />
                </div>
              </div>
            </div>

            <!-- 面包屑 + 工具栏 -->
            <div class="toolbar-row">
              <div class="breadcrumbs">
                <el-icon><HomeFilled /></el-icon>
                <span v-for="(crumb, i) in drillPath" :key="i" class="crumb">
                  <span class="crumb-sep" v-if="i > 0">/</span>
                  <span class="crumb-link" :class="{ active: i === drillPath.length - 1 }"
                    @click="drillTo(crumb, i)">{{ crumb.label }}</span>
                </span>
              </div>
              <div class="toolbar-actions">
                <el-tag size="small" effect="plain">{{ currentLevelLabel }}</el-tag>
                <el-button size="small" @click="drillUp" :disabled="drillPath.length <= 1">
                  <el-icon><ArrowUp /></el-icon> 上一层
                </el-button>
                <el-button-group size="small">
                  <el-button :type="viewMode === 'table' ? 'primary' : ''" @click="viewMode = 'table'">
                    <el-icon><Grid /></el-icon> 表格
                  </el-button>
                  <el-button :type="viewMode === 'chart' ? 'primary' : ''" @click="viewMode = 'chart'">
                    <el-icon><DataAnalysis /></el-icon> 图表
                  </el-button>
                </el-button-group>
              </div>
            </div>

            <!-- 数据展示区 -->
            <div class="data-display">
              <!-- 表格视图 -->
              <div v-if="viewMode === 'table'" class="table-view">
                <el-table :data="drillData" stripe :row-class-name="drillRowClass"
                  @row-click="onDrillRowClick" max-height="420" v-loading="drillLoading">
                  <el-table-column label="维度" min-width="160" fixed>
                    <template #default="{ row }">
                      <div class="drill-cell" :class="{ future: row.isFuture }">
                        <el-icon v-if="!row.isFuture && row.hasChildren" class="expand-icon">
                          <ArrowRight />
                        </el-icon>
                        <span class="dim-label">{{ row.dimensionLabel }}</span>
                        <el-tag v-if="row.isFuture" size="small" type="info">待完成</el-tag>
                        <el-tag v-if="row.dimension === 'channel'" size="small" type="success" effect="plain">
                          {{ row.channelCode || '' }}
                        </el-tag>
                        <el-tag v-if="row.dimension === 'category'" size="small" type="warning" effect="plain">
                          {{ row.budgetGroup || '' }}
                        </el-tag>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column label="目标" min-width="120" align="right" sortable>
                    <template #default="{ row }">
                      <span class="num-cell target">{{ fmtY(row.targetAmount) }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="已完成" min-width="120" align="right" sortable>
                    <template #default="{ row }">
                      <span class="num-cell actual" :style="{ color: row.isFuture ? '#ccc' : '#409EFF' }">
                        {{ row.isFuture ? '—' : fmtY(row.actualAmount) }}
                      </span>
                    </template>
                  </el-table-column>
                  <el-table-column label="差距" min-width="110" align="right" sortable>
                    <template #default="{ row }">
                      <span v-if="!row.isFuture"
                        :class="row.gapAmount > 0 ? 'gap-bad' : 'gap-good'">
                        {{ row.gapAmount > 0 ? '-' : '+' }}{{ fmtY(Math.abs(row.gapAmount)) }}
                      </span>
                      <span v-else style="color:#ccc">—</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="完成率" min-width="200" sortable prop="completionRate">
                    <template #default="{ row }">
                      <div v-if="!row.isFuture" class="rate-cell">
                        <div class="rate-bar">
                          <div class="rate-fill"
                            :style="{
                              width: Math.min(100, row.completionRate * 100) + '%',
                              background: rateColor(row.completionRate)
                            }" />
                        </div>
                        <span class="rate-pct" :style="{ color: rateColor(row.completionRate) }">
                          {{ pct(row.completionRate) }}
                        </span>
                      </div>
                      <span v-else style="color:#ccc">—</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="100" align="center">
                    <template #default="{ row }">
                      <el-button v-if="row.hasChildren && !row.isFuture" size="small" type="primary" link
                        @click.stop="onDrillRowClick(row)">
                        穿透 <el-icon><ArrowRight /></el-icon>
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>

              <!-- 图表视图 -->
              <div v-else class="chart-view">
                <div class="chart-header">
                  <span class="chart-title">多维度完成率对比</span>
                  <div class="chart-type-btns">
                    <el-radio-group v-model="chartType" size="small">
                      <el-radio-button value="bar">柱状图</el-radio-button>
                      <el-radio-button value="line">折线图</el-radio-button>
                      <el-radio-button value="pie">饼图</el-radio-button>
                    </el-radio-group>
                  </div>
                </div>
                <div ref="drillChartRef" style="height: 400px" />
              </div>
            </div>

            <!-- 趋势图 -->
            <div class="trend-section" v-loading="trendLoading">
              <div class="section-header">
                <span class="section-title">
                  <el-icon><TrendCharts /></el-icon> 趋势走势
                </span>
                <div class="trend-range-btns">
                  <span v-for="r in trendRanges" :key="r.days"
                    class="range-btn"
                    :class="{ active: trendRange === r.days }"
                    @click="trendRange = r.days; loadTrend()">{{ r.label }}</span>
                </div>
              </div>
              <div ref="trendChartRef" style="height: 280px" />
            </div>
          </div>

          <!-- 2. 渠道作战地图 -->
          <div v-show="activeTab === 'channel'" class="channel-tab">
            <div class="toolbar-row">
              <span class="scope-label">时间范围：</span>
              <div class="scope-btns">
                <span v-for="s in scopeOptions" :key="s.value"
                  class="scope-btn"
                  :class="{ active: channelScope === s.value }"
                  @click="channelScope = s.value; loadChannelMap()">{{ s.label }}</span>
              </div>
            </div>

            <div class="global-bar" v-if="channelMapData" v-loading="channelLoading">
              <div class="gb-item" v-for="g in channelGlobalKpis" :key="g.label">
                <div class="gb-label">{{ g.label }}</div>
                <div class="gb-value" :style="{ color: g.color }">{{ g.value }}</div>
              </div>
            </div>

            <div class="channel-grid" v-loading="channelLoading">
              <div v-for="card in channelCards" :key="card.channelCode"
                class="ch-card"
                :class="'status-' + card.statusLevel"
                @click="drillIntoChannel(card.channelCode)">
                <div class="ch-header">
                  <span class="ch-badge" :style="{ background: card.statusColor }">
                    {{ card.statusLevel }}
                  </span>
                  <span class="ch-name">{{ card.channelName }}</span>
                </div>
                <div class="ch-metrics">
                  <div class="ch-m">
                    <div class="cm-label">目标</div>
                    <div class="cm-value">{{ fmtW(card.target) }}</div>
                  </div>
                  <div class="ch-m">
                    <div class="cm-label">完成</div>
                    <div class="cm-value actual">{{ fmtW(card.actual) }}</div>
                  </div>
                  <div class="ch-m">
                    <div class="cm-label">差距</div>
                    <div class="cm-value" :class="card.gap > 0 ? 'gap-bad' : 'gap-good'">
                      {{ fmtW(card.gap) }}
                    </div>
                  </div>
                </div>
                <div class="ch-progress">
                  <div class="progress-bar">
                    <div class="progress-fill"
                      :style="{
                        width: Math.min(100, card.rate * 100) + '%',
                        background: card.statusColor
                      }" />
                  </div>
                  <div class="progress-label" :style="{ color: card.statusColor }">
                    {{ pct(card.rate) }}
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 3. 品类矩阵 -->
          <div v-show="activeTab === 'matrix'" class="matrix-tab">
            <div class="toolbar-row">
              <el-radio-group v-model="matrixScope" size="small" @change="loadMatrix">
                <el-radio-button value="ytd">年累计</el-radio-button>
                <el-radio-button value="quarter">本季</el-radio-button>
                <el-radio-button value="month">本月</el-radio-button>
              </el-radio-group>
            </div>
            <div class="matrix-wrap" v-loading="matrixLoading">
              <table class="heat-matrix">
                <thead>
                  <tr>
                    <th class="corner-cell">渠道 \ 品类</th>
                    <th v-for="grp in matrixGroups" :key="grp">{{ grp }}</th>
                    <th class="total-col">合计</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="row in matrixData" :key="row.channel || row.channelCode">
                    <td class="row-header">{{ row.channel }}</td>
                    <td v-for="grp in matrixGroups" :key="grp"
                      class="matrix-cell"
                      :class="getCellClass(row[grp + '_rate'])">
                      <div class="cell-rate">{{ pct(row[grp + '_rate']) }}</div>
                      <div class="cell-amount">{{ fmtW(row[grp + '_actual']) }}</div>
                    </td>
                    <td class="matrix-cell total-col" :class="getCellClass(row.totalRate)">
                      <div class="cell-rate">{{ pct(row.totalRate) }}</div>
                      <div class="cell-amount">{{ fmtW(row.totalActual) }}</div>
                    </td>
                  </tr>
                </tbody>
              </table>
              <div class="matrix-legend">
                <span class="leg-item exceed">■ 超额 ≥105%</span>
                <span class="leg-item normal">■ 正常 90-105%</span>
                <span class="leg-item warn">■ 预警 70-90%</span>
                <span class="leg-item danger">■ 告警 &lt;70%</span>
              </div>
            </div>
          </div>

          <!-- 4. SKU穿透 -->
          <div v-show="activeTab === 'sku'" class="sku-tab">
            <div class="toolbar-row">
              <el-radio-group v-model="skuGroup" size="small" @change="loadSku">
                <el-radio-button value="">全品类</el-radio-button>
                <el-radio-button value="礼盒">礼盒</el-radio-button>
                <el-radio-button value="生鲜">生鲜</el-radio-button>
                <el-radio-button value="熟食+其他">熟食+其他</el-radio-button>
                <el-radio-button value="新品">新品</el-radio-button>
              </el-radio-group>
              <el-button-group size="small" style="margin-left:auto">
                <el-button :type="skuView === 'amount' ? 'primary' : ''" @click="skuView = 'amount'">金额</el-button>
                <el-button :type="skuView === 'qty' ? 'primary' : ''" @click="skuView = 'qty'">数量</el-button>
              </el-button-group>
            </div>
            <el-table :data="skuData" stripe v-loading="skuLoading" max-height="500"
              :row-class-name="skuRowClass">
              <el-table-column type="index" label="序" width="50" align="center" fixed />
              <el-table-column prop="skuCode" label="编码" width="90" fixed />
              <el-table-column label="商品名称" min-width="180" fixed>
                <template #default="{ row }">
                  <span>{{ row.skuName || row.sku_code }}</span>
                  <span style="color:#aaa;font-size:11px;margin-left:6px">
                    ¥{{ row.unitPrice || 0 }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="年度目标" min-width="110" align="right">
                <template #default="{ row }">
                  {{ skuView === 'amount' ? fmtW(row.annualAmountTarget || row.targetAmount || 0) : row.annualQtyTarget?.toLocaleString() || row.targetQty?.toLocaleString() || '-' }}
                </template>
              </el-table-column>
              <el-table-column label="已完成" min-width="110" align="right">
                <template #default="{ row }">
                  <span style="color:#409EFF">
                    {{ skuView === 'amount' ? fmtW(row.actual || row.actualAmount || 0) : row.actualQty?.toLocaleString() || '-' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="差距" min-width="100" align="right">
                <template #default="{ row }">
                  <span :class="(row.gap || 0) > 0 ? 'gap-bad' : 'gap-good'">
                    {{ fmtW(row.gap || 0) }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="完成率" min-width="160" sortable prop="rate">
                <template #default="{ row }">
                  <div class="rate-cell">
                    <div class="rate-bar">
                      <div class="rate-fill"
                        :style="{
                          width: Math.min(100, (row.rate || 0) * 100) + '%',
                          background: rateColor(row.rate || 0)
                        }" />
                    </div>
                    <span class="rate-pct" :style="{ color: rateColor(row.rate || 0) }">
                      {{ pct(row.rate || 0) }}
                    </span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="statusTagType(row.rate || 0)" size="small">
                    {{ row.status || getStatusByRate(row.rate || 0) }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 5. 预警中心 -->
          <div v-show="activeTab === 'alert'" class="alert-tab">
            <div class="toolbar-row">
              <span>预警阈值：</span>
              <el-slider v-model="alertThreshold" :min="50" :max="100" :step="5"
                show-stops style="width:200px;margin:0 16px" />
              <span style="color:#E6A23C">完成率 &lt; {{ alertThreshold }}% 触发预警</span>
              <el-button size="small" type="warning" @click="loadAlerts" style="margin-left:auto">
                <el-icon><Refresh /></el-icon> 刷新
              </el-button>
            </div>
            <div class="alert-grid" v-loading="alertLoading">
              <div v-for="a in alertData" :key="a.itemKey"
                class="alert-card"
                :class="'alert-' + a.severity">
                <div class="ac-header">
                  <el-icon><Warning /></el-icon>
                  <span class="ac-title">{{ a.itemName }}</span>
                  <el-tag :type="a.severity === 'danger' ? 'danger' : a.severity === 'warning' ? 'warning' : 'info'"
                    size="small" effect="plain">
                    {{ a.severity === 'danger' ? '严重' : a.severity === 'warning' ? '警告' : '关注' }}
                  </el-tag>
                </div>
                <div class="ac-metrics">
                  <span>目标：{{ fmtY(a.target || 0) }}</span>
                  <span>完成：{{ fmtY(a.actual || 0) }}</span>
                  <span class="gap-bad">差距：{{ fmtY(a.gap || 0) }}</span>
                </div>
                <div class="rate-cell" style="margin-top:6px">
                  <div class="rate-bar">
                    <div class="rate-fill"
                      :style="{
                        width: Math.min(100, (a.rate || 0) * 100) + '%',
                        background: rateColor(a.rate || 0)
                      }" />
                  </div>
                  <span class="rate-pct" :style="{ color: rateColor(a.rate || 0) }">
                    {{ pct(a.rate || 0) }}
                  </span>
                </div>
              </div>
              <div v-if="alertData.length === 0 && !alertLoading"
                class="no-alert">
                <el-icon color="#67C23A" :size="48"><CircleCheck /></el-icon>
                <span>当前无预警项目，各项指标正常</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import axios from 'axios'
import * as echarts from 'echarts'
import {
  DataBoard, Calendar, Shop, Goods, Box, Warning, Setting,
  ArrowRight, ArrowUp, DArrowLeft, DArrowRight, Rank, Check, Close, Bottom,
  Grid, DataAnalysis, Refresh, Download, RefreshLeft, TrendCharts,
  HomeFilled, Select, CircleCheck
} from '@element-plus/icons-vue'
import type {
  DrilldownRow, TrendPoint, AlertItem, ChannelBattleCard,
  DimensionItem
} from './bi-dimensions'

const BASE = '/api/finance/budget-drilldown'

// ==== 状态定义 ====
const dimPanelCollapsed = ref(false)
const activeTab = ref('drilldown')
const alertCount = ref(0)

// 筛选条件
const filters = ref({
  timeEnabled: true,
  channelEnabled: true,
  categoryEnabled: true,
  skuEnabled: false
})

const selectedTimeLevel = ref(3)
const selectedYear = ref('2026')
const selectedChannels = ref<string[]>([])
const selectedCategories = ref<string[]>([])
const selectedSkus = ref<string[]>([])
const selectedQuarters = ref<number[]>([])
const selectedMonths = ref<number[]>([])
const dateRange = ref<string[]>([])
const alertThreshold = ref(90)

// 拖拽状态
const dragState = ref({
  sourceIdx: -1,
  targetIdx: -1
})

// 加载状态
const snapshotLoading = ref(false)
const drillLoading = ref(false)
const trendLoading = ref(false)
const channelLoading = ref(false)
const matrixLoading = ref(false)
const skuLoading = ref(false)
const alertLoading = ref(false)

// 数据
const snapshotKpis = ref<any[]>([])
const drillKpis = ref<any[]>([])
const drillPath = ref<any[]>([{ label: '2026年度', timeLevel: 1, timeKey: '2026' }])
const drillData = ref<DrilldownRow[]>([])
const viewMode = ref('table')
const chartType = ref('bar')
const drillChartRef = ref<HTMLElement | null>(null)
let drillChartInstance: echarts.ECharts | null = null

const trendRange = ref(30)
const trendRanges = [
  { days: 7, label: '7天' },
  { days: 30, label: '30天' },
  { days: 90, label: '90天' }
]
const trendData = ref<TrendPoint[]>([])
const trendChartRef = ref<HTMLElement | null>(null)
let trendChartInstance: echarts.ECharts | null = null

const channelScope = ref('month')
const channelMapData = ref<any>(null)
const channelCards = ref<ChannelBattleCard[]>([])
const scopeOptions = [
  { value: 'month', label: '本月' },
  { value: 'quarter', label: '本季' },
  { value: 'ytd', label: '年累计' }
]

const matrixScope = ref('month')
const matrixData = ref<any[]>([])
const matrixGroups = ['礼盒', '生鲜', '熟食+其他', '新品']

const skuGroup = ref('')
const skuView = ref('amount')
const skuData = ref<any[]>([])
const selectedSkuCategory = ref('')
const alertData = ref<AlertItem[]>([])

// ==== 静态数据 ====
const timeLevelOptions = [
  { value: 1, label: '年', icon: 'Y' },
  { value: 2, label: '季度', icon: 'Q' },
  { value: 3, label: '月', icon: 'M' },
  { value: 4, label: '周', icon: 'W' },
  { value: 5, label: '天', icon: 'D' }
]

const monthOptions = Array.from({ length: 12 }, (_, i) => ({
  value: i + 1,
  label: `${i + 1}月`
}))

const quarterOptions = [
  { value: 1, label: 'Q1 (4-6月)' },
  { value: 2, label: 'Q2 (7-9月)' },
  { value: 3, label: 'Q3 (10-12月)' },
  { value: 4, label: 'Q4 (1-3月)' }
]

const channels = ref<DimensionItem[]>([
  { code: 'KXL', name: '克西路旗舰店', type: 'offline', annualTarget: 30000000 },
  { code: 'BJL', name: '北京路店', type: 'offline', annualTarget: 23800000 },
  { code: 'QNL', name: '青年路店', type: 'offline', annualTarget: 18200000 },
  { code: 'HBL', name: '河北路店', type: 'offline', annualTarget: 13200000 },
  { code: 'NHL', name: '南湖新店', type: 'offline', annualTarget: 6000000 },
  { code: 'DS', name: '私域+抖音', type: 'online', annualTarget: 35600000 },
  { code: 'TM', name: '天猫京东', type: 'online', annualTarget: 17500000 }
])

const categories = ref<DimensionItem[]>([
  { code: '礼盒', name: '礼盒', pct: 0.705, color: '#409EFF', annualTarget: 100994500 },
  { code: '生鲜', name: '生鲜', pct: 0.200, color: '#67C23A', annualTarget: 28600000 },
  { code: '熟食+其他', name: '熟食+其他', pct: 0.058, color: '#E6A23C', annualTarget: 8250000 },
  { code: '新品', name: '新品', pct: 0.038, color: '#F56C6C', annualTarget: 5500000 }
])

const allSkus = ref<any[]>([
  { code: '50044', name: '金羯羊-全羊', category: '礼盒', unitPrice: 3888, annualAmount: 1944000, annualQty: 500 },
  { code: '50010', name: '追风驹俐-全羊', category: '礼盒', unitPrice: 2988, annualAmount: 2988000, annualQty: 1000 },
  { code: '50001', name: '冰碴驹俐-全羊', category: '礼盒', unitPrice: 1700, annualAmount: 17000000, annualQty: 10000 },
  { code: '50006', name: '小羯羊-全羊', category: '礼盒', unitPrice: 1790, annualAmount: 15215000, annualQty: 8500 },
  { code: '50045', name: '乳羔羊-全羊-南疆', category: '礼盒', unitPrice: 1390, annualAmount: 16680000, annualQty: 12000 },
  { code: '50007', name: '乳羔羊-全羊', category: '礼盒', unitPrice: 1190, annualAmount: 23800000, annualQty: 20000 },
  { code: '50002', name: '冰碴驹俐-精选', category: '礼盒', unitPrice: 1388, annualAmount: 2082000, annualQty: 1500 },
  { code: '50052', name: '小羯羊精选-羊排', category: '礼盒', unitPrice: 1899, annualAmount: 1899000, annualQty: 1000 },
  { code: '50004', name: '小羯羊-精选', category: '礼盒', unitPrice: 899, annualAmount: 1348500, annualQty: 1500 },
  { code: '50022', name: '小羯羊-羊腿纯肉', category: '礼盒', unitPrice: 899, annualAmount: 899000, annualQty: 1000 },
  { code: '50023', name: '乳羔羊-精品羊排', category: '礼盒', unitPrice: 980, annualAmount: 1960000, annualQty: 2000 },
  { code: '50003', name: '冰碴驹俐-精品', category: '礼盒', unitPrice: 799, annualAmount: 1598000, annualQty: 2000 },
  { code: '50005', name: '小羯羊-精品羊腿', category: '礼盒', unitPrice: 699, annualAmount: 2796000, annualQty: 4000 },
  { code: '50008', name: '乳羔羊-精品', category: '礼盒', unitPrice: 599, annualAmount: 1797000, annualQty: 3000 },
  { code: '50054', name: '草膘牛-精选', category: '礼盒', unitPrice: 899, annualAmount: 5394000, annualQty: 6000 },
  { code: '50009', name: '草膘牛-精品', category: '礼盒', unitPrice: 599, annualAmount: 3594000, annualQty: 6000 }
])
const filteredSkus = ref([...allSkus.value])

// ==== 计算属性 ====
const tabs = computed(() => [
  { key: 'drilldown', label: '穿透下钻', icon: 'Grid' },
  { key: 'channel', label: '渠道作战图', icon: 'Shop' },
  { key: 'matrix', label: '品类矩阵', icon: 'Goods' },
  { key: 'sku', label: 'SKU穿透', icon: 'Box' },
  { key: 'alert', label: '预警中心', icon: 'Warning' }
])

const currentLevelLabel = computed(() => {
  const names = ['', '年', '季度', '月', '周', '天']
  const cur = drillPath.value[drillPath.value.length - 1]
  return `当前层级：${names[cur?.timeLevel || 3]}`
})

const channelGlobalKpis = computed(() => {
  if (!channelMapData.value) return []
  const d = channelMapData.value
  return [
    { label: '总目标', value: fmtY(d.totalTarget), color: '#303133' },
    { label: '总完成', value: fmtY(d.totalActual), color: '#409EFF' },
    { label: '综合完成率', value: pct(d.totalRate), color: rateColor(d.totalRate) },
    { label: '总缺口', value: fmtY(d.totalTarget - d.totalActual), color: '#F56C6C' }
  ]
})

// ==== 工具函数 ====
const fmtW = (v: any) => {
  const n = Number(v); if (isNaN(n)) return '—'
  if (Math.abs(n) >= 1e8) return (n / 1e8).toFixed(2) + '亿'
  if (Math.abs(n) >= 1e4) return (n / 1e4).toFixed(1) + '万'
  return n.toLocaleString('zh-CN', { maximumFractionDigits: 0 })
}

const fmtY = (v: any) => {
  const n = Number(v); if (isNaN(n)) return '—'
  if (Math.abs(n) >= 1e8) return (n / 1e8).toFixed(3) + '亿'
  if (Math.abs(n) >= 1e4) return (n / 1e4).toFixed(0) + '万'
  return n.toLocaleString('zh-CN', { maximumFractionDigits: 0 })
}

const pct = (v: any) => {
  const n = Number(v)
  if (isNaN(n)) return '—'
  return (n * 100).toFixed(1) + '%'
}

const rateColor = (rate: number) =>
  rate >= 1.05 ? '#67C23A' : rate >= 0.90 ? '#409EFF' : rate >= 0.70 ? '#E6A23C' : '#F56C6C'

const statusTagType = (rate: number) =>
  rate >= 1.05 ? 'success' : rate >= 0.90 ? 'primary' : rate >= 0.70 ? 'warning' : 'danger'

const getStatusByRate = (rate: number) =>
  rate >= 1.05 ? '超额' : rate >= 0.90 ? '正常' : rate >= 0.70 ? '预警' : '告警'

const getCellClass = (rate: number) =>
  rate >= 1.05 ? 'cell-exceed' : rate >= 0.90 ? 'cell-normal' : rate >= 0.70 ? 'cell-warn' : 'cell-danger'

const drillRowClass = ({ row }: any) => {
  if (row.isFuture) return 'row-future'
  if ((row.completionRate || 0) >= 1.05) return 'row-exceed'
  if ((row.completionRate || 0) < 0.70) return 'row-danger'
  return ''
}

const skuRowClass = ({ row }: any) => {
  if ((row.rate || 0) >= 1.05) return 'row-exceed'
  if ((row.rate || 0) < 0.70) return 'row-danger'
  return ''
}

// ==== 拖拽操作 ====
const onDragStart = (e: DragEvent, idx: number) => {
  dragState.value.sourceIdx = idx
  if (e.dataTransfer) {
    e.dataTransfer.effectAllowed = 'move'
    e.dataTransfer.setData('text/plain', String(idx))
  }
}

const onDragOver = (e: DragEvent) => {
  const target = e.target as HTMLElement
  const item = target.closest('.channel-item')
  if (item) {
    const items = Array.from(item.parentElement?.children || [])
    dragState.value.targetIdx = items.indexOf(item)
  }
}

const onDrop = () => {
  const { sourceIdx, targetIdx } = dragState.value
  if (sourceIdx !== -1 && targetIdx !== -1 && sourceIdx !== targetIdx) {
    const arr = [...channels.value]
    const [item] = arr.splice(sourceIdx, 1)
    arr.splice(targetIdx, 0, item)
    channels.value = arr
  }
  dragState.value = { sourceIdx: -1, targetIdx: -1 }
}

const onDragLeave = () => {
  dragState.value.targetIdx = -1
}

const onDragEnd = () => {
  dragState.value = { sourceIdx: -1, targetIdx: -1 }
}

// ==== 维度操作 ====
const selectAllChannels = () => {
  selectedChannels.value = channels.value.map(c => c.code)
  onFilterChange()
}

const clearAllChannels = () => {
  selectedChannels.value = []
  onFilterChange()
}

const sortByTarget = () => {
  channels.value = [...channels.value].sort((a, b) => (b.annualTarget || 0) - (a.annualTarget || 0))
}

const toggleChannel = (code: string) => {
  const idx = selectedChannels.value.indexOf(code)
  if (idx >= 0) selectedChannels.value.splice(idx, 1)
  else selectedChannels.value.push(code)
  onFilterChange()
}

const toggleCategory = (code: string) => {
  const idx = selectedCategories.value.indexOf(code)
  if (idx >= 0) selectedCategories.value.splice(idx, 1)
  else selectedCategories.value.push(code)
  onFilterChange()
}

const selectTimeLevel = (level: number) => {
  selectedTimeLevel.value = level
  selectedQuarters.value = []
  selectedMonths.value = []
  dateRange.value = []
  onFilterChange()
}

const filterSkuByCategory = () => {
  if (selectedSkuCategory.value) {
    filteredSkus.value = allSkus.value.filter(s => s.category === selectedSkuCategory.value)
  } else {
    filteredSkus.value = [...allSkus.value]
  }
}

const onFilterChange = () => {
  loadDrilldown()
}

const resetAllFilters = () => {
  selectedTimeLevel.value = 3
  selectedYear.value = '2026'
  selectedChannels.value = channels.value.map(c => c.code)
  selectedCategories.value = []
  selectedSkus.value = []
  selectedQuarters.value = []
  selectedMonths.value = []
  dateRange.value = []
  filters.value.timeEnabled = true
  filters.value.channelEnabled = true
  filters.value.categoryEnabled = true
  filters.value.skuEnabled = false
  alertThreshold.value = 90
  drillPath.value = [{ label: '2026年度', timeLevel: 1, timeKey: '2026' }]
  loadDrilldown()
}

const refreshAll = () => {
  loadTabData(activeTab.value)
}

const exportToExcel = () => {
  const headers = ['维度', '目标', '完成', '差距', '完成率']
  const rows = drillData.value.map(d => [
    d.dimensionLabel,
    d.targetAmount,
    d.actualAmount,
    d.gapAmount,
    pct(d.completionRate)
  ])
  const csvContent = [headers.join(','), ...rows.map(r => r.join(','))].join('\n')
  const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `budget-analysis-${new Date().toISOString().slice(0, 10)}.csv`
  a.click()
  URL.revokeObjectURL(url)
}

// ==== Tab切换 ====
const switchTab = (key: string) => {
  activeTab.value = key
  nextTick(() => {
    if (key === 'drilldown' && trendChartInstance) trendChartInstance.resize()
    if (key === 'drilldown' && drillChartInstance) drillChartInstance.resize()
    loadTabData(key)
  })
}

const loadTabData = (key: string) => {
  if (key === 'drilldown') loadDrilldown()
  else if (key === 'channel') loadChannelMap()
  else if (key === 'matrix') loadMatrix()
  else if (key === 'sku') loadSku()
  else if (key === 'alert') loadAlerts()
}

// ==== 穿透下钻 ====
const loadDrilldown = async () => {
  drillLoading.value = true
  try {
    const cur = drillPath.value[drillPath.value.length - 1]
    const timeLevel = cur.timeLevel
    const timeKey = cur.timeKey || undefined

    const params: any = {
      timeLevel,
      drillChildren: true,
      includeTrend: false
    }
    if (timeKey) params.timeKey = timeKey
    if (selectedChannels.value.length > 0 && selectedChannels.value.length < channels.value.length) {
      params.channelCode = selectedChannels.value.length === 1 ? selectedChannels.value[0] : selectedChannels.value.join(',')
    }
    if (selectedCategories.value.length > 0) {
      params.budgetGroup = selectedCategories.value.join(',')
    }
    if (filters.value.skuEnabled && selectedSkus.value.length > 0) {
      params.skuCode = selectedSkus.value.join(',')
    }

    const { data: res } = await axios.get(`${BASE}/multi-dim-query`, { params })
    if (res.code === 200) {
      const d = res.data

      drillKpis.value = [
        { label: '预算目标', value: fmtY(d.target), color: '#303133' },
        { label: '已完成', value: fmtY(d.actual), color: rateColor(d.rate), progress: d.rate },
        { label: '完成率', value: pct(d.rate), color: rateColor(d.rate) },
        {
          label: '未完成',
          value: d.gap > 0 ? '-' + fmtY(d.gap) : '+' + fmtY(Math.abs(d.gap)),
          color: d.gap > 0 ? '#F56C6C' : '#67C23A'
        },
        { label: '时段进度', value: pct(d.timeProgress), sub: `期望 ${pct(d.expectedRate)}`, color: '#909399' },
        {
          label: '节奏指数',
          value: (d.paceIndex >= 0 ? '+' : '') + pct(Math.abs(d.paceIndex)),
          color: d.paceIndex >= 0 ? '#67C23A' : '#F56C6C'
        }
      ]

      drillData.value = (d.children || []).map((c: any) => ({
        dimension: c.dimension || 'time',
        dimensionKey: c.dimensionKey || c.timeKey || c.channelCode || c.budgetGroup || '',
        dimensionLabel: c.label || c.timeKey || c.channelName || c.budgetGroup || '',
        timeLevel: c.timeLevel,
        timeKey: c.timeKey,
        periodStart: c.period_start,
        periodEnd: c.period_end,
        channelCode: c.channelCode,
        budgetGroup: c.budgetGroup,
        targetAmount: c.target || 0,
        actualAmount: c.actual || 0,
        completionRate: c.rate || 0,
        gapAmount: c.gap || 0,
        isFuture: c.isFuture || false,
        hasChildren: c.hasChildren !== false && c.timeLevel < 5
      }))

      if (viewMode.value === 'chart') {
        nextTick(() => renderDrillChart())
      }
    }

    await loadTrend()
  } catch (e) {
    console.error('loadDrilldown error', e)
  } finally {
    drillLoading.value = false
  }
}

const onDrillRowClick = (row: DrilldownRow) => {
  if (row.isFuture || !row.hasChildren) return
  const nextLevel = (row.timeLevel || 1) + 1
  drillPath.value.push({
    label: row.dimensionLabel,
    timeLevel: nextLevel,
    timeKey: row.timeKey || row.dimensionKey
  })
  loadDrilldown()
}

const drillTo = (crumb: any, i: number) => {
  drillPath.value = drillPath.value.slice(0, i + 1)
  loadDrilldown()
}

const drillUp = () => {
  if (drillPath.value.length > 1) {
    drillPath.value.pop()
    loadDrilldown()
  }
}

// ==== 趋势图 ====
const loadTrend = async () => {
  trendLoading.value = true
  try {
    const end = new Date().toISOString().substring(0, 10)
    const startD = new Date()
    startD.setDate(startD.getDate() - trendRange.value + 1)
    const start = startD.toISOString().substring(0, 10)

    const params: any = { startDate: start, endDate: end }
    if (selectedChannels.value.length === 1) {
      params.channelCode = selectedChannels.value[0]
    }
    if (selectedCategories.value.length === 1) {
      params.budgetGroup = selectedCategories.value[0]
    }

    const { data: res } = await axios.get(`${BASE}/daily-trend`, { params })
    if (res.code === 200) {
      const data = res.data || {}
      const dates = data.dates || []
      const targetLine = data.targetLine || []
      const actualLine = data.actualLine || []
      const cumTarget = data.cumulativeTarget || []
      const cumActual = data.cumulativeActual || []

      trendData.value = dates.map((date: string, i: number) => ({
        date,
        label: date.substring(5),
        target: targetLine[i] || 0,
        actual: actualLine[i] || 0,
        cumTarget: cumTarget[i] || 0,
        cumActual: cumActual[i] || 0
      }))

      nextTick(() => renderTrendChart())
    }
  } catch (e) {
    console.error('loadTrend error', e)
  } finally {
    trendLoading.value = false
  }
}

const renderTrendChart = () => {
  if (!trendChartRef.value) return
  if (!trendChartInstance) trendChartInstance = echarts.init(trendChartRef.value)

  const dates = trendData.value.map(d => d.label || d.date?.substring(5) || '')
  const targets = trendData.value.map(d => Number(d.target || 0))
  const actuals = trendData.value.map(d => Number(d.actual || 0))
  const cumT = trendData.value.map(d => Number(d.cumTarget || 0))
  const cumA = trendData.value.map(d => Number(d.cumActual || 0))

  trendChartInstance.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['日目标', '日完成', '累计目标', '累计完成'], top: 0, right: 10, textStyle: { fontSize: 11 } },
    grid: { left: 55, right: 65, top: 35, bottom: 30 },
    xAxis: { type: 'category', data: dates, axisLabel: { fontSize: 11 } },
    yAxis: [
      { type: 'value', axisLabel: { formatter: (v: number) => fmtW(v), fontSize: 10 } },
      { type: 'value', axisLabel: { formatter: (v: number) => fmtW(v), fontSize: 10 } }
    ],
    series: [
      { name: '日目标', type: 'bar', data: targets, barMaxWidth: 14, itemStyle: { color: '#e0e8f5' } },
      { name: '日完成', type: 'bar', data: actuals, barMaxWidth: 14, itemStyle: { color: '#409EFF' }, barGap: '0%' },
      { name: '累计目标', type: 'line', yAxisIndex: 1, data: cumT, lineStyle: { type: 'dashed', color: '#E6A23C' }, symbol: 'none' },
      { name: '累计完成', type: 'line', yAxisIndex: 1, data: cumA, lineStyle: { color: '#67C23A', width: 2 }, areaStyle: { color: 'rgba(103,194,58,0.08)' }, symbol: 'none' }
    ]
  }, true)
}

const renderDrillChart = () => {
  if (!drillChartRef.value) return
  if (!drillChartInstance) drillChartInstance = echarts.init(drillChartRef.value)

  const data = drillData.value.filter(d => !d.isFuture)

  if (chartType.value === 'pie') {
    const total = data.reduce((s, d) => s + d.actualAmount, 0)
    drillChartInstance.setOption({
      tooltip: { trigger: 'item', formatter: (p: any) => `${p.name}<br/>完成率: ${pct(p.value / total)}` },
      legend: { orient: 'vertical', right: 10, top: 'center' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: data.map(d => ({ name: d.dimensionLabel, value: d.actualAmount })),
        label: { formatter: '{b}: {d}%' }
      }]
    }, true)
  } else {
    drillChartInstance.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['目标', '完成'], top: 0 },
      grid: { left: 80, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: data.map(d => d.dimensionLabel), axisLabel: { rotate: 30, fontSize: 11 } },
      yAxis: { type: 'value', axisLabel: { formatter: (v: number) => fmtW(v) } },
      series: [
        { name: '目标', type: chartType.value as any, data: data.map(d => d.targetAmount), itemStyle: { color: '#e0e8f5' } },
        { name: '完成', type: chartType.value as any, data: data.map(d => d.actualAmount), itemStyle: { color: '#409EFF' } }
      ]
    }, true)
  }
}

// ==== 渠道作战地图 ====
const loadChannelMap = async () => {
  channelLoading.value = true
  try {
    const { data: res } = await axios.get(`${BASE}/channel-battle-map`, { params: { timeScope: channelScope.value } })
    if (res.code === 200) {
      channelMapData.value = res.data
      channelCards.value = (res.data.channelCards || []).map((card: any) => ({
        channelCode: card.channelCode,
        channelName: card.channelName,
        target: card.target || 0,
        actual: card.actual || 0,
        gap: card.gap || 0,
        rate: card.rate || 0,
        statusLevel: card.statusLevel || '正常',
        statusColor: card.statusColor || '#409EFF'
      }))
    }
  } catch (e) {
    console.error('loadChannelMap error', e)
  } finally {
    channelLoading.value = false
  }
}

const drillIntoChannel = (code: string) => {
  selectedChannels.value = [code]
  activeTab.value = 'drilldown'
  loadDrilldown()
}

// ==== 品类矩阵 ====
const loadMatrix = async () => {
  matrixLoading.value = true
  try {
    const { data: res } = await axios.get(`${BASE}/matrix`, { params: { timeScope: matrixScope.value } })
    if (res.code === 200) {
      const raw: any[] = Array.isArray(res.data) ? res.data : (res.data?.rows || [])
      matrixData.value = raw.map((r: any) => ({
        ...r,
        channel: r.channel || r.channelName || r.channelCode,
        totalRate: r.totalRate || r.total_rate || 0,
        totalActual: r.totalActual || r.total_actual || 0,
        totalTarget: r.totalTarget || r.total_target || 0
      }))
    }
  } catch (e) {
    console.error('loadMatrix error', e)
  } finally {
    matrixLoading.value = false
  }
}

// ==== SKU ====
const loadSku = async () => {
  skuLoading.value = true
  try {
    const { data: res } = await axios.get(`${BASE}/sku-drilldown`, { params: { budgetGroup: skuGroup.value || undefined } })
    if (res.code === 200) {
      skuData.value = (res.data || []).map((sku: any) => ({
        ...sku,
        skuCode: sku.skuCode || sku.sku_code,
        skuName: sku.skuName || sku.sku_name || sku.productName,
        unitPrice: sku.unitPrice || sku.unit_price,
        annualAmountTarget: sku.annualAmountTarget || sku.annual_amount_target || sku.targetAmount || 0,
        annualQtyTarget: sku.annualQtyTarget || sku.annual_qty_target || sku.targetQty || 0,
        actual: sku.actual || sku.actualAmount || 0,
        actualQty: sku.actualQty || sku.actual_qty || 0,
        gap: sku.gap || 0,
        rate: sku.rate || sku.rateAmount || 0,
        status: sku.status || getStatusByRate(sku.rate || sku.rateAmount || 0)
      }))
    }
  } catch (e) {
    console.error('loadSku error', e)
  } finally {
    skuLoading.value = false
  }
}

// ==== 预警 ====
const loadAlerts = async () => {
  alertLoading.value = true
  try {
    const { data: res } = await axios.get(`${BASE}/alerts`, { params: { threshold: alertThreshold.value / 100 } })
    if (res.code === 200) {
      alertData.value = (res.data || []).map((a: any) => ({
        itemKey: a.itemKey || (a.channelCode || 'ALL') + '_' + (a.budgetGroup || 'ALL'),
        itemName: a.itemName || (a.channelName || a.channelCode || '') + (a.budgetGroup ? '-' + a.budgetGroup : ''),
        target: a.target || 0,
        actual: a.actual || 0,
        gap: a.gap || 0,
        rate: a.rate || 0,
        severity: (a.rate || 0) < 0.7 ? 'danger' : (a.rate || 0) < 0.9 ? 'warning' : 'info',
        message: a.message || ''
      }))
      alertCount.value = alertData.value.filter(a => a.severity === 'danger').length
    }
  } catch (e) {
    console.error('loadAlerts error', e)
  } finally {
    alertLoading.value = false
  }
}

// ==== 快照 ====
const loadSnapshot = async () => {
  snapshotLoading.value = true
  try {
    const { data: res } = await axios.get(`${BASE}/today-snapshot`)
    if (res.code === 200) {
      const d = res.data
      snapshotKpis.value = [
        { label: '今日目标', value: fmtW(d.todayTarget), color: '#fff' },
        { label: '今日完成', value: fmtW(d.todayActual), color: rateColor(d.todayRate), sub: pct(d.todayRate) },
        { label: '本月累计', value: fmtW(d.mtdActual), color: rateColor(d.mtdRate), sub: pct(d.mtdRate) },
        { label: '年度累计', value: fmtW(d.ytdActual), color: rateColor(d.ytdRate), sub: pct(d.ytdRate) },
        { label: '年度总目标', value: fmtW(d.annualTarget || 143344500), color: '#ffd700', sub: pct(d.timeProgress) }
      ]
    }
  } catch (e) {
    console.error('loadSnapshot error', e)
  } finally {
    snapshotLoading.value = false
  }
}

// ==== 生命周期 ====
onMounted(async () => {
  selectedChannels.value = channels.value.map(c => c.code)

  await Promise.allSettled([
    loadSnapshot(),
    loadDrilldown(),
    loadAlerts()
  ])

  window.addEventListener('resize', () => {
    trendChartInstance?.resize()
    drillChartInstance?.resize()
  })
})

watch(chartType, () => {
  if (viewMode.value === 'chart') {
    nextTick(() => renderDrillChart())
  }
})

watch(viewMode, (val) => {
  if (val === 'chart') {
    nextTick(() => renderDrillChart())
  }
})
</script>

<style scoped>
.bi-multi-dimension {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
  overflow: hidden;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* 顶部快照栏 */
.snapshot-bar {
  background: linear-gradient(135deg, #1a2035 0%, #2c3e6b 100%);
  color: #fff;
  padding: 10px 20px;
  display: flex;
  align-items: center;
  gap: 20px;
  flex-shrink: 0;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}

.snapshot-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 700;
  white-space: nowrap;
}

.title-icon { font-size: 20px; color: #ffd700; }

.year-tag {
  background: rgba(255, 215, 0, .15);
  border-color: rgba(255, 215, 0, .4);
  color: #ffd700;
}

.snapshot-kpis {
  display: flex;
  flex: 1;
  min-width: 0;
}

.kpi-card {
  padding: 3px 18px;
  border-right: 1px solid rgba(255, 255, 255, .15);
  text-align: center;
}

.kpi-card:last-child { border-right: none; }

.kpi-label { font-size: 10px; color: rgba(255, 255, 255, .6); }

.kpi-value { font-size: 18px; font-weight: 700; }

.kpi-sub { font-size: 10px; color: rgba(255, 255, 255, .5); margin-top: 1px; }

.snapshot-actions { display: flex; gap: 8px; }

/* 主体布局 */
.bi-main {
  flex: 1;
  display: flex;
  overflow: hidden;
}

/* 左侧维度面板 */
.dim-panel {
  width: 260px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  transition: width .2s;
  flex-shrink: 0;
}

.dim-panel.collapsed { width: 42px; overflow: hidden; }

.panel-header {
  display: flex;
  align-items: center;
  padding: 12px;
  border-bottom: 1px solid #ebeef5;
  position: sticky;
  top: 0;
  background: #fff;
  z-index: 2;
}

.panel-title {
  flex: 1;
  font-weight: 700;
  font-size: 13px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 6px;
}

.dim-section {
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.dim-section-title {
  font-size: 12px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 时间维度 */
.time-level-chips {
  display: flex;
  gap: 6px;
  margin-bottom: 10px;
}

.time-chip {
  flex: 1;
  padding: 6px 4px;
  border-radius: 6px;
  border: 1px solid #dcdfe6;
  cursor: pointer;
  text-align: center;
  transition: all .15s;
  font-size: 11px;
}

.time-chip:hover { border-color: #409EFF; }

.time-chip.active {
  background: #409EFF;
  border-color: #409EFF;
  color: #fff;
}

.tl-icon { display: block; font-size: 14px; font-weight: 700; }

.tl-label { display: block; margin-top: 2px; }

.time-range-select { margin-top: 8px; }

/* 渠道维度 */
.dim-actions {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.drag-container { min-height: 50px; }

.channel-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 10px;
  border-radius: 6px;
  border: 1px solid transparent;
  cursor: grab;
  transition: all .15s;
  font-size: 12px;
  color: #606266;
  margin-bottom: 4px;
  user-select: none;
}

.channel-item:hover { background: #f5f7fa; }

.channel-item.selected {
  background: #ecf5ff;
  border-color: #b3d8ff;
  color: #409EFF;
}

.channel-item.dragging { opacity: 0.5; }

.channel-item.drag-over {
  background: #e6f0ff;
  border-color: #409EFF;
  border-style: dashed;
}

.channel-item.type-offline::before {
  content: '';
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #409EFF;
  flex-shrink: 0;
}

.channel-item.type-online::before {
  content: '';
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #67C23A;
  flex-shrink: 0;
}

.drag-icon { color: #c0c4cc; cursor: grab; }

.ch-name { flex: 1; }

.ch-target { font-size: 11px; color: #aaa; }

.check-icon { color: #409EFF; }

/* 品类维度 */
.category-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.category-card {
  padding: 10px 8px;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  cursor: pointer;
  transition: all .15s;
  text-align: center;
}

.category-card:hover { transform: translateY(-1px); box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1); }

.category-card.selected { box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15); }

.cat-name { font-size: 12px; font-weight: 600; margin-bottom: 4px; }

.cat-pct { font-size: 14px; font-weight: 700; }

.cat-target { font-size: 10px; color: #aaa; margin-top: 4px; }

/* SKU */
.sku-filter { margin-top: 8px; }

/* 预警阈值 */
.threshold-control { padding: 0 4px; }

.threshold-legend {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  margin-top: 6px;
}

.t-red { color: #F56C6C; }
.t-orange { color: #E6A23C; }
.t-green { color: #67C23A; }

/* 右侧内容区 */
.content-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
}

/* Tab栏 */
.tab-bar {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  padding: 0 16px;
  flex-shrink: 0;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 12px 16px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  transition: all .15s;
  white-space: nowrap;
}

.tab-item:hover { color: #409EFF; }

.tab-item.active {
  color: #409EFF;
  border-bottom-color: #409EFF;
  font-weight: 600;
}

.tab-content {
  flex: 1;
  overflow-y: auto;
  padding: 14px;
  background: #f5f7fa;
}

/* KPI行 */
.kpi-row {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
  margin-bottom: 14px;
}

.big-kpi {
  background: #fff;
  border-radius: 8px;
  padding: 12px 14px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, .05);
  border-top: 3px solid #409EFF;
}

.bk-label { font-size: 11px; color: #909399; margin-bottom: 4px; }

.bk-value { font-size: 20px; font-weight: 700; line-height: 1.2; }

.bk-sub { font-size: 10px; color: #aaa; margin-top: 3px; }

.bk-progress { margin-top: 8px; }

/* 工具栏 */
.toolbar-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.breadcrumbs {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: wrap;
}

.crumb { display: flex; align-items: center; gap: 4px; }

.crumb-sep { color: #c0c4cc; }

.crumb-link {
  font-size: 12px;
  color: #409EFF;
  cursor: pointer;
  padding: 2px 6px;
  border-radius: 4px;
}

.crumb-link:hover { background: #ecf5ff; }

.crumb-link.active { color: #303133; font-weight: 600; cursor: default; }

.crumb-link.active:hover { background: transparent; }

.scope-label { font-size: 13px; color: #606266; }

.scope-btns { display: flex; gap: 6px; }

.scope-btn {
  padding: 4px 14px;
  border: 1px solid #dcdfe6;
  border-radius: 14px;
  font-size: 12px;
  cursor: pointer;
  color: #606266;
  transition: all .15s;
}

.scope-btn:hover { border-color: #409EFF; color: #409EFF; }

.scope-btn.active { background: #409EFF; border-color: #409EFF; color: #fff; }

.toolbar-actions { display: flex; align-items: center; gap: 10px; margin-left: auto; }

/* 数据展示 */
.data-display {
  background: #fff;
  border-radius: 8px;
  padding: 14px;
  margin-bottom: 14px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, .05);
}

.table-view { overflow: hidden; }

.chart-view { padding: 10px 0; }

.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.chart-title { font-size: 14px; font-weight: 600; color: #303133; }

/* 表格 */
.drill-cell {
  display: flex;
  align-items: center;
  gap: 6px;
}

.drill-cell.future { color: #c0c4cc; }

.expand-icon { font-size: 12px; color: #409EFF; }

.dim-label { font-weight: 500; }

.num-cell { font-size: 13px; font-weight: 600; }

.num-cell.target { color: #606266; }

.num-cell.actual { font-weight: 700; }

.gap-bad { color: #F56C6C; font-weight: 600; }

.gap-good { color: #67C23A; font-weight: 600; }

.rate-cell { display: flex; align-items: center; gap: 8px; }

.rate-bar {
  flex: 1;
  height: 8px;
  background: #f0f2f5;
  border-radius: 4px;
  overflow: hidden;
}

.rate-fill { height: 100%; border-radius: 4px; transition: width .3s; }

.rate-pct { font-size: 13px; font-weight: 700; white-space: nowrap; width: 48px; text-align: right; }

/* 趋势图 */
.trend-section {
  background: #fff;
  border-radius: 8px;
  padding: 14px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, .05);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.trend-range-btns { display: flex; gap: 6px; }

.range-btn {
  padding: 3px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 12px;
  font-size: 11px;
  cursor: pointer;
  color: #606266;
  transition: all .15s;
}

.range-btn:hover { border-color: #409EFF; color: #409EFF; }

.range-btn.active { background: #409EFF; border-color: #409EFF; color: #fff; }

/* 渠道作战图 */
.global-bar {
  display: flex;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 14px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, .05);
}

.gb-item {
  flex: 1;
  padding: 12px 16px;
  border-right: 1px solid #f0f2f5;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.gb-item:last-child { border-right: none; }

.gb-label { font-size: 11px; color: #909399; }

.gb-value { font-size: 18px; font-weight: 700; margin-top: 4px; }

.channel-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 14px;
}

.ch-card {
  background: #fff;
  border-radius: 10px;
  padding: 14px;
  box-shadow: 0 1px 5px rgba(0, 0, 0, .07);
  cursor: pointer;
  transition: all .2s;
  border-top: 3px solid #dcdfe6;
}

.ch-card:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0, 0, 0, .12); }

.ch-card.status-超额 { border-top-color: #67C23A; }
.ch-card.status-正常 { border-top-color: #409EFF; }
.ch-card.status-预警 { border-top-color: #E6A23C; }
.ch-card.status-严重 { border-top-color: #F56C6C; }

.ch-header { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }

.ch-badge {
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 10px;
  color: #fff;
}

.ch-name { font-size: 14px; font-weight: 700; }

.ch-metrics { display: flex; margin-bottom: 12px; }

.ch-m { flex: 1; }

.cm-label { font-size: 10px; color: #aaa; }

.cm-value { font-size: 16px; font-weight: 700; }

.cm-value.actual { color: #409EFF; }

.ch-progress { }

.progress-bar { height: 6px; background: #f0f2f5; border-radius: 3px; overflow: hidden; margin-bottom: 4px; }

.progress-fill { height: 100%; border-radius: 3px; transition: width .3s; }

.progress-label { font-size: 13px; font-weight: 700; text-align: right; }

/* 品类矩阵 */
.heat-matrix {
  width: 100%;
  border-collapse: collapse;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.heat-matrix th {
  padding: 10px 14px;
  font-size: 12px;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
  text-align: center;
  font-weight: 600;
}

.corner-cell { text-align: left; min-width: 100px; }

.row-header { font-size: 12px; font-weight: 600; padding: 10px 14px; background: #fafafa; text-align: left; }

.matrix-cell { padding: 10px 14px; text-align: center; border: 1px solid #f0f0f0; }

.total-col { font-weight: 600; background: #f5f7fa; }

.cell-rate { font-size: 15px; font-weight: 700; }

.cell-amount { font-size: 11px; color: #888; margin-top: 3px; }

.cell-exceed { background: #f0f9eb; }
.cell-normal { background: #ecf5ff; }
.cell-warn { background: #fdf6ec; }
.cell-danger { background: #fef0f0; }

.matrix-legend {
  display: flex;
  gap: 20px;
  padding: 12px 0 4px;
  font-size: 12px;
}

.leg-item { }
.leg-item.exceed { color: #67C23A; }
.leg-item.normal { color: #409EFF; }
.leg-item.warn { color: #E6A23C; }
.leg-item.danger { color: #F56C6C; }

/* SKU */
.no-alert {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 60px;
  color: #67C23A;
  font-size: 16px;
}

/* 预警 */
.alert-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 14px;
}

.alert-card {
  background: #fff;
  border-radius: 8px;
  padding: 14px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, .05);
}

.alert-danger { border-left: 4px solid #F56C6C; }
.alert-warning { border-left: 4px solid #E6A23C; }
.alert-info { border-left: 4px solid #409EFF; }

.ac-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.ac-title { flex: 1; font-weight: 600; font-size: 13px; }

.ac-metrics { display: flex; gap: 16px; font-size: 12px; color: #606266; }

/* 表格行样式 */
:deep(.row-future td) { background: #fafafa !important; color: #c0c4cc !important; }
:deep(.row-exceed td) { background: #f0f9eb !important; }
:deep(.row-danger td) { background: #fff5f5 !important; }
</style>
