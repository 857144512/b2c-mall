<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const username = ref('')
const password = ref('')
const loading = ref(false)

const handleLogin = async () => {
  if (!username.value || !password.value) { ElMessage.warning('请输入用户名和密码'); return }
  loading.value = true
  try {
    await userStore.login(username.value, password.value)
    ElMessage.success('登录成功')
    router.push((route.query.redirect as string) || '/')
  } catch {} finally { loading.value = false }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <div class="card-header">
        <h2>欢迎回来</h2>
        <p>登录你的账户继续购物</p>
      </div>
      <el-form @submit.prevent="handleLogin">
        <el-form-item><el-input v-model="username" placeholder="用户名" size="large" /></el-form-item>
        <el-form-item><el-input v-model="password" type="password" placeholder="密码" size="large" show-password /></el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="handleLogin" class="btn-full">登录</el-button>
        </el-form-item>
      </el-form>
      <p class="switch-link">还没有账号？<router-link to="/register">立即注册</router-link></p>
    </div>
  </div>
</template>

<style scoped>
.login-page { display: flex; justify-content: center; padding-top: 80px; }
.login-card { background: #fff; border-radius: var(--radius-xl); padding: 48px 40px; width: 420px; box-shadow: var(--shadow-md); }
.card-header { text-align: center; margin-bottom: 32px; }
.card-header h2 { font-size: 24px; font-weight: 700; color: var(--text-dark); margin: 0 0 8px; }
.card-header p { font-size: 14px; color: var(--text-secondary); margin: 0; }
.btn-full { width: 100%; font-size: 16px; height: 44px; }
.switch-link { text-align: center; font-size: 13px; color: var(--text-secondary); margin: 0; }
.switch-link a { color: var(--brand-start); font-weight: 500; }
</style>
