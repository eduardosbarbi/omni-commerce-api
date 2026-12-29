import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'

import AuthPage from './AuthPage'
import { useAuth } from '../auth/useAuth'

vi.mock('../auth/useAuth', () => ({
  useAuth: vi.fn(),
}))

const login = vi.fn<(email: string, password: string) => Promise<void>>()
const register = vi.fn<(name: string, email: string, password: string) => Promise<void>>()

function renderAuthPage(mode: 'login' | 'register') {
  const path = mode === 'login' ? '/login' : '/register'
  return render(
    <MemoryRouter initialEntries={[path]}>
      <Routes>
        <Route path={path} element={<AuthPage mode={mode} />} />
        <Route path="/services" element={<h1>Services page</h1>} />
      </Routes>
    </MemoryRouter>,
  )
}

describe('AuthPage', () => {
  beforeEach(() => {
    login.mockReset().mockResolvedValue(undefined)
    register.mockReset().mockResolvedValue(undefined)
    vi.mocked(useAuth).mockReturnValue({
      session: null,
      login,
      register,
      logout: vi.fn(),
    })
  })

  it('requires valid login fields before submitting', async () => {
    const user = userEvent.setup()
    renderAuthPage('login')

    expect(screen.getByLabelText('Email address')).toBeRequired()
    expect(screen.getByLabelText('Email address')).toHaveAttribute('type', 'email')
    expect(screen.getByLabelText('Password')).toBeRequired()

    await user.click(screen.getByRole('button', { name: 'Sign in' }))

    expect(login).not.toHaveBeenCalled()
  })

  it('submits login credentials and navigates to services', async () => {
    const user = userEvent.setup()
    renderAuthPage('login')

    await user.type(screen.getByLabelText('Email address'), 'client@example.com')
    await user.type(screen.getByLabelText('Password'), 'password123')
    await user.click(screen.getByRole('button', { name: 'Sign in' }))

    await waitFor(() => expect(login).toHaveBeenCalledWith('client@example.com', 'password123'))
    expect(await screen.findByRole('heading', { name: 'Services page' })).toBeInTheDocument()
  })

  it('submits registration fields', async () => {
    const user = userEvent.setup()
    renderAuthPage('register')

    await user.type(screen.getByLabelText('Full name'), 'Alex Client')
    await user.type(screen.getByLabelText('Email address'), 'alex@example.com')
    await user.type(screen.getByLabelText('Password'), 'password123')
    await user.click(screen.getByRole('button', { name: 'Create account' }))

    await waitFor(() =>
      expect(register).toHaveBeenCalledWith('Alex Client', 'alex@example.com', 'password123'),
    )
  })
})
