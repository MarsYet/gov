<template>
  <footer class="site-footer">
    <div class="footer-inner">
      <!-- 第一行：网站信息链接 -->
      <div class="footer-top">
        <div class="footer-col footer-brand">
          <div class="brand-row">
            <svg width="26" height="26" viewBox="0 0 36 36" fill="none">
              <rect width="36" height="36" rx="9" fill="#1a56db"/>
              <path d="M8 18l6 6 14-12" stroke="#fff" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <span class="brand-name">智慧政务 · 成都</span>
          </div>
          <p class="brand-desc">成都市政务服务一网通办平台</p>
          <p class="brand-desc">让数据多跑路，让群众少跑腿</p>
        </div>

        <div class="footer-col">
          <h4 class="col-title">网站信息</h4>
          <ul class="col-links">
            <li><a href="javascript:void(0)" @click="onLink('联系我们')">联系我们</a></li>
            <li><a href="javascript:void(0)" @click="onLink('隐私政策')">隐私政策</a></li>
            <li><a href="javascript:void(0)" @click="onLink('网站声明')">网站声明</a></li>
            <li><a href="javascript:void(0)" @click="onLink('使用帮助')">使用帮助</a></li>
          </ul>
        </div>

        <div class="footer-col">
          <h4 class="col-title">友情链接</h4>
          <ul class="col-links">
            <li><a href="javascript:void(0)" @click="onLink('国家政务服务平台')">国家政务服务平台</a></li>
            <li><a href="javascript:void(0)" @click="onLink('四川省人民政府')">四川省人民政府</a></li>
            <li><a href="javascript:void(0)" @click="onLink('成都市人民政府')">成都市人民政府</a></li>
            <li><a href="javascript:void(0)" @click="onLink('四川政务服务网')">四川政务服务网</a></li>
          </ul>
        </div>

        <div class="footer-col">
          <h4 class="col-title">天府通办</h4>
          <div class="qr-grid">
            <div class="qr-item" v-for="app in apps" :key="app.name" @click="onLink(app.name)">
              <div class="qr-icon" :style="{ background: app.color }">
                <el-icon :size="20"><component :is="app.icon" /></el-icon>
              </div>
              <span class="qr-name">{{ app.name }}</span>
            </div>
          </div>
        </div>

        <div class="footer-col">
          <h4 class="col-title">咨询服务</h4>
          <div class="contact-block">
            <div class="contact-phone">
              <el-icon :size="18"><Phone /></el-icon>
              <span>12345</span>
            </div>
            <p class="contact-tip">市民服务热线</p>
            <p class="contact-tip">7×24小时在线</p>
          </div>
        </div>
      </div>

      <!-- 第二行：主办承办信息 -->
      <div class="footer-mid">
        <div class="org-row">
          <span class="org-item"><strong>主办：</strong>四川省人民政府办公厅</span>
          <span class="org-divider">|</span>
          <span class="org-item"><strong>承办：</strong>四川省政府政务服务和公共资源交易服务中心</span>
          <span class="org-divider">|</span>
          <span class="org-item"><strong>支持：</strong>中国电信四川公司</span>
        </div>
      </div>

      <!-- 第三行：备案信息 -->
      <div class="footer-bottom">
        <div class="record-row">
          <span class="record-item">备案序号：蜀ICP备13001288号-3</span>
          <span class="record-divider"></span>
          <a class="record-item record-link" href="javascript:void(0)" @click="onLink('川公网安备')">
            <span class="badge-icon">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                <path d="M12 2L3 6v6c0 5 3.8 9.7 9 11 5.2-1.3 9-6 9-11V6l-9-4z" fill="#1a56db"/>
                <path d="M9 12l2 2 4-4" stroke="#fff" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </span>
            川公网安备 51010402000532号
          </a>
          <span class="record-divider"></span>
          <span class="record-item">网站标识码：5100000101</span>
          <span class="record-divider"></span>
          <span class="record-item">建议使用Chrome、Edge、Firefox浏览器</span>
        </div>
        <p class="copyright">Copyright © 2024-{{ year }} 智慧政务·成都 版权所有</p>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { ElMessage } from 'element-plus'
import {
  Phone, Cellphone, ChatDotRound, ChatLineRound, Wallet
} from '@element-plus/icons-vue'

const year = new Date().getFullYear()

const apps = [
  { name: '天府通办APP', color: '#1a56db', icon: Cellphone },
  { name: '微信公众号', color: '#07c160', icon: ChatDotRound },
  { name: '微信小程序', color: '#1aad19', icon: ChatLineRound },
  { name: '支付宝小程序', color: '#1677ff', icon: Wallet }
]

function onLink(name) {
  ElMessage.info(`${name}：此处为演示链接，实际部署后跳转至对应地址`)
}
</script>

<style scoped>
.site-footer {
  background: #1f2937;
  color: #cbd5e1;
  margin-top: 32px;
}
.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 32px 24px 16px;
}

/* 顶部链接区 */
.footer-top {
  display: grid;
  grid-template-columns: 1.6fr 1fr 1fr 1.4fr 1fr;
  gap: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid #374151;
}
.footer-col { display: flex; flex-direction: column; gap: 10px; }
.footer-brand .brand-row { display: flex; align-items: center; gap: 8px; }
.brand-name { font-size: 16px; font-weight: 700; color: #fff; }
.brand-desc { font-size: 12px; color: #94a3b8; line-height: 1.6; margin: 0; }

.col-title {
  font-size: 14px; font-weight: 600; color: #fff;
  margin: 0 0 4px 0;
}
.col-links { list-style: none; padding: 0; margin: 0; display: flex; flex-direction: column; gap: 8px; }
.col-links a {
  font-size: 13px; color: #cbd5e1; text-decoration: none; transition: .15s;
}
.col-links a:hover { color: #60a5fa; }

/* 天府通办二维码网格 */
.qr-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px 10px;
}
.qr-item {
  display: flex; flex-direction: column; align-items: center; gap: 6px;
  cursor: pointer; padding: 8px 4px; border-radius: 8px;
  transition: .15s; background: rgba(255,255,255,0.03);
}
.qr-item:hover { background: rgba(96,165,250,0.12); }
.qr-icon {
  width: 40px; height: 40px; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  color: #fff;
}
.qr-name { font-size: 12px; color: #cbd5e1; text-align: center; }

/* 联系电话 */
.contact-block { display: flex; flex-direction: column; gap: 4px; }
.contact-phone {
  display: flex; align-items: center; gap: 6px;
  font-size: 26px; font-weight: 700; color: #fbbf24; letter-spacing: 1px;
}
.contact-tip { font-size: 12px; color: #94a3b8; margin: 0; }

/* 中部主办信息 */
.footer-mid {
  padding: 16px 0;
  border-bottom: 1px solid #374151;
}
.org-row {
  display: flex; flex-wrap: wrap; align-items: center; gap: 8px;
  font-size: 13px; color: #cbd5e1;
}
.org-item strong { color: #fff; font-weight: 600; }
.org-divider { color: #4b5563; }

/* 底部备案 */
.footer-bottom {
  padding-top: 16px;
  display: flex; flex-direction: column; gap: 8px;
}
.record-row {
  display: flex; flex-wrap: wrap; align-items: center; gap: 12px;
  font-size: 12px; color: #94a3b8;
}
.record-item { display: inline-flex; align-items: center; gap: 4px; }
.record-link { color: #94a3b8; text-decoration: none; transition: .15s; }
.record-link:hover { color: #60a5fa; }
.badge-icon { display: inline-flex; align-items: center; }
.record-divider {
  width: 1px; height: 12px; background: #4b5563;
}
.copyright { font-size: 12px; color: #64748b; margin: 0; }

@media (max-width: 1024px) {
  .footer-top { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 640px) {
  .footer-top { grid-template-columns: 1fr; }
  .org-row { flex-direction: column; align-items: flex-start; }
  .org-divider { display: none; }
  .record-row { flex-direction: column; align-items: flex-start; gap: 6px; }
  .record-divider { display: none; }
}
</style>
