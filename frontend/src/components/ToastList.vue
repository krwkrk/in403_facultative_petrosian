<template>
  <div class="toast-stack" aria-live="polite">
    <div v-for="item in items" :key="item.id"
         class="alert d-flex align-items-start gap-2 shadow-sm mb-2" :class="`alert-${item.type}`" role="alert">
      <i :class="['bi', icon(item.type), 'fs-5']"></i>
      <div class="flex-grow-1">{{ item.text }}</div>
      <button type="button" class="btn-close" aria-label="Закрити" @click="close(item.id)"></button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ToastList',
  computed: {
    items() {
      return this.$store.state.notifications.items
    }
  },
  methods: {
    icon(type) {
      return {
        success: 'bi-check-circle-fill',
        danger: 'bi-x-octagon-fill',
        warning: 'bi-exclamation-triangle-fill'
      }[type] || 'bi-info-circle-fill'
    },
    close(id) {
      this.$store.commit('notifications/REMOVE', id)
    }
  }
}
</script>
