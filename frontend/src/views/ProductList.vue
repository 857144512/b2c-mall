<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProductList } from '@/api/product'
import { getCategoryTree } from '@/api/category'
import { Search, PictureFilled } from '@element-plus/icons-vue'
import type { ProductVO, CategoryVO } from '@/types'

const route = useRoute()
const router = useRouter()
const products = ref<ProductVO[]>([])
const categories = ref<CategoryVO[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const keyword = ref('')
const selectedCategoryId = ref<number | undefined>()

const fetchCategories = async () => {
  try { const res = await getCategoryTree(); categories.value = res.data } catch {}
}
const fetchProducts = async () => {
  try {
    const res = await getProductList({
      keyword: keyword.value || undefined,
      categoryId: selectedCategoryId.value,
      pageNum: pageNum.value, pageSize: pageSize.value,
    })
    products.value = res.data.records; total.value = res.data.total
  } catch {}
}
const onSearch = () => { pageNum.value = 1; fetchProducts() }
const onCategoryChange = (catId: string) => {
  selectedCategoryId.value = catId ? Number(catId) : undefined
  pageNum.value = 1; fetchProducts()
}
const onPageChange = (page: number) => { pageNum.value = page; fetchProducts() }
const goDetail = (id: number) => router.push(`/product/${id}`)

onMounted(async () => {
  keyword.value = (route.query.keyword as string) || ''
  selectedCategoryId.value = route.query.categoryId ? Number(route.query.categoryId) : undefined
  await fetchCategories(); fetchProducts()
})
watch(() => route.query, (q) => {
  keyword.value = (q.keyword as string) || ''
  selectedCategoryId.value = q.categoryId ? Number(q.categoryId) : undefined
  pageNum.value = 1; fetchProducts()
})
</script>

<template>
  <div class="product-list-page">
    <aside class="sidebar">
      <h3>商品分类</h3>
      <div class="cat-list">
        <div class="cat-item" :class="{ active: !selectedCategoryId }"
          @click="onCategoryChange('')">全部分类</div>
        <template v-for="cat in categories" :key="cat.id">
          <div class="cat-item cat-parent" :class="{ active: selectedCategoryId === cat.id }"
            @click="onCategoryChange(String(cat.id))">{{ cat.name }}</div>
          <div v-for="child in cat.children" :key="child.id"
            class="cat-item cat-child" :class="{ active: selectedCategoryId === child.id }"
            @click="onCategoryChange(String(child.id))">{{ child.name }}</div>
        </template>
      </div>
    </aside>
    <div class="main-area">
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索商品..." size="large" clearable
          @keyup.enter="onSearch"><template #prefix><el-icon><Search /></el-icon></template></el-input>
        <el-button type="primary" size="large" @click="onSearch">搜索</el-button>
      </div>
      <div class="product-grid">
        <div v-for="p in products" :key="p.id" class="product-card card-lift animate-in" @click="goDetail(p.id)">
          <div class="product-img-wrap">
            <img v-if="p.image" :src="p.image" :alt="p.name" />
            <el-icon v-else :size="48" color="#BDC3C7"><PictureFilled /></el-icon>
          </div>
          <div class="product-info">
            <span class="p-cat" v-if="p.categoryName">{{ p.categoryName }}</span>
            <span class="p-name">{{ p.name }}</span>
            <span class="p-price"><b>¥</b>{{ p.price }}</span>
          </div>
        </div>
      </div>
      <div v-if="!products.length" class="empty-hint">未找到相关商品</div>
      <div class="pagination" v-if="total > pageSize">
        <el-pagination background layout="prev, pager, next"
          :total="total" :page-size="pageSize" v-model:current-page="pageNum"
          @current-change="onPageChange" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.product-list-page { display: flex; gap: 24px; }
.sidebar {
  width: 220px; flex-shrink: 0; background: #fff;
  border-radius: var(--radius-lg); padding: 20px 0;
  box-shadow: var(--shadow-sm); max-height: calc(100vh - 108px); overflow-y: auto;
  position: sticky; top: 88px;
}
.sidebar h3 { font-size: 16px; font-weight: 600; padding: 0 20px 16px; margin: 0; border-bottom: 1px solid var(--border); }
.cat-item {
  padding: 10px 20px; cursor: pointer; font-size: 14px; color: var(--text-body);
  transition: all var(--transition);
}
.cat-item:hover { color: var(--brand-start); background: rgba(255,107,53,0.04); }
.cat-item.active { color: var(--brand-start); font-weight: 600; background: rgba(255,107,53,0.08); }
.cat-child { padding-left: 36px; font-size: 13px; }
.cat-parent { font-weight: 500; margin-top: 4px; }
.main-area { flex: 1; min-width: 0; }
.search-bar { display: flex; gap: 12px; margin-bottom: 24px; }
.product-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }
.product-card {
  background: #fff; border-radius: var(--radius-lg); overflow: hidden;
  cursor: pointer; border: 1px solid var(--border); transition: all var(--transition);
}
.product-card:hover { box-shadow: var(--shadow-card-hover); transform: translateY(-4px); border-color: var(--brand-start); }
.product-img-wrap { height: 200px; display: flex; align-items: center; justify-content: center; background: #FAFAFA; }
.product-img-wrap img { width: 100%; height: 100%; object-fit: cover; }
.product-info { padding: 16px; display: flex; flex-direction: column; gap: 6px; }
.p-cat { font-size: 11px; color: var(--brand-start); }
.p-name { font-size: 14px; font-weight: 600; color: var(--text-dark); }
.p-price { font-family: var(--font-price); font-size: 20px; font-weight: 700; color: #FF6B35; }
.p-price b { font-size: 13px; }
.empty-hint { text-align: center; padding: 48px 0; color: var(--placeholder); font-size: 15px; }
.pagination { display: flex; justify-content: center; margin-top: 32px; }
</style>
