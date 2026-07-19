<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const username = ref('')
const password = ref('')
const confirmPassword = ref('')
const nickname = ref('')
const loading = ref(false)

const handleRegister = async () => {
  if (!username.value || !password.value) { ElMessage.warning('请输入用户名和密码'); return }
  if (password.value !== confirmPassword.value) { ElMessage.warning('两次密码不一致'); return }
  loading.value = true
  try {
    await userStore.register(username.value, password.value, nickname.value || username.value)
    ElMessage.success('注册成功'); router.push('/')
  } catch {} finally { loading.value = false }
}
</script>

<template>
  <div class="register-page">
    <div class="register-card">
      <div class="card-header">
        <h2>创建账号</h2>
        <p>加入我们，开启品质购物之旅</p>
      </div>
      <el-form @submit.prevent="handleRegister">
        <el-form-item><el-input v-model="username" placeholder="用户名" size="large" /></el-form-item>
        <el-form-item><el-input v-model="nickname" placeholder="昵称（选填）" size="large" /></el-form-item>
        <el-form-item><el-input v-model="password" type="password" placeholder="密码" size="large" show-password /></el-form-item>
        <el-form-item><el-input v-model="confirmPassword" type="password" placeholder="确认密码" size="large" show-password /></el-form-item>
        <el-form-item><el-button type="primary" size="large" :loading="loading" @click="handleRegister" class="btn-full">注册</el-button></el-form-item>
      </el-form>
      <p class="switch-link">已有账号？<router-link to="/login">立即登录</router-link></p>
    </div>
  </div>
</template>

<style scoped>
.register-page { display: flex; justify-content: center; padding-top: 60px; }
.register-card { background: #fff; border-radius: var(--radius-xl); padding: 48px 40px; width: 420px; box-shadow: var(--shadow-md); }
.card-header { text-align: center; margin-bottom: 32px; }
.card-header h2 { font-size: 24px; font-weight: 700; color: var(--text-dark); margin: 0 0 8px; }
.card-header p { font-size: 14px; color: var(--text-secondary); margin: 0; }
.btn-full { width: 100%; font-size: 16px; height: 44px; }
.switch-link { text-align: center; font-size: 13px; color: var(--text-secondary); margin: 0; }
.switch-link a { color: var(--brand-start); font-weight: 500; }
</style>
