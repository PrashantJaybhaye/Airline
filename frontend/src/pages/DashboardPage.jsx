import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { airlineApi } from '../api/airlineApi.js';

const QUICK_ACTIONS = [
  { to: '/flights', title: 'Flight Details', desc: 'View available routes and add new flights.' },
  { to: '/customers', title: 'Customer Details', desc: 'Register passengers and inspect customer records.' },
  { to: '/book', title: 'Book Flight', desc: 'Fetch passenger & route details and generate PNR.' },
  { to: '/journey', title: 'Journey Details', desc: 'Look up reservations by PNR or browse bookings.' },
  { to: '/boarding-pass', title: 'Boarding Pass', desc: 'Generate and print an Air India boarding pass.' },
  { to: '/cancel', title: 'Cancel Ticket', desc: 'Cancel an active PNR and view cancellation history.' },
  { to: '/lookup', title: 'Quick Search', desc: 'Find a flight, passenger, reservation, or cancelled ticket.' },
];

export default function DashboardPage() {
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    airlineApi
      .getDashboardSummary()
      .then(setSummary)
      .catch((err) => setError(err.message));
  }, []);

  return (
    <div>
      <section className="hero-banner">
        <img src="/images/front.jpg" alt="Air India Fleet" />
        <div className="hero-content">
          <h1>AIR INDIA WELCOMES YOU</h1>
          <p>Airline Reservation &amp; Operations Portal</p>
        </div>
      </section>

      {error && <div className="alert alert-error">{error}</div>}

      <section className="stats-grid">
        <div className="stat-card">
          <div className="stat-label">Total Flights</div>
          <div className="stat-value">{summary ? summary.totalFlights : '—'}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Registered Customers</div>
          <div className="stat-value">{summary ? summary.totalCustomers : '—'}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Active Reservations</div>
          <div className="stat-value">{summary ? summary.activeReservations : '—'}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Cancelled Tickets</div>
          <div className="stat-value">{summary ? summary.cancelledTickets : '—'}</div>
        </div>
      </section>

      <div className="page-header">
        <div>
          <h2 className="page-title">Quick Navigation</h2>
          <p className="page-subtitle">Choose an airline operation below</p>
        </div>
      </div>

      <section className="actions-grid">
        {QUICK_ACTIONS.map((action) => (
          <Link key={action.to} to={action.to} className="action-card">
            <h3>{action.title}</h3>
            <p>{action.desc}</p>
          </Link>
        ))}
      </section>
    </div>
  );
}
