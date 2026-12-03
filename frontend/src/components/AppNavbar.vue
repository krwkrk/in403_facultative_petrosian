<template>
  <nav class="navbar navbar-expand-lg navbar-dark app-navbar">
    <div class="container">
      <RouterLink class="navbar-brand d-flex align-items-center gap-2" :to="{ name: 'home' }">
        <img src="@/assets/logo.svg" alt="" width="32" height="32">
        <span>Факультатив</span>
      </RouterLink>
      <button class="navbar-toggler" type="button" :aria-expanded="open" aria-label="Меню"
              @click="open = !open">
        <span class="navbar-toggler-icon"></span>
      </button>
      <div class="collapse navbar-collapse" :class="{ show: open }">
        <ul class="navbar-nav me-auto mb-2 mb-lg-0">
          <li v-for="item in visibleItems" :key="item.name" class="nav-item">
            <RouterLink class="nav-link" :class="{ active: isActive(item) }" :to="{ name: item.name }"
                        :aria-current="isActive(item) ? 'page' : null">
              <i :class="['bi', item.icon, 'me-1']"></i>{{ item.label }}
            </RouterLink>
          </li>
        </ul>
        <div v-if="isAuthenticated" class="d-flex flex-column flex-lg-row align-items-lg-center gap-2">
          <span class="navbar-text d-flex align-items-center gap-2">
            <span class="avatar avatar-sm d-none d-xl-inline-flex">{{ initials }}</span>
            <span class="text-white fw-semibold">{{ username }}</span>
            <span class="badge rounded-pill" :class="isAdmin ? 'bg-warning text-dark' : 'bg-light text-primary'">
              {{ isAdmin ? 'Адміністратор' : 'Користувач' }}
            </span>
          </span>
          <button class="btn btn-sm btn-outline-light text-nowrap" type="button" :disabled="loggingOut" @click="logout">
            <i class="bi bi-box-arrow-right me-1"></i>Вийти
          </button>
        </div>
        <div v-else class="d-flex gap-2">
          <RouterLink class="btn btn-sm btn-outline-light" :to="{ name: 'login' }">
            <i class="bi bi-box-arrow-in-right me-1"></i>Вхід
          </RouterLink>
          <RouterLink class="btn btn-sm btn-accent" :to="{ name: 'register' }">
            <i class="bi bi-person-plus me-1"></i>Реєстрація
          </RouterLink>
        </div>
      </div>
    </div>
  </nav>
</template>

<script>
import { mapGetters } from 'vuex'

const ITEMS = [
  { name: 'home', section: 'home', label: 'Головна', icon: 'bi-house' },
  { name: 'courses', section: 'courses', label: 'Курси', icon: 'bi-journal-bookmark', auth: true },
  { name: 'teachers', section: 'teachers', label: 'Викладачі', icon: 'bi-person-badge', auth: true },
  { name: 'students', section: 'students', label: 'Студенти', icon: 'bi-mortarboard', auth: true },
  { name: 'admin', section: 'admin', label: 'Адміністрування', icon: 'bi-shield-lock', admin: true }
]

export default {
  name: 'AppNavbar',
  data() {
    return { open: false, loggingOut: false }
  },
  computed: {
    ...mapGetters('auth', ['isAuthenticated', 'isAdmin', 'username']),
    visibleItems() {
      return ITEMS.filter(item => (!item.auth || this.isAuthenticated) && (!item.admin || this.isAdmin))
    },
    initials() {
      return this.username ? this.username.slice(0, 2).toUpperCase() : ''
    }
  },
  watch: {
    $route() {
      this.open = false
    }
  },
  methods: {
    isActive(item) {
      return this.$route.meta.section === item.section
    },
    async logout() {
      this.loggingOut = true
      try {
        await this.$store.dispatch('auth/logout')
        this.$store.dispatch('notifications/success', 'Ви вийшли із системи.')
        this.$router.push({ name: 'login' })
      } finally {
        this.loggingOut = false
      }
    }
  }
}
</script>

<style scoped>
.app-navbar {
  background-color: var(--fac-primary);
  box-shadow: 0 2px 6px rgba(16, 24, 40, 0.15);
}

.navbar-brand {
  font-weight: 700;
  letter-spacing: 0.02em;
}

.nav-link {
  white-space: nowrap;
  border-radius: 0.5rem;
  padding-left: 0.6rem !important;
  padding-right: 0.6rem !important;
  margin-right: 0.15rem;
}

.nav-link.active {
  background-color: rgba(255, 255, 255, 0.14);
  color: #fff !important;
  box-shadow: inset 0 -3px 0 var(--fac-accent);
}

.navbar-text {
  white-space: nowrap;
}

.avatar-sm {
  width: 1.9rem;
  height: 1.9rem;
  font-size: 0.75rem;
  background-color: var(--fac-accent);
  color: var(--fac-primary);
}
</style>
