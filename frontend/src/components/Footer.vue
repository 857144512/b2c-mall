<template>
  <footer class="app-footer">
    <div class="footer-inner">
      <div class="footer-brand">
        <span class="footer-logo">B2C<span class="dot">·</span>MALL</span>
        <p>品质生活，从这里开始</p>
      </div>
      <div class="footer-links">
        <span>关于我们</span><span>帮助中心</span><span>隐私政策</span><span>联系客服</span>
      </div>
    </div>
    <div class="footer-bottom">
      <p>&copy; 2026 B2C Mall. All rights reserved.</p>
    </div>
  </footer>
</template>

<style scoped>
.app-footer {
  background: linear-gradient(135deg, #1A1A2E, #2D2D3F);
  color: rgba(255,255,255,0.6); font-size: 13px;
  margin-top: 48px;
}
.footer-inner {
  display: flex; justify-content: space-between; align-items: center;
  max-width: 1440px; margin: 0 auto; padding: 32px 24px;
  border-bottom: 1px solid rgba(255,255,255,0.08);
}
.footer-logo {
  font-family: var(--font-en); font-size: 18px; font-weight: 800;
  background: linear-gradient(135deg, #FF6B35, #F7931E);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
}
.dot { -webkit-text-fill-color: #FF6B35; }
.footer-brand p { margin: 6px 0 0; font-size: 12px; color: rgba(255,255,255,0.4); }
.footer-links { display: flex; gap: 24px; }
.footer-links span { cursor: pointer; transition: color var(--transition); }
.footer-links span:hover { color: #FF6B35; }
.footer-bottom { text-align: center; padding: 20px 24px; color: rgba(255,255,255,0.35); font-size: 12px; }
.footer-bottom p { margin: 0; }
</style>
