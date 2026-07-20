<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const coupons = ref<any[]>([])
const myCoupons = ref<any[]>([])

const fetchAvailable = async () => { try { const r = await request.get('/coupon/available'); coupons.value = r.data.data } catch {} }
const fetchMy = async () => { try { const r = await request.get('/coupon/my'); myCoupons.value = r.data.data } catch {} }
const claim = async (id: number) => { try { await request.post(`/coupon/claim/${id}`); ElMessage.success('领取成功'); fetchAvailable(); fetchMy() } catch { ElMessage.error('领取失败') } }

onMounted(() => { fetchAvailable(); fetchMy() })
</script>

<template>
  <div class="coupon-page">
    <h2>优惠券中心</h2>
    <div class="section"><h3>可领取</h3>
      <div class="coupon-grid">
        <div v-for="c in coupons" :key="c.id" class="coupon-card" :class="{ claimed: c.claimed }">
          <div class="cc-amount">¥{{ c.amount }}<span>满{{ c.minAmount }}可用</span></div>
          <div class="cc-name">{{ c.name }}</div>
          <el-button size="small" :type="c.claimed ? 'info' : 'primary'" :disabled="c.claimed" @click="claim(c.id)">{{ c.claimed ? '已领取' : '立即领取' }}</el-button>
        </div>
      </div>
    </div>
    <div class="section"><h3>我的优惠券</h3>
      <div v-if="!myCoupons.length" style="color:var(--text-secondary);padding:20px 0;">暂无优惠券</div>
      <div class="coupon-grid" v-else>
        <div v-for="c in myCoupons" :key="c.userCouponId" class="coupon-card owned">
          <div class="cc-amount">¥{{ c.amount }}<span>满{{ c.minAmount }}可用</span></div>
          <div class="cc-name">{{ c.name }}</div>
          <span style="font-size:12px;color:var(--mint);">可使用</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.coupon-page h2 { font-size:22px; margin:0 0 24px; }
.section { margin-bottom:32px; }
.section h3 { font-size:16px; margin:0 0 16px; }
.coupon-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.coupon-card { background: linear-gradient(135deg, #FFF5EE, #FFE8D6); border-radius: var(--radius-lg); padding: 20px; display:flex; flex-direction:column; gap:12px; border:1px solid var(--border); }
.coupon-card.claimed { opacity: .5; }
.coupon-card.owned { background: linear-gradient(135deg, #E8F5E9, #C8E6C9); }
.cc-amount { font-family:var(--font-price); font-size:28px; font-weight:700; color:#FF6B35; }
.cc-amount span { font-size:12px; font-weight:400; color:var(--text-secondary); margin-left:8px; }
.cc-name { font-size:14px; font-weight:500; }
</style>
