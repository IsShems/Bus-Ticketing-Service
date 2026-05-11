<<<<<<< HEAD
import { USER_SERVICE_URL } from './apiBaseUrls.js'

const USER_URL = USER_SERVICE_URL
=======
const USER_URL = 'http://localhost:8081'
>>>>>>> origin/master

export async function login(email, password) {
  const res = await fetch(`${USER_URL}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password }),
  })
  if (!res.ok) throw new Error('Invalid credentials')
  return res.json()
}

export async function register(name, email, password) {
  const res = await fetch(`${USER_URL}/users`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ name, email, password }),
  })
  if (!res.ok) throw new Error('Registration failed')
  return res.json()
}

export async function getUserById(userId, token) {
  const res = await fetch(`${USER_URL}/users/${userId}`, {
    headers: { 'Authorization': `Bearer ${token}` },
  })
  if (!res.ok) throw new Error('Failed to load user')
  return res.json()
}
