export interface UserVO {
  id: number
  username: string
  nickname: string
  phone: string
  email: string
  avatar: string
  token: string
}

export interface ProductVO {
  id: number
  name: string
  description: string
  price: number
  stock: number
  image: string
  categoryId: number
  categoryName: string
  status: number
}

export interface OrderVO {
  id: number
  orderNo: string
  totalAmount: number
  status: number
  statusDesc: string
  receiverName: string
  receiverPhone: string
  receiverAddress: string
  remark: string
  items: OrderItemVO[]
  createTime: string
}

export interface OrderItemVO {
  productId: number
  productName: string
  productImage: string
  productPrice: number
  quantity: number
  totalPrice: number
}

export interface CategoryVO {
  id: number
  name: string
  parentId: number
  sortOrder: number
  children: CategoryVO[]
}

export interface PageResult<T> {
  total: number
  pages: number
  current: number
  size: number
  records: T[]
}

export interface Result<T> {
  code: number
  msg: string
  data: T
  timestamp: number
}

export interface CartItem {
  productId: number
  productName: string
  productImage: string
  productPrice: number
  quantity: number
}
