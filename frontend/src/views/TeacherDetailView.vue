<template>
  <div>
    <nav aria-label="breadcrumb" class="mb-3">
      <ol class="breadcrumb">
        <li class="breadcrumb-item"><RouterLink :to="{ name: 'teachers' }">Викладачі</RouterLink></li>
        <li class="breadcrumb-item active" aria-current="page">{{ teacher ? fullName : 'Викладач' }}</li>
      </ol>
    </nav>

    <LoadingState v-if="pending" />
    <ErrorAlert v-else-if="error" :message="error" @retry="fetch" />
    <div v-else-if="!teacher" class="card-panel">
      <EmptyState icon="bi-person-x" title="Викладача не знайдено" text="Можливо, запис було видалено.">
        <RouterLink class="btn btn-primary" :to="{ name: 'teachers' }">До списку викладачів</RouterLink>
      </EmptyState>
    </div>
    <div v-else class="row g-4">
      <div class="col-lg-4">
        <div class="card-panel p-4 text-center h-100">
          <span class="avatar avatar-lg mb-3">{{ teacher.lastName[0] }}{{ teacher.firstName[0] }}</span>
          <h1 class="h4 fw-bold text-primary mb-1">{{ fullName }}</h1>
          <p class="text-secondary mb-3">{{ teacher.department || 'Кафедру не вказано' }}</p>
          <div class="d-flex justify-content-center gap-4 mb-3">
            <div>
              <div class="fs-3 fw-bold text-primary">{{ courses.length }}</div>
              <div class="detail-label">курсів</div>
            </div>
          </div>
          <div v-if="isAdmin" class="d-flex justify-content-center gap-2 flex-shrink-0">
            <button type="button" class="btn btn-outline-secondary text-nowrap" @click="openEdit(teacher)">
              <i class="bi bi-pencil me-1"></i>Редагувати
            </button>
            <button type="button" class="btn btn-outline-danger text-nowrap" @click="askDelete(teacher)">
              <i class="bi bi-trash me-1"></i>Видалити
            </button>
          </div>
        </div>
      </div>
      <div class="col-lg-8">
        <div class="card-panel h-100">
          <div class="p-3 border-bottom d-flex justify-content-between align-items-center">
            <h2 class="h5 mb-0">Закріплені курси</h2>
            <button v-if="isAdmin" type="button" class="btn btn-sm btn-primary" @click="courseFormShow = true">
              <i class="bi bi-plus-lg me-1"></i>Додати курс
            </button>
          </div>
          <EmptyState v-if="courses.length === 0" icon="bi-journal" title="Курсів немає"
                      text="За викладачем ще не закріплено жодного курсу." />
          <ul v-else class="list-group list-group-flush">
            <li v-for="course in courses" :key="course.id" class="list-group-item px-3 py-3">
              <RouterLink class="fw-semibold" :to="{ name: 'course-detail', params: { id: course.id } }">
                {{ course.title }}
              </RouterLink>
              <div class="text-secondary small text-clamp">{{ course.description || 'Без опису' }}</div>
            </li>
          </ul>
        </div>
      </div>
    </div>

    <TeacherForm :show="formShow" :item="formItem" :busy="formBusy" :server-error="formError"
                 @submit="saveItem" @close="closeForm" />
    <CourseForm :show="courseFormShow" :teachers="teachersList" :preset-teacher-id="teacher ? teacher.id : null"
                :busy="courseBusy" :server-error="courseError" @submit="createCourse" @close="courseFormShow = false" />
    <ConfirmDialog :show="!!deleteItem" :busy="deleteBusy"
                   :message="deleteItem ? `Видалити викладача ${fullName}?` : ''"
                   @confirm="confirmDelete" @cancel="deleteItem = null" />
  </div>
</template>

<script>
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import ErrorAlert from '@/components/ErrorAlert.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'
import TeacherForm from '@/components/forms/TeacherForm.vue'
import CourseForm from '@/components/forms/CourseForm.vue'
import crudPage, { TEXTS } from '@/mixins/crudPage'
import { errorMessage } from '@/api/http-common'

export default {
  name: 'TeacherDetailView',
  components: { LoadingState, EmptyState, ErrorAlert, ConfirmDialog, TeacherForm, CourseForm },
  mixins: [crudPage('teachers', TEXTS.teachers)],
  props: { id: { type: String, required: true } },
  data() {
    return { pending: true, error: '', teacher: null, courseFormShow: false, courseBusy: false, courseError: '' }
  },
  computed: {
    fullName() {
      return this.teacher ? `${this.teacher.lastName} ${this.teacher.firstName}` : ''
    },
    teachersList() {
      return this.$store.getters['teachers/items']
    },
    courses() {
      return this.teacher
        ? this.$store.getters['courses/items'].filter(course => course.teacherId === this.teacher.id)
        : []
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
        const [teacher] = await Promise.all([
          this.$store.dispatch('teachers/fetchOne', this.id),
          this.$store.dispatch('courses/fetchAll', { force: true }),
          this.$store.dispatch('teachers/fetchAll')
        ])
        this.teacher = teacher
      } catch (error) {
        this.error = errorMessage(error, 'Не вдалося завантажити дані викладача.')
      } finally {
        this.pending = false
      }
    },
    async createCourse(payload) {
      this.courseBusy = true
      this.courseError = ''
      try {
        await this.$store.dispatch('courses/create', payload)
        this.$store.dispatch('notifications/success', TEXTS.courses.created)
        this.courseFormShow = false
      } catch (error) {
        this.courseError = errorMessage(error, TEXTS.courses.saveError)
      } finally {
        this.courseBusy = false
      }
    },
    afterSave(saved) {
      this.teacher = saved
    },
    afterDelete() {
      this.$router.push({ name: 'teachers' })
    }
  }
}
</script>
