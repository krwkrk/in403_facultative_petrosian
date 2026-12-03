<template>
  <div class="page-header d-flex flex-column flex-md-row align-items-md-end justify-content-between gap-3 mb-4">
    <div>
      <h1><i v-if="icon" :class="['bi', icon, 'me-2']"></i>{{ title }}</h1>
      <p v-if="subtitle">{{ subtitle }}</p>
    </div>
    <div class="d-flex flex-wrap gap-2">
      <slot />
    </div>
  </div>
</template>

<script>
export default {
  name: 'PageHeader',
  props: {
    title: { type: String, required: true },
    subtitle: { type: String, default: '' },
    icon: { type: String, default: '' }
  }
}
</script>
