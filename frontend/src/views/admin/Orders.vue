<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import type { Result, PageResult, OrderVO } from '@/types'
import { ElMessage } from 'element-plus'

const orders = ref<OrderVO[]>([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)

const fetch = async () => {
  loading.value = true
  try {
    const res = await request.get<Result<PageResult<OrderVO>>>(`/admin/orders?pageNum=${pageNum.value}`)
    orders.value = res.data.data.records; total.value = res.data.data.total
  } catch {} finally { loading.value = false }
}
const ship = async (id: number) => {
  try { await request.post(`/admin/orders/${id}/ship`); ElMessage.success('已发货'); fetch() } catch {}
}
onMounted(fetch)
</script>

<template>
  <div class="orders-page">
    <h2>订单管理</h2>
    <div v-loading="loading">
      <div v-for="o in orders" :key="o.id" class="order-card">
        <div class="o-hd">
          <span>{{ o.orderNo }}</span>
          <span class="o-time">{{ o.createTime }}</span>
          <el-tag :type="o.status===0?'warning':o.status===4?'info':'success'" size="small">{{ o.statusDesc }}</el-tag>
        </div>
        <div v-for="i in o.items" :key="i.productId" class="o-item">
          <span class="oi-name">{{ i.productName }}</span><span>x{{ i.quantity }}</span><span>¥{{ i.totalPrice }}</span>
        </div>
        <div class="o-ft">
          <span>收货人: {{ o.receiverName }} {{ o.receiverPhone }} {{ o.receiverAddress }}</span>
          <span>合计 <strong>¥{{ o.totalAmount }}</strong></span>
          <el-button v-if="o.status===1" type="primary" size="small" @click="ship(o.id)">发货</el-button>
        </div>
      </div>
      <div class="pagination" v-if="total>10">
        <el-pagination background layout="prev,pager,next" :total="total" :page-size="10" v-model:current-page="pageNum" @current-change="fetch" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.orders-page h2 { font-size:22px; margin:0 0 24px; }
.order-card { background:#fff; border-radius:var(--radius-lg); margin-bottom:16px; overflow:hidden; box-shadow:var(--shadow-sm); }
.o-hd { display:flex; justify-content:space-between; align-items:center; padding:12px 24px; background:#FAFAFA; font-size:13px; color:var(--text-secondary); }
.o-item { display:flex; align-items:center; gap:16px; padding:12px 24px; border-bottom:1px solid var(--border); }
.oi-name { flex:1; font-size:14px; font-weight:500; }
.o-ft { display:flex; justify-content:flex-end; align-items:center; gap:16px; padding:12px 24px; font-size:13px; color:var(--text-secondary); }
.o-ft strong { font-size:16px; color:#FF6B35; }
.pagination { display:flex; justify-content:center; margin-top:24px; }
</style>
