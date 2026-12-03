<template>
  <div class="auth-wrapper">
    <div class="card-panel p-4 p-md-5">
      <div class="text-center mb-4">
        <img src="@/assets/logo.svg" alt="" width="56" height="56" class="mb-3">
        <h1 class="h4 fw-bold text-primary">Реєстрація</h1>
        <p class="text-secondary mb-0">Новий обліковий запис отримує роль «Користувач»</p>
      </div>
      <div v-if="error" class="alert alert-danger py-2"><i class="bi bi-exclamation-circle me-1"></i>{{ error }}</div>
      <form novalidate @submit.prevent="submit">
        <div class="mb-3">
          <label class="form-label" for="reg-username">Логін</label>
          <input id="reg-username" v-model.trim="form.username" class="form-control" autocomplete="username"
                 maxlength="100" :class="{ 'is-invalid': errors.username }">
          <div class="invalid-feedback">{{ errors.username }}</div>
          <div class="form-text">Від 3 до 100 символів: латинські літери, цифри, «.», «_» або «-».</div>
        </div>
        <div class="mb-3">
          <label class="form-label" for="reg-password">Пароль</label>
          <input id="reg-password" v-model="form.password" type="password" class="form-control"
                 autocomplete="new-password" maxlength="100" :class="{ 'is-invalid': errors.password }">
          <div class="invalid-feedback">{{ errors.password }}</div>
        </div>
        <div class="mb-4">
          <label class="form-label" for="reg-confirm">Підтвердження пароля</label>
          <input id="reg-confirm" v-model="form.confirm" type="password" class="form-control"
                 autocomplete="new-password" :class="{ 'is-invalid': errors.confirm }">
          <div class="invalid-feedback">{{ errors.confirm }}</div>
        </div>
        <button type="submit" class="btn btn-primary w-100" :disabled="busy">
          <span v-if="busy" class="spinner-border spinner-border-sm me-1"></span>Зареєструватися
        </button>
      </form>
      <p class="text-center text-secondary mt-4 mb-0">
        Вже маєте обліковий запис? <RouterLink :to="{ name: 'login' }">Увійти</RouterLink>
      </p>
    </div>
  </div>
</template>

<script>
import { errorMessage } from '@/api/http-common'

export default {
  name: 'RegisterView',
  data() {
    return { form: { username: '', password: '', confirm: '' }, errors: {}, error: '', busy: false }
  },
  methods: {
    validate() {
      const errors = {}
      if (!/^[A-Za-z0-9._-]{3,100}$/.test(this.form.username)) {
        errors.username = 'Логін має містити від 3 до 100 допустимих символів'
      }
      if (this.form.password.length < 4) {
        errors.password = 'Пароль має містити щонайменше 4 символи'
      }
      if (this.form.confirm !== this.form.password) {
        errors.confirm = 'Паролі не збігаються'
      }
      this.errors = errors
      return Object.keys(errors).length === 0
    },
    async submit() {
      if (!this.validate()) {
        return
      }
      this.busy = true
      this.error = ''
      const { username, password } = this.form
      try {
        await this.$store.dispatch('auth/register', { username, password })
        await this.$store.dispatch('auth/login', { username, password })
        this.form = { username: '', password: '', confirm: '' }
        this.$store.dispatch('notifications/success', `Обліковий запис ${username} створено. Ви увійшли до системи.`)
        this.$router.push({ name: 'home' })
      } catch (error) {
        this.form.password = ''
        this.form.confirm = ''
        this.error = error.response && error.response.status === 409
          ? 'Користувач із таким логіном уже існує.'
          : errorMessage(error, 'Не вдалося зареєструватися.')
      } finally {
        this.busy = false
      }
    }
  }
}
</script>
