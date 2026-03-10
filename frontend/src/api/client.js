import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  (r) => r,
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.dispatchEvent(new Event('auth-logout'))
    }
    return Promise.reject(err)
  }
)

export const authApi = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  me: () => api.get('/auth/me'),
}

export const marketsApi = {
  list: (params) => api.get('/markets', { params }),
  getById: (id) => api.get(`/markets/${id}`),
  create: (data) => api.post('/markets', data),
  resolve: (id, winningOutcomeId) => api.put(`/markets/${id}/resolve`, { winningOutcomeId }),
}

export const betsApi = {
  place: (data) => api.post('/bets', data),
  my: (params) => api.get('/bets/my', { params }),
  byMarket: (marketId) => api.get(`/bets/market/${marketId}`),
}

export const usersApi = {
  leaderboard: (params) => api.get('/users/leaderboard', { params }),
  profile: (id) => api.get(`/users/${id}/profile`),
  updateMe: (data) => api.put('/users/me', data),
}

export const transactionsApi = {
  my: (params) => api.get('/transactions/my', { params }),
}

export const statusApi = {
  list: (params) => api.get('/statuses', { params }),
  create: (data) => api.post('/statuses', data),
  like: (id) => api.post(`/statuses/${id}/like`),
  dislike: (id) => api.post(`/statuses/${id}/dislike`),
  clearReaction: (id) => api.delete(`/statuses/${id}/reaction`),
  listComments: (id) => api.get(`/statuses/${id}/comments`),
  addComment: (id, data) => api.post(`/statuses/${id}/comments`, data),
}

export const chatApi = {
  list: (afterId) => api.get('/chat', { params: afterId ? { afterId } : {} }),
  send: (content) => api.post('/chat', { content }),
}

export default api
