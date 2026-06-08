<template>
  <div class="register">
    <h2>Create account</h2>

    <form @submit.prevent="submit" class="register-form">
      <input v-model="firstName" placeholder="First name" required />
      <input v-model="lastName" placeholder="Last name" required />
      <input v-model="email" type="email" placeholder="Email" required />
      <input v-model="password" type="password" placeholder="Password" required />
      <input v-model="phone" placeholder="Phone" />
      <input v-model="address" placeholder="Address" />

      <p v-if="error" class="error">{{ error }}</p>
      <p v-if="success" class="success">{{ success }}</p>

      <button type="submit" :disabled="loading">
        {{ loading ? 'Creating...' : 'Register' }}
      </button>
    </form>

    <p class="login-link">
      Already have an account?
      <router-link to="/login">Login</router-link>
    </p>
  </div>
</template>

<script>
import { register } from '../services/userService.js'

export default {
  name: 'RegisterView',

  data() {
    return {
      firstName: '',
      lastName: '',
      email: '',
      password: '',
      phone: '',
      address: '',
      error: '',
      success: '',
      loading: false,
    }
  },

  methods: {
    async submit() {
      this.error = ''
      this.success = ''
      this.loading = true

      try {
        await register(
            this.firstName,
            this.lastName,
            this.email,
            this.password,
            this.phone,
            this.address
        )

        this.success = 'Account created successfully. You can now log in.'

        setTimeout(() => {
          this.$router.push('/login')
        }, 1000)
      } catch (e) {
        this.error = e.message || 'Registration failed'
      } finally {
        this.loading = false
      }
    },
  },
}
</script>

<style scoped>
.register {
  max-width: 420px;
  margin: 60px auto;
  padding: 32px;
  border: 1px solid #ddd;
  border-radius: 8px;
  background: #fafafa;
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

input {
  padding: 9px 12px;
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

.error {
  color: #d9534f;
}

.success {
  color: #198754;
}

.login-link {
  margin-top: 16px;
  text-align: center;
}
</style>