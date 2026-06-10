import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  withCredentials: true
})

export const reviewApi = {
  list(params) { return api.get('/reviews', { params }) },
  getById(id) { return api.get(`/reviews/${id}`) },
  create(data) { return api.post('/reviews', null, { params: data }) },
  update(id, data) { return api.put(`/reviews/${id}`, null, { params: data }) },
  delete(id) { return api.delete(`/reviews/${id}`) },
}

export const userApi = {
  getCurrent() { return api.get('/user/current') },
}

export const authApi = {
  login(username, password) {
    const form = new FormData()
    form.append('username', username)
    form.append('password', password)
    return api.post('/login', form, { baseURL: '', headers: { 'Content-Type': 'multipart/form-data' } })
  },
  logout() { return api.get('/logout', { baseURL: '' }) },
}

export default api
