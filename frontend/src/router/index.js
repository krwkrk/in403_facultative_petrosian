import { createRouter, createWebHistory } from 'vue-router'
import store from '@/store'

const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/HomeView.vue'),
    meta: { title: 'Головна', section: 'home' }
  },
  {
    path: '/courses',
    name: 'courses',
    component: () => import('@/views/CoursesView.vue'),
    meta: { title: 'Курси', section: 'courses', requiresAuth: true }
  },
  {
    path: '/courses/:id',
    name: 'course-detail',
    component: () => import('@/views/CourseDetailView.vue'),
    props: true,
    meta: { title: 'Курс', section: 'courses', requiresAuth: true }
  },
  {
    path: '/teachers',
    name: 'teachers',
    component: () => import('@/views/TeachersView.vue'),
    meta: { title: 'Викладачі', section: 'teachers', requiresAuth: true }
  },
  {
    path: '/teachers/:id',
    name: 'teacher-detail',
    component: () => import('@/views/TeacherDetailView.vue'),
    props: true,
    meta: { title: 'Викладач', section: 'teachers', requiresAuth: true }
  },
  {
    path: '/students',
    name: 'students',
    component: () => import('@/views/StudentsView.vue'),
    meta: { title: 'Студенти', section: 'students', requiresAuth: true }
  },
  {
    path: '/students/:id',
    name: 'student-detail',
    component: () => import('@/views/StudentDetailView.vue'),
    props: true,
    meta: { title: 'Студент', section: 'students', requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'admin',
    component: () => import('@/views/AdminView.vue'),
    meta: { title: 'Адміністрування', section: 'admin', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: 'Вхід', section: 'login', guestOnly: true }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/RegisterView.vue'),
    meta: { title: 'Реєстрація', section: 'register', guestOnly: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/NotFoundView.vue'),
    meta: { title: 'Сторінку не знайдено' }
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach(async to => {
  await store.dispatch('auth/ensureChecked')
  const authenticated = store.getters['auth/isAuthenticated']

  if (to.meta.requiresAuth && !authenticated) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && !store.getters['auth/isAdmin']) {
    store.dispatch('notifications/show', {
      type: 'warning',
      text: 'Розділ «Адміністрування» доступний лише адміністратору.'
    })
    return { name: 'home' }
  }
  if (to.meta.guestOnly && authenticated) {
    return { name: 'home' }
  }
  return true
})

router.afterEach(to => {
  document.title = to.meta.title ? `${to.meta.title} · Факультатив` : 'Факультатив'
})

export default router
