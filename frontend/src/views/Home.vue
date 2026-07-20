<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getProductList } from '@/api/product'
import { getCategoryTree } from '@/api/category'
import type { ProductVO, CategoryVO } from '@/types'
import request from "@/utils/request"
import type { Result } from "@/types"
import { PictureFilled } from '@element-plus/icons-vue'

const router = useRouter()
const products = ref<ProductVO[]>([])
const categories = ref<CategoryVO[]>([])
const banners = ref<any[]>([])
const brands = ref<any[]>([])
const currentBanner = ref(0)
let bannerTimer: any = null

onMounted(async () => {
  try {
    const [prodRes, catRes] = await Promise.all([
      getProductList({ pageNum: 1, pageSize: 8 }),
      getCategoryTree(),
    ])
    products.value = prodRes.data.records
    categories.value = catRes.data
  } catch {}

    try { const br = await request.get<Result<any[]>>("/content/banners"); banners.value = br.data.data } catch {}
    try { const bd = await request.get<Result<any[]>>("/brand/list"); brands.value = bd.data.data } catch {}
    bannerTimer = setInterval(() => { if (banners.value.length) currentBanner.value = (currentBanner.value + 1) % banners.value.length }, 4000)
})

onUnmounted(() => { if (bannerTimer) clearInterval(bannerTimer) })

const goDetail = (id: number) => router.push(`/product/${id}`)
const goCategory = (id: number) => router.push(`/products?categoryId=${id}`)
</script>

<template>
  <div class="home-page">
    <!-- Banner轮播 -->
    <section v-if="banners.length" class="banner-section">
      <div class="banner-track">
        <div v-for="(b, i) in banners" :key="b.id" class="banner-item" :class="{ active: currentBanner === i }" @click="b.linkUrl && router.push(b.linkUrl)">
          <div class="banner-bg" :style="{ background: [&apos;linear-gradient(135deg,#FF6B35,#FFB088)&apos;,&apos;linear-gradient(135deg,#4A4A6A,#6C6C8A)&apos;,&apos;linear-gradient(135deg,#2ECC71,#58D68D)&apos;][i] }">
            <h3>{{ b.title || &apos;精选好物&apos; }}</h3>
          </div>
        </div>
      </div>
      <div class="banner-dots"><span v-for="(b,i) in banners" :key="i" :class="{ active: currentBanner === i }" @click="currentBanner = i"></span></div>
    </section>
    <!-- Hero Banner -->
    <section class="hero">
      <div class="hero-content">
        <h1>发现属于你的<br />每一件好物</h1>
        <p class="hero-sub">精选全球品质好货，让生活更有温度</p>
      </div>
      <div class="hero-stats">
        <div class="stat"><strong>1000+</strong><span>精选商品</span></div>
        <div class="stat"><strong>50万+</strong><span>信赖用户</span></div>
        <div class="stat"><strong>24h</strong><span>极速发货</span></div>
      </div>
    </section>

    <!-- 分类导航 -->
    <section v-if="categories.length" class="section">
      <div class="section-header">
        <h2>热门分类</h2>
        <router-link to="/products" class="section-more">查看全部 →</router-link>
      </div>
      <div class="category-grid">
        <div v-for="cat in categories.slice(0, 3)" :key="cat.id" class="category-card card-lift animate-in" @click="goCategory(cat.id)">
          <span class="cat-icon">{{ { '电子产品': '📱', '服装鞋帽': '👗', '家居生活': '🏠', '美妆个护': '💄', '运动户外': '⚽', '食品生鲜': '🍜' }[cat.name] || '📦' }}</span>
          <span class="cat-name">{{ cat.name }}</span>
          <span class="cat-count" v-if="cat.children?.length">{{ cat.children.length }} 个子分类</span>
        </div>
      </div>
    </section>

    <!-- 推荐商品 -->
    <section class="section">
      <div class="section-header">
        <h2>为你推荐</h2>
        <router-link to="/products" class="section-more">查看更多 →</router-link>
      </div>
      <div class="product-grid">
        <div v-for="p in products" :key="p.id" class="product-card card-lift animate-in" @click="goDetail(p.id)">
          <div class="product-img-wrap">
            <img v-if="p.image" :src="p.image" :alt="p.name" />
            <el-icon v-else :size="48" color="#BDC3C7"><PictureFilled /></el-icon>
          </div>
          <div class="product-info">
            <span class="product-category" v-if="p.categoryName">{{ p.categoryName }}</span>
            <span class="product-name">{{ p.name }}</span>
            <div class="product-bottom">
              <span class="product-price"><span class="price-symbol">¥</span>{{ p.price }}</span>
              <span class="product-stock" v-if="p.stock > 0">库存 {{ p.stock }}</span>
            </div>
          </div>
        </div>
      </div>
      <div v-if="!products.length" class="empty-hint">暂无商品上架，敬请期待</div>
    </section>
  </div>
</template>

<style scoped>
/* Hero */
.hero {
  background: linear-gradient(135deg, #FF6B35 0%, #FFB088 40%, #FFE8D6 100%);
  border-radius: var(--radius-xl);
  padding: 64px 48px;
  margin-bottom: 48px;
  display: flex; justify-content: space-between; align-items: center;
  position: relative; overflow: hidden;
}
.hero::after {
  content: ''; position: absolute; right: -60px; top: -40px;
  width: 300px; height: 300px;
  background: rgba(255,255,255,0.15); border-radius: 50%;
}
.hero-content { position: relative; z-index: 1; }
.hero h1 {
  font-size: 48px; font-weight: 800; line-height: 1.2;
  color: #fff; margin: 0 0 16px; text-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.hero-sub { font-size: 18px; color: rgba(255,255,255,0.9); margin: 0; }
.hero-stats { display: flex; gap: 48px; position: relative; z-index: 1; }
.stat { text-align: center; }
.stat strong { display: block; font-size: 32px; font-weight: 800; color: #fff; }
.stat span { font-size: 13px; color: rgba(255,255,255,0.8); margin-top: 4px; display: block; }

/* Section */
.section { margin-bottom: 48px; }
.section-header {
  display: flex; justify-content: space-between; align-items: baseline;
  margin-bottom: 20px;
}
.section-header h2 {
  font-size: 24px; font-weight: 700; color: var(--text-dark);
  margin: 0; position: relative; padding-left: 16px;
}
.section-header h2::before {
  content: ''; position: absolute; left: 0; top: 4px; bottom: 4px;
  width: 4px; background: var(--brand-gradient); border-radius: 2px;
}
.section-more { font-size: 14px; color: var(--brand-start); text-decoration: none; }

/* Category Grid */
.category-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.category-card {
  background: #fff; border-radius: var(--radius-lg); padding: 24px;
  cursor: pointer; border: 1px solid var(--border);
  transition: all var(--transition); display: flex; flex-direction: column; gap: 8px;
}
.category-card:hover {
  box-shadow: var(--shadow-md); transform: translateY(-2px);
  border-color: var(--brand-start);
}
.cat-icon { font-size: 32px; }
.cat-name { font-size: 17px; font-weight: 600; color: var(--text-dark); }
.cat-count { font-size: 12px; color: var(--text-secondary); }

/* Product Grid */
.product-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }
.product-card {
  background: #fff; border-radius: var(--radius-lg);
  overflow: hidden; cursor: pointer;
  border: 1px solid var(--border);
  transition: all var(--transition);
}
.product-card:hover {
  box-shadow: var(--shadow-card-hover); transform: translateY(-4px);
  border-color: var(--brand-start);
}
.product-img-wrap {
  height: 200px; display: flex; align-items: center; justify-content: center;
  background: #FAFAFA; overflow: hidden;
}
.product-img-wrap img { width: 100%; height: 100%; object-fit: cover; transition: transform var(--transition); }
.product-card:hover .product-img-wrap img { transform: scale(1.05); }
.product-info { padding: 16px; display: flex; flex-direction: column; gap: 8px; }
.product-category { font-size: 11px; color: var(--brand-start); text-transform: uppercase; letter-spacing: .5px; }
.product-name { font-size: 15px; font-weight: 600; color: var(--text-dark); line-height: 1.4; }
.product-bottom { display: flex; justify-content: space-between; align-items: baseline; }
.product-price { font-family: var(--font-price); font-size: 22px; font-weight: 700; color: #FF6B35; }
.price-symbol { font-size: 14px; font-weight: 600; }
.product-stock { font-size: 12px; color: var(--text-secondary); }

.empty-hint { text-align: center; color: var(--placeholder); padding: 48px 0; font-size: 15px; }
</style>

/* Banner */
.banner-section { margin-bottom: 32px; border-radius: var(--radius-xl); overflow: hidden; position: relative; }
.banner-track { display: flex; }
.banner-item { flex: 0 0 100%; cursor: pointer; display: none; }
.banner-item.active { display: block; animation: fadeIn .5s ease; }
.banner-bg { padding: 64px 48px; color: #fff; }
.banner-bg h3 { font-size: 32px; margin: 0; }
.banner-dots { display: flex; justify-content: center; gap: 8px; padding: 12px; position: absolute; bottom: 0; width: 100%; }
.banner-dots span { width: 10px; height: 10px; border-radius: 50%; background: rgba(255,255,255,.4); cursor: pointer; transition: all var(--transition); }
.banner-dots span.active { background: #fff; width: 24px; border-radius: 5px; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }

/* Brand strip */
.brand-strip { display: flex; gap: 16px; margin-bottom: 48px; overflow-x: auto; padding-bottom: 8px; }
.brand-item { flex-shrink: 0; background: #fff; border-radius: var(--radius-lg); padding: 16px 28px; cursor: pointer; border: 1px solid var(--border); transition: all var(--transition); text-align: center; font-weight: 600; font-size: 15px; }
.brand-item:hover { box-shadow: var(--shadow-md); border-color: var(--brand-start); }
