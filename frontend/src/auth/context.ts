import { createContext } from 'react'

export interface AuthSession {
  token: string
  userId: string
  email: string
  role: 'CLIENT' | 'PROFESSIONAL' | 'ADMIN'
}

export interface AuthContextValue {
  session: AuthSession | null
  login: (email: string, password: string) => Promise<void>
  register: (name: string, email: string, password: string) => Promise<void>
  logout: () => void
}

export const AuthContext = createContext<AuthContextValue | undefined>(undefined)
