<<<<<<< HEAD
import { TICKET_SERVICE_URL } from './apiBaseUrls.js'

const TICKET_URL = TICKET_SERVICE_URL
=======
const TICKET_URL = 'http://localhost:8082'
>>>>>>> origin/master

export async function createTicket(userId, tripId) {
  const res = await fetch(`${TICKET_URL}/tickets`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ userId, tripId }),
  })
  if (!res.ok) throw new Error('Failed to create ticket')
  return res.json()
}

export async function getTicketById(ticketId) {
  const res = await fetch(`${TICKET_URL}/tickets/${ticketId}`)
  if (!res.ok) throw new Error('Ticket not found')
  return res.json()
}

export async function getUserTickets(userId) {
  const res = await fetch(`${TICKET_URL}/tickets/user/${userId}`)
  if (!res.ok) throw new Error('Failed to load tickets')
  return res.json()
}

export async function cancelTicket(ticketId) {
  const res = await fetch(`${TICKET_URL}/tickets/${ticketId}`, { method: 'DELETE' })
  if (!res.ok) throw new Error('Failed to cancel ticket')
  return res.json()
}
