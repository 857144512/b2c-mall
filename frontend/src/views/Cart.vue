<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'
import { createOrder } from '@/api/order'
import { PictureFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()
const showOrderDialog = ref(false)
const receiverName = ref('')
const receiverPhone = ref('')
const receiverAddress = ref('')
const submitting = ref(false)

const openCheckout = () => {
  if (!userStore.isLoggedIn()) { router.push('/login'); return }
  showOrderDialog.value = true
}
const submitOrder = async () => {
  if (!receiverName.value || !receiverPhone.value || !receiverAddress.value) {
    ElMessage.warning('请填写完整的收货信息'); return
  }
  submitting.value = true
  try {
    const items = cartStore.items.map(i => ({ productId: i.productId, quantity: i.quantity }))
    await createOrder({ items, receiverName: receiverName.value, receiverPhone: receiverPhone.value, receiverAddress: receiverAddress.value })
    cartStore.clearCart(); ElMessage.success('下单成功'); showOrderDialog.value = false; router.push('/orders')
  } catch {} finally { submitting.value = false }
}
</script>

<template>
  <div class="cart-page">
    <h2>购物车 <span class="count-badge">{{ cartStore.items.length }} 件</span></h2>
    <div v-if="!cartStore.items.length" class="empty">
      <p>购物车是空的</p>
      <el-button type="primary" @click="router.push('/')">去逛逛</el-button>
    </div>
    <div v-else>
      <div class="cart-list">
        <div v-for="item in cartStore.items" :key="item.productId" class="cart-item">
          <div class="item-img"><img v-if="item.productImage" :src="item.productImage" :alt="item.productName" /><el-icon v-else :size="36" color="#BDC3C7"><PictureFilled /></el-icon></div>
          <span class="item-name">{{ item.productName }}</span>
          <span class="item-price">¥{{ item.productPrice }}</span>
          <el-input-number :model-value="item.quantity" :min="1" size="small" @update:model-value="cartStore.updateQuantity(item.productId, $event as number)" />
          <span class="item-total">¥{{ (item.productPrice * item.quantity).toFixed(2) }}</span>
          <el-button type="danger" link @click="cartStore.removeItem(item.productId)">删除</el-button>
        </div>
      </div>
      <div class="cart-footer">
        <span class="total-label">合计 <strong>¥{{ cartStore.totalPrice.toFixed(2) }}</strong></span>
        <el-button type="primary" size="large" @click="openCheckout">去结算</el-button>
      </div>
    </div>
    <el-dialog v-model="showOrderDialog" title="确认订单信息" width="480px">
      <el-form label-position="top">
        <el-form-item label="收货人"><el-input v-model="receiverName" placeholder="请输入姓名" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="receiverPhone" placeholder="请输入电话" /></el-form-item>
        <el-form-item label="收货地址"><el-input v-model="receiverAddress" placeholder="请输入详细地址" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showOrderDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitOrder">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.cart-page h2 { font-size: 22px; margin: 0 0 24px; display: flex; align-items: baseline; gap: 12px; }
.count-badge { font-size: 14px; font-weight: 400; color: var(--text-secondary); }
.empty { text-align: center; padding: 80px 0; }
.empty p { font-size: 16px; color: var(--text-secondary); margin-bottom: 16px; }
.cart-list { background: #fff; border-radius: var(--radius-lg); box-shadow: var(--shadow-sm); overflow: hidden; }
.cart-item { display: flex; align-items: center; gap: 16px; padding: 16px 24px; border-bottom: 1px solid var(--border); }
.item-img { width: 64px; height: 64px; display: flex; align-items: center; justify-content: center; background: #FAFAFA; border-radius: var(--radius-md); overflow: hidden; }
.item-img img { width: 100%; height: 100%; object-fit: cover; }
.item-name { flex: 1; font-size: 14px; font-weight: 500; color: var(--text-dark); }
.item-price { color: #FF6B35; font-weight: 600; width: 90px; }
.item-total { font-family: var(--font-price); font-size: 16px; font-weight: 700; color: #FF6B35; width: 90px; text-align: right; }
.cart-footer { display: flex; justify-content: flex-end; align-items: center; gap: 24px; padding: 20px 24px; background: #fff; margin-top: 16px; border-radius: var(--radius-lg); box-shadow: var(--shadow-sm); }
.total-label { font-size: 16px; color: var(--text-dark); }
.total-label strong { font-family: var(--font-price); font-size: 24px; color: #FF6B35; margin-left: 8px; }
</style>
