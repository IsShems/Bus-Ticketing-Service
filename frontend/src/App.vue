<template>
  <div id="app">
    <nav>
      <span class="brand">Bus Ticketing</span>
      <router-link to="/trips">Search Trips</router-link>
      <router-link v-if="authStore.isLoggedIn" to="/user-details">My Profile</router-link>
      <router-link v-if="authStore.isLoggedIn" to="/notifications">Notifications</router-link>
      <router-link v-if="authStore.isAdmin" to="/admin">Admin</router-link>
      <router-link v-if="!authStore.isLoggedIn" to="/login">Login</router-link>
      <router-link v-if="!authStore.isLoggedIn" to="/register">Register</router-link>
      <button v-else class="logout-btn" @click="logout">
        {{ authStore.email }} — Logout
      </button>
    </nav>
    <main>
      <router-view />
    </main>
  </div>
</template>

<script>
import { useAuthStore } from './store/auth.js'

export default {
  name: 'App',

  computed: {
    authStore() {
      return useAuthStore()
    },
  },

  methods: {
    logout() {
      useAuthStore().logout()
      this.$router.push('/login')
    },
  },
}
</script>

<style>
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  font-family: Arial, sans-serif;
  background: #f5f5f5;
  color: #333;
}

nav {
  background: #1a3a5c;
  color: white;
  padding: 12px 24px;
  display: flex;
  align-items: center;
  gap: 20px;
}

nav .brand {
  font-weight: bold;
  font-size: 18px;
  margin-right: auto;
}

nav a {
  color: white;
  text-decoration: none;
  font-size: 14px;
  padding: 6px 12px;
  border-radius: 4px;
}

nav a:hover,
nav a.router-link-active {
  background: rgba(255, 255, 255, 0.15);
}

.logout-btn {
  background: transparent;
  border: 1px solid rgba(255,255,255,0.5);
  color: white;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
}

main {
  padding: 24px;
}
</style>
