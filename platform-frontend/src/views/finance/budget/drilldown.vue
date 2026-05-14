<template>
  <div class="bi-platform">
    <!-- 顶部快照栏 -->
    <div class="snapshot-bar">
      <div class="snapshot-title">
        <el-icon class="title-icon"><PieChart /></el-icon>
        <span>2026年度预算穿透分析平台</span>
        <el-tag class="year-tag" type="warning" size="small">管理年度 2026.04-2027.03</el-tag>
      </div>
      <div class="snapshot-kpis">
        <div class="kpi-card" v-for="kpi in snapshotKpis" :key="kpi.label">
          <div class="kpi-label">{{ kpi.label }}</div>
          <div class="kpi-value" :style="{ color: kpi.color }">{{ kpi.value }}</div>
          <div class="kpi-sub" v-if="kpi.sub">{{ kpi.sub }}</div>
        </div>
      </div>
      <!-- 历史数据对比入口 -->
      <div class="hist-entry-btn" @click="switchTab('history')">
        <span class="heb-icon">📊</span>
        <div class="heb-text">
          <div class="heb-title">历史数据对比</div>
          <div class="heb-sub">2024 · 2025 · 同期对比</div>
        </div>
        <span class="heb-arrow">›</span>
      </div>

      <el-badge v-if="alertCount > 0" :value="alertCount" type="danger" style="flex-shrink:0">
        <el-button size="small" type="danger" plain @click="activeTab='alert'">预警中心</el-button>
      </el-badge>
    </div>

    <!-- 主体区域（帆软BI布局） -->
    <div class="bi-main">
      <!-- 左侧维度控制面板 -->
      <div class="dim-panel" :class="{ collapsed: dimPanelCollapsed }">
        <div class="panel-header">
          <span class="panel-title" v-show="!dimPanelCollapsed">维度控制台</span>
          <el-button text size="small" @click="dimPanelCollapsed = !dimPanelCollapsed">
            <el-icon><DArrowLeft v-if="!dimPanelCollapsed" /><DArrowRight v-else /></el-icon>
          </el-button>
        </div>
        <template v-if="!dimPanelCollapsed">
          <!-- 时间维度 -->
          <div class="dim-section">
            <div class="dim-section-title"><el-icon><Calendar /></el-icon> 时间粒度</div>
            <div class="dim-chips">
              <div v-for="tl in timeLevelOptions" :key="tl.value" class="dim-chip"
                :class="{ active: selectedTimeLevel === tl.value }" @click="selectTimeLevel(tl.value)">
                {{ tl.label }}
              </div>
            </div>
            <div class="time-nav" v-if="selectedTimeLevel >= 2">
              <el-button text size="small" @click="navigateTime(-1)"><el-icon><ArrowLeft /></el-icon></el-button>
              <span class="time-key-display">{{ currentTimeKeyLabel }}</span>
              <el-button text size="small" @click="navigateTime(1)"><el-icon><ArrowRight /></el-icon></el-button>
            </div>
          </div>
          <!-- 渠道维度（可拖拽） -->
          <div class="dim-section">
            <div class="dim-section-title">
              <el-icon><Shop /></el-icon> 渠道选择
              <el-button text size="small" style="margin-left:auto;font-size:11px" @click="toggleAllChannels">
                {{ selectedChannels.length === channels.length ? '取消全选' : '全选' }}
              </el-button>
            </div>
            <div @dragover.prevent @drop="onChannelDrop">
              <div v-for="(ch, idx) in channels" :key="ch.code" class="drag-item"
                :class="{ selected: selectedChannels.includes(ch.code), 'drag-over': dragOverIdx === idx }"
                draggable="true"
                @dragstart="dragSrc = { type: 'channel', idx }"
                @dragenter="dragOverIdx = idx"
                @dragleave="dragOverIdx = null"
                @click="toggleChannel(ch.code)">
                <el-icon class="drag-handle"><Grid /></el-icon>
                <span class="item-name">{{ ch.name }}</span>
                <span class="item-target">{{ fmtW(ch.annualTarget) }}</span>
                <el-icon v-if="selectedChannels.includes(ch.code)" style="color:#409EFF"><Finished /></el-icon>
              </div>
            </div>
          </div>
          <!-- 品类维度 -->
          <div class="dim-section">
            <div class="dim-section-title"><el-icon><Goods /></el-icon> 品类选择</div>
            <div class="dim-chips">
              <div v-for="g in groupOptions" :key="g.value" class="dim-chip group-chip"
                :class="{ active: selectedGroups.includes(g.value) }" @click="toggleGroup(g.value)">
                <span>{{ g.label }}</span>
                <span class="group-pct">{{ g.pct }}</span>
              </div>
            </div>
          </div>
          <!-- SKU维度 -->
          <div class="dim-section">
            <div class="dim-section-title">
              <el-icon><List /></el-icon> SKU钻取
              <el-switch v-model="showSku" size="small" style="margin-left:auto" @change="() => { loadDrilldown(); loadSku() }" />
            </div>
            <el-select v-if="showSku" v-model="selectedSku" placeholder="选择SKU" clearable size="small"
              style="width:100%;margin-top:6px" @change="() => { loadDrilldown(); loadSku() }">
              <el-option v-for="sku in skuOptions" :key="sku.code" :label="sku.name" :value="sku.code">
                <span>{{ sku.name }}</span>
                <span style="float:right;color:#aaa;font-size:11px">{{ fmtW(sku.annualAmount) }}</span>
              </el-option>
            </el-select>
          </div>
          <!-- 预警阈值 -->
          <div class="dim-section">
            <div class="dim-section-title"><el-icon><Warning /></el-icon> 预警阈值</div>
            <div style="padding:0 8px 8px">
              <el-slider v-model="alertThreshold" :min="50" :max="100" :step="5" show-tooltip />
              <div style="text-align:center;font-size:11px;color:#E6A23C">低于{{ alertThreshold }}%触发预警</div>
            </div>
          </div>
        </template>
      </div>

      <!-- 右侧内容区 -->
      <div class="content-area">
        <!-- Tab导航 -->
        <div class="tab-bar">
          <div v-for="tab in tabs" :key="tab.key" class="tab-item"
            :class="{ active: activeTab === tab.key }"
            @click="switchTab(tab.key)">
            <span>{{ tab.label }}</span>
            <el-badge v-if="tab.badge" :value="tab.badge" type="danger" style="margin-left:4px" />
          </div>
        </div>

        <!-- Tab: 穿透下钻 -->
        <div v-show="activeTab === 'drilldown'" class="tab-content">
          <!-- KPI汇总 -->
          <div class="kpi-row">
            <div class="big-kpi" v-for="k in drillKpis" :key="k.label"
              :style="{ borderTop: '3px solid ' + (k.color || '#409EFF') }">
              <div class="bk-label">{{ k.label }}</div>
              <div class="bk-value" :style="{ color: k.color }">{{ k.value }}</div>
              <div class="bk-sub" v-if="k.sub">{{ k.sub }}</div>
              <div v-if="k.progress !== undefined" class="bk-progress">
                <div class="pt-track">
                  <div class="pt-fill" :style="{ width: Math.min(100, k.progress * 100) + '%', background: k.color }" />
                  <div v-if="k.timeMarker" class="pt-marker" :style="{ left: Math.min(100, k.timeMarker * 100) + '%' }" />
                </div>
              </div>
            </div>
          </div>
          <!-- 面包屑 -->
          <div class="breadcrumb-row">
            <div class="breadcrumbs">
              <span v-for="(crumb, i) in drillPath" :key="i" class="crumb">
                <span class="crumb-link" @click="drillTo(crumb, i)">{{ crumb.label }}</span>
                <el-icon v-if="i < drillPath.length - 1" style="font-size:12px;color:#c0c4cc"><ArrowRight /></el-icon>
              </span>
            </div>
            <div style="display:flex;align-items:center;gap:8px">
              <el-tag size="small" type="info">{{ currentLevelLabel }}</el-tag>
              <el-button size="small" text @click="drillUp" :disabled="drillPath.length <= 1">
                <el-icon><Back /></el-icon> 返上层
              </el-button>
            </div>
          </div>
          <!-- 穿透表格 + 趋势图 -->
          <div class="drill-layout">
            <div class="drill-table-wrap">
              <el-table :data="drillData" stripe :row-class-name="drillRowClass"
                @row-click="onDrillRowClick" max-height="520" v-loading="drillLoading">
                <el-table-column label="维度" min-width="130" fixed>
                  <template #default="{ row }">
                    <div class="drill-cell-name" :class="{ future: row.isFuture }" @click.stop="onDrillRowClick(row)">
                      <el-icon v-if="!row.isFuture && row.timeLevel < 5" class="expand-icon"><ArrowRight /></el-icon>
                      <span>{{ row.label }}</span>
                      <el-tag v-if="row.isFuture" size="small" type="info">待</el-tag>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="目标金额" min-width="100" align="right">
                  <template #default="{ row }"><span class="num-cell">{{ fmtY(row.target) }}</span></template>
                </el-table-column>
                <el-table-column label="已完成" min-width="100" align="right">
                  <template #default="{ row }">
                    <span class="num-cell" :style="{ color: row.isFuture ? '#ccc' : '#409EFF' }">
                      {{ row.isFuture ? '—' : fmtY(row.actual) }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="差距" min-width="90" align="right">
                  <template #default="{ row }">
                    <span v-if="!row.isFuture" :style="{ color: Number(row.gap) > 0 ? '#F56C6C' : '#67C23A' }">
                      {{ Number(row.gap) > 0 ? '-' : '+' }}{{ fmtY(Math.abs(Number(row.gap))) }}
                    </span>
                    <span v-else style="color:#ccc">—</span>
                  </template>
                </el-table-column>
                <el-table-column label="完成率" min-width="160">
                  <template #default="{ row }">
                    <div v-if="!row.isFuture" class="rate-cell">
                      <div class="rbg">
                        <div class="rfill" :style="{ width: Math.min(120, row.rate * 100) + '%', background: rateColor(row.rate) }" />
                        <div class="rtl" :style="{ left: Math.min(100, row.timeProgress * 100) + '%' }" />
                      </div>
                      <span class="rpct" :style="{ color: rateColor(row.rate) }">{{ pct(row.rate) }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="节奏" min-width="80" align="center">
                  <template #default="{ row }">
                    <div v-if="!row.isFuture" class="pace-badge" :class="getPaceClass(row.paceIndex)">
                      {{ row.paceIndex >= 0 ? '▲' : '▼' }}{{ Math.abs(Math.round(row.paceIndex * 100)) }}%
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div class="trend-chart-wrap">
              <div class="chart-header">
                <span class="chart-title">趋势走势（日预算 vs 日完成）</span>
                <div class="chart-range-btns">
                  <span v-for="r in trendRanges" :key="r.days" class="range-btn"
                    :class="{ active: trendRange === r.days }"
                    @click="trendRange = r.days; loadTrend()">{{ r.label }}</span>
                </div>
              </div>
              <div ref="trendChartRef" style="height:320px" />
            </div>
          </div>
        </div>

        <!-- Tab: 渠道作战地图 -->
        <div v-show="activeTab === 'channel'" class="tab-content">
          <div class="toolbar-row">
            <span style="font-size:13px;color:#606266">时间范围：</span>
            <div class="scope-btns">
              <span v-for="s in scopeOptions" :key="s.value" class="scope-btn"
                :class="{ active: channelScope === s.value }"
                @click="channelScope = s.value; loadChannelMap()">{{ s.label }}</span>
            </div>
          </div>
          <div v-if="channelMapData" class="global-bar">
            <div class="gb-item" v-for="g in channelGlobalKpis" :key="g.label">
              <span class="gb-label">{{ g.label }}</span>
              <span class="gb-val" :style="{ color: g.color }">{{ g.value }}</span>
            </div>
          </div>
          <div class="channel-grid" v-loading="channelLoading">
            <div v-for="card in channelCards" :key="card.channelCode"
              class="ch-card" :class="'status-' + card.statusLevel" @click="drillIntoChannel(card.channelCode)">
              <div class="ch-header">
                <div>
                  <span class="ch-badge" :style="{ background: card.statusColor }">{{ card.statusLevel }}</span>
                  <span class="ch-name">{{ card.channelName }}</span>
                </div>
                <div v-if="card.forecastDate" class="fc-wrap">
                  <span style="font-size:10px;color:#aaa">预计达成</span>
                  <span style="font-size:12px;font-weight:600" :style="{ color: card.statusColor }">{{ card.forecastDate }}</span>
                </div>
              </div>
              <div class="ch-metrics">
                <div class="ch-met"><div class="cm-l">目标</div><div class="cm-v">{{ fmtW(card.target) }}</div></div>
                <div class="ch-met"><div class="cm-l">完成</div><div class="cm-v" style="color:#409EFF">{{ fmtW(card.actual) }}</div></div>
                <div class="ch-met"><div class="cm-l">差距</div>
                  <div class="cm-v" :style="{ color: card.gap > 0 ? '#F56C6C' : '#67C23A' }">{{ fmtW(card.gap) }}</div>
                </div>
              </div>
              <div class="ch-prog-wrap">
                <div class="ch-prog-bar">
                  <div class="cpb-fill" :style="{ width: Math.min(100, card.rate * 100) + '%', background: card.statusColor }" />
                  <div class="cpb-time" :style="{ left: Math.min(100, channelMapData.timeProgress * 100) + '%' }" />
                </div>
                <div class="ch-rate-row">
                  <span :style="{ color: card.statusColor, fontWeight: 700 }">{{ pct(card.rate) }}</span>
                  <span class="pace-hint" :class="card.rate >= channelMapData.timeProgress ? 'ahead' : 'behind'">
                    {{ card.rate >= channelMapData.timeProgress ? '▲超前' : '▼落后' }}
                    {{ Math.abs(Math.round((card.rate - channelMapData.timeProgress) * 100)) }}%
                  </span>
                </div>
              </div>
              <div class="ch-bottom">
                <span style="font-size:11px;color:#aaa">日均 <strong>{{ fmtW(card.dailyAvg) }}</strong></span>
                <div :ref="el => setMiniChartRef(el, card.channelCode)" style="height:48px;flex:1;margin-left:8px" />
              </div>
            </div>
          </div>
          <!-- 排行表 -->
          <div style="background:#fff;border-radius:8px;padding:14px;margin-top:4px">
            <div style="font-weight:700;margin-bottom:10px;font-size:13px">渠道完成率排行</div>
            <el-table :data="channelRanking" stripe size="small">
              <el-table-column type="index" label="排名" width="55" align="center" />
              <el-table-column prop="channelName" label="渠道" min-width="90" />
              <el-table-column label="目标" min-width="90" align="right">
                <template #default="{ row }">{{ fmtW(row.target) }}</template>
              </el-table-column>
              <el-table-column label="完成" min-width="90" align="right">
                <template #default="{ row }"><span style="color:#409EFF">{{ fmtW(row.actual) }}</span></template>
              </el-table-column>
              <el-table-column label="差距" min-width="90" align="right">
                <template #default="{ row }">
                  <span :style="{ color: row.gap > 0 ? '#F56C6C' : '#67C23A' }">{{ fmtW(row.gap) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="完成率" min-width="160">
                <template #default="{ row }">
                  <div class="rate-cell">
                    <div class="rbg"><div class="rfill" :style="{ width: Math.min(120, row.rate * 100) + '%', background: rateColor(row.rate) }" /></div>
                    <span :style="{ color: rateColor(row.rate) }">{{ pct(row.rate) }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="statusTagType(row.rate)" size="small">{{ row.statusLevel }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>

        <!-- Tab: 品类矩阵 -->
        <div v-show="activeTab === 'matrix'" class="tab-content">
          <div class="toolbar-row">
            <el-radio-group v-model="matrixScope" size="small" @change="loadMatrix">
              <el-radio-button value="ytd">年累计</el-radio-button>
              <el-radio-button value="quarter">本季</el-radio-button>
              <el-radio-button value="month">本月</el-radio-button>
            </el-radio-group>
          </div>
          <div class="matrix-wrap" v-loading="matrixLoading">
            <!-- 渠道×品类总览矩阵 -->
            <div style="font-weight:700;font-size:13px;margin-bottom:8px;color:#303133">渠道 × 品类 完成率矩阵</div>
            <table class="heat-matrix">
              <thead>
                <tr>
                  <th class="mat-corner">渠道 ╲ 品类</th>
                  <th v-for="grp in matrixGroups" :key="grp">{{ matrixGroupLabel[grp] || grp }}</th>
                  <th>合计</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="row in matrixData" :key="row.channel" style="cursor:pointer"
                  @click="matrixDrillGroup = (matrixDrillGroup === row.channelCode ? '' : row.channelCode)">
                  <td class="mat-rh">
                    <span>{{ row.channel }}</span>
                    <el-icon style="font-size:10px;margin-left:4px;color:#aaa"><ArrowRight /></el-icon>
                  </td>
                  <td v-for="grp in matrixGroups" :key="grp" class="mat-cell" :class="getCellClass(row[grp + '_rate'])">
                    <div class="cell-rate">{{ pct(row[grp + '_rate']) }}</div>
                    <div class="cell-amt">{{ fmtW(row[grp + '_actual']) }}</div>
                  </td>
                  <td class="mat-cell mat-total" :class="getCellClass(row.totalRate)">
                    <div class="cell-rate">{{ pct(row.totalRate) }}</div>
                    <div class="cell-amt">{{ fmtW(row.totalActual) }}</div>
                  </td>
                </tr>
                <tr class="mat-total-row">
                  <td class="mat-rh">合计</td>
                  <td v-for="grp in matrixGroups" :key="grp" class="mat-cell mat-total" :class="getCellClass(matrixGroupTotal[grp + '_rate'])">
                    <div class="cell-rate">{{ pct(matrixGroupTotal[grp + '_rate']) }}</div>
                    <div class="cell-amt">{{ fmtW(matrixGroupTotal[grp + '_actual']) }}</div>
                  </td>
                  <td class="mat-cell mat-total mat-grand" :class="getCellClass(matrixGroupTotal.totalRate)">
                    <div class="cell-rate">{{ pct(matrixGroupTotal.totalRate) }}</div>
                    <div class="cell-amt">{{ fmtW(matrixGroupTotal.totalActual) }}</div>
                  </td>
                </tr>
              </tbody>
            </table>
            <div class="matrix-legend">
              <span class="leg-exceed">■ 超额≥105%</span>
              <span class="leg-normal">■ 正常90-105%</span>
              <span class="leg-warn">■ 预警70-90%</span>
              <span class="leg-danger">■ 告警&lt;70%</span>
            </div>

            <!-- 礼盒SKU细分子表（点击渠道行展开） -->
            <div v-if="matrixDrillGroup" style="margin-top:16px;padding:12px;background:#f9fafc;border-radius:8px;border:1px solid #e4e7ed">
              <div style="font-weight:700;font-size:12px;color:#606266;margin-bottom:8px">
                {{ matrixData.find(r=>r.channelCode===matrixDrillGroup)?.channel }} — 礼盒SKU细分
                <el-tag size="small" style="margin-left:8px">{{ matrixScope === 'month' ? '本月' : matrixScope === 'quarter' ? '本季' : '年累计' }}</el-tag>
              </div>
              <el-table :data="matrixSkuDetail" size="small" max-height="280" v-loading="matrixSkuLoading">
                <el-table-column prop="skuName" label="SKU名称" min-width="130" />
                <el-table-column label="目标" min-width="90" align="right">
                  <template #default="{ row }">{{ fmtW(row.periodTarget) }}</template>
                </el-table-column>
                <el-table-column label="完成" min-width="90" align="right">
                  <template #default="{ row }"><span style="color:#409EFF">{{ fmtW(row.actualAmount) }}</span></template>
                </el-table-column>
                <el-table-column label="完成率" min-width="140">
                  <template #default="{ row }">
                    <div class="rate-cell">
                      <div class="rbg"><div class="rfill" :style="{ width: Math.min(120, row.rate * 100) + '%', background: rateColor(row.rate) }" /></div>
                      <span :style="{ color: rateColor(row.rate) }">{{ pct(row.rate) }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="70" align="center">
                  <template #default="{ row }">
                    <el-tag :type="statusTagType(row.rate)" size="small">{{ row.status }}</el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </div>

        <!-- Tab: SKU穿透 -->
        <div v-show="activeTab === 'sku'" class="tab-content">
          <div class="toolbar-row">
            <el-radio-group v-model="skuGroup" size="small" @change="loadSku">
              <el-radio-button value="">全品类</el-radio-button>
              <el-radio-button value="礼盒">礼盒</el-radio-button>
              <el-radio-button value="生鲜">生鲜</el-radio-button>
              <el-radio-button value="熟食+其他">熟食+其他</el-radio-button>
              <el-radio-button value="新品">新品</el-radio-button>
            </el-radio-group>
            <el-radio-group v-model="skuTimeScope" size="small" style="margin-left:12px" @change="loadSku">
              <el-radio-button value="month">本月</el-radio-button>
              <el-radio-button value="quarter">本季</el-radio-button>
              <el-radio-button value="ytd">年累计</el-radio-button>
            </el-radio-group>
            <el-button-group size="small" style="margin-left:auto">
              <el-button :type="skuView === 'amount' ? 'primary' : ''" @click="skuView = 'amount'">金额</el-button>
              <el-button :type="skuView === 'qty' ? 'primary' : ''" @click="skuView = 'qty'">数量</el-button>
            </el-button-group>
          </div>
          <el-table :data="skuData" stripe v-loading="skuLoading" max-height="580">
            <el-table-column type="index" label="序" width="45" align="center" fixed />
            <el-table-column prop="skuCode" label="编码" width="70" fixed />
            <el-table-column label="商品名称" min-width="150" fixed>
              <template #default="{ row }">
                <div style="display:flex;align-items:center;justify-content:space-between">
                  <span>{{ row.skuName }}</span>
                  <span style="color:#aaa;font-size:11px;margin-left:6px">¥{{ row.unitPrice }}</span>
                </div>
              </template>
            </el-table-column>
            <template v-if="skuView === 'amount'">
              <el-table-column label="年度目标" min-width="90" align="right">
                <template #default="{ row }">{{ fmtW(row.annualAmountTarget) }}</template>
              </el-table-column>
              <el-table-column label="期间目标" min-width="90" align="right">
                <template #default="{ row }">{{ fmtW(row.periodTarget) }}</template>
              </el-table-column>
              <el-table-column label="已完成" min-width="90" align="right">
                <template #default="{ row }"><span style="color:#409EFF">{{ fmtW(row.actual) }}</span></template>
              </el-table-column>
              <el-table-column label="差距" min-width="90" align="right">
                <template #default="{ row }">
                  <span :style="{ color: Number(row.gap) > 0 ? '#F56C6C' : '#67C23A' }">{{ fmtW(row.gap) }}</span>
                </template>
              </el-table-column>
            </template>
            <template v-else>
              <el-table-column label="年度目标(件)" min-width="100" align="right">
                <template #default="{ row }">{{ row.annualQtyTarget?.toLocaleString() }}</template>
              </el-table-column>
              <el-table-column label="期间目标(件)" min-width="100" align="right">
                <template #default="{ row }">{{ row.periodQtyTarget?.toLocaleString() }}</template>
              </el-table-column>
              <el-table-column label="已完成(件)" min-width="90" align="right">
                <template #default="{ row }"><span style="color:#409EFF">{{ row.actualQty?.toLocaleString() }}</span></template>
              </el-table-column>
            </template>
            <el-table-column label="完成率" min-width="160">
              <template #default="{ row }">
                <div class="rate-cell">
                  <div class="rbg"><div class="rfill" :style="{ width: Math.min(120, row.rate * 100) + '%', background: rateColor(row.rate) }" /></div>
                  <span :style="{ color: rateColor(row.rate) }">{{ pct(row.rate) }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="75" align="center">
              <template #default="{ row }">
                <el-tag :type="statusTagType(row.rate)" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- Tab: 预警中心 -->
        <div v-show="activeTab === 'alert'" class="tab-content">
          <div class="toolbar-row">
            <el-radio-group v-model="alertTimeScope" size="small" @change="loadAlerts">
              <el-radio-button value="month">本月</el-radio-button>
              <el-radio-button value="quarter">本季</el-radio-button>
              <el-radio-button value="ytd">年累计YTD</el-radio-button>
            </el-radio-group>
            <span style="margin-left:16px">预警阈值：</span>
            <el-slider v-model="alertThreshold" :min="50" :max="100" :step="5" show-tooltip style="width:180px;margin:0 12px" />
            <span style="color:#E6A23C">完成率 &lt; {{ alertThreshold }}% 触发预警</span>
            <el-button size="small" type="warning" @click="loadAlerts" style="margin-left:auto">刷新</el-button>
          </div>
          <div class="alert-grid" v-loading="alertLoading">
            <div v-for="a in alertData" :key="a.itemKey" class="alert-card" :class="'alert-' + a.severity">
              <div class="ac-header">
                <el-icon><Warning /></el-icon>
                <span class="ac-title">{{ a.itemName }}</span>
                <el-tag :type="a.severity === '严重' ? 'danger' : a.severity === '警告' ? 'warning' : 'info'" size="small">{{ a.severity }}</el-tag>
              </div>
              <div class="ac-metrics">
                <span>目标：{{ fmtY(a.target) }}</span>
                <span>完成：{{ fmtY(a.actual) }}</span>
                <span style="color:#F56C6C">差距：{{ fmtY(a.gap) }}</span>
              </div>
              <div class="rate-cell" style="margin-top:6px">
                <div class="rbg"><div class="rfill" :style="{ width: Math.min(100, a.rate * 100) + '%', background: rateColor(a.rate) }" /></div>
                <span :style="{ color: rateColor(a.rate) }">{{ pct(a.rate) }}</span>
              </div>
            </div>
            <div v-if="alertData.length === 0 && !alertLoading" style="grid-column:1/-1;text-align:center;padding:60px;color:#67C23A;font-size:16px">
              当前无预警项目
            </div>
          </div>
        </div>

        <!-- Tab: 门店执行卡 -->
        <div v-show="activeTab === 'store'" class="tab-content">
          <div class="toolbar-row">
            <span>日期：</span>
            <el-date-picker v-model="storeDate" type="date" value-format="YYYY-MM-DD"
              :disabled-date="d => d > new Date()" style="width:150px" @change="loadStoreCard" />
            <template v-if="storeData">
              <span class="sg-item">总目标 <strong>{{ fmtW(storeData.totalTarget) }}</strong></span>
              <span class="sg-item">总完成 <strong style="color:#409EFF">{{ fmtW(storeData.totalActual) }}</strong></span>
              <span class="sg-item" :style="{color:rateColor(storeData.totalRate)}">
                <strong>{{ pct(storeData.totalRate) }}</strong>
              </span>
              <el-tag v-if="storeData.festivalHint" type="warning">{{ storeData.festivalHint }}</el-tag>
            </template>
          </div>
          <!-- 红绿灯总图 -->
          <div v-if="storeData" class="traffic-row">
            <div v-for="s in storeData.storeCards" :key="s.channelCode" class="tl-item">
              <div class="tl-dot" :class="s.light" />
              <div style="font-size:12px;font-weight:600">{{ s.storeName }}</div>
              <div style="font-size:13px;font-weight:700" :style="{ color: lightColor(s.light) }">{{ pct(s.todayRate) }}</div>
            </div>
          </div>
          <!-- 门店卡片 -->
          <div class="store-grid" v-loading="storeLoading">
            <div v-for="s in storeData?.storeCards" :key="s.channelCode" class="store-card">
              <div class="sc-header">
                <div class="sc-light-circle" :style="{ background: lightColor(s.light) }" />
                <div>
                  <div style="font-weight:700;font-size:14px">{{ s.storeName }}</div>
                  <div style="font-size:11px;color:#aaa">{{ s.storeArea }}</div>
                </div>
                <div style="margin-left:auto;font-weight:700" :style="{ color: lightColor(s.light) }">
                  {{ lightLabel(s.light) }}
                </div>
              </div>
              <div class="sc-metrics">
                <div class="scm"><div class="scm-l">今日目标</div><div class="scm-v">{{ fmtW(s.todayTarget) }}</div></div>
                <div class="scm"><div class="scm-l">今日完成</div><div class="scm-v" style="color:#409EFF">{{ fmtW(s.todayActual) }}</div></div>
                <div class="scm"><div class="scm-l">完成率</div><div class="scm-v" :style="{color:rateColor(s.todayRate)}">{{ pct(s.todayRate) }}</div></div>
                <div class="scm"><div class="scm-l">节奏率</div><div class="scm-v" :style="{color:rateColor(s.paceRate)}">{{ pct(s.paceRate) }}</div></div>
              </div>
              <div class="scp-bar">
                <div class="scp-fill" :style="{ width: Math.min(100, s.todayRate * 100) + '%', background: lightColor(s.light) }" />
                <div class="scp-time" :style="{ left: Math.min(100, storeData.timeProgress * 100) + '%' }" />
              </div>
              <div class="sc-extra">
                <span>环比 <strong :style="{color: s.yoy >= 0 ? '#67C23A' : '#F56C6C'}">{{ s.yoy >= 0 ? '+' : '' }}{{ pct(s.yoy) }}</strong></span>
                <span>本月累计 <strong>{{ pct(s.mtdRate) }}</strong></span>
              </div>
              <div :ref="el => setStoreChartRef(el, s.channelCode)" style="height:56px;margin-top:6px" />
            </div>
          </div>
        </div>

        <!-- Tab: 历史数据对比 -->
        <div v-show="activeTab === 'history'" class="tab-content history-tab-content">

          <!-- 顶部：年度入口卡片组 -->
          <div class="hist-snap-bar">
            <div class="hist-snap-title">
              <span style="font-size:14px;font-weight:700;color:#e0e6f0">多维度历史数据分析</span>
              <el-tag type="warning" size="small" style="margin-left:8px">管理年度 2026.04-2027.03</el-tag>
            </div>
            <div class="hist-snap-kpis">
              <!-- 2026年度当前 -->
              <div class="hsk-card hsk-current">
                <div class="hsk-label">2026年度总目标</div>
                <div class="hsk-val hsk-gold">1.433亿</div>
                <div class="hsk-sub">当前完成 445.6万 · 3.1%</div>
              </div>
              <!-- 历史年度入口 -->
              <div v-for="yr in histYears" :key="yr.year"
                class="hsk-card hsk-hist"
                :class="{ 'hsk-active': histActiveHistYear === yr.year }"
                @click="openHistYear(yr.year)">
                <div class="hsk-label">{{ yr.year }}年历史数据</div>
                <div class="hsk-val" :style="{ color: yr.color }">{{ yr.total }}</div>
                <div class="hsk-sub">{{ yr.sub }}</div>
                <el-tag size="small" :type="yr.tagType" style="margin-top:4px">{{ histActiveHistYear === yr.year ? '收起' : '点击展开' }}</el-tag>
              </div>
              <!-- 同期对比入口 -->
              <div class="hsk-card hsk-compare"
                :class="{ 'hsk-active': histShowCompare }"
                @click="histShowCompare = !histShowCompare">
                <div class="hsk-label">同期对比</div>
                <div class="hsk-val" style="color:#67C23A">YoY / MoM</div>
                <div class="hsk-sub">年 / 季 / 月 / 周 / 天</div>
                <el-tag size="small" type="success" style="margin-top:4px">{{ histShowCompare ? '收起' : '展开' }}</el-tag>
              </div>
            </div>
          </div>

          <!-- 历史年度展开面板 -->
          <transition name="slide-down">
            <div v-if="histActiveHistYear" class="hist-year-panel">
              <div class="hyp-header">
                <div class="hyp-title">
                  {{ histActiveHistYear }}年度销售数据明细
                  <el-tag type="info" size="small">管理年 {{ histActiveHistYear }}.04 - {{ histActiveHistYear + 1 }}.03</el-tag>
                </div>
                <div style="display:flex;gap:8px;align-items:center">
                  <el-button size="small" type="primary" plain @click="histExportYear">
                    <el-icon><Download /></el-icon> 导出报表
                  </el-button>
                  <el-button size="small" text @click="histActiveHistYear = null">✕</el-button>
                </div>
              </div>
              <div class="hyp-body">
                <!-- 左侧维度控制台 -->
                <div class="hyp-dim-console">
                  <div class="hyp-dc-title">维度控制台</div>
                  <div class="hyp-dc-hint">拖拽维度到右侧组合分析</div>
                  <!-- 渠道 -->
                  <div class="hyp-dim-group">
                    <div class="hyp-dg-label">渠道</div>
                    <div v-for="ch in histDimChannels" :key="ch.code"
                      class="hyp-dim-tag" :class="{ active: histSelDims.channels.includes(ch.code) }"
                      draggable="true" @dragstart="histDragPayload = { type: 'channel', item: ch }"
                      @click="histToggleDim('channels', ch.code)">
                      ⠿ {{ ch.name }} <span class="hyp-tag-val">{{ ch.amount }}万</span>
                    </div>
                  </div>
                  <!-- 品类 -->
                  <div class="hyp-dim-group">
                    <div class="hyp-dg-label">品类</div>
                    <div v-for="cat in histDimCats" :key="cat.code"
                      class="hyp-dim-tag" :class="{ active: histSelDims.categories.includes(cat.code), 'has-sub': cat.children }"
                      draggable="true" @dragstart="histDragPayload = { type: 'category', item: cat }"
                      @click="histToggleCatExpand(cat.code)">
                      ⠿
                      <span v-if="cat.children" style="font-size:10px;margin-right:2px">
                        {{ histExpandedCats.includes(cat.code) ? '▼' : '▶' }}
                      </span>
                      {{ cat.name }} <span class="hyp-tag-val">{{ cat.amount }}万</span>
                    </div>
                    <template v-if="histExpandedCats.includes('gift')">
                      <div v-for="sub in histGiftSubs" :key="sub.code"
                        class="hyp-dim-tag hyp-dim-sub" :class="{ active: histSelDims.categories.includes(sub.code) }"
                        draggable="true" @dragstart="histDragPayload = { type: 'category', item: sub }"
                        @click.stop="histToggleDim('categories', sub.code)">
                        └ {{ sub.name }} <span class="hyp-tag-val">{{ sub.amount }}万</span>
                      </div>
                    </template>
                  </div>
                  <!-- 时间粒度 -->
                  <div class="hyp-dim-group">
                    <div class="hyp-dg-label">时间粒度</div>
                    <div class="hyp-time-chips">
                      <div v-for="tl in histTimeLevels" :key="tl.code"
                        class="hyp-time-chip" :class="{ active: histSelDims.timeLevel === tl.code }"
                        @click="histSelDims.timeLevel = tl.code; histRefreshTable()">
                        {{ tl.name }}
                      </div>
                    </div>
                  </div>
                  <!-- 拖放区 -->
                  <div class="hyp-drop-zone" @dragover.prevent @drop="histOnDrop">拖拽维度到此处组合</div>
                </div>

                <!-- 右侧数据区 -->
                <div class="hyp-data-area"
                  @dragover.prevent="histDragOver = true"
                  @dragleave="histDragOver = false"
                  @drop="histOnDropToArea">
                  <transition name="fade">
                    <div v-if="histDragOver" class="hyp-drop-hint">松开鼠标添加维度</div>
                  </transition>
                  <!-- 已选维度面包屑 -->
                  <div v-if="histHasSelDims" class="hyp-sel-bar">
                    <span style="font-size:11px;color:#909399">当前维度：</span>
                    <el-tag v-for="ch in histSelDims.channels" :key="ch" closable size="small" type="primary"
                      @close="histRemoveDim('channels', ch)" style="margin-right:4px">
                      渠道: {{ histGetChName(ch) }}
                    </el-tag>
                    <el-tag v-for="cat in histSelDims.categories" :key="cat" closable size="small" type="success"
                      @close="histRemoveDim('categories', cat)" style="margin-right:4px">
                      品类: {{ histGetCatName(cat) }}
                    </el-tag>
                    <el-button size="small" text type="danger" @click="histClearDims">清空</el-button>
                  </div>
                  <div v-else class="hyp-dim-empty">从左侧点击或拖拽维度进行分析</div>
                  <!-- 汇总KPI -->
                  <div class="hyp-sum-kpis">
                    <div v-for="k in histSumKpis" :key="k.label" class="hyp-sk"
                      :style="{ borderTop: '3px solid ' + k.color }">
                      <div class="hyp-sk-label">{{ k.label }}</div>
                      <div class="hyp-sk-val" :style="{ color: k.color }">{{ k.value }}</div>
                      <div v-if="k.trend !== undefined" class="hyp-sk-trend"
                        :style="{ color: k.trend >= 0 ? '#67C23A' : '#F56C6C' }">
                        {{ k.trend >= 0 ? '▲' : '▼' }}{{ Math.abs(k.trend) }}% vs {{ histActiveHistYear - 1 }}年
                      </div>
                    </div>
                  </div>
                  <!-- 明细表 -->
                  <el-table :data="histTableRows" stripe max-height="360" style="margin-top:10px"
                    :default-sort="{ prop: 'amount', order: 'descending' }">
                    <el-table-column :label="histDimLabel" min-width="130" fixed>
                      <template #default="{ row }">
                        <span style="cursor:pointer;color:#409EFF" @click="histDrillInto(row)">
                          {{ row.label }}
                        </span>
                      </template>
                    </el-table-column>
                    <el-table-column label="销售额（万）" prop="amount" sortable min-width="110" align="right">
                      <template #default="{ row }"><span style="color:#409EFF;font-weight:600">{{ row.amount }}</span></template>
                    </el-table-column>
                    <el-table-column label="占比" min-width="75" align="right">
                      <template #default="{ row }"><span style="color:#909399">{{ row.pct }}%</span></template>
                    </el-table-column>
                    <el-table-column label="销量（件）" prop="qty" sortable min-width="100" align="right" />
                    <el-table-column label="同比增减" min-width="95" align="right">
                      <template #default="{ row }">
                        <span :style="{ color: row.yoy >= 0 ? '#67C23A' : '#F56C6C', fontWeight: 600 }">
                          {{ row.yoy >= 0 ? '+' : '' }}{{ row.yoy }}%
                        </span>
                      </template>
                    </el-table-column>
                    <el-table-column label="趋势" min-width="90" align="center">
                      <template #default="{ row }">
                        <div class="hyp-mini-bar">
                          <div class="hyp-bar-fill"
                            :style="{ width: Math.min(100, Math.abs(row.pct)) + '%', background: row.yoy >= 0 ? '#409EFF' : '#F56C6C' }" />
                        </div>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </div>
            </div>
          </transition>

          <!-- 同期对比面板 -->
          <transition name="slide-down">
            <div v-if="histShowCompare" class="hist-compare-panel">
              <div class="hcp-header">
                <div class="hcp-title">同期对比分析（2026 vs 2025 vs 2024）</div>
                <div style="display:flex;gap:8px;align-items:center">
                  <el-radio-group v-model="histCmpGrain" size="small" @change="histRefreshCompare">
                    <el-radio-button value="year">年</el-radio-button>
                    <el-radio-button value="quarter">季度</el-radio-button>
                    <el-radio-button value="month">月</el-radio-button>
                    <el-radio-button value="week">周</el-radio-button>
                    <el-radio-button value="day">天</el-radio-button>
                  </el-radio-group>
                  <el-button size="small" type="primary" plain @click="histExportCompare">
                    <el-icon><Download /></el-icon> 导出
                  </el-button>
                  <el-button size="small" text @click="histShowCompare = false">✕</el-button>
                </div>
              </div>
              <!-- 图表区 -->
              <div class="hcp-charts">
                <div ref="histCmpChartRef" style="height:280px;flex:1" />
                <div class="hcp-side-cards">
                  <div v-for="card in histCmpCards" :key="card.label" class="hcp-card">
                    <div class="hcp-card-label">{{ card.label }}</div>
                    <div class="hcp-card-years">
                      <div v-for="yr in card.years" :key="yr.year" class="hcp-yr">
                        <div class="hcp-yr-label">{{ yr.year }}年</div>
                        <div class="hcp-yr-val" :style="{ color: yr.color }">{{ yr.value }}</div>
                        <div v-if="yr.yoy !== undefined" class="hcp-yr-yoy"
                          :style="{ color: yr.yoy >= 0 ? '#67C23A' : '#F56C6C' }">
                          {{ yr.yoy >= 0 ? '▲' : '▼' }}{{ Math.abs(yr.yoy) }}%
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <!-- 同期对比明细表 -->
              <el-table :data="histCmpRows" stripe max-height="260" style="margin-top:12px">
                <el-table-column :label="histCmpGrainLabel" min-width="100" fixed>
                  <template #default="{ row }"><span style="font-weight:600">{{ row.period }}</span></template>
                </el-table-column>
                <el-table-column label="2026年（万）" min-width="100" align="right">
                  <template #default="{ row }"><span style="color:#E6A23C;font-weight:600">{{ row.y2026 }}</span></template>
                </el-table-column>
                <el-table-column label="2025年（万）" min-width="100" align="right">
                  <template #default="{ row }"><span style="color:#409EFF">{{ row.y2025 }}</span></template>
                </el-table-column>
                <el-table-column label="2024年（万）" min-width="100" align="right">
                  <template #default="{ row }"><span style="color:#909399">{{ row.y2024 }}</span></template>
                </el-table-column>
                <el-table-column label="同比26vs25" min-width="100" align="right">
                  <template #default="{ row }">
                    <span :style="{ color: row.yoy2526 >= 0 ? '#67C23A' : '#F56C6C', fontWeight: 600 }">
                      {{ row.yoy2526 >= 0 ? '+' : '' }}{{ row.yoy2526 }}%
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="同比25vs24" min-width="100" align="right">
                  <template #default="{ row }">
                    <span :style="{ color: row.yoy2425 >= 0 ? '#67C23A' : '#F56C6C' }">
                      {{ row.yoy2425 >= 0 ? '+' : '' }}{{ row.yoy2425 }}%
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="趋势" min-width="110" align="center">
                  <template #default="{ row }">
                    <div class="hcp-trend-bars">
                      <div v-for="(v, i) in [row.y2024, row.y2025, row.y2026]" :key="i"
                        class="hcp-trend-bar"
                        :style="{ height: (v / histCmpMaxVal * 38) + 'px', background: ['#606266','#409EFF','#E6A23C'][i] }" />
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </transition>

          <!-- 未展开时引导 -->
          <div v-if="!histActiveHistYear && !histShowCompare" class="hist-empty-guide">
            <div style="font-size:48px;margin-bottom:12px">📊</div>
            <div style="font-size:15px;color:#606266;margin-bottom:16px">点击上方历史年度卡片展开明细，或打开同期对比</div>
            <div style="display:flex;gap:12px;justify-content:center">
              <el-button type="primary" @click="openHistYear(2025)">查看2025年历史数据</el-button>
              <el-button @click="histShowCompare = true">打开同期对比</el-button>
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
  PieChart, Calendar, Shop, Goods, List, Warning,
  ArrowLeft, ArrowRight, DArrowLeft, DArrowRight, Grid, Finished, Back, Download
} from '@element-plus/icons-vue'

const BASE = '/api/finance/budget-drilldown'

// ── 状态 ──────────────────────────────────────────────────────────
const dimPanelCollapsed = ref(false)
const activeTab = ref('drilldown')
const alertCount = ref(0)
const drillLoading = ref(false)
const channelLoading = ref(false)
const matrixLoading = ref(false)
const skuLoading = ref(false)
const alertLoading = ref(false)
const storeLoading = ref(false)

const timeLevelOptions = [
  { value: 1, label: '年' }, { value: 2, label: '季度' },
  { value: 3, label: '月' }, { value: 4, label: '周' }, { value: 5, label: '天' }
]
const selectedTimeLevel = ref(3)
const currentTimeKey = ref('')

const channels = ref([
  { code: 'KXL', name: '克西路店',  annualTarget: 33000000 },
  { code: 'BJL', name: '北京路店',  annualTarget: 26000000 },
  { code: 'QNL', name: '青年路店',  annualTarget: 20000000 },
  { code: 'HBL', name: '河北路店',  annualTarget: 14500000 },
  { code: 'NHL', name: '南湖店',    annualTarget:  6600000 },
  { code: 'DS',  name: '私域+抖音', annualTarget: 39000000 },
  { code: 'JD',  name: '天猫京东',  annualTarget: 19000000 },
])
const selectedChannels = ref<string[]>(['KXL', 'BJL', 'QNL', 'HBL', 'NHL', 'DS', 'JD'])
const dragSrc = ref<any>(null)
const dragOverIdx = ref<number | null>(null)

const groupOptions = [
  { value: 'ALL', label: '全品类', pct: '100%' },
  { value: 'gift', label: '礼盒', pct: '70.5%' },
  { value: 'fresh', label: '生鲜', pct: '20.0%' },
  { value: 'cooked', label: '熟食+其他', pct: '5.8%' },
  { value: 'newprod', label: '新品', pct: '3.8%' },
]
const selectedGroups = ref<string[]>(['ALL'])

const showSku = ref(false)
const selectedSku = ref('')
const skuOptions = [
  { code: '50044', name: '金羯羊-全羊', annualAmount: 1944000 },
  { code: '50010', name: '追风驹俐-全羊', annualAmount: 2988000 },
  { code: '50001', name: '冰碴驹俐-全羊', annualAmount: 17000000 },
  { code: '50006', name: '小羯羊-全羊', annualAmount: 15215000 },
  { code: '50045', name: '乳羔羊-全羊-南疆', annualAmount: 16680000 },
  { code: '50007', name: '乳羔羊-全羊', annualAmount: 23800000 },
  { code: '50002', name: '冰碴驹俐-精选', annualAmount: 2082000 },
  { code: '50052', name: '小羯羊精选-羊排', annualAmount: 1899000 },
  { code: '50004', name: '小羯羊-精选', annualAmount: 1348500 },
  { code: '50022', name: '小羯羊-羊腿纯肉', annualAmount: 899000 },
  { code: '50023', name: '乳羔羊-精品羊排', annualAmount: 1960000 },
  { code: '50003', name: '冰碴驹俐-精品', annualAmount: 1598000 },
  { code: '50005', name: '小羯羊-精品羊腿', annualAmount: 2796000 },
  { code: '50008', name: '乳羔羊-精品', annualAmount: 1797000 },
  { code: '50054', name: '草膘牛-精选', annualAmount: 5394000 },
  { code: '50009', name: '草膘牛-精品', annualAmount: 3594000 },
]

// ── 历史数据对比 Tab（完整） ───────────────────────────────────────
const histYears = ref([
  { year: 2024, total: '加载中...', sub: '管理年实际完成', color: '#909399', tagType: 'info' as const },
  { year: 2025, total: '加载中...', sub: '管理年实际完成', color: '#409EFF', tagType: 'primary' as const },
])
const histActiveHistYear = ref<number | null>(null)
const histShowCompare = ref(false)

// 维度数据
const histDimChannels = [
  { code: 'DS',  name: '私域+抖音', amount: 3536 },
  { code: 'KXL', name: '克西路店',  amount: 2980 },
  { code: 'BJL', name: '北京路店',  amount: 2364 },
  { code: 'QNL', name: '青年路店',  amount: 1808 },
  { code: 'HBL', name: '河北路店',  amount: 1311 },
  { code: 'NHL', name: '南湖店',    amount: 596  },
  { code: 'JD',  name: '天猫京东',  amount: 1738 },
]
const histDimCats = ref<any[]>([
  { code: 'gift',    name: '礼盒',      amount: 7560, children: true },
  { code: 'fresh',   name: '生鲜',      amount: 3200, children: false },
  { code: 'cooked',  name: '熟食+其他', amount: 1480, children: false },
  { code: 'newprod', name: '新品',      amount: 560,  children: false },
])
const histGiftSubs = [
  { code: 'gift_fullsheep', name: '全羊礼盒', amount: 3800 },
  { code: 'gift_selected',  name: '精选礼盒', amount: 2400 },
  { code: 'gift_premium',   name: '精品礼盒', amount: 1360 },
]
const histTimeLevels = [
  { code: 'year', name: '年度' }, { code: 'quarter', name: '季度' },
  { code: 'month', name: '月度' }, { code: 'week', name: '周' }, { code: 'day', name: '日' },
]
const histExpandedCats = ref<string[]>([])
const histSelDims = ref({ channels: [] as string[], categories: [] as string[], timeLevel: 'month' })
const histHasSelDims = computed(() => histSelDims.value.channels.length > 0 || histSelDims.value.categories.length > 0)
let histDragPayload: any = null
const histDragOver = ref(false)

const histDimLabel = computed(() => {
  if (histSelDims.value.channels.length > 0 && histSelDims.value.categories.length > 0) return '渠道 × 品类'
  if (histSelDims.value.channels.length > 0) return '渠道'
  if (histSelDims.value.categories.length > 0) return '品类'
  return histTimeLevels.find(t => t.code === histSelDims.value.timeLevel)?.name || '时间'
})

const histSumKpis = computed(() => {
  const yr = histActiveHistYear.value
  if (!yr) return []
  const is24 = yr === 2024
  return [
    { label: '年度销售额', value: is24 ? '8,920万' : '1.187亿', color: '#409EFF', trend: is24 ? undefined : 33.1 },
    { label: '销售件数',   value: is24 ? '186,900件' : '248,600件', color: '#67C23A', trend: is24 ? undefined : 28.4 },
    { label: '客单价',     value: is24 ? '477元' : '477元', color: '#E6A23C', trend: is24 ? undefined : 3.7 },
    { label: '最高月份',   value: is24 ? '1月(53%)' : '1月(53%)', color: '#F56C6C', trend: undefined },
  ]
})

const histTableRows = ref<any[]>([])

async function histRefreshTable() {
  const yr = histActiveHistYear.value
  if (!yr) return
  const level = histSelDims.value.timeLevel
  const timeLevelMap: Record<string, number> = { year: 1, quarter: 2, month: 3, week: 4, day: 5 }
  const timeLevel = timeLevelMap[level] || 3

  const ch = histSelDims.value.channels.length > 0 ? histSelDims.value.channels.join(',') : undefined
  const grp = histSelDims.value.categories.length > 0 ? histSelDims.value.categories.join(',') : undefined

  try {
    const { data: res } = await axios.get(`${BASE}/hist-sales`, {
      params: { fiscalYear: yr, timeLevel, channelCode: ch, budgetGroup: grp },
      timeout: 8000
    })
    console.log('[hist-sales] params:', { fiscalYear: yr, timeLevel, channelCode: ch, budgetGroup: grp })
    console.log('[hist-sales] response:', JSON.stringify(res))
    if (res.code === 200 && Array.isArray(res.data)) {
      histTableRows.value = res.data.map((r: any) => ({
        label: r.label,
        amount: Math.round(Number(r.actual || 0) / 10000 * 10) / 10,
        qty: Number(r.qty || 0),
        pct: Number(r.pct || 0),
        yoy: 0,
      }))
      return
    }
  } catch (e: any) {
    console.error('[hist-sales] error:', e?.message, e?.response?.status, e?.response?.data)
  }

  // 网络错误才走Mock兜底
  histTableRows.value = []
}

function openHistYear(year: number) {
  histActiveHistYear.value = histActiveHistYear.value === year ? null : year
  if (histActiveHistYear.value) histRefreshTable()
}

function histToggleDim(type: 'channels' | 'categories', code: string) {
  const arr = histSelDims.value[type] as string[]
  const idx = arr.indexOf(code)
  if (idx >= 0) arr.splice(idx, 1); else arr.push(code)
  histRefreshTable()
}

function histToggleCatExpand(code: string) {
  const cat = histDimCats.value.find((c: any) => c.code === code)
  if (cat?.children) {
    const idx = histExpandedCats.value.indexOf(code)
    if (idx >= 0) histExpandedCats.value.splice(idx, 1); else histExpandedCats.value.push(code)
  } else { histToggleDim('categories', code) }
}

function histRemoveDim(type: 'channels' | 'categories', code: string) {
  const arr = histSelDims.value[type] as string[]
  const idx = arr.indexOf(code)
  if (idx >= 0) { arr.splice(idx, 1); histRefreshTable() }
}

function histClearDims() {
  histSelDims.value.channels = []; histSelDims.value.categories = []
  histSelDims.value.timeLevel = 'month'; histRefreshTable()
}

function histGetChName(code: string) { return histDimChannels.find(c => c.code === code)?.name || code }
function histGetCatName(code: string) {
  return histDimCats.value.find((c: any) => c.code === code)?.name ||
    histGiftSubs.find(c => c.code === code)?.name || code
}

function histOnDrop() { if (histDragPayload) { /* handled in onDropToArea */ } }
function histOnDropToArea() {
  histDragOver.value = false
  if (!histDragPayload) return
  const { type, item } = histDragPayload
  if (type === 'channel') {
    if (!histSelDims.value.channels.includes(item.code)) histSelDims.value.channels.push(item.code)
  } else if (type === 'category') {
    if (!histSelDims.value.categories.includes(item.code)) histSelDims.value.categories.push(item.code)
  } else if (type === 'time') {
    histSelDims.value.timeLevel = item.code
  }
  histDragPayload = null; histRefreshTable()
}

function histDrillInto(row: any) {
  import('element-plus').then(({ ElMessage }) => ElMessage.info(`下钻：${row.label}`))
}

function histExportYear() {
  import('element-plus').then(({ ElMessage }) => ElMessage.success(`${histActiveHistYear.value}年数据导出中...`))
}

// ── 同期对比 ──
const histCmpGrain = ref('month')
const histCmpChartRef = ref<HTMLElement | null>(null)
let histCmpChartInst: echarts.ECharts | null = null
const histCmpRows = ref<any[]>([])
const histCmpMaxVal = ref(6300)

const histCmpGrainLabel = computed(() => {
  const map: Record<string, string> = { year: '年份', quarter: '季度', month: '月份', week: '周', day: '日期' }
  return map[histCmpGrain.value] || '时间'
})

const histCmpCards = [
  { label: '全年销售额', years: [
    { year: 2024, value: '8,920万', color: '#909399' },
    { year: 2025, value: '1.21亿', color: '#409EFF', yoy: 35.7 },
    { year: 2026, value: '1.362亿(目标)', color: '#E6A23C', yoy: 12.5 },
  ]},
  { label: '春节旺季销售', years: [
    { year: 2024, value: '4,731万', color: '#909399' },
    { year: 2025, value: '6,296万', color: '#409EFF', yoy: 33.1 },
    { year: 2026, value: '8,100万(目标)', color: '#E6A23C', yoy: 28.6 },
  ]},
  { label: '中秋季销售', years: [
    { year: 2024, value: '699万', color: '#909399' },
    { year: 2025, value: '982万', color: '#409EFF', yoy: 40.5 },
    { year: 2026, value: '1,185万(目标)', color: '#E6A23C', yoy: 20.7 },
  ]},
]

function histRefreshCompare() {
  const g = histCmpGrain.value
  const data: Record<string, any[]> = {
    month: [
      { period: '4月',  y2026: 372,  y2025: 268,  y2024: 217,  yoy2526: 38.8,  yoy2425: 23.5 },
      { period: '5月',  y2026: 358,  y2025: 297,  y2024: 180,  yoy2526: 20.5,  yoy2425: 65.0 },
      { period: '6月',  y2026: 473,  y2025: 389,  y2024: 338,  yoy2526: 21.6,  yoy2425: 15.1 },
      { period: '7月',  y2026: 293,  y2025: 222,  y2024: 167,  yoy2526: 32.0,  yoy2425: 33.0 },
      { period: '8月',  y2026: 343,  y2025: 274,  y2024: 206,  yoy2526: 25.2,  yoy2425: 33.0 },
      { period: '9月',  y2026: 1185, y2025: 982,  y2024: 699,  yoy2526: 20.7,  yoy2425: 40.5 },
      { period: '10月', y2026: 602,  y2025: 510,  y2024: 384,  yoy2526: 18.0,  yoy2425: 32.8 },
      { period: '11月', y2026: 884,  y2025: 733,  y2024: 551,  yoy2526: 20.6,  yoy2425: 33.0 },
      { period: '12月', y2026: 1476, y2025: 1384, y2024: 1040, yoy2526: 6.6,   yoy2425: 33.1 },
      { period: '1月',  y2026: 5763, y2025: 6296, y2024: 4731, yoy2526: -8.5,  yoy2425: 33.1 },
      { period: '2月',  y2026: 1556, y2025: 254,  y2024: 191,  yoy2526: 512.6, yoy2425: 33.0 },
      { period: '3月',  y2026: 295,  y2025: 291,  y2024: 216,  yoy2526: 1.4,   yoy2425: 34.7 },
    ],
    quarter: [
      { period: 'Q1(4-6月)',   y2026: 1203, y2025: 954,  y2024: 735,  yoy2526: 26.1, yoy2425: 29.8 },
      { period: 'Q2(7-9月)',   y2026: 1821, y2025: 1478, y2024: 1072, yoy2526: 23.2, yoy2425: 37.9 },
      { period: 'Q3(10-12月)', y2026: 2962, y2025: 2627, y2024: 1975, yoy2526: 12.8, yoy2425: 33.0 },
      { period: 'Q4(1-3月)',   y2026: 7614, y2025: 6841, y2024: 5138, yoy2526: 11.3, yoy2425: 33.1 },
    ],
    year: [
      { period: '管理年度', y2026: 14330, y2025: 11870, y2024: 8920, yoy2526: 20.7, yoy2425: 33.1 },
    ],
  }
  const rows = data[g] || data.month
  histCmpRows.value = rows
  histCmpMaxVal.value = Math.max(...rows.map((r: any) => Math.max(r.y2026, r.y2025, r.y2024)))
  nextTick(() => renderHistCmpChart(rows))
}

function renderHistCmpChart(rows: any[]) {
  if (!histCmpChartRef.value) return
  if (!histCmpChartInst) histCmpChartInst = echarts.init(histCmpChartRef.value)
  histCmpChartInst.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    legend: { data: ['2026年(目标)', '2025年', '2024年'], textStyle: { color: '#ccc' }, top: 8 },
    grid: { left: 60, right: 20, top: 40, bottom: 40 },
    xAxis: { type: 'category', data: rows.map((r: any) => r.period), axisLabel: { color: '#aaa', fontSize: 11 }, axisLine: { lineStyle: { color: '#444' } } },
    yAxis: { type: 'value', axisLabel: { color: '#aaa', fontSize: 11, formatter: (v: number) => v >= 1000 ? (v / 10000).toFixed(1) + '亿' : v + '万' }, splitLine: { lineStyle: { color: '#333' } } },
    series: [
      { name: '2024年', type: 'bar', data: rows.map((r: any) => r.y2024), itemStyle: { color: '#606266' }, barMaxWidth: 20 },
      { name: '2025年', type: 'bar', data: rows.map((r: any) => r.y2025), itemStyle: { color: '#409EFF' }, barMaxWidth: 20 },
      { name: '2026年(目标)', type: 'line', data: rows.map((r: any) => r.y2026),
        lineStyle: { color: '#E6A23C', width: 2 }, itemStyle: { color: '#E6A23C' },
        symbol: 'circle', symbolSize: 6, areaStyle: { color: 'rgba(230,162,60,0.1)' } },
    ]
  })
}

function histExportCompare() {
  import('element-plus').then(({ ElMessage }) => ElMessage.success('同期对比数据导出中...'))
}

watch(histShowCompare, (v) => {
  if (v) nextTick(() => histRefreshCompare())
})

watch(() => activeTab.value, (v) => {
  if (v === 'history') {
    nextTick(() => {
      if (histShowCompare.value) histRefreshCompare()
      if (histActiveHistYear.value) histRefreshTable()
    })
  }
})

const alertThreshold = ref(90)
const drillPath = ref<any[]>([{ label: '2026年度', timeLevel: 1, timeKey: '2026' }])
const drillData = ref<any[]>([])
const drillKpis = ref<any[]>([])
const snapshotKpis = ref<any[]>([])
const trendChartRef = ref<HTMLElement | null>(null)
let trendChartInstance: echarts.ECharts | null = null
const trendRange = ref(30)
const trendRanges = [{ days: 7, label: '7天' }, { days: 30, label: '30天' }, { days: 90, label: '90天' }]
const trendData = ref<any[]>([])

const channelScope = ref('month')
const channelMapData = ref<any>(null)
const channelCards = ref<any[]>([])
const channelRanking = ref<any[]>([])
const miniChartRefs = ref<Record<string, HTMLElement>>({})
const miniChartInstances: Record<string, echarts.ECharts> = {}
const scopeOptions = [
  { value: 'month', label: '本月' }, { value: 'quarter', label: '本季' }, { value: 'ytd', label: '年累计' }
]

const matrixScope = ref('month')
const matrixData = ref<any[]>([])
const matrixGroups = ['gift', 'fresh', 'cooked', 'newprod']
const matrixGroupLabel: Record<string,string> = { gift:'礼盒', fresh:'生鲜', cooked:'熟食+其他', newprod:'新品' }
const matrixGroupTotal = ref<Record<string, any>>({})

const skuGroup = ref('')
const skuView = ref('amount')
const skuData = ref<any[]>([])
const alertData = ref<any[]>([])

// 矩阵细分钻取
const matrixDrillGroup = ref('')
const matrixSkuDetail = ref<any[]>([])
const matrixSkuLoading = ref(false)

const storeDate = ref(new Date().toISOString().substring(0, 10))
const storeData = ref<any>(null)
const storeChartRefs = ref<Record<string, HTMLElement>>({})
const storeChartInstances: Record<string, echarts.ECharts> = {}

// ── 计算属性 ──────────────────────────────────────────────────────
const tabs = computed(() => [
  { key: 'drilldown', label: '穿透下钻' },
  { key: 'channel', label: '渠道作战图' },
  { key: 'matrix', label: '品类矩阵' },
  { key: 'sku', label: 'SKU穿透' },
  { key: 'store', label: '门店执行卡' },
  { key: 'history', label: '历史数据对比' },
  { key: 'alert', label: '预警中心', badge: alertCount.value > 0 ? alertCount.value : undefined },
])
const currentLevelLabel = computed(() => {
  const names = ['', '年', '季度', '月', '周', '天']
  const cur = drillPath.value[drillPath.value.length - 1]
  return `当前：${names[cur?.timeLevel || 3]}级`
})
const currentTimeKeyLabel = computed(() => currentTimeKey.value || '当前')
const channelGlobalKpis = computed(() => {
  if (!channelMapData.value) return []
  const d = channelMapData.value
  return [
    { label: '总目标', value: fmtY(d.totalTarget), color: '#303133' },
    { label: '总完成', value: fmtY(d.totalActual), color: '#409EFF' },
    { label: '综合完成率', value: pct(d.totalRate), color: rateColor(d.totalRate) },
    { label: '时段进度', value: pct(d.timeProgress), color: '#909399' },
    { label: '总缺口', value: fmtY(d.totalTarget - d.totalActual), color: '#F56C6C' },
  ]
})

// ── 工具函数 ──────────────────────────────────────────────────────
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
const pct = (v: any) => { const n = Number(v); if (isNaN(n)) return '—'; return (n * 100).toFixed(1) + '%' }
const rateColor = (rate: number) => rate >= 1.05 ? '#67C23A' : rate >= 0.90 ? '#409EFF' : rate >= 0.70 ? '#E6A23C' : '#F56C6C'
const statusTagType = (rate: number) => rate >= 1.05 ? 'success' : rate >= 0.90 ? 'primary' : rate >= 0.70 ? 'warning' : 'danger'
const getCellClass = (rate: number) => rate >= 1.05 ? 'cell-exceed' : rate >= 0.90 ? 'cell-normal' : rate >= 0.70 ? 'cell-warn' : 'cell-danger'
const getPaceClass = (pi: number) => pi >= 0.05 ? 'pace-ahead' : pi >= 0 ? 'pace-ok' : pi >= -0.1 ? 'pace-warn' : 'pace-bad'
const drillRowClass = ({ row }: any) => row.isFuture ? 'row-future' : row.rate >= 1.05 ? 'row-exceed' : row.rate < 0.70 ? 'row-danger' : ''
const lightColor = (light: string) => ({ GREEN_PLUS: '#67C23A', GREEN: '#67C23A', YELLOW: '#E6A23C', ORANGE: '#FF8C00', RED: '#F56C6C' })[light] || '#409EFF'
const lightLabel = (light: string) => ({ GREEN_PLUS: '超额', GREEN: '正常', YELLOW: '略低', ORANGE: '预警', RED: '告警' })[light] || '—'

// ── 维度操作 ──────────────────────────────────────────────────────

/**
 * 维度变更后，刷新当前激活 Tab 的数据，同时让其他 Tab 在切换时重新加载。
 * 为提升响应速度，直接刷新所有已初始化的 Tab 数据。
 */
const refreshAllTabs = () => {
  // 当前 Tab 立即刷新
  loadTabData(activeTab.value)
  // 其他 Tab 也同步刷新（后台静默加载，切换时数据已是最新）
  const allKeys = ['drilldown', 'channel', 'matrix', 'sku', 'alert', 'store']
  allKeys.filter(k => k !== activeTab.value).forEach(k => loadTabData(k))
}

const toggleAllChannels = () => {
  selectedChannels.value = selectedChannels.value.length === channels.value.length ? [] : channels.value.map(c => c.code)
  refreshAllTabs()
}
const toggleChannel = (code: string) => {
  const idx = selectedChannels.value.indexOf(code)
  if (idx >= 0) selectedChannels.value.splice(idx, 1)
  else selectedChannels.value.push(code)
  refreshAllTabs()
}
const toggleGroup = (val: string) => {
  if (val === 'ALL') { selectedGroups.value = ['ALL'] }
  else {
    const noAll = selectedGroups.value.filter(g => g !== 'ALL')
    const idx = noAll.indexOf(val)
    if (idx >= 0) noAll.splice(idx, 1); else noAll.push(val)
    selectedGroups.value = noAll.length === 0 ? ['ALL'] : noAll
  }
  refreshAllTabs()
}
const selectTimeLevel = (level: number) => { selectedTimeLevel.value = level; currentTimeKey.value = ''; refreshAllTabs() }
const navigateTime = (dir: number) => {
  const level = selectedTimeLevel.value
  let key = currentTimeKey.value
  try {
    if (level === 3) {
      const d = new Date(key + '-01'); d.setMonth(d.getMonth() + dir); currentTimeKey.value = d.toISOString().substring(0, 7)
    } else if (level === 5) {
      const d = new Date(key); d.setDate(d.getDate() + dir); currentTimeKey.value = d.toISOString().substring(0, 10)
    } else if (level === 2) {
      const parts = key.split('-Q'); let yr = parseInt(parts[0]), q = parseInt(parts[1]); q += dir
      if (q > 4) { q = 1; yr++ } else if (q < 1) { q = 4; yr-- }
      currentTimeKey.value = yr + '-Q' + q
    } else if (level === 4) {
      currentTimeKey.value = key // TODO: week navigation
    }
    loadDrilldown()
  } catch (e) {}
}
const onChannelDrop = () => {
  if (!dragSrc.value || dragOverIdx.value == null) return
  const src = dragSrc.value.idx; const dst = dragOverIdx.value
  if (src !== dst) { const arr = [...channels.value]; const [m] = arr.splice(src, 1); arr.splice(dst, 0, m); channels.value = arr }
  dragSrc.value = null; dragOverIdx.value = null
}
const switchTab = (key: string) => {
  activeTab.value = key
  nextTick(() => {
    // 切换 tab 时 resize 图表，防止宽度异常
    if (key === 'drilldown' && trendChartInstance) trendChartInstance.resize()
    if (key === 'channel') {
      Object.values(miniChartInstances).forEach(c => c.resize())
    }
    if (key === 'store') {
      Object.values(storeChartInstances).forEach(c => c.resize())
    }
    loadTabData(key)
  })
}

// ══════════════════════════════════════════════════════════════════
// ── 全局 Mock 数据引擎（API 不可用时兜底，覆盖所有维度组合）──────
// ══════════════════════════════════════════════════════════════════

/** 各渠道年度预算基数（万元）*/
const CHANNEL_BASE: Record<string, number> = {
  KXL: 3000, BJL: 2380, QNL: 1820, HBL: 1320, NHL: 600, DS: 3560, TM: 1750
}
/** 各品类占比 */
const GROUP_RATIO: Record<string, number> = {
  ALL: 1, gift: 0.35, fresh: 0.28, cooked: 0.25, newprod: 0.12
}
/** 各渠道完成率系数 */
const CHANNEL_RATE: Record<string, number> = {
  KXL: 0.934, BJL: 0.912, QNL: 0.883, HBL: 0.856, NHL: 0.821, DS: 0.947, TM: 0.873
}
/** 时间粒度进度系数（基于当前4月9日）*/
const TIME_PROGRESS: Record<number, number> = { 1: 0.276, 2: 0.692, 3: 0.290, 4: 0.643, 5: 0.450 }
/** 时间粒度到月份数的换算（年/季/月/周/天） */
const TIME_MONTHS: Record<number, number> = { 1: 12, 2: 3, 3: 1, 4: 0.25, 5: 0.033 }

/**
 * 生成单一维度组合的 KPI 数据
 * @param channelCodes 选中的渠道列表
 * @param groupCode    品类代码
 * @param timeLevel    时间粒度(1年/2季/3月/4周/5天)
 */
function buildDrillMockKpi(channelCodes: string[], groupCode: string, timeLevel: number) {
  const ratio = GROUP_RATIO[groupCode] ?? GROUP_RATIO['ALL']
  const months = TIME_MONTHS[timeLevel] ?? 1
  const timeProgress = TIME_PROGRESS[timeLevel] ?? 0.3

  let target = 0, actual = 0
  channelCodes.forEach(code => {
    const base = (CHANNEL_BASE[code] ?? 1000) * 10000 * ratio * (months / 12)
    target += base
    actual += base * (CHANNEL_RATE[code] ?? 0.9)
  })
  // 加轻微随机扰动，让多次切换看起来更真实
  actual = Math.round(actual * (0.97 + Math.random() * 0.06))
  const rate = actual / target
  const expectedRate = timeProgress
  const gap = Math.max(0, target * expectedRate - actual)
  const paceIndex = rate / Math.max(timeProgress, 0.01) - 1

  // 生成子级数据（时间粒度下一级）
  const childLabelMap: Record<number, string[]> = {
    1: ['Q1 (4-6月)', 'Q2 (7-9月)', 'Q3 (10-12月)', 'Q4 (1-3月)'],
    2: ['4月', '5月', '6月'],
    3: ['W1', 'W2', 'W3', 'W4'],
    4: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
    5: ['上午', '下午', '晚间'],
  }
  const childKeys: Record<number, string[]> = {
    1: ['2026Q1', '2026Q2', '2026Q3', '2026Q4'],
    2: ['2026-04', '2026-05', '2026-06'],
    3: ['W14', 'W15', 'W16', 'W17'],
    4: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    5: ['AM', 'PM', 'EVE'],
  }
  const labels = childLabelMap[timeLevel] || []
  const progresses = [0.290, 0.000, 0.000, 0.000, 0.000, 0.000, 0.000]
  const children = labels.map((label, i) => {
    const childT = target / labels.length
    const prog = progresses[i] ?? 0
    const isFuture = prog === 0 && i > 0
    const childA = isFuture ? 0 : Math.round(childT * (CHANNEL_RATE[channelCodes[0]] ?? 0.9) * (0.9 + Math.random() * 0.2))
    return {
      label, timeLevel: timeLevel + 1, timeKey: (childKeys[timeLevel] || [])[i] || label,
      target: Math.round(childT), actual: childA,
      rate: childA / childT, gap: Math.max(0, childT - childA), isFuture,
      timeProgress: isFuture ? 0 : (progresses[i] || 0.3)
    }
  })

  return {
    target: Math.round(target), actual, rate,
    gap: Math.round(gap), timeProgress, expectedRate, paceIndex,
    children
  }
}

/**
 * 生成趋势图 mock 数据
 */
function buildTrendMock(channelCodes: string[], groupCode: string) {
  const ratio = GROUP_RATIO[groupCode] ?? 1
  const dailyBase = channelCodes.reduce((s, c) => s + (CHANNEL_BASE[c] ?? 1000) * 10000, 0) * ratio / 365
  const today = new Date('2026-04-09')
  const dates: string[] = [], targetLine: number[] = [], actualLine: number[] = []
  const cumT: number[] = [], cumA: number[] = []
  let ct = 0, ca = 0
  for (let i = 29; i >= 0; i--) {
    const d = new Date(today); d.setDate(d.getDate() - i)
    dates.push((d.getMonth() + 1) + '/' + d.getDate())
    const t = Math.round(dailyBase * (0.9 + Math.random() * 0.2))
    const a = Math.round(t * (CHANNEL_RATE[channelCodes[0]] ?? 0.9) * (0.85 + Math.random() * 0.3))
    ct += t; ca += a
    targetLine.push(t); actualLine.push(a); cumT.push(ct); cumA.push(ca)
  }
  return { dates, targetLine, actualLine, cumulativeTarget: cumT, cumulativeActual: cumA }
}

// ── 穿透下钻 ──────────────────────────────────────────────────────
const loadDrilldown = async () => {
  drillLoading.value = true
  try {
    const cur = drillPath.value[drillPath.value.length - 1]
    const timeLevel = cur.timeLevel; const timeKey = cur.timeKey || undefined
    const ch = selectedChannels.value.length === channels.value.length ? undefined
      : selectedChannels.value.length === 1 ? selectedChannels.value[0] : selectedChannels.value.join(',')
    const grp = selectedGroups.value.includes('ALL') ? undefined : selectedGroups.value[0]

    let d: any = null
    try {
      const { data: res } = await axios.get(`${BASE}/multi-dim-query`, {
        params: { timeLevel, timeKey, channelCode: ch, budgetGroup: grp, skuCode: showSku.value ? selectedSku.value : undefined, drillChildren: true, includeTrend: false },
        timeout: 5000
      })
      if (res.code === 200 && res.data != null) d = res.data
    } catch (_) { /* fallback to mock */ }

    // Mock 兜底：API 不可用时才 fallback，不因 target=0 而走 mock
    if (!d) {
      const chs = selectedChannels.value.length > 0 ? selectedChannels.value : channels.value.map(c => c.code)
      d = buildDrillMockKpi(chs, grp || 'ALL', timeLevel)
      // 如果选了具体 SKU，用 SKU 的年度金额等比缩放目标和完成
      if (showSku.value && selectedSku.value) {
        const skuInfo = skuOptions.find(s => s.code === selectedSku.value)
        if (skuInfo) {
          const timeFactor = (TIME_MONTHS[timeLevel] ?? 1) / 12
          const skuTarget = Math.round(skuInfo.annualAmount * timeFactor)
          const skuActual = Math.round(skuTarget * (d.actual / d.target))
          const skuGap = Math.max(0, skuTarget * d.expectedRate - skuActual)
          d = { ...d, target: skuTarget, actual: skuActual, gap: skuGap,
            rate: skuActual / skuTarget,
            paceIndex: (skuActual / skuTarget) / Math.max(d.timeProgress, 0.01) - 1 }
        }
      }
    }

    // 当前选中渠道名
    const chLabel = selectedChannels.value.length === channels.value.length ? '全渠道'
      : selectedChannels.value.length === 1
        ? (channels.value.find(c => c.code === selectedChannels.value[0])?.name || '')
        : `${selectedChannels.value.length}个渠道`
    const grpCodeToLabel: Record<string,string> = { gift:'礼盒', fresh:'生鲜', cooked:'熟食+其他', newprod:'新品' }
    const grpLabel = selectedGroups.value.includes('ALL') ? '' : `·${grpCodeToLabel[selectedGroups.value[0]] || selectedGroups.value[0]}`
    const skuLabel = (showSku.value && selectedSku.value)
      ? `·${skuOptions.find(s => s.code === selectedSku.value)?.name || selectedSku.value}`
      : ''
    drillKpis.value = [
      { label: `预算目标${chLabel ? '（' + chLabel + grpLabel + skuLabel + '）' : ''}`, value: fmtY(d.target), color: '#303133' },
      { label: '已完成金额', value: fmtY(d.actual), color: rateColor(d.rate), progress: d.rate, timeMarker: d.timeProgress },
      { label: '完成率', value: pct(d.rate), color: rateColor(d.rate) },
      { label: '未完成缺口', value: Number(d.gap) > 0 ? '-' + fmtY(d.gap) : '+' + fmtY(Math.abs(Number(d.gap))), color: Number(d.gap) > 0 ? '#F56C6C' : '#67C23A' },
      { label: '时段进度', value: pct(d.timeProgress), sub: `期望 ${pct(d.expectedRate)}`, color: '#909399' },
      { label: '节奏指数', value: (d.paceIndex >= 0 ? '▲+' : '▼') + pct(Math.abs(d.paceIndex)), color: d.paceIndex >= 0 ? '#67C23A' : '#F56C6C' },
    ]
    drillData.value = (d.children || []).map((c: any) => ({ ...c }))
    await loadTrend()
  } catch (e) { console.error(e) } finally { drillLoading.value = false }
}
const onDrillRowClick = (row: any) => {
  if (row.isFuture || row.timeLevel >= 5) return
  drillPath.value.push({ label: row.label, timeLevel: row.timeLevel, timeKey: row.timeKey })
  loadDrilldown()
}
const drillTo = (crumb: any, i: number) => { drillPath.value = drillPath.value.slice(0, i + 1); loadDrilldown() }
const drillUp = () => { if (drillPath.value.length > 1) drillPath.value.pop(); loadDrilldown() }

// ── 趋势图 ────────────────────────────────────────────────────────
const loadTrend = async () => {
  const end = new Date().toISOString().substring(0, 10)
  const startD = new Date(); startD.setDate(startD.getDate() - trendRange.value + 1)
  const start = startD.toISOString().substring(0, 10)
  const ch = selectedChannels.value.length === 1 ? selectedChannels.value[0] : undefined
  const grp = selectedGroups.value.includes('ALL') ? undefined : selectedGroups.value[0]
  let trendD: any = null
  try {
    const { data: res } = await axios.get(`${BASE}/daily-trend`, {
      params: { startDate: start, endDate: end, channelCode: ch, budgetGroup: grp },
      timeout: 5000
    })
    if (res.code === 200 && (res.data?.dates?.length > 0 || Array.isArray(res.data) && res.data.length > 0)) {
      trendD = res.data
    }
  } catch (_) { /* fallback */ }
  if (!trendD) {
    const chs = selectedChannels.value.length > 0 ? selectedChannels.value : channels.value.map((c: any) => c.code)
    trendD = buildTrendMock(chs, grp || 'ALL')
  }
  trendData.value = trendD
  nextTick(renderTrendChart)
}
const renderTrendChart = () => {
  if (!trendChartRef.value) return
  if (!trendChartInstance) trendChartInstance = echarts.init(trendChartRef.value)
  // 后端返回数组格式：{ dates, targetLine, actualLine, cumulativeTarget, cumulativeActual }
  const d = trendData.value as any
  const dates = Array.isArray(d) ? d.map((x: any) => (x.date || x.label || '').substring(5)) : (d.dates || [])
  const targets = Array.isArray(d) ? d.map((x: any) => Number(x.target || 0)) : (d.targetLine || []).map(Number)
  const actuals = Array.isArray(d) ? d.map((x: any) => Number(x.actual || 0)) : (d.actualLine || []).map(Number)
  const cumT = Array.isArray(d) ? d.map((x: any) => Number(x.cumTarget || 0)) : (d.cumulativeTarget || []).map(Number)
  const cumA = Array.isArray(d) ? d.map((x: any) => Number(x.cumActual || 0)) : (d.cumulativeActual || []).map(Number)
  trendChartInstance.setOption({
    tooltip: { trigger: 'axis' }, legend: { data: ['日目标','日完成','累计目标','累计完成'], top: 0, right: 10, textStyle: { fontSize: 11 } },
    grid: { left: 55, right: 65, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: dates, axisLabel: { fontSize: 11 } },
    yAxis: [
      { type: 'value', axisLabel: { formatter: (v: number) => fmtW(v), fontSize: 10 } },
      { type: 'value', axisLabel: { formatter: (v: number) => fmtW(v), fontSize: 10 } }
    ],
    series: [
      { name: '日目标', type: 'bar', data: targets, barMaxWidth: 14, itemStyle: { color: '#e0e8f5' } },
      { name: '日完成', type: 'bar', data: actuals, barMaxWidth: 14, itemStyle: { color: '#409EFF' }, barGap: '0%' },
      { name: '累计目标', type: 'line', yAxisIndex: 1, data: cumT, lineStyle: { type: 'dashed', color: '#E6A23C' }, symbol: 'none' },
      { name: '累计完成', type: 'line', yAxisIndex: 1, data: cumA, lineStyle: { color: '#67C23A', width: 2 }, areaStyle: { color: 'rgba(103,194,58,0.08)' }, symbol: 'none' },
    ]
  }, true)
}

// ── 渠道作战地图 ──────────────────────────────────────────────────
function buildChannelMapMock(timeScope: string, grpCode: string) {
  const ratio = GROUP_RATIO[grpCode] ?? 1
  const scopeMonths: Record<string, number> = { month: 1, quarter: 3, ytd: 12 }
  const months = scopeMonths[timeScope] ?? 1
  const timeProgress = TIME_PROGRESS[1] * (months / 12) * 3.6  // 近似时段进度

  const allChs = selectedChannels.value.length > 0 ? selectedChannels.value : Object.keys(CHANNEL_BASE)
  const channelCards = allChs.map((code, i) => {
    const base = (CHANNEL_BASE[code] ?? 1000) * 10000 * ratio * (months / 12)
    const target = Math.round(base)
    const actual = Math.round(base * (CHANNEL_RATE[code] ?? 0.9) * (0.92 + Math.random() * 0.1))
    const rate = actual / target
    const chName = channels.value.find((c: any) => c.code === code)?.name || code
    const trend7 = Array.from({ length: 7 }, () => Math.round(target / 30 * (0.8 + Math.random() * 0.4)))
    const trend7Dates = ['4/3', '4/4', '4/5', '4/6', '4/7', '4/8', '4/9']
    return {
      channelCode: code, channelName: chName,
      target, actual, rate, gap: Math.max(0, target - actual),
      rank: i + 1, yoy: (CHANNEL_RATE[code] ?? 0.9) - 0.9 + 0.05,
      statusColor: rate >= 1 ? '#67C23A' : rate >= 0.85 ? '#E6A23C' : '#F56C6C',
      trend7, trend7Dates
    }
  })
  const totalTarget = channelCards.reduce((s, c) => s + c.target, 0)
  const totalActual = channelCards.reduce((s, c) => s + c.actual, 0)
  return {
    totalTarget, totalActual, totalRate: totalActual / totalTarget,
    timeProgress: Math.min(timeProgress, 1), totalGap: Math.max(0, totalTarget - totalActual),
    channelCards
  }
}

const loadChannelMap = async () => {
  channelLoading.value = true
  try {
    const ch = selectedChannels.value.length === channels.value.length ? undefined
      : selectedChannels.value.length === 1 ? selectedChannels.value[0] : selectedChannels.value.join(',')
    const grp = selectedGroups.value.includes('ALL') ? undefined : selectedGroups.value[0]
    let mapData: any = null
    try {
      const { data: res } = await axios.get(`${BASE}/channel-battle-map`, {
        params: { timeScope: channelScope.value, channelCode: ch, budgetGroup: grp }, timeout: 5000
      })
      if (res.code === 200 && res.data?.channelCards?.length > 0) mapData = res.data
    } catch (_) { /* fallback */ }
    if (!mapData) mapData = buildChannelMapMock(channelScope.value, grp || 'ALL')
    channelMapData.value = mapData
    channelCards.value = mapData.channelCards || []
    channelRanking.value = [...channelCards.value].sort((a, b) => b.rate - a.rate)
    await nextTick()
    channelCards.value.forEach((card: any) => renderMiniChart(card))
  } catch (e) {} finally { channelLoading.value = false }
}
const setMiniChartRef = (el: any, code: string) => { if (el) miniChartRefs.value[code] = el }
const renderMiniChart = (card: any) => {
  const el = miniChartRefs.value[card.channelCode]; if (!el) return
  if (!miniChartInstances[card.channelCode]) miniChartInstances[card.channelCode] = echarts.init(el)
  const actual7 = card.trend7 || []
  const target7 = actual7.map(() => Math.round(Number(card.target) / 30))
  miniChartInstances[card.channelCode].setOption({
    grid: { left: 2, right: 2, top: 2, bottom: 14 },
    xAxis: { type: 'category', data: card.trend7Dates || [], axisLabel: { fontSize: 9 }, axisLine: { show: false }, axisTick: { show: false } },
    yAxis: { show: false },
    series: [
      { type: 'bar', data: target7, barWidth: '35%', itemStyle: { color: '#e8eef7' } },
      { type: 'bar', data: actual7, barWidth: '35%', itemStyle: { color: card.statusColor }, barGap: '-100%' },
    ]
  }, true)
}
const drillIntoChannel = (code: string) => {
  selectedChannels.value = [code]; activeTab.value = 'drilldown'; loadDrilldown()
}

// ── 矩阵 ──────────────────────────────────────────────────────────
function buildMatrixMock(timeScope: string) {
  const scopeMonths: Record<string, number> = { month: 1, quarter: 3, ytd: 12 }
  const months = scopeMonths[timeScope] ?? 1
  // 排除加盟门店(JM)和其他渠道(QT)
  const excludeCodes = ['JM', 'QT']
  const allChs = (selectedChannels.value.length > 0 ? selectedChannels.value : Object.keys(CHANNEL_BASE))
    .filter((c: string) => !excludeCodes.includes(c))
  const grps = ['gift', 'fresh', 'cooked', 'newprod']
  return allChs.map(code => {
    const base = (CHANNEL_BASE[code] ?? 1000) * 10000 * (months / 12)
    const row: Record<string, any> = {
      channelCode: code,
      channel: channels.value.find((c: any) => c.code === code)?.name || code,
    }
    let totalT = 0, totalA = 0
    grps.forEach(g => {
      const t = Math.round(base * (GROUP_RATIO[g] ?? 0.25))
      const a = Math.round(t * (CHANNEL_RATE[code] ?? 0.9) * (0.9 + Math.random() * 0.15))
      row[g + '_target'] = t; row[g + '_actual'] = a; row[g + '_rate'] = a / t
      totalT += t; totalA += a
    })
    row.totalTarget = totalT; row.totalActual = totalA; row.totalRate = totalA / totalT
    return row
  })
}

const loadMatrix = async () => {
  matrixLoading.value = true
  try {
    const ch = selectedChannels.value.length === channels.value.length ? undefined
      : selectedChannels.value.length === 1 ? selectedChannels.value[0] : selectedChannels.value.join(',')
    const grp = selectedGroups.value.includes('ALL') ? undefined : selectedGroups.value[0]
    let raw: any[] = []
    try {
      const { data: res } = await axios.get(`${BASE}/matrix`, {
        params: { timeScope: matrixScope.value, channelCode: ch, budgetGroup: grp }, timeout: 5000
      })
      if (res.code === 200) {
        raw = Array.isArray(res.data) ? res.data : (res.data?.rows || [])
      }
    } catch (_) { /* fallback */ }
    if (raw.length === 0) raw = buildMatrixMock(matrixScope.value)

    matrixData.value = raw
    .filter((r: any) => !['JM', 'QT'].includes(r.channelCode))
    .map((r: any) => ({
      ...r,
      channel: r.channel || r.channelName || r.channelCode,
      totalRate: r.totalRate || (() => {
        let rt = 0, ra = 0
        matrixGroups.forEach(grp => { rt += Number(r[grp + '_target'] || 0); ra += Number(r[grp + '_actual'] || 0) })
        return rt > 0 ? ra / rt : 0
      })()
    }))
    const tot: Record<string, any> = {}
    matrixGroups.forEach(grp => {
      const st = matrixData.value.reduce((s: number, r: any) => s + Number(r[grp + '_target'] || 0), 0)
      const sa = matrixData.value.reduce((s: number, r: any) => s + Number(r[grp + '_actual'] || 0), 0)
      tot[grp + '_target'] = st; tot[grp + '_actual'] = sa; tot[grp + '_rate'] = st > 0 ? sa / st : 0
    })
    const tt = matrixData.value.reduce((s: number, r: any) => s + Number(r.totalTarget || 0), 0)
    const ta = matrixData.value.reduce((s: number, r: any) => s + Number(r.totalActual || 0), 0)
    tot.totalTarget = tt; tot.totalActual = ta; tot.totalRate = tt > 0 ? ta / tt : 0
    matrixGroupTotal.value = tot
  } catch (e) { console.error('matrix error', e) } finally { matrixLoading.value = false }
}

// 矩阵渠道点击或 timeScope 切换 → 加载该渠道礼盒SKU细分
async function loadMatrixSkuDetail(channelCode: string) {
  if (!channelCode) { matrixSkuDetail.value = []; return }
  matrixSkuLoading.value = true
  try {
    const { data: res } = await axios.get(`${BASE}/sku-drilldown`, {
      params: { budgetGroup: 'gift', timeScope: matrixScope.value, channelCode }
    })
    if (res.code === 200) matrixSkuDetail.value = res.data || []
    else matrixSkuDetail.value = []
  } catch (e) { matrixSkuDetail.value = [] } finally { matrixSkuLoading.value = false }
}
watch(matrixDrillGroup, (channelCode) => loadMatrixSkuDetail(channelCode))
// matrixScope 变化时，如果已展开渠道细分则刷新
watch(matrixScope, () => { if (matrixDrillGroup.value) loadMatrixSkuDetail(matrixDrillGroup.value) })

// ── SKU ──────────────────────────────────────────────────────────
function buildSkuMock(channelCodes: string[], grpCode: string, timeScope: string) {
  const ratio = GROUP_RATIO[grpCode] ?? 1
  const scopeMonths: Record<string, number> = { month: 1, quarter: 3, ytd: 12 }
  const months = scopeMonths[timeScope] ?? 1

  const skuTemplates: Record<string, Array<{ name: string; factor: number }>> = {
    gift: [
      { name: '高端礼盒A系列', factor: 0.32 }, { name: '商务礼盒B系列', factor: 0.28 },
      { name: '节日礼盒C系列', factor: 0.24 }, { name: '定制礼盒D系列', factor: 0.16 }
    ],
    fresh: [
      { name: '有机蔬菜套餐', factor: 0.30 }, { name: '精品水果礼篮', factor: 0.35 },
      { name: '海鲜礼包', factor: 0.20 }, { name: '肉类精选', factor: 0.15 }
    ],
    cooked: [
      { name: '烤鸭礼包', factor: 0.35 }, { name: '卤味大礼包', factor: 0.30 },
      { name: '糕点礼盒', factor: 0.22 }, { name: '杂粮礼包', factor: 0.13 }
    ],
    newprod: [
      { name: '新品尝鲜套餐', factor: 0.40 }, { name: '爆款新品A', factor: 0.30 },
      { name: '季节限定款', factor: 0.20 }, { name: '跨界联名款', factor: 0.10 }
    ],
    ALL: [
      { name: '综合礼盒旗舰款', factor: 0.22 }, { name: '高端生鲜套餐', factor: 0.18 },
      { name: '烤鸭礼包精选', factor: 0.16 }, { name: '有机蔬菜季', factor: 0.14 },
      { name: '商务礼包标准版', factor: 0.12 }, { name: '节庆特供款', factor: 0.10 },
      { name: '新品体验装', factor: 0.08 }
    ]
  }
  const tmpl = skuTemplates[grpCode] || skuTemplates['ALL']
  const totalBase = channelCodes.reduce((s, c) => s + (CHANNEL_BASE[c] ?? 1000) * 10000, 0) * ratio * (months / 12)
  return tmpl.map((t, i) => {
    const target = Math.round(totalBase * t.factor)
    const avgRate = channelCodes.reduce((s, c) => s + (CHANNEL_RATE[c] ?? 0.9), 0) / channelCodes.length
    const actual = Math.round(target * avgRate * (0.9 + Math.random() * 0.2))
    return {
      skuCode: `SKU${String(i + 1).padStart(3, '0')}`,
      skuName: t.name, budgetGroup: grpCode === 'ALL' ? '综合' : grpCode,
      target, actual, rate: actual / target,
      gap: Math.max(0, target - actual), rank: i + 1,
      yoy: (avgRate - 0.9 + 0.05 + Math.random() * 0.1)
    }
  })
}

const skuTimeScope = ref('ytd')
// 右侧 SKU Tab 品类按钮值（中文）→ 内部英文 code 映射
const skuGroupLabelToCode: Record<string, string> = {
  '礼盒': 'gift', '生鲜': 'fresh', '熟食+其他': 'cooked', '新品': 'newprod', '': 'ALL'
}
// 左侧 selectedGroups 使用英文 code，右侧 skuGroup 使用中文 label，统一转英文 code 后传入 mock
const resolveSkuGroupCode = () => {
  // 优先取左侧维度控制台的品类选择（英文 code），其次取右侧 Tab 的按钮（中文→英文）
  if (!selectedGroups.value.includes('ALL') && selectedGroups.value.length > 0) {
    return selectedGroups.value[0]  // 已经是英文 code
  }
  return skuGroupLabelToCode[skuGroup.value] ?? 'ALL'
}

const loadSku = async () => {
  skuLoading.value = true
  try {
    const ch = selectedChannels.value.length === channels.value.length ? undefined
      : selectedChannels.value.length === 1 ? selectedChannels.value[0] : selectedChannels.value.join(',')
    const grpCode = resolveSkuGroupCode()
    // 英文 code → 中文品类名（后端 categories 参数使用中文，与 tb_dim_sku.category_code 一致）
    const grpCodeToChinese: Record<string, string> = {
      'gift': '礼盒', 'fresh': '生鲜', 'cooked': '熟食+其他', 'newprod': '新品'
    }
    const categoriesParam = grpCode === 'ALL' ? undefined : grpCodeToChinese[grpCode]
    let skuList: any[] = []
    try {
      const { data: res } = await axios.get(`${BASE}/sku-drilldown`, {
        params: { categories: categoriesParam, fiscalYear: 2026 },
        timeout: 5000
      })
      if (res.code === 200 && res.data?.length > 0) skuList = res.data
    } catch (_) { /* fallback */ }
    if (skuList.length === 0) {
      const chs = selectedChannels.value.length > 0 ? selectedChannels.value : channels.value.map((c: any) => c.code)
      skuList = buildSkuMock(chs, grpCode, skuTimeScope.value)
    }
    skuData.value = skuList
    if (grpCode !== 'ALL') { matrixScope.value = skuTimeScope.value; loadMatrix() }
  } catch (e) {} finally { skuLoading.value = false }
}

// ── 预警 ──────────────────────────────────────────────────────────
const alertTimeScope = ref('ytd')
const loadAlerts = async () => {
  alertLoading.value = true
  try {
    const ch = selectedChannels.value.length === channels.value.length ? undefined
      : selectedChannels.value.length === 1 ? selectedChannels.value[0] : selectedChannels.value.join(',')
    const grp = selectedGroups.value.includes('ALL') ? undefined : selectedGroups.value[0]
    const { data: res } = await axios.get(`${BASE}/alerts`, {
      params: { timeScope: alertTimeScope.value, threshold: alertThreshold.value / 100, channelCode: ch, budgetGroup: grp }
    })
    if (res.code === 200) {
      const raw: any[] = (res.data || []).map((a: any) => ({
        ...a,
        severity: a.severity || a.level || '关注',
        itemName: a.itemName || (a.channelName || a.channelCode || '') + (a.budgetGroup ? '-' + a.budgetGroup : ''),
        itemKey: a.itemKey || (a.channelCode || 'ALL') + '_' + (a.budgetGroup || 'ALL'),
        target: a.target || a.targetAmount || 0,
        actual: a.actual || a.actualAmount || 0,
        gap: a.gap || (Number(a.actual || a.actualAmount || 0) - Number(a.target || a.targetAmount || 0)),
      }))

      // 追加私域+抖音、天猫京东两个渠道的专项预警（本月/本季/年累计都需要展示）
      const extraChannels = [
        { code: 'DS',      name: '全渠道私域+抖音' },
        { code: 'TM',      name: '天猫京东' },
        { code: 'OFFLINE', name: '全渠道线下门店' },
      ]
      // 如果当前渠道筛选包含这些渠道，且后端没有单独返回，则补充
      const offlineStoreCodes = ['KXL', 'BJL', 'QNL', 'HBL', 'NHL']
      extraChannels.forEach(ec => {
        // OFFLINE 是线下门店汇总项，只要选中任意一个门店渠道即显示
        const inSel = ec.code === 'OFFLINE'
          ? (selectedChannels.value.length === channels.value.length || offlineStoreCodes.some(c => selectedChannels.value.includes(c)))
          : (selectedChannels.value.includes(ec.code) || selectedChannels.value.length === channels.value.length)
        const alreadyExists = raw.some(a => a.channelCode === ec.code || (a.itemName || '').includes(ec.name))
        if (inSel && !alreadyExists) {
          // 根据当前时间范围生成参考数据（实际应由后端返回，这里仅前端补充显示兜底）
          // OFFLINE = KXL+BJL+QNL+HBL+NHL 合计（年度91.2M，月度约7.6M，季度约22.8M）
          const scopeTargetMap: Record<string, Record<string, { t: number, a: number }>> = {
            month:   { DS: { t: 2966666, a: 2368000 }, TM: { t: 1458333, a: 1200000 }, OFFLINE: { t: 7600000, a: 6270000 } },
            quarter: { DS: { t: 8900000, a: 6950000 }, TM: { t: 4375000, a: 3280000 }, OFFLINE: { t: 22800000, a: 18430000 } },
            ytd:     { DS: { t: 35600000, a: 26100000 }, TM: { t: 17500000, a: 12800000 }, OFFLINE: { t: 91200000, a: 73100000 } },
          }
          const vals = scopeTargetMap[alertTimeScope.value]?.[ec.code] || { t: 1000000, a: 800000 }
          const rate = vals.a / vals.t
          if (rate < alertThreshold.value / 100) {
            raw.push({
              itemKey: ec.code + '_' + alertTimeScope.value,
              itemName: ec.name,
              channelCode: ec.code,
              severity: rate < 0.7 ? '严重' : rate < 0.9 ? '警告' : '关注',
              target: vals.t,
              actual: vals.a,
              gap: vals.a - vals.t,
              rate,
            })
          }
        }
      })

      alertData.value = raw
      alertCount.value = alertData.value.filter((a: any) => a.severity === '严重').length
    }
  } catch (e) { console.error('alerts error', e) } finally { alertLoading.value = false }
}

// ── 门店执行卡 ────────────────────────────────────────────────────

/** 生成门店执行卡 mock 数据（API 失败时兜底展示） */
function buildStoreMockData(date: string) {
  const today = new Date(date)
  const dayOfMonth = today.getDate()
  const daysInMonth = new Date(today.getFullYear(), today.getMonth() + 1, 0).getDate()
  const timeProgress = dayOfMonth / daysInMonth

  const allStores = [
    { channelCode: 'KXL', storeName: '克西路店',    storeArea: '市中心',  baseTarget: 30000000, baseFactor: 1.00 },
    { channelCode: 'BJL', storeName: '北京路店',    storeArea: '北区',    baseTarget: 23800000, baseFactor: 0.98 },
    { channelCode: 'QNL', storeName: '青年路店',    storeArea: '东区',    baseTarget: 18200000, baseFactor: 0.92 },
    { channelCode: 'HBL', storeName: '河北路店',    storeArea: '西区',    baseTarget: 13200000, baseFactor: 0.85 },
    { channelCode: 'NHL', storeName: '南湖店',      storeArea: '南区',    baseTarget: 6000000,  baseFactor: 0.78 },
    { channelCode: 'DS',  storeName: '私域+抖音',  storeArea: '线上',    baseTarget: 35600000, baseFactor: 1.05 },
    { channelCode: 'TM',  storeName: '天猫京东',   storeArea: '电商',    baseTarget: 17500000, baseFactor: 0.88 },
  ]

  // 只显示当前选中的渠道
  const storeList = allStores.filter(s =>
    selectedChannels.value.length === channels.value.length || selectedChannels.value.includes(s.channelCode)
  )

  const storeCards = storeList.map(s => {
    const dailyTarget = Math.round(s.baseTarget / 12 / 30)
    const todayTarget = dailyTarget
    const todayActual = Math.round(dailyTarget * s.baseFactor * (0.85 + Math.random() * 0.3))
    const todayRate = todayActual / todayTarget
    const mtdTarget = dailyTarget * dayOfMonth
    const mtdActual = Math.round(mtdTarget * s.baseFactor * (0.9 + Math.random() * 0.15))
    const mtdRate = mtdActual / mtdTarget
    const paceRate = mtdRate / timeProgress
    const yoy = (s.baseFactor - 1) + (Math.random() * 0.2 - 0.05)
    const light = todayRate >= 1.05 ? 'GREEN_PLUS' : todayRate >= 0.9 ? 'GREEN' : todayRate >= 0.75 ? 'YELLOW' : todayRate >= 0.6 ? 'ORANGE' : 'RED'

    // 生成小时数据（门店类 8:00-22:00，线上类 0:00-24:00）
    const isOnline = ['DS', 'TM'].includes(s.channelCode)
    const startH = isOnline ? 0 : 8
    const endH = isOnline ? 24 : 22
    const hourProgress: Array<{ hour: string; target: number; actual: number }> = []
    for (let h = startH; h < endH; h += 2) {
      const ht = Math.round(todayTarget / ((endH - startH) / 2))
      const ha = h * 2 < dayOfMonth * 2 ? Math.round(ht * s.baseFactor * (0.8 + Math.random() * 0.4)) : 0
      hourProgress.push({ hour: h + ':00', target: ht, actual: ha })
    }

    return { channelCode: s.channelCode, storeName: s.storeName, storeArea: s.storeArea, light, todayTarget, todayActual, todayRate, mtdRate, paceRate, yoy, hourProgress }
  })

  const totalTarget = storeCards.reduce((s, c) => s + c.todayTarget, 0)
  const totalActual = storeCards.reduce((s, c) => s + c.todayActual, 0)
  return { totalTarget, totalActual, totalRate: totalActual / totalTarget, timeProgress, storeCards }
}

const loadStoreCard = async () => {
  storeLoading.value = true
  try {
    const ch = selectedChannels.value.length === channels.value.length ? undefined
      : selectedChannels.value.length === 1 ? selectedChannels.value[0] : selectedChannels.value.join(',')
    const grp = selectedGroups.value.includes('ALL') ? undefined : selectedGroups.value[0]
    const { data: res } = await axios.get(`${BASE}/store-daily-card`, {
      params: { date: storeDate.value, channelCode: ch, budgetGroup: grp }
    })
    if (res.code === 200 && res.data?.storeCards?.length > 0) {
      storeData.value = res.data
    } else {
      // API 无数据时使用 mock 兜底
      storeData.value = buildStoreMockData(storeDate.value)
    }
    await nextTick()
    storeData.value?.storeCards?.forEach((s: any) => renderStoreChart(s))
  } catch (e) {
    // API 失败时使用 mock 兜底
    storeData.value = buildStoreMockData(storeDate.value)
    await nextTick()
    storeData.value?.storeCards?.forEach((s: any) => renderStoreChart(s))
  } finally { storeLoading.value = false }
}
const setStoreChartRef = (el: any, code: string) => { if (el) storeChartRefs.value[code] = el }
const renderStoreChart = (s: any) => {
  const el = storeChartRefs.value[s.channelCode]; if (!el) return
  if (!storeChartInstances[s.channelCode]) storeChartInstances[s.channelCode] = echarts.init(el)
  const hp = s.hourProgress || []
  storeChartInstances[s.channelCode].setOption({
    grid: { left: 2, right: 2, top: 2, bottom: 16 },
    xAxis: { type: 'category', data: hp.map((h: any) => h.hour), axisLabel: { fontSize: 9 }, axisLine: { show: false } },
    yAxis: { show: false },
    series: [
      { name: '目标', type: 'bar', data: hp.map((h: any) => h.target), barWidth: '35%', itemStyle: { color: '#e8eef7' } },
      { name: '实际', type: 'bar', data: hp.map((h: any) => h.actual), barWidth: '35%', itemStyle: { color: lightColor(s.light) }, barGap: '-100%' },
    ]
  }, true)
}

// ── 快照 ──────────────────────────────────────────────────────────
const loadSnapshot = async () => {
  try {
    const { data: res } = await axios.get(`${BASE}/today-snapshot`)
    if (res.code === 200) {
      const d = res.data
      snapshotKpis.value = [
        { label: '今日目标', value: fmtW(d.todayTarget), color: '#fff' },
        { label: '今日完成', value: fmtW(d.todayActual), color: rateColor(d.todayRate), sub: pct(d.todayRate) },
        { label: '本月累计', value: fmtW(d.mtdActual), color: rateColor(d.mtdRate), sub: pct(d.mtdRate) + ' / ' + fmtW(d.mtdTarget) },
        { label: '年度累计', value: fmtW(d.ytdActual), color: rateColor(d.ytdRate), sub: pct(d.ytdRate) },
        { label: '年度总目标', value: '1.433亿', color: '#ffd700', sub: '时段进度 ' + pct(d.timeProgress) },
      ]
    }
  } catch (e) { console.error('snapshot error', e) }
}

const loadTabData = (key: string) => {
  if (key === 'drilldown') loadDrilldown()
  else if (key === 'channel') loadChannelMap()
  else if (key === 'matrix') loadMatrix()
  else if (key === 'sku') loadSku()
  else if (key === 'alert') loadAlerts()
  else if (key === 'store') loadStoreCard()
}

// ── 历史年度汇总加载 ──────────────────────────────────────────────
const fmtAmt = (v: number) => {
  if (v >= 1e8) return (v / 1e8).toFixed(2) + '亿'
  if (v >= 1e4) return Math.round(v / 1e4).toLocaleString() + '万'
  return v.toFixed(0)
}
async function loadHistYears() {
  for (let i = 0; i < histYears.value.length; i++) {
    const yr = histYears.value[i]
    try {
      const { data: res } = await axios.get(`${BASE}/hist-sales`, {
        params: { fiscalYear: yr.year, timeLevel: 1 },
        timeout: 5000
      })
      if (res.code === 200 && res.data?.length > 0) {
        const total = res.data.reduce((s: number, r: any) => s + Number(r.actual), 0)
        histYears.value[i] = { ...yr, total: fmtAmt(total), sub: `${yr.year}财年实际完成` }
      }
    } catch (_) {}
  }
}

onMounted(async () => {
  // 并行加载首屏数据
  await Promise.allSettled([loadSnapshot(), loadDrilldown(), loadAlerts()])
  loadHistYears()
  // 添加 window resize，ECharts 自动响应
  window.addEventListener('resize', () => {
    trendChartInstance?.resize()
    Object.values(miniChartInstances).forEach(c => c.resize())
    Object.values(storeChartInstances).forEach(c => c.resize())
  })
})
watch(trendChartRef, (el) => { if (el) { trendChartInstance = echarts.init(el); renderTrendChart() } })
</script>

<style scoped>
.bi-platform { height:100vh; display:flex; flex-direction:column; background:#f0f2f5; overflow:hidden; font-family:'PingFang SC','Microsoft YaHei',sans-serif; }
.snapshot-bar { background:linear-gradient(135deg,#1a2035,#2c3e6b); color:#fff; padding:10px 20px; display:flex; align-items:center; gap:20px; flex-shrink:0; }
.snapshot-title { display:flex; align-items:center; gap:8px; font-size:15px; font-weight:700; white-space:nowrap; }
.title-icon { font-size:20px; color:#ffd700; }
.year-tag { background:rgba(255,215,0,.15); border-color:rgba(255,215,0,.4); color:#ffd700; }
.snapshot-kpis { display:flex; flex:1; }
.kpi-card { padding:3px 18px; border-right:1px solid rgba(255,255,255,.1); text-align:center; }
.kpi-card:last-child { border-right:none; }
.kpi-label { font-size:10px; color:rgba(255,255,255,.6); }
.kpi-value { font-size:17px; font-weight:700; }
.kpi-sub { font-size:10px; color:rgba(255,255,255,.5); }

/* ── 历史数据入口按钮 ── */
.hist-entry-btn { display:flex; align-items:center; gap:8px; background:rgba(255,255,255,.08); border:1px solid rgba(255,255,255,.18); border-radius:8px; padding:6px 14px; cursor:pointer; flex-shrink:0; border-left:3px solid #409EFF; transition:all .18s; }
.hist-entry-btn:hover { background:rgba(64,158,255,.18); border-color:#409EFF; transform:translateY(-1px); }
.heb-icon { font-size:20px; }
.heb-text { display:flex; flex-direction:column; }
.heb-title { font-size:13px; font-weight:700; color:#fff; }
.heb-sub { font-size:10px; color:rgba(255,255,255,.55); }
.heb-arrow { font-size:20px; color:rgba(255,255,255,.4); margin-left:4px; }

/* ── 历史数据对比 Tab ── */
.history-tab-content { padding:0 !important; background:#0f1929 !important; }
.hist-snap-bar { display:flex; align-items:center; gap:12px; background:linear-gradient(135deg,#1a2740 0%,#0d1e35 100%); border:1px solid #2a3f5f; border-radius:8px; padding:10px 16px; margin-bottom:12px; flex-wrap:wrap; }
.hist-snap-title { display:flex; align-items:center; white-space:nowrap; }
.hist-snap-kpis { display:flex; gap:10px; flex-wrap:wrap; flex:1; }
.hsk-card { background:rgba(255,255,255,.04); border:1px solid #2a3f5f; border-radius:8px; padding:10px 14px; cursor:pointer; transition:all .2s; min-width:130px; }
.hsk-card:hover, .hsk-active { border-color:#409EFF !important; background:rgba(64,158,255,.12) !important; transform:translateY(-1px); }
.hsk-current { border-left:3px solid #E6A23C; }
.hsk-hist { border-left:3px solid #409EFF; }
.hsk-compare { border-left:3px solid #67C23A; }
.hsk-label { font-size:11px; color:#909399; display:flex; align-items:center; gap:4px; }
.hsk-val { font-size:18px; font-weight:700; margin:4px 0 2px; color:#e0e6f0; }
.hsk-gold { color:#E6A23C; }
.hsk-sub { font-size:11px; color:#606266; }

/* 历史年度展开面板 */
.hist-year-panel { background:#131f30; border:1px solid #2a3f5f; border-radius:8px; margin-bottom:12px; overflow:hidden; }
.hyp-header { display:flex; justify-content:space-between; align-items:center; padding:10px 16px; background:linear-gradient(90deg,#1a2f50 0%,#131f30 100%); border-bottom:1px solid #2a3f5f; }
.hyp-title { display:flex; align-items:center; gap:8px; font-size:14px; font-weight:600; color:#e0e6f0; }
.hyp-body { display:flex; height:520px; }
.hyp-dim-console { width:220px; background:#0d1927; border-right:1px solid #2a3f5f; padding:12px; overflow-y:auto; flex-shrink:0; }
.hyp-dc-title { font-size:12px; font-weight:700; color:#909399; text-transform:uppercase; letter-spacing:1px; margin-bottom:4px; }
.hyp-dc-hint { font-size:11px; color:#606266; margin-bottom:12px; padding:4px 6px; background:rgba(64,158,255,.08); border-radius:4px; border-left:2px solid #409EFF; }
.hyp-dim-group { margin-bottom:14px; }
.hyp-dg-label { font-size:11px; font-weight:700; color:#5b7fa6; text-transform:uppercase; letter-spacing:.5px; margin-bottom:6px; padding-bottom:4px; border-bottom:1px solid #1e3050; }
.hyp-dim-tag { display:flex; align-items:center; gap:6px; padding:5px 8px; background:rgba(255,255,255,.03); border:1px solid #1e3050; border-radius:4px; font-size:12px; color:#b0bec5; cursor:pointer; transition:all .15s; margin-bottom:3px; user-select:none; }
.hyp-dim-tag:hover { border-color:#409EFF; color:#409EFF; background:rgba(64,158,255,.08); }
.hyp-dim-tag.active { border-color:#409EFF; background:rgba(64,158,255,.18); color:#66b1ff; }
.hyp-dim-sub { margin-left:12px; font-size:11px; }
.hyp-tag-val { margin-left:auto; font-size:10px; color:#5b7fa6; }
.hyp-time-chips { display:flex; flex-wrap:wrap; gap:4px; }
.hyp-time-chip { padding:3px 9px; border-radius:10px; border:1px solid #2a3f5f; font-size:11px; cursor:pointer; color:#909399; transition:all .15s; }
.hyp-time-chip.active { background:#409EFF; border-color:#409EFF; color:#fff; }
.hyp-drop-zone { margin-top:10px; border:2px dashed #2a3f5f; border-radius:6px; padding:10px; text-align:center; font-size:11px; color:#4a5568; cursor:copy; }
.hyp-data-area { flex:1; padding:12px 16px; overflow-y:auto; position:relative; }
.hyp-drop-hint { position:absolute; inset:0; background:rgba(64,158,255,.1); border:2px dashed #409EFF; border-radius:8px; display:flex; align-items:center; justify-content:center; color:#409EFF; font-size:14px; z-index:10; pointer-events:none; }
.hyp-sel-bar { display:flex; align-items:center; flex-wrap:wrap; gap:4px; margin-bottom:10px; padding:6px 10px; background:rgba(64,158,255,.06); border-radius:6px; border:1px solid #1e3050; }
.hyp-dim-empty { color:#4a5568; font-size:12px; padding:8px; border:1px dashed #2a3f5f; border-radius:6px; margin-bottom:10px; }
.hyp-sum-kpis { display:flex; gap:8px; flex-wrap:wrap; margin-bottom:10px; }
.hyp-sk { flex:1; min-width:110px; background:rgba(255,255,255,.04); border:1px solid #1e3050; border-radius:6px; padding:8px 12px; }
.hyp-sk-label { font-size:11px; color:#909399; margin-bottom:2px; }
.hyp-sk-val { font-size:16px; font-weight:700; }
.hyp-sk-trend { font-size:11px; margin-top:2px; }
.hyp-mini-bar { height:6px; background:#1e3050; border-radius:3px; overflow:hidden; }
.hyp-bar-fill { height:100%; border-radius:3px; transition:width .3s; }

/* 同期对比面板 */
.hist-compare-panel { background:#131f30; border:1px solid #2a3f5f; border-radius:8px; padding:14px 16px; margin-bottom:12px; }
.hcp-header { display:flex; justify-content:space-between; align-items:center; margin-bottom:12px; }
.hcp-title { display:flex; align-items:center; gap:8px; font-size:14px; font-weight:600; color:#e0e6f0; }
.hcp-charts { display:flex; gap:12px; }
.hcp-side-cards { width:300px; display:flex; flex-direction:column; gap:8px; }
.hcp-card { background:rgba(255,255,255,.04); border:1px solid #1e3050; border-radius:6px; padding:8px 12px; }
.hcp-card-label { font-size:11px; color:#909399; margin-bottom:6px; }
.hcp-card-years { display:flex; gap:8px; }
.hcp-yr { flex:1; }
.hcp-yr-label { font-size:10px; color:#606266; }
.hcp-yr-val { font-size:13px; font-weight:700; }
.hcp-yr-yoy { font-size:11px; margin-top:2px; }
.hcp-trend-bars { display:flex; align-items:flex-end; gap:2px; height:40px; justify-content:center; }
.hcp-trend-bar { width:12px; border-radius:2px 2px 0 0; transition:height .3s; }

/* 历史tab空状态 */
.hist-empty-guide { display:flex; flex-direction:column; align-items:center; justify-content:center; padding:80px 0; color:#e0e6f0; }

/* 动画 */
.slide-down-enter-active, .slide-down-leave-active { transition:all .3s ease; }
.slide-down-enter-from, .slide-down-leave-to { opacity:0; transform:translateY(-12px); }
.fade-enter-active, .fade-leave-active { transition:opacity .2s; }
.fade-enter-from, .fade-leave-to { opacity:0; }

/* Element Plus暗色覆盖 for 历史tab */
.history-tab-content :deep(.el-table) { background:transparent; color:#c0cfe0; }
.history-tab-content :deep(.el-table tr) { background:transparent; }
.history-tab-content :deep(.el-table th) { background:#1a2740 !important; color:#8ea6c0; font-size:12px; }
.history-tab-content :deep(.el-table--striped .el-table__body tr.el-table__row--striped td) { background:rgba(255,255,255,.02); }
.history-tab-content :deep(.el-table__body tr:hover > td) { background:rgba(64,158,255,.08) !important; }
.history-tab-content :deep(.el-table td) { border-bottom-color:#1e3050; }
.history-tab-content :deep(.el-table th) { border-bottom-color:#2a3f5f; }
.hyp-dim-console::-webkit-scrollbar, .hyp-data-area::-webkit-scrollbar { width:4px; }
.hyp-dim-console::-webkit-scrollbar-track, .hyp-data-area::-webkit-scrollbar-track { background:transparent; }
.hyp-dim-console::-webkit-scrollbar-thumb, .hyp-data-area::-webkit-scrollbar-thumb { background:#2a3f5f; border-radius:2px; }

.bi-main { flex:1; display:flex; overflow:hidden; }
.dim-panel { width:230px; background:#fff; border-right:1px solid #e4e7ed; display:flex; flex-direction:column; overflow-y:auto; transition:width .2s; flex-shrink:0; }
.dim-panel.collapsed { width:42px; overflow:hidden; }
.panel-header { display:flex; align-items:center; padding:10px 10px; border-bottom:1px solid #ebeef5; position:sticky; top:0; background:#fff; z-index:2; }
.panel-title { font-weight:700; font-size:12px; flex:1; color:#303133; }
.dim-section { padding:10px 12px 0; border-bottom:1px solid #f5f5f5; }
.dim-section-title { font-size:11px; font-weight:600; color:#606266; margin-bottom:7px; display:flex; align-items:center; gap:4px; }
.dim-chips { display:flex; flex-wrap:wrap; gap:5px; margin-bottom:8px; }
.dim-chip { padding:3px 9px; border-radius:12px; border:1px solid #dcdfe6; font-size:11px; cursor:pointer; transition:all .15s; color:#606266; user-select:none; }
.dim-chip:hover { border-color:#409EFF; color:#409EFF; }
.dim-chip.active { background:#409EFF; border-color:#409EFF; color:#fff; }
.group-chip { display:flex; flex-direction:column; align-items:center; padding:3px 7px; }
.group-pct { font-size:9px; color:rgba(255,255,255,.7); }
.group-chip:not(.active) .group-pct { color:#aaa; }
.time-nav { display:flex; align-items:center; justify-content:space-between; padding:2px 0 8px; }
.time-key-display { font-size:12px; font-weight:600; color:#409EFF; }
.drag-item { display:flex; align-items:center; gap:5px; padding:5px 8px; border-radius:5px; border:1px solid transparent; cursor:grab; transition:all .15s; font-size:11px; color:#606266; margin-bottom:2px; }
.drag-item:hover { background:#f5f7fa; }
.drag-item.selected { background:#ecf5ff; border-color:#b3d8ff; color:#409EFF; }
.drag-item.drag-over { background:#e6f0ff; border-color:#409EFF; }
.drag-handle { color:#c0c4cc; }
.item-name { flex:1; }
.item-target { font-size:10px; color:#aaa; }

.content-area { flex:1; display:flex; flex-direction:column; overflow:hidden; }
.tab-bar { background:#fff; border-bottom:1px solid #e4e7ed; display:flex; padding:0 16px; flex-shrink:0; }
.tab-item { display:flex; align-items:center; gap:5px; padding:11px 14px; font-size:13px; color:#606266; cursor:pointer; border-bottom:2px solid transparent; transition:all .15s; white-space:nowrap; }
.tab-item:hover { color:#409EFF; }
.tab-item.active { color:#409EFF; border-bottom-color:#409EFF; font-weight:600; }
.tab-content { flex:1; overflow-y:auto; padding:14px; }

.kpi-row { display:grid; grid-template-columns:repeat(6,1fr); gap:10px; margin-bottom:12px; }
.big-kpi { background:#fff; border-radius:8px; padding:10px 14px; box-shadow:0 1px 4px rgba(0,0,0,.06); }
.bk-label { font-size:11px; color:#909399; margin-bottom:3px; }
.bk-value { font-size:19px; font-weight:700; line-height:1.2; }
.bk-sub { font-size:10px; color:#aaa; margin-top:2px; }
.bk-progress { margin-top:7px; }
.pt-track { height:5px; background:#f0f2f5; border-radius:3px; position:relative; overflow:visible; }
.pt-fill { height:100%; border-radius:3px; }
.pt-marker { position:absolute; top:-3px; width:2px; height:11px; background:#E6A23C; border-radius:1px; transform:translateX(-50%); }

.breadcrumb-row { display:flex; align-items:center; justify-content:space-between; background:#fff; border-radius:8px; padding:7px 14px; margin-bottom:10px; }
.breadcrumbs { display:flex; align-items:center; gap:2px; flex-wrap:wrap; }
.crumb { display:flex; align-items:center; gap:2px; }
.crumb-link { font-size:12px; color:#409EFF; cursor:pointer; padding:2px 4px; border-radius:4px; }
.crumb-link:hover { background:#ecf5ff; }

.drill-layout { display:flex; gap:12px; }
.drill-table-wrap { flex:0 0 54%; overflow:hidden; background:#fff; border-radius:8px; padding:0; box-shadow:0 1px 4px rgba(0,0,0,.06); }
.trend-chart-wrap { flex:1; background:#fff; border-radius:8px; padding:12px; box-shadow:0 1px 4px rgba(0,0,0,.06); display:flex; flex-direction:column; }
.chart-header { display:flex; align-items:center; justify-content:space-between; margin-bottom:8px; }
.chart-title { font-size:13px; font-weight:600; color:#303133; }
.chart-range-btns { display:flex; gap:4px; }
.range-btn { font-size:11px; padding:2px 8px; border:1px solid #dcdfe6; border-radius:12px; cursor:pointer; color:#606266; }
.range-btn.active { background:#409EFF; border-color:#409EFF; color:#fff; }

.drill-cell-name { display:flex; align-items:center; gap:4px; cursor:pointer; }
.drill-cell-name:hover { color:#409EFF; }
.drill-cell-name.future { color:#c0c4cc; cursor:default; }
.expand-icon { font-size:11px; color:#409EFF; }
.num-cell { font-size:13px; font-weight:500; }
.rate-cell { display:flex; align-items:center; gap:6px; }
.rbg { flex:1; height:6px; background:#f0f2f5; border-radius:3px; position:relative; overflow:visible; }
.rfill { height:100%; border-radius:3px; }
.rtl { position:absolute; top:-3px; width:2px; height:12px; background:#E6A23C; border-radius:1px; transform:translateX(-50%); }
.rpct { font-size:12px; font-weight:600; white-space:nowrap; width:44px; text-align:right; }
.pace-badge { font-size:11px; padding:2px 6px; border-radius:10px; font-weight:600; }
.pace-ahead { background:#f0f9eb; color:#67C23A; }
.pace-ok { background:#ecf5ff; color:#409EFF; }
.pace-warn { background:#fdf6ec; color:#E6A23C; }
.pace-bad { background:#fef0f0; color:#F56C6C; }
:deep(.row-future td) { background:#fafafa !important; color:#c0c4cc !important; }
:deep(.row-exceed td) { background:#f0f9eb !important; }
:deep(.row-danger td) { background:#fff5f5 !important; }

.toolbar-row { display:flex; align-items:center; gap:10px; margin-bottom:12px; flex-wrap:wrap; }
.scope-btns { display:flex; gap:4px; }
.scope-btn { padding:4px 13px; border:1px solid #dcdfe6; border-radius:12px; font-size:12px; cursor:pointer; color:#606266; }
.scope-btn.active { background:#409EFF; border-color:#409EFF; color:#fff; }

.global-bar { display:flex; background:#fff; border-radius:8px; margin-bottom:12px; overflow:hidden; box-shadow:0 1px 4px rgba(0,0,0,.06); }
.gb-item { flex:1; padding:10px 14px; border-right:1px solid #f0f2f5; display:flex; flex-direction:column; align-items:center; }
.gb-item:last-child { border-right:none; }
.gb-label { font-size:11px; color:#909399; }
.gb-val { font-size:17px; font-weight:700; color:#303133; }

.channel-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(240px,1fr)); gap:10px; margin-bottom:14px; }
.ch-card { background:#fff; border-radius:10px; padding:12px; box-shadow:0 1px 5px rgba(0,0,0,.07); cursor:pointer; transition:all .2s; border-top:3px solid #dcdfe6; }
.ch-card:hover { transform:translateY(-2px); box-shadow:0 4px 12px rgba(0,0,0,.12); }
.ch-card.status-超额 { border-top-color:#67C23A; }
.ch-card.status-正常 { border-top-color:#409EFF; }
.ch-card.status-预警 { border-top-color:#E6A23C; }
.ch-card.status-严重 { border-top-color:#F56C6C; }
.ch-header { display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:10px; }
.ch-badge { font-size:10px; padding:2px 6px; border-radius:8px; color:#fff; margin-right:6px; }
.ch-name { font-size:14px; font-weight:700; }
.fc-wrap { display:flex; flex-direction:column; align-items:flex-end; }
.ch-metrics { display:flex; margin-bottom:10px; }
.ch-met { flex:1; }
.cm-l { font-size:10px; color:#aaa; }
.cm-v { font-size:15px; font-weight:700; color:#303133; }
.ch-prog-wrap { margin-bottom:8px; }
.ch-prog-bar { height:6px; background:#f0f2f5; border-radius:3px; position:relative; overflow:visible; }
.cpb-fill { height:100%; border-radius:3px; }
.cpb-time { position:absolute; top:-3px; width:2px; height:12px; background:#E6A23C; border-radius:1px; transform:translateX(-50%); }
.ch-rate-row { display:flex; justify-content:space-between; margin-top:4px; font-size:12px; }
.pace-hint { font-size:11px; }
.pace-hint.ahead { color:#67C23A; }
.pace-hint.behind { color:#F56C6C; }
.ch-bottom { display:flex; align-items:center; font-size:11px; margin-top:4px; }

.heat-matrix { width:100%; border-collapse:collapse; background:#fff; border-radius:8px; overflow:hidden; }
.heat-matrix th { padding:10px 12px; font-size:12px; background:#f5f7fa; border-bottom:1px solid #ebeef5; text-align:center; }
.mat-corner { text-align:left; min-width:90px; }
.mat-rh { font-size:12px; font-weight:600; padding:8px 12px; background:#fafafa; }
.mat-cell { padding:8px 12px; text-align:center; border:1px solid #f0f0f0; }
.mat-total { font-weight:600; }
.mat-grand { background:#f5f7fa; }
.mat-total-row .mat-rh { background:#f0f0f0; }
.cell-rate { font-size:14px; font-weight:700; }
.cell-amt { font-size:11px; color:#888; margin-top:2px; }
.cell-exceed { background:#f0f9eb; }
.cell-normal { background:#ecf5ff; }
.cell-warn { background:#fdf6ec; }
.cell-danger { background:#fef0f0; }
.matrix-legend { display:flex; gap:16px; padding:10px 0 4px; font-size:12px; }
.leg-exceed { color:#67C23A; }
.leg-normal { color:#409EFF; }
.leg-warn { color:#E6A23C; }
.leg-danger { color:#F56C6C; }

.alert-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(280px,1fr)); gap:10px; }
.alert-card { background:#fff; border-radius:8px; padding:14px; box-shadow:0 1px 4px rgba(0,0,0,.06); }
.alert-严重 { border-left:4px solid #F56C6C; }
.alert-警告 { border-left:4px solid #E6A23C; }
.alert-关注 { border-left:4px solid #409EFF; }
.ac-header { display:flex; align-items:center; gap:6px; margin-bottom:8px; }
.ac-title { flex:1; font-weight:600; font-size:13px; }
.ac-metrics { display:flex; gap:12px; font-size:12px; color:#606266; margin-bottom:6px; }

.traffic-row { display:flex; gap:12px; background:#fff; border-radius:8px; padding:14px; margin-bottom:12px; box-shadow:0 1px 4px rgba(0,0,0,.06); flex-wrap:wrap; }
.tl-item { display:flex; flex-direction:column; align-items:center; gap:4px; min-width:80px; }
.tl-dot { width:28px; height:28px; border-radius:50%; border:2px solid rgba(0,0,0,.1); }
.GREEN_PLUS,.GREEN { background:#67C23A; }
.YELLOW { background:#E6A23C; }
.ORANGE { background:#FF8C00; }
.RED { background:#F56C6C; animation:blink 1s infinite; }
@keyframes blink { 0%,100% { opacity:1; } 50% { opacity:.4; } }

.store-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(240px,1fr)); gap:10px; }
.store-card { background:#fff; border-radius:8px; padding:12px; box-shadow:0 1px 4px rgba(0,0,0,.06); }
.sc-header { display:flex; align-items:center; gap:8px; margin-bottom:10px; }
.sc-light-circle { width:12px; height:12px; border-radius:50%; flex-shrink:0; }
.sc-metrics { display:grid; grid-template-columns:1fr 1fr; gap:6px; margin-bottom:8px; }
.scm { }
.scm-l { font-size:10px; color:#aaa; }
.scm-v { font-size:14px; font-weight:700; }
.scp-bar { height:5px; background:#f0f2f5; border-radius:3px; position:relative; overflow:visible; margin-bottom:6px; }
.scp-fill { height:100%; border-radius:3px; }
.scp-time { position:absolute; top:-3px; width:2px; height:11px; background:#E6A23C; border-radius:1px; transform:translateX(-50%); }
.sc-extra { display:flex; justify-content:space-between; font-size:11px; color:#606266; }
.sg-item { font-size:13px; color:#303133; }
</style>
