<template>
  <div>
    <nav aria-label="breadcrumb" class="mb-3">
      <ol class="breadcrumb">
        <li class="breadcrumb-item"><RouterLink :to="{ name: 'courses' }">Курси</RouterLink></li>
        <li class="breadcrumb-item active" aria-current="page">{{ course ? course.title : 'Курс' }}</li>
      </ol>
    </nav>

    <LoadingState v-if="pending" />
    <ErrorAlert v-else-if="error" :message="error" @retry="fetch" />
    <div v-else-if="!course" class="card-panel">
      <EmptyState icon="bi-journal-x" title="Курс не знайдено" text="Можливо, його було видалено.">
        <RouterLink class="btn btn-primary" :to="{ name: 'courses' }">До списку курсів</RouterLink>
      </EmptyState>
    </div>
    <div v-else class="row g-4">
      <div class="col-lg-8">
        <div class="card-panel p-4 h-100">
          <div class="d-flex justify-content-between align-items-start gap-3 mb-3">
            <div>
              <span class="badge text-bg-light border mb-2">Курс № {{ course.id }}</span>
              <h1 class="h3 text-primary fw-bold mb-0">{{ course.title }}</h1>
            </div>
            <div v-if="isAdmin" class="d-flex gap-2 flex-shrink-0">
              <button type="button" class="btn btn-outline-secondary text-nowrap" @click="openEdit(course)">
                <i class="bi bi-pencil me-1"></i>Редагувати
              </button>
              <button type="button" class="btn btn-outline-danger text-nowrap" @click="askDelete(course)">
                <i class="bi bi-trash me-1"></i>Видалити
              </button>
            </div>
          </div>
          <div class="detail-label">Опис курсу</div>
          <p class="mb-0 description">{{ course.description || 'Опис курсу ще не додано.' }}</p>
        </div>
      </div>
      <div class="col-lg-4">
        <div class="card-panel p-4 h-100">
          <div class="detail-label mb-3">Викладач курсу</div>
          <div v-if="teacher" class="d-flex align-items-center gap-3">
            <span class="avatar avatar-lg">{{ teacher.lastName[0] }}{{ teacher.firstName[0] }}</span>
            <div>
              <RouterLink class="fw-semibold fs-5" :to="{ name: 'teacher-detail', params: { id: teacher.id } }">
                {{ teacher.lastName }} {{ teacher.firstName }}
              </RouterLink>
              <div class="text-secondary">{{ teacher.department || 'Кафедру не вказано' }}</div>
            </div>
          </div>
          <p v-else class="text-secondary mb-0">Інформація про викладача недоступна.</p>
        </div>
      </div>
    </div>

    <CourseForm :show="formShow" :item="formItem" :teachers="teachers" :busy="formBusy" :server-error="formError"
                @submit="saveItem" @close="closeForm" />
    <ConfirmDialog :show="!!deleteItem" :busy="deleteBusy"
                   :message="deleteItem ? `Видалити курс «${deleteItem.title}»?` : ''"
                   @confirm="confirmDelete" @cancel="deleteItem = null" />
  </div>
</template>

<script>
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import ErrorAlert from '@/components/ErrorAlert.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'
import CourseForm from '@/components/forms/CourseForm.vue'
import crudPage, { TEXTS } from '@/mixins/crudPage'
import { errorMessage } from '@/api/http-common'

export default {
  name: 'CourseDetailView',
  components: { LoadingState, EmptyState, ErrorAlert, ConfirmDialog, CourseForm },
  mixins: [crudPage('courses', TEXTS.courses)],
  props: { id: { type: String, required: true } },
  data() {
    return { pending: true, error: '', course: null }
  },
  computed: {
    teachers() {
      return this.$store.getters['teachers/items']
    },
    teacher() {
      return this.course ? this.$store.getters['teachers/byId'](this.course.teacherId) : null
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
        const [course] = await Promise.all([
          this.$store.dispatch('courses/fetchOne', this.id),
          this.$store.dispatch('teachers/fetchAll', { force: true })
        ])
        this.course = course
      } catch (error) {
        this.error = errorMessage(error, 'Не вдалося завантажити курс.')
      } finally {
        this.pending = false
      }
    },
    afterSave(saved) {
      this.course = saved
    },
    afterDelete() {
      this.$router.push({ name: 'courses' })
    }
  }
}
</script>

<style scoped>
.description {
  white-space: pre-line;
  line-height: 1.6;
}
</style>
