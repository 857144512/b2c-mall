<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProductDetail } from '@/api/product'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import { PictureFilled } from '@element-plus/icons-vue'
import type { ProductVO, Result } from '@/types'
import { ElMessage, ElRate } from 'element-plus'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()
const product = ref<ProductVO | null>(null)
const buyQuantity = ref(1)
const reviews = ref<any[]>([])
const reviewForm = ref({ rating: 5, content: '' })
const submitting = ref(false)

const fetchReviews = async () => {
  if (!product.value) return
  try { const res = await request.get<Result<any[]>>(`/review/product/${product.value.id}`); reviews.value = res.data.data } catch {}
}
const avgRating = () => {
  if (!reviews.value.length) return 0
  return (reviews.value.reduce((s: number, r: any) => s + r.rating, 0) / reviews.value.length).toFixed(1)
}

onMounted(async () => {
  try {
    const id = Number(route.params.id)
    const res = await getProductDetail(id)
    product.value = res.data
    fetchReviews()
  } catch { ElMessage.error('商品不存在'); router.push('/') }
})

const addToCart = () => {
  if (!product.value) return
  cartStore.addItem(product.value, buyQuantity.value)
  ElMessage.success('已加入购物车')
}

const submitReview = async () => {
  if (!userStore.isLoggedIn()) { ElMessage.warning('请先登录'); return }
  if (!reviewForm.value.content.trim()) { ElMessage.warning('请输入评价内容'); return }
  submitting.value = true
  try {
    await request.post('/review', { productId: product.value?.id, rating: reviewForm.value.rating, content: reviewForm.value.content })
    ElMessage.success('评价成功'); reviewForm.value = { rating: 5, content: '' }; fetchReviews()
  } catch {} finally { submitting.value = false }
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
        <div class="d-price"><span class="price-now">¥{{ product.price }}</span></div>
        <p class="d-stock">库存: {{ product.stock }} 件</p>
        <div class="d-actions">
          <el-input-number v-model="buyQuantity" :min="1" :max="product.stock" size="large" />
          <el-button type="primary" size="large" @click="addToCart" :disabled="product.stock <= 0">
            {{ product.stock > 0 ? '加入购物车' : '已售罄' }}
          </el-button>
        </div>
      </div>
    </div>

    <!-- 评价区 -->
    <div class="reviews-section">
      <h3>商品评价 <span class="avg" v-if="reviews.length">⭐ {{ avgRating() }} ({{ reviews.length }}条)</span></h3>
      <div v-if="reviews.length" class="review-list">
        <div v-for="r in reviews" :key="r.id" class="review-item">
          <div class="rv-hd"><strong>{{ r.username }}</strong><span class="rv-stars">{"⭐".repeat(r.rating)}</span><span class="rv-time">{{ r.createTime?.substring(0,10) }}</span></div>
          <p class="rv-content">{{ r.content }}</p>
        </div>
      </div>
      <div v-else class="no-reviews">暂无评价，成为第一个评价的人吧</div>
      <div class="review-form" v-if="userStore.isLoggedIn()">
        <h4>发表评价</h4>
        <div class="rv-rating"><span>评分：</span><el-rate v-model="reviewForm.rating" /></div>
        <el-input v-model="reviewForm.content" type="textarea" :rows="2" placeholder="写下你的使用感受..." />
        <el-button type="primary" size="small" :loading="submitting" @click="submitReview" style="margin-top:8px">发表评价</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.detail-page { max-width: 1000px; margin: 0 auto; }
.detail-main { display: flex; gap: 48px; background: #fff; border-radius: var(--radius-xl); padding: 40px; box-shadow: var(--shadow-sm); margin-bottom: 32px; }
.detail-image { width: 440px; height: 440px; flex-shrink: 0; display: flex; align-items: center; justify-content: center; background: #FAFAFA; border-radius: var(--radius-lg); overflow: hidden; }
.detail-image img { width: 100%; height: 100%; object-fit: cover; }
.detail-info { flex: 1; display: flex; flex-direction: column; gap: 16px; }
.d-cat { font-size: 13px; color: var(--brand-start); font-weight: 500; }
.detail-info h1 { font-size: 26px; font-weight: 700; color: var(--text-dark); margin: 0; }
.d-desc { font-size: 15px; color: var(--text-secondary); line-height: 1.8; margin: 0; }
.price-now { font-family: var(--font-price); font-size: 36px; font-weight: 700; color: #FF6B35; }
.d-stock { font-size: 14px; color: var(--text-secondary); margin: 0; }
.d-actions { display: flex; align-items: center; gap: 16px; margin-top: 8px; }

.reviews-section { background: #fff; border-radius: var(--radius-lg); padding: 32px; box-shadow: var(--shadow-sm); }
.reviews-section h3 { font-size: 18px; margin: 0 0 20px; display: flex; align-items: baseline; gap: 12px; }
.avg { font-size: 14px; color: var(--text-secondary); font-weight: 400; }
.review-item { padding: 16px 0; border-bottom: 1px solid var(--border); }
.rv-hd { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; font-size: 13px; }
.rv-stars { color: #F1C40F; }
.rv-time { color: var(--placeholder); margin-left: auto; }
.rv-content { font-size: 14px; color: var(--text-body); line-height: 1.6; margin: 0; }
.no-reviews { text-align: center; padding: 40px 0; color: var(--placeholder); font-size: 14px; }
.review-form { margin-top: 24px; padding-top: 20px; border-top: 1px solid var(--border); }
.review-form h4 { font-size: 15px; margin: 0 0 12px; }
.rv-rating { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; font-size: 14px; }
</style>
