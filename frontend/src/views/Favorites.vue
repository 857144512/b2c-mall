<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import type { Result, PageResult, ProductVO } from '@/types'
import { PictureFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const products = ref<ProductVO[]>([])
const total = ref(0)
const pageNum = ref(1)

const fetch = async () => {
  try {
    const res = await request.get<Result<PageResult<ProductVO>>>(`/favorite/list?pageNum=${pageNum.value}`)
    products.value = res.data.data.records; total.value = res.data.data.total
  } catch {}
}
const goDetail = (id: number) => router.push(`/product/${id}`)
const toggle = async (productId: number) => {
  await request.post('/favorite/toggle', { productId })
  ElMessage.success('已取消收藏'); fetch()
}
onMounted(fetch)
</script>

<template>
  <div class="fav-page">
    <h2>我的收藏</h2>
    <div v-if="!products.length" class="empty"><p>还没有收藏商品</p><el-button type="primary" @click="router.push('/')">去逛逛</el-button></div>
    <div class="product-grid" v-else>
      <div v-for="p in products" :key="p.id" class="product-card" @click="goDetail(p.id)">
        <div class="img-wrap"><img v-if="p.image" :src="p.image" /><el-icon v-else :size="48" color="#BDC3C7"><PictureFilled /></el-icon></div>
        <div class="info"><span class="p-name">{{ p.name }}</span><span class="p-price">¥{{ p.price }}</span></div>
        <el-button size="small" type="danger" @click.stop="toggle(p.id)" style="position:absolute;top:8px;right:8px;">取消收藏</el-button>
      </div>
    </div>
    <div class="pagination" v-if="total>10"><el-pagination background layout="prev,pager,next" :total="total" :page-size="10" v-model:current-page="pageNum" @current-change="fetch" /></div>
  </div>
</template>

<style scoped>
.fav-page h2 { font-size:22px; margin:0 0 24px; }
.empty { text-align:center; padding:80px 0; }
.empty p { color:var(--text-secondary); margin-bottom:16px; }
.product-grid { display:grid; grid-template-columns:repeat(4,1fr); gap:20px; }
.product-card { background:#fff; border-radius:var(--radius-lg); overflow:hidden; cursor:pointer; border:1px solid var(--border); transition:all var(--transition); position:relative; }
.product-card:hover { box-shadow:var(--shadow-card-hover); transform:translateY(-4px); }
.img-wrap { height:180px; display:flex; align-items:center; justify-content:center; background:#FAFAFA; }
.img-wrap img { width:100%; height:100%; object-fit:cover; }
.info { padding:14px; display:flex; flex-direction:column; gap:6px; }
.p-name { font-size:14px; font-weight:600; color:var(--text-dark); }
.p-price { font-family:var(--font-price); font-size:18px; font-weight:700; color:#FF6B35; }
.pagination { display:flex; justify-content:center; margin-top:24px; }
</style>
