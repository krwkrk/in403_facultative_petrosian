<template>
  <div>
    <nav aria-label="breadcrumb" class="mb-3">
      <ol class="breadcrumb">
        <li class="breadcrumb-item"><RouterLink :to="{ name: 'students' }">Студенти</RouterLink></li>
        <li class="breadcrumb-item active" aria-current="page">{{ student ? fullName : 'Студент' }}</li>
      </ol>
    </nav>

    <LoadingState v-if="pending" />
    <ErrorAlert v-else-if="error" :message="error" @retry="fetch" />
    <div v-else-if="!student" class="card-panel">
      <EmptyState icon="bi-person-x" title="Студента не знайдено" text="Можливо, запис було видалено.">
        <RouterLink class="btn btn-primary" :to="{ name: 'students' }">До списку студентів</RouterLink>
      </EmptyState>
    </div>
    <div v-else class="card-panel p-4 student-card">
      <div class="d-flex flex-column flex-md-row align-items-md-center gap-4">
        <span class="avatar avatar-lg">{{ student.lastName[0] }}{{ student.firstName[0] }}</span>
        <div class="flex-grow-1">
          <h1 class="h4 fw-bold text-primary mb-1">{{ fullName }}</h1>
          <span class="badge text-bg-light border">Студент № {{ student.id }}</span>
        </div>
        <div v-if="isAdmin" class="d-flex gap-2 flex-shrink-0">
          <button type="button" class="btn btn-outline-secondary text-nowrap" @click="openEdit(student)">
            <i class="bi bi-pencil me-1"></i>Редагувати
          </button>
          <button type="button" class="btn btn-outline-danger text-nowrap" @click="askDelete(student)">
            <i class="bi bi-trash me-1"></i>Видалити
          </button>
        </div>
      </div>
      <hr class="my-4">
      <div class="row g-4">
        <div class="col-md-3">
          <div class="detail-label">Прізвище</div>
          <div class="fs-5">{{ student.lastName }}</div>
        </div>
        <div class="col-md-3">
          <div class="detail-label">Ім'я</div>
          <div class="fs-5">{{ student.firstName }}</div>
        </div>
        <div class="col-md-6">
          <div class="detail-label">Електронна пошта</div>
          <a class="fs-5" :href="`mailto:${student.email}`">{{ student.email }}</a>
        </div>
      </div>
    </div>

    <StudentForm :show="formShow" :item="formItem" :busy="formBusy" :server-error="formError"
                 @submit="saveItem" @close="closeForm" />
    <ConfirmDialog :show="!!deleteItem" :busy="deleteBusy"
                   :message="deleteItem ? `Видалити студента ${fullName}?` : ''"
                   @confirm="confirmDelete" @cancel="deleteItem = null" />
  </div>
</template>

<script>
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import ErrorAlert from '@/components/ErrorAlert.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'
import StudentForm from '@/components/forms/StudentForm.vue'
import crudPage, { TEXTS } from '@/mixins/crudPage'
import { errorMessage } from '@/api/http-common'

export default {
  name: 'StudentDetailView',
  components: { LoadingState, EmptyState, ErrorAlert, ConfirmDialog, StudentForm },
  mixins: [crudPage('students', TEXTS.students)],
  props: { id: { type: String, required: true } },
  data() {
    return { pending: true, error: '', student: null }
  },
  computed: {
    fullName() {
      return this.student ? `${this.student.lastName} ${this.student.firstName}` : ''
    }
  },
  watch: {
    id: 'fetch'
  },
  created() {
    this.fetch()
  },
  methods: {
    async fetch() {
      this.pending = true
      this.error = ''
      try {
        this.student = await this.$store.dispatch('students/fetchOne', this.id)
      } catch (error) {
        this.error = errorMessage(error, 'Не вдалося завантажити дані студента.')
      } finally {
        this.pending = false
      }
    },
    afterSave(saved) {
      this.student = saved
    },
    afterDelete() {
      this.$router.push({ name: 'students' })
    }
  }
}
</script>

<style scoped>
.student-card {
  max-width: 880px;
}
</style>
