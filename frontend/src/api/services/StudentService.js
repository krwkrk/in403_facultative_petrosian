import CrudService from './CrudService'

class StudentService extends CrudService {

  constructor() {
    super('/students')
  }
}

export default new StudentService()
