<template>
  <div class="portal-home">
    <!-- 顶部搜索区 -->
    <div class="search-banner">
      <div class="banner-inner">
        <h1>政务服务办事大厅</h1>
        <p class="banner-sub">成都市便民服务平台 · 一网通办</p>
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索办事事项，如：户口迁移、社保卡..."
            size="large"
            clearable
            @keyup.enter="doSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="doSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
        <div class="hot-words">
          <span class="hot-label">热门：</span>
          <span v-for="w in hotWords" :key="w" class="hot-word" @click="searchKeyword = w; doSearch()">{{ w }}</span>
        </div>
      </div>
    </div>

    <!-- 政务公开（全宽醒目区域） -->
    <div class="cms-banner-section" v-if="cmsArticles.length || cmsCarousel.length">
      <div class="cms-banner-inner">
        <div class="cms-banner-header">
          <div class="cms-banner-title">
            <h2>政务公开</h2>
            <p>政府政策、通知公告、部门动态等公开信息</p>
          </div>
          <router-link to="/cms/list" class="cms-more-link">查看全部 ></router-link>
        </div>

        <div class="cms-banner-grid">
          <!-- 左：轮播置顶 -->
          <div class="cms-banner-carousel" v-if="cmsCarousel.length">
            <el-carousel height="320px" :interval="5000" arrow="hover">
              <el-carousel-item v-for="a in cmsCarousel" :key="a.id">
                <div class="cms-carousel-item" @click="goToCmsDetail(a.id)">
                  <img :src="a.coverUrl" :alt="a.title" class="cms-carousel-img" />
                  <div class="cms-carousel-mask">
                    <el-tag size="small" type="danger" effect="dark">置顶</el-tag>
                    <h3>{{ a.title }}</h3>
                    <div class="cms-carousel-meta">
                      <span>{{ a.deptName }}</span>
                      <span><el-icon><View /></el-icon> {{ a.viewCount }}</span>
                    </div>
                  </div>
                </div>
              </el-carousel-item>
            </el-carousel>
          </div>

          <!-- 中：最新文章列表 -->
          <div class="cms-banner-list">
            <div
              v-for="a in cmsArticles"
              :key="a.id"
              class="cms-banner-item"
              @click="goToCmsDetail(a.id)"
            >
              <img v-if="a.coverUrl" :src="a.coverUrl" class="cms-banner-cover" :alt="a.title" />
              <div class="cms-banner-content">
                <div class="cms-banner-item-title">
                  <el-tag v-if="a.isTop" size="small" type="danger" effect="plain">置顶</el-tag>
                  <el-tag v-if="a.isRecommend" size="small" type="warning" effect="plain">推荐</el-tag>
                  <h4>{{ a.title }}</h4>
                </div>
                <p class="cms-banner-summary">{{ a.summary }}</p>
                <div class="cms-banner-meta">
                  <el-tag size="small" effect="plain">{{ a.columnName }}</el-tag>
                  <span>{{ a.deptName }}</span>
                  <span><el-icon><Clock /></el-icon> {{ formatDate(a.publishTime) }}</span>
                  <span><el-icon><View /></el-icon> {{ a.viewCount }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 右：热门阅读榜 -->
          <div class="cms-banner-hot" v-if="cmsHot.length">
            <div class="cms-hot-header"><el-icon><Star /></el-icon> 热门阅读</div>
            <div class="cms-hot-items">
              <div
                v-for="(a, idx) in cmsHot"
                :key="a.id"
                class="cms-hot-row"
                @click="goToCmsDetail(a.id)"
              >
                <span class="cms-hot-rank" :class="'rank-' + (idx + 1)">{{ idx + 1 }}</span>
                <span class="cms-hot-name">{{ a.title }}</span>
                <span class="cms-hot-views">{{ a.viewCount }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="home-body">
      <!-- 主体内容区 -->
      <div class="main-content">
        <!-- 按服务对象分类 -->
        <div class="section-block">
          <div class="section-header">
            <h2>按服务对象</h2>
            <p class="section-desc">根据您的身份快速找到相关服务</p>
          </div>
          <div class="service-type-grid">
            <div
              v-for="item in serviceTypeCards"
              :key="item.type"
              class="service-type-card"
              @click="goToServiceSection('type', item.type)"
            >
              <div class="card-icon">
                <img :src="item.image" :alt="item.title" class="card-icon-img" />
              </div>
              <div class="card-content">
                <h3>{{ item.title }}</h3>
                <p>{{ item.desc }}</p>
              </div>
              <el-icon class="card-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </div>

        <!-- 按部门分类 -->
        <div class="section-block">
          <div class="section-header">
            <h2>按部门分类</h2>
            <p class="section-desc">根据办理部门快速定位服务</p>
          </div>
          <div class="dept-grid">
            <div
              v-for="dept in departmentCards"
              :key="dept.name"
              class="dept-card"
              @click="goToServiceSection('dept', dept.name)"
            >
              <div class="dept-icon">
                <img :src="dept.image" :alt="dept.name" class="dept-icon-img" />
              </div>
              <div class="dept-name">{{ dept.name }}</div>
              <div class="dept-count">{{ dept.count }}项服务</div>
            </div>
          </div>
        </div>

        <!-- 按主题分类 -->
        <div class="section-block">
          <div class="section-header">
            <h2>按主题分类</h2>
            <p class="section-desc">一件事一次办，让办事更便捷</p>
          </div>
          <div class="theme-grid">
            <div
              v-for="theme in themeCards"
              :key="theme.tag"
              class="theme-card"
              @click="goToServiceSection('theme', theme.tag)"
            >
              <div class="theme-icon">
                <img :src="theme.image" :alt="theme.title" class="theme-icon-img" />
              </div>
              <div class="theme-content">
                <h3>{{ theme.title }}</h3>
                <p>{{ theme.desc }}</p>
                <div class="theme-items">
                  <span v-for="item in theme.items" :key="item" class="theme-item-tag">{{ item }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 高频事项 -->
        <div class="section-block">
          <div class="section-header">
            <h2>高频事项</h2>
            <p class="section-desc">市民最常办理的服务事项</p>
          </div>
          <div class="hot-items-grid">
            <div
              v-for="item in hotItems"
              :key="item.id"
              class="hot-item-card"
              @click="goToDetail(item)"
            >
              <div class="hot-item-header">
                <h4>{{ item.itemName }}</h4>
                <el-tag size="small" type="info" effect="plain">{{ item.categoryName }}</el-tag>
              </div>
              <p class="hot-item-desc">{{ item.description }}</p>
              <div class="hot-item-meta">
                <span><el-icon><Clock /></el-icon> {{ item.processingTime || '5个工作日' }}</span>
                <el-button type="primary" link size="small" @click.stop="goToApply(item)">立即申请</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧栏 -->
      <div class="side-block">
        <div class="side-card">
          <div class="side-card-header">
            <h3>我的办件</h3>
            <router-link to="/workorder/my-applications" class="more-link">查看全部</router-link>
          </div>
          <div class="my-stats">
            <div class="stat-item" v-for="s in stats" :key="s.label">
              <div class="stat-num" :style="{ color: s.color }">{{ s.value }}</div>
              <div class="stat-label">{{ s.label }}</div>
            </div>
          </div>
          <div v-if="recentWorks.length" class="recent-list">
            <div
              v-for="w in recentWorks"
              :key="w.id"
              class="recent-item"
              @click="goToWorkorderDetail(w.id)"
            >
              <span class="recent-title">{{ w.title }}</span>
              <el-tag :type="statusType(w.status)" size="small">{{ w.status }}</el-tag>
            </div>
          </div>
          <div v-else class="empty-tip">暂无办件记录</div>
        </div>

        <div class="side-card" v-if="notices.length">
          <div class="side-card-header">
            <h3>最新公告</h3>
            <span class="more-link" @click="openNoticeList">查看全部</span>
          </div>
          <div class="notice-list">
            <div v-for="n in notices" :key="n.id" class="notice-item" @click="openNotice(n)">
              <el-tag :type="n.noticeType==='公告'?'danger':n.noticeType==='提醒'?'warning':''" size="small" effect="plain">{{ n.noticeType || '通知' }}</el-tag>
              <span class="notice-title">{{ n.title }}</span>
              <span class="notice-time">{{ formatDate(n.createTime) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="noticeDetailVisible" :title="currentNotice?.title" width="640px" append-to-body>
      <div v-if="currentNotice" class="notice-detail">
        <div class="notice-detail-meta">
          <el-tag :type="currentNotice.noticeType==='公告'?'danger':currentNotice.noticeType==='提醒'?'warning':''" size="small" effect="plain">
            {{ currentNotice.noticeType || '通知' }}
          </el-tag>
          <span class="meta-text">发布人：{{ currentNotice.publisherName || '系统' }}</span>
          <span class="meta-text">发布时间：{{ formatDate(currentNotice.createTime) }}</span>
        </div>
        <div class="notice-detail-content">{{ currentNotice.content }}</div>
      </div>
    </el-dialog>

    <!-- 公告列表弹窗 -->
    <el-dialog v-model="noticeListVisible" title="全部公告" width="720px" append-to-body>
      <div class="notice-list-dialog">
        <div v-for="n in allNotices" :key="n.id" class="notice-list-row" @click="openNotice(n); noticeListVisible = false">
          <el-tag :type="n.noticeType==='公告'?'danger':n.noticeType==='提醒'?'warning':''" size="small" effect="plain">
            {{ n.noticeType || '通知' }}
          </el-tag>
          <span class="row-title">{{ n.title }}</span>
          <span class="row-time">{{ formatDate(n.createTime) }}</span>
        </div>
        <EmptyState v-if="allNotices.length === 0" description="暂无公告" :size="80" />
        <div class="notice-list-pagination" v-if="noticeTotal > noticeQuery.size">
          <el-pagination
            v-model:current-page="noticeQuery.page"
            :page-size="noticeQuery.size"
            :total="noticeTotal"
            layout="prev, pager, next"
            @current-change="loadAllNotices"
            small
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Search, Clock, User, OfficeBuilding, Collection, ArrowRight,
  MapLocation, Money, House, School, Van, ShoppingCart, Lock, Edit,
  Phone, Document, View, Star
} from '@element-plus/icons-vue'
import { getServiceItemList, getMyWorkorders, getNoticeList, getCmsHomeArticles, getCmsHotArticles } from '@/api/index'
import { useUserStore } from '@/store/user'
import {
  SERVICE_PERSONAL, SERVICE_ENTERPRISE,
  ICON_POLICE, ICON_HEALTH, ICON_HOUSING, ICON_EDUCATION, ICON_TRANSPORT,
  ICON_MARKET, ICON_CITY, ICON_ENVIRONMENT
} from '@/assets/images'
import EmptyState from '@/components/EmptyState.vue'

const router = useRouter()
const userStore = useUserStore()

const hotWords = ['户口迁移', '社保卡办理', '身份证补办', '居住证办理', '食品经营许可证']

const searchKeyword = ref('')
const recentWorks = ref([])
const notices = ref([])
const cmsArticles = ref([])
const cmsCarousel = ref([])
const cmsHot = ref([])

// 公告相关
const noticeDetailVisible = ref(false)
const currentNotice = ref(null)
const noticeListVisible = ref(false)
const allNotices = ref([])
const noticeTotal = ref(0)
const noticeQuery = ref({ page: 1, size: 10 })

const openNotice = (n) => {
  currentNotice.value = n
  noticeDetailVisible.value = true
}

const loadAllNotices = async () => {
  try {
    const res = await getNoticeList({ page: noticeQuery.value.page, size: noticeQuery.value.size })
    allNotices.value = res.data?.records || res.data || []
    noticeTotal.value = res.data?.total || allNotices.value.length
  } catch (e) {
    console.error('加载公告列表失败:', e)
  }
}

const openNoticeList = async () => {
  noticeQuery.value.page = 1
  await loadAllNotices()
  noticeListVisible.value = true
}
const stats = ref([
  { label: '全部', value: 0, color: '#3b82f6' },
  { label: '处理中', value: 0, color: '#f97316' },
  { label: '已办结', value: 0, color: '#22c55e' },
  { label: '已驳回', value: 0, color: '#ef4444' }
])

// 按服务对象分类卡片
const serviceTypeCards = [
  { type: 'personal', title: '个人服务', desc: '户籍、社保、教育、住房等', image: SERVICE_PERSONAL },
  { type: 'enterprise', title: '企业服务', desc: '市场准入、税务、环保等', image: SERVICE_ENTERPRISE }
]

// 按部门分类卡片
const departmentCards = [
  { name: '公安分局', image: ICON_POLICE, count: 15 },
  { name: '人力资源和社会保障局', image: ICON_HEALTH, count: 8 },
  { name: '住房和城乡建设局', image: ICON_HOUSING, count: 5 },
  { name: '教育局', image: ICON_EDUCATION, count: 5 },
  { name: '交通运输局', image: ICON_TRANSPORT, count: 5 },
  { name: '医疗保障局', image: ICON_HEALTH, count: 3 },
  { name: '市场监督管理局', image: ICON_MARKET, count: 10 },
  { name: '城市管理和综合执法局', image: ICON_CITY, count: 25 }
]

// 按主题分类卡片
const themeCards = [
  { tag: '公安服务', title: '公安便民', desc: '户籍、出入境、身份证等公安服务', image: ICON_POLICE, items: ['户口登记', '身份证', '出入境'] },
  { tag: '教育服务', title: '教育服务', desc: '入学、转学、助学等教育服务', image: ICON_EDUCATION, items: ['入学报名', '转学', '学历证明'] },
  { tag: '社会保障', title: '社会保障', desc: '社保、医保、养老等社会保障服务', image: ICON_HEALTH, items: ['社保缴纳', '医保报销', '养老金'] },
  { tag: '住房服务', title: '住房服务', desc: '购房、物业、公积金等住房服务', image: ICON_HOUSING, items: ['购房', '物业投诉', '公积金'] },
  { tag: '交通出行', title: '交通出行', desc: '驾驶证、车辆年检等交通服务', image: ICON_TRANSPORT, items: ['驾驶证', '车辆年检', '违章查询'] },
  { tag: '环境卫生', title: '环境治理', desc: '垃圾清运、市容环境等环卫服务', image: ICON_ENVIRONMENT, items: ['垃圾清运', '公厕卫生', '道路保洁'] }
]

// 高频事项
const hotItems = ref([])

const doSearch = async () => {
  if (!searchKeyword.value.trim()) return
  router.push({
    path: '/service/items',
    query: { keyword: searchKeyword.value.trim() }
  })
}

const goToServiceSection = (dimension, value) => {
  router.push({
    path: '/service/section',
    query: { dimension, value }
  })
}

const goToDetail = (item) => {
  router.push(`/service/item/${item.id}`)
}

const goToApply = (item) => {
  router.push({
    path: '/workorder/create',
    query: {
      itemId: item.id,
      itemName: item.itemName,
      categoryId: item.categoryId,
      categoryName: item.categoryName
    }
  })
}

const goToCmsDetail = (id) => {
  router.push(`/cms/detail/${id}`)
}

const goToWorkorderDetail = (id) => {
  router.push(`/workorder/${id}/detail`)
}

const loadCmsArticles = async () => {
  try {
    const res = await getCmsHomeArticles(10)
    const list = res.data || []
    cmsCarousel.value = list.filter(a => a.isCarousel).slice(0, 5)
    cmsArticles.value = list.filter(a => !a.isCarousel).slice(0, 4)
    if (!cmsCarousel.value.length && list.length) {
      cmsCarousel.value = list.filter(a => a.isTop).slice(0, 5)
    }
    if (!cmsArticles.value.length) {
      cmsArticles.value = list.slice(0, 4)
    }
  } catch (e) {
    console.error('加载政务公开失败:', e)
  }
}

const loadCmsHot = async () => {
  try {
    const res = await getCmsHotArticles(8)
    cmsHot.value = (res.data || []).slice(0, 7)
  } catch (e) {
    console.error('加载热门文章失败:', e)
  }
}

const statusType = (s) => {
  const m = { '待受理': 'warning', '受理中': 'primary', '审批中': 'primary', '待办结': 'success', '已办结': 'info', '已驳回': 'danger' }
  return m[s] || 'info'
}

const formatDate = (d) => {
  if (!d) return ''
  return d.substring(0, 10)
}

const loadHotItems = async () => {
  try {
    const res = await getServiceItemList({ page: 1, pageSize: 6 })
    hotItems.value = res.data?.records || res.data || []
  } catch (e) {
    console.error('加载高频事项失败:', e)
  }
}

onMounted(async () => {
  loadHotItems()
  loadCmsArticles()
  loadCmsHot()

  // 公告（公开接口）
  try {
    const noticeRes = await getNoticeList({ page: 1, size: 5 })
    notices.value = (noticeRes.data?.records || noticeRes.data || []).slice(0, 5)
  } catch {}

  // 我的办件（需要登录）
  if (userStore.isLoggedIn) {
    try {
      const workRes = await getMyWorkorders({ page: 1, size: 5 })
      const records = workRes.data?.records || workRes.data || []
      recentWorks.value = records.slice(0, 5)
      stats.value[0].value = workRes.data?.total || records.length
      stats.value[1].value = records.filter(i => ['受理中', '审批中', '待办结'].includes(i.status)).length
      stats.value[2].value = records.filter(i => i.status === '已办结').length
      stats.value[3].value = records.filter(i => i.status === '已驳回').length
    } catch {}
  }
})
</script>

<style scoped>
.portal-home {
  min-height: 100vh;
  background: #f5f7fa;
}

/* 搜索横幅 */
.search-banner {
  background: url('/images/banner-bg.jpg') center center / cover no-repeat;
  background-color: #1a56db;
  padding: 50px 0 45px;
  position: relative;
  overflow: hidden;
}
.search-banner::before {
  content: '';
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.12);
  z-index: 0;
}
.banner-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  text-align: center;
  position: relative;
  z-index: 1;
}
.banner-inner h1 {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  margin: 0 auto 8px;
  letter-spacing: 0.02em;
  text-shadow: 0 2px 8px rgba(0,0,0,0.3);
  display: table;
  background: rgba(20, 60, 140, 0.75);
  backdrop-filter: blur(6px);
  padding: 6px 20px;
  border-radius: 8px;
  border: 1px solid rgba(255,255,255,0.15);
}
.banner-sub {
  font-size: 14px;
  color: rgba(255,255,255,0.95);
  margin: 0 auto 24px;
  text-shadow: 0 1px 4px rgba(0,0,0,0.2);
  display: table;
  background: rgba(20, 60, 140, 0.75);
  backdrop-filter: blur(6px);
  padding: 4px 16px;
  border-radius: 6px;
  border: 1px solid rgba(255,255,255,0.15);
}
.search-box {
  max-width: 640px;
  margin: 0 auto;
}
.search-box :deep(.el-input__wrapper) {
  border-radius: 8px 0 0 8px;
  box-shadow: none;
  background: #fff;
}
.search-box :deep(.el-input-group__append) {
  border-radius: 0 8px 8px 0;
  background: #1a56db;
  color: #fff;
  border: none;
  box-shadow: none;
}
.hot-words {
  margin-top: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  flex-wrap: wrap;
}
.hot-label {
  font-size: 13px;
  color: rgba(255,255,255,0.95);
  background: rgba(20, 60, 140, 0.75);
  backdrop-filter: blur(6px);
  padding: 2px 10px;
  border-radius: 6px;
  border: 1px solid rgba(255,255,255,0.15);
}
.hot-word {
  font-size: 13px;
  color: rgba(255,255,255,0.95);
  cursor: pointer;
  padding: 2px 10px;
  border-radius: 12px;
  background: rgba(20, 60, 140, 0.75);
  backdrop-filter: blur(6px);
  border: 1px solid rgba(255,255,255,0.15);
  transition: all 0.2s;
}
.hot-word:hover {
  background: rgba(20, 60, 140, 0.9);
  color: #fff;
}

/* 主体 */
.home-body {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  display: flex;
  gap: 24px;
}

.main-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.section-block {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.section-header {
  margin-bottom: 20px;
}
.section-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 6px;
}
.section-desc {
  font-size: 13px;
  color: #999;
  margin: 0;
}

/* 服务对象卡片 */
.service-type-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}
.service-type-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border-radius: 12px;
  border: 1px solid #e8ecf1;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafbff;
}
.service-type-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
  border-color: #1a56db;
}
.card-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}
.card-icon-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 12px;
}
.card-content {
  flex: 1;
  min-width: 0;
}
.card-content h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 4px;
}
.card-content p {
  font-size: 13px;
  color: #666;
  margin: 0;
}
.card-arrow {
  color: #999;
  flex-shrink: 0;
}

/* 部门分类卡片 */
.dept-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.dept-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 12px;
  border-radius: 12px;
  border: 1px solid #e8ecf1;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafbff;
}
.dept-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
  border-color: #1a56db;
}
.dept-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}
.dept-icon-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}
.dept-name {
  font-size: 14px;
  font-weight: 500;
  color: #1a1a1a;
  text-align: center;
}
.dept-count {
  font-size: 12px;
  color: #999;
}

/* 主题分类卡片 */
.theme-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}
.theme-card {
  display: flex;
  gap: 16px;
  padding: 20px;
  border-radius: 12px;
  border: 1px solid #e8ecf1;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafbff;
}
.theme-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
  border-color: #1a56db;
}
.theme-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}
.theme-icon-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 12px;
}
.theme-content {
  flex: 1;
  min-width: 0;
}
.theme-content h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 4px;
}
.theme-content p {
  font-size: 12px;
  color: #666;
  margin: 0 0 8px;
}
.theme-items {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}
.theme-item-tag {
  font-size: 11px;
  color: #666;
  padding: 2px 8px;
  background: #f0f0f0;
  border-radius: 10px;
}

/* 高频事项卡片 */
.hot-items-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}
.hot-item-card {
  padding: 16px;
  border-radius: 12px;
  border: 1px solid #e8ecf1;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafbff;
}
.hot-item-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
  border-color: #1a56db;
}
.hot-item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}
.hot-item-header h4 {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
  flex: 1;
}
.hot-item-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  margin: 0 0 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.hot-item-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}
.hot-item-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 政务公开全宽区块 */
.cms-banner-section {
  background: #f5f7fa;
  padding: 40px 0 36px;
}
.cms-banner-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}
.cms-banner-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 24px;
  padding-bottom: 14px;
  border-bottom: 2px solid #1a56db;
}
.cms-banner-title h2 {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 6px;
  letter-spacing: 0.02em;
}
.cms-banner-title p {
  font-size: 14px;
  color: #999;
  margin: 0;
}
.cms-more-link {
  font-size: 13px;
  color: #1a56db;
  text-decoration: none;
  font-weight: 500;
}
.cms-more-link:hover {
  text-decoration: underline;
}

/* 三栏网格：轮播 + 文章列表 + 热门榜 */
.cms-banner-grid {
  display: grid;
  grid-template-columns: 420px 1fr 280px;
  gap: 24px;
  align-items: stretch;
  height: 400px;
}

/* 左：轮播 */
.cms-banner-carousel {
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  height: 400px;
}
.cms-carousel-item {
  position: relative;
  width: 100%;
  height: 400px;
  cursor: pointer;
  overflow: hidden;
}
.cms-carousel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.4s;
}
.cms-carousel-item:hover .cms-carousel-img {
  transform: scale(1.05);
}
.cms-carousel-mask {
  position: absolute;
  left: 0; right: 0; bottom: 0;
  padding: 20px 24px 18px;
  background: linear-gradient(to top, rgba(0,0,0,0.9) 0%, rgba(0,0,0,0.5) 70%, transparent 100%);
  color: #fff;
}
.cms-carousel-mask h3 {
  font-size: 18px;
  font-weight: 600;
  margin: 8px 0 8px;
  color: #fff;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}
.cms-carousel-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: rgba(255,255,255,0.85);
}
.cms-carousel-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 中：文章列表 */
.cms-banner-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-width: 0;
  overflow: hidden;
}
.cms-banner-item {
  display: flex;
  gap: 14px;
  padding: 12px 14px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
  flex: 1;
  min-height: 0;
  background: #fff;
}
.cms-banner-item:hover {
  background: #f0f5ff;
  border-color: #c7d8f0;
  box-shadow: 0 2px 8px rgba(26,86,219,0.08);
}
.cms-banner-cover {
  width: 120px;
  height: 80px;
  object-fit: cover;
  border-radius: 6px;
  flex-shrink: 0;
}
.cms-banner-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 6px;
  padding: 2px 0;
}
.cms-banner-item-title {
  display: flex;
  align-items: center;
  gap: 5px;
}
.cms-banner-item-title h4 {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}
.cms-banner-item:hover .cms-banner-item-title h4 {
  color: #1a56db;
}
.cms-banner-summary {
  font-size: 13px;
  color: #666;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}
.cms-banner-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #999;
}
.cms-banner-meta span {
  display: flex;
  align-items: center;
  gap: 3px;
}

/* 右：热门阅读榜 */
.cms-banner-hot {
  background: linear-gradient(180deg, #fff5f5 0%, #fff 100%);
  border-radius: 10px;
  padding: 14px 12px;
  border: 1px solid #fee2e2;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.cms-hot-header {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 700;
  color: #dc2626;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid #fecaca;
  flex-shrink: 0;
}
.cms-hot-items {
  display: flex;
  flex-direction: column;
  gap: 0;
  flex: 1;
  justify-content: space-between;
}
.cms-hot-row {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 4px 2px;
  cursor: pointer;
  font-size: 12px;
  border-radius: 4px;
  transition: background 0.2s;
}
.cms-hot-row:hover {
  background: rgba(220,38,38,0.06);
}
.cms-hot-rank {
  width: 18px;
  height: 18px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 700;
  color: #999;
  background: #f0f0f0;
  flex-shrink: 0;
}
.cms-hot-rank.rank-1 { background: #dc2626; color: #fff; }
.cms-hot-rank.rank-2 { background: #f97316; color: #fff; }
.cms-hot-rank.rank-3 { background: #f59e0b; color: #fff; }
.cms-hot-name {
  flex: 1;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}
.cms-hot-row:hover .cms-hot-name { color: #dc2626; }
.cms-hot-views {
  font-size: 10px;
  color: #bbb;
  flex-shrink: 0;
}

/* 右侧栏 */
.side-block {
  width: 320px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.side-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.side-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.side-card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
}
.more-link {
  font-size: 13px;
  color: #1a56db;
  text-decoration: none;
}
.more-link:hover {
  text-decoration: underline;
}

.my-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  margin-bottom: 16px;
}
.stat-item {
  text-align: center;
}
.stat-num {
  font-size: 22px;
  font-weight: 700;
}
.stat-label {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.recent-list {
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;
}
.recent-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 0;
  cursor: pointer;
  gap: 8px;
}
.recent-item:hover .recent-title {
  color: #1a56db;
}
.recent-title {
  font-size: 13px;
  color: #333;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.15s;
}

.empty-tip {
  text-align: center;
  padding: 20px 0;
  font-size: 13px;
  color: #bbb;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.notice-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 6px;
  font-size: 13px;
  cursor: pointer;
  border-radius: 6px;
  transition: all 0.15s;
}
.notice-item:hover {
  background: #f0f5ff;
}
.notice-item:hover .notice-title {
  color: #1a56db;
}
.notice-title {
  flex: 1;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.15s;
}
.notice-time {
  font-size: 12px;
  color: #bbb;
  white-space: nowrap;
}

/* 公告详情弹窗 */
.notice-detail-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 16px;
  margin-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
  flex-wrap: wrap;
}
.notice-detail-meta .meta-text {
  font-size: 13px;
  color: #666;
}
.notice-detail-content {
  font-size: 14px;
  color: #333;
  line-height: 1.8;
  white-space: pre-wrap;
  padding: 8px 0;
}

/* 公告列表弹窗 */
.notice-list-dialog {
  max-height: 500px;
  overflow-y: auto;
}
.notice-list-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 8px;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
  transition: background 0.15s;
  border-radius: 6px;
}
.notice-list-row:hover {
  background: #f0f5ff;
}
.notice-list-row .row-title {
  flex: 1;
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.notice-list-row:hover .row-title {
  color: #1a56db;
}
.notice-list-row .row-time {
  font-size: 12px;
  color: #bbb;
  white-space: nowrap;
}
.notice-list-pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

@media (max-width: 1200px) {
  .home-body {
    flex-direction: column;
  }
  .side-block {
    width: 100%;
  }
  .dept-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  .theme-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .cms-banner-grid {
    grid-template-columns: 1fr 1fr;
    height: auto;
  }
  .cms-banner-carousel,
  .cms-carousel-item {
    height: 320px;
  }
  .cms-banner-hot {
    grid-column: 1 / -1;
  }
}

@media (max-width: 768px) {
  .service-type-grid {
    grid-template-columns: 1fr;
  }
  .dept-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .theme-grid {
    grid-template-columns: 1fr;
  }
  .hot-items-grid {
    grid-template-columns: 1fr;
  }
  .cms-banner-grid {
    grid-template-columns: 1fr;
    height: auto;
  }
  .cms-banner-cover {
    width: 80px;
    height: 54px;
  }
}
</style>
