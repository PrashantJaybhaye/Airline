import { useEffect, useState } from 'react';
import { airlineApi } from '../api/airlineApi.js';

export default function FlightsPage() {
  const [flights, setFlights] = useState([]);
  const [filterText, setFilterText] = useState('');
  const [showAddForm, setShowAddForm] = useState(false);
  const [form, setForm] = useState({ flightCode: '', flightName: '', source: '', destination: '' });
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  const loadFlights = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await airlineApi.getFlights();
      setFlights(data || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadFlights();
  }, []);

  const handleAddFlight = async (e) => {
    e.preventDefault();
    setMessage('');
    setError('');
    try {
      await airlineApi.addFlight(form);
      setMessage(`Flight ${form.flightCode} (${form.flightName}) added successfully.`);
      setForm({ flightCode: '', flightName: '', source: '', destination: '' });
      setShowAddForm(false);
      await loadFlights();
    } catch (err) {
      setError(err.message);
    }
  };

  const filtered = flights.filter((f) => {
    const q = filterText.trim().toLowerCase();
    if (!q) return true;
    return (
      f.flightCode?.toLowerCase().includes(q) ||
      f.flightName?.toLowerCase().includes(q) ||
      f.source?.toLowerCase().includes(q) ||
      f.destination?.toLowerCase().includes(q)
    );
  });

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Flight Information</h1>
          <p className="page-subtitle">View available flight schedules and add new routes</p>
        </div>
        <button
          type="button"
          className="btn btn-accent"
          onClick={() => setShowAddForm((prev) => !prev)}
        >
          {showAddForm ? 'Close Form' : '+ Add Flight'}
        </button>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      {showAddForm && (
        <div className="card">
          <h3 style={{ marginTop: 0 }}>Add New Flight</h3>
          <form onSubmit={handleAddFlight}>
            <div className="form-grid">
              <div className="form-group">
                <label>Flight Code</label>
                <input
                  type="text"
                  value={form.flightCode}
                  onChange={(e) => setForm({ ...form, flightCode: e.target.value })}
                  placeholder="e.g. 1006"
                  maxLength={20}
                  required
                />
              </div>
              <div className="form-group">
                <label>Flight Name</label>
                <input
                  type="text"
                  value={form.flightName}
                  onChange={(e) => setForm({ ...form, flightName: e.target.value })}
                  placeholder="e.g. AI-2025"
                  maxLength={15}
                  required
                />
              </div>
              <div className="form-group">
                <label>Source</label>
                <input
                  type="text"
                  value={form.source}
                  onChange={(e) => setForm({ ...form, source: e.target.value })}
                  placeholder="e.g. Delhi"
                  maxLength={30}
                  required
                />
              </div>
              <div className="form-group">
                <label>Destination</label>
                <input
                  type="text"
                  value={form.destination}
                  onChange={(e) => setForm({ ...form, destination: e.target.value })}
                  placeholder="e.g. Bengaluru"
                  maxLength={30}
                  required
                />
              </div>
            </div>
            <button type="submit" className="btn btn-primary">
              Save Flight
            </button>
          </form>
        </div>
      )}

      <div className="card">
        <div className="form-group" style={{ maxWidth: '340px' }}>
          <label htmlFor="flightFilter">Filter Flights</label>
          <input
            id="flightFilter"
            type="text"
            value={filterText}
            onChange={(e) => setFilterText(e.target.value)}
            placeholder="Search by code, name, source, destination..."
          />
        </div>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Flight Code</th>
                <th>Flight Name</th>
                <th>Source</th>
                <th>Destination</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan={4}>Loading flights...</td>
                </tr>
              ) : filtered.length === 0 ? (
                <tr>
                  <td colSpan={4}>No matching flights found.</td>
                </tr>
              ) : (
                filtered.map((flight) => (
                  <tr key={flight.flightCode}>
                    <td><span className="badge">{flight.flightCode}</span></td>
                    <td><strong>{flight.flightName}</strong></td>
                    <td>{flight.source}</td>
                    <td>{flight.destination}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
