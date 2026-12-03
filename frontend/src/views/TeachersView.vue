<template>
  <div>
    <PageHeader title="Викладачі" icon="bi-person-badge" subtitle="Викладачі, які ведуть факультативні курси">
      <button v-if="isAdmin" type="button" class="btn btn-primary" @click="openCreate">
        <i class="bi bi-plus-lg me-1"></i>Новий викладач
      </button>
    </PageHeader>

    <ErrorAlert v-if="loadError" :message="loadError" @retry="load" />

    <div class="card-panel">
      <LoadingState v-if="loading" />
      <EmptyState v-else-if="items.length === 0" icon="bi-person-x" title="Викладачів ще немає"
                  :text="isAdmin ? 'Додайте викладача, щоб закріплювати за ним курси.' : 'Список поповнює адміністратор.'">
        <button v-if="isAdmin" type="button" class="btn btn-primary" @click="openCreate">Додати викладача</button>
      </EmptyState>
      <div v-else class="table-responsive">
        <table class="table table-fac">
          <thead>
            <tr>
              <th>Викладач</th>
              <th class="d-none d-md-table-cell">Кафедра</th>
              <th class="text-center">Курсів</th>
              <th class="text-end">Дії</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="teacher in items" :key="teacher.id">
              <td>
                <div class="d-flex align-items-center gap-2">
                  <span class="avatar">{{ teacher.lastName[0] }}{{ teacher.firstName[0] }}</span>
                  <RouterLink class="fw-semibold" :to="{ name: 'teacher-detail', params: { id: teacher.id } }">
                    {{ teacher.lastName }} {{ teacher.firstName }}
                  </RouterLink>
                </div>
              </td>
              <td class="d-none d-md-table-cell text-secondary">{{ teacher.department || '—' }}</td>
              <td class="text-center"><span class="badge rounded-pill text-bg-light border">{{ courseCount(teacher) }}</span></td>
              <td class="text-end text-nowrap">
                <RouterLink class="btn btn-sm btn-outline-primary me-1" title="Переглянути"
                            :to="{ name: 'teacher-detail', params: { id: teacher.id } }"><i class="bi bi-eye"></i></RouterLink>
                <template v-if="isAdmin">
                  <button type="button" class="btn btn-sm btn-outline-secondary me-1" title="Редагувати"
                          @click="openEdit(teacher)"><i class="bi bi-pencil"></i></button>
                  <button type="button" class="btn btn-sm btn-outline-danger" title="Видалити"
                          @click="askDelete(teacher)"><i class="bi bi-trash"></i></button>
                </template>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <TeacherForm :show="formShow" :item="formItem" :busy="formBusy" :server-error="formError"
                 @submit="saveItem" @close="closeForm" />
    <ConfirmDialog :show="!!deleteItem" :busy="deleteBusy"
                   :message="deleteItem ? `Видалити викладача ${deleteItem.lastName} ${deleteItem.firstName}?` : ''"
                   @confirm="confirmDelete" @cancel="deleteItem = null" />
  </div>
</template>

<script>
import PageHeader from '@/components/PageHeader.vue'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import ErrorAlert from '@/components/ErrorAlert.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'
import TeacherForm from '@/components/forms/TeacherForm.vue'
import crudPage, { TEXTS } from '@/mixins/crudPage'

export default {
  name: 'TeachersView',
  components: { PageHeader, LoadingState, EmptyState, ErrorAlert, ConfirmDialog, TeacherForm },
  mixins: [crudPage('teachers', TEXTS.teachers)],
  data() {
    return { relatedModules: ['courses'] }
  },
  created() {
    this.load()
  },
  methods: {
    courseCount(teacher) {
      return this.$store.getters['courses/items'].filter(course => course.teacherId === teacher.id).length
    }
  }
}
</script>
