import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'Home', component: () => import('@/views/Home.vue') },
    { path: '/products', name: 'ProductList', component: () => import('@/views/ProductList.vue') },
    { path: '/product/:id', name: 'ProductDetail', component: () => import('@/views/ProductDetail.vue') },
    { path: '/cart', name: 'Cart', component: () => import('@/views/Cart.vue'), meta: { requiresAuth: true } },
    { path: '/orders', name: 'Order', component: () => import('@/views/Order.vue'), meta: { requiresAuth: true } },
    { path: '/profile', name: 'Profile', component: () => import('@/views/Profile.vue'), meta: { requiresAuth: true } },
    { path: '/login', name: 'Login', component: () => import('@/views/Login.vue') },
    { path: '/register', name: 'Register', component: () => import('@/views/Register.vue') },
    { path: '/admin', name: 'Admin', component: () => import('@/views/admin/AdminLayout.vue'), meta: { requiresAuth: true, requiresAdmin: true }, children: [
      { path: '', name: 'AdminDashboard', component: () => import('@/views/admin/Dashboard.vue') },
      { path: 'orders', name: 'AdminOrders', component: () => import('@/views/admin/Orders.vue') },
      { path: 'products', name: 'AdminProducts', component: () => import('@/views/admin/Products.vue') },
      { path: 'users', name: 'AdminUsers', component: () => import('@/views/admin/Users.vue') },
      { path: 'categories', name: 'AdminCategories', component: () => import('@/views/admin/Categories.vue') },
    ]},
  ],
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth) {
    if (!token) { next({ name: 'Login', query: { redirect: to.fullPath } }); return }
    if (to.meta.requiresAdmin) {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        try { if (JSON.parse(userStr).role !== 1) { next({ name: 'Home' }); return } }
        catch { next({ name: 'Home' }); return }
      } else { next({ name: 'Home' }); return }
    }
  }
  next()
})

export default router
