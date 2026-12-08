import { useState } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar.jsx';
import LoginPage from './pages/LoginPage.jsx';
import DashboardPage from './pages/DashboardPage.jsx';
import FlightsPage from './pages/FlightsPage.jsx';
import CustomersPage from './pages/CustomersPage.jsx';
import BookFlightPage from './pages/BookFlightPage.jsx';
import JourneyDetailsPage from './pages/JourneyDetailsPage.jsx';
import BoardingPassPage from './pages/BoardingPassPage.jsx';
import CancelTicketPage from './pages/CancelTicketPage.jsx';
import LookupPage from './pages/LookupPage.jsx';

const AUTH_STORAGE_KEY = 'airline_auth_user';

export default function App() {
  const [username, setUsername] = useState(() => localStorage.getItem(AUTH_STORAGE_KEY) || '');

  const handleLoginSuccess = (loggedInUser) => {
    localStorage.setItem(AUTH_STORAGE_KEY, loggedInUser);
    setUsername(loggedInUser);
  };

  const handleLogout = () => {
    localStorage.removeItem(AUTH_STORAGE_KEY);
    setUsername('');
  };

  if (!username) {
    return (
      <Routes>
        <Route path="/login" element={<LoginPage onLoginSuccess={handleLoginSuccess} />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    );
  }

  return (
    <>
      <Navbar username={username} onLogout={handleLogout} />
      <main className="page-container">
        <Routes>
          <Route path="/" element={<DashboardPage />} />
          <Route path="/flights" element={<FlightsPage />} />
          <Route path="/customers" element={<CustomersPage />} />
          <Route path="/book" element={<BookFlightPage />} />
          <Route path="/journey" element={<JourneyDetailsPage />} />
          <Route path="/boarding-pass" element={<BoardingPassPage />} />
          <Route path="/cancel" element={<CancelTicketPage />} />
          <Route path="/lookup" element={<LookupPage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  );
}
