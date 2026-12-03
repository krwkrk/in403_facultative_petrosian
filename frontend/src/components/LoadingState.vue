<template>
  <div class="text-center py-5 text-secondary">
    <div class="spinner-border text-primary mb-3" role="status"></div>
    <div>{{ text }}</div>
  </div>
</template>

<script>
export default {
  name: 'LoadingState',
  props: {
    text: { type: String, default: 'Завантаження даних…' }
  }
}
</script>
