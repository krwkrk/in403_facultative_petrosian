<template>
  <div class="text-center py-5 px-3">
    <i :class="['bi', icon, 'display-6', 'text-secondary']"></i>
    <h2 class="h5 mt-3">{{ title }}</h2>
    <p class="text-secondary mb-3">{{ text }}</p>
    <slot />
  </div>
</template>

<script>
export default {
  name: 'EmptyState',
  props: {
    icon: { type: String, default: 'bi-inbox' },
    title: { type: String, required: true },
    text: { type: String, default: '' }
  }
}
</script>
