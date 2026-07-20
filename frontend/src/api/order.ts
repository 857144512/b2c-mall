import request from '@/utils/request'
import type { Result, PageResult, OrderVO } from '@/types'

export interface OrderCreateItem { productId: number; quantity: number }
export interface OrderCreateParams {
  items: OrderCreateItem[]
  receiverName: string
  receiverPhone: string
  receiverAddress: string
  remark?: string
}

export const createOrder = (params: OrderCreateParams) =>
  request.post<Result<OrderVO>>('/order/create', params)

export const getOrderDetail = (id: number) =>
  request.get<Result<OrderVO>>(`/order/${id}`)

export const getOrderList = (pageNum: number = 1, pageSize: number = 10, status?: number) =>
  request.get<Result<PageResult<OrderVO>>>('/order/list', { params: { pageNum, pageSize, status } })

export const cancelOrder = (id: number) =>
  request.post<Result<void>>(`/order/${id}/cancel`)

export const payOrder = (id: number) =>
  request.post<Result<void>>(`/order/${id}/pay`)

export const confirmOrder = (id: number) =>
  request.post<Result<void>>(`/order/${id}/confirm`)
