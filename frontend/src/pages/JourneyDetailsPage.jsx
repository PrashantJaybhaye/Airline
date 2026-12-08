import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { airlineApi } from '../api/airlineApi.js';

export default function JourneyDetailsPage() {
  const [pnrQuery, setPnrQuery] = useState('');
  const [bookings, setBookings] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  const loadAllBookings = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await airlineApi.getBookings();
      setBookings(data || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAllBookings();
  }, []);

  const handleSearch = async (e) => {
    e.preventDefault();
    setError('');
    if (!pnrQuery.trim()) {
      await loadAllBookings();
      return;
    }
    setLoading(true);
    try {
      const record = await airlineApi.getBookingByPnr(pnrQuery.trim());
      setBookings(record ? [record] : []);
    } catch (err) {
      setBookings([]);
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Journey Details</h1>
          <p className="page-subtitle">Search reservations by PNR or browse all active tickets</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <form onSubmit={handleSearch} className="inline-row" style={{ marginBottom: '1rem' }}>
          <div className="form-group" style={{ minWidth: '240px', marginBottom: 0 }}>
            <label htmlFor="pnrSearch">PNR Number</label>
            <input
              id="pnrSearch"
              type="text"
              value={pnrQuery}
              onChange={(e) => setPnrQuery(e.target.value)}
              placeholder="e.g. PNR-68235"
            />
          </div>
          <button type="submit" className="btn btn-primary">
            Show Details
          </button>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => {
              setPnrQuery('');
              loadAllBookings();
            }}
          >
            Show All
          </button>
        </form>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>PNR</th>
                <th>Ticket</th>
                <th>Passenger</th>
                <th>Aadhar</th>
                <th>Flight</th>
                <th>Route</th>
                <th>Date</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan={8}>Loading reservations...</td>
                </tr>
              ) : bookings.length === 0 ? (
                <tr>
                  <td colSpan={8}>No reservation information found.</td>
                </tr>
              ) : (
                bookings.map((b) => (
                  <tr key={b.pnr}>
                    <td><span className="badge">{b.pnr}</span></td>
                    <td>{b.ticket}</td>
                    <td><strong>{b.name}</strong> ({b.nationality})</td>
                    <td>{b.aadhar}</td>
                    <td>{b.flightName} ({b.flightCode})</td>
                    <td>{b.source} &rarr; {b.destination}</td>
                    <td>{b.travelDate}</td>
                    <td className="inline-row">
                      <Link to={`/boarding-pass?pnr=${encodeURIComponent(b.pnr)}`} className="btn btn-primary btn-sm">
                        Pass
                      </Link>
                      <Link to={`/cancel?pnr=${encodeURIComponent(b.pnr)}`} className="btn btn-secondary btn-sm">
                        Cancel
                      </Link>
                    </td>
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
