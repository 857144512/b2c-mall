<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getOrderList, cancelOrder, payOrder, confirmOrder } from '@/api/order'
import type { OrderVO } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref<OrderVO[]>([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const statusFilter = ref<number | undefined>()

const statusTabs = [
  { label: '全部', value: undefined },
  { label: '待支付', value: 0 },
  { label: '已支付', value: 1 },
  { label: '已发货', value: 2 },
  { label: '已完成', value: 3 },
  { label: '已取消', value: 4 },
]

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getOrderList(pageNum.value, 10, statusFilter.value as any)
    orders.value = res.data.records; total.value = res.data.total
  } catch {} finally { loading.value = false }
}

const handleCancel = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定取消该订单？', '取消订单', { type: 'warning' })
    await cancelOrder(id); ElMessage.success('已取消'); fetchOrders()
  } catch {}
}
const handlePay = async (id: number) => {
  await payOrder(id); ElMessage.success('支付成功'); fetchOrders()
}
const handleConfirm = async (id: number) => {
  await confirmOrder(id); ElMessage.success('已确认收货'); fetchOrders()
}

const onStatusChange = (val: number | undefined) => {
  statusFilter.value = val; pageNum.value = 1; fetchOrders()
}

onMounted(fetchOrders)
</script>

<template>
  <div class="order-page">
    <h2>我的订单</h2>
    <div class="status-tabs">
      <el-radio-group v-model="statusFilter" @change="onStatusChange" size="default">
        <el-radio-button v-for="t in statusTabs" :key="t.value" :value="t.value">{{ t.label }}</el-radio-button>
      </el-radio-group>
    </div>
    <div v-if="!loading && !orders.length" class="empty">暂无订单</div>
    <div v-else v-loading="loading">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span>订单号: {{ order.orderNo }}</span>
          <span class="order-time">{{ order.createTime }}</span>
          <el-tag :type="order.status === 0 ? 'warning' : order.status === 4 ? 'info' : order.status === 3 ? 'success' : ''" size="small">{{ order.statusDesc }}</el-tag>
        </div>
        <div v-for="item in order.items" :key="item.productId" class="order-item">
          <img v-if="item.productImage" :src="item.productImage" class="oi-img" />
          <span v-else class="oi-plc">📦</span>
          <span class="o-name">{{ item.productName }}</span>
          <span>x{{ item.quantity }}</span>
          <span class="o-price">¥{{ item.totalPrice }}</span>
        </div>
        <div class="order-footer">
          <span>合计 <strong>¥{{ order.totalAmount }}</strong></span>
          <el-button v-if="order.status === 0" type="primary" size="small" @click="handlePay(order.id)">去支付</el-button>
          <el-button v-if="order.status === 2" type="success" size="small" @click="handleConfirm(order.id)">确认收货</el-button>
          <el-button v-if="order.status === 0" type="danger" size="small" @click="handleCancel(order.id)">取消</el-button>
        </div>
      </div>
      <div class="pagination" v-if="total > 10">
        <el-pagination background layout="prev,pager,next" :total="total" :page-size="10" v-model:current-page="pageNum" @current-change="fetchOrders" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.order-page h2 { font-size: 22px; margin: 0 0 20px; }
.status-tabs { margin-bottom: 20px; }
.empty { text-align: center; padding: 80px 0; color: var(--text-secondary); font-size: 16px; }
.order-card { background: #fff; border-radius: var(--radius-lg); margin-bottom: 16px; overflow: hidden; box-shadow: var(--shadow-sm); }
.order-header { display: flex; justify-content: space-between; align-items: center; padding: 14px 24px; background: #FAFAFA; font-size: 13px; color: var(--text-secondary); }
.order-time { flex: 1; text-align: center; }
.order-item { display: flex; align-items: center; gap: 12px; padding: 12px 24px; border-bottom: 1px solid var(--border); }
.oi-img { width: 40px; height: 40px; border-radius: var(--radius-sm); object-fit: cover; }
.oi-plc { width: 40px; height: 40px; border-radius: var(--radius-sm); background: #FAFAFA; display: flex; align-items: center; justify-content: center; font-size: 18px; }
.o-name { flex: 1; font-size: 14px; font-weight: 500; }
.o-price { font-weight: 600; color: #FF6B35; }
.order-footer { display: flex; justify-content: flex-end; align-items: center; gap: 12px; padding: 14px 24px; font-size: 14px; }
.order-footer strong { font-family: var(--font-price); font-size: 18px; color: #FF6B35; margin-left: 6px; }
.pagination { display: flex; justify-content: center; margin-top: 24px; }
</style>
