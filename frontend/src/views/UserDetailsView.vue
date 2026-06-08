<template>
  <div class="user-details">
    <h2>User Details</h2>

    <p v-if="loading">Loading...</p>
    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="success" class="success">{{ success }}</p>

    <form v-if="user" @submit.prevent="save" class="card">
      <div class="form-group">
        <label>First name</label>
        <input v-model="user.firstName" required />
      </div>

      <div class="form-group">
        <label>Last name</label>
        <input v-model="user.lastName" required />
      </div>

      <div class="form-group">
        <label>Email</label>
        <input v-model="user.email" type="email" required />
      </div>

      <div class="form-group">
        <label>Phone</label>
        <input v-model="user.phone" />
      </div>

      <div class="form-group">
        <label>Address</label>
        <input v-model="user.address" />
      </div>

      <button type="submit" :disabled="saving">
        {{ saving ? 'Saving...' : 'Update Profile' }}
      </button>

      <button
          type="button"
          class="password-button"
          @click="showPasswordForm = !showPasswordForm"
      >
        {{ showPasswordForm ? 'Cancel Password Change' : 'Change Password' }}
      </button>

      <button type="button" class="delete-button" @click="deleteAccount">
        Delete Account
      </button>

      <div v-if="showPasswordForm" class="password-form">
        <div class="form-group">
          <label>Current password</label>
          <input v-model="passwordForm.currentPassword" type="password" required />
        </div>

        <div class="form-group">
          <label>New password</label>
          <input v-model="passwordForm.newPassword" type="password" required />
        </div>

        <button
            type="button"
            class="save-password-button"
            @click="changePassword"
            :disabled="changingPassword"
        >
          {{ changingPassword ? 'Saving...' : 'Save New Password' }}
        </button>
      </div>
    </form>
  </div>
</template>

<script>
import { useAuthStore } from '../store/auth.js'
import {
  getUserById,
  updateUser,
  changePassword,
  deleteUser,
} from '../services/userService.js'

export default {
  name: 'UserDetailsView',

  data() {
    return {
      user: null,
      originalEmail: '',
      loading: false,
      saving: false,
      changingPassword: false,
      error: '',
      success: '',
      showPasswordForm: false,
      passwordForm: {
        currentPassword: '',
        newPassword: '',
      },
    }
  },

  async mounted() {
    this.loading = true

    try {
      const authStore = useAuthStore()
      const userId = authStore.userId || localStorage.getItem('bus_user_id')

      if (!userId) {
        this.error = 'No user ID found. Please log in again.'
        return
      }

      this.user = await getUserById(userId)
      this.originalEmail = this.user.email
    } catch (e) {
      this.error = e.message || 'Failed to load user details'
    } finally {
      this.loading = false
    }
  },

  methods: {
    async save() {
      this.error = ''
      this.success = ''
      this.saving = true

      try {
        const emailChanged = this.originalEmail !== this.user.email

        const updatedUser = await updateUser(this.user.id, {
          firstName: this.user.firstName,
          lastName: this.user.lastName,
          email: this.user.email,
          phone: this.user.phone,
          address: this.user.address,
        })

        this.user = updatedUser
        this.originalEmail = updatedUser.email

        if (emailChanged) {
          this.success = 'Email updated successfully. Please log in again.'

          const authStore = useAuthStore()
          authStore.logout()

          setTimeout(() => {
            this.$router.push('/login')
          }, 1000)

          return
        }

        this.success = 'Profile updated successfully.'
      } catch (e) {
        this.error = e.message || 'Failed to update profile'
      } finally {
        this.saving = false
      }
    },

    async changePassword() {
      this.error = ''
      this.success = ''
      this.changingPassword = true

      try {
        await changePassword(this.user.id, this.passwordForm)

        this.passwordForm.currentPassword = ''
        this.passwordForm.newPassword = ''
        this.showPasswordForm = false

        this.success = 'Password updated successfully. Please log in again.'

        const authStore = useAuthStore()
        authStore.logout()

        setTimeout(() => {
          this.$router.push('/login')
        }, 1000)
      } catch (e) {
        this.error = e.message || 'Failed to update password'
      } finally {
        this.changingPassword = false
      }
    },

    async deleteAccount() {
      const confirmed = confirm(
          'Are you sure you want to permanently delete your account?'
      )

      if (!confirmed) return

      this.error = ''
      this.success = ''

      try {
        await deleteUser(this.user.id)

        const authStore = useAuthStore()
        authStore.logout()

        this.$router.push('/login')
      } catch (e) {
        this.error = e.message || 'Failed to delete account'
      }
    },
  },
}
</script>

<style scoped>
.user-details {
  max-width: 520px;
  margin: 60px auto;
  padding: 32px;
}

.card {
  display: flex;
  flex-direction: column;
  gap: 16px;
  text-align: left;
  padding: 24px;
  border: 1px solid #ddd;
  border-radius: 8px;
  background: #fafafa;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

input {
  padding: 8px 12px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

button {
  padding: 10px;
  background: #2c7be5;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

button:disabled {
  background: #aaa;
}

.password-button,
.save-password-button {
  background: #dc3545;
}

.password-button:hover,
.save-password-button:hover {
  background: #bb2d3b;
}

.delete-button {
  background: #6c757d;
  color: white;
  display: block;
  width: 100%;
}

.delete-button:hover {
  background: #5c636a;
}

.password-form {
  margin-top: 8px;
  padding-top: 16px;
  border-top: 1px solid #ddd;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.error {
  color: #d9534f;
}

.success {
  color: #198754;
}
</style>