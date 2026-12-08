import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { airlineApi } from '../api/airlineApi.js';

export default function BookFlightPage() {
  const [searchParams] = useSearchParams();
  const [aadhar, setAadhar] = useState(searchParams.get('aadhar') || '');
  const [customer, setCustomer] = useState(null);

  const [sources, setSources] = useState([]);
  const [destinations, setDestinations] = useState([]);
  const [source, setSource] = useState('');
  const [destination, setDestination] = useState('');

  const [matchingFlights, setMatchingFlights] = useState([]);
  const [selectedFlightCode, setSelectedFlightCode] = useState('');
  const [travelDate, setTravelDate] = useState('');

  const [bookingResult, setBookingResult] = useState(null);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    airlineApi
      .getFlightRoutes()
      .then((routes) => {
        const srcList = routes?.sources || [];
        const destList = routes?.destinations || [];
        setSources(srcList);
        setDestinations(destList);
        if (srcList.length > 0) setSource(srcList[0]);
        if (destList.length > 0) setDestination(destList[0]);
      })
      .catch((err) => setError(err.message));
  }, []);

  useEffect(() => {
    const prefillAadhar = searchParams.get('aadhar');
    if (prefillAadhar) {
      handleFetchCustomer(prefillAadhar);
    }
  }, [searchParams]);

  const handleFetchCustomer = async (targetAadhar = aadhar) => {
    setError('');
    setBookingResult(null);
    if (!targetAadhar.trim()) {
      setError('Please enter an Aadhar number.');
      return;
    }
    try {
      const data = await airlineApi.getCustomerByAadhar(targetAadhar.trim());
      setCustomer(data);
    } catch (err) {
      setCustomer(null);
      setError(err.message);
    }
  };

  const handleFetchFlights = async () => {
    setError('');
    setBookingResult(null);
    try {
      const data = await airlineApi.searchFlights(source, destination);
      setMatchingFlights(data || []);
      if (data && data.length > 0) {
        setSelectedFlightCode(data[0].flightCode);
      } else {
        setSelectedFlightCode('');
        setError(`No flights found from ${source} to ${destination}.`);
      }
    } catch (err) {
      setError(err.message);
    }
  };

  const handleBookFlight = async (e) => {
    e.preventDefault();
    setError('');
    setBookingResult(null);
    if (!customer) {
      setError('Please click "Fetch User" with a valid Aadhar first.');
      return;
    }
    if (!selectedFlightCode) {
      setError('Please click "Fetch Flights" to select a flight.');
      return;
    }
    setSubmitting(true);
    try {
      const created = await airlineApi.bookFlight({
        aadhar: customer.aadhar,
        source,
        destination,
        flightCode: selectedFlightCode,
        travelDate,
      });
      setBookingResult(created);
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  const selectedFlight = matchingFlights.find((f) => f.flightCode === selectedFlightCode);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Book Flight</h1>
          <p className="page-subtitle">
            Look up a passenger by Aadhar, choose a flight route, and confirm your booking
          </p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {bookingResult && (
        <div className="alert alert-success">
          <strong>Ticket Booked Successfully!</strong> PNR: <strong>{bookingResult.pnr}</strong> | Ticket:{' '}
          <strong>{bookingResult.ticket}</strong>{' '}
          <Link
            to={`/boarding-pass?pnr=${encodeURIComponent(bookingResult.pnr)}`}
            className="btn btn-primary btn-sm"
            style={{ marginLeft: '0.5rem' }}
          >
            View Boarding Pass
          </Link>
        </div>
      )}

      <div className="grid-2">
        <div className="card">
          <form onSubmit={handleBookFlight}>
            <div className="inline-row" style={{ marginBottom: '0.85rem' }}>
              <div className="form-group" style={{ flex: 1, marginBottom: 0 }}>
                <label>Aadhar Number</label>
                <input
                  type="text"
                  value={aadhar}
                  onChange={(e) => setAadhar(e.target.value)}
                  placeholder="e.g. 435383928382"
                  maxLength={20}
                />
              </div>
              <button
                type="button"
                className="btn btn-primary"
                onClick={() => handleFetchCustomer(aadhar)}
              >
                Fetch User
              </button>
            </div>

            {customer && (
              <div className="info-kv">
                <p><strong>Name:</strong> {customer.name}</p>
                <p><strong>Nationality:</strong> {customer.nationality}</p>
                <p><strong>Address:</strong> {customer.address}</p>
                <p><strong>Gender:</strong> {customer.gender}</p>
              </div>
            )}

            <div className="form-grid">
              <div className="form-group">
                <label>Source</label>
                <select value={source} onChange={(e) => setSource(e.target.value)}>
                  {sources.map((s) => (
                    <option key={s} value={s}>{s}</option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label>Destination</label>
                <select value={destination} onChange={(e) => setDestination(e.target.value)}>
                  {destinations.map((d) => (
                    <option key={d} value={d}>{d}</option>
                  ))}
                </select>
              </div>
            </div>

            <div style={{ marginBottom: '1rem' }}>
              <button type="button" className="btn btn-secondary" onClick={handleFetchFlights}>
                Fetch Flights
              </button>
            </div>

            {matchingFlights.length > 0 && (
              <div className="info-kv">
                <div className="form-group" style={{ marginBottom: '0.4rem' }}>
                  <label>Select Matching Flight</label>
                  <select
                    value={selectedFlightCode}
                    onChange={(e) => setSelectedFlightCode(e.target.value)}
                  >
                    {matchingFlights.map((f) => (
                      <option key={f.flightCode} value={f.flightCode}>
                        {f.flightName} ({f.flightCode}) - {f.source} to {f.destination}
                      </option>
                    ))}
                  </select>
                </div>
                {selectedFlight && (
                  <p>
                    <strong>Flight Name:</strong> {selectedFlight.flightName} |{' '}
                    <strong>Flight Code:</strong> {selectedFlight.flightCode}
                  </p>
                )}
              </div>
            )}

            <div className="form-group">
              <label>Date of Travel</label>
              <input
                type="date"
                value={travelDate}
                onChange={(e) => setTravelDate(e.target.value)}
                required
              />
            </div>

            <button type="submit" className="btn btn-accent" disabled={submitting}>
              {submitting ? 'Booking...' : 'Book Flight'}
            </button>
          </form>
        </div>

        <div className="card side-illustration">
          <img src="/images/details.jpg" alt="Flight Booking" />
          <p className="page-subtitle">
            Instant PNR and ticket generation upon booking confirmation.
          </p>
        </div>
      </div>
    </div>
  );
}
