import { NavLink } from 'react-router-dom';

const NAV_ITEMS = [
  { to: '/', label: 'Dashboard' },
  { to: '/flights', label: 'Flights' },
  { to: '/customers', label: 'Customers' },
  { to: '/book', label: 'Book Flight' },
  { to: '/journey', label: 'Journey Details' },
  { to: '/boarding-pass', label: 'Boarding Pass' },
  { to: '/cancel', label: 'Cancel Ticket' },
  { to: '/lookup', label: 'Quick Search' },
];

export default function Navbar({ username, onLogout }) {
  return (
    <header className="navbar">
      <div className="navbar-brand">
        <img src="/images/airindia.png" alt="Air India" />
        <span>Air India Management</span>
      </div>

      <nav className="navbar-links">
        {NAV_ITEMS.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.to === '/'}
            className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
          >
            {item.label}
          </NavLink>
        ))}
      </nav>

      <div className="navbar-user">
        <span>Signed in as <strong>{username}</strong></span>
        <button type="button" className="btn btn-secondary btn-sm" onClick={onLogout}>
          Logout
        </button>
      </div>
    </header>
  );
}
