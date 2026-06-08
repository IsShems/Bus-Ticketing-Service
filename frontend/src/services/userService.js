import { get, post, put, del } from './apiClient.js'

export async function login(email, password) {
  return post('/auth/login', { email, password }, { auth: false })
}

export async function register(firstName, lastName, email, password, phone, address) {
  return post('/users', {
    firstName,
    lastName,
    email,
    password,
    phone,
    address,
  }, { auth: false })
}

export async function getUserById(userId, token) {
  return get(`/users/${userId}`)
}

export async function updateUser(userId, user) {
  return put(`/users/${userId}`, user)
}

export async function changePassword(userId, passwordData) {
  return put(`/users/${userId}/password`, passwordData)
}

export async function deleteUser(userId) {
  return del(`/users/${userId}`)
}