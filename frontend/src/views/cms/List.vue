<template>
  <div class="cms-list-page">
    <!-- 顶部横幅 -->
    <div class="banner">
      <div class="banner-inner">
        <div class="banner-left">
          <h1>政务公开</h1>
          <p class="banner-sub">让权力在阳光下运行 · 推进政务公开透明</p>
        </div>
        <div class="search-box">
          <el-input
            v-model="query.keyword"
            placeholder="搜索政策法规、通知公告、部门动态..."
            size="default"
            clearable
            @keyup.enter="doSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="doSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </div>

    <div class="page-body">
      <div class="main-wrap">
        <!-- 左侧栏目导航 -->
        <aside class="column-sidebar">
          <div class="sidebar-card">
            <div class="sidebar-title">
              <span class="title-bar"></span>
              <el-icon><Folder /></el-icon>
              栏目导航
            </div>
            <ul class="column-list">
              <li
                :class="['column-item', { active: !query.columnId }]"
                @click="selectColumn(null)"
              >
                <span class="col-icon icon-all"><el-icon><Document /></el-icon></span>
                <span class="col-name">全部文章</span>
                <em class="count">{{ totalAll }}</em>
              </li>
              <li
                v-for="(c, idx) in columns"
                :key="c.id"
                :class="['column-item', { active: query.columnId === c.id }]"
                @click="selectColumn(c.id)"
              >
                <span :class="['col-icon', 'icon-' + (idx % 8)]">
                  <el-icon><component :is="getIcon(c.icon)" /></el-icon>
                </span>
                <span class="col-name">{{ c.columnName }}</span>
                <em class="count">{{ c.articleCount || 0 }}</em>
              </li>
            </ul>
          </div>
        </aside>

        <!-- 中间内容区 -->
        <div class="main-content">
          <!-- 置顶文章轮播 -->
          <div v-if="topArticles.length && !query.columnId && !query.keyword" class="top-carousel">
            <el-carousel height="280px" :interval="5000" arrow="hover" indicator-position="outside">
              <el-carousel-item v-for="a in topArticles" :key="a.id">
                <div class="carousel-item" @click="goDetail(a)">
                  <img :src="a.coverUrl" :alt="a.title" class="carousel-cover" />
                  <div class="carousel-mask">
                    <el-tag type="danger" size="small" effect="dark">置顶</el-tag>
                    <h3>{{ a.title }}</h3>
                    <p>{{ a.summary }}</p>
                  </div>
                </div>
              </el-carousel-item>
            </el-carousel>
          </div>

          <!-- 排序条 -->
          <div class="sort-bar">
            <div class="current-column">
              <span class="title-bar"></span>
              <el-icon color="#1a56db"><Folder /></el-icon>
              <span>{{ currentColumnName }}</span>
            </div>
            <div class="sort-tabs">
              <span :class="['tab', { active: query.sort === 'latest' }]" @click="setSort('latest')">
                <el-icon><Clock /></el-icon> 最新发布
              </span>
              <span :class="['tab', { active: query.sort === 'hot' }]" @click="setSort('hot')">
                <el-icon><View /></el-icon> 热门文章
              </span>
              <span :class="['tab', { active: query.sort === 'recommend' }]" @click="setSort('recommend')">
                <el-icon><MagicStick /></el-icon> 推荐
              </span>
            </div>
          </div>

          <!-- 文章列表 -->
          <div class="article-list" v-loading="loading">
            <div
              v-for="a in articles"
              :key="a.id"
              class="article-item"
              @click="goDetail(a)"
            >
              <div class="article-cover">
                <img :src="a.coverUrl" :alt="a.title" />
                <el-tag v-if="a.isTop === 1" type="danger" size="small" effect="dark" class="cover-tag">置顶</el-tag>
                <el-tag v-else-if="a.isRecommend === 1" type="warning" size="small" effect="dark" class="cover-tag">推荐</el-tag>
              </div>
              <div class="article-info">
                <h3 class="article-title">{{ a.title }}</h3>
                <p class="article-summary">{{ a.summary || '点击查看详细内容' }}</p>
                <div class="article-meta">
                  <span class="meta-item"><el-icon><OfficeBuilding /></el-icon> {{ a.deptName || a.source || '政府网站' }}</span>
                  <span class="meta-item"><el-icon><Clock /></el-icon> {{ formatDate(a.publishTime) }}</span>
                  <span class="meta-item"><el-icon><View /></el-icon> {{ a.viewCount || 0 }}次浏览</span>
                  <el-tag size="small" effect="plain" type="info">{{ a.columnName }}</el-tag>
                </div>
              </div>
            </div>
            <div v-if="!loading && articles.length === 0" class="empty-state">
              <el-empty description="暂无文章" />
            </div>
          </div>

          <!-- 分页 -->
          <div class="pagination-bar">
            <el-pagination
              v-model:current-page="query.page"
              v-model:page-size="query.pageSize"
              :total="total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @change="fetchArticles"
              background
            />
          </div>
        </div>

        <!-- 右侧栏 -->
        <aside class="right-sidebar">
          <div class="sidebar-card">
            <div class="sidebar-title">
              <span class="title-bar"></span>
              <el-icon color="#ef4444"><Star /></el-icon>
              热门文章
            </div>
            <ul class="hot-list">
              <li
                v-for="(a, idx) in hotArticles"
                :key="a.id"
                class="hot-item"
                @click="goDetail(a)"
              >
                <em :class="['hot-rank', { 'rank-top': idx < 3 }]">{{ idx + 1 }}</em>
                <div class="hot-info">
                  <div class="hot-title">{{ a.title }}</div>
                  <div class="hot-meta">
                    <span>{{ formatDate(a.publishTime) }}</span>
                    <em>· {{ a.viewCount || 0 }}次浏览</em>
                  </div>
                </div>
              </li>
            </ul>
          </div>

          <div class="sidebar-card">
            <div class="sidebar-title">
              <span class="title-bar"></span>
              <el-icon color="#f97316"><MagicStick /></el-icon>
              推荐阅读
            </div>
            <ul class="recommend-list">
              <li
                v-for="a in recommendArticles"
                :key="a.id"
                class="recommend-item"
                @click="goDetail(a)"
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
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  Search, Document, Folder, Clock, View, OfficeBuilding, Star, MagicStick,
  Bell, Briefcase, Guide, Money, User
} from '@element-plus/icons-vue'
import {
  getCmsColumns, getCmsArticles, getCmsTopArticles, getCmsHotArticles, getCmsRecommendArticles
} from '@/api/index'

const router = useRouter()
const route = useRoute()

const columns = ref([])
const articles = ref([])
const topArticles = ref([])
const hotArticles = ref([])
const recommendArticles = ref([])
const total = ref(0)
const totalAll = ref(0)
const loading = ref(false)

const query = reactive({
  page: 1,
  pageSize: 10,
  columnId: route.query.columnId ? Number(route.query.columnId) : null,
  keyword: route.query.keyword || '',
  sort: 'latest'
})

const iconMap = {
  Document, Bell, OfficeBuilding, Briefcase, View, Guide, Money, User
}
const getIcon = (name) => iconMap[name] || Document

const currentColumnName = computed(() => {
  if (query.keyword) return `搜索：${query.keyword}`
  if (query.columnId) {
    const c = columns.value.find(x => x.id === query.columnId)
    return c ? c.columnName : '栏目'
  }
  return '全部文章'
})

const selectColumn = (id) => {
  query.columnId = id
  query.page = 1
  fetchArticles()
}

const setSort = (s) => {
  query.sort = s
  query.page = 1
  fetchArticles()
}

const doSearch = () => {
  query.page = 1
  fetchArticles()
}

const goDetail = (a) => {
  router.push(`/cms/detail/${a.id}`)
}

const formatDate = (d) => {
  if (!d) return ''
  return String(d).substring(0, 10)
}

const fetchColumns = async () => {
  try {
    const res = await getCmsColumns()
    columns.value = res.data || []
    totalAll.value = columns.value.reduce((sum, c) => sum + (c.articleCount || 0), 0)
  } catch (e) { console.error('获取栏目失败', e) }
}

const fetchArticles = async () => {
  loading.value = true
  try {
    const params = {
      page: query.page,
      pageSize: query.pageSize,
      sort: query.sort
    }
    if (query.columnId) params.columnId = query.columnId
    if (query.keyword) params.keyword = query.keyword
    const res = await getCmsArticles(params)
    articles.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('获取文章失败', e)
  } finally {
    loading.value = false
  }
}

const fetchSideData = async () => {
  try {
    const [top, hot, rec] = await Promise.all([
      getCmsTopArticles(5),
      getCmsHotArticles(10),
      getCmsRecommendArticles(5)
    ])
    topArticles.value = top.data || []
    hotArticles.value = hot.data || []
    recommendArticles.value = rec.data || []
  } catch (e) { console.error('获取侧栏数据失败', e) }
}

watch(() => route.query, (q) => {
  if (q.columnId !== undefined) {
    query.columnId = q.columnId ? Number(q.columnId) : null
    query.page = 1
    fetchArticles()
  }
  if (q.keyword !== undefined) {
    query.keyword = q.keyword || ''
    query.page = 1
    fetchArticles()
  }
})

onMounted(() => {
  fetchColumns()
  fetchArticles()
  fetchSideData()
})
</script>

<style scoped>
.cms-list-page { background: #f5f7fa; }

/* 顶部横幅 - 紧凑横条 */
.banner {
  background: linear-gradient(135deg, #1a56db 0%, #2563eb 50%, #1e40af 100%);
  padding: 16px 0;
  position: relative;
  overflow: hidden;
}
.banner::before {
  content: '';
  position: absolute;
  right: -60px; top: -60px;
  width: 200px; height: 200px;
  background: rgba(255,255,255,0.05);
  border-radius: 50%;
}
.banner::after {
  content: '';
  position: absolute;
  left: -40px; bottom: -80px;
  width: 160px; height: 160px;
  background: rgba(255,255,255,0.04);
  border-radius: 50%;
}
.banner-inner {
  max-width: 1280px; margin: 0 auto; padding: 0 24px;
  display: flex; align-items: center; justify-content: space-between;
  gap: 24px; position: relative; z-index: 1;
}
.banner-left h1 {
  font-size: 20px; font-weight: 700; color: #fff; margin: 0 0 2px;
  letter-spacing: 0.03em; white-space: nowrap;
}
.banner-sub {
  font-size: 12px; color: rgba(255,255,255,0.75); margin: 0; white-space: nowrap;
}
.search-box { width: 420px; flex-shrink: 0; }
.search-box :deep(.el-input__wrapper) {
  border-radius: 6px 0 0 6px; box-shadow: none; background: rgba(255,255,255,0.95);
}
.search-box :deep(.el-input-group__append) {
  border-radius: 0 6px 6px 0; background: rgba(0,0,0,0.2); color: #fff; border: none; box-shadow: none;
  padding: 0 16px;
}
.search-box :deep(.el-input-group__append:hover) {
  background: rgba(0,0,0,0.3);
}

/* 主体 */
.page-body {
  padding: 20px 0 40px;
  background: linear-gradient(180deg, #f5f8ff 0%, #eef2f7 100%);
  min-height: 400px;
}
.main-wrap {
  max-width: 1280px; margin: 0 auto; padding: 0 24px;
  display: flex; gap: 20px;
}

/* 通用标题栏（蓝色竖条装饰） */
.title-bar {
  display: inline-block;
  width: 4px; height: 16px;
  background: linear-gradient(180deg, #1a56db, #2563eb);
  border-radius: 2px;
  margin-right: 8px;
  flex-shrink: 0;
}

/* 卡片通用 */
.sidebar-card {
  background: #fff; border-radius: 8px; padding: 14px 16px;
  box-shadow: 0 2px 8px rgba(26,86,219,0.06);
  margin-bottom: 16px;
  border-top: 3px solid #1a56db;
}
.sidebar-title {
  font-size: 15px; font-weight: 700; color: #1a1a1a;
  padding-bottom: 12px; border-bottom: 1px solid #f0f0f0;
  margin-bottom: 10px; display: flex; align-items: center; gap: 4px;
}

/* 左侧栏目导航 */
.column-sidebar { width: 220px; flex-shrink: 0; }
.column-list { list-style: none; padding: 0; margin: 0; }
.column-item {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 8px; border-radius: 6px; cursor: pointer;
  font-size: 14px; color: #333; transition: all 0.15s;
  margin-bottom: 2px;
}
.column-item:hover {
  background: #f0f5ff; color: #1a56db;
}
.column-item.active {
  background: linear-gradient(90deg, #1a56db 0%, #2563eb 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(26,86,219,0.3);
}
.column-item.active .col-icon {
  background: rgba(255,255,255,0.25) !important;
  color: #fff !important;
}
.column-item.active .count {
  color: rgba(255,255,255,0.95);
  background: rgba(255,255,255,0.2);
}
.col-name { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.count {
  font-style: normal; font-size: 11px; padding: 2px 8px;
  background: #f0f0f0; border-radius: 10px; color: #666;
  flex-shrink: 0;
}

/* 栏目彩色图标 */
.col-icon {
  width: 28px; height: 28px; border-radius: 6px;
  display: flex; align-items: center; justify-content: center;
  font-size: 15px; flex-shrink: 0;
  color: #fff;
}
.col-icon .el-icon { font-size: 15px; }
.icon-all { background: linear-gradient(135deg, #6366f1, #818cf8); }
.icon-0 { background: linear-gradient(135deg, #1a56db, #3b82f6); }
.icon-1 { background: linear-gradient(135deg, #0891b2, #06b6d4); }
.icon-2 { background: linear-gradient(135deg, #059669, #10b981); }
.icon-3 { background: linear-gradient(135deg, #d97706, #f59e0b); }
.icon-4 { background: linear-gradient(135deg, #dc2626, #ef4444); }
.icon-5 { background: linear-gradient(135deg, #7c3aed, #8b5cf6); }
.icon-6 { background: linear-gradient(135deg, #db2777, #ec4899); }
.icon-7 { background: linear-gradient(135deg, #4f46e5, #6366f1); }

/* 中间内容 */
.main-content { flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 16px; }

/* 轮播 */
.top-carousel {
  background: #fff; border-radius: 8px; overflow: hidden;
  box-shadow: 0 2px 8px rgba(26,86,219,0.06);
  border-top: 3px solid #1a56db;
}
.carousel-item {
  position: relative; height: 280px; cursor: pointer; overflow: hidden;
}
.carousel-cover { width: 100%; height: 100%; object-fit: cover; transition: transform 0.4s; }
.carousel-item:hover .carousel-cover { transform: scale(1.05); }
.carousel-mask {
  position: absolute; left: 0; right: 0; bottom: 0;
  padding: 20px 24px;
  background: linear-gradient(to top, rgba(0,0,0,0.9), rgba(0,0,0,0.2));
  color: #fff;
}
.carousel-mask h3 {
  font-size: 20px; font-weight: 600; margin: 8px 0 6px;
  display: -webkit-box; -webkit-line-clamp: 1; -webkit-box-orient: vertical; overflow: hidden;
}
.carousel-mask p {
  font-size: 13px; margin: 0; opacity: 0.9;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}

/* 排序条 */
.sort-bar {
  background: #fff; border-radius: 8px; padding: 12px 16px;
  display: flex; align-items: center; justify-content: space-between;
  box-shadow: 0 2px 8px rgba(26,86,219,0.06);
  border-top: 3px solid #1a56db;
}
.current-column {
  display: flex; align-items: center; gap: 4px;
  font-size: 15px; font-weight: 700; color: #1a1a1a;
}
.sort-tabs { display: flex; gap: 4px; }
.tab {
  display: flex; align-items: center; gap: 4px;
  padding: 6px 14px; border-radius: 6px; cursor: pointer;
  font-size: 13px; color: #666; transition: all 0.15s;
}
.tab .el-icon { font-size: 13px; }
.tab:hover { background: #f0f5ff; color: #1a56db; }
.tab.active {
  background: linear-gradient(135deg, #1a56db, #2563eb);
  color: #fff;
  box-shadow: 0 2px 6px rgba(26,86,219,0.3);
}

/* 文章列表 */
.article-list {
  background: #fff; border-radius: 8px; padding: 4px 16px;
  box-shadow: 0 2px 8px rgba(26,86,219,0.06); flex: 1;
  border-top: 3px solid #1a56db;
}
.article-item {
  display: flex; gap: 16px; padding: 16px 8px;
  border-bottom: 1px solid #f0f0f0; cursor: pointer; transition: all 0.15s;
  border-radius: 6px;
}
.article-item:last-child { border-bottom: none; }
.article-item:hover {
  background: linear-gradient(90deg, #f5f8ff 0%, #fff 100%);
  box-shadow: 0 2px 8px rgba(26,86,219,0.08);
}
.article-cover {
  position: relative; width: 200px; height: 130px; flex-shrink: 0;
  border-radius: 6px; overflow: hidden;
  border: 1px solid #e8ecf1;
}
.article-cover img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s; }
.article-item:hover .article-cover img { transform: scale(1.08); }
.cover-tag {
  position: absolute; top: 8px; left: 8px;
}
.article-info { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.article-title {
  font-size: 17px; font-weight: 600; color: #1a1a1a; margin: 0 0 8px;
  line-height: 1.4; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.article-item:hover .article-title { color: #1a56db; }
.article-summary {
  font-size: 13px; color: #666; line-height: 1.6; margin: 0 0 auto;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.article-meta {
  display: flex; align-items: center; gap: 16px;
  margin-top: 12px; font-size: 12px; color: #999;
}
.meta-item { display: flex; align-items: center; gap: 4px; }

.empty-state { padding: 40px 0; }

/* 分页 */
.pagination-bar {
  background: #fff; border-radius: 8px; padding: 14px 16px;
  display: flex; justify-content: flex-end;
  box-shadow: 0 2px 8px rgba(26,86,219,0.06);
  border-top: 3px solid #1a56db;
}

/* 右侧栏 */
.right-sidebar { width: 280px; flex-shrink: 0; }
.hot-list, .recommend-list { list-style: none; padding: 0; margin: 0; }
.hot-item {
  display: flex; align-items: flex-start; gap: 10px;
  padding: 10px 4px; border-bottom: 1px dashed #f0f0f0; cursor: pointer;
  transition: all 0.15s;
}
.hot-item:last-child { border-bottom: none; }
.hot-item:hover { padding-left: 8px; }
.hot-item:hover .hot-title { color: #1a56db; }
.hot-rank {
  width: 22px; height: 22px; border-radius: 4px; background: #f0f0f0;
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-style: normal; font-weight: 700; color: #999;
  flex-shrink: 0;
}
.hot-rank.rank-top { background: linear-gradient(135deg, #dc2626, #ef4444); color: #fff; }
.hot-info { flex: 1; min-width: 0; }
.hot-title {
  font-size: 13px; color: #333; line-height: 1.4; margin-bottom: 4px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
  transition: color 0.15s;
}
.hot-meta { font-size: 11px; color: #999; }
.hot-meta em { font-style: normal; }

.recommend-item {
  display: flex; gap: 10px; padding: 10px 4px;
  border-bottom: 1px dashed #f0f0f0; cursor: pointer;
  transition: all 0.15s;
}
.recommend-item:last-child { border-bottom: none; }
.recommend-item:hover { padding-left: 8px; }
.recommend-item:hover .rec-title { color: #1a56db; }
.rec-cover {
  width: 80px; height: 56px; border-radius: 4px; object-fit: cover; flex-shrink: 0;
  border: 1px solid #e8ecf1;
}
.rec-info { flex: 1; min-width: 0; }
.rec-title {
  font-size: 13px; color: #333; line-height: 1.4; margin-bottom: 6px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
  transition: color 0.15s;
}
.rec-meta { font-size: 11px; color: #999; }

@media (max-width: 1200px) {
  .column-sidebar, .right-sidebar { display: none; }
  .main-wrap { padding: 0 16px; }
}

@media (max-width: 768px) {
  .banner-inner {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  .search-box { width: 100%; }
  .banner-left h1 { font-size: 18px; }
}
</style>
