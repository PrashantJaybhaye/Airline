import { useState } from 'react';
import { Link } from 'react-router-dom';
import { airlineApi } from '../api/airlineApi.js';

const SEARCH_OPTIONS = [
  { value: 'FLIGHT', label: 'Flight (Flight Code)', placeholder: 'e.g. 1001' },
  { value: 'PASSENGER', label: 'Passenger (Aadhar Number)', placeholder: 'e.g. 435383928382' },
  { value: 'RESERVATION', label: 'Reservation (PNR)', placeholder: 'e.g. PNR-68235' },
  { value: 'CANCELLATION', label: 'Cancellation (PNR)', placeholder: 'e.g. PNR-508004' },
];

export default function LookupPage() {
  const [searchType, setSearchType] = useState('FLIGHT');
  const [searchKey, setSearchKey] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [searching, setSearching] = useState(false);

  const activeOption = SEARCH_OPTIONS.find((opt) => opt.value === searchType) || SEARCH_OPTIONS[0];

  const handleSearch = async (e) => {
    e.preventDefault();
    setError('');
    setResult(null);
    if (!searchKey.trim()) {
      setError('Please enter a reference ID to search.');
      return;
    }
    setSearching(true);
    try {
      const data = await airlineApi.lookupRecord(searchType, searchKey.trim());
      setResult(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setSearching(false);
    }
  };

  const renderRecordDetails = () => {
    if (!result || !result.record) return null;
    const rec = result.record;

    if (result.lookupType === 'FLIGHT') {
      return (
        <div className="info-kv">
          <p><strong>Flight Code:</strong> {rec.flightCode}</p>
          <p><strong>Flight Name:</strong> {rec.flightName}</p>
          <p><strong>Source:</strong> {rec.source}</p>
          <p><strong>Destination:</strong> {rec.destination}</p>
        </div>
      );
    }

    if (result.lookupType === 'PASSENGER') {
      return (
        <div>
          <div className="info-kv">
            <p><strong>Name:</strong> {rec.name}</p>
            <p><strong>Aadhar:</strong> {rec.aadhar}</p>
            <p><strong>Nationality:</strong> {rec.nationality}</p>
            <p><strong>Phone:</strong> {rec.phone}</p>
            <p><strong>Address:</strong> {rec.address}</p>
            <p><strong>Gender:</strong> {rec.gender}</p>
          </div>
          <Link to={`/book?aadhar=${encodeURIComponent(rec.aadhar)}`} className="btn btn-primary btn-sm">
            Book Flight for Passenger
          </Link>
        </div>
      );
    }

    if (result.lookupType === 'RESERVATION') {
      return (
        <div>
          <div className="info-kv">
            <p><strong>PNR:</strong> {rec.pnr}</p>
            <p><strong>Ticket:</strong> {rec.ticket}</p>
            <p><strong>Passenger:</strong> {rec.name} ({rec.nationality})</p>
            <p><strong>Flight:</strong> {rec.flightName} ({rec.flightCode})</p>
            <p><strong>Route:</strong> {rec.source} &rarr; {rec.destination}</p>
            <p><strong>Travel Date:</strong> {rec.travelDate}</p>
          </div>
          <div className="inline-row">
            <Link to={`/boarding-pass?pnr=${encodeURIComponent(rec.pnr)}`} className="btn btn-primary btn-sm">
              View Boarding Pass
            </Link>
            <Link to={`/cancel?pnr=${encodeURIComponent(rec.pnr)}`} className="btn btn-secondary btn-sm">
              Cancel Ticket
            </Link>
          </div>
        </div>
      );
    }

    if (result.lookupType === 'CANCELLATION') {
      return (
        <div className="info-kv">
          <p><strong>PNR:</strong> {rec.pnr}</p>
          <p><strong>Passenger Name:</strong> {rec.name}</p>
          <p><strong>Cancellation No:</strong> {rec.cancelNo}</p>
          <p><strong>Flight Code:</strong> {rec.flightCode}</p>
          <p><strong>Travel Date:</strong> {rec.travelDate}</p>
        </div>
      );
    }

    return null;
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Quick Search</h1>
          <p className="page-subtitle">
            Search for a flight, passenger, active reservation, or cancellation by reference number
          </p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card" style={{ maxWidth: '680px' }}>
        <form onSubmit={handleSearch}>
          <div className="form-grid">
            <div className="form-group">
              <label htmlFor="searchType">Record Type</label>
              <select
                id="searchType"
                value={searchType}
                onChange={(e) => {
                  setSearchType(e.target.value);
                  setResult(null);
                  setError('');
                }}
              >
                {SEARCH_OPTIONS.map((opt) => (
                  <option key={opt.value} value={opt.value}>{opt.label}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="searchKey">Reference Number</label>
              <input
                id="searchKey"
                type="text"
                value={searchKey}
                onChange={(e) => setSearchKey(e.target.value)}
                placeholder={activeOption.placeholder}
                required
              />
            </div>
          </div>

          <button type="submit" className="btn btn-primary" disabled={searching}>
            {searching ? 'Searching...' : 'Search'}
          </button>
        </form>

        {result && (
          <div style={{ marginTop: '1.25rem' }}>
            <h3 style={{ marginTop: 0, marginBottom: '0.75rem' }}>Search Result</h3>
            {renderRecordDetails()}
          </div>
        )}
      </div>
    </div>
  );
}
