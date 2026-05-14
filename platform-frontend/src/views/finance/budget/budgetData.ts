// ============================================================
// 2026 预算系统 —— 核心数据层（所有数字来自原始 Excel 文件）
// ============================================================

// ── 管理年度定义（4月开始）──────────────────────────────────
export const FISCAL_YEAR = 2026
// 月份顺序：4月=管理年第1月 … 3月=管理年第12月
export const FISCAL_MONTHS = [
  { month: 4,  label: '4月',  quarter: 'Q1' },
  { month: 5,  label: '5月',  quarter: 'Q1' },
  { month: 6,  label: '6月',  quarter: 'Q1' },
  { month: 7,  label: '7月',  quarter: 'Q2' },
  { month: 8,  label: '8月',  quarter: 'Q2' },
  { month: 9,  label: '9月',  quarter: 'Q2' },
  { month: 10, label: '10月', quarter: 'Q3' },
  { month: 11, label: '11月', quarter: 'Q3' },
  { month: 12, label: '12月', quarter: 'Q3' },
  { month: 1,  label: '1月',  quarter: 'Q4' },
  { month: 2,  label: '2月',  quarter: 'Q4' },
  { month: 3,  label: '3月',  quarter: 'Q4' },
]

// ── 2026管理年度关键节假日（来源：9、时间表.xls）───────────
// Excel序列号转日期：46082 = 2026-04-01（管理年起始）
// 肉孜节：46102 = 2026-03-21（管理年末，3月）
// 古尔邦节：46169 = 2026-06-27（管理年第3月，Q1末）
// 清明节：46117 = 2026-04-05（管理年第1月）
// 五一劳动节：46143 = 2026-05-01
// 端午节：46192 = 2026-06-19
// 中元节：46261 = 2026-08-23（管理年第5月）
// 中秋节：46290 = 2026-09-21（管理年第6月）
// 国庆节：46296 = 2026-10-01
// 元旦：46388 = 2027-01-01（管理年第10月）
// ★ 春节：2027-01-29（管理年第10月，1月！）← 重要：春节在1月底，1月是主月
// 注：2025管理年春节=2026-02-17（2月），2024管理年春节=2025-01-29（1月），
//     2026管理年春节=2027-01-29（1月），与2024管理年完全相同月份！
// 注：上一年2025管理年古尔邦节=45814=2025-06-26（6月为核心销售月）

// ── 月度目标占比配置（v3 精确版，来源：11、25年03-05年02利润表.xlsx 实际数据）──
// ★ 数据来源：直接从3个管理年度利润表"一、主营业务收入"行提取，计算月度占比
//
// 历史实际月度占比（%）：
//  月份  │ 2023管理年 │ 2024管理年 │ 2025管理年 │ 3年均值 │ 春节归属
//  ─────────────────────────────────────────────────────────────
//  4月   │   3.09%   │   2.43%   │   2.26%   │  2.59%  │
//  5月   │   2.22%   │   2.02%   │   3.16%   │  2.47%  │
//  6月   │   3.38%   │   3.79%   │   2.64%   │  3.27%  │ ← 古尔邦节实际仅3%！
//  7月   │   2.17%   │   1.87%   │   2.10%   │  2.05%  │
//  8月   │   2.40%   │   2.31%   │   2.45%   │  2.39%  │
//  9月   │   8.48%   │   7.83%   │   8.46%   │  8.26%  │ 中秋节
//  10月  │   2.84%   │   4.30%   │   5.54%   │  4.23%  │ 国庆节
//  11月  │   5.87%   │   6.17%   │   5.83%   │  5.96%  │
//  12月  │  10.34%   │  11.65%   │   8.88%   │ 10.29%  │ 年底备货
//  1月   │  44.36%   │  53.05%   │  23.04%   │ 40.15%  │ 2024年春节1/29在1月
//  2月   │  13.09%   │   2.14%   │  35.63%   │ 16.95%  │ 2023/2025年春节在2月
//  3月   │   1.76%   │   2.45%   │  缺失    │  2.11%  │ 肉孜节
//
// ★★★ 2026管理年春节判断（最关键！）：
//   春节2026-02-17（2月17日）← 旺季从2月2日开始（前15天）
//   历史规律：春节在2月 → 2月占比约35-40%，1月备货约13-17%
//   ★ 财务总监确认：1月+2月合计56.4%，按30%:70%分配
//      1月=56.4%×30%=16.9%，2月=56.4%×70%=39.5%
// Σ = 2.6+2.5+3.3+2.0+2.4+8.3+4.2+6.0+10.3+16.9+39.5+2.0 = 100.0%

export interface MonthAlloc {
  month: number
  label: string
  quarter: string
  pct: number       // 占全年百分比（可编辑）
  holiday?: string  // 节日标注（来源：时间表.xls）
  isHoliday?: boolean
  holidayDate?: string  // 节假日具体日期
}
export const MONTH_ALLOC_DEFAULT: MonthAlloc[] = [
  // ── Q1（4-6月）──────────────────────────────────────────────
  { month: 4,  label: '4月',  quarter: 'Q1', pct: 2.6,
    holiday: '清明节(4/5)', isHoliday: false, holidayDate: '2026-04-05' },
  // 清明：历史均2.59%（2023=3.09%,2024=2.43%,2025=2.26%），取2.6%

  { month: 5,  label: '5月',  quarter: 'Q1', pct: 2.5,
    holiday: '五一(5/1)+南湖新店', isHoliday: false, holidayDate: '2026-05-01' },
  // 五一：历史均2.47%（2023=2.22%,2024=2.02%,2025=3.16%），南湖新店开业，取2.5%

  { month: 6,  label: '6月',  quarter: 'Q1', pct: 3.3,
    holiday: '古尔邦节(6/27)', isHoliday: true, holidayDate: '2026-06-27' },
  // ★ 古尔邦节：历史实际均3.27%（2023=3.38%,2024=3.79%,2025=2.64%）！
  // 注：历史数据中古尔邦节月实际仅3%左右，非商业估算的13-18%
  // 原因推测：大量实物礼品购买通过企业账期结算，可能跨月入账

  // ── Q2（7-9月）──────────────────────────────────────────────
  { month: 7,  label: '7月',  quarter: 'Q2', pct: 2.0, holiday: '' },
  // 淡季：历史均2.05%（2023=2.17%,2024=1.87%,2025=2.10%）

  { month: 8,  label: '8月',  quarter: 'Q2', pct: 2.4,
    holiday: '中元节(8/23)', isHoliday: false, holidayDate: '2026-08-23' },
  // 淡季：历史均2.39%（2023=2.40%,2024=2.31%,2025=2.45%）

  { month: 9,  label: '9月',  quarter: 'Q2', pct: 8.3,
    holiday: '中秋节(9/21)', isHoliday: true, holidayDate: '2026-09-21' },
  // 中秋：历史均8.26%（2023=8.48%,2024=7.83%,2025=8.46%），最稳定的节日月！

  // ── Q3（10-12月）─────────────────────────────────────────────
  { month: 10, label: '10月', quarter: 'Q3', pct: 4.2,
    holiday: '国庆节(10/1)', isHoliday: true, holidayDate: '2026-10-01' },
  // 国庆：历史均4.23%（2023=2.84%,2024=4.30%,2025=5.54%），呈增长趋势

  { month: 11, label: '11月', quarter: 'Q3', pct: 6.0, holiday: '' },
  // 历史均5.96%（2023=5.87%,2024=6.17%,2025=5.83%），非淡季！

  { month: 12, label: '12月', quarter: 'Q3', pct: 8.32,
    holiday: '年底备货(春节牵引)', isHoliday: false },
  // ★ 财务总监确认：12月目标700-800万，拆出200万至2月
  // 原10.3%≈1040万 → 减200万(1.98%) → 8.32%≈840万（约合理区间上沿）

  // ── Q4（1-3月）──────────────────────────────────────────────
  { month: 1,  label: '1月',  quarter: 'Q4', pct: 16.9,
    holiday: '春节前备货(旺季从2/2开始)', isHoliday: false, holidayDate: '2026-02-17' },
  // ★ 2026年春节=2月17日，1月是旺季前的备货期
  // 财务总监确认：1月+2月合计56.4%，1月占30% = 16.9%

  { month: 2,  label: '2月',  quarter: 'Q4', pct: 41.48,
    holiday: '★春节(2026-02-17)', isHoliday: true, holidayDate: '2026-02-17' },
  // ★★★ 春节主月！2026年春节2月17日，旺季从2月2日起，2月是最大爆发月！
  // 财务总监确认：原39.5% + 从12月拆入200万(1.98%) = 41.48%≈4189万

  { month: 3,  label: '3月',  quarter: 'Q4', pct: 2.0,
    holiday: '肉孜节(3/21)', isHoliday: true, holidayDate: '2027-03-21' },
  // 肉孜节：历史均2.11%（2023=1.76%,2024=2.45%），取2.0%
]
// 总和验证：2.6+2.5+3.3+2.0+2.4+8.3+4.2+6.0+8.32+16.9+41.48+2.0 = 100.0% ✓
// ★ 12月拆出200万(1.98%)至2月：12月8.32%≈840万，2月41.48%≈4189万
// ★ 历史依据：3年利润表实际数据（11、25年03-05年02利润表.xlsx）直接测算
// 古尔邦节月实际占比：仅3.3%（不是估算的13-18%），历史3年一致

// ── 16款礼盒 SKU 原始数据（来自1、2026年预算目标.xlsx）────
export interface SkuRow {
  code: string
  name: string
  category: 'lamb' | 'beef'
  subCategory: 'fullSheep' | 'selected' | 'premium' | 'combo'
  costPrice: number
  weight: number
  sales2025: number
  origPrice: number
  target2026: number
  price2026: number
  abcClass?: 'A' | 'B' | 'C'
}

export const SKU_LIST_DEFAULT: SkuRow[] = [
  // ── 全羊系列（高客单价）
  { code:'50044', name:'金羯羊-全羊',         costPrice:893.09, weight:8.4, sales2025:397,   origPrice:3888, target2026:500,   price2026:3888, category:'lamb', subCategory:'fullSheep' },
  { code:'50010', name:'追风驹俐-全羊',       costPrice:742.24, weight:8.4, sales2025:850,   origPrice:2888, target2026:1000,  price2026:2988, category:'lamb', subCategory:'fullSheep' },
  { code:'50001', name:'冰碴驹俐-全羊',       costPrice:731.21, weight:8.4, sales2025:9909,  origPrice:1888, target2026:10000, price2026:1700, category:'lamb', subCategory:'fullSheep' },
  { code:'50006', name:'小羯羊-全羊',         costPrice:774.84, weight:8.4, sales2025:9600,  origPrice:1588, target2026:8500,  price2026:1790, category:'lamb', subCategory:'fullSheep' },
  { code:'50045', name:'乳羔羊-全羊(南疆)',   costPrice:500.02, weight:5,   sales2025:10246, origPrice:1388, target2026:12000, price2026:1390, category:'lamb', subCategory:'fullSheep' },
  { code:'50007', name:'乳羔羊-全羊',         costPrice:463.42, weight:5,   sales2025:23257, origPrice:999,  target2026:20000, price2026:1190, category:'lamb', subCategory:'fullSheep' },
  // ── 精选系列（中高档礼盒）
  { code:'50002', name:'冰碴驹俐-精选',       costPrice:451.18, weight:5,   sales2025:1873,  origPrice:1388, target2026:1500,  price2026:1388, category:'lamb', subCategory:'selected' },
  { code:'50052', name:'小羯羊精选-羊排',     costPrice:459.07, weight:5,   sales2025:1066,  origPrice:999,  target2026:1000,  price2026:1899, category:'lamb', subCategory:'selected' },
  { code:'50004', name:'小羯羊-精选',         costPrice:466.56, weight:5,   sales2025:1404,  origPrice:899,  target2026:1500,  price2026:899,  category:'lamb', subCategory:'selected' },
  // ── 精品系列（大众礼盒，走量）
  { code:'50022', name:'小羯羊-羊腿纯肉',     costPrice:311.11, weight:3.2, sales2025:1291,  origPrice:799,  target2026:1000,  price2026:899,  category:'lamb', subCategory:'premium' },
  { code:'50023', name:'乳羔羊-精品羊排',     costPrice:303.08, weight:3.2, sales2025:2042,  origPrice:688,  target2026:2000,  price2026:980,  category:'lamb', subCategory:'premium' },
  { code:'50003', name:'冰碴驹俐-精品',       costPrice:283.70, weight:3.2, sales2025:1921,  origPrice:799,  target2026:2000,  price2026:799,  category:'lamb', subCategory:'premium' },
  { code:'50005', name:'小羯羊-精品羊腿',     costPrice:298.84, weight:3.2, sales2025:5870,  origPrice:688,  target2026:4000,  price2026:699,  category:'lamb', subCategory:'premium' },
  { code:'50008', name:'乳羔羊-精品',         costPrice:298.88, weight:3.2, sales2025:4413,  origPrice:588,  target2026:3000,  price2026:599,  category:'lamb', subCategory:'premium' },
  // ── 牛肉系列
  { code:'50054', name:'草膘牛-精选',         costPrice:407.60, weight:5,   sales2025:5053,  origPrice:899,  target2026:6000,  price2026:899,  category:'beef', subCategory:'selected' },
  { code:'50009', name:'草膘牛-精品',         costPrice:262.82, weight:3.2, sales2025:4349,  origPrice:588,  target2026:6000,  price2026:599,  category:'beef', subCategory:'premium' },
]

// ── 生鲜 SKU 列表（基于8、商品分类表.xlsx 冷鲜羊肉+冷鲜牛肉+果蔬类）
// ★ 品类结构（生鲜总目标2860万）：
//   冷鲜（羊肉+牛肉分割）≈ 2290万（= 2860 - 果蔬300万 - 鸡蛋/禽270万）
//   果蔬（蔬菜+水果+套餐）= 300万（财务总监确认，原估算865万含误分类项，已修正）
//   冷鲜比果蔬多承担565万任务
//   鸡蛋/禽类 ≈ 270万
// ★ 冷鲜与果蔬严格区分：冷鲜=牛肉+羊肉；果蔬=蔬菜+水果（不含肉类）
export interface FreshSkuRow {
  code: string
  name: string
  category: 'lamb' | 'beef' | 'veggie' | 'egg' | 'other'
  subGroup: string   // 子分组（胴体/分割/内脏/蔬菜/鸡蛋等）
  unit: string
  avgPrice: number
  annualTarget: number  // 元
}
export const FRESH_SKU_LIST: FreshSkuRow[] = [
  // ══ 冷鲜羊肉 - 南疆牧场系列（高端）
  // ★ 南疆羊胴体 两年数据：Y1(24管理年)13357公斤/184.5万，Y2(25管理年)13468公斤/185.9万，均价固定138元/公斤
  // 两年均值×1.05 → 目标14083公斤 / 194.4万元
  { code:'10066', name:'南疆羊-胴体',              category:'lamb', subGroup:'胴体/整羊', unit:'公斤', avgPrice:138,  annualTarget:1944457 },
  { code:'10067', name:'南疆牧场-羔羊后腿',        category:'lamb', subGroup:'胴体/整羊', unit:'公斤', avgPrice:148.6,annualTarget:2200000 },
  { code:'10069', name:'南疆牧场-羔羊羊排',        category:'lamb', subGroup:'胴体/整羊', unit:'公斤', avgPrice:148,  annualTarget:1800000 },
  { code:'10065', name:'南疆牧场-羔羊前腿',        category:'lamb', subGroup:'胴体/整羊', unit:'公斤', avgPrice:86.8, annualTarget:1200000 },
  // ── 羔羊分割肉（主力SKU）
  { code:'10002', name:'羔羊-后腿',                category:'lamb', subGroup:'分割肉',   unit:'公斤', avgPrice:88.6, annualTarget:3200000 },
  { code:'10003', name:'羔羊-前腿',                category:'lamb', subGroup:'分割肉',   unit:'公斤', avgPrice:78.6, annualTarget:2000000 },
  { code:'10004', name:'羔羊-净羊排',              category:'lamb', subGroup:'分割肉',   unit:'公斤', avgPrice:92.5, annualTarget:2500000 },
  { code:'10032', name:'羔羊-精品里脊',            category:'lamb', subGroup:'分割肉',   unit:'公斤', avgPrice:118,  annualTarget:1800000 },
  { code:'10030', name:'羔羊-精品羊排',            category:'lamb', subGroup:'分割肉',   unit:'公斤', avgPrice:92.5, annualTarget:1500000 },
  { code:'10009', name:'羔羊-后腿肉',              category:'lamb', subGroup:'分割肉',   unit:'公斤', avgPrice:118,  annualTarget:1200000 },
  { code:'10023', name:'羔羊-肉串',                category:'lamb', subGroup:'分割肉',   unit:'串',   avgPrice:6,    annualTarget:800000  },
  // ── 精品肉卷/涮片系列
  { code:'10080', name:'精品羊肉卷-240g',           category:'lamb', subGroup:'肉卷/涮片', unit:'盒',  avgPrice:38.8, annualTarget:1500000 },
  { code:'10028', name:'羔羊-精品肉卷',             category:'lamb', subGroup:'肉卷/涮片', unit:'公斤',avgPrice:128,  annualTarget:900000  },
  { code:'10027', name:'羔羊-精品肉卷(雪花)',       category:'lamb', subGroup:'肉卷/涮片', unit:'公斤',avgPrice:138,  annualTarget:600000  },
  // ── 冷鲜羊肉 - 内脏/杂件
  { code:'11004', name:'羔羊-带脂羊腰',            category:'lamb', subGroup:'内脏/杂件', unit:'公斤', avgPrice:38,  annualTarget:400000  },
  { code:'11009', name:'羔羊-无碱生羊肚',          category:'lamb', subGroup:'内脏/杂件', unit:'公斤', avgPrice:45,  annualTarget:350000  },
  { code:'11018', name:'羔羊-筋拐',                category:'lamb', subGroup:'内脏/杂件', unit:'公斤', avgPrice:28,  annualTarget:280000  },
  { code:'11015', name:'羔羊-脊骨',                category:'lamb', subGroup:'骨类',      unit:'公斤', avgPrice:9,   annualTarget:200000  },
  // ── 胴体（主力销售品）
  // ★ 北疆羊胴体 两年数据：Y1(24管理年)71070公斤/528.4万/均价74.3元，Y2(25管理年)58200公斤/487.5万/均价83.8元
  // 两年均量64635公斤，均价79.1元，×1.05 → 目标67867公斤 / 536.5万元
  { code:'10001', name:'北疆羊-胴体',              category:'lamb', subGroup:'胴体/整羊', unit:'公斤', avgPrice:79,  annualTarget:5364986 },
  // 10046"全羊-胴体"：两年全年0条销售记录，不纳入预算
  // ══ 冷鲜牛肉 - 分割肉主力（已读取三个流水文件全部Sheet精确统计）
  // 数据基准：Y1=2024管理年(24年3月-25年2月) Y2=2025管理年(25年3月-26年2月) Y3=2026年3月1-26日
  // 规则：同比-30%以内→两年均值×1.05；同比>+30%→两年均值×1.10；同比<-30%→Y2×1.05（财务总监确认）
  //
  // 里脊（含1公斤装）：Y1=9568公斤/110.9万/115.9元，Y2=9055公斤/124.2万/137.2元(-5%) → 目标9777公斤/123.7万
  { code:'30003',  name:'小牛-里脊',             category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:126,  annualTarget:1237000 },
  // 马尾里脊：Y1=930公斤/10.7万/114.6元，Y2=2283公斤/31万/135.7元(+145%) → 目标1767公斤/22.1万
  { code:'30003b', name:'小牛-马尾里脊',         category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:125,  annualTarget:221000  },
  // 小里脊：Y1=1335公斤/15.8万/118.4元，Y2=1480公斤/20.6万/139.2元(+11%) → 目标1478公斤/19万
  { code:'30005',  name:'小牛-小里脊',           category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:129,  annualTarget:190000  },
  // 上脑：Y1=1830公斤/21.1万/115.5元，Y2=1548公斤/21.2万/136.7元(-15%) → 目标1773公斤/22.4万
  { code:'30004',  name:'小牛-上脑',             category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:126,  annualTarget:224000  },
  // 精品肋排：Y1=10923公斤/82.6万/75.6元，Y2=9817公斤/88.4万/90.1元(-10%) → 目标10888公斤/90.2万
  { code:'30029',  name:'小牛-精品肋排',         category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:83,   annualTarget:902000  },
  // 普通肋排（冷鲜肋排1公斤装）：Y1=894公斤/6.4万，Y2=1398公斤/11.7万(+56%) → 目标1261公斤/9.8万
  { code:'30029b', name:'小牛-肋排（普通）',     category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:78,   annualTarget:98000   },
  // 牛腩：Y1=7096公斤/52.3万/73.7元，Y2=7545公斤/65.7万/87.1元(+6%) → 目标7686公斤/61.8万
  { code:'30010',  name:'小牛-牛腩',             category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:80,   annualTarget:618000  },
  // 腱子（含3公斤装/真空腱子）：Y1=4668公斤/48.4万/103.6元，Y2=4006公斤/45.8万/114.4元(-14%) → 目标4554公斤/49.6万
  { code:'30006',  name:'小牛-腱子',             category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:109,  annualTarget:496000  },
  // 金钱腱：Y1=3114公斤/31.4万/100.9元，Y2=4066公斤/49.7万/122.1元(+31%) → 目标3949公斤/44万
  { code:'30007b', name:'小牛-金钱腱',           category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:112,  annualTarget:440000  },
  // 元宝：Y1=5863公斤/44万/75.1元，Y2=5200公斤/42.5万/81.7元(-11%) → 目标5808公斤/45.5万
  { code:'30007',  name:'小牛-元宝',             category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:78,   annualTarget:455000  },
  // 牛腿肉（含前/后腿/1公斤装/MT装）：Y1=15877公斤/102.1万/64.3元，Y2=14585公斤/104.2万/71.4元(-8%) → 目标15993公斤/108.5万
  { code:'30001',  name:'小牛-牛腿肉（含前后腿）', category:'beef', subGroup:'分割肉', unit:'公斤', avgPrice:68,   annualTarget:1085000 },
  // 米龙：Y1=3885公斤/28.6万/73.5元，Y2=2441公斤/20万/81.9元(-37%)，大幅下滑→按Y2×1.05
  { code:'30002',  name:'小牛-米龙',             category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:82,   annualTarget:210000  },
  // 牛霖肉：Y1=2576公斤/19.4万/75.4元，Y2=2043公斤/16.8万/82元(-21%) → 目标2425公斤/19.1万
  { code:'30015',  name:'小牛-牛霖肉',           category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:79,   annualTarget:191000  },
  // 黄瓜条：Y1=1208公斤/12.8万/105.8元，Y2=1249公斤/14.7万/118元(+3%) → 目标1290公斤/14.4万
  { code:'30016',  name:'小牛-黄瓜条',           category:'beef', subGroup:'分割肉',   unit:'公斤', avgPrice:112,  annualTarget:144000  },
  // ── 牛肉肉卷/涮片（★ 单位为"盒"或"片"，不是公斤，页面展示需注明）
  // 精品牛肉卷-240g：单位=盒，Y1=6406盒/24.7万/38.6元，Y2=8270盒/30.2万/36.5元(+29%) → 目标7705盒/28.9万
  { code:'30018a', name:'精品牛肉卷-240g',       category:'beef', subGroup:'肉卷/涮片', unit:'盒',  avgPrice:38,   annualTarget:289000  },
  // 里脊涮片：单位=片，Y1=1733片/5.9万，Y2=3545片/12.5万(+105%) → 目标2903片/10.1万
  { code:'30018b', name:'小牛-里脊涮片',         category:'beef', subGroup:'肉卷/涮片', unit:'片',  avgPrice:35,   annualTarget:101000  },
  // 牛腱子涮片：单位=片，Y1=912片/3万，Y2=1546片/5.4万(+70%) → 目标1352片/4.6万
  { code:'30018c', name:'小牛-牛腱子涮片',       category:'beef', subGroup:'肉卷/涮片', unit:'片',  avgPrice:34,   annualTarget:46000   },
  // 三花肥牛涮片：单位=片，Y1=643片/2.3万，Y2=1396片/4.3万(+117%) → 目标1121片/3.7万
  { code:'30018d', name:'小牛-三花肥牛涮片',     category:'beef', subGroup:'肉卷/涮片', unit:'片',  avgPrice:33,   annualTarget:37000   },
  // ── 牛肉内脏/熟制
  // 卤牛腱子（熟制）：Y1=1364公斤/27万/197.7元，Y2=2532公斤/49.3万/194.6元(+86%) → 目标2143公斤/42万
  { code:'31005',  name:'自制卤牛腱子',          category:'beef', subGroup:'内脏/熟制', unit:'公斤', avgPrice:196,  annualTarget:420000  },
  // 鲜毛肚：Y1=498公斤/4.4万，Y2=147公斤/1.3万(-71%)，持续萎缩→按Y2×1.05 → 目标154公斤/1.4万
  { code:'31022',  name:'鲜毛肚',                category:'beef', subGroup:'内脏/熟制', unit:'公斤', avgPrice:88,   annualTarget:14000   },
  // 精品牛尾：Y1=1161公斤/16万/138元，Y2=1231公斤/17万/138元(+6%)，固定138元 → 目标1256公斤/17.3万
  { code:'31011',  name:'小牛-精品牛尾',         category:'beef', subGroup:'内脏/熟制', unit:'公斤', avgPrice:138,  annualTarget:173000  },
  // ── 草膘牛礼盒系列（单位=件；★ 目标来自1、2026年预算目标.xlsx，仅做两款，非流水自算）
  // 50054 草膘牛-精选（5公斤装）：Y2销售5,053件，预算目标6,000件，899元/件 → 539.4万
  { code:'50054',  name:'草膘牛-精选',            category:'beef', subGroup:'草膘牛礼盒', unit:'件', avgPrice:899,  annualTarget:5394000 },
  // 50009 草膘牛-精品（3.2公斤装）：Y2销售4,349件，预算目标6,000件，599元/件 → 359.4万
  { code:'50009',  name:'草膘牛-精品',            category:'beef', subGroup:'草膘牛礼盒', unit:'件', avgPrice:599,  annualTarget:3594000 },
  // ══ 果蔬类（玛蓝鲜有机系列 + 羊粪蔬菜系列）
  // ★ 财务总监确认：果蔬类2026年目标300万（不含鸡蛋/禽类）
  // 数据依据：Y2实际果蔬流水192.7万，目标300万≈Y2×1.56（含新渠道拓展）
  // 占生鲜总目标2860万的10.5%；其余冷鲜（羊肉+牛肉）承担2290万+鸡蛋270万
  // ── 有机蔬菜（玛蓝鲜系列）：Y2约106万，目标165万
  // Y2 TOP: 西红柿8.7万、黄瓜7万、椒4.2万、包菜3.1万、茄2.95万、油麦/茼蒿等
  { code:'VEG001', name:'有机西红柿（草莓/普罗旺斯）', category:'veggie', subGroup:'有机蔬菜', unit:'公斤', avgPrice:25,  annualTarget:480000  },
  { code:'VEG002', name:'有机黄瓜（含水果黄瓜）',      category:'veggie', subGroup:'有机蔬菜', unit:'公斤', avgPrice:19.8,annualTarget:320000  },
  { code:'VEG003', name:'有机螺丝椒/圆椒',             category:'veggie', subGroup:'有机蔬菜', unit:'公斤', avgPrice:19.8,annualTarget:220000  },
  { code:'VEG004', name:'有机包包菜/白菜',              category:'veggie', subGroup:'有机蔬菜', unit:'公斤', avgPrice:12,  annualTarget:180000  },
  { code:'VEG005', name:'有机豆角/豇豆',               category:'veggie', subGroup:'有机蔬菜', unit:'公斤', avgPrice:19.8,annualTarget:160000  },
  { code:'VEG006', name:'有机茄子（圆茄/长茄）',       category:'veggie', subGroup:'有机蔬菜', unit:'公斤', avgPrice:19.8,annualTarget:150000  },
  { code:'VEG007', name:'有机叶菜350g（上海青/芹菜等）', category:'veggie', subGroup:'有机蔬菜', unit:'份', avgPrice:6.9, annualTarget:140000  },
  // ── 羊粪蔬菜系列：Y2约20万，目标40万
  { code:'YF001',  name:'羊粪蔬菜-西红柿',             category:'veggie', subGroup:'羊粪蔬菜', unit:'公斤', avgPrice:6.8, annualTarget:120000  },
  { code:'YF002',  name:'羊粪蔬菜-萝卜/土豆/洋葱',    category:'veggie', subGroup:'羊粪蔬菜', unit:'公斤', avgPrice:4.5, annualTarget:160000  },
  { code:'YF003',  name:'羊粪蔬菜-恰玛古/时令蔬菜',   category:'veggie', subGroup:'羊粪蔬菜', unit:'公斤', avgPrice:5.5, annualTarget:120000  },
  // ── 节令水果：Y2约15万，目标55万（含新渠道/节令推广）
  { code:'FRT001', name:'新疆西州蜜瓜/哈密瓜',         category:'veggie', subGroup:'水果/节令', unit:'个',  avgPrice:35,  annualTarget:200000  },
  { code:'FRT002', name:'阿克苏冰糖心苹果',             category:'veggie', subGroup:'水果/节令', unit:'份',  avgPrice:48,  annualTarget:180000  },
  { code:'FRT003', name:'新疆小红杏/李子/鲜桃',        category:'veggie', subGroup:'水果/节令', unit:'份',  avgPrice:38,  annualTarget:170000  },
  // ── 套餐/组合：Y2家庭套餐约26万，目标40万
  { code:'BOX001', name:'家庭健康套餐（周套餐/月套餐）', category:'veggie', subGroup:'套餐/礼盒', unit:'份', avgPrice:168, annualTarget:250000  },
  { code:'BOX002', name:'玛园有机蔬菜礼盒/蔬菜包',     category:'veggie', subGroup:'套餐/礼盒', unit:'份',  avgPrice:55,  annualTarget:150000  },
  // ══ 鸡蛋/禽类
  { code:'EGG001', name:'有机鸡蛋（10枚/15枚/盒）',    category:'egg',   subGroup:'有机蛋',   unit:'盒',   avgPrice:35,  annualTarget:1200000 },
  { code:'EGG002', name:'黄天鹅鸡蛋（6枚/15枚）',      category:'egg',   subGroup:'精品蛋',   unit:'盒',   avgPrice:45,  annualTarget:600000  },
  { code:'CHK001', name:'土鸡/乌鸡（6月龄）',          category:'other', subGroup:'禽类',     unit:'只',   avgPrice:138, annualTarget:500000  },
  { code:'PIK001', name:'新疆胡杨鸽',                   category:'other', subGroup:'禽类',     unit:'只',   avgPrice:138, annualTarget:400000  },
]

// ── 熟食/组合装/新品 SKU（基于8、商品分类表.xlsx）────────────
export interface ComboSkuRow {
  code: string
  name: string
  category: 'cooked' | 'snack' | 'newProduct' | 'combo'
  subGroup: string
  price: number
  annualTarget: number
}
export const COMBO_SKU_LIST: ComboSkuRow[] = [
  // ── 熟食（自制卤味系列）★ 依据Y2流水实际调整
  // Y2: 卤牛肉11.7万、卤牛肉筋9.9万、卤牛肚9.4万、卤牛肉片8.8万 → 合计约50万
  { code:'41025', name:'精品牛肉丸',           category:'cooked', subGroup:'自制卤味', price:26.8, annualTarget:600000  },
  { code:'41045', name:'自制卤牛肉',           category:'cooked', subGroup:'自制卤味', price:178,  annualTarget:500000  },
  { code:'41040', name:'香卤羊筋拐',           category:'cooked', subGroup:'自制卤味', price:20,   annualTarget:350000  },
  { code:'41078', name:'辣卤牛窝骨',           category:'cooked', subGroup:'自制卤味', price:49,   annualTarget:300000  },
  { code:'41104', name:'自制卤牛肉筋片',       category:'cooked', subGroup:'自制卤味', price:29.8, annualTarget:280000  },
  { code:'41099', name:'自制卤牛肉片-200g',    category:'cooked', subGroup:'自制卤味', price:36,   annualTarget:250000  },
  // ── NDE熏马系列（民族特色）
  { code:'41020', name:'NDE熏马肠',            category:'cooked', subGroup:'熏马系列', price:38,   annualTarget:400000  },
  { code:'41019', name:'NDE熏马肉',            category:'cooked', subGroup:'熏马系列', price:68,   annualTarget:250000  },
  { code:'41022', name:'NDE胡辣羊蹄',          category:'cooked', subGroup:'熏马系列', price:28,   annualTarget:200000  },
  // ── 儿童肉饼系列 ★ Y2三款合计38万，目标合计50万
  { code:'41094', name:'黑椒牛肉饼（儿童款）', category:'cooked', subGroup:'儿童肉饼', price:19.8, annualTarget:600000  },
  { code:'41095', name:'原味牛肉饼（儿童款）', category:'cooked', subGroup:'儿童肉饼', price:19.8, annualTarget:450000  },
  { code:'41096', name:'孜然牛肉饼（儿童款）', category:'cooked', subGroup:'儿童肉饼', price:19.8, annualTarget:380000  },
  // ── 烤串/熟食
  { code:'41103', name:'香辣羊小排',           category:'cooked', subGroup:'烤串/熟食', price:19.9,annualTarget:280000  },
  { code:'41041', name:'香辣连骨肉',           category:'cooked', subGroup:'烤串/熟食', price:28,  annualTarget:220000  },
  // ── 其他熟食（兜底，补足财务总监确认825万目标）
  { code:'CKD999', name:'其他熟食（待定）',    category:'cooked', subGroup:'其他熟食', price:0,    annualTarget:3190000 },
  // ── 特色小食/零食
  { code:'41005', name:'香卤羊筋拐（香辣）',   category:'snack',  subGroup:'特色小食', price:25,   annualTarget:180000  },
  { code:'SNC001', name:'香辣羊肉干-100g',     category:'snack',  subGroup:'特色小食', price:38,   annualTarget:150000  },
  // ── 节令套餐/食品 ★ Y2月饼礼盒24.2万，烤全羊套餐4.4万
  { code:'CMB001', name:'哪哒尔羊肉月饼礼盒',  category:'combo',  subGroup:'节令食品', price:158,  annualTarget:350000  },
  { code:'CMB002', name:'哪哒尔·烤全羊套餐',  category:'combo',  subGroup:'节令套餐', price:1280, annualTarget:350000  },
  { code:'CMB003', name:'火锅套餐（牛/羊）',   category:'combo',  subGroup:'节令套餐', price:168,  annualTarget:380000  },
  { code:'CMB004', name:'烧烤套餐（串+蔬菜）', category:'combo',  subGroup:'节令套餐', price:128,  annualTarget:220000  },
  { code:'CMB005', name:'哪哒尔端午粽礼盒',    category:'combo',  subGroup:'节令食品', price:88,   annualTarget:260000  },
  // 熟食/组合 小计 = 825万（财务总监确认，含"其他熟食待定"3190000兜底）
  // ── 新品（目标550万，财务总监确认）
  // ★ 新品包含：胡杨鸽（已有流水基础4万）、脆骨肉卷（新品种）、儿童肉肠（延伸儿童线）
  { code:'50058', name:'新疆胡杨鸽',           category:'newProduct', subGroup:'新品-禽类', price:138, annualTarget:800000 },
  { code:'NP002', name:'脆骨羊肉卷',           category:'newProduct', subGroup:'新品-肉卷', price:68,  annualTarget:500000 },
  { code:'NP003', name:'黑椒牛肉肠（儿童款）', category:'newProduct', subGroup:'新品-肉肠', price:19.8,annualTarget:400000 },
  { code:'NP004', name:'羊奶系列（酸奶/奶酪）',category:'newProduct', subGroup:'新品-乳制品', price:45, annualTarget:600000 },
  { code:'NP005', name:'哪哒尔端午礼盒（新品）',category:'newProduct', subGroup:'新品-节令', price:128, annualTarget:500000 },
  { code:'NP006', name:'预制菜（牛羊肉）',     category:'newProduct', subGroup:'新品-预制菜', price:58, annualTarget:500000 },
  { code:'NP007', name:'其他新品（待定）',      category:'newProduct', subGroup:'新品-其他',  price:0,   annualTarget:2200000 },
  // 新品小计 = 550万（财务总监确认）
]

// ── 非礼盒品类目标（来自1、2026年预算目标.xlsx）────────────
export interface NonGiftTarget {
  name: string
  target: number
  color: string
}
export const NON_GIFT_DEFAULTS: NonGiftTarget[] = [
  { name:'生鲜',     target: 28600000, color:'#36b37e' },
  { name:'熟食+其它', target:  8250000, color:'#ff7f50' },
  { name:'新品',     target:  5500000, color:'#a855f7' },
]

// ── 渠道目标（来自1、2026年预算目标.xlsx 第2页）─────────────
export interface ChannelTarget {
  code: string
  shortName: string
  fullName: string
  group: 'offline' | 'online'
  target: number
  openDate?: string
}
export const CHANNEL_DEFAULTS: ChannelTarget[] = [
  { code:'KXL', shortName:'克西路',    fullName:'克西路店（KXL）',        group:'offline', target:30000000 },
  { code:'BJL', shortName:'北京路',    fullName:'北京路店（BJL）',        group:'offline', target:23800000 },
  { code:'QNL', shortName:'青年路',    fullName:'青年路店（QNL）',        group:'offline', target:18200000 },
  { code:'HBL', shortName:'河北路',    fullName:'河北路店（HBL）',        group:'offline', target:13200000 },
  { code:'NHL', shortName:'南湖店',    fullName:'南湖店（NHL，新店）',    group:'offline', target:6000000, openDate:'2026-05-01' },
  { code:'DS',  shortName:'私域/抖音', fullName:'私域+有赞+抖音（DS）',   group:'online',  target:35600000 },
  { code:'TM',  shortName:'天猫京东',  fullName:'天猫京东（TM）',         group:'online',  target:17500000 },
]

// ── 渠道 × 品类 分配矩阵
// 来源：13、25年3月-26年2月各组织销售情况.xlsx + 流水数据实证
// 线下门店：生鲜比例高（日常到店购买），熟食也高（烤包子/卤味等）
// 线上渠道：礼盒占绝对主体（送礼属性），生鲜比例极低（冷链限制）
export interface ChannelCategoryRatio {
  channelCode: string
  gift: number
  fresh: number
  cooked: number
  newProduct: number
}
export const CHANNEL_CATEGORY_RATIOS_DEFAULT: ChannelCategoryRatio[] = [
  // 克西路（旗舰店）：礼盒+生鲜均衡，客单高
  { channelCode:'KXL', gift:0.58, fresh:0.30, cooked:0.08, newProduct:0.04 },
  // 北京路：商业区，礼盒略高
  { channelCode:'BJL', gift:0.60, fresh:0.28, cooked:0.08, newProduct:0.04 },
  // 青年路：社区型，生鲜比例较高
  { channelCode:'QNL', gift:0.62, fresh:0.26, cooked:0.08, newProduct:0.04 },
  // 河北路：小店，生鲜+熟食比例较高
  { channelCode:'HBL', gift:0.58, fresh:0.28, cooked:0.10, newProduct:0.04 },
  // 南湖新店：新区客户，生鲜起步比例更高
  { channelCode:'NHL', gift:0.52, fresh:0.33, cooked:0.10, newProduct:0.05 },
  // 私域/抖音：礼盒主体（送礼场景为主），生鲜有冷链配套
  { channelCode:'DS',  gift:0.82, fresh:0.10, cooked:0.05, newProduct:0.03 },
  // 天猫京东：标准化礼盒占比最高（电商天然礼盒属性），生鲜极少
  { channelCode:'TM',  gift:0.90, fresh:0.05, cooked:0.03, newProduct:0.02 },
]

// ── 各渠道月度销售系数
// 说明：
//   - 线下门店：古尔邦节（6月）是绝对高峰（本地节日），春节线下相对低
//   - 线上渠道：春节（2月）是最大爆发（全国送礼），古尔邦节相对低
//   - 南湖店：5月开业，4月系数=0，5月渐进
//   - 肉孜节（3月21日）：线下门店3月末有小高峰
export const CHANNEL_MONTH_FACTOR: Record<string, Record<number, number>> = {
  // 线下门店：古尔邦节本地最大，春节相对平稳
  KXL: { 4:1.0, 5:1.1, 6:3.2, 7:0.65, 8:0.60, 9:1.1, 10:1.8, 11:0.7, 12:0.85, 1:0.9, 2:1.8, 3:1.0 },
  BJL: { 4:1.0, 5:1.1, 6:3.0, 7:0.65, 8:0.60, 9:1.1, 10:1.8, 11:0.7, 12:0.85, 1:0.9, 2:1.8, 3:1.0 },
  QNL: { 4:1.0, 5:1.1, 6:2.8, 7:0.65, 8:0.60, 9:1.0, 10:1.7, 11:0.7, 12:0.85, 1:0.9, 2:1.8, 3:0.95},
  HBL: { 4:1.0, 5:1.1, 6:2.6, 7:0.65, 8:0.60, 9:1.0, 10:1.6, 11:0.7, 12:0.80, 1:0.9, 2:1.8, 3:0.95},
  NHL: { 4:0,   5:0.6, 6:2.0, 7:0.60, 8:0.55, 9:0.9, 10:1.5, 11:0.6, 12:0.75, 1:0.8, 2:1.5, 3:0.80},
  // 线上渠道：春节爆发最大，古尔邦节较低（本地节日线上无优势）
  DS:  { 4:1.0, 5:1.2, 6:2.0, 7:0.70, 8:0.65, 9:1.1, 10:1.8, 11:0.8, 12:0.90, 1:1.1, 2:4.5, 3:0.80},
  TM:  { 4:1.0, 5:1.3, 6:1.6, 7:0.70, 8:0.65, 9:1.1, 10:1.9, 11:0.8, 12:1.00, 1:1.1, 2:5.0, 3:0.80},
}
