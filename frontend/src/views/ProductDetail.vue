<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProductDetail } from '@/api/product'
import { useCartStore } from '@/stores/cart'
import { PictureFilled } from '@element-plus/icons-vue'
import type { ProductVO } from '@/types'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const product = ref<ProductVO | null>(null)
const buyQuantity = ref(1)

onMounted(async () => {
  try {
    const id = Number(route.params.id)
    const res = await getProductDetail(id)
    product.value = res.data
  } catch { ElMessage.error('商品不存在'); router.push('/') }
})

const addToCart = () => {
  if (!product.value) return
  cartStore.addItem(product.value, buyQuantity.value)
  ElMessage.success('已加入购物车')
}
</script>

<template>
  <div class="detail-page" v-if="product">
    <div class="detail-main">
      <div class="detail-image">
        <img v-if="product.image" :src="product.image" :alt="product.name" />
        <el-icon v-else :size="80" color="#BDC3C7"><PictureFilled /></el-icon>
      </div>
      <div class="detail-info">
        <span class="d-cat" v-if="product.categoryName">{{ product.categoryName }}</span>
        <h1>{{ product.name }}</h1>
        <p class="d-desc">{{ product.description }}</p>
        <div class="d-price">
          <span class="price-now">¥{{ product.price }}</span>
        </div>
        <p class="d-stock" :class="{ low: product.stock < 10 }">
          库存: {{ product.stock }} 件
          <span v-if="product.stock < 10 && product.stock > 0" class="stock-low">（库存紧张）</span>
        </p>
        <div class="d-actions">
          <el-input-number v-model="buyQuantity" :min="1" :max="product.stock" size="large" />
          <el-button type="primary" size="large" @click="addToCart" :disabled="product.stock <= 0">
            {{ product.stock > 0 ? '加入购物车' : '已售罄' }}
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.detail-page { max-width: 1000px; margin: 0 auto; }
.detail-main { display: flex; gap: 48px; background: #fff; border-radius: var(--radius-xl); padding: 40px; box-shadow: var(--shadow-sm); }
.detail-image { width: 440px; height: 440px; flex-shrink: 0; display: flex; align-items: center; justify-content: center; background: #FAFAFA; border-radius: var(--radius-lg); overflow: hidden; }
.detail-image img { width: 100%; height: 100%; object-fit: cover; }
.detail-info { flex: 1; display: flex; flex-direction: column; gap: 16px; }
.d-cat { font-size: 13px; color: var(--brand-start); font-weight: 500; }
.detail-info h1 { font-size: 26px; font-weight: 700; color: var(--text-dark); margin: 0; line-height: 1.3; }
.d-desc { font-size: 15px; color: var(--text-secondary); line-height: 1.8; margin: 0; }
.d-price { margin: 8px 0; }
.price-now { font-family: var(--font-price); font-size: 36px; font-weight: 700; color: #FF6B35; }
.d-stock { font-size: 14px; color: var(--text-secondary); margin: 0; }
.d-stock.low { color: var(--danger); }
.stock-low { font-size: 12px; }
.d-actions { display: flex; align-items: center; gap: 16px; margin-top: 12px; }
</style>
