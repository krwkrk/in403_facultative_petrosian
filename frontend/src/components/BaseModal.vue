<template>
  <Teleport to="body">
    <div v-if="show">
      <div class="modal d-block" tabindex="-1" role="dialog" aria-modal="true" @mousedown.self="close">
        <div class="modal-dialog modal-dialog-centered" :class="size ? `modal-${size}` : ''">
          <div class="modal-content border-0 shadow">
            <div class="modal-header">
              <h5 class="modal-title">{{ title }}</h5>
              <button type="button" class="btn-close" aria-label="Закрити" @click="close"></button>
            </div>
            <div class="modal-body">
              <slot />
            </div>
            <div v-if="$slots.footer" class="modal-footer">
              <slot name="footer" />
            </div>
          </div>
        </div>
      </div>
      <div class="modal-backdrop fade show"></div>
    </div>
  </Teleport>
</template>

<script>
export default {
  name: 'BaseModal',
  props: {
    show: { type: Boolean, default: false },
    title: { type: String, required: true },
    size: { type: String, default: '' },
    persistent: { type: Boolean, default: false }
  },
  emits: ['close'],
  watch: {
    show(value) {
      document.body.classList.toggle('modal-open', value)
    }
  },
  mounted() {
    document.addEventListener('keydown', this.onKey)
  },
  beforeUnmount() {
    document.removeEventListener('keydown', this.onKey)
    document.body.classList.remove('modal-open')
  },
  methods: {
    close() {
      if (!this.persistent) {
        this.$emit('close')
      }
    },
    onKey(event) {
      if (this.show && event.key === 'Escape') {
        this.close()
      }
    }
  }
}
</script>
