import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { useSearchParams } from 'react-router-dom'

import api from '../api/client'
import { getErrorMessage } from '../api/errors'
import { useAuth } from '../auth/useAuth'
import type { Appointment, AppointmentStatus, ServiceItem } from '../types'

const currency = new Intl.NumberFormat(undefined, { style: 'currency', currency: 'USD' })

async function fetchActiveServices(professionalId: string): Promise<ServiceItem[]> {
  const response = await api.get<ServiceItem[]>('/api/services', {
    params: { professionalId: professionalId.trim() },
  })
  return response.data.filter((service) => service.active)
}

export default function AppointmentsPage() {
  const { session } = useAuth()
  const [searchParams] = useSearchParams()
  const initialProfessionalId = searchParams.get('professionalId') ?? ''
  const initialServiceItemId = searchParams.get('serviceItemId') ?? ''
  const [appointments, setAppointments] = useState<Appointment[]>([])
  const [services, setServices] = useState<ServiceItem[]>([])
  const [professionalId, setProfessionalId] = useState(initialProfessionalId)
  const [serviceItemId, setServiceItemId] = useState(initialServiceItemId)
  const [scheduledAt, setScheduledAt] = useState('')
  const [error, setError] = useState('')
  const [isLoading, setIsLoading] = useState(true)
  const [isLoadingServices, setIsLoadingServices] = useState(Boolean(initialProfessionalId))
  const [isSaving, setIsSaving] = useState(false)
  const clientId = session?.userId ?? ''

  const refreshAppointments = useCallback(async () => {
    if (!clientId) return
    try {
      const response = await api.get<Appointment[]>(`/api/appointments/client/${clientId}`)
      setAppointments(response.data)
    } catch (requestError) {
      setError(getErrorMessage(requestError))
    } finally {
      setIsLoading(false)
    }
  }, [clientId])

  const loadServices = useCallback(async (id: string) => {
    try {
      const activeServices = await fetchActiveServices(id)
      setServices(activeServices)
      setError('')
      setServiceItemId((current) =>
        activeServices.some((service) => service.id === current)
          ? current
          : activeServices[0]?.id ?? '',
      )
    } catch (requestError) {
      setServices([])
      setError(getErrorMessage(requestError))
    } finally {
      setIsLoadingServices(false)
    }
  }, [])

  useEffect(() => {
    let active = true
    api.get<Appointment[]>(`/api/appointments/client/${clientId}`)
      .then((response) => {
        if (active) setAppointments(response.data)
      })
      .catch((requestError: unknown) => {
        if (active) setError(getErrorMessage(requestError))
      })
      .finally(() => {
        if (active) setIsLoading(false)
      })
    return () => {
      active = false
    }
  }, [clientId])

  useEffect(() => {
    if (!initialProfessionalId) return
    let active = true
    fetchActiveServices(initialProfessionalId)
      .then((activeServices) => {
        if (!active) return
        setServices(activeServices)
        setServiceItemId((current) =>
          activeServices.some((service) => service.id === current)
            ? current
            : activeServices[0]?.id ?? '',
        )
      })
      .catch((requestError: unknown) => {
        if (active) setError(getErrorMessage(requestError))
      })
      .finally(() => {
        if (active) setIsLoadingServices(false)
      })
    return () => {
      active = false
    }
  }, [initialProfessionalId])

  async function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setIsSaving(true)
    try {
      await api.post<Appointment>('/api/appointments', {
        clientId,
        professionalId: professionalId.trim(),
        serviceItemId,
        scheduledAt,
      })
      setScheduledAt('')
      await refreshAppointments()
    } catch (requestError) {
      setError(getErrorMessage(requestError))
    } finally {
      setIsSaving(false)
    }
  }

  async function updateStatus(appointmentId: string, action: 'confirm' | 'cancel' | 'complete') {
    setError('')
    try {
      await api.patch<Appointment>(`/api/appointments/${appointmentId}/${action}`)
      await refreshAppointments()
    } catch (requestError) {
      setError(getErrorMessage(requestError))
    }
  }

  function handleLoadServices() {
    if (!professionalId.trim()) {
      setError('Enter a professional ID to load available services.')
      return
    }
    setError('')
    setIsLoadingServices(true)
    void loadServices(professionalId)
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <p className="eyebrow">YOUR BOOKINGS</p>
          <h1>Appointments</h1>
          <p className="muted">Create a booking or manage your upcoming appointments.</p>
        </div>
      </div>

      <div className="appointment-layout">
        <section className="panel booking-panel">
          <div className="panel-heading">
            <div>
              <p className="eyebrow">NEW BOOKING</p>
              <h2>Schedule a service</h2>
            </div>
            <span className="panel-icon">＋</span>
          </div>
          <form className="stack-form" onSubmit={handleCreate}>
            <label>
              Professional ID
              <div className="input-with-button">
                <input
                  required
                  value={professionalId}
                  onChange={(event) => setProfessionalId(event.target.value)}
                  placeholder="Professional UUID"
                />
                <button className="button button-quiet" type="button" onClick={handleLoadServices}>
                  Load
                </button>
              </div>
            </label>
            <label>
              Service
              <select
                required
                value={serviceItemId}
                onChange={(event) => setServiceItemId(event.target.value)}
                disabled={services.length === 0 || isLoadingServices}
              >
                <option value="">
                  {isLoadingServices ? 'Loading services…' : 'Load a professional first'}
                </option>
                {services.map((service) => (
                  <option key={service.id} value={service.id}>
                    {service.title} · {currency.format(service.price)}
                  </option>
                ))}
              </select>
            </label>
            <label>
              Date and time
              <input
                required
                type="datetime-local"
                value={scheduledAt}
                onChange={(event) => setScheduledAt(event.target.value)}
              />
            </label>
            {error && <p className="form-error" role="alert">{error}</p>}
            <button className="button button-primary button-wide" disabled={isSaving || services.length === 0}>
              {isSaving ? 'Creating appointment…' : 'Create appointment'}
            </button>
            <p className="form-hint">The booking price is taken from the service, not entered here.</p>
          </form>
        </section>

        <section className="panel list-panel">
          <div className="panel-heading">
            <div>
              <p className="eyebrow">OVERVIEW</p>
              <h2>Your appointments</h2>
            </div>
            <span className="count-badge">{appointments.length}</span>
          </div>
          {isLoading && <p className="muted">Loading appointments…</p>}
          {!isLoading && appointments.length === 0 && (
            <div className="empty-inline">
              <p>No appointments yet.</p>
              <span>Your bookings will appear here.</span>
            </div>
          )}
          <div className="appointment-list">
            {appointments.map((appointment) => (
              <AppointmentCard
                appointment={appointment}
                key={appointment.id}
                onUpdate={updateStatus}
              />
            ))}
          </div>
        </section>
      </div>
    </section>
  )
}

function AppointmentCard({
  appointment,
  onUpdate,
}: {
  appointment: Appointment
  onUpdate: (appointmentId: string, action: 'confirm' | 'cancel' | 'complete') => void
}) {
  const date = appointment.scheduledAt.replace('T', ' ')
  const actions: Partial<Record<AppointmentStatus, Array<'confirm' | 'cancel' | 'complete'>>> = {
    PENDING: ['confirm', 'cancel'],
    CONFIRMED: ['complete', 'cancel'],
  }

  return (
    <article className="appointment-card">
      <div className="appointment-card-main">
        <div className="appointment-date-icon">◷</div>
        <div>
          <strong>{date}</strong>
          <p>Professional {appointment.professionalId.slice(0, 8)}…</p>
          <span className="appointment-price">{currency.format(appointment.priceAtBooking)}</span>
        </div>
      </div>
      <div className="appointment-card-actions">
        <span className={`status-pill status-${appointment.status.toLowerCase()}`}>
          {appointment.status}
        </span>
        <div className="action-row">
          {actions[appointment.status]?.map((action) => (
            <button
              className={`text-action ${action === 'cancel' ? 'text-danger' : ''}`}
              key={action}
              onClick={() => onUpdate(appointment.id, action)}
            >
              {action === 'confirm' ? 'Confirm' : action === 'cancel' ? 'Cancel' : 'Complete'}
            </button>
          ))}
        </div>
      </div>
    </article>
  )
}
