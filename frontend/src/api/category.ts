import request from '@/utils/request'
import type { Result, CategoryVO } from '@/types'

export const getCategoryTree = () =>
  request.get<Result<CategoryVO[]>>('/category/tree')
