<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import type { Result } from '@/types'
import { ElMessage } from 'element-plus'

const stats = ref<any>({})

onMounted(async () => {
  try {
    const res = await request.get<Result<any>>('/admin/stats')
    stats.value = res.data.data
  } catch {}
})
</script>

<template>
  <div class="dashboard">
    <h2>仪表盘</h2>
    <div class="stats-grid">
      <div class="stat-card"><strong>¥{{ parseFloat(stats.revenue || 0).toFixed(2) }}</strong><span>总营收</span></div>
      <div class="stat-card"><strong>{{ stats.orderCount || 0 }}</strong><span>订单总数</span></div>
      <div class="stat-card"><strong>{{ stats.pendingOrders || 0 }}</strong><span>待发货</span></div>
      <div class="stat-card"><strong>{{ stats.productCount || 0 }}</strong><span>商品总数</span></div>
      <div class="stat-card"><strong>{{ stats.userCount || 0 }}</strong><span>用户总数</span></div>
    </div>
    <div class="cat-section" v-if="stats.categoryStats?.length">
      <h3>分类商品分布</h3>
      <div class="cat-stats">
        <div v-for="c in stats.categoryStats" :key="c.name" class="cat-stat-row">
          <span class="cs-name">{{ c.name }}</span>
          <div class="cs-bar"><div class="cs-fill" :style="{ width: Math.min(100, (c.count / (stats.productCount || 1)) * 100) + '%' }"></div></div>
          <span class="cs-count">{{ c.count }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.dashboard h2 { font-size:22px; margin:0 0 24px; }
.stats-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 16px; margin-bottom: 32px; }
.stat-card { background:#fff; border-radius:var(--radius-lg); padding:24px; box-shadow:var(--shadow-sm); display:flex; flex-direction:column; gap:8px; }
.stat-card strong { font-family:var(--font-price); font-size:30px; font-weight:700; color:#FF6B35; }
.stat-card span { font-size:14px; color:var(--text-secondary); }
.cat-section h3 { font-size:16px; margin:0 0 16px; }
.cat-stats { background:#fff; border-radius:var(--radius-lg); padding:20px; box-shadow:var(--shadow-sm); }
.cat-stat-row { display:flex; align-items:center; gap:12px; padding:8px 0; }
.cs-name { width:100px; font-size:13px; color:var(--text-body); }
.cs-bar { flex:1; height:10px; background:var(--border); border-radius:5px; overflow:hidden; }
.cs-fill { height:100%; background:var(--brand-gradient); border-radius:5px; transition:width .6s ease; }
.cs-count { width:40px; text-align:right; font-size:13px; font-weight:600; color:var(--text-dark); }
</style>
