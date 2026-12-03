<template>
  <BaseModal :show="show" :title="title" :persistent="busy" @close="$emit('cancel')">
    <div class="d-flex gap-3">
      <i class="bi bi-exclamation-triangle-fill text-danger fs-3"></i>
      <div>
        <p class="mb-1">{{ message }}</p>
        <p class="text-secondary small mb-0">Цю дію неможливо скасувати.</p>
      </div>
    </div>
    <template #footer>
      <button type="button" class="btn btn-outline-secondary" :disabled="busy" @click="$emit('cancel')">
        Скасувати
      </button>
      <button type="button" class="btn btn-danger" :disabled="busy" @click="$emit('confirm')">
        <span v-if="busy" class="spinner-border spinner-border-sm me-1"></span>
        {{ confirmText }}
      </button>
    </template>
  </BaseModal>
</template>

<script>
import BaseModal from './BaseModal.vue'

export default {
  name: 'ConfirmDialog',
  components: { BaseModal },
  props: {
    show: { type: Boolean, default: false },
    title: { type: String, default: 'Підтвердження видалення' },
    message: { type: String, required: true },
    confirmText: { type: String, default: 'Видалити' },
    busy: { type: Boolean, default: false }
  },
  emits: ['confirm', 'cancel']
}
</script>
