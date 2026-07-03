import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

// 懒加载
const AppLayout = () => import('@/layout/index.vue')
const Login = () => import('@/views/login/index.vue')

// ====== 市民门户页面 ======
const PortalHome = () => import('@/views/portal/HomePage.vue')
const ServiceItemList = () => import('@/views/service/ItemList.vue')
const ServiceItemDetail = () => import('@/views/service/ItemDetail.vue')

// ====== 管理后台页面 ======
const Dashboard = () => import('@/views/dashboard/index.vue')
const WorkorderList = () => import('@/views/workorder/list.vue')
const WorkorderCreate = () => import('@/views/workorder/create.vue')
const WorkorderDetail = () => import('@/views/workorder/detail.vue')
const WorkorderMy = () => import('@/views/workorder/my.vue')
const WorkorderMyApplications = () => import('@/views/workorder/my-applications.vue')
const Statistics = () => import('@/views/statistics/index.vue')
const DeptList = () => import('@/views/system/dept.vue')
const DistrictList = () => import('@/views/system/district.vue')
const UserList = () => import('@/views/system/user.vue')
const NoticeList = () => import('@/views/system/notice.vue')
const SystemRole = () => import('@/views/system/role.vue')
const SystemLog = () => import('@/views/system/log.vue')
const SystemConfig = () => import('@/views/system/config.vue')
const Profile = () => import('@/views/profile/index.vue')
const NotFound = () => import('@/views/error/404.vue')

// ====== 政务公开页面 ======
const CmsList = () => import('@/views/cms/List.vue')
const CmsDetail = () => import('@/views/cms/Detail.vue')
const CmsAdminList = () => import('@/views/cms/AdminList.vue')
const CmsEdit = () => import('@/views/cms/Edit.vue')
const CmsColumnManage = () => import('@/views/cms/ColumnManage.vue')
const NotificationCenter = () => import('@/views/notification/NotificationCenter.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { public: true }
  },
  {
    path: '/',
    component: AppLayout,
    children: [
      // ====== 市民门户 ======
      {
        path: 'portal',
        name: 'Portal',
        component: PortalHome,
        meta: { title: '办事大厅', allowAnonymous: true }
      },
      {
        path: 'service/items',
        name: 'ServiceItemList',
        component: ServiceItemList,
        meta: { title: '事项列表', allowAnonymous: true }
      },
      {
        path: 'service/item/:id',
        name: 'ServiceItemDetail',
        component: ServiceItemDetail,
        meta: { title: '事项详情', allowAnonymous: true }
      },
      {
        path: 'service/section',
        name: 'ServiceSection',
        component: () => import('@/views/service/SectionPage.vue'),
        meta: { title: '事项分类', allowAnonymous: true }
      },
      {
        path: 'convenience',
        name: 'ConvenienceService',
        component: () => import('@/views/service/ConvenienceService.vue'),
        meta: { title: '便民服务', allowAnonymous: true }
      },
      {
        path: 'my-certificates',
        name: 'MyCertificates',
        component: () => import('@/views/certificate/MyCertificates.vue'),
        meta: { title: '我的证件' }
      },
      {
        path: 'complaint/submit',
        name: 'ComplaintSubmit',
        component: () => import('@/views/complaint/Submit.vue'),
        meta: { title: '投诉/建议/举报' }
      },
      {
        path: 'complaint/my',
        name: 'MyComplaints',
        component: () => import('@/views/complaint/MyComplaints.vue'),
        meta: { title: '我的投诉' }
      },
      {
        path: 'complaint/detail/:id',
        name: 'ComplaintDetail',
        component: () => import('@/views/complaint/Detail.vue'),
        meta: { title: '投诉详情' }
      },

      // ====== 政务公开（前台公开访问） ======
      {
        path: 'cms/list',
        name: 'CmsList',
        component: CmsList,
        meta: { title: '政务公开', allowAnonymous: true }
      },
      {
        path: 'cms/detail/:id',
        name: 'CmsDetail',
        component: CmsDetail,
        meta: { title: '文章详情', allowAnonymous: true }
      },

      // ====== 管理后台 ======
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard,
        meta: { title: '工作台' }
      },
      {
        path: 'workorder/create',
        name: 'WorkorderCreate',
        component: WorkorderCreate,
        meta: { title: '事项申请' }
      },
      {
        path: 'workorder/list',
        name: 'WorkorderList',
        component: WorkorderList,
        meta: { title: '办件列表', roles: ['super_admin', 'city_admin', 'district_admin', 'dept_admin', 'staff'] }
      },
      {
        path: 'workorder/:id/detail',
        name: 'WorkorderDetail',
        component: WorkorderDetail,
        meta: { title: '办件详情' }
      },
      {
        path: 'workorder/my',
        name: 'WorkorderMy',
        component: WorkorderMy,
        meta: { title: '我的工单', roles: ['super_admin', 'city_admin', 'district_admin', 'dept_admin', 'staff'] }
      },
      {
        path: 'workorder/my-applications',
        name: 'WorkorderMyApplications',
        component: WorkorderMyApplications,
        meta: { title: '我的办件' }
      },
      {
        path: 'complaint/manage',
        name: 'ComplaintManage',
        component: () => import('@/views/complaint/Manage.vue'),
        meta: { title: '投诉管理', roles: ['super_admin', 'city_admin', 'district_admin', 'dept_admin', 'staff'] }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: Statistics,
        meta: { title: '统计分析', roles: ['super_admin', 'city_admin', 'district_admin', 'dept_admin'] }
      },
      {
        path: 'dept/list',
        name: 'DeptList',
        component: DeptList,
        meta: { title: '部门管理', roles: ['super_admin', 'city_admin', 'district_admin'] }
      },
      {
        path: 'district/list',
        name: 'DistrictList',
        component: DistrictList,
        meta: { title: '区管理', roles: ['super_admin', 'city_admin'] }
      },
      {
        path: 'user/list',
        name: 'UserList',
        component: UserList,
        meta: { title: '人员管理', roles: ['super_admin', 'city_admin', 'district_admin', 'dept_admin'] }
      },
      {
        path: 'notice/list',
        name: 'NoticeList',
        component: NoticeList,
        meta: { title: '公告管理', roles: ['super_admin', 'city_admin', 'district_admin'] }
      },
      {
        path: 'cms/admin/list',
        name: 'CmsAdminList',
        component: CmsAdminList,
        meta: { title: '文章管理', roles: ['super_admin', 'city_admin', 'district_admin', 'dept_admin', 'staff'] }
      },
      {
        path: 'cms/admin/edit',
        name: 'CmsEdit',
        component: CmsEdit,
        meta: { title: '发布文章', roles: ['super_admin', 'city_admin', 'district_admin', 'dept_admin', 'staff'] }
      },
      {
        path: 'cms/admin/edit/:id',
        name: 'CmsEditById',
        component: CmsEdit,
        meta: { title: '编辑文章', roles: ['super_admin', 'city_admin', 'district_admin', 'dept_admin', 'staff'] }
      },
      {
        path: 'cms/admin/column',
        name: 'CmsColumnManage',
        component: CmsColumnManage,
        meta: { title: '栏目管理', roles: ['super_admin', 'city_admin'] }
      },
      {
        path: 'system/role',
        name: 'SystemRole',
        component: SystemRole,
        meta: { title: '角色管理', roles: ['super_admin', 'city_admin'] }
      },
      {
        path: 'system/log',
        name: 'SystemLog',
        component: SystemLog,
        meta: { title: '操作日志', roles: ['super_admin', 'city_admin'] }
      },
      {
        path: 'system/config',
        name: 'SystemConfig',
        component: SystemConfig,
        meta: { title: '系统设置', roles: ['super_admin', 'city_admin'] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: Profile,
        meta: { title: '个人中心', allowAnonymous: true }
      },
      {
        path: 'notifications',
        name: 'NotificationCenter',
        component: NotificationCenter,
        meta: { title: '消息通知' }
      }
    ]
  },
  {
    path: '/404',
    name: 'NotFound',
    component: NotFound
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()
  const token = userStore.token

  // 根路径：跳转到办事大厅（未登录也可访问）
  if (to.path === '/') {
    return next('/portal')
  }

  // 公开页面（登录页）
  if (to.meta?.public) {
    if (token) {
      next(userStore.isCitizen ? '/portal' : '/dashboard')
      return
    }
    next()
    return
  }

  // 允许匿名访问的页面（政务公开）
  if (to.meta?.allowAnonymous) {
    next()
    return
  }

  // 需要登录
  if (!token) {
    next('/login')
    return
  }

  // 角色权限检查
  const routeRoles = to.meta?.roles
  if (routeRoles && routeRoles.length > 0) {
    const userRole = userStore.roleCode
    if (!routeRoles.includes(userRole)) {
      next(userStore.isCitizen ? '/portal' : '/dashboard')
      return
    }
  }

  next()
})

export default router
