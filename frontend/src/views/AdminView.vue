<template>
  <div>
    <PageHeader title="Адміністрування" icon="bi-shield-lock"
                subtitle="Користувачі системи та призначені їм ролі (дані з таблиць users, roles, roles_has_users)">
      <button type="button" class="btn btn-outline-primary" :disabled="loading" @click="load">
        <i class="bi bi-arrow-clockwise me-1"></i>Оновити
      </button>
    </PageHeader>

    <ErrorAlert v-if="error" :message="error" @retry="load" />

    <div class="row g-3 mb-4">
      <div class="col-md-4">
        <div class="card-panel stat-card p-4 d-flex align-items-center gap-3">
          <span class="stat-icon"><i class="bi bi-people"></i></span>
          <div><div class="stat-value">{{ users.length }}</div><div class="text-secondary">користувачів</div></div>
        </div>
      </div>
      <div class="col-md-4">
        <div class="card-panel stat-card p-4 d-flex align-items-center gap-3">
          <span class="stat-icon"><i class="bi bi-shield-check"></i></span>
          <div><div class="stat-value">{{ adminCount }}</div><div class="text-secondary">адміністраторів</div></div>
        </div>
      </div>
      <div class="col-md-4">
        <div class="card-panel stat-card p-4 d-flex align-items-center gap-3">
          <span class="stat-icon"><i class="bi bi-person"></i></span>
          <div><div class="stat-value">{{ users.length - adminCount }}</div><div class="text-secondary">звичайних користувачів</div></div>
        </div>
      </div>
    </div>

    <div class="card-panel">
      <LoadingState v-if="loading" />
      <EmptyState v-else-if="users.length === 0" icon="bi-people" title="Користувачів немає" />
      <div v-else class="table-responsive">
        <table class="table table-fac">
          <thead>
            <tr>
              <th>ID</th>
              <th>Логін</th>
              <th>Ролі</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id">
              <td class="text-secondary">{{ user.id }}</td>
              <td class="fw-semibold">
                {{ user.username }}
                <span v-if="user.username === currentUsername" class="badge text-bg-light border ms-1">це ви</span>
              </td>
              <td>
                <span v-for="role in user.roles" :key="role" class="badge badge-role me-1"
                      :class="role === 'ROLE_Admin' ? 'bg-warning text-dark' : 'bg-primary'">{{ role }}</span>
                <span v-if="user.roles.length === 0" class="text-secondary">—</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script>
import PageHeader from '@/components/PageHeader.vue'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import ErrorAlert from '@/components/ErrorAlert.vue'
import AdminService from '@/api/services/AdminService'
import { errorMessage } from '@/api/http-common'

export default {
  name: 'AdminView',
  components: { PageHeader, LoadingState, EmptyState, ErrorAlert },
  data() {
    return { users: [], loading: false, error: '' }
  },
  computed: {
    adminCount() {
      return this.users.filter(user => user.roles.includes('ROLE_Admin')).length
    },
    currentUsername() {
      return this.$store.getters['auth/username']
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      this.loading = true
      this.error = ''
      try {
        const { data } = await AdminService.findUsers()
        this.users = Array.isArray(data) ? data : []
      } catch (error) {
        this.error = errorMessage(error, 'Не вдалося завантажити список користувачів.')
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
