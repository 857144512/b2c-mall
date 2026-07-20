<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { Search, ShoppingCart } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()
const keyword = ref('')

const goSearch = (kw: string) => {
  if (kw.trim()) router.push({ name: 'ProductList', query: { keyword: kw } })
}
</script>

<template>
  <header class="app-header">
    <div class="header-inner">
      <router-link to="/" class="logo">B2C<span class="logo-dot">·</span>MALL</router-link>
      <div class="header-search">
        <el-input v-model="keyword" placeholder="搜索你想找的好物..." size="large" clearable
          @keyup.enter="goSearch(keyword)">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
      </div>
      <div class="header-actions">
        <template v-if="userStore.isLoggedIn()">
          <span class="welcome">Hi, {{ userStore.user?.nickname }}</span>
          <router-link to="/profile"><el-button text class="nav-btn">个人中心</el-button></router-link>
          <router-link v-if="userStore.isAdmin" to="/admin"><el-button text class="nav-btn">管理后台</el-button></router-link>
          <router-link to="/orders"><el-button text class="nav-btn">我的订单</el-button></router-link>
          <router-link to="/favorites"><el-button text class="nav-btn">收藏</el-button></router-link>
          <el-button text class="nav-btn" @click="userStore.logout(); router.push('/')">退出</el-button>
        </template>
        <template v-else>
          <router-link to="/login"><el-button text class="nav-btn">登录</el-button></router-link>
          <router-link to="/register"><el-button class="btn-register" size="small">注册</el-button></router-link>
        </template>
        <router-link to="/cart" class="cart-link">
          <el-badge :value="cartStore.totalCount" :hidden="!cartStore.totalCount" class="cart-badge">
            <el-icon :size="22"><ShoppingCart /></el-icon>
          </el-badge>
        </router-link>
      </div>
    </div>
  </header>
</template>

<style scoped>
.app-header { background: linear-gradient(135deg, #1A1A2E, #2D2D3F); position: sticky; top: 0; z-index: 100; }
.header-inner { display: flex; align-items: center; max-width: 1440px; margin: 0 auto; padding: 0 24px; height: 64px; gap: 24px; }
.logo { font-family: var(--font-en); font-size: 22px; font-weight: 800; background: linear-gradient(135deg, #FF6B35, #F7931E); -webkit-background-clip: text; -webkit-text-fill-color: transparent; text-decoration: none; white-space: nowrap; letter-spacing: 1px; }
.logo-dot { -webkit-text-fill-color: #FF6B35; }
.header-search { flex: 1; max-width: 480px; }
.header-actions { display: flex; align-items: center; gap: 8px; white-space: nowrap; }
.welcome { font-size: 13px; color: rgba(255,255,255,0.7); }
.nav-btn { color: rgba(255,255,255,0.8) !important; font-size: 14px; }
.nav-btn:hover { color: #FF6B35 !important; }
.btn-register { background: linear-gradient(135deg, #FF6B35, #F7931E) !important; border: none !important; color: #fff !important; border-radius: var(--radius-md) !important; font-weight: 600; padding: 6px 16px !important; transition: all var(--transition); }
.btn-register:hover { transform: translateY(-1px); box-shadow: var(--shadow-brand); }
.cart-link { padding: 6px; color: rgba(255,255,255,0.8); }
.cart-link:hover { color: #FF6B35; }
.cart-badge { --el-badge-bg-color: #FF6B35; }
</style>
