<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import type { Result } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const categories = ref<any[]>([])
const showDialog = ref(false)
const editing = ref<any>(null)
const form = ref({ name: '', parentId: 0, sortOrder: 0 })

const fetch = async () => {
  try { const res = await request.get<Result<any[]>>('/admin/categories'); categories.value = res.data.data } catch {}
}
const openAdd = (parentId = 0) => {
  editing.value = null; form.value = { name: '', parentId, sortOrder: 0 }; showDialog.value = true
}
const openEdit = (c: any) => {
  editing.value = c; form.value = { name: c.name, parentId: c.parentId || 0, sortOrder: c.sortOrder || 0 }; showDialog.value = true
}
const save = async () => {
  try {
    if (editing.value) {
      await request.put(`/admin/categories/${editing.value.id}`, form.value); ElMessage.success('已更新')
    } else {
      await request.post('/admin/categories', form.value); ElMessage.success('已添加')
    }
    showDialog.value = false; fetch()
  } catch {}
}
const remove = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定删除？', '删除', { type: 'warning' })
    await request.delete(`/admin/categories/${id}`); ElMessage.success('已删除'); fetch()
  } catch {}
}
onMounted(fetch)
</script>

<template>
  <div class="cat-page">
    <div class="ph"><h2>分类管理</h2><el-button type="primary" @click="openAdd(0)">添加父分类</el-button></div>
    <div v-for="c in categories.filter((x)=>!x.parentId||x.parentId===0)" :key="c.id" class="cat-group">
      <div class="cat-parent">
        <span>{{ c.name }}</span>
        <span class="cp-actions">
          <el-button size="small" @click="openEdit(c)">编辑</el-button>
          <el-button size="small" @click="openAdd(c.id)">+子分类</el-button>
          <el-button size="small" type="danger" @click="remove(c.id)">删除</el-button>
        </span>
      </div>
      <div v-for="sub in categories.filter((x)=>x.parentId===c.id)" :key="sub.id" class="cat-child">
        <span>└ {{ sub.name }}</span>
        <span class="cp-actions">
          <el-button size="small" @click="openEdit(sub)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(sub.id)">删除</el-button>
        </span>
      </div>
    </div>
    <el-dialog v-model="showDialog" :title="editing?'编辑分类':'添加分类'" width="400px">
      <el-form label-position="top">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="showDialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<style scoped>
.ph { display:flex; justify-content:space-between; align-items:center; margin-bottom:24px; }
.ph h2 { font-size:22px; margin:0; }
.cat-group { margin-bottom:20px; }
.cat-parent { display:flex; justify-content:space-between; align-items:center; padding:12px 20px; background:#fff; border-radius:var(--radius-md); font-weight:600; box-shadow:var(--shadow-sm); }
.cat-child { display:flex; justify-content:space-between; align-items:center; padding:10px 20px; margin-left:24px; background:#FAFAFA; border-radius:var(--radius-sm); font-size:14px; margin-top:4px; }
.cp-actions { display:flex; gap:4px; }
</style>
