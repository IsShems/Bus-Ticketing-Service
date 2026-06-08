const API_BASE_URL = import.meta.env.VITE_API_GATEWAY_URL || '/api'

export class ApiError extends Error {
  constructor(message, status = 0, data = null) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.data = data
  }
}

export function getAuthToken() {
  return localStorage.getItem('bus_token')
}

export function setAuthToken(token) {
  if (token) {
    localStorage.setItem('bus_token', token)
  } else {
    localStorage.removeItem('bus_token')
  }
}

export function clearAuthToken() {
  setAuthToken(null)
}

function normalizePath(path) {
  return path.startsWith('/') ? path : `/${path}`
}

function buildUrl(path) {
  return `${API_BASE_URL}${normalizePath(path)}`
}

function isJsonResponse(response) {
  const contentType = response.headers.get('content-type') || ''
  return contentType.includes('application/json')
}

async function readResponseBody(response) {
  if (response.status === 204) {
    return null
  }

  const text = await response.text()
  if (!text.trim()) {
    return null
  }

  if (isJsonResponse(response)) {
    try {
      return JSON.parse(text)
    } catch {
      return text
    }
  }

  return text
}

function redirectToLogin() {
  if (window.location.hash !== '#/login') {
    window.location.hash = '#/login'
  }
}

export async function request(path, options = {}) {
  const {
    method = 'GET',
    headers = {},
    body,
    auth = true,
    redirectOn401 = true,
  } = options

  const requestHeaders = { ...headers }
  const token = auth ? getAuthToken() : null

  if (token) {
    requestHeaders.Authorization = `Bearer ${token}`
  }

  let requestBody = body
  if (body !== undefined && body !== null && !(body instanceof FormData) && typeof body !== 'string' && !(body instanceof Blob)) {
    requestBody = JSON.stringify(body)
    if (!requestHeaders['Content-Type']) {
      requestHeaders['Content-Type'] = 'application/json'
    }
  }

  let response
  try {
    response = await fetch(buildUrl(path), {
      method,
      headers: requestHeaders,
      body: requestBody,
    })
  } catch {
    throw new ApiError('Network error. Please check your connection.', 0)
  }

  if (response.status === 401) {
    clearAuthToken()
    if (redirectOn401) {
      redirectToLogin()
    }
  }

  const responseBody = await readResponseBody(response)

  if (!response.ok) {
    const message = responseBody && typeof responseBody === 'object'
      ? responseBody.message || responseBody.error || 'Request failed'
      : (typeof responseBody === 'string' && responseBody.trim()) || 'Request failed'

    throw new ApiError(message, response.status, responseBody)
  }

  return responseBody
}

export function get(path, options = {}) {
  return request(path, { ...options, method: 'GET' })
}

export function post(path, body, options = {}) {
  return request(path, { ...options, method: 'POST', body })
}

export function put(path, body, options = {}) {
  return request(path, { ...options, method: 'PUT', body })
}

export function patch(path, body, options = {}) {
  return request(path, { ...options, method: 'PATCH', body })
}

export function del(path, options = {}) {
  return request(path, { ...options, method: 'DELETE' })
}