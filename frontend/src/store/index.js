import { createStore } from 'vuex'
import auth from './modules/auth'
import notifications from './modules/notifications'
import createCrudModule from './modules/crud'
import TeacherService from '@/api/services/TeacherService'
import StudentService from '@/api/services/StudentService'
import CourseService from '@/api/services/CourseService'

export default createStore({
  modules: {
    auth,
    notifications,
    teachers: createCrudModule(TeacherService),
    students: createCrudModule(StudentService),
    courses: createCrudModule(CourseService)
  }
})
