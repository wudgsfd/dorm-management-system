import request from '@/utils/request'

function crud(url) {
  return {
    page: (params) => request.get(`${url}/page`, { params }),
    list: (params) => request.get(`${url}/list`, { params }),
    get: (id) => request.get(`${url}/${id}`),
    save: (data) => request.post(url, data),
    update: (data) => request.put(url, data),
    remove: (id) => request.delete(`${url}/${id}`)
  }
}

export const authApi = {
  login: (data) => request.post('/api/auth/login', data),
  info: () => request.get('/api/auth/info'),
  logout: () => request.post('/api/auth/logout')
}

export const dashboardApi = {
  stats: () => request.get('/api/dashboard/stats'),
  overview: () => request.get('/api/dashboard/overview')
}

export const studentApi = crud('/api/student')
export const buildingApi = crud('/api/building')
export const roomApi = crud('/api/room')
export const bedApi = crud('/api/bed')
export const noticeApi = crud('/api/notice')
export const hygieneApi = crud('/api/hygiene')
export const visitorApi = crud('/api/visitor')
export const workerApi = crud('/api/worker')

export const liveApi = {
  ...crud('/api/live'),
  my: () => request.get('/api/live/my'),
  checkIn: (data) => request.post('/api/live/check-in', data),
  checkOut: (id) => request.post(`/api/live/check-out/${id}`)
}

export const repairApi = {
  ...crud('/api/repair'),
  my: () => request.get('/api/repair/my'),
  assign: (data) => request.put('/api/repair/assign', data),
  finish: (id) => request.put(`/api/repair/finish/${id}`),
  evaluate: (data) => request.put('/api/repair/evaluate', data)
}

export const feeApi = {
  ...crud('/api/fee'),
  my: () => request.get('/api/fee/my')
}

export const inspectionApi = {
  ...crud('/api/inspection'),
  my: () => request.get('/api/inspection/my')
}

export const violationApi = {
  ...crud('/api/violation'),
  my: () => request.get('/api/violation/my')
}
