import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { airlineApi } from '../api/airlineApi.js';

export default function BoardingPassPage() {
  const [searchParams] = useSearchParams();
  const [pnr, setPnr] = useState(searchParams.get('pnr') || '');
  const [passData, setPassData] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const fetchPass = async (targetPnr) => {
    if (!targetPnr.trim()) {
      setError('Please enter a PNR number.');
      return;
    }
    setLoading(true);
    setError('');
    try {
      const data = await airlineApi.getBookingByPnr(targetPnr.trim());
      setPassData(data);
    } catch (err) {
      setPassData(null);
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const initialPnr = searchParams.get('pnr');
    if (initialPnr) {
      setPnr(initialPnr);
      fetchPass(initialPnr);
    }
  }, [searchParams]);

  const handleSubmit = (e) => {
    e.preventDefault();
    fetchPass(pnr);
  };

  return (
    <div>
      <div className="page-header no-print">
        <div>
          <h1 className="page-title">Boarding Pass</h1>
          <p className="page-subtitle">Enter PNR to display and print the boarding pass</p>
        </div>
      </div>

      <div className="card no-print">
        <form onSubmit={handleSubmit} className="inline-row">
          <div className="form-group" style={{ minWidth: '240px', marginBottom: 0 }}>
            <label htmlFor="bpPnr">PNR Number</label>
            <input
              id="bpPnr"
              type="text"
              value={pnr}
              onChange={(e) => setPnr(e.target.value)}
              placeholder="e.g. PNR-68235"
              required
            />
          </div>
          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? 'Loading...' : 'Enter'}
          </button>
          {passData && (
            <button type="button" className="btn btn-secondary" onClick={() => window.print()}>
              Print Pass
            </button>
          )}
        </form>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {passData && (
        <div className="boarding-pass">
          <div className="boarding-pass-head">
            <div>
              <h2 style={{ margin: 0, letterSpacing: '1px' }}>AIR INDIA</h2>
              <div style={{ fontSize: '0.88rem', opacity: 0.85 }}>BOARDING PASS</div>
            </div>
            <img src="/images/airindia.png" alt="Air India Logo" />
          </div>

          <div className="boarding-pass-body">
            <div>
              <div className="bp-field-label">PNR</div>
              <div className="bp-field-value">{passData.pnr}</div>
            </div>
            <div>
              <div className="bp-field-label">Ticket Number</div>
              <div className="bp-field-value">{passData.ticket}</div>
            </div>
            <div>
              <div className="bp-field-label">Passenger Name</div>
              <div className="bp-field-value">{passData.name}</div>
            </div>
            <div>
              <div className="bp-field-label">Nationality</div>
              <div className="bp-field-value">{passData.nationality}</div>
            </div>
            <div>
              <div className="bp-field-label">From (SRC)</div>
              <div className="bp-field-value">{passData.source}</div>
            </div>
            <div>
              <div className="bp-field-label">To (DEST)</div>
              <div className="bp-field-value">{passData.destination}</div>
            </div>
            <div>
              <div className="bp-field-label">Flight Name</div>
              <div className="bp-field-value">{passData.flightName}</div>
            </div>
            <div>
              <div className="bp-field-label">Flight Code</div>
              <div className="bp-field-value">{passData.flightCode}</div>
            </div>
            <div>
              <div className="bp-field-label">Travel Date</div>
              <div className="bp-field-value">{passData.travelDate}</div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
