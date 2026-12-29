import { AxiosHeaders, type AxiosResponse } from 'axios'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes, useLocation } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'

import api from '../api/client'
import type { ServiceItem } from '../types'
import ServicesPage from './ServicesPage'

vi.mock('../api/client', () => ({
  default: {
    get: vi.fn(),
  },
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

function LocationDisplay() {
  const location = useLocation()
  return <output data-testid="location">{`${location.pathname}${location.search}`}</output>
}

const professionalId = 'c65c2665-6be6-44bd-a4c6-05832ad0393b'
const services: ServiceItem[] = [
  {
    id: 'service-1',
    professionalId,
    title: 'Consultation',
    description: 'Initial session',
    price: 80,
    durationMinutes: 45,
    active: true,
    createdAt: '2026-01-01T10:00:00',
  },
  {
    id: 'service-2',
    professionalId,
    title: 'Archived session',
    description: null,
    price: 25,
    durationMinutes: 30,
    active: false,
    createdAt: '2026-01-01T10:00:00',
  },
]

describe('ServicesPage', () => {
  beforeEach(() => {
    vi.mocked(api.get).mockReset()
  })

  it('lists only active services returned for the professional', async () => {
    vi.mocked(api.get).mockResolvedValue(response(services))
    const user = userEvent.setup()

    render(
      <MemoryRouter initialEntries={['/services']}>
        <Routes>
          <Route
            path="/services"
            element={
              <>
                <ServicesPage />
                <LocationDisplay />
              </>
            }
          />
          <Route path="/appointments" element={<LocationDisplay />} />
        </Routes>
      </MemoryRouter>,
    )

    await user.type(screen.getByLabelText('Professional ID'), professionalId)
    await user.click(screen.getByRole('button', { name: 'Find services' }))

    expect(await screen.findByRole('heading', { name: 'Consultation' })).toBeInTheDocument()
    expect(screen.queryByRole('heading', { name: 'Archived session' })).not.toBeInTheDocument()
    expect(api.get).toHaveBeenCalledWith('/api/services', {
      params: { professionalId },
    })

    await user.click(screen.getByRole('button', { name: /Book this service/ }))
    expect(screen.getByTestId('location')).toHaveTextContent(
      `/appointments?professionalId=${professionalId}&serviceItemId=service-1`,
    )
  })
})
