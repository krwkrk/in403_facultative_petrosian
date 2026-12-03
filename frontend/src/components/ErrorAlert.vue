<template>
  <div class="alert alert-danger d-flex align-items-center justify-content-between gap-3" role="alert">
    <span><i class="bi bi-exclamation-octagon me-2"></i>{{ message }}</span>
    <button v-if="retry" type="button" class="btn btn-sm btn-outline-danger" @click="$emit('retry')">
      Повторити
    </button>
  </div>
</template>

<script>
export default {
  name: 'ErrorAlert',
  props: {
    message: { type: String, required: true },
    retry: { type: Boolean, default: true }
  },
  emits: ['retry']
}
</script>
