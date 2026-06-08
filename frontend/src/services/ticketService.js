import { del, get, post } from './apiClient.js'

export async function createTicket(userId, tripId, token) {
  return post('/tickets', { userId, tripId })
}

export async function getTicketById(ticketId, token) {
  return get(`/tickets/${ticketId}`)
}

export async function getUserTickets(userId, token) {
  return get(`/tickets/user/${userId}`)
}

export async function cancelTicket(ticketId, token) {
  return del(`/tickets/${ticketId}`)
}
