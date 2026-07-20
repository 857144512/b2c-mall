<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { getProductList } from '@/api/product'
import type { Result, PageResult, ProductVO } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'

const products = ref<ProductVO[]>([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const showDialog = ref(false)
const editing = ref<ProductVO | null>(null)
const form = ref({ name: '', description: '', price: 0, stock: 0, categoryId: 1, image: '' })
const uploading = ref(false)

const fetch = async () => {
  loading.value = true
  try {
    const res = await getProductList({ pageNum: pageNum.value, pageSize: 10 })
    products.value = res.data.records; total.value = res.data.total
  } catch {} finally { loading.value = false }
}
const openAdd = () => { editing.value = null; form.value = { name: '', description: '', price: 0, stock: 0, categoryId: 1, image: '' }; showDialog.value = true }
const openEdit = (p: ProductVO) => { editing.value = p; form.value = { name: p.name, description: p.description || '', price: p.price, stock: p.stock, categoryId: p.categoryId, image: p.image || '' }; showDialog.value = true }
const save = async () => {
  try {
    if (editing.value) {
      await request.put(`/admin/products/${editing.value.id}`, form.value)
      ElMessage.success('已更新')
    } else {
      await request.post('/admin/products', form.value)
      ElMessage.success('已添加')
    }
    showDialog.value = false; fetch()
  } catch {}
}
const remove = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定删除该商品？', '删除', { type: 'warning' })
    await request.delete(`/admin/products/${id}`)
    ElMessage.success('已删除'); fetch()
  } catch {}
}
const handleUpload = async (file: any) => {
  uploading.value = true
  const fd = new FormData()
  fd.append('file', file.raw)
  try {
    const res = await request.post('/admin/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
    form.value.image = (res.data as any).data.url
    ElMessage.success('上传成功')
  } catch { ElMessage.error('上传失败') }
  finally { uploading.value = false }
}
onMounted(fetch)
</script>

<template>
  <div class="products-page">
    <div class="ph"><h2>商品管理</h2><el-button type="primary" @click="openAdd">添加商品</el-button></div>
    <div v-loading="loading">
      <div v-for="p in products" :key="p.id" class="prod-row">
        <img v-if="p.image" :src="p.image" class="pr-img" />
        <span v-else class="pr-img-plc">📦</span>
        <span class="pr-name">{{ p.name }}</span>
        <span class="pr-price">¥{{ p.price }}</span>
        <span>库存 {{ p.stock }}</span>
        <el-button size="small" @click="openEdit(p)">编辑</el-button>
        <el-button size="small" type="danger" @click="remove(p.id)">删除</el-button>
      </div>
      <div class="pagination" v-if="total>10">
        <el-pagination background layout="prev,pager,next" :total="total" :page-size="10" v-model:current-page="pageNum" @current-change="fetch" />
      </div>
    </div>
    <el-dialog v-model="showDialog" :title="editing ? '编辑商品' : '添加商品'" width="520px">
      <el-form label-position="top">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :step="0.01" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="分类ID"><el-input-number v-model="form.categoryId" :min="1" style="width:100%" /></el-form-item>
        <el-form-item label="商品图片">
          <div class="img-upload">
            <img v-if="form.image" :src="form.image" class="img-preview" />
            <el-upload :auto-upload="false" :show-file-list="false" :on-change="handleUpload" accept="image/*">
              <el-button :loading="uploading" :icon="UploadFilled">{{ form.image ? '更换图片' : '上传图片' }}</el-button>
            </el-upload>
          </div>
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="showDialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<style scoped>
.ph { display:flex; justify-content:space-between; align-items:center; margin-bottom:24px; }
.ph h2 { font-size:22px; margin:0; }
.prod-row { display:flex; align-items:center; gap:12px; padding:12px 20px; background:#fff; border-radius:var(--radius-md); margin-bottom:8px; box-shadow:var(--shadow-sm); }
.pr-img { width:48px; height:48px; border-radius:var(--radius-sm); object-fit:cover; }
.pr-img-plc { width:48px; height:48px; border-radius:var(--radius-sm); background:#FAFAFA; display:flex; align-items:center; justify-content:center; font-size:22px; }
.pr-name { flex:1; font-weight:500; }
.pr-price { font-family:var(--font-price); font-weight:700; color:#FF6B35; width:80px; }
.img-upload { display:flex; align-items:center; gap:16px; }
.img-preview { width:120px; height:120px; border-radius:var(--radius-md); object-fit:cover; border:1px solid var(--border); }
.pagination { display:flex; justify-content:center; margin-top:24px; }
</style>
