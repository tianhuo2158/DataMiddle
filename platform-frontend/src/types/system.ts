// System Module Type Definitions

// 角色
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

// 权限
export interface Permission {
  id?: number
  permissionName: string
  permissionCode: string
  resourceType: string // menu-菜单 button-按钮 api-接口
  url?: string
  method?: string
  parentId?: number
  sortOrder?: number
  status: number
  createTime?: string
  updateTime?: string
  children?: Permission[]
}

// 菜单
export interface Menu {
  id?: number
  menuCode: string
  menuName: string
  menuType: number // 1-目录 2-菜单 3-按钮
  parentId: number
  path?: string
  component?: string
  icon?: string
  sortOrder?: number
  visible?: number // 0-隐藏 1-显示
  status: number
  permissionId?: number
  children?: Menu[]
  createTime?: string
  updateTime?: string
}

// 部门
export interface Department {
  id?: number
  deptCode: string
  deptName: string
  parentId: number
  leader?: string
  phone?: string
  email?: string
  sortOrder?: number
  status: number
  children?: Department[]
  createTime?: string
  updateTime?: string
}

// 用户
export interface User {
  id?: number
  username: string
  nickname: string
  password?: string
  email?: string
  phone?: string
  deptId?: number
  status: number
  isAdmin?: number
  createTime?: string
  updateTime?: string
}

// 商品
export interface Product {
  id?: number
  productCode: string
  productName: string
  productType: number // 1-原料 2-半成品 3-成品 4-耗材
  productTypeName?: string
  categoryId?: number
  brand?: string
  productSpec?: string
  specification?: string
  productImage?: string
  unit: string
  barcode?: string
  standardCost?: number
  salePrice?: number
  minStock?: number
  maxStock?: number
  shelfLifeDays?: number
  status: number
  statusName?: string
  remark?: string
  createTime?: string
  updateTime?: string
  createBy?: string
  updateBy?: string
}

// 库存
export interface StockVO {
  id?: number
  warehouseId?: number
  warehouseName?: string
  productId?: number
  productCode?: string
  productName?: string
  productType?: string
  productTypeName?: string
  unit?: string
  legalEntityId?: number
  legalEntityName?: string
  availableQuantity?: number
  lockedQuantity?: number
  inTransitQuantity?: number
  totalQuantity?: number
  minStock?: number
  maxStock?: number
  alertStatus?: number // 0-正常 1-低库存 2-超库存
  alertMessage?: string
  updateTime?: string
}

// 采购入库单
export interface PurchaseInbound {
  id?: number
  inboundNo?: string
  supplierId?: number
  supplierName?: string
  warehouseId?: number
  warehouseName?: string
  status?: string
  totalAmount?: number
  totalQty?: number
  approver?: string
  approveTime?: string
  remark?: string
  createTime?: string
  updateTime?: string
  items?: PurchaseInboundItem[]
}

export interface PurchaseInboundItem {
  id?: number
  inboundId?: number
  productId?: number
  productCode?: string
  productName?: string
  unit?: string
  planQty?: number
  actualQty?: number
  unitPrice?: number
  amount?: number
}

// 销售出库单
export interface SalesOutbound {
  id?: number
  outboundNo?: string
  orderId?: number
  warehouseId?: number
  warehouseName?: string
  status?: string
  outboundUser?: string
  outboundTime?: string
  remark?: string
  createTime?: string
  updateTime?: string
}

// OMS订单
export interface OmsOrder {
  id?: number
  omsOrderNo?: string
  platformOrderNo?: string
  platformType?: string
  orderStatus?: number
  orderStatusName?: string
  buyerNick?: string
  receiverName?: string
  receiverPhone?: string
  receiverAddress?: string
  totalAmount?: number
  payAmount?: number
  payTime?: string
  createTime?: string
  updateTime?: string
}
