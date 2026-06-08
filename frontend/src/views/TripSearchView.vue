<template>
  <div class="trip-search">
    <h2>Search Trips</h2>

    <div class="search-form">
      <div class="form-group">
        <label for="from">From</label>
        <select id="from" v-model="fromStation">
          <option value="">Any</option>
          <option v-for="loc in locations" :key="loc" :value="loc">{{ loc }}</option>
        </select>
      </div>

      <div class="form-group">
        <label for="to">To</label>
        <select id="to" v-model="toStation">
          <option value="">Any</option>
          <option v-for="loc in locations" :key="loc" :value="loc">{{ loc }}</option>
        </select>
      </div>

      <button @click="search" :disabled="loading">
        {{ loading ? 'Searching...' : 'Search' }}
      </button>
    </div>

    <p v-if="error" class="error">{{ error }}</p>

    <div v-if="trips.length > 0" class="results">
      <h3>{{ trips.length }} trip(s) found</h3>
      <div class="trip-card" v-for="trip in trips" :key="trip.id">
        <div class="trip-route">
          <strong>{{ trip.fromStation }}</strong> → <strong>{{ trip.toStation }}</strong>
        </div>
        <div class="trip-details">
          <span>{{ formatDate(trip.departureTime) }}</span>
          <span>Bus: {{ trip.busNumber }}</span>
          <span>Driver: {{ trip.driver }}</span>
          <span class="status" :class="trip.status.toLowerCase()">{{ trip.status }}</span>
        </div>
        <button
          v-if="authStore.isLoggedIn"
          class="book-btn"
          @click="bookTicket(trip.id)"
        >
          Book Ticket
        </button>
      </div>
    </div>

    <p v-else-if="searched && !loading" class="no-results">No trips found for the selected route.</p>

    <p v-if="bookingMessage" class="booking-message">{{ bookingMessage }}</p>
  </div>
</template>

<script>
import { getLocations, searchTrips } from '../services/routesService.js'
import { createTicket } from '../services/ticketService.js'
import { useAuthStore } from '../store/auth.js'

export default {
  name: 'TripSearchView',

  data() {
    return {
      locations: [],
      fromStation: '',
      toStation: '',
      trips: [],
      loading: false,
      error: '',
      searched: false,
      bookingMessage: '',
    }
  },

  computed: {
    authStore() {
      return useAuthStore()
    },
  },

  async mounted() {
    this.locations = await getLocations().catch((e) => {
      this.error = e.message
      return []
    })
  },

  methods: {
    async search() {
      this.error = ''
      this.bookingMessage = ''
      this.loading = true
      this.searched = false
      this.trips = await searchTrips(this.fromStation, this.toStation)
        .catch((e) => { this.error = e.message; return [] })
      this.loading = false
      this.searched = true
    },

    async bookTicket(tripId) {
      this.bookingMessage = ''
      await createTicket(this.authStore.userId, tripId, this.authStore.token)
        .then(() => { this.bookingMessage = 'Ticket booked successfully!' })
        .catch((e) => { this.bookingMessage = 'Booking failed: ' + e.message })
    },

    formatDate(dateTime) {
      if (!dateTime) return ''
      return new Date(dateTime).toLocaleString()
    },
  },
}
</script>

<style scoped>
.trip-search {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.search-form {
  display: flex;
  gap: 16px;
  align-items: flex-end;
  margin-bottom: 24px;
  flex-wrap: wrap;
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

select {
  padding: 8px 12px;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 14px;
  min-width: 160px;
}

button {
  padding: 8px 20px;
  background: #2c7be5;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

button:disabled {
  background: #aaa;
  cursor: default;
}

.error {
  color: #d9534f;
  margin-bottom: 12px;
}

.no-results {
  color: #666;
}

.results h3 {
  margin-bottom: 12px;
}

.trip-card {
  border: 1px solid #ddd;
  border-radius: 6px;
  padding: 16px;
  margin-bottom: 12px;
  background: #fafafa;
}

.trip-route {
  font-size: 16px;
  margin-bottom: 8px;
}

.trip-details {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #555;
  flex-wrap: wrap;
  margin-bottom: 8px;
}

.status {
  text-transform: uppercase;
  font-weight: bold;
}

.status.scheduled { color: #2c7be5; }
.status.cancelled { color: #d9534f; }
.status.completed { color: #5cb85c; }

.book-btn {
  background: #5cb85c;
  padding: 6px 14px;
  font-size: 13px;
}

.booking-message {
  margin-top: 12px;
  color: #5cb85c;
  font-weight: bold;
}
</style>
