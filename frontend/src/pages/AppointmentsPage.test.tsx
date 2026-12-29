import { AxiosHeaders, type AxiosResponse } from 'axios'
import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'

import api from '../api/client'
import { useAuth } from '../auth/useAuth'
import type { Appointment, ServiceItem } from '../types'
import AppointmentsPage from './AppointmentsPage'

vi.mock('../api/client', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    patch: vi.fn(),
  },
}))

vi.mock('../auth/useAuth', () => ({
  useAuth: vi.fn(),
}))

function response<T>(data: T): AxiosResponse<T> {
  return {
    data,
    status: 200,
    statusText: 'OK',
    headers: new AxiosHeaders(),
    config: { headers: new AxiosHeaders() },
  }
}

const clientId = 'client-123'
const professionalId = 'c65c2665-6be6-44bd-a4c6-05832ad0393b'
const service: ServiceItem = {
  id: 'service-1',
  professionalId,
  title: 'Consultation',
  description: 'Initial session',
  price: 80,
  durationMinutes: 45,
  active: true,
  createdAt: '2026-01-01T10:00:00',
}

function appointment(status: Appointment['status']): Appointment {
  return {
    id: 'appointment-1',
    clientId,
    professionalId,
    serviceItemId: service.id,
    scheduledAt: '2030-01-15T10:00:00',
    priceAtBooking: 80,
    status,
    createdAt: '2029-12-01T09:00:00',
  }
}

describe('AppointmentsPage', () => {
  beforeEach(() => {
    vi.mocked(api.get).mockReset()
    vi.mocked(api.post).mockReset()
    vi.mocked(api.patch).mockReset()
    vi.mocked(useAuth).mockReturnValue({
      session: {
        token: 'test-token',
        userId: clientId,
        email: 'client@example.com',
        role: 'CLIENT',
      },
      login: vi.fn(),
      register: vi.fn(),
      logout: vi.fn(),
    })
  })

  it('creates an appointment and refreshes its status after confirmation', async () => {
    let appointments: Appointment[] = []
    vi.mocked(api.get).mockImplementation(async (url) => {
      if (url === '/api/services') return response([service])
      return response(appointments)
    })
    vi.mocked(api.post).mockImplementation(async () => {
      appointments = [appointment('PENDING')]
      return response(appointments[0])
    })
    vi.mocked(api.patch).mockImplementation(async () => {
      appointments = [appointment('CONFIRMED')]
      return response(appointments[0])
    })
    const user = userEvent.setup()

    render(
      <MemoryRouter
        initialEntries={[
          `/appointments?professionalId=${professionalId}&serviceItemId=${service.id}`,
        ]}
      >
        <Routes>
          <Route path="/appointments" element={<AppointmentsPage />} />
        </Routes>
      </MemoryRouter>,
    )

    await screen.findByRole('option', { name: /Consultation/ })
    fireEvent.change(screen.getByLabelText('Date and time'), {
      target: { value: '2030-01-15T10:00' },
    })
    await user.click(screen.getByRole('button', { name: 'Create appointment' }))

    await screen.findByText('PENDING')
    expect(api.post).toHaveBeenCalledWith('/api/appointments', {
      clientId,
      professionalId,
      serviceItemId: service.id,
      scheduledAt: '2030-01-15T10:00',
    })

    await user.click(screen.getByRole('button', { name: 'Confirm' }))

    await waitFor(() => expect(screen.getByText('CONFIRMED')).toBeInTheDocument())
    expect(api.patch).toHaveBeenCalledWith('/api/appointments/appointment-1/confirm')
    expect(screen.getByRole('button', { name: 'Complete' })).toBeInTheDocument()
  })
})
