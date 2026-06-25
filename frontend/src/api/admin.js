import request from '@/utils/request'

export function getColleges(params) { return request.get('/colleges', { params }) }
export function getAllColleges() { return request.get('/colleges/all') }
export function createCollege(data) { return request.post('/colleges', data) }
export function updateCollege(id, data) { return request.put(`/colleges/${id}`, data) }
export function deleteCollege(id) { return request.delete(`/colleges/${id}`) }

export function getMajors(params) { return request.get('/majors', { params }) }
export function getAllMajors(collegeId) { return request.get('/majors/all', { params: { collegeId } }) }
export function createMajor(data) { return request.post('/majors', data) }
export function updateMajor(id, data) { return request.put(`/majors/${id}`, data) }
export function deleteMajor(id) { return request.delete(`/majors/${id}`) }

export function getClasses(params) { return request.get('/classes', { params }) }
export function getAllClasses(majorId) { return request.get('/classes/all', { params: { majorId } }) }
export function createClass(data) { return request.post('/classes', data) }
export function updateClass(id, data) { return request.put(`/classes/${id}`, data) }
export function deleteClass(id) { return request.delete(`/classes/${id}`) }

export function getCourses(params) { return request.get('/courses', { params }) }
export function getAllCourses() { return request.get('/courses/all') }
export function createCourse(data) { return request.post('/courses', data) }
export function updateCourse(id, data) { return request.put(`/courses/${id}`, data) }
export function deleteCourse(id) { return request.delete(`/courses/${id}`) }

export function getSemesters() { return request.get('/semesters') }
export function getCurrentSemester() { return request.get('/semesters/current') }
export function createSemester(data) { return request.post('/semesters', data) }
export function updateSemester(id, data) { return request.put(`/semesters/${id}`, data) }
export function deleteSemester(id) { return request.delete(`/semesters/${id}`) }

export function getUsers(params) { return request.get('/users', { params }) }
export function getTeachers() { return request.get('/users/teachers') }
export function createUser(data) { return request.post('/users', data) }
export function updateUser(id, data) { return request.put(`/users/${id}`, data) }
export function resetUserPwd(id, password) { return request.put(`/users/${id}/reset-pwd`, { password }) }
export function deleteUser(id) { return request.delete(`/users/${id}`) }

export function getTeacherCourses(params) { return request.get('/teacher-courses', { params }) }
export function createTeacherCourse(data) { return request.post('/teacher-courses', data) }
export function updateTeacherCourse(id, data) { return request.put(`/teacher-courses/${id}`, data) }
export function deleteTeacherCourse(id) { return request.delete(`/teacher-courses/${id}`) }
