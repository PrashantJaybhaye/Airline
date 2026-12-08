const API_BASE = '/api';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });

  const payload = await response.json().catch(() => null);

  if (!response.ok) {
    let message = payload?.message || `Request failed with status ${response.status}`;
    if (payload?.fieldErrors && Object.keys(payload.fieldErrors).length > 0) {
      const details = Object.entries(payload.fieldErrors)
        .map(([field, err]) => `${field}: ${err}`)
        .join(', ');
      message = `${message} (${details})`;
    }
    throw new Error(message);
  }

  return payload?.data;
}

export const airlineApi = {
  login: (credentials) =>
    request('/auth/login', {
      method: 'POST',
      body: JSON.stringify(credentials),
    }),

  getDashboardSummary: () => request('/dashboard/summary'),

  getFlights: () => request('/flights'),
  getFlightRoutes: () => request('/flights/routes'),
  searchFlights: (source, destination) =>
    request(
      `/flights/search?source=${encodeURIComponent(source)}&destination=${encodeURIComponent(destination)}`
    ),
  addFlight: (flight) =>
    request('/flights', {
      method: 'POST',
      body: JSON.stringify(flight),
    }),

  getCustomers: () => request('/customers'),
  getCustomerByAadhar: (aadhar) =>
    request(`/customers/${encodeURIComponent(aadhar)}`),
  addCustomer: (customer) =>
    request('/customers', {
      method: 'POST',
      body: JSON.stringify(customer),
    }),

  getBookings: () => request('/bookings'),
  getBookingByPnr: (pnr) => request(`/bookings/${encodeURIComponent(pnr)}`),
  bookFlight: (booking) =>
    request('/bookings', {
      method: 'POST',
      body: JSON.stringify(booking),
    }),

  getCancellations: () => request('/cancellations'),
  cancelTicket: (pnr) =>
    request('/cancellations', {
      method: 'POST',
      body: JSON.stringify({ pnr }),
    }),

  lookupRecord: (type, key) =>
    request(`/lookup?type=${encodeURIComponent(type)}&key=${encodeURIComponent(key)}`),
};
