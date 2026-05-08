import { createRouter, createWebHashHistory } from 'vue-router'
import TripSearchView from '../views/TripSearchView.vue'
import LoginView from '../views/LoginView.vue'

const routes = [
  { path: '/', redirect: '/trips' },
  { path: '/trips', name: 'trips', component: TripSearchView },
  { path: '/login', name: 'login', component: LoginView },
]

export default createRouter({
  history: createWebHashHistory(),
  routes,
})
