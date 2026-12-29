import { useState, type ReactNode } from 'react'

import api from '../api/client'
import { AUTH_STORAGE_KEY } from './storage'
import { AuthContext, type AuthSession } from './context'

function readSession(): AuthSession | null {
  const stored = localStorage.getItem(AUTH_STORAGE_KEY)
  if (!stored) return null

  try {
    const session = JSON.parse(stored) as AuthSession
    return session.token && session.userId ? session : null
  } catch {
    localStorage.removeItem(AUTH_STORAGE_KEY)
    return null
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<AuthSession | null>(readSession)

  async function authenticate(path: '/login' | '/register', payload: object) {
    const response = await api.post<AuthSession>(`/api/auth${path}`, payload)
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(response.data))
    setSession(response.data)
  }

  async function login(email: string, password: string) {
    await authenticate('/login', { email, password })
  }

  async function register(name: string, email: string, password: string) {
    await authenticate('/register', { name, email, password })
  }

  function logout() {
    localStorage.removeItem(AUTH_STORAGE_KEY)
    setSession(null)
  }

  return (
    <AuthContext.Provider value={{ session, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
