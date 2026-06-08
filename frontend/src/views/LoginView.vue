<template>
  <div class="login">
    <h2>Login</h2>

    <form @submit.prevent="submit" class="login-form">
      <div class="form-group">
        <label for="email">Email</label>
        <input id="email" v-model="email" type="email" placeholder="you@example.com" required />
      </div>

      <div class="form-group">
        <label for="password">Password</label>
        <input id="password" v-model="password" type="password" placeholder="Password" required />
      </div>

      <p v-if="error" class="error">{{ error }}</p>

      <button type="submit" :disabled="loading">
        {{ loading ? 'Logging in...' : 'Login' }}
      </button>
    </form>
  </div>
</template>

<script>
import { useAuthStore } from '../store/auth.js'

export default {
  name: 'LoginView',

  data() {
    return {
      email: '',
      password: '',
      error: '',
      loading: false,
    }
  },

  methods: {
    async submit() {
      this.error = ''
      this.loading = true
      const authStore = useAuthStore()
      await authStore.login(this.email, this.password)
        .then(() => { this.$router.push('/trips') })
        .catch((e) => { this.error = e.status === 401 ? 'Invalid username or password.' : e.message })
      this.loading = false
    },
  },
}
</script>

<style scoped>
.login {
  max-width: 400px;
  margin: 60px auto;
  padding: 32px;
  border: 1px solid #ddd;
  border-radius: 8px;
  background: #fafafa;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.form-group label {
  font-weight: bold;
  font-size: 14px;
}

input {
  padding: 8px 12px;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 14px;
}

.error {
  color: #d9534f;
  font-size: 14px;
  margin: 0;
}

button {
  padding: 10px;
  background: #2c7be5;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 15px;
}

button:disabled {
  background: #aaa;
  cursor: default;
}
</style>
