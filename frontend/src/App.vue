<template>
  <AppNavbar />
  <main class="app-main">
    <div class="container">
      <RouterView />
    </div>
  </main>
  <AppFooter />
  <ToastList />
</template>

<script>
import AppNavbar from '@/components/AppNavbar.vue'
import AppFooter from '@/components/AppFooter.vue'
import ToastList from '@/components/ToastList.vue'

export default {
  name: 'App',
  components: { AppNavbar, AppFooter, ToastList }
}
</script>
