import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { airlineApi } from '../api/airlineApi.js';

export default function CancelTicketPage() {
  const [searchParams] = useSearchParams();
  const [pnr, setPnr] = useState(searchParams.get('pnr') || '');
  const [preview, setPreview] = useState(null);
  const [cancellations, setCancellations] = useState([]);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [processing, setProcessing] = useState(false);

  const loadCancellations = async () => {
    try {
      const data = await airlineApi.getCancellations();
      setCancellations(data || []);
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    loadCancellations();
  }, []);

  const handleShowDetails = async (targetPnr = pnr) => {
    setError('');
    setMessage('');
    if (!targetPnr.trim()) {
      setError('Please enter a PNR number.');
      return;
    }
    try {
      const data = await airlineApi.getBookingByPnr(targetPnr.trim());
      setPreview(data);
    } catch (err) {
      setPreview(null);
      setError(err.message);
    }
  };

  useEffect(() => {
    const initialPnr = searchParams.get('pnr');
    if (initialPnr) {
      setPnr(initialPnr);
      handleShowDetails(initialPnr);
    }
  }, [searchParams]);

  const handleConfirmCancel = async () => {
    if (!preview) return;
    setProcessing(true);
    setError('');
    setMessage('');
    try {
      const cancelled = await airlineApi.cancelTicket(preview.pnr);
      setMessage(
        `Ticket ${cancelled.pnr} cancelled successfully. Cancellation No: ${cancelled.cancelNo}`
      );
      setPreview(null);
      setPnr('');
      await loadCancellations();
    } catch (err) {
      setError(err.message);
    } finally {
      setProcessing(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Ticket Cancellation</h1>
          <p className="page-subtitle">Look up an active reservation by PNR and cancel your booking</p>
        </div>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      <div className="grid-2">
        <div className="card">
          <div className="inline-row" style={{ marginBottom: '1rem' }}>
            <div className="form-group" style={{ flex: 1, marginBottom: 0 }}>
              <label htmlFor="cancelPnr">PNR Number</label>
              <input
                id="cancelPnr"
                type="text"
                value={pnr}
                onChange={(e) => setPnr(e.target.value)}
                placeholder="Enter PNR to cancel"
              />
            </div>
            <button type="button" className="btn btn-primary" onClick={() => handleShowDetails(pnr)}>
              Show Details
            </button>
          </div>

          {preview && (
            <div>
              <div className="info-kv">
                <p><strong>PNR:</strong> {preview.pnr}</p>
                <p><strong>Name:</strong> {preview.name}</p>
                <p><strong>Flight Code:</strong> {preview.flightCode}</p>
                <p><strong>Route:</strong> {preview.source} &rarr; {preview.destination}</p>
                <p><strong>Travel Date:</strong> {preview.travelDate}</p>
              </div>
              <button
                type="button"
                className="btn btn-accent"
                onClick={handleConfirmCancel}
                disabled={processing}
              >
                {processing ? 'Cancelling...' : 'Confirm Cancel'}
              </button>
            </div>
          )}
        </div>

        <div className="card side-illustration">
          <img src="/images/cancel.jpg" alt="Ticket Cancellation" />
          <p className="page-subtitle">
            Once cancelled, your cancellation reference number will appear in the history below.
          </p>
        </div>
      </div>

      <div className="card">
        <h3 style={{ marginTop: 0 }}>Cancellation History</h3>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>PNR</th>
                <th>Passenger Name</th>
                <th>Cancellation No</th>
                <th>Flight Code</th>
                <th>Travel Date</th>
              </tr>
            </thead>
            <tbody>
              {cancellations.length === 0 ? (
                <tr>
                  <td colSpan={5}>No cancellation records found.</td>
                </tr>
              ) : (
                cancellations.map((c, idx) => (
                  <tr key={`${c.pnr}-${idx}`}>
                    <td><span className="badge">{c.pnr}</span></td>
                    <td><strong>{c.name}</strong></td>
                    <td>{c.cancelNo}</td>
                    <td>{c.flightCode}</td>
                    <td>{c.travelDate}</td>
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
