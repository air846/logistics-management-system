import request from './request'

// 订单相关类型定义
export interface OrderQuery {
  page?: number
  size?: number
  orderNo?: string
  customerName?: string
  customerPhone?: string
  status?: number
  sourceAddress?: string
  destinationAddress?: string
  createdAtStart?: string
  createdAtEnd?: string
  sortField?: string
  sortDirection?: string
}

export interface OrderCreate {
  customerId: number
  customerName: string
  customerPhone: string
  sourceAddress: string
  sourceContact: string
  sourcePhone: string
  destinationAddress: string
  destinationContact: string
  destinationPhone: string
  estimatedFee: number
  totalWeight: number
  totalVolume: number
  requiredDeliveryTime?: string
  remarks?: string
}

export interface OrderUpdate extends OrderCreate {
  id: number
  status?: number
  version: number
}

export interface OrderInfo {
  id: number
  orderNo: string
  customerId: number
  customerName: string
  customerPhone: string
  sourceAddress: string
  sourceContact: string
  sourcePhone: string
  destinationAddress: string
  destinationContact: string
  destinationPhone: string
  status: number
  statusName: string
  estimatedFee: number
  totalWeight: number
  totalVolume: number
  requiredDeliveryTime?: string
  remarks?: string
  createdAt: string
  updatedAt: string
  createdBy: string
  updatedBy: string
  version: number
}

export interface PageResponse<T> {
  records: T[]
  total: number
  current: number
  size: number
  pages: number
}

// 分页查询订单
export const queryOrders = (params: OrderQuery) => {
  return request.get<any, { code: number; data: PageResponse<OrderInfo>; message: string }>('/orders', { params })
}

// 根据ID查询订单详情
export const getOrderById = (id: number) => {
  return request.get<any, { code: number; data: OrderInfo; message: string }>(`/orders/${id}`)
}

// 创建订单
export const createOrder = (data: OrderCreate) => {
  return request.post<any, { code: number; data: OrderInfo; message: string }>('/orders', data)
}

// 更新订单
export const updateOrder = (id: number, data: OrderUpdate) => {
  return request.put<any, { code: number; data: OrderInfo; message: string }>(`/orders/${id}`, data)
}

// 删除订单
export const deleteOrder = (id: number) => {
  return request.delete<any, { code: number; message: string }>(`/orders/${id}`)
}

// 更新订单状态
export const updateOrderStatus = (id: number, status: number) => {
  return request.patch<any, { code: number; message: string }>(`/orders/${id}/status`, null, {
    params: { status }
  })
}

// 订单状态选项
export const ORDER_STATUS_OPTIONS = [
  { value: 1, label: '待处理', color: 'warning' },
  { value: 2, label: '已确认', color: 'primary' },
  { value: 3, label: '已分配', color: 'info' },
  { value: 4, label: '运输中', color: 'success' },
  { value: 5, label: '已送达', color: 'success' },
  { value: 6, label: '已完成', color: 'success' },
  { value: 9, label: '已取消', color: 'danger' }
]

// 获取状态标签类型
export const getStatusTagType = (status: number) => {
  const option = ORDER_STATUS_OPTIONS.find(item => item.value === status)
  return option?.color || 'info'
}
