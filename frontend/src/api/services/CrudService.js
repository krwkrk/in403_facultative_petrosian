import http from '@/api/http-common'

export default class CrudService {

  constructor(resource) {
    this.resource = resource
  }

  findAll() {
    return http.get(this.resource)
  }

  findById(id) {
    return http.get(`${this.resource}/${id}`)
  }

  save(data) {
    return http.post(this.resource, data)
  }

  update(id, data) {
    return http.put(`${this.resource}/${id}`, data)
  }

  delete(id) {
    return http.delete(`${this.resource}/${id}`)
  }
}
