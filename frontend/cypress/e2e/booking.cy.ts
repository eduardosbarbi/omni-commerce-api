describe('appointment booking flow', () => {
  const clientId = 'client-123'
  const professionalId = 'c65c2665-6be6-44bd-a4c6-05832ad0393b'
  const serviceItemId = 'service-1'
  let appointments: Cypress.RequestBody[]

  beforeEach(() => {
    appointments = []
    cy.clearLocalStorage()

    cy.intercept('POST', '**/api/auth/login', {
      statusCode: 200,
      body: {
        token: 'e2e-test-token',
        userId: clientId,
        email: 'client@example.com',
        role: 'CLIENT',
      },
    }).as('login')

    cy.intercept('GET', '**/api/services*', {
      statusCode: 200,
      body: [
        {
          id: serviceItemId,
          professionalId,
          title: 'Consultation',
          description: 'Initial session',
          price: 80,
          durationMinutes: 45,
          active: true,
          createdAt: '2026-01-01T10:00:00',
        },
      ],
    }).as('services')

    cy.intercept('GET', `**/api/appointments/client/${clientId}`, (request) => {
      request.reply({ statusCode: 200, body: appointments })
    }).as('appointments')

    cy.intercept('POST', '**/api/appointments', (request) => {
      expect(request.headers.authorization).to.equal('Bearer e2e-test-token')
      expect(request.body).to.deep.include({
        clientId,
        professionalId,
        serviceItemId,
        scheduledAt: '2030-01-15T10:00',
      })
      appointments = [
        {
          id: 'appointment-1',
          clientId,
          professionalId,
          serviceItemId,
          scheduledAt: '2030-01-15T10:00:00',
          priceAtBooking: 80,
          status: 'PENDING',
          createdAt: '2029-12-01T09:00:00',
        },
      ]
      request.reply({ statusCode: 201, body: appointments[0] })
    }).as('createAppointment')

    cy.intercept('PATCH', '**/api/appointments/appointment-1/confirm', (request) => {
      appointments = appointments.map((item) => ({ ...item, status: 'CONFIRMED' }))
      request.reply({ statusCode: 200, body: appointments[0] })
    }).as('confirmAppointment')
  })

  it('logs in, creates an appointment, and confirms it', () => {
    cy.visit('/login')
    cy.get('input[autocomplete="email"]').type('client@example.com')
    cy.get('input[autocomplete="current-password"]').type('password123')
    cy.contains('button', 'Sign in').click()
    cy.wait('@login')
    cy.contains('h1', 'Explore services').should('be.visible')

    cy.get('#professional-id').type(professionalId)
    cy.contains('button', 'Find services').click()
    cy.wait('@services')
    cy.contains('h2', 'Consultation').should('be.visible')
    cy.contains('button', 'Book this service').click()

    cy.location('pathname').should('eq', '/appointments')
    cy.get('input[placeholder="Professional UUID"]').should('have.value', professionalId)
    cy.get('input[type="datetime-local"]').type('2030-01-15T10:00')
    cy.contains('button', 'Create appointment').click()
    cy.wait('@createAppointment')
    cy.contains('span', 'PENDING').should('be.visible')

    cy.contains('button', 'Confirm').click()
    cy.wait('@confirmAppointment')
    cy.contains('span', 'CONFIRMED').should('be.visible')
    cy.contains('button', 'Complete').should('be.visible')
  })
})
