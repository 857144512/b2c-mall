<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const brands = ref<any[]>([])
const showDialog = ref(false)
const editing = ref<any>(null)
const form = ref({ name: '', logo: '', description: '', sortOrder: 0 })

const fetch = async () => { try { const r = await request.get('/brand/all'); brands.value = r.data.data } catch {} }
const openAdd = () => { editing.value = null; form.value = { name: '', logo: '', description: '', sortOrder: 0 }; showDialog.value = true }
const openEdit = (b: any) => { editing.value = b; form.value = { name: b.name, logo: b.logo || '', description: b.description || '', sortOrder: b.sortOrder || 0 }; showDialog.value = true }
const save = async () => {
  try {
    if (editing.value) { await request.put(`/admin/brands/${editing.value.id}`, form.value); ElMessage.success('已更新') }
    else { await request.post('/admin/brands', form.value); ElMessage.success('已添加') }
    showDialog.value = false; fetch()
  } catch {}
}
const remove = async (id: number) => { try { await ElMessageBox.confirm('确定删除？', '删除', { type: 'warning' }); await request.delete(`/admin/brands/${id}`); ElMessage.success('已删除'); fetch() } catch {} }
onMounted(fetch)
</script>

<template>
  <div><div class="ph"><h2>品牌管理</h2><el-button type="primary" @click="openAdd">添加品牌</el-button></div>
    <div v-for="b in brands" :key="b.id" class="row">
      <img v-if="b.logo" :src="b.logo" class="b-img" /><span v-else class="b-plc">🏷</span>
      <span class="b-name">{{ b.name }}</span><span class="b-desc">{{ b.description }}</span>
      <el-button size="small" @click="openEdit(b)">编辑</el-button>
      <el-button size="small" type="danger" @click="remove(b.id)">删除</el-button>
    </div>
    <el-dialog v-model="showDialog" :title="editing?'编辑品牌':'添加品牌'" width="400px">
      <el-form label-position="top">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="Logo URL"><el-input v-model="form.logo" placeholder="https://..." /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="showDialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<style scoped>
.ph { display:flex; justify-content:space-between; align-items:center; margin-bottom:24px; }
.ph h2 { font-size:22px; margin:0; }
.row { display:flex; align-items:center; gap:12px; padding:12px 20px; background:#fff; border-radius:var(--radius-md); margin-bottom:8px; box-shadow:var(--shadow-sm); }
.b-img { width:40px; height:40px; border-radius:4px; object-fit:cover; }
.b-plc { width:40px; height:40px; border-radius:4px; background:#FAFAFA; display:flex; align-items:center; justify-content:center; font-size:18px; }
.b-name { font-weight:600; min-width:80px; }
.b-desc { flex:1; font-size:13px; color:var(--text-secondary); }
</style>
