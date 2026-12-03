import http from '@/api/http-common'

class AdminService {

  findUsers() {
    return http.get('/admin/users')
  }
}

export default new AdminService()
