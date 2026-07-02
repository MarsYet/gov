<template>
  <div class="cms-detail-page" v-loading="loading">
    <!-- 顶部横幅 -->
    <div class="banner">
      <div class="banner-inner">
        <el-breadcrumb separator="/" class="breadcrumb">
          <el-breadcrumb-item :to="{ path: '/cms/list' }">政务公开</el-breadcrumb-item>
          <el-breadcrumb-item v-if="article.columnName" :to="{ path: '/cms/list', query: { columnId: article.columnId } }">
            {{ article.columnName }}
          </el-breadcrumb-item>
          <el-breadcrumb-item>正文</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </div>

    <div v-if="article.id" class="page-body">
      <div class="main-wrap">
        <article class="article-main">
          <!-- 文章头部 -->
          <header class="article-header">
            <div class="article-tags">
              <el-tag v-if="article.isTop === 1" type="danger" size="small" effect="dark">置顶</el-tag>
              <el-tag v-if="article.isRecommend === 1" type="warning" size="small" effect="dark">推荐</el-tag>
              <el-tag v-if="article.isHot === 1" type="success" size="small" effect="dark">热门</el-tag>
              <el-tag size="small" effect="plain">{{ article.columnName }}</el-tag>
            </div>
            <h1 class="article-title">{{ article.title }}</h1>
            <p v-if="article.subTitle" class="article-subtitle">{{ article.subTitle }}</p>
            <div class="article-info">
              <span class="info-item"><el-icon><OfficeBuilding /></el-icon> {{ article.deptName || article.source || '政府网站' }}</span>
              <span class="info-item"><el-icon><Clock /></el-icon> 发布时间：{{ formatTime(article.publishTime) }}</span>
              <span class="info-item"><el-icon><View /></el-icon> 浏览：{{ article.viewCount || 0 }}次</span>
              <span v-if="article.authorName" class="info-item"><el-icon><User /></el-icon> 编辑：{{ article.authorName }}</span>
              <span v-if="article.source" class="info-item"><el-icon><Link /></el-icon> 来源：{{ article.source }}</span>
            </div>
          </header>

          <!-- 摘要 -->
          <div v-if="article.summary" class="article-summary">
            <el-icon color="#1a56db"><InfoFilled /></el-icon>
            <span>{{ article.summary }}</span>
          </div>

          <!-- 正文 -->
          <div class="article-content" v-html="article.content"></div>

          <!-- 附件 -->
          <div v-if="article.attachments && article.attachments.length" class="article-attachments">
            <div class="attachments-title">
              <el-icon><Paperclip /></el-icon>
              <span>附件下载（{{ article.attachments.length }}个）</span>
            </div>
            <ul class="attachments-list">
              <li v-for="att in article.attachments" :key="att.id" class="attachment-item">
                <div class="att-info">
                  <el-icon :size="20" :color="getFileColor(att.fileType)"><Document /></el-icon>
                  <div class="att-detail">
                    <div class="att-name">{{ att.fileName }}</div>
                    <div class="att-meta">
                      <span>{{ formatSize(att.fileSize) }}</span>
                      <em>·</em>
                      <span>下载 {{ att.downloadCount || 0 }} 次</span>
                      <em>·</em>
                      <span>{{ att.fileType || '未知' }}</span>
                    </div>
                  </div>
                </div>
                <el-button type="primary" plain size="small" @click="downloadAttachment(att)">
                  <el-icon><Download /></el-icon>下载
                </el-button>
              </li>
            </ul>
          </div>

          <!-- 上一篇/下一篇 -->
          <div class="prev-next">
            <div v-if="article.prev" class="prev-item" @click="goArticle(article.prev.id)">
              <el-icon><ArrowLeft /></el-icon>
              <div class="pn-info">
                <span class="pn-label">上一篇</span>
                <span class="pn-title">{{ article.prev.title }}</span>
              </div>
            </div>
            <div v-else class="prev-item disabled">
              <el-icon><ArrowLeft /></el-icon>
              <div class="pn-info">
                <span class="pn-label">上一篇</span>
                <span class="pn-title">已是第一篇</span>
              </div>
            </div>
            <div v-if="article.next" class="next-item" @click="goArticle(article.next.id)">
              <div class="pn-info">
                <span class="pn-label">下一篇</span>
                <span class="pn-title">{{ article.next.title }}</span>
              </div>
              <el-icon><ArrowRight /></el-icon>
            </div>
            <div v-else class="next-item disabled">
              <div class="pn-info">
                <span class="pn-label">下一篇</span>
                <span class="pn-title">已是最后一篇</span>
              </div>
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>

          <!-- 返回列表 -->
          <div class="back-bar">
            <el-button @click="goBack"><el-icon><Back /></el-icon> 返回列表</el-button>
          </div>
        </article>

        <!-- 右侧栏 -->
        <aside class="right-sidebar">
          <div class="sidebar-card">
            <div class="sidebar-title">
              <el-icon color="#ef4444"><Star /></el-icon>
              热门文章
            </div>
            <ul class="hot-list">
              <li
                v-for="(a, idx) in hotArticles"
                :key="a.id"
                class="hot-item"
                @click="goArticle(a.id)"
              >
                <em :class="['hot-rank', { 'rank-top': idx < 3 }]">{{ idx + 1 }}</em>
                <div class="hot-info">
                  <div class="hot-title">{{ a.title }}</div>
                  <div class="hot-meta">{{ formatDate(a.publishTime) }} · {{ a.viewCount || 0 }}次浏览</div>
                </div>
              </li>
            </ul>
          </div>

          <div class="sidebar-card">
            <div class="sidebar-title">
              <el-icon color="#f97316"><MagicStick /></el-icon>
              推荐阅读
            </div>
            <ul class="recommend-list">
              <li
                v-for="a in recommendArticles"
                :key="a.id"
                class="recommend-item"
                @click="goArticle(a.id)"
              >
                <img v-if="a.coverUrl" :src="a.coverUrl" class="rec-cover" :alt="a.title" />
                <div class="rec-info">
                  <div class="rec-title">{{ a.title }}</div>
                  <div class="rec-meta">{{ formatDate(a.publishTime) }}</div>
                </div>
              </li>
            </ul>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  OfficeBuilding, Clock, View, User, Link, InfoFilled, Paperclip, Document,
  Download, ArrowLeft, ArrowRight, Back, Star, MagicStick
} from '@element-plus/icons-vue'
import {
  getCmsArticleDetail, getCmsHotArticles, getCmsRecommendArticles, incAttachmentDownload
} from '@/api/index'

const router = useRouter()
const route = useRoute()

const article = ref({})
const hotArticles = ref([])
const recommendArticles = ref([])
const loading = ref(false)

const formatTime = (d) => {
  if (!d) return ''
  return String(d).substring(0, 16).replace('T', ' ')
}
const formatDate = (d) => {
  if (!d) return ''
  return String(d).substring(0, 10)
}
const formatSize = (bytes) => {
  if (!bytes) return '未知大小'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / 1024 / 1024).toFixed(1) + ' MB'
  return (bytes / 1024 / 1024 / 1024).toFixed(1) + ' GB'
}
const getFileColor = (type) => {
  if (!type) return '#666'
  const t = type.toLowerCase()
  if (t === 'pdf') return '#ef4444'
  if (t === 'doc' || t === 'docx') return '#2563eb'
  if (t === 'xls' || t === 'xlsx') return '#10b981'
  if (t === 'ppt' || t === 'pptx') return '#f97316'
  if (t === 'jpg' || t === 'jpeg' || t === 'png' || t === 'gif') return '#8b5cf6'
  if (t === 'zip' || t === 'rar') return '#6366f1'
  return '#666'
}

const fetchArticle = async (id) => {
  loading.value = true
  try {
    const res = await getCmsArticleDetail(id)
    article.value = res.data || {}
    // 滚动到顶部
    window.scrollTo({ top: 0, behavior: 'smooth' })
  } catch (e) {
    console.error('获取文章详情失败', e)
  } finally {
    loading.value = false
  }
}

const fetchSide = async () => {
  try {
    const [hot, rec] = await Promise.all([
      getCmsHotArticles(10),
      getCmsRecommendArticles(5)
    ])
    hotArticles.value = hot.data || []
    recommendArticles.value = rec.data || []
  } catch (e) { console.error('获取侧栏失败', e) }
}

const goArticle = (id) => {
  router.push(`/cms/detail/${id}`)
}

const goBack = () => {
  router.push('/cms/list')
}

const downloadAttachment = async (att) => {
  try {
    // 增加下载次数
    await incAttachmentDownload(att.id)
    // 打开新窗口下载
    window.open(att.fileUrl, '_blank')
    // 本地更新次数
    att.downloadCount = (att.downloadCount || 0) + 1
    ElMessage.success('开始下载')
  } catch (e) {
    // 失败也尝试打开
    window.open(att.fileUrl, '_blank')
  }
}

watch(() => route.params.id, (newId) => {
  if (newId) fetchArticle(newId)
})

onMounted(() => {
  if (route.params.id) fetchArticle(route.params.id)
  fetchSide()
})
</script>

<style scoped>
.cms-detail-page { background: #f5f7fa; min-height: 100vh; }

/* 顶部 */
.banner {
  background: linear-gradient(135deg, #1a56db 0%, #2563eb 100%);
  padding: 16px 0;
}
.banner-inner { max-width: 1200px; margin: 0 auto; padding: 0 24px; }
:deep(.el-breadcrumb__inner), :deep(.el-breadcrumb__separator), :deep(.el-breadcrumb__inner a) {
  color: #fff !important;
}

/* 主体 */
.page-body { padding: 20px 0; }
.main-wrap {
  max-width: 1200px; margin: 0 auto; padding: 0 24px;
  display: flex; gap: 24px;
}

/* 文章主体 */
.article-main {
  flex: 1; min-width: 0; background: #fff;
  border-radius: 8px; padding: 32px 40px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}

.article-tags {
  display: flex; gap: 6px; margin-bottom: 12px; flex-wrap: wrap;
}

.article-title {
  font-size: 26px; font-weight: 700; color: #1a1a1a;
  line-height: 1.4; margin: 0 0 8px;
}
.article-subtitle {
  font-size: 15px; color: #666; margin: 0 0 16px; font-weight: normal;
}

.article-info {
  display: flex; flex-wrap: wrap; gap: 18px;
  padding: 14px 0; border-top: 1px solid #f0f0f0; border-bottom: 1px solid #f0f0f0;
  font-size: 13px; color: #999;
}
.info-item { display: flex; align-items: center; gap: 5px; }

.article-summary {
  background: #f0f5ff; border-left: 4px solid #1a56db;
  padding: 12px 16px; border-radius: 4px; margin: 20px 0;
  display: flex; gap: 8px; align-items: flex-start;
  font-size: 14px; color: #555; line-height: 1.6;
}

/* 正文 */
:deep(.article-content) {
  margin: 24px 0; line-height: 1.85; font-size: 16px; color: #333;
  word-wrap: break-word;
}
:deep(.article-content h1) {
  font-size: 24px; font-weight: 700; color: #1a1a1a;
  margin: 28px 0 14px; padding-bottom: 8px; border-bottom: 2px solid #f0f5ff;
}
:deep(.article-content h2) {
  font-size: 20px; font-weight: 600; color: #1a1a1a;
  margin: 24px 0 12px; padding-left: 10px; border-left: 4px solid #1a56db;
}
:deep(.article-content h3) {
  font-size: 17px; font-weight: 600; color: #333;
  margin: 18px 0 10px;
}
:deep(.article-content p) { margin: 10px 0; }
:deep(.article-content ul), :deep(.article-content ol) {
  margin: 10px 0; padding-left: 28px;
}
:deep(.article-content li) { margin: 6px 0; }
:deep(.article-content strong) { color: #1a1a1a; font-weight: 600; }
:deep(.article-content img) {
  max-width: 100%; height: auto; border-radius: 6px; margin: 12px 0;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
}
:deep(.article-content table) {
  width: 100%; border-collapse: collapse; margin: 14px 0;
  font-size: 14px;
}
:deep(.article-content table th),
:deep(.article-content table td) {
  border: 1px solid #e0e0e0; padding: 8px 12px; text-align: left;
}
:deep(.article-content table th) { background: #f0f5ff; font-weight: 600; }
:deep(.article-content blockquote) {
  margin: 14px 0; padding: 12px 16px; background: #fffbe6;
  border-left: 4px solid #faad14; border-radius: 4px;
  color: #555; font-style: italic;
}
:deep(.article-content a) {
  color: #1a56db; text-decoration: none; border-bottom: 1px dashed #1a56db;
}
:deep(.article-content a:hover) { color: #2563eb; border-bottom-style: solid; }

/* 附件 */
.article-attachments {
  margin: 28px 0 0; padding: 20px; background: #fafbff;
  border-radius: 8px; border: 1px solid #e8ecf1;
}
.attachments-title {
  display: flex; align-items: center; gap: 6px;
  font-size: 15px; font-weight: 600; color: #1a1a1a;
  margin-bottom: 14px;
}
.attachments-list { list-style: none; padding: 0; margin: 0; }
.attachment-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 10px 12px; background: #fff; border-radius: 6px;
  margin-bottom: 8px; transition: all 0.15s;
}
.attachment-item:last-child { margin-bottom: 0; }
.attachment-item:hover { box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.att-info { display: flex; align-items: center; gap: 10px; flex: 1; min-width: 0; }
.att-detail { flex: 1; min-width: 0; }
.att-name { font-size: 14px; color: #333; margin-bottom: 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.att-meta { font-size: 12px; color: #999; display: flex; gap: 6px; }
.att-meta em { font-style: normal; color: #ccc; }

/* 上一篇/下一篇 */
.prev-next {
  margin: 24px 0 0; padding-top: 20px; border-top: 1px solid #f0f0f0;
  display: flex; justify-content: space-between; gap: 16px;
}
.prev-item, .next-item {
  flex: 1; display: flex; align-items: center; gap: 8px;
  padding: 12px 16px; background: #fafbff; border-radius: 6px;
  cursor: pointer; transition: all 0.15s; border: 1px solid #e8ecf1;
}
.prev-item:hover, .next-item:hover { border-color: #1a56db; background: #f0f5ff; }
.prev-item.disabled, .next-item.disabled { opacity: 0.5; cursor: not-allowed; }
.next-item { justify-content: flex-end; text-align: right; }
.pn-info { display: flex; flex-direction: column; gap: 2px; min-width: 0; }
.pn-label { font-size: 11px; color: #999; }
.pn-title {
  font-size: 13px; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  max-width: 360px;
}

.back-bar { margin-top: 20px; text-align: center; }

/* 右侧栏 */
.right-sidebar { width: 300px; flex-shrink: 0; }
.sidebar-card {
  background: #fff; border-radius: 8px; padding: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05); margin-bottom: 16px;
}
.sidebar-title {
  font-size: 15px; font-weight: 600; color: #1a1a1a;
  padding-bottom: 12px; border-bottom: 2px solid #f0f5ff;
  margin-bottom: 8px; display: flex; align-items: center; gap: 6px;
}
.hot-list, .recommend-list { list-style: none; padding: 0; margin: 0; }
.hot-item {
  display: flex; align-items: flex-start; gap: 10px;
  padding: 10px 4px; border-bottom: 1px dashed #f0f0f0; cursor: pointer;
}
.hot-item:last-child { border-bottom: none; }
.hot-item:hover .hot-title { color: #1a56db; }
.hot-rank {
  width: 20px; height: 20px; border-radius: 4px; background: #f0f0f0;
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-style: normal; font-weight: 600; color: #999; flex-shrink: 0;
}
.hot-rank.rank-top { background: #ef4444; color: #fff; }
.hot-info { flex: 1; min-width: 0; }
.hot-title {
  font-size: 13px; color: #333; line-height: 1.4; margin-bottom: 4px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.hot-meta { font-size: 11px; color: #999; }

.recommend-item {
  display: flex; gap: 10px; padding: 10px 4px;
  border-bottom: 1px dashed #f0f0f0; cursor: pointer;
}
.recommend-item:last-child { border-bottom: none; }
.recommend-item:hover .rec-title { color: #1a56db; }
.rec-cover { width: 80px; height: 56px; border-radius: 4px; object-fit: cover; flex-shrink: 0; }
.rec-info { flex: 1; min-width: 0; }
.rec-title {
  font-size: 13px; color: #333; line-height: 1.4; margin-bottom: 6px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.rec-meta { font-size: 11px; color: #999; }

@media (max-width: 1024px) {
  .right-sidebar { display: none; }
  .article-main { padding: 20px; }
}
</style>
