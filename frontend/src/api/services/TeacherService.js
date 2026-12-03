import CrudService from './CrudService'

class TeacherService extends CrudService {

  constructor() {
    super('/teachers')
  }
}

export default new TeacherService()
