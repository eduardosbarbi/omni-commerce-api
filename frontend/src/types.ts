export interface ServiceItem {
  id: string
  professionalId: string
  title: string
  description: string | null
  price: number
  durationMinutes: number
  active: boolean
  createdAt: string
}

export type AppointmentStatus = 'PENDING' | 'CONFIRMED' | 'CANCELLED' | 'COMPLETED'

export interface Appointment {
  id: string
  clientId: string
  professionalId: string
  serviceItemId: string
  scheduledAt: string
  priceAtBooking: number
  status: AppointmentStatus
  createdAt: string
}
