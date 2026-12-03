import axios from 'axios'

const http = axios.create({
  baseURL: '/api',
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
    'X-Requested-With': 'XMLHttpRequest'
  }
})

export function setupInterceptors(store, router) {
  http.interceptors.response.use(
    response => response,
    error => {
      const status = error.response && error.response.status
      const url = (error.config && error.config.url) || ''
      const authRequest = ['/me', '/login', '/logout', '/registration'].includes(url)
      if (status === 401 && !authRequest) {
        store.commit('auth/CLEAR_USER')
        const current = router.currentRoute.value
        if (current.name !== 'login') {
          store.dispatch('notifications/show', {
            type: 'warning',
            text: 'Сеанс завершено. Увійдіть до системи повторно.'
          })
          router.push({ name: 'login', query: { redirect: current.fullPath } })
        }
      }
      return Promise.reject(error)
    }
  )
}

export function errorMessage(error, fallback = 'Не вдалося виконати операцію.') {
  if (!error.response) {
    return 'Сервер недоступний. Перевірте, чи запущено серверну частину.'
  }
  const { status, data } = error.response
  if (status === 403) {
    return 'Недостатньо прав для виконання цієї дії.'
  }
  if (status === 401) {
    return 'Необхідно увійти до системи.'
  }
  if (status === 409) {
    return (data && data.message) || 'Операція порушує цілісність даних.'
  }
  if (typeof data === 'string' && data.length > 0 && data.length < 200) {
    return data
  }
  return fallback
}

export default http
