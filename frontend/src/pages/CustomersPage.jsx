import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { airlineApi } from '../api/airlineApi.js';

const INITIAL_FORM = {
  name: '',
  nationality: '',
  aadhar: '',
  address: '',
  gender: 'Male',
  phone: '',
};

export default function CustomersPage() {
  const [form, setForm] = useState(INITIAL_FORM);
  const [customers, setCustomers] = useState([]);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const loadCustomers = async () => {
    try {
      const data = await airlineApi.getCustomers();
      setCustomers(data || []);
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    loadCustomers();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage('');
    setError('');
    setSaving(true);
    try {
      const created = await airlineApi.addCustomer(form);
      setMessage(`Customer "${created.name}" added successfully.`);
      setForm(INITIAL_FORM);
      await loadCustomers();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Customer Details</h1>
          <p className="page-subtitle">Add passengers and view registered customer profiles</p>
        </div>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      <div className="grid-2">
        <div className="card">
          <h3 style={{ marginTop: 0 }}>Add Customer Details</h3>
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Name</label>
              <input
                type="text"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                maxLength={20}
                required
              />
            </div>

            <div className="form-group">
              <label>Nationality</label>
              <input
                type="text"
                value={form.nationality}
                onChange={(e) => setForm({ ...form, nationality: e.target.value })}
                maxLength={20}
                required
              />
            </div>

            <div className="form-group">
              <label>Aadhar Number</label>
              <input
                type="text"
                value={form.aadhar}
                onChange={(e) => setForm({ ...form, aadhar: e.target.value })}
                maxLength={20}
                required
              />
            </div>

            <div className="form-group">
              <label>Address</label>
              <input
                type="text"
                value={form.address}
                onChange={(e) => setForm({ ...form, address: e.target.value })}
                maxLength={50}
                required
              />
            </div>

            <div className="form-group">
              <label>Gender</label>
              <div className="radio-row">
                <label>
                  <input
                    type="radio"
                    name="gender"
                    value="Male"
                    checked={form.gender === 'Male'}
                    onChange={(e) => setForm({ ...form, gender: e.target.value })}
                  />
                  Male
                </label>
                <label>
                  <input
                    type="radio"
                    name="gender"
                    value="Female"
                    checked={form.gender === 'Female'}
                    onChange={(e) => setForm({ ...form, gender: e.target.value })}
                  />
                  Female
                </label>
              </div>
            </div>

            <div className="form-group">
              <label>Phone</label>
              <input
                type="text"
                value={form.phone}
                onChange={(e) => setForm({ ...form, phone: e.target.value })}
                maxLength={15}
                required
              />
            </div>

            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving...' : 'SAVE'}
            </button>
          </form>
        </div>

        <div className="card side-illustration">
          <img src="/images/emp.png" alt="Passenger Profile" />
          <p className="page-subtitle">
            Registered customers can be immediately looked up by Aadhar when booking a flight.
          </p>
        </div>
      </div>

      <div className="card">
        <h3 style={{ marginTop: 0 }}>Registered Customers</h3>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Aadhar</th>
                <th>Name</th>
                <th>Nationality</th>
                <th>Phone</th>
                <th>Address</th>
                <th>Gender</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {customers.length === 0 ? (
                <tr>
                  <td colSpan={7}>No customers found.</td>
                </tr>
              ) : (
                customers.map((c, idx) => (
                  <tr key={`${c.aadhar}-${idx}`}>
                    <td><span className="badge">{c.aadhar}</span></td>
                    <td><strong>{c.name}</strong></td>
                    <td>{c.nationality}</td>
                    <td>{c.phone}</td>
                    <td>{c.address}</td>
                    <td>{c.gender}</td>
                    <td>
                      <Link to={`/book?aadhar=${encodeURIComponent(c.aadhar)}`} className="btn btn-secondary btn-sm">
                        Book Flight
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
