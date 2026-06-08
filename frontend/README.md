# Bus Ticketing Frontend

Vue 3 web application for the Bus Ticketing Service. Communicates exclusively through the API Gateway at `http://localhost:8084/api`.

## Setup

```bash
npm install
npm run dev -- --host
```

Opens at **http://localhost:5174** with hot module reloading.

## Architecture

### Pages

- **Login** (`/login`): User authentication via JWT token
- **Trip Search** (`/trips`): Search trips by origin/destination, book tickets

### API Integration Layer

All API calls flow through a shared client ([src/services/apiClient.js](/src/services/apiClient.js)) that:

- **Manages authentication**: Automatically attaches Bearer token from localStorage
- **Handles 401 responses**: Clears token and redirects to login
- **Reports errors**: Surfaces network errors and API errors to UI
- **Routes through gateway**: Default base URL is `/api` (proxied by Vite to `localhost:8084`)

### Services

- **userService.js**: Login, registration, user queries
- **routesService.js**: Routes, trips, locations
- **ticketService.js**: Ticket creation, queries, cancellation

### State Management (Pinia)

- **auth.js**: Login state, token storage, user profile

## Development

### API Client

The core client ([src/services/apiClient.js](/src/services/apiClient.js)) provides:

```javascript
// Automatic token attachment
const data = await get('/trips')  // Bearer token added automatically

// Error handling with 401 redirect
try {
  await post('/tickets', { userId, tripId })
} catch (error) {
  // 401 errors auto-redirect to login
  console.error(error.message)  // 'Missing Authorization header' or custom message
}

// Network error feedback
try {
  await get('/locations')
} catch (error) {
  if (error.status === 0) {
    // Network unreachable
    console.log(error.message)  // 'Network error. Please check your connection.'
  }
}
```

### Adding New Features

1. **Create API call**: Add to `src/services/routesService.js` (or new file)
   ```javascript
   import { get, post } from './apiClient.js'

   export async function getTrips() {
     return get('/trips')
   }
   ```

2. **Use in component**: Import and call with error handling
   ```vue
   <script>
   import { getTrips } from '../services/routesService.js'

   export default {
     async mounted() {
       this.trips = await getTrips().catch(e => {
         this.error = e.message
         return []
       })
     }
   }
   </script>
   ```

## Deployment

### Production Build

```bash
npm run build
```

Output directory: `dist/`

Configure API base URL for production:

```bash
# In CI/deployment:
VITE_API_GATEWAY_URL=https://your-api-gateway.com/api npm run build
```

## Troubleshooting

### "Network error. Please check your connection."

- Ensure API Gateway is running: `./gradlew :api-gateway:bootRun`
- Check gateway logs for proxy errors
- Verify Vite dev server is running with `npm run dev`

### Login fails but POST to /auth/login via curl works

The browser frontend is blocked by the Vite proxy configuration:
- Hard refresh the page (`Ctrl+Shift+R` or `Cmd+Shift+R`)
- Check that Vite started with the `/api` proxy: `vite.config.js`

### Token not persisting after login

Check browser localStorage:
```javascript
// In browser console:
localStorage.getItem('bus_token')  // Should show JWT token
```

If empty:
- Login succeeded but token wasn't stored (check apiClient.js `setAuthToken`)
- Clear all localStorage and try again: `localStorage.clear()`

### CORS errors in browser console

If you see `Access-Control-Allow-Origin` errors:
- Ensure the Vite proxy is forwarding requests correctly
- Check that the gateway CORS config includes all necessary origins
- Restart Vite dev server: `npm run dev -- --host`

## Build System

- **Vite**: Module bundler with hot reload
- **Vue 3**: Progressive framework with Composition API support
- **Vue Router**: Client-side routing
- **Pinia**: State management

## Tech Stack

- Vue 3.5.32
- Vite 8.0.10
- Pinia 3.0.4
- Vue Router 5.0.6
- Fetch API (no axios)

## Project Structure

```
frontend/
├── src/
│   ├── components/          # Reusable Vue components
│   ├── views/               # Full-page components (Login, TripSearch)
│   ├── services/            # API integration layer
│   │   ├── apiClient.js     # Shared HTTP client with auth handling
│   │   ├── userService.js   # User & auth endpoints
│   │   ├── routesService.js # Routes & trips endpoints
│   │   ├── ticketService.js # Ticket endpoints
│   │   └── apiBaseUrls.js   # Centralized API base URL
│   ├── store/
│   │   └── auth.js          # Pinia auth state store
│   ├── router/
│   │   └── index.js         # Vue Router configuration
│   ├── App.vue              # Root component
│   ├── main.js              # Entry point
│   └── style.css            # Global styles
├── public/                  # Static assets
├── vite.config.js           # Vite config with /api proxy
├── package.json
└── README.md                # This file
```

## Links

- Main README: [/README.md](/README.md)
- API Gateway: http://localhost:8084/swagger-ui.html
- Vite Docs: https://vitejs.dev/
- Vue 3 Docs: https://vuejs.org/
