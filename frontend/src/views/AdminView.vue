<template>
  <div class="admin">
    <h2>Admin Panel</h2>

    <p v-if="!authStore.isAdmin" class="error">Access denied. Admin role required.</p>

    <template v-else>
      <div class="tabs">
        <button :class="{ active: tab === 'routes' }" @click="tab = 'routes'">Routes</button>
        <button :class="{ active: tab === 'trips' }" @click="tab = 'trips'">Trips</button>
      </div>

      <!-- Routes tab -->
      <section v-if="tab === 'routes'" class="panel">
        <h3>Create Route</h3>
        <p class="hint">Add stops in order. Arrival offset is minutes after the trip departure time (first stop is always 0).</p>

        <table class="stops-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Station</th>
              <th>Arrival offset from departure (min)</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(stop, i) in newRoute.stops" :key="i">
              <td>{{ i + 1 }}</td>
              <td><input v-model="stop.station" placeholder="Station name" class="stop-input" /></td>
              <td><input type="number" v-model.number="stop.arrivalOffsetMinutes" min="0" :disabled="i === 0" class="offset-input" /></td>
              <td>
                <button v-if="newRoute.stops.length > 2" class="danger sm" @click="removeStop(i)">✕</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div class="stops-actions">
          <button class="secondary sm" @click="addStop">+ Add Stop</button>
          <label class="checkbox-label">
            <input type="checkbox" v-model="newRoute.active" /> Active
          </label>
          <button @click="submitRoute" :disabled="routeLoading">
            {{ routeLoading ? 'Creating...' : 'Create Route' }}
          </button>
        </div>
        <p v-if="routeError" class="error">{{ routeError }}</p>
        <p v-if="routeSuccess" class="success">{{ routeSuccess }}</p>

        <h3>Existing Routes</h3>
        <p v-if="routesListLoading">Loading...</p>
        <table v-else-if="routes.length" class="data-table">
          <thead>
            <tr>
              <th>ID</th><th>From</th><th>To</th><th>Stops</th><th>Active</th><th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in routes" :key="r.id">
              <td>{{ r.id }}</td>
              <td>{{ r.departureCity }}</td>
              <td>{{ r.arrivalCity }}</td>
              <td>{{ r.totalDistanceStops }}</td>
              <td>{{ r.active ? 'Yes' : 'No' }}</td>
              <td>
                <button class="danger sm" @click="deactivateRoute(r.id)" :disabled="!r.active">
                  Deactivate
                </button>
              </td>
            </tr>
          </tbody>
        </table>
        <p v-else>No routes found.</p>
      </section>

      <!-- Trips tab -->
      <section v-if="tab === 'trips'" class="panel">
        <h3>Create Trip</h3>
        <div class="form-grid">
          <label>Route
            <select v-model="newTrip.routeId">
              <option value="">Select route</option>
              <option v-for="r in routes" :key="r.id" :value="r.id">
                {{ r.id }}: {{ r.departureCity }} → {{ r.arrivalCity }}
              </option>
            </select>
          </label>
          <label>Departure time
            <input type="datetime-local" v-model="newTrip.departureTime" />
          </label>
          <label>Bus number
            <input v-model="newTrip.busNumber" placeholder="e.g. BUS-42" />
          </label>
          <label>Driver
            <input v-model="newTrip.driver" placeholder="Driver name" />
          </label>
        </div>
        <button @click="submitTrip" :disabled="tripCreateLoading">
          {{ tripCreateLoading ? 'Creating...' : 'Create Trip' }}
        </button>
        <p v-if="tripError" class="error">{{ tripError }}</p>
        <p v-if="tripSuccess" class="success">{{ tripSuccess }}</p>

        <h3>All Trips</h3>
        <p v-if="tripsLoading">Loading...</p>
        <table v-else-if="trips.length" class="data-table">
          <thead>
            <tr>
              <th>ID</th><th>Route</th><th>Departure</th><th>Bus</th><th>Driver</th><th>Status</th><th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="t in trips" :key="t.id">
              <td>{{ t.id }}</td>
              <td>{{ t.fromStation }} → {{ t.toStation }}</td>
              <td>{{ formatDate(t.departureTime) }}</td>
              <td>
                <input v-if="editing === t.id" v-model="editForm.busNumber" class="inline-input" />
                <span v-else>{{ t.busNumber }}</span>
              </td>
              <td>
                <input v-if="editing === t.id" v-model="editForm.driver" class="inline-input" />
                <span v-else>{{ t.driver }}</span>
              </td>
              <td>
                <select v-if="editing === t.id" v-model="editForm.status" class="inline-input">
                  <option>SCHEDULED</option>
                  <option>CANCELLED</option>
                  <option>COMPLETED</option>
                </select>
                <span v-else :class="'status ' + t.status.toLowerCase()">{{ t.status }}</span>
              </td>
              <td class="actions-cell">
                <template v-if="editing === t.id">
                  <button class="sm" @click="saveTrip(t.id)">Save</button>
                  <button class="sm secondary" @click="editing = null">Cancel</button>
                </template>
                <button v-else class="sm" @click="startEdit(t)">Edit</button>
              </td>
            </tr>
          </tbody>
        </table>
        <p v-else>No trips found.</p>
      </section>
    </template>
  </div>
</template>

<script>
import { useAuthStore } from '../store/auth.js'
import { getRoutes, createRoute, getRouteStops, createTrip } from '../services/routesService.js'
import { put } from '../services/apiClient.js'

export default {
  name: 'AdminView',

  data() {
    return {
      tab: 'routes',
      routes: [],
      trips: [],
      routesListLoading: false,
      tripsLoading: false,
      routeLoading: false,
      tripCreateLoading: false,
      routeError: '',
      routeSuccess: '',
      tripError: '',
      tripSuccess: '',
      editing: null,
      editForm: { busNumber: '', driver: '', status: '' },
      newRoute: { stops: [{ station: '', arrivalOffsetMinutes: 0 }, { station: '', arrivalOffsetMinutes: 30 }], active: true },
      newTrip: { routeId: '', departureTime: '', busNumber: '', driver: '' },
    }
  },

  computed: {
    authStore() {
      return useAuthStore()
    },
  },

  async mounted() {
    if (this.authStore.isAdmin) {
      await this.loadRoutes()
      await this.loadTrips()
    }
  },

  methods: {
    async loadRoutes() {
      this.routesListLoading = true
      this.routes = await getRoutes().catch(() => [])
      this.routesListLoading = false
    },

    async loadTrips() {
      this.tripsLoading = true
      const { searchTrips } = await import('../services/routesService.js')
      this.trips = await searchTrips('', '').catch(() => [])
      this.tripsLoading = false
    },

    addStop() {
      const lastOffset = this.newRoute.stops[this.newRoute.stops.length - 1]?.arrivalOffsetMinutes ?? 0
      this.newRoute.stops.push({ station: '', arrivalOffsetMinutes: lastOffset + 30 })
    },

    removeStop(index) {
      this.newRoute.stops.splice(index, 1)
    },

    async submitRoute() {
      this.routeError = ''
      this.routeSuccess = ''
      const filledStops = this.newRoute.stops.filter(s => s.station.trim())
      if (filledStops.length < 2) {
        this.routeError = 'Please enter at least 2 stations.'
        return
      }
      this.routeLoading = true
      const stops = filledStops.map((s, i) => ({
        station: s.station.trim(),
        stopOrder: i + 1,
        arrivalOffsetMinutes: i === 0 ? 0 : s.arrivalOffsetMinutes,
      }))
      try {
        await createRoute({ active: this.newRoute.active, stops })
        this.routeSuccess = 'Route created successfully.'
        this.newRoute.stops = [{ station: '', arrivalOffsetMinutes: 0 }, { station: '', arrivalOffsetMinutes: 30 }]
        await this.loadRoutes()
      } catch (e) {
        this.routeError = e.message || 'Failed to create route.'
      } finally {
        this.routeLoading = false
      }
    },

    async deactivateRoute(routeId) {
      this.routeError = ''
      try {
        const { del } = await import('../services/apiClient.js')
        await del(`/routes/${routeId}`)
        this.routeSuccess = `Route ${routeId} deactivated.`
        await this.loadRoutes()
      } catch (e) {
        this.routeError = e.message || 'Failed to deactivate route.'
      }
    },

    async submitTrip() {
      this.tripError = ''
      this.tripSuccess = ''
      if (!this.newTrip.routeId || !this.newTrip.departureTime || !this.newTrip.busNumber || !this.newTrip.driver) {
        this.tripError = 'All fields are required.'
        return
      }
      this.tripCreateLoading = true
      try {
        await createTrip({
          routeId: Number(this.newTrip.routeId),
          departureTime: this.newTrip.departureTime,
          busNumber: this.newTrip.busNumber,
          driver: this.newTrip.driver,
        })
        this.tripSuccess = 'Trip created successfully.'
        this.newTrip = { routeId: '', departureTime: '', busNumber: '', driver: '' }
        await this.loadTrips()
      } catch (e) {
        this.tripError = e.message || 'Failed to create trip.'
      } finally {
        this.tripCreateLoading = false
      }
    },

    startEdit(trip) {
      this.editing = trip.id
      this.editForm = { busNumber: trip.busNumber, driver: trip.driver, status: trip.status }
    },

    async saveTrip(tripId) {
      try {
        await put(`/trips/${tripId}`, this.editForm)
        this.editing = null
        await this.loadTrips()
      } catch (e) {
        this.tripError = e.message || 'Failed to update trip.'
      }
    },

    formatDate(dt) {
      return dt ? new Date(dt).toLocaleString() : ''
    },
  },
}
</script>

<style scoped>
.admin {
  max-width: 960px;
  margin: 0 auto;
  padding: 20px;
}

.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.tabs button {
  padding: 8px 20px;
  border: 1px solid #ccc;
  background: #f5f5f5;
  color: #333;
  border-radius: 4px;
  cursor: pointer;
}

.tabs button.active {
  background: #1a3a5c;
  color: white;
  border-color: #1a3a5c;
}

.panel h3 {
  margin: 20px 0 10px;
}

.hint {
  font-size: 13px;
  color: #666;
  margin-bottom: 10px;
}

.stops-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 10px;
  font-size: 14px;
}

.stops-table th, .stops-table td {
  padding: 6px 8px;
  border-bottom: 1px solid #eee;
  text-align: left;
}

.stops-table th {
  background: #f0f4f8;
  font-weight: bold;
}

.stop-input {
  width: 200px;
  padding: 6px 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.offset-input {
  width: 80px;
  padding: 6px 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.offset-input:disabled {
  background: #f5f5f5;
  color: #999;
}

.stops-actions {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 16px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 14px;
}

.form-grid label {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 13px;
  font-weight: bold;
}

.form-grid input,
.form-grid select {
  padding: 8px 10px;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 14px;
  font-weight: normal;
}

button {
  padding: 8px 18px;
  background: #2c7be5;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

button:disabled {
  background: #aaa;
  cursor: default;
}

button.secondary {
  background: #6c757d;
}

button.danger {
  background: #dc3545;
}

button.sm {
  padding: 4px 10px;
  font-size: 12px;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
  margin-top: 8px;
}

.data-table th,
.data-table td {
  text-align: left;
  padding: 8px 10px;
  border-bottom: 1px solid #eee;
}

.data-table th {
  background: #f0f4f8;
  font-weight: bold;
}

.inline-input {
  width: 100px;
  padding: 4px 6px;
  border: 1px solid #ccc;
  border-radius: 3px;
}

.actions-cell {
  display: flex;
  gap: 6px;
  align-items: center;
}

.status { font-weight: bold; text-transform: uppercase; }
.status.scheduled { color: #2c7be5; }
.status.cancelled { color: #dc3545; }
.status.completed { color: #198754; }

.error { color: #d9534f; margin: 8px 0; }
.success { color: #198754; margin: 8px 0; }
</style>
