<template>
  <div class="card-panel">
    <EmptyState icon="bi-signpost-split" title="Сторінку не знайдено"
                text="Адреса може бути помилковою, або сторінку було переміщено.">
      <RouterLink class="btn btn-primary" :to="{ name: 'home' }">На головну</RouterLink>
    </EmptyState>
  </div>
</template>

<script>
import EmptyState from '@/components/EmptyState.vue'

export default {
  name: 'NotFoundView',
  components: { EmptyState }
}
</script>
