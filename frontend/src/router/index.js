import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { adminDemoEnabled } from '@/utils/adminDemo'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: () => import('@/views/layout/LayoutContainer.vue'),
      children: [
        { path: '', redirect: '/home' },
        { path: 'home', name: 'home', component: () => import('@/views/layout/HomePage.vue') },
        { path: 'feature', name: 'feature', component: () => import('@/views/layout/FeaturePage.vue') },
        {
          path: 'personal-learning',
          name: 'personal-learning',
          component: () => import('@/views/layout/PersonalLearning.vue'),
          redirect: '/personal-learning/identity',
          children: [
            { path: 'identity', name: 'learning-identity', component: () => import('@/views/personal-learning/IdentityPage.vue') },
            { path: 'investment', name: 'learning-investment', component: () => import('@/views/personal-learning/InvestmentPage.vue') },
            { path: 'cashback', name: 'learning-cashback', component: () => import('@/views/personal-learning/CashbackPage.vue') },
            { path: 'loan', name: 'learning-loan', component: () => import('@/views/personal-learning/LoanPage.vue') },
            { path: 'social', name: 'learning-social', component: () => import('@/views/personal-learning/SocialPage.vue') },
            { path: 'trade', name: 'learning-trade', component: () => import('@/views/personal-learning/TradePage.vue') },
            { path: 'tech', name: 'learning-tech', component: () => import('@/views/personal-learning/TechPage.vue') }
          ]
        },
        { path: 'personal-suggestions', name: 'personal-suggestions', component: () => import('@/views/layout/PersonalSuggestions.vue') },
        {
          path: 'my',
          component: () => import('@/views/my/MyPage.vue'),
          redirect: '/my/personal-info',
          children: [
            { path: 'personal-info', name: 'my-info', component: () => import('@/views/my/PersonalInfo.vue') },
            { path: 'guardian-binding', name: 'my-guardian', component: () => import('@/views/my/GuardianBinding.vue') },
            { path: 'history-list', name: 'my-history', component: () => import('@/views/my/HistoryList.vue') },
            { path: 'course-collection', name: 'my-collection', component: () => import('@/views/my/CourseCollection.vue') }
          ]
        }
      ]
    },
    ...(adminDemoEnabled ? [{
      path: '/admin',
      component: () => import('@/views/admin/AdminLayout.vue'),
      redirect: '/admin/users',
      children: [
        { path: 'users', name: 'admin-users', component: () => import('@/views/admin/UserManagement.vue') },
        { path: 'dashboard', name: 'admin-dashboard', component: () => import('@/views/admin/DataDashboard.vue') },
        {
          path: 'courses',
          component: () => import('@/views/admin/courses/CoursesLayout.vue'),
          redirect: '/admin/courses/list',
          children: [
            { path: 'list', name: 'admin-courses-list', component: () => import('@/views/admin/courses/CourseList.vue') },
            { path: 'edit', name: 'admin-courses-edit', component: () => import('@/views/admin/courses/CourseEdit.vue') },
            { path: 'detail/:courseId', name: 'admin-courses-detail', component: () => import('@/views/admin/courses/CourseDetail.vue') }
          ]
        },
        { path: 'feedback', name: 'admin-feedback', component: () => import('@/views/admin/FeedbackManagement.vue') },
        { path: 'messages', name: 'admin-messages', component: () => import('@/views/admin/MessagePush.vue') }
      ]
    }] : []),
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/LoginPage.vue')
    },
    { path: '/:pathMatch(.*)*', redirect: '/home' }
  ]
})

router.beforeEach((to) => {
  const { token } = useUserStore()
  if (token && to.path === '/login') return '/home'
  if (!token && to.path !== '/login') return '/login'
})

export default router
