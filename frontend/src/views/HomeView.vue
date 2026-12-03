<template>
  <div>
    <section class="hero card-panel p-4 p-md-5 mb-4">
      <div class="row align-items-center g-4">
        <div class="col-lg-8">
          <span class="badge hero-badge mb-3">Система обліку факультативів</span>
          <h1 class="display-6 fw-bold mb-3">
            {{ isAuthenticated ? `Вітаємо, ${username}!` : 'Факультатив' }}
          </h1>
          <p class="lead mb-4 hero-text">
            Перелік факультативних курсів, за кожним з яких закріплений викладач, а також облік студентів,
            які відвідують факультативи.
          </p>
          <div v-if="!isAuthenticated" class="d-flex flex-wrap gap-2">
            <RouterLink class="btn btn-accent btn-lg" :to="{ name: 'login' }">
              <i class="bi bi-box-arrow-in-right me-1"></i>Увійти
            </RouterLink>
            <RouterLink class="btn btn-outline-light btn-lg" :to="{ name: 'register' }">Зареєструватися</RouterLink>
          </div>
          <div v-else class="d-flex flex-wrap gap-2">
            <RouterLink class="btn btn-accent btn-lg" :to="{ name: 'courses' }">
              <i class="bi bi-journal-bookmark me-1"></i>Переглянути курси
            </RouterLink>
            <RouterLink v-if="isAdmin" class="btn btn-outline-light btn-lg" :to="{ name: 'admin' }">Адміністрування</RouterLink>
          </div>
        </div>
        <div class="col-lg-4 d-none d-lg-flex justify-content-center">
          <img src="@/assets/logo.svg" alt="" class="hero-logo">
        </div>
      </div>
    </section>

    <template v-if="isAuthenticated">
      <ErrorAlert v-if="error" :message="error" @retry="load" />
      <div class="row g-3 mb-4">
        <div v-for="stat in stats" :key="stat.module" class="col-md-4">
          <RouterLink :to="{ name: stat.route }" class="text-decoration-none">
            <div class="card-panel stat-card p-4 d-flex align-items-center gap-3 h-100">
              <span class="stat-icon"><i :class="['bi', stat.icon]"></i></span>
              <div>
                <div class="stat-value">
                  <span v-if="loading" class="spinner-border spinner-border-sm"></span>
                  <template v-else>{{ $store.getters[`${stat.module}/count`] }}</template>
                </div>
                <div class="text-secondary">{{ stat.label }}</div>
              </div>
            </div>
          </RouterLink>
        </div>
      </div>

      <div class="row g-4">
        <div class="col-lg-8">
          <div class="card-panel h-100">
            <div class="p-3 border-bottom d-flex justify-content-between align-items-center">
              <h2 class="h5 mb-0">Нові курси</h2>
              <RouterLink :to="{ name: 'courses' }" class="small">Усі курси <i class="bi bi-arrow-right"></i></RouterLink>
            </div>
            <LoadingState v-if="loading" />
            <EmptyState v-else-if="recentCourses.length === 0" icon="bi-journal" title="Курсів ще немає"
                        text="Курси з’являться після їх створення адміністратором." />
            <ul v-else class="list-group list-group-flush">
              <li v-for="course in recentCourses" :key="course.id"
                  class="list-group-item d-flex justify-content-between align-items-center gap-3 py-3">
                <div>
                  <RouterLink class="fw-semibold" :to="{ name: 'course-detail', params: { id: course.id } }">
                    {{ course.title }}
                  </RouterLink>
                  <div class="small text-secondary">{{ teacherName(course.teacherId) }}</div>
                </div>
                <i class="bi bi-chevron-right text-secondary"></i>
              </li>
            </ul>
          </div>
        </div>
        <div class="col-lg-4">
          <div class="card-panel p-4 h-100">
            <h2 class="h5 mb-3">Ваш обліковий запис</h2>
            <div class="mb-3">
              <div class="detail-label">Ролі</div>
              <span v-for="role in roles" :key="role"
                    class="badge badge-role me-1" :class="role === 'ROLE_Admin' ? 'bg-warning text-dark' : 'bg-primary'">
                {{ role === 'ROLE_Admin' ? 'Адміністратор' : 'Користувач' }}
              </span>
            </div>
            <div class="detail-label">Доступні дії</div>
            <ul class="small mb-0 ps-3">
              <li>перегляд курсів, викладачів і студентів;</li>
              <li v-if="isAdmin">створення, редагування та видалення записів;</li>
              <li v-if="isAdmin">перегляд користувачів системи та їхніх ролей.</li>
              <li v-else class="text-secondary">керування записами доступне адміністратору.</li>
            </ul>
          </div>
        </div>
      </div>
    </template>

    <div v-else class="row g-3">
      <div v-for="feature in features" :key="feature.title" class="col-md-4">
        <div class="card-panel p-4 h-100">
          <span class="stat-card"><span class="stat-icon mb-3"><i :class="['bi', feature.icon]"></i></span></span>
          <h2 class="h5">{{ feature.title }}</h2>
          <p class="text-secondary mb-0">{{ feature.text }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import ErrorAlert from '@/components/ErrorAlert.vue'
import { errorMessage } from '@/api/http-common'

export default {
  name: 'HomeView',
  components: { LoadingState, EmptyState, ErrorAlert },
  data() {
    return {
      loading: false,
      error: '',
      stats: [
        { module: 'courses', route: 'courses', label: 'факультативних курсів', icon: 'bi-journal-bookmark' },
        { module: 'teachers', route: 'teachers', label: 'викладачів', icon: 'bi-person-badge' },
        { module: 'students', route: 'students', label: 'студентів', icon: 'bi-mortarboard' }
      ],
      features: [
        { icon: 'bi-journal-bookmark', title: 'Курси', text: 'Перелік факультативних курсів з описом і закріпленим викладачем.' },
        { icon: 'bi-person-badge', title: 'Викладачі', text: 'Інформація про викладачів, їхні кафедри та курси, які вони ведуть.' },
        { icon: 'bi-mortarboard', title: 'Студенти', text: 'Облік студентів, які записуються на один або кілька факультативів.' }
      ]
    }
  },
  computed: {
    ...mapGetters('auth', ['isAuthenticated', 'isAdmin', 'username', 'roles']),
    recentCourses() {
      return [...this.$store.getters['courses/items']].sort((a, b) => b.id - a.id).slice(0, 5)
    }
  },
  watch: {
    isAuthenticated(value) {
      if (value) {
        this.load()
      }
    }
  },
  created() {
    if (this.isAuthenticated) {
      this.load()
    }
  },
  methods: {
    async load() {
      this.loading = true
      this.error = ''
      try {
        await Promise.all(['courses', 'teachers', 'students']
          .map(name => this.$store.dispatch(`${name}/fetchAll`, { force: true })))
      } catch (error) {
        this.error = errorMessage(error, 'Не вдалося завантажити зведені дані.')
      } finally {
        this.loading = false
      }
    },
    teacherName(id) {
      const teacher = this.$store.getters['teachers/byId'](id)
      return teacher ? `Викладач: ${teacher.lastName} ${teacher.firstName}` : 'Викладача не вказано'
    }
  }
}
</script>

<style scoped>
.hero {
  background: linear-gradient(135deg, var(--fac-primary) 0%, #2d5487 100%);
  color: #fff;
  border: none;
}

.hero-text {
  color: rgba(255, 255, 255, 0.85);
  max-width: 640px;
}

.hero-badge {
  background-color: rgba(242, 184, 75, 0.2);
  color: var(--fac-accent);
  font-weight: 600;
}

.hero-logo {
  width: 170px;
  height: 170px;
  filter: drop-shadow(0 10px 20px rgba(0, 0, 0, 0.25));
}

.stat-card:hover {
  border-color: #b8c7db;
}
</style>
