import axios from 'axios'

import { AUTH_STORAGE_KEY } from '../auth/storage'

const api = axios.create({
  baseURL: (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/+$/, ''),
  headers: {
    'Content-Type': 'application/json',
  },
})

api.interceptors.request.use((config) => {
  const session = localStorage.getItem(AUTH_STORAGE_KEY)
  if (session) {
    try {
      const token = (JSON.parse(session) as { token?: string }).token
      if (token) {
        config.headers.Authorization = `Bearer ${token}`
      }
    } catch {
      localStorage.removeItem(AUTH_STORAGE_KEY)
    }
  }
  return config
})

export default api
