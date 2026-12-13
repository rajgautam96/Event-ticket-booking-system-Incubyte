import { useEffect, useState } from 'react';
import api from '../api/axiosClient.jsx';

const emptyForm = {
  eventCode: '',
  name: '',
  venue: '',
  category: 'Concert',
  dateTime: '',
  ticketPrice: '',
  seatsAvailable: '',
};

export default function AdminDashboard() {
  const [events, setEvents] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [seatInputs, setSeatInputs] = useState({});
  const [feedback, setFeedback] = useState({ type: '', text: '' });

  const loadEvents = async () => {
    try {
      const res = await api.get('/events/search');
      setEvents(res.data);
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => {
    loadEvents();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setFeedback({ type: '', text: '' });
    try {
      const payload = {
        ...form,
        ticketPrice: Number(form.ticketPrice),
        seatsAvailable: Number(form.seatsAvailable),
      };

      if (editingId) {
        await api.put(`/events/${editingId}`, payload);
        setFeedback({ type: 'success', text: 'Event updated successfully!' });
      } else {
        await api.post('/events', payload);
        setFeedback({ type: 'success', text: 'Event created successfully!' });
      }

      setForm(emptyForm);
      setEditingId(null);
      loadEvents();
    } catch (err) {
      setFeedback({
        type: 'error',
        text: err.response?.data?.message || 'Operation failed',
      });
    }
  };

  const handleEdit = (ev) => {
    setEditingId(ev.id);
    setForm({
      eventCode: ev.eventCode,
      name: ev.name,
      venue: ev.venue,
      category: ev.category,
      dateTime: ev.dateTime ? ev.dateTime.slice(0, 16) : '',
      ticketPrice: ev.ticketPrice,
      seatsAvailable: ev.seatsAvailable,
    });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this event permanently?')) return;
    try {
      await api.delete(`/events/${id}`);
      setFeedback({ type: 'success', text: 'Event deleted!' });
      loadEvents();
    } catch (err) {
      setFeedback({ type: 'error', text: err.response?.data?.message || 'Delete failed' });
    }
  };

  const handleAddSeats = async (id) => {
    const seats = Number(seatInputs[id]);
    if (!seats || seats < 1) return;
    try {
      await api.post(`/events/${id}/add-seats`, { seats });
      setSeatInputs({ ...seatInputs, [id]: '' });
      setFeedback({ type: 'success', text: `Added ${seats} seats!` });
      loadEvents();
    } catch (err) {
      setFeedback({ type: 'error', text: err.response?.data?.message || 'Failed to add seats' });
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <h1 className="text-3xl font-extrabold text-slate-900">Admin Event Management</h1>
      <p className="text-slate-500 mt-1">Create, edit, delete events, and manage seat inventory</p>

      {feedback.text && (
        <div
          className={`mt-5 p-4 rounded-xl text-sm ${
            feedback.type === 'success'
              ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
              : 'bg-rose-50 text-rose-700 border border-rose-200'
          }`}
        >
          {feedback.text}
        </div>
      )}

      {/* Add / Edit Event Form */}
      <form onSubmit={handleSubmit} className="mt-6 bg-white p-6 rounded-2xl shadow-sm border border-slate-200">
        <h2 className="text-lg font-bold text-slate-800 mb-4">
          {editingId ? 'Edit Event' : 'Add New Event'}
        </h2>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <input
            type="text"
            required
            placeholder="Event Code (e.g. EVT-301)"
            value={form.eventCode}
            onChange={(e) => setForm({ ...form, eventCode: e.target.value })}
            className="px-3.5 py-2.5 rounded-xl border border-slate-300 text-sm outline-none focus:ring-2 focus:ring-indigo-500"
          />
          <input
            type="text"
            required
            placeholder="Event Name"
            value={form.name}
            onChange={(e) => setForm({ ...form, name: e.target.value })}
            className="px-3.5 py-2.5 rounded-xl border border-slate-300 text-sm outline-none focus:ring-2 focus:ring-indigo-500"
          />
          <input
            type="text"
            required
            placeholder="Venue"
            value={form.venue}
            onChange={(e) => setForm({ ...form, venue: e.target.value })}
            className="px-3.5 py-2.5 rounded-xl border border-slate-300 text-sm outline-none focus:ring-2 focus:ring-indigo-500"
          />
          <select
            value={form.category}
            onChange={(e) => setForm({ ...form, category: e.target.value })}
            className="px-3.5 py-2.5 rounded-xl border border-slate-300 text-sm bg-white outline-none focus:ring-2 focus:ring-indigo-500"
          >
            <option value="Concert">Concert</option>
            <option value="Conference">Conference</option>
            <option value="Sports">Sports</option>
            <option value="Theatre">Theatre</option>
          </select>
          <input
            type="datetime-local"
            required
            value={form.dateTime}
            onChange={(e) => setForm({ ...form, dateTime: e.target.value })}
            className="px-3.5 py-2.5 rounded-xl border border-slate-300 text-sm outline-none focus:ring-2 focus:ring-indigo-500"
          />
          <input
            type="number"
            step="0.01"
            min="0"
            required
            placeholder="Ticket Price (₹)"
            value={form.ticketPrice}
            onChange={(e) => setForm({ ...form, ticketPrice: e.target.value })}
            className="px-3.5 py-2.5 rounded-xl border border-slate-300 text-sm outline-none focus:ring-2 focus:ring-indigo-500"
          />
          <input
            type="number"
            min="0"
            required
            placeholder="Available Seats"
            value={form.seatsAvailable}
            onChange={(e) => setForm({ ...form, seatsAvailable: e.target.value })}
            className="px-3.5 py-2.5 rounded-xl border border-slate-300 text-sm outline-none focus:ring-2 focus:ring-indigo-500"
          />
          <div className="flex gap-2">
            <button
              type="submit"
              className="flex-1 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold text-sm rounded-xl py-2.5 transition cursor-pointer"
            >
              {editingId ? 'Update' : 'Create Event'}
            </button>
            {editingId && (
              <button
                type="button"
                onClick={() => {
                  setEditingId(null);
                  setForm(emptyForm);
                }}
                className="px-3 bg-slate-200 hover:bg-slate-300 text-slate-700 text-sm rounded-xl cursor-pointer"
              >
                Cancel
              </button>
            )}
          </div>
        </div>
      </form>

      {/* Events Management Table */}
      <div className="mt-8 bg-white rounded-2xl shadow-sm border border-slate-200 overflow-x-auto">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50 border-b border-slate-200 text-slate-600 uppercase text-xs">
            <tr>
              <th className="px-4 py-3">Code</th>
              <th className="px-4 py-3">Event</th>
              <th className="px-4 py-3">Date & Time</th>
              <th className="px-4 py-3">Price</th>
              <th className="px-4 py-3">Seats</th>
              <th className="px-4 py-3">Add Seats</th>
              <th className="px-4 py-3 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {events.map((ev) => (
              <tr key={ev.id} className="hover:bg-slate-50">
                <td className="px-4 py-3 font-mono text-xs text-slate-500">{ev.eventCode}</td>
                <td className="px-4 py-3">
                  <p className="font-bold text-slate-900">{ev.name}</p>
                  <p className="text-xs text-slate-500">{ev.venue} • {ev.category}</p>
                </td>
                <td className="px-4 py-3 text-xs text-slate-600">
                  {new Date(ev.dateTime).toLocaleString()}
                </td>
                <td className="px-4 py-3 font-semibold">₹{ev.ticketPrice}</td>
                <td className="px-4 py-3 font-bold text-emerald-700">{ev.seatsAvailable}</td>
                <td className="px-4 py-3">
                  <div className="flex items-center gap-1.5">
                    <input
                      type="number"
                      min="1"
                      placeholder="+50"
                      value={seatInputs[ev.id] || ''}
                      onChange={(e) => setSeatInputs({ ...seatInputs, [ev.id]: e.target.value })}
                      className="w-20 px-2 py-1 rounded-lg border border-slate-300 text-xs"
                    />
                    <button
                      type="button"
                      onClick={() => handleAddSeats(ev.id)}
                      className="px-2.5 py-1 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-xs font-semibold cursor-pointer"
                    >
                      Add
                    </button>
                  </div>
                </td>
                <td className="px-4 py-3 text-right space-x-2">
                  <button
                    onClick={() => handleEdit(ev)}
                    className="px-3 py-1 bg-amber-100 text-amber-800 hover:bg-amber-200 rounded-lg text-xs font-semibold cursor-pointer"
                  >
                    Edit
                  </button>
                  <button
                    onClick={() => handleDelete(ev.id)}
                    className="px-3 py-1 bg-rose-100 text-rose-700 hover:bg-rose-200 rounded-lg text-xs font-semibold cursor-pointer"
                  >
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
