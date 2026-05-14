import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export interface Notification {
  id: string
  type: 'warning' | 'info' | 'success' | 'error'
  category: 'inventory' | 'order' | 'system' | 'logistics' | 'mall'
  title: string
  content: string
  time: string
  read: boolean
  link?: string
}

export const useNotificationStore = defineStore('notification', () => {
  const notifications = ref<Notification[]>([
    {
      id: '1',
      type: 'warning',
      category: 'inventory',
      title: '库存预警',
      content: '商品【无线蓝牙耳机Pro】库存不足，当前剩余12件，低于安全库存50件',
      time: '2分钟前',
      read: false,
      link: '/inventory/stock'
    },
    {
      id: '2',
      type: 'info',
      category: 'order',
      title: '新采购订单',
      content: '采购订单 PO-20260226-001 已创建，等待审批确认',
      time: '15分钟前',
      read: false,
      link: '/oms/purchase'
    },
    {
      id: '3',
      type: 'success',
      category: 'order',
      title: '订单已发货',
      content: '销售订单 SO-20260226-088 已通过顺丰速运发货，运单号 SF1234567890',
      time: '32分钟前',
      read: false,
      link: '/oms/sales-order'
    },
    {
      id: '4',
      type: 'warning',
      category: 'inventory',
      title: '批次即将过期',
      content: '仓库B区商品批次 BATCH-2026-001 将于3天后到期，请及时处理',
      time: '1小时前',
      read: false,
      link: '/inventory/stock'
    },
    {
      id: '5',
      type: 'info',
      category: 'logistics',
      title: '物流状态更新',
      content: '订单 SO-20260226-075 已到达上海转运中心，预计明日送达',
      time: '2小时前',
      read: true,
      link: '/logistics/tracking'
    },
    {
      id: '6',
      type: 'success',
      category: 'mall',
      title: '线上订单',
      content: '今日线上商城新增 28 笔订单，销售额 ¥15,680，同比增长 12%',
      time: '3小时前',
      read: true,
      link: '/mall/orders'
    },
    {
      id: '7',
      type: 'error',
      category: 'system',
      title: '系统告警',
      content: '数据库连接池使用率达到85%，建议检查是否存在慢查询',
      time: '4小时前',
      read: true,
      link: '/settings'
    },
    {
      id: '8',
      type: 'info',
      category: 'order',
      title: '退货申请',
      content: '客户【上海贸易有限公司】提交退货申请，订单 SO-20260225-112，退货金额 ¥2,340',
      time: '5小时前',
      read: true,
      link: '/oms/sales-order'
    },
    {
      id: '9',
      type: 'warning',
      category: 'inventory',
      title: '入库异常',
      content: '采购单 PO-20260225-008 入库数量与采购数量不符，差异 5 件，请核实',
      time: '昨天 18:30',
      read: true,
      link: '/inventory/inbound'
    },
    {
      id: '10',
      type: 'success',
      category: 'system',
      title: '系统备份完成',
      content: '每日数据库自动备份已完成，备份文件大小 2.3GB，存储至云端',
      time: '昨天 02:00',
      read: true
    }
  ])

  const unreadCount = computed(() => notifications.value.filter(n => !n.read).length)

  const markAsRead = (id: string) => {
    const n = notifications.value.find(n => n.id === id)
    if (n) n.read = true
  }

  const markAllAsRead = () => {
    notifications.value.forEach(n => (n.read = true))
  }

  const deleteNotification = (id: string) => {
    notifications.value = notifications.value.filter(n => n.id !== id)
  }

  const clearAll = () => {
    notifications.value = []
  }

  const addNotification = (n: Omit<Notification, 'id' | 'read' | 'time'>) => {
    notifications.value.unshift({
      ...n,
      id: Date.now().toString(),
      read: false,
      time: '刚刚'
    })
  }

  return { notifications, unreadCount, markAsRead, markAllAsRead, deleteNotification, clearAll, addNotification }
})
