import { get, post } from './apiClient.js'


export async function getLocations() {
  return get('/locations')
}

export async function searchTrips(fromStation, toStation) {
  const params = new URLSearchParams()
  if (fromStation) params.append('fromStation', fromStation)
  if (toStation) params.append('toStation', toStation)
  const queryString = params.toString()
  return get(queryString ? `/trips?${queryString}` : '/trips')
}

export async function getRoutes() {
  return get('/routes')
}

export async function getRouteStops(routeId) {
  return get(`/routes/${routeId}/stops`)
}

export async function createRoute(requestBody, token) {
  return post('/routes', requestBody)
}

export async function createTrip(requestBody, token) {
  return post('/trips', requestBody)
}
