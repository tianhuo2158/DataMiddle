export interface LoginForm {
  username: string
  password: string
}

export interface LoginResponse {
  accessToken: string
  refreshToken?: string
  userId: number
  username: string
  realName?: string
}

export interface UserInfo {
  id: number
  username: string
  nickname?: string
  email?: string
  phone?: string
}

export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp?: number
}

// ============================================
// System Management Types
// ============================================

// Role
export interface Role {
  id?: number
  roleName: string
  roleCode: string
  description?: string
  sortOrder?: number
  status: number
  createTime?: string
  updateTime?: string
}

export interface RoleQueryParams {
  current: number
  size: number
  roleName?: string
  roleCode?: string
  status?: number
}

// Permission
export interface Permission {
  id: number
  permissionName: string
  permissionCode: string
  permissionType: string
  status: number
  sortOrder?: number
  createTime?: string
}

export interface PermissionQueryParams {
  current: number
  size: number
  permissionName?: string
  permissionCode?: string
  status?: number
}

// Menu
export interface Menu {
  id?: number
  menuCode?: string
  menuName: string
  menuType: number  // 1-Directory, 2-Menu, 3-Button
  parentId?: number
  path?: string
  component?: string
  icon?: string
  sortOrder?: number
  visible?: number  // 0-Hidden, 1-Visible
  status: number  // 0-Disabled, 1-Enabled
  permissionId?: number
  children?: Menu[]
  createTime?: string
  updateTime?: string
}

// Department
export interface Department {
  id?: number
  parentId?: number
  deptName: string
  deptCode: string
  leader?: string
  phone?: string
  email?: string
  sortOrder?: number
  status: number
  children?: Department[]
  createTime?: string
}

// User
export interface User {
  id?: number
  username: string
  password?: string
  realName?: string
  nickname?: string
  email?: string
  phone?: string
  avatar?: string
  gender?: number  // 0-Unknown, 1-Male, 2-Female
  deptId?: number
  deptName?: string
  status: number  // 0-Disabled, 1-Enabled
  isAdmin?: number  // 0-No, 1-Yes
  lastLoginTime?: string
  lastLoginIp?: string
  createTime?: string
  updateTime?: string
}

export interface UserQueryParams {
  current: number
  size: number
  username?: string
  realName?: string
  status?: number
  deptId?: number
}

export interface ResetPasswordRequest {
  userId: number
  newPassword: string
}

export interface AssignRolesRequest {
  userId: number
  roleIds: number[]
}

// Product (Master Data)
export interface Product {
  id?: number
  productCode: string
  productName: string
  productType?: string
  productSpec?: string
  unit?: string
  category?: string
  purchasePrice?: number
  salePrice?: number
  status: number  // 0-Disabled, 1-Enabled
  legalEntityId?: number
  statusName?: string
  createTime?: string
  updateTime?: string
  createBy?: string
  updateBy?: string
}

export interface ProductQueryParams {
  current: number
  size: number
  productName?: string
  productType?: string
  status?: number
}

// Customer (Master Data)
export interface Customer {
  id?: number
  customerCode: string
  customerName: string
  customerType?: number  // 1-Offline, 2-Online, 3-Distributor, 4-Other
  contactPerson?: string
  contactPhone?: string
  contactAddress?: string
  province?: string
  city?: string
  district?: string
  creditLimit?: number
  status: number  // 0-Disabled, 1-Enabled
  remark?: string
  syncToWdt?: number
  syncToWms?: number
  createTime?: string
  updateTime?: string
  createBy?: string
  updateBy?: string
}

export interface CustomerQueryParams {
  current: number
  size: number
  customerName?: string
  customerType?: number
  status?: number
}

// Supplier (Master Data)
export interface Supplier {
  id?: number
  supplierCode: string
  supplierName: string
  supplierType?: number  // 1-Raw Material, 2-Factory, 3-Other
  contactPerson?: string
  contactPhone?: string
  contactAddress?: string
  bankName?: string
  bankAccount?: string
  paymentTerms?: string
  creditRating?: number  // 1-Excellent, 2-Good, 3-Fair, 4-Poor
  status: number  // 0-Disabled, 1-Enabled
  remark?: string
  syncToWdt?: number
  createTime?: string
  updateTime?: string
  createBy?: string
  updateBy?: string
}

export interface SupplierQueryParams {
  current: number
  size: number
  supplierName?: string
  supplierType?: number
  status?: number
}

// Stock (Inventory Module)
export interface Stock {
  id?: number
  warehouseId: number
  warehouseName?: string
  productId: number
  productCode?: string
  productName?: string
  productType?: string
  productTypeName?: string
  unit?: string
  legalEntityId: number
  legalEntityName?: string
  availableQuantity: number
  lockedQuantity: number
  inTransitQuantity: number
  totalQuantity: number
  minStock?: number
  maxStock?: number
  alertStatus?: number  // 0-Normal, 1-Below Min, 2-Above Max
  alertMessage?: string
  updateTime?: string
}

export interface StockQueryParams {
  current: number
  size: number
  warehouseId?: number
  productId?: number
  productCode?: string
  productName?: string
  legalEntityId?: number
  productType?: number
  alertType?: number  // 1-Below Min, 2-Above Max
}

export interface StockStatistics {
  totalProducts: number
  totalQuantity: number
  totalValue: number
  alertCount: number
  lowStockCount: number
  overStockCount: number
}

export interface StockAdjustment {
  id?: number
  warehouseId: number
  productId: number
  adjustmentType: string  // IN, OUT
  quantity: number
  reasonCode: number
  reasonName?: string
  beforeQuantity?: number
  afterQuantity?: number
  remark?: string
  createTime?: string
  createBy?: string
}

export interface StockAlert {
  id?: number
  warehouseId: number
  warehouseName?: string
  productId: number
  productCode?: string
  productName?: string
  alertType: number  // 1-Below Min, 2-Above Max
  alertLevel: string  // INFO, WARNING, CRITICAL
  currentQuantity: number
  thresholdQuantity: number
  status: number  // 0-Unhandled, 1-Handled, 2-Ignored
  handler?: string
  handleTime?: string
  handleRemark?: string
  createTime?: string
}

export interface BatchStock {
  id?: number
  batchNo: string
  warehouseId: number
  warehouseName?: string
  productId: number
  productCode?: string
  productName?: string
  legalEntityId: number
  availableQuantity: number
  lockedQuantity: number
  inboundDate?: string
  expiryDate?: string
  daysToExpiry?: number
  ageInDays?: number
  updateTime?: string
}

export interface StockLock {
  id?: number
  lockNo: string
  warehouseId: number
  productId: number
  legalEntityId: number
  lockedQuantity: number
  docType: string
  docNo: string
  expireTime?: string
  status: number  // 0-Locked, 1-Consumed, 2-Expired
  createTime?: string
}

// Purchase Inbound (采购入库)
export interface PurchaseInbound {
  id?: number
  inboundNo: string
  inspectionId?: number
  receiptId?: number
  orderId?: number
  requestId?: number
  supplierId: number
  supplierName?: string
  warehouseId: number
  warehouseName?: string
  inboundType: string
  inboundDate?: string
  operatorId?: number
  operatorName?: string
  totalAmount: number
  freightAmount?: number
  otherAmount?: number
  totalCost?: number
  status: string  // PENDING-待审核, APPROVED-已审核, COMPLETED-已入库, CANCELLED-已取消
  auditorId?: number
  auditorName?: string
  auditTime?: string
  auditRemark?: string
  legalEntityId: number
  remark?: string
  createdBy?: string
  createdTime?: string
  updatedBy?: string
  updatedTime?: string
}

// Sales Outbound (销售出库)
export interface SalesOutbound {
  id?: number
  outboundNo: string
  orderId: number
  orderNo?: string
  warehouseId: number
  warehouseName?: string
  outboundType: number
  status: string  // PENDING-待审核, AUDITED-已审核, COMPLETED-已出库, CANCELLED-已取消
  totalQuantity: number
  auditUser?: string
  auditTime?: string
  outboundUser?: string
  outboundTime?: string
  remark?: string
  createBy?: string
  createTime?: string
  updateTime?: string
}

// Stock Transfer (库存调拨)
export interface StockTransfer {
  id?: number
  transferNo: string
  legalEntityId: number
  outWarehouseId: number
  outWarehouseName?: string
  inWarehouseId: number
  inWarehouseName?: string
  transferType: number  // 1-正常调拨, 2-紧急调拨
  status: number  // 1-待审核, 2-已审核, 3-调出中, 4-已完成, 5-已取消
  totalQty: number
  totalAmount: number
  applyPerson?: string
  applyTime?: string
  auditPerson?: string
  auditTime?: string
  outPerson?: string
  outTime?: string
  inPerson?: string
  inTime?: string
  remark?: string
  createTime?: string
  updateTime?: string
}

export interface TransferDetail {
  productId: number
  productCode?: string
  productName?: string
  transferQty: number
  unitPrice?: number
  amount?: number
  remark?: string
}

export interface TransferRequest {
  legalEntityId: number
  outWarehouseId: number
  inWarehouseId: number
  transferType: number
  applyPerson: string
  remark?: string
  details: TransferDetail[]
}

// Stock Analysis Types

// Turnover Analysis
export interface TurnoverAnalysis {
  id?: number
  warehouseId: number
  warehouseName?: string
  productId: number
  productCode?: string
  productName?: string
  periodType: string  // DAILY, WEEKLY, MONTHLY, QUARTERLY, YEARLY
  startDate: string
  endDate: string
  beginningStock: number
  endingStock: number
  avgStock: number
  outboundQty: number
  turnoverRate: number
  turnoverDays: number
  turnoverRating: string  // EXCELLENT, GOOD, NORMAL, LOW, POOR
  suggestion?: string
  analysisDate?: string
}

// ABC Analysis
export interface AbcAnalysisItem {
  productId: number
  productCode?: string
  productName?: string
  category: string  // A, B, C
  quantity: number
  value: number
  percentage: number
  cumulativePercentage: number
  turnoverRate?: number
  suggestion?: string
}

export interface AbcAnalysisResult {
  totalProducts: number
  totalValue: number
  aCategory: {
    count: number
    value: number
    percentage: number
  }
  bCategory: {
    count: number
    value: number
    percentage: number
  }
  cCategory: {
    count: number
    value: number
    percentage: number
  }
  items: AbcAnalysisItem[]
}

// Obsolete Stock Analysis
export interface ObsoleteStock {
  id?: number
  warehouseId: number
  warehouseName?: string
  productId: number
  productCode?: string
  productName?: string
  currentStock: number
  stockValue: number
  lastOutboundDate?: string
  daysWithoutSale: number
  obsoleteLevel: string  // LOW, MEDIUM, HIGH, CRITICAL
  disposalSuggestion?: string
  analysisDate?: string
}

// Stock Age Analysis
export interface StockAgeItem {
  ageRange: string  // 0-30, 31-60, 61-90, 91-180, 180+
  quantity: number
  value: number
  percentage: number
  productCount: number
}

export interface StockAgeAnalysisResult {
  totalQuantity: number
  totalValue: number
  ageDistribution: StockAgeItem[]
  oldStockWarning: {
    over90Days: number
    over180Days: number
    over365Days: number
  }
}

// Cost Analysis
export interface CostAnalysisItem {
  warehouseId?: number
  warehouseName?: string
  productId?: number
  productCode?: string
  productName?: string
  quantity: number
  costValue: number
  marketValue: number
  profitMargin: number
}

// Slow Moving Analysis
export interface SlowMovingProduct {
  productId: number
  productCode?: string
  productName?: string
  warehouseId: number
  warehouseName?: string
  currentStock: number
  avgDailySales: number
  daysToSellOut: number
  slowMovingDays: number
  suggestion: string
}

// ==================== OMS Order Types ====================

// OMS Order (订单中心聚合订单)
export interface OmsOrder {
  id?: number
  omsOrderNo: string
  platformOrderNo: string
  platformType: string  // TAOBAO, JD, PDD, MEITUAN, YOUZAN
  buyerNick?: string
  buyerId?: string
  receiverName: string
  receiverPhone: string
  receiverProvince?: string
  receiverCity?: string
  receiverDistrict?: string
  receiverAddress: string
  totalAmount: number
  payAmount: number
  freight?: number
  freightAmount?: number
  discountAmount?: number
  orderStatus: number  // 1-待处理, 2-已路由, 3-已推送, 4-已完成, 5-异常
  payStatus: number  // 1-未支付, 2-已支付
  payTime?: string
  platformCreateTime?: string
  buyerMessage?: string
  remark?: string
  routedWarehouseId?: number
  routedLegalEntityId?: number
  routingReason?: string
  routingTime?: string
  pushedToPlatform?: boolean
  platformOrderId?: number
  pushTime?: string
  pushError?: string
  parentOrderId?: number
  createTime?: string
  updateTime?: string
  createBy?: string
  updateBy?: string
  items?: OmsOrderItem[]
}

export interface OmsOrderItem {
  id?: number
  orderId: number
  productId: number
  productCode?: string
  productName: string
  skuId?: string
  skuName?: string
  quantity: number
  unitPrice: number
  totalPrice: number
  discountAmount?: number
  actualPrice: number
}

// Purchase Order (采购订单)
export interface PurchaseOrder {
  id?: number
  legalEntityId: number
  orderNo: string
  orderDate: string
  requisitionId?: number
  requisitionNo?: string
  supplierId: number
  supplierName?: string
  supplierContact?: string
  supplierPhone?: string
  orderType: string
  paymentMethod: string
  paymentTerm?: number
  currency?: string
  exchangeRate?: number
  totalAmount: number
  discountAmount?: number
  freightAmount?: number
  taxAmount?: number
  finalAmount: number
  requiredDate?: string
  promisedDate?: string
  status: number  // 0-草稿, 1-待审批, 2-已审批, 3-部分收货, 4-已完成, 9-已取消
  approvalStatus?: string
  currentApprovalLevel?: number
  requiredApprovalLevel?: number
  sentToSupplier?: boolean
  sentTime?: string
  confirmedBySupplier?: boolean
  confirmTime?: string
  buyer?: string
  buyerPhone?: string
  department?: string
  deliveryAddress?: string
  warehouseId?: number
  warehouseName?: string
  remark?: string
  attachmentUrl?: string
  createTime?: string
  updateTime?: string
  createBy?: string
  updateBy?: string
}

export interface PurchaseOrderItem {
  id?: number
  orderId: number
  productId: number
  productCode?: string
  productName?: string
  specification?: string
  unit?: string
  quantity: number
  unitPrice: number
  totalPrice: number
  taxRate?: number
  taxAmount?: number
  discountRate?: number
  discountAmount?: number
  finalPrice: number
  requiredDate?: string
  promisedDate?: string
  receivedQuantity?: number
  qualifiedQuantity?: number
  remark?: string
}

export interface PurchaseOrderApproval {
  id?: number
  orderId: number
  approvalLevel: number
  approver?: string
  approvalStatus: string  // PENDING, APPROVED, REJECTED
  approvalTime?: string
  approvalRemark?: string
}

// Sales Order (销售订单)
export interface SalesOrder {
  id?: number
  orderNo: string
  customerId: number
  customerName?: string
  legalEntityId: number
  orderDate: string
  expectedDeliveryDate?: string
  warehouseId: number
  totalAmount: number
  status: number  // 0-草稿, 1-待审核, 2-已审核, 3-部分出库, 4-全部出库, 9-已取消
  remark?: string
  auditStatus?: number  // 0-待审核, 1-已审核, 2-审核拒绝
  approveBy?: string
  approveTime?: string
  auditRemark?: string
  wdtPushStatus?: number  // 0-未推送, 1-已推送, 2-推送失败
  wdtOrderNo?: string
  logisticsCode?: string
  logisticsName?: string
  trackingNo?: string
  shippedTime?: string
  deliveredTime?: string
  createTime?: string
  updateTime?: string
  createBy?: string
  updateBy?: string
  deleted?: number
}

export interface SalesOrderItem {
  id?: number
  orderId: number
  productId: number
  productCode?: string
  productName?: string
  specification?: string
  unit?: string
  quantity: number
  unitPrice: number
  totalPrice: number
  discountRate?: number
  discountAmount?: number
  finalPrice: number
  deliveredQuantity?: number
  remark?: string
}

// ==================== WMS Warehouse Management Types ====================

// Warehouse (仓库信息)
export interface Warehouse {
  id?: number
  groupCode?: string
  warehouseCode: string
  warehouseName: string
  warehouseType: number  // 1-成品库, 2-原料库, 3-中转库
  legalEntityId: number
  legalEntityName?: string
  manager?: string
  contactPhone?: string
  address?: string
  province?: string
  city?: string
  district?: string
  priority?: number  // 1-10, 数字越小优先级越高
  status: number  // 1-启用, 0-禁用
  remark?: string
  createTime?: string
  updateTime?: string
}

// Warehouse Location (库位信息)
export interface WarehouseLocation {
  id?: number
  warehouseId: number
  warehouseName?: string
  locationCode: string
  locationName: string
  locationType: string  // NORMAL-普通, PICKING-拣货, RECEIVING-收货, STAGING-暂存
  zoneCode?: string  // 库区编码
  zoneName?: string  // 库区名称
  aisle?: string  // 巷道
  shelf?: string  // 货架
  level?: number  // 层
  position?: number  // 位
  capacity?: number  // 容量
  currentQty?: number  // 当前数量
  occupancyRate?: number  // 占用率
  temperature?: number  // 温度
  humidity?: number  // 湿度
  status: number  // 1-可用, 2-已满, 3-锁定, 4-禁用
  remark?: string
  createTime?: string
  updateTime?: string
}

// Picking Task (拣货任务)
export interface PickingTask {
  id?: number
  taskNo: string
  waveNo?: string  // 波次号
  warehouseId: number
  warehouseName?: string
  orderNo: string
  orderType: string  // SALES-销售, TRANSFER-调拨, PRODUCTION-生产
  taskType: string  // SINGLE-单品拣货, BATCH-批量拣货, ZONE-分区拣货
  priority: number  // 1-5, 数字越小优先级越高
  status: string  // PENDING-待拣货, PICKING-拣货中, PICKED-已拣货, CHECKED-已复核, COMPLETED-已完成, CANCELLED-已取消
  picker?: string  // 拣货员
  pickStartTime?: string
  pickEndTime?: string
  checker?: string  // 复核员
  checkTime?: string
  totalQty: number
  pickedQty?: number
  remark?: string
  createTime?: string
  updateTime?: string
  items?: PickingTaskItem[]
}

export interface PickingTaskItem {
  id?: number
  taskId: number
  productId: number
  productCode?: string
  productName?: string
  locationCode?: string
  requiredQty: number
  pickedQty?: number
  status: string  // PENDING, PICKED, SHORT
}

// Wave (波次)
export interface Wave {
  id?: number
  waveNo: string
  warehouseId: number
  warehouseName?: string
  waveType: string  // NORMAL-普通, EXPRESS-加急, PRIORITY-优先
  status: string  // PENDING-待分配, ALLOCATED-已分配, PICKING-拣货中, COMPLETED-已完成, CANCELLED-已取消
  totalOrders: number
  totalQty: number
  totalTasks?: number
  completedTasks?: number
  startTime?: string
  endTime?: string
  remark?: string
  createTime?: string
  updateTime?: string
}

// Putaway Task (上架任务)
export interface PutawayTask {
  id?: number
  taskNo: string
  warehouseId: number
  warehouseName?: string
  sourceType: string  // PURCHASE-采购, RETURN-退货, TRANSFER-调拨
  sourceNo: string
  taskType: string  // NORMAL-普通, PRIORITY-优先
  status: string  // PENDING-待上架, PUTTING-上架中, COMPLETED-已完成, CANCELLED-已取消
  worker?: string  // 上架员
  startTime?: string
  endTime?: string
  totalQty: number
  putawayQty?: number
  remark?: string
  createTime?: string
  updateTime?: string
  items?: PutawayTaskItem[]
}

export interface PutawayTaskItem {
  id?: number
  taskId: number
  productId: number
  productCode?: string
  productName?: string
  fromLocation?: string
  toLocation?: string
  requiredQty: number
  putawayQty?: number
  status: string  // PENDING, COMPLETED
}

// Inventory Count (库存盘点)
export interface InventoryCount {
  id?: number
  countNo: string
  warehouseId: number
  warehouseName?: string
  countType: string  // FULL-全盘, CYCLE-循环, SPOT-抽盘
  status: string  // PENDING-待盘点, COUNTING-盘点中, CHECKED-已复核, COMPLETED-已完成, CANCELLED-已取消
  countDate: string
  counter?: string  // 盘点员
  checker?: string  // 复核员
  totalItems: number
  countedItems?: number
  differenceItems?: number
  remark?: string
  createTime?: string
  updateTime?: string
  items?: InventoryCountItem[]
}

export interface InventoryCountItem {
  id?: number
  countId: number
  productId: number
  productCode?: string
  productName?: string
  locationCode?: string
  bookQty: number  // 账面数量
  actualQty?: number  // 实际数量
  differenceQty?: number  // 差异数量
  status: string  // PENDING, COUNTED, CONFIRMED
  remark?: string
}

// ==================== Logistics Management Types ====================

// Logistics Company (物流公司)
export interface LogisticsCompany {
  id?: number
  companyCode: string
  companyName: string
  apiType: string  // KDNIAO/TAOBAO/CUSTOM
  apiKey?: string
  apiSecret?: string
  trackingUrlTemplate?: string
  isEnabled: number  // 0-禁用, 1-启用
  sortOrder?: number
  remark?: string
  createdTime?: string
  updatedTime?: string
  createdBy?: string
  updatedBy?: string
}

// Logistics Track (物流轨迹)
export interface LogisticsTrack {
  id?: number
  deliveryId?: number
  trackingNo: string
  companyCode: string
  companyName: string
  logisticsState: string  // NO_TRACK/RECEIVED/IN_TRANSIT/DELIVERING/DELIVERED/PROBLEM
  logisticsStateDesc?: string
  traceContent?: string  // JSON
  lastTraceTime?: string
  lastTraceDesc?: string
  lastUpdateTime?: string
  createdTime?: string
  details?: LogisticsTraceDetail[]
}

// Logistics Trace Detail (物流轨迹明细)
export interface LogisticsTraceDetail {
  id?: number
  traceId?: number
  trackingNo: string
  traceTime: string
  traceStatus: string
  traceDesc: string
  traceLocation?: string
  operator?: string
  createdTime?: string
}

// Delivery Receipt (签收记录)
export interface DeliveryReceipt {
  id?: number
  deliveryId: number
  deliveryNo: string
  orderId?: number
  orderNo?: string
  signPerson: string
  signPhone?: string
  signTime: string
  signLocation?: string
  signImage?: string
  signType: string  // NORMAL/PROXY/REJECTION
  signRemark?: string
  createdTime?: string
}

// Sales Delivery (销售发货单)
export interface SalesDelivery {
  id?: number
  deliveryNo: string
  orderId: number
  orderNo?: string
  warehouseId?: number
  warehouseName?: string
  logisticsCompany?: string
  logisticsNo?: string
  logisticsCode?: string
  status: number  // 1-待发货, 2-已发货, 3-运输中, 4-已签收, 9-已取消
  deliveryTime?: string
  signTime?: string
  remark?: string
  createTime?: string
  updateTime?: string
}

// Logistics Config (物流配置)
export interface LogisticsConfig {
  id?: number
  logisticsCode: string
  logisticsName: string
  apiUrl?: string
  apiKey?: string
  apiSecret?: string
  isEnabled: number  // 0-禁用, 1-启用
  sortOrder?: number
  remark?: string
  createTime?: string
  updateTime?: string
}

// ==================== Mall Shop Types ====================

// Mall Product List VO
export interface MallProductList {
  id: number
  productCode: string
  productName: string
  specification?: string
  unit?: string
  salePrice: number
  image?: string
  stock: number
  categoryName?: string
}

// Mall Product Detail VO
export interface MallProductDetail {
  id: number
  productCode: string
  productName: string
  specification?: string
  unit?: string
  salePrice: number
  description?: string
  images: string[]
  stock: number
  categoryName?: string
  attributes?: Record<string, any>
}

// Mall Cart
export interface MallCart {
  id?: number
  userId: number
  productId: number
  productName: string
  productImage?: string
  productPrice: number
  quantity: number
  selected: number  // 0-未选中, 1-已选中
  specification?: string
  stock?: number
  createTime?: string
  updateTime?: string
}

// Mall Order
export interface MallOrder {
  id?: number
  orderNo: string
  userId: number
  userLevelCode?: string
  totalAmount: number
  memberDiscount?: number
  couponDiscount?: number
  pointsDiscount?: number
  freightAmount?: number
  payAmount: number
  couponId?: number
  userCouponId?: number
  usePoints?: number
  rewardPoints?: number
  pointsRatio?: number
  status: string  // PENDING/PAID/SHIPPED/COMPLETED/CANCELLED
  payStatus: number  // 0-未支付, 1-已支付
  payTime?: string
  receiverName: string
  receiverPhone: string
  receiverProvince?: string
  receiverCity?: string
  receiverDistrict?: string
  receiverAddress: string
  remark?: string
  cancelReason?: string
  createTime?: string
  updateTime?: string
}

// Mall Order Item
export interface MallOrderItem {
  id?: number
  orderId: number
  productId: number
  productName: string
  productImage?: string
  productPrice: number
  quantity: number
  totalPrice: number
  specification?: string
}

// Mall Member
export interface MallMember {
  id?: number
  openid?: string
  unionId?: string
  nickname?: string
  avatarUrl?: string
  gender?: number  // 0-未知, 1-男, 2-女
  phone?: string
  memberLevel?: number  // 1-普通, 2-银卡, 3-金卡, 4-钻卡
  totalPoints?: number
  availablePoints?: number
  usedPoints?: number
  totalOrders?: number
  totalAmount?: number
  status?: number  // 0-禁用, 1-正常
  createTime?: string
  updateTime?: string
  lastLoginTime?: string
}

// WX Login Request
export interface WxLoginRequest {
  code: string
  nickname?: string
  avatarUrl?: string
  gender?: number
  phone?: string
}

// WX Login Response
export interface WxLoginResponse {
  token: string
  refreshToken?: string
  userInfo: MallMember
  expiresIn?: number
}

// ==================== Report & Analysis Types ====================

// Stock Cost Analysis
export interface StockCostAnalysisVO {
  totalCost: number
  totalQuantity: number
  averageUnitCost: number
  items: StockCostItem[]
  summary?: {
    totalValue: number
    totalProducts: number
    averageCost: number
  }
}

export interface StockCostItem {
  groupKey: string
  groupName: string
  totalCost: number
  totalQuantity: number
  averageUnitCost: number
  percentage?: number
}

// Stock Turnover Analysis
export interface StockTurnoverAnalysisVO {
  overallTurnoverRate: number
  averageDays: number
  totalSales: number
  averageInventory: number
  items: TurnoverItem[]
  rating?: string
}

export interface TurnoverItem {
  groupKey: string
  groupName: string
  turnoverRate: number
  averageDays: number
  sales: number
  avgInventory: number
  rating?: string
}

// ABC Analysis
export interface AbcAnalysisVO {
  totalValue: number
  totalQuantity: number
  categoryA: AbcCategoryDetail
  categoryB: AbcCategoryDetail
  categoryC: AbcCategoryDetail
  items: AbcAnalysisItem[]
}

export interface AbcCategoryDetail {
  count: number
  value: number
  valuePercentage: number
  quantityPercentage: number
}

export interface AbcAnalysisItem {
  productCode: string
  productName: string
  quantity: number
  unitCost: number
  totalValue: number
  valuePercentage: number
  cumulativePercentage: number
  category: string  // A/B/C
}

// Stock Age Analysis
export interface StockAgeAnalysisVO {
  totalQuantity: number
  totalCost: number
  ageRanges: StockAgeRange[]
  items?: StockAgeItem[]
}

export interface StockAgeRange {
  ageRange: string
  quantity: number
  cost: number
  percentage: number
  products: number
}

export interface StockAgeItem {
  productCode: string
  productName: string
  quantity: number
  ageDays: number
  ageRange: string
  cost?: number
}

// Stock Distribution
export interface StockDistributionVO {
  totalQuantity: number
  totalValue: number
  items: DistributionItem[]
}

export interface DistributionItem {
  key: string
  name: string
  quantity: number
  value: number
  percentage: number
  products?: number
}

// Slow Moving Analysis
export interface SlowMovingProductVO {
  totalProducts: number
  totalQuantity: number
  totalValue: number
  items: SlowMovingItem[]
}

export interface SlowMovingItem {
  productCode: string
  productName: string
  warehouseName: string
  quantity: number
  daysSinceLastMove: number
  estimatedValue: number
  suggestion: string
}

// Stock Forecast
export interface StockForecastVO {
  productCode: string
  productName: string
  currentStock: number
  averageDailySales: number
  forecastDemand: number
  suggestedPurchase: number
  safetyStock: number
  stockoutRisk: string
  forecastMethod: string
}

// Inventory Turnover Analysis Entity
export interface InventoryTurnoverAnalysis {
  id?: number
  warehouseId?: number
  warehouseName?: string
  productId?: number
  productCode?: string
  productName?: string
  analysisPeriod?: string
  periodStartDate?: string
  periodEndDate?: string
  avgInventory?: number
  salesQuantity?: number
  turnoverRate?: number
  turnoverDays?: number
  abcCategory?: string
  rating?: string
  suggestion?: string
  createdTime?: string
}

// Pagination Response
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}
