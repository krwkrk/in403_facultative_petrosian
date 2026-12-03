<template>
  <div>
    <PageHeader title="Студенти" icon="bi-mortarboard" subtitle="Студенти, зареєстровані в системі факультативів">
      <button v-if="isAdmin" type="button" class="btn btn-primary" @click="openCreate">
        <i class="bi bi-plus-lg me-1"></i>Новий студент
      </button>
    </PageHeader>

    <ErrorAlert v-if="loadError" :message="loadError" @retry="load" />

    <div class="card-panel">
      <div class="p-3 border-bottom d-flex flex-column flex-md-row gap-2 justify-content-between">
        <div class="input-group search-box">
          <span class="input-group-text bg-white"><i class="bi bi-search"></i></span>
          <input v-model.trim="search" class="form-control" placeholder="Пошук за прізвищем, ім'ям або поштою">
        </div>
        <span class="align-self-md-center text-secondary small">Усього студентів: {{ items.length }}</span>
      </div>
      <LoadingState v-if="loading" />
      <EmptyState v-else-if="items.length === 0" icon="bi-people" title="Студентів ще немає"
                  :text="isAdmin ? 'Додайте першого студента.' : 'Список поповнює адміністратор.'">
        <button v-if="isAdmin" type="button" class="btn btn-primary" @click="openCreate">Додати студента</button>
      </EmptyState>
      <EmptyState v-else-if="filtered.length === 0" icon="bi-search" title="Нічого не знайдено"
                  text="Змініть умови пошуку." />
      <div v-else class="table-responsive">
        <table class="table table-fac">
          <thead>
            <tr>
              <th>Студент</th>
              <th>Електронна пошта</th>
              <th class="text-end">Дії</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="student in filtered" :key="student.id">
              <td>
                <div class="d-flex align-items-center gap-2">
                  <span class="avatar">{{ student.lastName[0] }}{{ student.firstName[0] }}</span>
                  <RouterLink class="fw-semibold" :to="{ name: 'student-detail', params: { id: student.id } }">
                    {{ student.lastName }} {{ student.firstName }}
                  </RouterLink>
                </div>
              </td>
              <td><a :href="`mailto:${student.email}`" class="text-secondary">{{ student.email }}</a></td>
              <td class="text-end text-nowrap">
                <RouterLink class="btn btn-sm btn-outline-primary me-1" title="Переглянути"
                            :to="{ name: 'student-detail', params: { id: student.id } }"><i class="bi bi-eye"></i></RouterLink>
                <template v-if="isAdmin">
                  <button type="button" class="btn btn-sm btn-outline-secondary me-1" title="Редагувати"
                          @click="openEdit(student)"><i class="bi bi-pencil"></i></button>
                  <button type="button" class="btn btn-sm btn-outline-danger" title="Видалити"
                          @click="askDelete(student)"><i class="bi bi-trash"></i></button>
                </template>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <StudentForm :show="formShow" :item="formItem" :busy="formBusy" :server-error="formError"
                 @submit="saveItem" @close="closeForm" />
    <ConfirmDialog :show="!!deleteItem" :busy="deleteBusy"
                   :message="deleteItem ? `Видалити студента ${deleteItem.lastName} ${deleteItem.firstName}?` : ''"
                   @confirm="confirmDelete" @cancel="deleteItem = null" />
  </div>
</template>

<script>
import PageHeader from '@/components/PageHeader.vue'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import ErrorAlert from '@/components/ErrorAlert.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'
import StudentForm from '@/components/forms/StudentForm.vue'
import crudPage, { TEXTS } from '@/mixins/crudPage'

export default {
  name: 'StudentsView',
  components: { PageHeader, LoadingState, EmptyState, ErrorAlert, ConfirmDialog, StudentForm },
  mixins: [crudPage('students', TEXTS.students)],
  data() {
    return { search: '' }
  },
  computed: {
    filtered() {
      const query = this.search.toLowerCase()
      if (!query) {
        return this.items
      }
      return this.items.filter(student =>
        `${student.lastName} ${student.firstName} ${student.email}`.toLowerCase().includes(query))
    }
  },
  created() {
    this.load()
  }
}
</script>

<style scoped>
.search-box {
  max-width: 420px;
}
</style>
