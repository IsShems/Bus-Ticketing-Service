import { createRouter, createWebHashHistory } from 'vue-router'
import TripSearchView from '../views/TripSearchView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import UserDetailsView from '../views/UserDetailsView.vue'
import NotificationsView from '../views/NotificationsView.vue'
import AdminView from '../views/AdminView.vue'

const routes = [
  { path: '/', redirect: '/trips' },
  { path: '/trips', name: 'trips', component: TripSearchView },
  { path: '/login', name: 'login', component: LoginView },
  { path: '/register', name: 'register', component: RegisterView },
  { path: '/user-details', name: 'user-details', component: UserDetailsView },
  { path: '/notifications', name: 'notifications', component: NotificationsView },
  { path: '/admin', name: 'admin', component: AdminView },
]

export default createRouter({
  history: createWebHashHistory(),
  routes,
})
