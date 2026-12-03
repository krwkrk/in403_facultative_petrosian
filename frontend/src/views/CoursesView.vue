<template>
  <div>
    <PageHeader title="Курси" icon="bi-journal-bookmark"
                subtitle="Факультативні курси та закріплені за ними викладачі">
      <button v-if="isAdmin" type="button" class="btn btn-primary" @click="openCreate">
        <i class="bi bi-plus-lg me-1"></i>Новий курс
      </button>
    </PageHeader>

    <ErrorAlert v-if="loadError" :message="loadError" @retry="load" />

    <div class="card-panel">
      <div class="p-3 border-bottom d-flex flex-column flex-md-row gap-2 justify-content-between">
        <div class="input-group search-box">
          <span class="input-group-text bg-white"><i class="bi bi-search"></i></span>
          <input v-model.trim="search" class="form-control" placeholder="Пошук за назвою або викладачем">
        </div>
        <span class="align-self-md-center text-secondary small">Усього курсів: {{ items.length }}</span>
      </div>
      <LoadingState v-if="loading" />
      <EmptyState v-else-if="items.length === 0" icon="bi-journal-x" title="Курсів ще немає"
                  :text="isAdmin ? 'Створіть перший факультативний курс.' : 'Курси з’являться після їх додавання адміністратором.'">
        <button v-if="isAdmin" type="button" class="btn btn-primary" @click="openCreate">Створити курс</button>
      </EmptyState>
      <EmptyState v-else-if="filtered.length === 0" icon="bi-search" title="Нічого не знайдено"
                  text="Змініть умови пошуку." />
      <div v-else class="table-responsive">
        <table class="table table-fac">
          <thead>
            <tr>
              <th>№</th>
              <th>Назва курсу</th>
              <th class="d-none d-md-table-cell">Опис</th>
              <th>Викладач</th>
              <th class="text-end">Дії</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="course in filtered" :key="course.id">
              <td class="text-secondary">{{ course.id }}</td>
              <td class="fw-semibold">
                <RouterLink :to="{ name: 'course-detail', params: { id: course.id } }">{{ course.title }}</RouterLink>
              </td>
              <td class="d-none d-md-table-cell text-secondary small"><span class="text-clamp">{{ course.description || '—' }}</span></td>
              <td>
                <RouterLink v-if="teacherOf(course)" :to="{ name: 'teacher-detail', params: { id: course.teacherId } }">
                  {{ teacherName(course) }}
                </RouterLink>
                <span v-else class="text-secondary">—</span>
              </td>
              <td class="text-end text-nowrap">
                <RouterLink class="btn btn-sm btn-outline-primary me-1" title="Переглянути"
                            :to="{ name: 'course-detail', params: { id: course.id } }"><i class="bi bi-eye"></i></RouterLink>
                <template v-if="isAdmin">
                  <button type="button" class="btn btn-sm btn-outline-secondary me-1" title="Редагувати"
                          @click="openEdit(course)"><i class="bi bi-pencil"></i></button>
                  <button type="button" class="btn btn-sm btn-outline-danger" title="Видалити"
                          @click="askDelete(course)"><i class="bi bi-trash"></i></button>
                </template>
              </td>
            </tr>
          </tbody>
        </table>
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
import PageHeader from '@/components/PageHeader.vue'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import ErrorAlert from '@/components/ErrorAlert.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'
import CourseForm from '@/components/forms/CourseForm.vue'
import crudPage, { TEXTS } from '@/mixins/crudPage'

export default {
  name: 'CoursesView',
  components: { PageHeader, LoadingState, EmptyState, ErrorAlert, ConfirmDialog, CourseForm },
  mixins: [crudPage('courses', TEXTS.courses)],
  data() {
    return { search: '', relatedModules: ['teachers'] }
  },
  computed: {
    teachers() {
      return this.$store.getters['teachers/items']
    },
    filtered() {
      const query = this.search.toLowerCase()
      if (!query) {
        return this.items
      }
      return this.items.filter(course =>
        course.title.toLowerCase().includes(query) || this.teacherName(course).toLowerCase().includes(query))
    }
  },
  created() {
    this.load()
  },
  methods: {
    teacherOf(course) {
      return this.$store.getters['teachers/byId'](course.teacherId)
    },
    teacherName(course) {
      const teacher = this.teacherOf(course)
      return teacher ? `${teacher.lastName} ${teacher.firstName}` : ''
    }
  }
}
</script>

<style scoped>
.search-box {
  max-width: 420px;
}
</style>
