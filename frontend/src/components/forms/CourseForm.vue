<template>
  <BaseModal :show="show" :title="item ? 'Редагування курсу' : 'Новий курс'" size="lg" :persistent="busy"
             @close="$emit('close')">
    <form id="course-form" novalidate @submit.prevent="submit">
      <div v-if="serverError" class="alert alert-danger py-2">{{ serverError }}</div>
      <div v-if="teachers.length === 0" class="alert alert-warning py-2">
        Спочатку додайте хоча б одного викладача: за кожним курсом закріплюється викладач.
      </div>
      <div class="row g-3">
        <div class="col-12">
          <label class="form-label" for="course-title">Назва курсу <span class="text-danger">*</span></label>
          <input id="course-title" v-model.trim="form.title" class="form-control"
                 :class="{ 'is-invalid': errors.title }" maxlength="255">
          <div class="invalid-feedback">{{ errors.title }}</div>
        </div>
        <div class="col-12">
          <label class="form-label" for="course-teacher">Викладач <span class="text-danger">*</span></label>
          <select id="course-teacher" v-model="form.teacherId" class="form-select"
                  :class="{ 'is-invalid': errors.teacherId }">
            <option :value="null" disabled>Оберіть викладача</option>
            <option v-for="teacher in teachers" :key="teacher.id" :value="teacher.id">
              {{ teacher.lastName }} {{ teacher.firstName }}{{ teacher.department ? ` — ${teacher.department}` : '' }}
            </option>
          </select>
          <div class="invalid-feedback">{{ errors.teacherId }}</div>
        </div>
        <div class="col-12">
          <label class="form-label" for="course-description">Опис</label>
          <textarea id="course-description" v-model.trim="form.description" class="form-control" rows="4"
                    :class="{ 'is-invalid': errors.description }" maxlength="1000"></textarea>
          <div class="invalid-feedback">{{ errors.description }}</div>
          <div class="form-text text-end">{{ (form.description || '').length }} / 1000</div>
        </div>
      </div>
    </form>
    <template #footer>
      <button type="button" class="btn btn-outline-secondary" :disabled="busy" @click="$emit('close')">Скасувати</button>
      <button type="submit" form="course-form" class="btn btn-primary" :disabled="busy || teachers.length === 0">
        <span v-if="busy" class="spinner-border spinner-border-sm me-1"></span>Зберегти
      </button>
    </template>
  </BaseModal>
</template>

<script>
import BaseModal from '@/components/BaseModal.vue'
import { required, maxLength } from '@/components/forms/validators'

export default {
  name: 'CourseForm',
  components: { BaseModal },
  props: {
    show: { type: Boolean, default: false },
    item: { type: Object, default: null },
    teachers: { type: Array, default: () => [] },
    presetTeacherId: { type: Number, default: null },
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
          ? { title: this.item.title, description: this.item.description || '', teacherId: this.item.teacherId }
          : { ...this.emptyForm(), teacherId: this.presetTeacherId }
        this.$nextTick(() => {
          this.errors = {}
        })
      }
    }
  },
  methods: {
    emptyForm() {
      return { title: '', description: '', teacherId: null }
    },
    validate() {
      const errors = {}
      errors.title = required(this.form.title, 'Вкажіть назву курсу') || maxLength(this.form.title, 255)
      errors.teacherId = this.form.teacherId ? '' : 'Оберіть викладача'
      errors.description = maxLength(this.form.description, 1000)
      Object.keys(errors).forEach(key => !errors[key] && delete errors[key])
      this.errors = errors
      return Object.keys(errors).length === 0
    },
    submit() {
      if (this.validate()) {
        this.$emit('submit', { ...this.form, description: this.form.description || null })
      }
    }
  }
}
</script>
