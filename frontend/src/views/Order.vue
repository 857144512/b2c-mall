<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getOrderList, cancelOrder } from '@/api/order'
import type { OrderVO } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref<OrderVO[]>([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)

const fetchOrders = async () => {
  loading.value = true
  try { const res = await getOrderList(pageNum.value); orders.value = res.data.records; total.value = res.data.total } catch {} finally { loading.value = false }
}
const handleCancel = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '取消订单', { type: 'warning' })
    await cancelOrder(id); ElMessage.success('订单已取消'); fetchOrders()
  } catch {}
}
onMounted(fetchOrders)
</script>

<template>
  <div class="order-page">
    <h2>我的订单</h2>
    <div v-if="!loading && !orders.length" class="empty">暂无订单</div>
    <div v-else v-loading="loading">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span>订单号: {{ order.orderNo }}</span>
          <span class="order-time">{{ order.createTime }}</span>
          <el-tag :type="order.status === 0 ? 'warning' : order.status === 4 ? 'info' : 'success'" size="small">{{ order.statusDesc }}</el-tag>
        </div>
        <div v-for="item in order.items" :key="item.productId" class="order-item">
          <span class="o-name">{{ item.productName }}</span>
          <span>x{{ item.quantity }}</span>
          <span class="o-price">¥{{ item.totalPrice }}</span>
        </div>
        <div class="order-footer">
          <span>合计 <strong>¥{{ order.totalAmount }}</strong></span>
          <el-button v-if="order.status === 0" type="danger" link @click="handleCancel(order.id)">取消订单</el-button>
        </div>
      </div>
      <div class="pagination" v-if="total > 10">
        <el-pagination background layout="prev,pager,next" :total="total" :page-size="10" v-model:current-page="pageNum" @current-change="fetchOrders" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.order-page h2 { font-size: 22px; margin: 0 0 24px; }
.empty { text-align: center; padding: 80px 0; color: var(--text-secondary); font-size: 16px; }
.order-card { background: #fff; border-radius: var(--radius-lg); margin-bottom: 16px; overflow: hidden; box-shadow: var(--shadow-sm); }
.order-header { display: flex; justify-content: space-between; align-items: center; padding: 14px 24px; background: #FAFAFA; font-size: 13px; color: var(--text-secondary); }
.order-time { flex: 1; text-align: center; }
.order-item { display: flex; align-items: center; gap: 16px; padding: 12px 24px; border-bottom: 1px solid var(--border); }
.o-name { flex: 1; font-size: 14px; font-weight: 500; }
.o-price { font-weight: 600; color: #FF6B35; }
.order-footer { display: flex; justify-content: flex-end; align-items: center; gap: 20px; padding: 14px 24px; font-size: 14px; }
.order-footer strong { font-family: var(--font-price); font-size: 18px; color: #FF6B35; margin-left: 6px; }
.pagination { display: flex; justify-content: center; margin-top: 24px; }
</style>
