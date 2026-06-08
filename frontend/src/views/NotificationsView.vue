<template>
  <div class="notifications-view">
    <div class="header">
      <div>
        <p class="eyebrow">Notifications</p>
        <h2>Inbox</h2>
      </div>
      <button @click="loadNotifications" :disabled="loading">
        {{ loading ? 'Refreshing...' : 'Refresh' }}
      </button>
    </div>

    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="success" class="success">{{ success }}</p>

    <div v-if="notifications.length" class="list">
      <article
        v-for="notification in notifications"
        :key="notification.id"
        class="notification-card"
        :class="{ unread: !notification.read }"
      >
        <div class="notification-top">
          <div>
            <span class="type">{{ notification.type }}</span>
            <h3>{{ notification.title }}</h3>
          </div>
          <span class="status" :class="notification.read ? 'read' : 'unread'">
            {{ notification.read ? 'Read' : 'Unread' }}
          </span>
        </div>

        <p class="message">{{ notification.message }}</p>
        <p class="meta">{{ formatDate(notification.createdAt) }}</p>

        <div class="actions">
          <button v-if="!notification.read" @click="markAsRead(notification.id)">Mark as read</button>
          <button class="danger" @click="removeNotification(notification.id)">Delete</button>
        </div>
      </article>
    </div>

    <p v-else-if="!loading" class="empty">No notifications found.</p>
  </div>
</template>

<script>
import { useAuthStore } from '../store/auth.js'
import { deleteNotification, getUserNotifications, markNotificationAsRead } from '../services/notificationService.js'

export default {
  name: 'NotificationsView',

  data() {
    return {
      notifications: [],
      loading: false,
      error: '',
      success: '',
    }
  },

  computed: {
    authStore() {
      return useAuthStore()
    },
  },

  async mounted() {
    await this.loadNotifications()
  },

  methods: {
    async loadNotifications() {
      this.loading = true
      this.error = ''
      this.success = ''

      try {
        const userId = this.authStore.userId || localStorage.getItem('bus_user_id')

        if (!userId) {
          this.notifications = []
          this.error = 'No user ID found. Please log in again.'
          return
        }

        this.notifications = await getUserNotifications(userId)
      } catch (e) {
        this.error = e.message || 'Failed to load notifications'
      } finally {
        this.loading = false
      }
    },

    async markAsRead(notificationId) {
      this.error = ''
      this.success = ''

      try {
        await markNotificationAsRead(notificationId)
        this.success = 'Notification marked as read.'
        await this.loadNotifications()
      } catch (e) {
        this.error = e.message || 'Failed to mark notification as read'
      }
    },

    async removeNotification(notificationId) {
      this.error = ''
      this.success = ''

      try {
        await deleteNotification(notificationId)
        this.success = 'Notification deleted.'
        await this.loadNotifications()
      } catch (e) {
        this.error = e.message || 'Failed to delete notification'
      }
    },

    formatDate(value) {
      if (!value) {
        return ''
      }

      return new Date(value).toLocaleString()
    },
  },
}
</script>

<style scoped>
.notifications-view {
  max-width: 920px;
  margin: 0 auto;
  padding: 20px;
}

.header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.eyebrow {
  text-transform: uppercase;
  letter-spacing: 0.12em;
  font-size: 12px;
  color: #6b7280;
  margin-bottom: 6px;
}

button {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  background: #2c7be5;
  color: white;
  cursor: pointer;
}

button:disabled {
  opacity: 0.7;
  cursor: default;
}

.list {
  display: grid;
  gap: 14px;
}

.notification-card {
  border: 1px solid #ddd;
  border-radius: 10px;
  padding: 18px;
  background: #fff;
}

.notification-card.unread {
  border-color: #2c7be5;
  background: #f7fbff;
}

.notification-top {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 10px;
}

.type {
  display: inline-block;
  margin-bottom: 6px;
  font-size: 12px;
  font-weight: 700;
  color: #6b7280;
  text-transform: uppercase;
}

.status {
  align-self: flex-start;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.status.read {
  background: #e8f5e9;
  color: #2e7d32;
}

.status.unread {
  background: #e8f1ff;
  color: #1d4ed8;
}

.message {
  color: #374151;
  margin-bottom: 10px;
  line-height: 1.5;
}

.meta {
  color: #6b7280;
  font-size: 13px;
  margin-bottom: 14px;
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.danger {
  background: #dc3545;
}

.error {
  color: #d9534f;
  margin-bottom: 12px;
}

.success {
  color: #198754;
  margin-bottom: 12px;
}

.empty {
  color: #6b7280;
}
</style>