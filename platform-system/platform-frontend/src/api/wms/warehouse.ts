import request from '@/utils/request'
import type { Warehouse, WarehouseLocation, PickingTask, Wave, PutawayTask, InventoryCount, PageResult } from '@/types'

// ==================== Warehouse Management ====================

/**
 * 分页查询仓库列表
 */
export function getWarehouseList(params: {
  current: number
  size: number
  warehouseName?: string
  warehouseType?: number
  status?: number
}) {
  return request.get<PageResult<Warehouse>>('/system/warehouse/page', { params })
}

/**
 * 查询所有启用的仓库
 */
export function getAllWarehouses() {
  return request.get<Warehouse[]>('/system/warehouse/list')
}

/**
 * 查询仓库详情
 */
export function getWarehouseDetail(id: number) {
  return request.get<Warehouse>(`/system/warehouse/${id}`)
}

/**
 * 创建仓库
 */
export function createWarehouse(data: Warehouse) {
  return request.post<number>('/system/warehouse', data)
}

/**
 * 更新仓库
 */
export function updateWarehouse(data: Warehouse) {
  return request.put<boolean>('/system/warehouse', data)
}

/**
 * 删除仓库
 */
export function deleteWarehouse(id: number) {
  return request.delete<boolean>(`/system/warehouse/${id}`)
}

// ==================== Location Management (库位管理 - 模拟API) ====================

/**
 * 分页查询库位列表
 */
export function getLocationList(params: {
  current: number
  size: number
  warehouseId?: number
  locationCode?: string
  locationType?: string
  status?: number
}) {
  // 模拟数据
  return Promise.resolve({
    records: [] as WarehouseLocation[],
    total: 0,
    size: params.size,
    current: params.current,
    pages: 0
  })
}

/**
 * 创建库位
 */
export function createLocation(data: WarehouseLocation) {
  return Promise.resolve({ data: 1 })
}

/**
 * 更新库位
 */
export function updateLocation(data: WarehouseLocation) {
  return Promise.resolve({ data: true })
}

/**
 * 删除库位
 */
export function deleteLocation(id: number) {
  return Promise.resolve({ data: true })
}

// ==================== Picking Management (拣货管理 - 模拟API) ====================

/**
 * 分页查询拣货任务
 */
export function getPickingTaskList(params: {
  current: number
  size: number
  taskNo?: string
  warehouseId?: number
  status?: string
}) {
  return Promise.resolve({
    records: [] as PickingTask[],
    total: 0,
    size: params.size,
    current: params.current,
    pages: 0
  })
}

/**
 * 创建拣货任务
 */
export function createPickingTask(data: PickingTask) {
  return Promise.resolve({ data: 1 })
}

/**
 * 开始拣货
 */
export function startPicking(taskId: number, picker: string) {
  return Promise.resolve({ data: true })
}

/**
 * 完成拣货
 */
export function completePicking(taskId: number) {
  return Promise.resolve({ data: true })
}

/**
 * 复核拣货
 */
export function checkPicking(taskId: number, checker: string) {
  return Promise.resolve({ data: true })
}

// ==================== Wave Management (波次管理 - 模拟API) ====================

/**
 * 分页查询波次
 */
export function getWaveList(params: {
  current: number
  size: number
  waveNo?: string
  warehouseId?: number
  status?: string
}) {
  return Promise.resolve({
    records: [] as Wave[],
    total: 0,
    size: params.size,
    current: params.current,
    pages: 0
  })
}

/**
 * 创建波次
 */
export function createWave(data: Wave) {
  return Promise.resolve({ data: 1 })
}

/**
 * 分配波次
 */
export function allocateWave(waveId: number) {
  return Promise.resolve({ data: true })
}

/**
 * 完成波次
 */
export function completeWave(waveId: number) {
  return Promise.resolve({ data: true })
}

// ==================== Putaway Management (上架管理 - 模拟API) ====================

/**
 * 分页查询上架任务
 */
export function getPutawayTaskList(params: {
  current: number
  size: number
  taskNo?: string
  warehouseId?: number
  status?: string
}) {
  return Promise.resolve({
    records: [] as PutawayTask[],
    total: 0,
    size: params.size,
    current: params.current,
    pages: 0
  })
}

/**
 * 创建上架任务
 */
export function createPutawayTask(data: PutawayTask) {
  return Promise.resolve({ data: 1 })
}

/**
 * 开始上架
 */
export function startPutaway(taskId: number, worker: string) {
  return Promise.resolve({ data: true })
}

/**
 * 完成上架
 */
export function completePutaway(taskId: number) {
  return Promise.resolve({ data: true })
}

// ==================== Inventory Count (库存盘点 - 模拟API) ====================

/**
 * 分页查询盘点任务
 */
export function getInventoryCountList(params: {
  current: number
  size: number
  countNo?: string
  warehouseId?: number
  status?: string
}) {
  return Promise.resolve({
    records: [] as InventoryCount[],
    total: 0,
    size: params.size,
    current: params.current,
    pages: 0
  })
}

/**
 * 创建盘点任务
 */
export function createInventoryCount(data: InventoryCount) {
  return Promise.resolve({ data: 1 })
}

/**
 * 开始盘点
 */
export function startCount(countId: number, counter: string) {
  return Promise.resolve({ data: true })
}

/**
 * 完成盘点
 */
export function completeCount(countId: number) {
  return Promise.resolve({ data: true })
}

/**
 * 复核盘点
 */
export function checkCount(countId: number, checker: string) {
  return Promise.resolve({ data: true })
}
