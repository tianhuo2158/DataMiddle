/**
 * 财务预算模型层
 * 所有页面的数据均从此处读取，通过修改「原始参数」驱动全部派生数据联动更新
 */

import { reactive, computed } from 'vue'

// ============================================================
// 一、原始参数（可由财务总监在参数面板中修改）
// ============================================================

export const params = reactive({
  // --- 年度基本设置 ---
  fiscalYear: 2026,
  // 管理年度月份顺序（4月起）
  fiscalMonths: ['4月','5月','6月','7月','8月','9月','10月','11月','12月','1月','2月','3月'],

  // --- 渠道目标（万元）---
  offlineTarget: {
    KXL: 3000,   // 克西路旗舰
    BJL: 2380,   // 北京路
    QNL: 1820,   // 青年路
    HBL: 1320,   // 河北路
    NHL:  600,   // 南湖（新开）
  },
  onlineTarget: {
    private: 3560,  // 私域+有赞+哪哒达尔DS
    tmjd:   1750,   // 天猫京东
  },

  // --- 非礼盒品类目标（万元）---
  freshTarget:  2860,  // 生鲜（= 冷鲜羊+牛2290万 + 果蔬/水果300万 + 鸡蛋/禽270万）
  cookedTarget:  825,  // 熟食+其他（来自1、2026年预算目标.xlsx，财务总监确认825万）
  newTarget:     550,  // 新品

  // --- 月度权重系数（与月份一一对应，加总=1）---
  monthWeights: [0.056, 0.063, 0.052, 0.049, 0.063, 0.084, 0.077, 0.063, 0.070, 0.140, 0.126, 0.089],
  // 月度节假日（固定）
  monthHolidays: [
    ['清明节'],
    ['劳动节', '南湖新店开业'],
    [],
    [],
    ['古尔邦节'],
    ['国庆节', '中秋节'],
    ['国庆假期'],
    [],
    ['元旦'],
    ['春节备货旺季'],
    ['春节', '肉孜节准备'],
    ['肉孜节'],
  ],

  // --- 成品率（%，小数表示）---
  yieldRates: {
    northSheep: 0.881,  // 北疆羊
    southSheep: 0.863,  // 南疆羊
    goldenSheep: 0.816, // 金羯羊
    beef: 0.889,        // 牛礼盒
  },

  // --- SKU原始参数（16款礼盒）---
  // 字段：code, name, weight(kg), costPrice(元), sold25(件), target26(件), price26(元)
  // category: sheep-full/sheep-sel/sheep-pre/beef
  skus: [
    { code:'50044', name:'金羯羊-全羊',       weight:8.4, costPrice:893,  sold25:397,   target26:500,   price26:3888, catLabel:'羊全羊', category:'sheep-full' },
    { code:'50010', name:'追风驹俐-全羊',     weight:8.4, costPrice:742,  sold25:850,   target26:1000,  price26:2988, catLabel:'羊全羊', category:'sheep-full' },
    { code:'50001', name:'冰碴驹俐-全羊',     weight:8.4, costPrice:731,  sold25:9909,  target26:10000, price26:1700, catLabel:'羊全羊', category:'sheep-full' },
    { code:'50006', name:'小羯羊-全羊',       weight:8.4, costPrice:775,  sold25:9600,  target26:8500,  price26:1790, catLabel:'羊全羊', category:'sheep-full' },
    { code:'50045', name:'乳羔羊-全羊(南疆)', weight:5,   costPrice:500,  sold25:10246, target26:12000, price26:1390, catLabel:'羊全羊', category:'sheep-full' },
    { code:'50007', name:'乳羔羊-全羊',       weight:5,   costPrice:463,  sold25:23257, target26:20000, price26:1190, catLabel:'羊全羊', category:'sheep-full' },
    { code:'50002', name:'冰碴驹俐-精选',     weight:5,   costPrice:451,  sold25:1873,  target26:1500,  price26:1388, catLabel:'羊精选', category:'sheep-sel' },
    { code:'50052', name:'小羯羊精选-羊排',   weight:5,   costPrice:459,  sold25:1066,  target26:1000,  price26:1899, catLabel:'羊精选', category:'sheep-sel' },
    { code:'50004', name:'小羯羊-精选',       weight:5,   costPrice:467,  sold25:1404,  target26:1500,  price26:899,  catLabel:'羊精选', category:'sheep-sel' },
    { code:'50022', name:'小羯羊-羊腿纯肉',   weight:3.2, costPrice:311,  sold25:1291,  target26:1000,  price26:899,  catLabel:'羊精品', category:'sheep-pre' },
    { code:'50023', name:'乳羔羊-精品羊排',   weight:3.2, costPrice:303,  sold25:2042,  target26:2000,  price26:980,  catLabel:'羊精品', category:'sheep-pre' },
    { code:'50003', name:'冰碴驹俐-精品',     weight:3.2, costPrice:284,  sold25:1921,  target26:2000,  price26:799,  catLabel:'羊精品', category:'sheep-pre' },
    { code:'50005', name:'小羯羊-精品羊腿',   weight:3.2, costPrice:299,  sold25:5870,  target26:4000,  price26:699,  catLabel:'羊精品', category:'sheep-pre' },
    { code:'50008', name:'乳羔羊-精品',       weight:3.2, costPrice:299,  sold25:4413,  target26:3000,  price26:599,  catLabel:'羊精品', category:'sheep-pre' },
    { code:'50054', name:'草膘牛-精选',       weight:5,   costPrice:408,  sold25:5053,  target26:6000,  price26:899,  catLabel:'牛礼盒', category:'beef' },
    { code:'50009', name:'草膘牛-精品',       weight:3.2, costPrice:263,  sold25:4349,  target26:6000,  price26:599,  catLabel:'牛礼盒', category:'beef' },
  ],

  // --- 月度礼盒销售分布权重（与fiscalMonths对应）---
  // ★ 2026年春节=2月17日（非1月），旺季从2月2日起（前15天），2月是礼盒主销峰
  // 1月+2月合计权重=0.133，按财务总监要求30/70分配：1月=0.040，2月=0.093
  // 节奏：10月(国庆)>11月(备货)>2月(春节旺季主峰)>12月(年关)>1月(节前淡)
  giftBoxMonthWeights: [0.040, 0.093, 0.050, 0.045, 0.062, 0.087, 0.077, 0.062, 0.068, 0.142, 0.127, 0.092],

  // --- 供应链参数 ---
  // 北疆羊单件全羊礼盒平均用料(kg)，加权均值
  avgKgPerBox: 6,
  // 主力产线（北疆羊）成品率用于月度排程
  mainYieldRate: 0.881,
  // 安全库存系数（建议采购 = 需求 * 安全系数）
  safetyFactor: 1.08,

  // --- 库存基准（截至2026年2月底）---
  finishedStock: [
    { code:'50006', name:'小羯羊-全羊',       warehouse:'成品库(1010)',   qty:320, cost:823.6 },
    { code:'50006', name:'小羯羊-全羊',       warehouse:'兵工园库(1049)', qty:180, cost:823.6 },
    { code:'50007', name:'乳羔羊-全羊',       warehouse:'成品库(1010)',   qty:450, cost:495.1 },
    { code:'50007', name:'乳羔羊-全羊',       warehouse:'兵工园库(1049)', qty:220, cost:495.1 },
    { code:'50045', name:'乳羔羊-全羊(南疆)', warehouse:'成品库(1010)',   qty:380, cost:493.3 },
    { code:'50009', name:'草膘牛-精品',       warehouse:'成品库(1010)',   qty:120, cost:267.2 },
    { code:'50054', name:'草膘牛-精选',       warehouse:'成品库(1010)',   qty:85,  cost:415.0 },
    { code:'50001', name:'冰碴驹俐-全羊',     warehouse:'成品库(1010)',   qty:42,  cost:731.2 },
  ],
  outsideWarehouseQty: 220,  // 外仓礼盒总件数
  packagingStockValue: 65,   // 包辅材库存价值（万元）
  byproductValue: 11,        // 生产废料价值（万元）
})

// ============================================================
// 二、派生计算（computed，全部自动联动）
// ============================================================

/** 渠道总目标（万元）*/
export const offlineTotalWan = computed(() =>
  Object.values(params.offlineTarget).reduce((s, v) => s + v, 0)
)
export const onlineTotalWan = computed(() =>
  Object.values(params.onlineTarget).reduce((s, v) => s + v, 0)
)

/** 礼盒总目标（万元）= 16 SKU 销售额合计 */
export const giftBoxTotalWan = computed(() => {
  const totalYuan = params.skus.reduce((s, sku) => s + sku.target26 * sku.price26, 0)
  return Math.round(totalYuan / 100) / 100  // 元 → 万元，保留2位
})

/** 全年销售总目标（万元）*/
export const grandTotalWan = computed(() =>
  offlineTotalWan.value + onlineTotalWan.value
)

/** 礼盒目标占总目标比例 */
export const giftBoxRatio = computed(() =>
  grandTotalWan.value > 0 ? giftBoxTotalWan.value / grandTotalWan.value : 0
)

/** 线下占比 */
export const offlineRatio = computed(() =>
  grandTotalWan.value > 0 ? offlineTotalWan.value / grandTotalWan.value : 0
)

/** 线上占比 */
export const onlineRatio = computed(() =>
  grandTotalWan.value > 0 ? onlineTotalWan.value / grandTotalWan.value : 0
)

/** SKU计算列表（含毛利率等派生字段）*/
export const skuComputed = computed(() => {
  const maxRevenue = Math.max(...params.skus.map(s => s.target26 * s.price26))
  return params.skus.map(sku => {
    const revenueYuan = sku.target26 * sku.price26
    const revenueWan = revenueYuan / 10000
    const grossRate = sku.price26 > 0 ? (sku.price26 - sku.costPrice) / sku.price26 : 0
    const grossPct = Math.round(grossRate * 1000) / 10
    const sold25 = sku.sold25
    const yoy = sold25 > 0 ? Math.round((sku.target26 - sold25) / sold25 * 100) : 0
    const revenuePct = maxRevenue > 0 ? Math.round(revenueYuan / maxRevenue * 100) : 0
    let grossColor = '#67c23a'
    if (grossPct < 50) grossColor = '#f56c6c'
    else if (grossPct < 60) grossColor = '#e6a23c'
    let abc = 'C'; let abcType = 'info'
    if (revenueWan >= 500) { abc = 'A'; abcType = 'danger' }
    else if (revenueWan >= 150) { abc = 'B'; abcType = 'warning' }
    return {
      ...sku,
      revenueYuan,
      revenueWan,
      revenue: revenueWan >= 100
        ? `${Math.round(revenueWan).toLocaleString()}万`
        : `${revenueWan.toFixed(1)}万`,
      grossRate: `${grossPct.toFixed(1)}%`,
      grossPct,
      grossColor,
      yoy: yoy >= 0 ? `+${yoy}%` : `${yoy}%`,
      yoyType: yoy > 5 ? 'success' : yoy < -5 ? 'danger' : 'info',
      revenuePct,
      abc,
      abcType,
    }
  })
})

/** 礼盒加权平均毛利率 */
export const weightedGrossRate = computed(() => {
  const totalRevenue = skuComputed.value.reduce((s, sku) => s + sku.revenueYuan, 0)
  const totalGrossProfit = skuComputed.value.reduce((s, sku) =>
    s + sku.revenueYuan * ((sku.price26 - sku.costPrice) / sku.price26), 0)
  if (totalRevenue === 0) return 0
  return Math.round(totalGrossProfit / totalRevenue * 1000) / 10
})

/** 礼盒总任务量（件）*/
export const giftBoxTotalQty = computed(() =>
  params.skus.reduce((s, sku) => s + sku.target26, 0)
)

/** 品类构成列表（用于index.vue）*/
export const categoriesComputed = computed(() => {
  const total = grandTotalWan.value
  const items = [
    { name: '礼盒',    amount: giftBoxTotalWan.value,   color: '#409eff' },
    { name: '生鲜',    amount: params.freshTarget,      color: '#67c23a' },
    { name: '熟食+其他',amount: params.cookedTarget,    color: '#e6a23c' },
    { name: '新品',    amount: params.newTarget,        color: '#f56c6c' },
  ]
  return items.map(item => ({
    ...item,
    ratio: total > 0 ? `${(item.amount / total * 100).toFixed(1)}%` : '0%',
    pct: total > 0 ? Math.round(item.amount / total * 1000) / 10 : 0,
    amountStr: item.amount >= 10000
      ? `${(item.amount / 10000).toFixed(2)}亿`
      : `${item.amount.toLocaleString()}万`,
  }))
})

/** 线下门店列表 */
export const offlineStoresComputed = computed(() => {
  const entries = Object.entries(params.offlineTarget)
  const maxVal = Math.max(...entries.map(e => e[1]))
  const nameMap: Record<string, string> = {
    KXL: '克西路店（旗舰）',
    BJL: '北京路店',
    QNL: '青年路店',
    HBL: '河北路店',
    NHL: '南湖店（新开）',
  }
  const noteMap: Record<string, string> = { NHL: '5月1日开业' }
  return entries.map(([code, amount]) => ({
    code,
    name: nameMap[code] || code,
    amount: `${amount.toLocaleString()}万`,
    pct: maxVal > 0 ? Math.round(amount / maxVal * 100) : 0,
    color: '#409eff',
    note: noteMap[code] || '',
  }))
})

/** 线上渠道列表 */
export const onlineStoresComputed = computed(() => {
  const entries = Object.entries(params.onlineTarget)
  const maxVal = Math.max(...entries.map(e => e[1]))
  const nameMap: Record<string, string> = {
    private: '私域/有赞/哪哒达尔DS',
    tmjd:    '天猫京东（上海供应链）',
  }
  return entries.map(([code, amount]) => ({
    code,
    name: nameMap[code] || code,
    amount: `${amount.toLocaleString()}万`,
    pct: maxVal > 0 ? Math.round(amount / maxVal * 100) : 0,
    color: '#67c23a',
  }))
})

/** 月度计划列表（用于index.vue）*/
export const monthsComputed = computed(() => {
  const total = grandTotalWan.value
  const maxWeight = Math.max(...params.monthWeights)
  return params.fiscalMonths.map((month, i) => {
    const amtWan = Math.round(total * params.monthWeights[i])
    const barH = maxWeight > 0 ? Math.round(params.monthWeights[i] / maxWeight * 150) : 30
    let color = '#b3d8ff'
    const holidays = params.monthHolidays[i] || []
    if (holidays.some(h => h.includes('古尔邦') || h.includes('肉孜'))) color = '#ffb8b8'
    else if (holidays.some(h => h.includes('春节'))) color = '#ffd666'
    return {
      month,
      amt: `${amtWan.toLocaleString()}万`,
      amtWan,
      barH: Math.max(barH, 30),
      color,
      holidays,
    }
  })
})

/** 月度礼盒排程（用于supply.vue）*/
export const monthlyScheduleComputed = computed(() => {
  const totalBoxQty = giftBoxTotalQty.value
  const yieldRate = params.mainYieldRate
  const avgKg = params.avgKgPerBox
  const safety = params.safetyFactor

  const eventMap: Record<string, { event: string; eventType: string }> = {
    '5月':  { event: '南湖店开业', eventType: 'success' },
    '8月':  { event: '古尔邦节备货', eventType: 'danger' },
    '9月':  { event: '国庆中秋双节', eventType: 'danger' },
    '12月': { event: '春节预备采购', eventType: 'warning' },
    '1月':  { event: '春节旺季（消库存）', eventType: 'warning' },
    '2月':  { event: '肉孜节备货', eventType: 'danger' },
    '3月':  { event: '肉孜节旺季', eventType: 'danger' },
  }

  return params.fiscalMonths.map((month, i) => {
    const salePlan = Math.round(totalBoxQty * params.giftBoxMonthWeights[i])
    const finishedKg = salePlan * avgKg
    const inputKg = Math.round(finishedKg / yieldRate)
    // 消库存月份（1月春节）采购量不用增加，其他月加安全系数
    const isDestockMonth = month === '1月' || month === '2月'
    const buyKg = isDestockMonth
      ? Math.round(inputKg * 0.35)  // 旺季消库存，采购降低
      : Math.round(inputKg * safety)
    const ev = eventMap[month] || { event: '', eventType: 'info' }
    return {
      month,
      salePlan: salePlan.toLocaleString(),
      finishedKg: finishedKg.toLocaleString(),
      inputKg: inputKg.toLocaleString(),
      buyKg: buyKg.toLocaleString(),
      ...ev,
    }
  })
})

/** 库存基准KPI（用于inventory.vue）*/
export const inventoryKpisComputed = computed(() => {
  const finishedTotal = params.finishedStock.reduce((s, r) => s + r.qty, 0)
  const finishedValue = params.finishedStock.reduce((s, r) => s + r.qty * r.cost, 0)
  // 净采购缺口：礼盒年度需求 - 现有成品件数
  const netGap = giftBoxTotalQty.value - finishedTotal - params.outsideWarehouseQty
  return {
    finishedTotal,
    finishedValue: Math.round(finishedValue / 10000 * 10) / 10,
    outsideWarehouseQty: params.outsideWarehouseQty,
    packagingStockValue: params.packagingStockValue,
    byproductValue: params.byproductValue,
    netGap: netGap > 0 ? `差${netGap.toLocaleString()}件` : `余${Math.abs(netGap).toLocaleString()}件`,
    netGapType: netGap > 5000 ? 'danger' : netGap > 0 ? 'warning' : 'success',
  }
})

/** 成品库存列表（含自动状态判断）*/
export const finishedGoodsComputed = computed(() =>
  params.finishedStock.map(r => {
    const amount = Math.round(r.qty * r.cost)
    let status = '充足'; let statusType = 'success'
    if (r.qty < 50) { status = '紧张'; statusType = 'danger' }
    else if (r.qty < 150) { status = '偏少'; statusType = 'warning' }
    return {
      ...r,
      amount: amount.toLocaleString(),
      status,
      statusType,
    }
  })
)
