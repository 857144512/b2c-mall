import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { CartItem, ProductVO } from '@/types'

export const useCartStore = defineStore('cart', () => {
  const items = ref<CartItem[]>(JSON.parse(localStorage.getItem('cart') || '[]'))

  const totalCount = computed(() => items.value.reduce((sum, i) => sum + i.quantity, 0))

  const totalPrice = computed(() =>
    items.value.reduce((sum, i) => sum + i.productPrice * i.quantity, 0)
  )

  const persist = () => {
    localStorage.setItem('cart', JSON.stringify(items.value))
  }

  const addItem = (product: ProductVO, quantity: number = 1) => {
    const existing = items.value.find(i => i.productId === product.id)
    if (existing) {
      existing.quantity += quantity
    } else {
      items.value.push({
        productId: product.id,
        productName: product.name,
        productImage: product.image,
        productPrice: product.price,
        quantity,
      })
    }
    persist()
  }

  const removeItem = (productId: number) => {
    items.value = items.value.filter(i => i.productId !== productId)
    persist()
  }

  const updateQuantity = (productId: number, quantity: number) => {
    const item = items.value.find(i => i.productId === productId)
    if (item) {
      item.quantity = quantity
    }
    persist()
  }

  const clearCart = () => {
    items.value = []
    persist()
  }

  return { items, totalCount, totalPrice, addItem, removeItem, updateQuantity, clearCart }
})
