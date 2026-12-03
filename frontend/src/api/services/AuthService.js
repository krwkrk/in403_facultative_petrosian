import http from '@/api/http-common'

class AuthService {

  me() {
    return http.get('/me')
  }

  login(username, password) {
    const form = new URLSearchParams()
    form.append('username', username)
    form.append('password', password)
    return http.post('/login', form, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    })
  }

  logout() {
    return http.post('/logout')
  }

  register(username, password) {
    return http.post('/registration', { username, password })
  }
}

export default new AuthService()
