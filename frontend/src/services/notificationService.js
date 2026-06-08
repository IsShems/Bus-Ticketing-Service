import { del, get, patch } from './apiClient.js'

export async function getUserNotifications(userId) {
  return get(`/notifications/user/${userId}`)
}

export async function getNotificationById(notificationId) {
  return get(`/notifications/${notificationId}`)
}

export async function markNotificationAsRead(notificationId) {
  return patch(`/notifications/${notificationId}/read`)
}

export async function deleteNotification(notificationId) {
  return del(`/notifications/${notificationId}`)
}