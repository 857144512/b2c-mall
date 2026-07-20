<script setup lang="ts">
import { useRoute } from 'vue-router'
const route = useRoute()
</script>

<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <h3>管理后台</h3>
      <router-link to="/admin" class="side-link" :class="{ active: route.name === 'AdminDashboard' }">📊 仪表盘</router-link>
      <router-link to="/admin/orders" class="side-link" :class="{ active: route.name === 'AdminOrders' }">📦 订单管理</router-link>
      <router-link to="/admin/products" class="side-link" :class="{ active: route.name === 'AdminProducts' }">🛍 商品管理</router-link>
      <router-link to="/admin/brands" class="side-link" :class="{ active: route.name === 'AdminBrands' }">🏷 品牌管理</router-link>
      <router-link to="/admin/banners" class="side-link" :class="{ active: route.name === 'AdminBanners' }">🎯 Banner管理</router-link>
      <router-link to="/admin/users" class="side-link" :class="{ active: route.name === 'AdminUsers' }">👥 用户管理</router-link>
      <router-link to="/admin/categories" class="side-link" :class="{ active: route.name === 'AdminCategories' }">📁 分类管理</router-link>
      <router-link to="/" class="side-link back-link">← 返回商城</router-link>
    </aside>
    <main class="admin-main"><router-view /></main>
  </div>
</template>

<style scoped>
.admin-layout { display: flex; min-height: calc(100vh - 64px); }
.admin-sidebar { width: 220px; flex-shrink: 0; background: linear-gradient(180deg, #1A1A2E, #2D2D3F); padding: 24px 0; display: flex; flex-direction: column; gap: 4px; }
.admin-sidebar h3 { color: rgba(255,255,255,0.5); font-size: 13px; padding: 0 24px 16px; margin: 0; text-transform: uppercase; letter-spacing: 1px; }
.side-link { display: block; padding: 12px 24px; color: rgba(255,255,255,0.7); text-decoration: none; font-size: 14px; transition: all var(--transition); }
.side-link:hover, .side-link.active { color: #FF6B35; background: rgba(255,107,53,0.1); }
.back-link { margin-top: auto; border-top: 1px solid rgba(255,255,255,0.1); padding-top: 20px; }
.admin-main { flex: 1; padding: 32px; background: var(--bg-page); overflow-y: auto; }
</style>
