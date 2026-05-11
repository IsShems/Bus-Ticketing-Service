<<<<<<< HEAD
import { ROUTES_SERVICE_URL } from './apiBaseUrls.js'

const ROUTES_URL = ROUTES_SERVICE_URL
=======
const ROUTES_URL = 'http://localhost:8080'
>>>>>>> origin/master

export async function getLocations() {
  const res = await fetch(`${ROUTES_URL}/locations`)
  if (!res.ok) throw new Error('Failed to load locations')
  return res.json()
}

export async function searchTrips(fromStation, toStation) {
  const params = new URLSearchParams()
  if (fromStation) params.append('fromStation', fromStation)
  if (toStation) params.append('toStation', toStation)
  const res = await fetch(`${ROUTES_URL}/trips?${params}`)
  if (!res.ok) throw new Error('Failed to search trips')
  return res.json()
}

export async function getRoutes() {
  const res = await fetch(`${ROUTES_URL}/routes`)
  if (!res.ok) throw new Error('Failed to load routes')
  return res.json()
}

export async function getRouteStops(routeId) {
  const res = await fetch(`${ROUTES_URL}/routes/${routeId}/stops`)
  if (!res.ok) throw new Error('Failed to load stops')
  return res.json()
}

export async function createRoute(requestBody, token) {
  const res = await fetch(`${ROUTES_URL}/routes`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
    body: JSON.stringify(requestBody),
  })
  if (!res.ok) throw new Error('Failed to create route')
  return res.json()
}

export async function createTrip(requestBody, token) {
  const res = await fetch(`${ROUTES_URL}/trips`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
    body: JSON.stringify(requestBody),
  })
  if (!res.ok) throw new Error('Failed to create trip')
  return res.json()
}
