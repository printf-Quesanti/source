import request from '@/utils/request'

export function getAvailableCourses() { return request.get('/student-courses/available') }
export function getMyCourses() { return request.get('/student-courses/my') }
export function selectCourse(teacherCourseId) { return request.post('/student-courses', { teacherCourseId }) }
export function dropCourse(id) { return request.delete(`/student-courses/${id}`) }

export function getGradeEntryList() { return request.get('/grades/entry') }
export function getGradeEntryDetail(teacherCourseId) { return request.get(`/grades/entry/${teacherCourseId}`) }
export function batchSaveGrades(data) { return request.post('/grades/batch', data) }
export function updateGrade(id, data) { return request.put(`/grades/${id}`, data) }

export function getMyGrades() { return request.get('/grades/my') }
export function getTranscript() { return request.get('/grades/transcript') }
export function getGradeStatistics(teacherCourseId) { return request.get('/grades/statistics', { params: { teacherCourseId } }) }
