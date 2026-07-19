<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import type { Result, PageResult } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const users = ref<any[]>([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)

const fetch = async () => {
  loading.value = true
  try {
    const res = await request.get<Result<PageResult<any>>>(`/admin/users?pageNum=${pageNum.value}`)
    users.value = res.data.data.records; total.value = res.data.data.total
  } catch {} finally { loading.value = false }
}
const toggleStatus = async (u: any) => {
  const newStatus = u.status === 1 ? 0 : 1
  await request.put(`/admin/users/${u.id}/status`, { status: newStatus })
  ElMessage.success('已' + (newStatus ? '启用' : '停用'))
  fetch()
}
onMounted(fetch)
</script>

<template>
  <div class="users-page">
    <h2>用户管理</h2>
    <div v-loading="loading">
      <div v-for="u in users" :key="u.id" class="user-row">
        <span class="u-name">{{ u.username }} <small v-if="u.nickname">({{ u.nickname }})</small></span>
        <span v-if="u.phone" class="u-info">{{ u.phone }}</span>
        <span v-if="u.email" class="u-info">{{ u.email }}</span>
        <el-tag :type="u.role===1?'danger':'info'" size="small">{{ u.role===1?'管理员':'用户' }}</el-tag>
        <el-tag :type="u.status===1?'success':'warning'" size="small">{{ u.status===1?'正常':'停用' }}</el-tag>
        <el-button size="small" :type="u.status===1?'warning':'success'" @click="toggleStatus(u)">{{ u.status===1?'停用':'启用' }}</el-button>
      </div>
      <div class="pagination" v-if="total>10">
        <el-pagination background layout="prev,pager,next" :total="total" :page-size="10" v-model:current-page="pageNum" @current-change="fetch" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.users-page h2 { font-size:22px; margin:0 0 24px; }
.user-row { display:flex; align-items:center; gap:16px; padding:14px 24px; background:#fff; border-radius:var(--radius-md); margin-bottom:8px; box-shadow:var(--shadow-sm); }
.u-name { flex:1; font-weight:500; }
.u-name small { color:var(--text-secondary); font-weight:400; }
.u-info { font-size:13px; color:var(--text-secondary); }
.pagination { display:flex; justify-content:center; margin-top:24px; }
</style>
