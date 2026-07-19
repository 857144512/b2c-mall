<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import type { Result, UserVO } from '@/types'

const userStore = useUserStore()
const user = ref<UserVO | null>(null)
const form = ref({ nickname: '', phone: '', email: '', password: '' })
const saving = ref(false)

onMounted(async () => {
  await userStore.fetchCurrentUser()
  user.value = userStore.user
  if (user.value) {
    form.value = { nickname: user.value.nickname || '', phone: user.value.phone || '', email: user.value.email || '', password: '' }
  }
})

const save = async () => {
  saving.value = true
  try {
    const data: any = { nickname: form.value.nickname, phone: form.value.phone, email: form.value.email }
    if (form.value.password) data.password = form.value.password
    await request.put('/profile', data)
    if (user.value) { user.value.nickname = form.value.nickname; user.value.phone = form.value.phone; user.value.email = form.value.email }
    ElMessage.success('已保存')
  } catch {} finally { saving.value = false }
}
</script>

<template>
  <div class="profile-page">
    <div class="profile-card">
      <h2>个人中心</h2>
      <el-form label-position="top">
        <el-form-item label="用户名"><el-input :model-value="user?.username" disabled /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" placeholder="选填" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" placeholder="选填" /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="form.password" type="password" placeholder="留空则不修改" show-password /></el-form-item>
        <el-form-item><el-button type="primary" :loading="saving" @click="save">保存修改</el-button></el-form-item>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.profile-page { max-width:500px; margin:0 auto; padding-top:40px; }
.profile-card { background:#fff; border-radius:var(--radius-xl); padding:40px; box-shadow:var(--shadow-md); }
.profile-card h2 { font-size:22px; margin:0 0 24px; }
</style>
