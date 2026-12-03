<template>
  <footer class="app-footer">
    <div class="container d-flex flex-column flex-md-row justify-content-between gap-1">
      <span>Система «Факультатив» — облік курсів, викладачів і студентів</span>
      <span>Spring WebFlux · PostgreSQL · Vue.js</span>
    </div>
  </footer>
</template>

<script>
export default {
  name: 'AppFooter'
}
</script>

<style scoped>
.app-footer {
  flex-shrink: 0;
  border-top: 1px solid var(--fac-border);
  background: #fff;
  color: var(--fac-text-muted);
  font-size: 0.85rem;
  padding: 0.9rem 0;
}
</style>
