import CrudService from './CrudService'

class CourseService extends CrudService {

  constructor() {
    super('/courses')
  }
}

export default new CourseService()
