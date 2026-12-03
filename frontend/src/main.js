import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import { setupInterceptors } from './api/http-common'

import 'bootstrap/dist/css/bootstrap.min.css'
import 'bootstrap-icons/font/bootstrap-icons.css'
import './assets/styles/main.css'

setupInterceptors(store, router)

createApp(App)
  .use(store)
  .use(router)
  .mount('#app')
