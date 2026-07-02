<template>
  <div class="convenience-page">
    <!-- 顶部横幅 -->
    <div class="banner">
      <div class="banner-inner">
        <div class="banner-left">
          <h1>便民服务</h1>
          <p class="banner-sub">一站式政务服务平台 · 让数据多跑路，让群众少跑腿</p>
        </div>
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索事项名称、关键词..."
            size="default"
            clearable
            @keyup.enter="onSearch"
            @clear="onSearchClear"
          >
            <template #append>
              <el-button :icon="Search" @click="onSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </div>

    <!-- 常用服务快捷入口 -->
    <div class="hot-services" v-if="!searchKeyword && selectedCategory === ''">
      <div class="hot-inner">
        <div class="hot-title">
          <span class="title-bar"></span>
          <el-icon color="#ef4444"><Star /></el-icon>
          常用服务
        </div>
        <div class="hot-grid">
          <div
            v-for="hot in hotServices"
            :key="hot.id"
            class="hot-item"
            @click="viewDetail(hot)"
          >
            <div class="hot-icon">
              <img :src="getCategoryImage(hot.categoryCode)" :alt="hot.itemName" class="hot-icon-img" />
            </div>
            <span class="hot-name" :title="hot.itemName">{{ hot.itemName }}</span>
          </div>
          <div v-if="hotServices.length === 0" class="hot-empty">
            <el-icon v-if="loading"><Loading /></el-icon>
            <span v-else>暂无常用服务</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 主体内容 -->
    <div class="page-body">
      <div class="main-wrap">
        <!-- 左侧分类树 -->
        <aside class="category-sidebar">
          <div class="sidebar-card">
            <div class="sidebar-title">
              <span class="title-bar"></span>
              <el-icon><Grid /></el-icon>
              事项分类
            </div>
            <ul class="category-tree">
              <li
                :class="['tree-item', 'tree-main', { active: selectedCategory === '' && !searchKeyword }]"
                @click="selectAll"
              >
                <span class="tree-icon icon-all"><el-icon><Document /></el-icon></span>
                <span class="tree-name">全部事项</span>
                <em class="count">{{ serviceItems.length }}</em>
              </li>

              <li v-for="mainCat in mainCategoriesWithCount" :key="mainCat.id" class="tree-group">
                <div
                  :class="['tree-item', 'tree-main', { active: selectedCategory === mainCat.id && selectedSubCategory === '' && !searchKeyword }]"
                  @click="onMainCategoryChange(mainCat.id)"
                >
                  <span class="tree-icon" :style="{ background: mainCat.color }">
                    <el-icon><component :is="mainCat.icon" /></el-icon>
                  </span>
                  <span class="tree-name">{{ mainCat.name }}</span>
                  <em class="count">{{ mainCat.count }}</em>
                  <el-icon
                    v-if="mainCat.subCategoriesWithCount.length > 0"
                    class="tree-arrow"
                    @click.stop="toggleExpand(mainCat.id)"
                  >
                    <ArrowDown v-if="expandedGroups.includes(mainCat.id)" />
                    <ArrowRight v-else />
                  </el-icon>
                </div>
                <ul v-if="expandedGroups.includes(mainCat.id)" class="tree-sub">
                  <li
                    v-for="sub in mainCat.subCategoriesWithCount"
                    :key="sub.id"
                    :class="['tree-item', 'tree-sub-item', { active: selectedSubCategory === sub.id && !searchKeyword }]"
                    @click="selectSubCategory(sub.id)"
                  >
                    <span class="tree-dot" :style="{ background: getCategoryColor(sub.categoryCode) }"></span>
                    <span class="tree-name">{{ sub.categoryName }}</span>
                    <em class="count">{{ sub.count }}</em>
                  </li>
                </ul>
              </li>
            </ul>
          </div>

          <!-- 办事指南小卡片 -->
          <div class="sidebar-card guide-card">
            <div class="sidebar-title">
              <span class="title-bar"></span>
              <el-icon color="#1a56db"><Bell /></el-icon>
              办事指南
            </div>
            <ul class="guide-list">
              <li class="guide-item">
                <el-icon color="#1a56db"><CircleCheck /></el-icon>
                <span>在线提交申请，全程网办</span>
              </li>
              <li class="guide-item">
                <el-icon color="#059669"><CircleCheck /></el-icon>
                <span>窗口受理后部门流转审批</span>
              </li>
              <li class="guide-item">
                <el-icon color="#d97706"><CircleCheck /></el-icon>
                <span>办结发证，可在线查验</span>
              </li>
            </ul>
          </div>
        </aside>

        <!-- 中间内容区 -->
        <div class="main-content">
          <!-- 排序条 -->
          <div class="sort-bar">
            <div class="current-cat">
              <span class="title-bar"></span>
              <el-icon color="#1a56db"><Folder /></el-icon>
              <span class="cat-name">{{ currentCategoryName }}</span>
              <em class="cat-count" v-if="searchKeyword">找到 {{ filteredItems.length }} 项</em>
              <em class="cat-count" v-else-if="selectedCategory === ''">共 {{ serviceItems.length }} 项</em>
              <em class="cat-count" v-else>共 {{ currentDisplayItems.length }} 项</em>
            </div>
            <div class="view-tabs" v-if="!searchKeyword || filteredItems.length > 0">
              <span :class="['tab', { active: viewMode === 'list' }]" @click="viewMode = 'list'">
                <el-icon><List /></el-icon> 列表
              </span>
              <span :class="['tab', { active: viewMode === 'grid' }]" @click="viewMode = 'grid'">
                <el-icon><Grid /></el-icon> 卡片
              </span>
            </div>
          </div>

          <!-- 内容区域 -->
          <div class="items-container" v-loading="loading">
            <!-- 搜索结果：平铺展示 -->
            <template v-if="searchKeyword">
              <EmptyState v-if="!loading && filteredItems.length === 0" description="未找到相关事项" />
              <template v-else>
                <div :class="viewMode === 'grid' ? 'service-grid' : 'service-list'">
                  <component
                    :is="viewMode === 'grid' ? 'div' : 'div'"
                    v-for="item in pagedItems"
                    :key="item.id"
                    :class="viewMode === 'grid' ? 'service-card' : 'service-row'"
                    @click="viewDetail(item)"
                  >
                    <!-- 列表样式 -->
                    <template v-if="viewMode === 'list'">
                      <div class="row-main">
                        <div class="row-header">
                          <h3 class="row-title">{{ item.itemName }}</h3>
                          <span class="row-code" v-if="item.itemCode">{{ item.itemCode }}</span>
                          <span class="row-tag" :style="{ background: getCategoryColor(item.categoryCode) + '1a', color: getCategoryColor(item.categoryCode) }">
                            {{ item.categoryName }}
                          </span>
                        </div>
                        <p class="row-desc">{{ item.description || '暂无描述' }}</p>
                        <div class="row-meta">
                          <span class="meta-item">
                            <el-icon><OfficeBuilding /></el-icon>
                            {{ item.targetDept || '相关部门' }}
                          </span>
                          <span class="meta-item">
                            <el-icon><Clock /></el-icon>
                            {{ item.processingTime || '5个工作日' }}
                          </span>
                          <span class="meta-item">
                            <el-icon><Document /></el-icon>
                            {{ getMaterialsCount(item.requiredMaterials) }}项材料
                          </span>
                        </div>
                      </div>
                      <div class="row-actions">
                        <el-button text type="primary" @click.stop="viewDetail(item)">查看详情</el-button>
                        <el-button type="primary" size="small" @click.stop="handleApply(item)">一键办理</el-button>
                      </div>
                    </template>

                    <!-- 卡片样式 -->
                    <template v-else>
                      <div class="card-header">
                        <div class="category-tag" :style="{ background: getCategoryColor(item.categoryCode) + '1a', color: getCategoryColor(item.categoryCode) }">
                          {{ item.categoryName }}
                        </div>
                        <div class="processing-time">
                          <el-icon><Clock /></el-icon>
                          {{ item.processingTime || '5个工作日' }}
                        </div>
                      </div>
                      <h3 class="service-title">{{ item.itemName }}</h3>
                      <p class="service-desc">{{ item.description }}</p>
                      <div class="card-footer">
                        <div class="materials-count">
                          <el-icon><Document /></el-icon>
                          <span>{{ getMaterialsCount(item.requiredMaterials) }}项材料</span>
                        </div>
                        <el-button type="primary" size="small" @click.stop="handleApply(item)">一键办理</el-button>
                      </div>
                    </template>
                  </component>
                </div>
                <div class="pagination-bar" v-if="filteredItems.length > pageSize">
                  <el-pagination
                    v-model:current-page="currentPage"
                    :page-size="pageSize"
                    :total="filteredItems.length"
                    layout="total, prev, pager, next"
                    background
                  />
                </div>
              </template>
            </template>

            <!-- 按分类分组展示（全部事项） -->
            <template v-else-if="selectedCategory === ''">
              <div v-for="mainCat in mainCategoriesWithCount" :key="mainCat.id" class="category-section">
                <div class="section-header">
                  <div class="section-title-group">
                    <span class="section-dot" :style="{ background: mainCat.color }"></span>
                    <h2>{{ mainCat.name }}</h2>
                    <span class="section-count">共{{ mainCat.count }}项</span>
                  </div>
                  <el-button text type="primary" @click="onMainCategoryChange(mainCat.id)">
                    查看全部
                    <el-icon><ArrowRight /></el-icon>
                  </el-button>
                </div>
                <div :class="viewMode === 'grid' ? 'service-grid' : 'service-list'">
                  <component
                    :is="'div'"
                    v-for="item in getMainCategoryItems(mainCat.id).slice(0, 6)"
                    :key="item.id"
                    :class="viewMode === 'grid' ? 'service-card' : 'service-row'"
                    @click="viewDetail(item)"
                  >
                    <template v-if="viewMode === 'list'">
                      <div class="row-main">
                        <div class="row-header">
                          <h3 class="row-title">{{ item.itemName }}</h3>
                          <span class="row-tag" :style="{ background: getCategoryColor(item.categoryCode) + '1a', color: getCategoryColor(item.categoryCode) }">
                            {{ item.categoryName }}
                          </span>
                        </div>
                        <p class="row-desc">{{ item.description || '暂无描述' }}</p>
                        <div class="row-meta">
                          <span class="meta-item">
                            <el-icon><OfficeBuilding /></el-icon>
                            {{ item.targetDept || '相关部门' }}
                          </span>
                          <span class="meta-item">
                            <el-icon><Clock /></el-icon>
                            {{ item.processingTime || '5个工作日' }}
                          </span>
                          <span class="meta-item">
                            <el-icon><Document /></el-icon>
                            {{ getMaterialsCount(item.requiredMaterials) }}项材料
                          </span>
                        </div>
                      </div>
                      <div class="row-actions">
                        <el-button text type="primary" @click.stop="viewDetail(item)">查看详情</el-button>
                        <el-button type="primary" size="small" @click.stop="handleApply(item)">一键办理</el-button>
                      </div>
                    </template>
                    <template v-else>
                      <div class="card-header">
                        <div class="category-tag" :style="{ background: getCategoryColor(item.categoryCode) + '1a', color: getCategoryColor(item.categoryCode) }">
                          {{ item.categoryName }}
                        </div>
                        <div class="processing-time">
                          <el-icon><Clock /></el-icon>
                          {{ item.processingTime || '5个工作日' }}
                        </div>
                      </div>
                      <h3 class="service-title">{{ item.itemName }}</h3>
                      <p class="service-desc">{{ item.description }}</p>
                      <div class="card-footer">
                        <div class="materials-count">
                          <el-icon><Document /></el-icon>
                          <span>{{ getMaterialsCount(item.requiredMaterials) }}项材料</span>
                        </div>
                        <el-button type="primary" size="small" @click.stop="handleApply(item)">一键办理</el-button>
                      </div>
                    </template>
                  </component>
                </div>
                <EmptyState v-if="!loading && getMainCategoryItems(mainCat.id).length === 0" description="暂无事项" :size="80" />
              </div>
            </template>

            <!-- 选中一级分类（无二级）：展示该分类全部事项 -->
            <template v-else-if="selectedMainCategory && selectedSubCategory === ''">
              <EmptyState v-if="!loading && getMainCategoryItems(selectedCategory).length === 0" description="该分类暂无事项" />
              <template v-else>
                <div :class="viewMode === 'grid' ? 'service-grid' : 'service-list'">
                  <component
                    :is="'div'"
                    v-for="item in pagedItems"
                    :key="item.id"
                    :class="viewMode === 'grid' ? 'service-card' : 'service-row'"
                    @click="viewDetail(item)"
                  >
                    <template v-if="viewMode === 'list'">
                      <div class="row-main">
                        <div class="row-header">
                          <h3 class="row-title">{{ item.itemName }}</h3>
                          <span class="row-tag" :style="{ background: getCategoryColor(item.categoryCode) + '1a', color: getCategoryColor(item.categoryCode) }">
                            {{ item.categoryName }}
                          </span>
                        </div>
                        <p class="row-desc">{{ item.description || '暂无描述' }}</p>
                        <div class="row-meta">
                          <span class="meta-item">
                            <el-icon><OfficeBuilding /></el-icon>
                            {{ item.targetDept || '相关部门' }}
                          </span>
                          <span class="meta-item">
                            <el-icon><Clock /></el-icon>
                            {{ item.processingTime || '5个工作日' }}
                          </span>
                          <span class="meta-item">
                            <el-icon><Document /></el-icon>
                            {{ getMaterialsCount(item.requiredMaterials) }}项材料
                          </span>
                        </div>
                      </div>
                      <div class="row-actions">
                        <el-button text type="primary" @click.stop="viewDetail(item)">查看详情</el-button>
                        <el-button type="primary" size="small" @click.stop="handleApply(item)">一键办理</el-button>
                      </div>
                    </template>
                    <template v-else>
                      <div class="card-header">
                        <div class="category-tag" :style="{ background: getCategoryColor(item.categoryCode) + '1a', color: getCategoryColor(item.categoryCode) }">
                          {{ item.categoryName }}
                        </div>
                        <div class="processing-time">
                          <el-icon><Clock /></el-icon>
                          {{ item.processingTime || '5个工作日' }}
                        </div>
                      </div>
                      <h3 class="service-title">{{ item.itemName }}</h3>
                      <p class="service-desc">{{ item.description }}</p>
                      <div class="card-footer">
                        <div class="materials-count">
                          <el-icon><Document /></el-icon>
                          <span>{{ getMaterialsCount(item.requiredMaterials) }}项材料</span>
                        </div>
                        <el-button type="primary" size="small" @click.stop="handleApply(item)">一键办理</el-button>
                      </div>
                    </template>
                  </component>
                </div>
                <div class="pagination-bar" v-if="currentDisplayItems.length > pageSize">
                  <el-pagination
                    v-model:current-page="currentPage"
                    :page-size="pageSize"
                    :total="currentDisplayItems.length"
                    layout="total, prev, pager, next"
                    background
                  />
                </div>
              </template>
            </template>

            <!-- 选中二级分类 -->
            <template v-else-if="selectedSubCategoryObj">
              <EmptyState v-if="!loading && getSubCategoryItems(selectedSubCategory).length === 0" description="该分类暂无事项" />
              <template v-else>
                <div :class="viewMode === 'grid' ? 'service-grid' : 'service-list'">
                  <component
                    :is="'div'"
                    v-for="item in pagedItems"
                    :key="item.id"
                    :class="viewMode === 'grid' ? 'service-card' : 'service-row'"
                    @click="viewDetail(item)"
                  >
                    <template v-if="viewMode === 'list'">
                      <div class="row-main">
                        <div class="row-header">
                          <h3 class="row-title">{{ item.itemName }}</h3>
                          <span class="row-tag" :style="{ background: getCategoryColor(item.categoryCode) + '1a', color: getCategoryColor(item.categoryCode) }">
                            {{ item.categoryName }}
                          </span>
                        </div>
                        <p class="row-desc">{{ item.description || '暂无描述' }}</p>
                        <div class="row-meta">
                          <span class="meta-item">
                            <el-icon><OfficeBuilding /></el-icon>
                            {{ item.targetDept || '相关部门' }}
                          </span>
                          <span class="meta-item">
                            <el-icon><Clock /></el-icon>
                            {{ item.processingTime || '5个工作日' }}
                          </span>
                          <span class="meta-item">
                            <el-icon><Document /></el-icon>
                            {{ getMaterialsCount(item.requiredMaterials) }}项材料
                          </span>
                        </div>
                      </div>
                      <div class="row-actions">
                        <el-button text type="primary" @click.stop="viewDetail(item)">查看详情</el-button>
                        <el-button type="primary" size="small" @click.stop="handleApply(item)">一键办理</el-button>
                      </div>
                    </template>
                    <template v-else>
                      <div class="card-header">
                        <div class="category-tag" :style="{ background: getCategoryColor(item.categoryCode) + '1a', color: getCategoryColor(item.categoryCode) }">
                          {{ item.categoryName }}
                        </div>
                        <div class="processing-time">
                          <el-icon><Clock /></el-icon>
                          {{ item.processingTime || '5个工作日' }}
                        </div>
                      </div>
                      <h3 class="service-title">{{ item.itemName }}</h3>
                      <p class="service-desc">{{ item.description }}</p>
                      <div class="card-footer">
                        <div class="materials-count">
                          <el-icon><Document /></el-icon>
                          <span>{{ getMaterialsCount(item.requiredMaterials) }}项材料</span>
                        </div>
                        <el-button type="primary" size="small" @click.stop="handleApply(item)">一键办理</el-button>
                      </div>
                    </template>
                  </component>
                </div>
                <div class="pagination-bar" v-if="currentDisplayItems.length > pageSize">
                  <el-pagination
                    v-model:current-page="currentPage"
                    :page-size="pageSize"
                    :total="currentDisplayItems.length"
                    layout="total, prev, pager, next"
                    background
                  />
                </div>
              </template>
            </template>

            <EmptyState v-else description="暂无事项" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Search, Clock, Document, Grid, ArrowRight, ArrowDown, House, Bowl, Tools, Bell,
  Shop, Lock, CreditCard, Reading, OfficeBuilding, Van, Promotion, Star, List,
  Folder, CircleCheck, Loading
} from '@element-plus/icons-vue'
import { getServiceItems, getCategories } from '@/api'
import { CATEGORY_ICONS, ICON_CITY } from '@/assets/images'
import EmptyState from '@/components/EmptyState.vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const searchKeyword = ref('')
const selectedCategory = ref('') // 一级分类ID
const selectedSubCategory = ref('') // 二级分类ID
const categories = ref([])
const serviceItems = ref([])
const loading = ref(false)
const expandedGroups = ref([]) // 展开的一级分类
const viewMode = ref('list') // list | grid
const currentPage = ref(1)
const pageSize = ref(10)

// 一级分类定义（大类）
const mainCategories = [
  {
    id: 'personal',
    name: '个人办事',
    icon: House,
    color: '#1a56db',
    description: '社保、教育、住房、交通、公安等个人服务',
    subCategories: ['social_security', 'education', 'housing', 'transport', 'public_security']
  },
  {
    id: 'enterprise',
    name: '企业办事',
    icon: OfficeBuilding,
    color: '#059669',
    description: '食品经营、消费维权、市场监管等企业服务',
    subCategories: ['food_safety', 'consumer']
  },
  {
    id: 'city',
    name: '城市管理',
    icon: Tools,
    color: '#d97706',
    description: '市容环境、道路维修、噪音治理等城管服务',
    subCategories: ['city_management', 'environment', 'road_repair', 'noise', 'street_vendor']
  }
]

// 分类图标映射
const categoryIconMap = {
  'city_management': House,
  'environment': Bowl,
  'road_repair': Tools,
  'noise': Bell,
  'street_vendor': Shop,
  'food_safety': Lock,
  'consumer': CreditCard,
  'social_security': Reading,
  'education': Reading,
  'housing': OfficeBuilding,
  'transport': Van,
  'public_security': Promotion
}

// 分类颜色映射
const categoryColorMap = {
  'city_management': '#1a56db',
  'environment': '#059669',
  'road_repair': '#d97706',
  'noise': '#7c3aed',
  'street_vendor': '#dc2626',
  'food_safety': '#e11d48',
  'consumer': '#0891b2',
  'social_security': '#4f46e5',
  'education': '#2563eb',
  'housing': '#0d9488',
  'transport': '#6366f1',
  'public_security': '#334155'
}

const getCategoryIcon = (code) => categoryIconMap[code] || Grid
const getCategoryColor = (code) => categoryColorMap[code] || '#6b7280'
const getCategoryImage = (code) => CATEGORY_ICONS[code] || ICON_CITY

// 获取分类列表
const loadCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

// 获取事项列表
const loadServiceItems = async () => {
  loading.value = true
  try {
    const res = await getServiceItems({ pageSize: 200 })
    serviceItems.value = res.data?.records || res.data || []
    console.log('[便民服务] 加载事项数据:', {
      total: serviceItems.value.length,
      firstItem: serviceItems.value[0],
      categoryCodes: [...new Set(serviceItems.value.map(item => item.categoryCode))]
    })
  } catch (error) {
    console.error('加载事项失败:', error)
  } finally {
    loading.value = false
  }
}

// 带计数的一级分类列表
const mainCategoriesWithCount = computed(() => {
  return mainCategories.map(mainCat => {
    const subCatCodes = mainCat.subCategories
    const count = serviceItems.value.filter(item =>
      subCatCodes.includes(item.categoryCode)
    ).length

    // 计算二级分类计数
    const subCategoriesWithCount = categories.value
      .filter(cat => subCatCodes.includes(cat.categoryCode))
      .map(cat => ({
        ...cat,
        count: serviceItems.value.filter(item => item.categoryId === cat.id).length
      }))

    return {
      ...mainCat,
      count,
      subCategoriesWithCount
    }
  })
})

// 选中的一级分类
const selectedMainCategory = computed(() => {
  if (!selectedCategory.value) return null
  return mainCategoriesWithCount.value.find(cat => cat.id === selectedCategory.value)
})

// 选中的二级分类对象
const selectedSubCategoryObj = computed(() => {
  if (!selectedSubCategory.value || !selectedMainCategory.value) return null
  return selectedMainCategory.value.subCategoriesWithCount.find(c => c.id === selectedSubCategory.value)
})

// 当前分类名称
const currentCategoryName = computed(() => {
  if (searchKeyword.value) return `搜索："${searchKeyword.value}"`
  if (selectedSubCategoryObj.value) return selectedSubCategoryObj.value.categoryName
  if (selectedMainCategory.value) return selectedMainCategory.value.name
  return '全部事项'
})

// 常用服务（每个二级分类取1-2个，最多10个）
const hotServices = computed(() => {
  if (serviceItems.value.length === 0) return []
  const result = []
  const seenCategories = new Set()
  // 优先取有 description 的事项
  const sorted = [...serviceItems.value].sort((a, b) => {
    if (!!a.description && !b.description) return -1
    if (!a.description && !!b.description) return 1
    return 0
  })
  for (const item of sorted) {
    if (result.length >= 10) break
    // 同一 categoryCode 最多取 2 个
    const cnt = [...seenCategories].filter(c => c === item.categoryCode).length
    if (cnt < 2) {
      result.push(item)
      seenCategories.add(item.categoryCode)
    }
  }
  return result
})

// 监听一级分类变化时重置二级分类
const onMainCategoryChange = (catId) => {
  selectedCategory.value = catId
  selectedSubCategory.value = ''
  searchKeyword.value = ''
  currentPage.value = 1
  // 自动展开该分组
  if (!expandedGroups.value.includes(catId)) {
    expandedGroups.value = [...expandedGroups.value, catId]
  }
}

const selectAll = () => {
  selectedCategory.value = ''
  selectedSubCategory.value = ''
  searchKeyword.value = ''
  currentPage.value = 1
}

const selectSubCategory = (subId) => {
  selectedSubCategory.value = subId
  searchKeyword.value = ''
  currentPage.value = 1
}

const toggleExpand = (catId) => {
  if (expandedGroups.value.includes(catId)) {
    expandedGroups.value = expandedGroups.value.filter(id => id !== catId)
  } else {
    expandedGroups.value = [...expandedGroups.value, catId]
  }
}

const onSearch = () => {
  currentPage.value = 1
}

const onSearchClear = () => {
  searchKeyword.value = ''
  currentPage.value = 1
}

// 搜索过滤
const filteredItems = computed(() => {
  if (!searchKeyword.value) return []
  const kw = searchKeyword.value.toLowerCase()
  return serviceItems.value.filter(item =>
    item.itemName?.toLowerCase().includes(kw) ||
    item.description?.toLowerCase().includes(kw) ||
    item.categoryName?.toLowerCase().includes(kw)
  )
})

// 获取一级分类下的事项
const getMainCategoryItems = (mainCatId) => {
  const mainCat = mainCategories.find(c => c.id === mainCatId)
  if (!mainCat) {
    console.warn('[getMainCategoryItems] 未找到一级分类:', mainCatId)
    return []
  }
  const subCatCodes = mainCat.subCategories
  const filtered = serviceItems.value.filter(item => subCatCodes.includes(item.categoryCode))
  console.log('[getMainCategoryItems]', {
    mainCatId,
    subCatCodes,
    totalItems: serviceItems.value.length,
    filteredCount: filtered.length,
    sampleItemCodes: serviceItems.value.slice(0, 3).map(i => i.categoryCode)
  })
  return filtered
}

// 获取二级分类下的事项
const getSubCategoryItems = (subCatId) => {
  return serviceItems.value.filter(item => item.categoryId === subCatId)
}

// 当前展示的事项列表（用于分页）
const currentDisplayItems = computed(() => {
  if (searchKeyword.value) return filteredItems.value
  if (selectedSubCategory.value) return getSubCategoryItems(selectedSubCategory.value)
  if (selectedCategory.value) return getMainCategoryItems(selectedCategory.value)
  return [] // 全部事项使用分组展示，不参与分页
})

// 分页后的事项
const pagedItems = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return currentDisplayItems.value.slice(start, start + pageSize.value)
})

// 获取材料数量
const getMaterialsCount = (materials) => {
  if (!materials) return 0
  try {
    const parsed = typeof materials === 'string' ? JSON.parse(materials) : materials
    return Array.isArray(parsed) ? parsed.length : 0
  } catch {
    return 0
  }
}

// 查看详情
const viewDetail = (item) => {
  router.push(`/service/item/${item.id}`)
}

// 一键办理
const handleApply = (item) => {
  if (!userStore.token) {
    ElMessage.warning('请先登录后再办理')
    router.push('/login')
    return
  }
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

// 重置页码当筛选条件变化
watch([selectedCategory, selectedSubCategory, searchKeyword], () => {
  currentPage.value = 1
})

onMounted(async () => {
  await Promise.all([loadCategories(), loadServiceItems()])
  console.log('[便民服务] 数据加载完成:', {
    categoriesCount: categories.value.length,
    itemsCount: serviceItems.value.length,
    mainCategories: mainCategories.map(c => ({
      id: c.id,
      subCategories: c.subCategories,
      itemCount: getMainCategoryItems(c.id).length
    }))
  })
})
</script>

<style scoped>
.convenience-page {
  background: #f5f7fa;
  min-height: 100%;
}

/* 顶部横幅 */
.banner {
  background: linear-gradient(135deg, #1a56db 0%, #2563eb 50%, #1e40af 100%);
  padding: 32px 0;
  position: relative;
  overflow: hidden;
}
.banner::before {
  content: '';
  position: absolute;
  top: -40px; right: -40px;
  width: 220px; height: 220px;
  background: rgba(255,255,255,0.06);
  border-radius: 50%;
}
.banner::after {
  content: '';
  position: absolute;
  bottom: -80px; left: 10%;
  width: 320px; height: 320px;
  background: rgba(255,255,255,0.04);
  border-radius: 50%;
}
.banner-inner {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  position: relative;
  z-index: 1;
}
.banner-left h1 {
  font-size: 26px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 6px;
  letter-spacing: 0.03em;
}
.banner-sub {
  font-size: 13px;
  color: rgba(255,255,255,0.82);
  margin: 0;
  white-space: nowrap;
}
.search-box {
  width: 460px;
  flex-shrink: 0;
}
.search-box :deep(.el-input__wrapper) {
  border-radius: 6px 0 0 6px;
  box-shadow: none;
  background: rgba(255,255,255,0.96);
}
.search-box :deep(.el-input-group__append) {
  border-radius: 0 6px 6px 0;
  background: rgba(0,0,0,0.18);
  color: #fff;
  border: none;
  box-shadow: none;
  padding: 0 18px;
}
.search-box :deep(.el-input-group__append:hover) {
  background: rgba(0,0,0,0.28);
}

/* 常用服务 */
.hot-services {
  background: #fff;
  border-bottom: 1px solid #eef2f7;
}
.hot-inner {
  max-width: 1280px;
  margin: 0 auto;
  padding: 18px 24px;
}
.hot-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 14px;
}
.hot-grid {
  display: grid;
  grid-template-columns: repeat(10, 1fr);
  gap: 12px;
}
.hot-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 10px 6px;
  border-radius: 8px;
  transition: all 0.2s;
}
.hot-item:hover {
  background: #f0f5ff;
  transform: translateY(-2px);
}
.hot-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}
.hot-icon-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}
.hot-name {
  font-size: 12px;
  color: #333;
  text-align: center;
  width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.hot-empty {
  grid-column: 1 / -1;
  text-align: center;
  color: #999;
  font-size: 13px;
  padding: 20px;
}

/* 主体 */
.page-body {
  padding: 20px 0 40px;
  background: linear-gradient(180deg, #f5f8ff 0%, #eef2f7 100%);
  min-height: 400px;
}
.main-wrap {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  gap: 20px;
}

/* 通用标题栏（蓝色竖条装饰） */
.title-bar {
  display: inline-block;
  width: 4px;
  height: 16px;
  background: linear-gradient(180deg, #1a56db, #2563eb);
  border-radius: 2px;
  margin-right: 8px;
  flex-shrink: 0;
}

/* 卡片通用 */
.sidebar-card {
  background: #fff;
  border-radius: 8px;
  padding: 14px 16px;
  box-shadow: 0 2px 8px rgba(26,86,219,0.06);
  margin-bottom: 16px;
  border-top: 3px solid #1a56db;
}
.sidebar-title {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a1a;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 左侧分类树 */
.category-sidebar {
  width: 240px;
  flex-shrink: 0;
}
.category-tree {
  list-style: none;
  padding: 0;
  margin: 0;
}
.tree-group {
  margin-bottom: 2px;
}
.tree-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 10px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  color: #333;
  transition: all 0.15s;
  user-select: none;
}
.tree-item:hover {
  background: #f0f5ff;
  color: #1a56db;
}
.tree-item.active {
  background: linear-gradient(90deg, #1a56db 0%, #2563eb 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(26,86,219,0.25);
}
.tree-item.active .count {
  background: rgba(255,255,255,0.25);
  color: #fff;
}
.tree-item.active .tree-icon {
  color: #fff;
}
.tree-icon {
  width: 24px;
  height: 24px;
  border-radius: 5px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
  font-size: 14px;
}
.tree-icon.icon-all {
  background: linear-gradient(135deg, #6b7280, #4b5563);
}
.tree-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.count {
  font-style: normal;
  font-size: 12px;
  color: #6b7280;
  background: #f3f4f6;
  padding: 2px 8px;
  border-radius: 10px;
  min-width: 24px;
  text-align: center;
}
.tree-arrow {
  color: #999;
  font-size: 12px;
  cursor: pointer;
  padding: 2px;
}
.tree-arrow:hover {
  color: #1a56db;
}
.tree-sub {
  list-style: none;
  padding: 4px 0 4px 18px;
  margin: 0;
}
.tree-sub-item {
  padding: 8px 10px;
  font-size: 13px;
}
.tree-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  flex-shrink: 0;
}

/* 办事指南卡片 */
.guide-card .guide-list {
  list-style: none;
  padding: 0;
  margin: 0;
}
.guide-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  font-size: 13px;
  color: #555;
  border-bottom: 1px dashed #f0f0f0;
}
.guide-item:last-child {
  border-bottom: none;
}

/* 主内容区 */
.main-content {
  flex: 1;
  min-width: 0;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(26,86,219,0.06);
  padding: 18px 20px 24px;
  display: flex;
  flex-direction: column;
  min-height: 600px;
}

/* 排序条 */
.sort-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 14px;
  border-bottom: 2px solid #f0f5ff;
  margin-bottom: 16px;
}
.current-cat {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
}
.cat-name {
  color: #1a1a1a;
}
.cat-count {
  font-style: normal;
  font-size: 12px;
  color: #6b7280;
  font-weight: normal;
  margin-left: 6px;
}
.view-tabs {
  display: flex;
  gap: 4px;
  background: #f3f4f6;
  padding: 3px;
  border-radius: 6px;
}
.view-tabs .tab {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 5px 12px;
  font-size: 13px;
  color: #6b7280;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.15s;
}
.view-tabs .tab:hover {
  color: #1a56db;
}
.view-tabs .tab.active {
  background: #fff;
  color: #1a56db;
  box-shadow: 0 1px 3px rgba(0,0,0,0.08);
}

/* 内容容器 */
.items-container {
  flex: 1;
  min-height: 0;
}

/* 分类区块（全部事项分组展示） */
.category-section {
  margin-bottom: 28px;
}
.category-section:last-child {
  margin-bottom: 0;
}
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  padding: 10px 14px;
  background: linear-gradient(90deg, #f0f5ff 0%, transparent 100%);
  border-radius: 6px;
  border-left: 3px solid #1a56db;
}
.section-title-group {
  display: flex;
  align-items: center;
  gap: 10px;
}
.section-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
}
.section-header h2 {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
}
.section-count {
  font-size: 12px;
  color: #6b7280;
  padding: 2px 8px;
  background: #fff;
  border-radius: 10px;
}

/* 网格视图 */
.service-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 14px;
}
.service-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  border: 1px solid #eef2f7;
  transition: all 0.2s;
  display: flex;
  flex-direction: column;
  cursor: pointer;
}
.service-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(26,86,219,0.1);
  border-color: #1a56db;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.category-tag {
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}
.processing-time {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;
}
.service-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 6px;
  line-height: 1.4;
}
.service-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid #f5f5f5;
}
.materials-count {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;
}

/* 列表视图 */
.service-list {
  display: flex;
  flex-direction: column;
}
.service-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding: 16px 14px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.2s;
  border-radius: 6px;
  margin-bottom: 2px;
}
.service-row:hover {
  background: #fafbff;
  border-bottom-color: transparent;
  box-shadow: 0 2px 8px rgba(26,86,219,0.08);
}
.service-row:last-child {
  border-bottom: none;
}
.row-main {
  flex: 1;
  min-width: 0;
  padding-right: 20px;
}
.row-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}
.row-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
}
.row-code {
  font-size: 12px;
  color: #999;
  background: #f3f4f6;
  padding: 2px 8px;
  border-radius: 4px;
  font-family: 'SF Mono', Monaco, monospace;
}
.row-tag {
  padding: 2px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}
.row-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.6;
  margin: 0 0 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.row-meta {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #888;
}
.row-actions {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
  align-items: center;
  padding-top: 4px;
}

/* 分页 */
.pagination-bar {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

/* 响应式 */
@media (max-width: 1100px) {
  .hot-grid {
    grid-template-columns: repeat(8, 1fr);
  }
  .search-box {
    width: 360px;
  }
}
@media (max-width: 900px) {
  .banner-inner {
    flex-direction: column;
    align-items: flex-start;
    gap: 14px;
  }
  .search-box {
    width: 100%;
  }
  .main-wrap {
    flex-direction: column;
  }
  .category-sidebar {
    width: 100%;
  }
  .hot-grid {
    grid-template-columns: repeat(5, 1fr);
  }
}
</style>
