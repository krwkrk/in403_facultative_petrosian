import { mapGetters } from 'vuex'
import { errorMessage } from '@/api/http-common'

export default function crudPage(module, texts) {
  return {
    data() {
      return {
        loadError: '',
        formShow: false,
        formItem: null,
        formBusy: false,
        formError: '',
        deleteItem: null,
        deleteBusy: false
      }
    },
    computed: {
      ...mapGetters('auth', ['isAdmin']),
      items() {
        return this.$store.getters[`${module}/items`]
      },
      loading() {
        return this.$store.state[module].loading && !this.$store.state[module].loaded
      }
    },
    methods: {
      async loadModule(name, force) {
        await this.$store.dispatch(`${name}/fetchAll`, { force })
      },
      async load(force = true) {
        this.loadError = ''
        try {
          await Promise.all([module, ...(this.relatedModules || [])].map(name => this.loadModule(name, force)))
        } catch (error) {
          this.loadError = errorMessage(error, texts.loadError)
        }
      },
      openCreate() {
        this.formItem = null
        this.formError = ''
        this.formShow = true
      },
      openEdit(item) {
        this.formItem = item
        this.formError = ''
        this.formShow = true
      },
      closeForm() {
        if (!this.formBusy) {
          this.formShow = false
        }
      },
      async saveItem(payload) {
        this.formBusy = true
        this.formError = ''
        try {
          const saved = this.formItem
            ? await this.$store.dispatch(`${module}/update`, { id: this.formItem.id, payload })
            : await this.$store.dispatch(`${module}/create`, payload)
          this.$store.dispatch('notifications/success', this.formItem ? texts.updated : texts.created)
          this.formShow = false
          if (this.afterSave) {
            this.afterSave(saved)
          }
        } catch (error) {
          this.formError = error.response && error.response.status === 409
            ? texts.conflictSave
            : errorMessage(error, error.message || texts.saveError)
        } finally {
          this.formBusy = false
        }
      },
      askDelete(item) {
        this.deleteItem = item
      },
      async confirmDelete() {
        this.deleteBusy = true
        try {
          await this.$store.dispatch(`${module}/remove`, this.deleteItem.id)
          this.$store.dispatch('notifications/success', texts.deleted)
          const removed = this.deleteItem
          this.deleteItem = null
          if (this.afterDelete) {
            this.afterDelete(removed)
          }
        } catch (error) {
          const message = error.response && error.response.status === 409
            ? texts.conflictDelete
            : errorMessage(error, texts.deleteError)
          this.$store.dispatch('notifications/error', message)
          this.deleteItem = null
        } finally {
          this.deleteBusy = false
        }
      }
    }
  }
}

export const TEXTS = {
  teachers: {
    loadError: 'Не вдалося завантажити список викладачів.',
    created: 'Викладача додано.',
    updated: 'Дані викладача оновлено.',
    deleted: 'Викладача видалено.',
    saveError: 'Не вдалося зберегти дані викладача.',
    deleteError: 'Не вдалося видалити викладача.',
    conflictSave: 'Дані викладача не відповідають обмеженням бази даних.',
    conflictDelete: 'Неможливо видалити викладача, за яким закріплені курси. Спочатку змініть або видаліть ці курси.'
  },
  students: {
    loadError: 'Не вдалося завантажити список студентів.',
    created: 'Студента додано.',
    updated: 'Дані студента оновлено.',
    deleted: 'Студента видалено.',
    saveError: 'Не вдалося зберегти дані студента.',
    deleteError: 'Не вдалося видалити студента.',
    conflictSave: 'Студент із такою електронною поштою вже існує.',
    conflictDelete: 'Неможливо видалити студента, який має записи на курси.'
  },
  courses: {
    loadError: 'Не вдалося завантажити список курсів.',
    created: 'Курс створено.',
    updated: 'Курс оновлено.',
    deleted: 'Курс видалено.',
    saveError: 'Не вдалося зберегти курс.',
    deleteError: 'Не вдалося видалити курс.',
    conflictSave: 'Дані курсу не відповідають обмеженням бази даних (перевірте викладача).',
    conflictDelete: 'Неможливо видалити курс, на який записані студенти.'
  }
}
