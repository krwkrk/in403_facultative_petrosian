<template>
  <BaseModal :show="show" :title="item ? 'Редагування викладача' : 'Новий викладач'" :persistent="busy"
             @close="$emit('close')">
    <form id="teacher-form" novalidate @submit.prevent="submit">
      <div v-if="serverError" class="alert alert-danger py-2">{{ serverError }}</div>
      <div class="row g-3">
        <div class="col-md-6">
          <label class="form-label" for="teacher-last-name">Прізвище <span class="text-danger">*</span></label>
          <input id="teacher-last-name" v-model.trim="form.lastName" class="form-control"
                 :class="{ 'is-invalid': errors.lastName }" maxlength="100">
          <div class="invalid-feedback">{{ errors.lastName }}</div>
        </div>
        <div class="col-md-6">
          <label class="form-label" for="teacher-first-name">Ім'я <span class="text-danger">*</span></label>
          <input id="teacher-first-name" v-model.trim="form.firstName" class="form-control"
                 :class="{ 'is-invalid': errors.firstName }" maxlength="100">
          <div class="invalid-feedback">{{ errors.firstName }}</div>
        </div>
        <div class="col-12">
          <label class="form-label" for="teacher-department">Кафедра</label>
          <input id="teacher-department" v-model.trim="form.department" class="form-control"
                 :class="{ 'is-invalid': errors.department }" maxlength="255"
                 placeholder="Наприклад: Кафедра інформаційних систем">
          <div class="invalid-feedback">{{ errors.department }}</div>
        </div>
      </div>
    </form>
    <template #footer>
      <button type="button" class="btn btn-outline-secondary" :disabled="busy" @click="$emit('close')">Скасувати</button>
      <button type="submit" form="teacher-form" class="btn btn-primary" :disabled="busy">
        <span v-if="busy" class="spinner-border spinner-border-sm me-1"></span>Зберегти
      </button>
    </template>
  </BaseModal>
</template>

<script>
import BaseModal from '@/components/BaseModal.vue'
import { required, maxLength } from '@/components/forms/validators'

export default {
  name: 'TeacherForm',
  components: { BaseModal },
  props: {
    show: { type: Boolean, default: false },
    item: { type: Object, default: null },
    busy: { type: Boolean, default: false },
    serverError: { type: String, default: '' }
  },
  emits: ['submit', 'close'],
  data() {
    return { form: this.emptyForm(), errors: {} }
  },
  watch: {
    form: {
      deep: true,
      handler() {
        if (Object.keys(this.errors).length) {
          this.validate()
        }
      }
    },
    show(value) {
      if (value) {
        this.form = this.item
          ? { firstName: this.item.firstName, lastName: this.item.lastName, department: this.item.department || '' }
          : this.emptyForm()
        this.$nextTick(() => {
          this.errors = {}
        })
      }
    }
  },
  methods: {
    emptyForm() {
      return { firstName: '', lastName: '', department: '' }
    },
    validate() {
      const errors = {}
      errors.lastName = required(this.form.lastName, 'Вкажіть прізвище') || maxLength(this.form.lastName, 100)
      errors.firstName = required(this.form.firstName, "Вкажіть ім'я") || maxLength(this.form.firstName, 100)
      errors.department = maxLength(this.form.department, 255)
      Object.keys(errors).forEach(key => !errors[key] && delete errors[key])
      this.errors = errors
      return Object.keys(errors).length === 0
    },
    submit() {
      if (this.validate()) {
        this.$emit('submit', { ...this.form, department: this.form.department || null })
      }
    }
  }
}
</script>
