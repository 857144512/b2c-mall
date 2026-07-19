import request from '@/utils/request'
import type { Result, PageResult, ProductVO } from '@/types'

export const getProductList = (params: {
  keyword?: string
  categoryId?: number
  pageNum?: number
  pageSize?: number
}) =>
  request.get<Result<PageResult<ProductVO>>>('/product/list', { params })

export const getProductDetail = (id: number) =>
  request.get<Result<ProductVO>>(`/product/${id}`)
