<template>
  <div class="auth-wrapper">
    <div class="card-panel p-4 p-md-5">
      <div class="text-center mb-4">
        <img src="@/assets/logo.svg" alt="" width="56" height="56" class="mb-3">
        <h1 class="h4 fw-bold text-primary">Вхід до системи</h1>
        <p class="text-secondary mb-0">Увійдіть, щоб працювати з курсами, викладачами та студентами</p>
      </div>
      <div v-if="error" class="alert alert-danger py-2"><i class="bi bi-exclamation-circle me-1"></i>{{ error }}</div>
      <form novalidate @submit.prevent="submit">
        <div class="mb-3">
          <label class="form-label" for="login-username">Логін</label>
          <input id="login-username" v-model.trim="username" class="form-control" autocomplete="username"
                 :class="{ 'is-invalid': errors.username }">
          <div class="invalid-feedback">{{ errors.username }}</div>
        </div>
        <div class="mb-4">
          <label class="form-label" for="login-password">Пароль</label>
          <input id="login-password" v-model="password" type="password" class="form-control"
                 autocomplete="current-password" :class="{ 'is-invalid': errors.password }">
          <div class="invalid-feedback">{{ errors.password }}</div>
        </div>
        <button type="submit" class="btn btn-primary w-100" :disabled="busy">
          <span v-if="busy" class="spinner-border spinner-border-sm me-1"></span>Увійти
        </button>
      </form>
      <p class="text-center text-secondary mt-4 mb-0">
        Немає облікового запису? <RouterLink :to="{ name: 'register' }">Зареєструватися</RouterLink>
      </p>
    </div>
  </div>
</template>

<script>
import { errorMessage } from '@/api/http-common'

export default {
  name: 'LoginView',
  data() {
    return { username: '', password: '', errors: {}, error: '', busy: false }
  },
  methods: {
    async submit() {
      this.errors = {}
      if (!this.username) {
        this.errors.username = 'Вкажіть логін'
      }
      if (!this.password) {
        this.errors.password = 'Вкажіть пароль'
      }
      if (Object.keys(this.errors).length) {
        return
      }
      this.busy = true
      this.error = ''
      try {
        await this.$store.dispatch('auth/login', { username: this.username, password: this.password })
        this.password = ''
        this.$store.dispatch('notifications/success', `Ви увійшли як ${this.username}.`)
        const redirect = this.$route.query.redirect
        this.$router.push(typeof redirect === 'string' && redirect.startsWith('/') ? redirect : { name: 'home' })
      } catch (error) {
        this.password = ''
        this.error = error.response && error.response.status === 401
          ? 'Неправильний логін або пароль.'
          : errorMessage(error, 'Не вдалося виконати вхід.')
      } finally {
        this.busy = false
      }
    }
  }
}
</script>
