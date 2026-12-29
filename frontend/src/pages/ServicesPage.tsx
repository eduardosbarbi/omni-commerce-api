import { useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'

import api from '../api/client'
import { getErrorMessage } from '../api/errors'
import type { ServiceItem } from '../types'

const currency = new Intl.NumberFormat(undefined, { style: 'currency', currency: 'USD' })

export default function ServicesPage() {
  const navigate = useNavigate()
  const [professionalId, setProfessionalId] = useState('')
  const [services, setServices] = useState<ServiceItem[]>([])
  const [error, setError] = useState('')
  const [isLoading, setIsLoading] = useState(false)
  const [hasSearched, setHasSearched] = useState(false)

  async function handleSearch(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setIsLoading(true)
    setHasSearched(true)
    try {
      const response = await api.get<ServiceItem[]>('/api/services', {
        params: { professionalId: professionalId.trim() },
      })
      setServices(response.data.filter((service) => service.active))
    } catch (requestError) {
      setServices([])
      setError(getErrorMessage(requestError))
    } finally {
      setIsLoading(false)
    }
  }

  function bookService(service: ServiceItem) {
    const params = new URLSearchParams({
      professionalId: service.professionalId,
      serviceItemId: service.id,
    })
    navigate(`/appointments?${params.toString()}`)
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <p className="eyebrow">FIND YOUR NEXT SERVICE</p>
          <h1>Explore services</h1>
          <p className="muted">Browse active services and book a time that works for you.</p>
        </div>
      </div>

      <form className="search-panel" onSubmit={handleSearch}>
        <label htmlFor="professional-id">Professional ID</label>
        <input
          id="professional-id"
          placeholder="Paste a professional UUID"
          required
          value={professionalId}
          onChange={(event) => setProfessionalId(event.target.value)}
        />
        <button className="button button-primary" disabled={isLoading}>
          {isLoading ? 'Searching…' : 'Find services'}
        </button>
      </form>

      {error && <p className="form-error feedback" role="alert">{error}</p>}
      {hasSearched && !isLoading && !error && services.length === 0 && (
        <div className="empty-state">
          <span className="empty-icon">⌕</span>
          <h2>No active services found</h2>
          <p>Check the professional ID and try again.</p>
        </div>
      )}
      {services.length > 0 && (
        <div className="service-grid">
          {services.map((service) => (
            <article className="service-card" key={service.id}>
              <div className="service-card-top">
                <span className="service-icon">✦</span>
                <span className="availability"><i /> Available</span>
              </div>
              <h2>{service.title}</h2>
              <p className="service-description">{service.description || 'A professional service tailored to you.'}</p>
              <div className="service-meta">
                <strong>{currency.format(service.price)}</strong>
                <span>{service.durationMinutes} min</span>
              </div>
              <button className="button button-secondary button-wide" onClick={() => bookService(service)}>
                Book this service <span aria-hidden="true">→</span>
              </button>
            </article>
          ))}
        </div>
      )}
    </section>
  )
}
