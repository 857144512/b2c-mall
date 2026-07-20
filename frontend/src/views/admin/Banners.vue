<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const banners = ref<any[]>([])
const form = ref({ title: '', imageUrl: '', linkUrl: '/products', sortOrder: 0 })

const fetch = async () => { try { const r = await request.get('/content/admin/banners'); banners.value = r.data.data } catch {} }
const add = async () => { try { await request.post('/content/admin/banners', form.value); ElMessage.success('已添加'); form.value = { title: '', imageUrl: '', linkUrl: '/products', sortOrder: 0 }; fetch() } catch {} }
const update = async (b: any) => { try { await request.post('/content/admin/banners', b); ElMessage.success('已更新'); fetch() } catch {} }
const remove = async (id: number) => { try { await request.delete(`/content/admin/banners/${id}`); ElMessage.success('已删除'); fetch() } catch {} }
onMounted(fetch)
</script>

<template>
  <div><h2>Banner管理</h2>
    <div class="banner-add">
      <el-input v-model="form.title" placeholder="标题" style="width:160px" />
      <el-input v-model="form.imageUrl" placeholder="图片URL" style="width:300px" />
      <el-input v-model="form.linkUrl" placeholder="链接" style="width:180px" />
      <el-input-number v-model="form.sortOrder" :min="0" style="width:100px" />
      <el-button type="primary" @click="add">添加</el-button>
    </div>
    <div v-for="b in banners" :key="b.id" class="row">
      <img v-if="b.imageUrl" :src="b.imageUrl" class="b-img" /><span v-else class="b-plc">🖼</span>
      <span>{{ b.title }}</span>
      <span class="b-link">{{ b.linkUrl }}</span>
      <span>排序:{{ b.sortOrder }}</span>
      <el-button size="small" @click="update({...b, title: prompt('标题',b.title)||b.title, imageUrl: prompt('图片',b.imageUrl)||b.imageUrl, linkUrl: prompt('链接',b.linkUrl)||b.linkUrl})">编辑</el-button>
      <el-button size="small" type="danger" @click="remove(b.id)">删除</el-button>
    </div>
  </div>
</template>

<style scoped>
h2 { font-size:22px; margin:0 0 20px; }
.banner-add { display:flex; gap:12px; margin-bottom:20px; align-items:center; }
.row { display:flex; align-items:center; gap:12px; padding:12px 20px; background:#fff; border-radius:8px; margin-bottom:8px; box-shadow:var(--shadow-sm); font-size:14px; }
.b-img { width:60px; height:34px; border-radius:4px; object-fit:cover; }
.b-plc { width:60px; height:34px; border-radius:4px; background:#FAFAFA; display:flex; align-items:center; justify-content:center; font-size:16px; }
.b-link { color:var(--brand-start); font-size:13px; }
</style>
