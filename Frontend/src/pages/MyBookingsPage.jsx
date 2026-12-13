import { useEffect, useState } from 'react';
import api from '../api/axiosClient.jsx';

export default function MyBookingsPage() {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState({ type: '', text: '' });

  const fetchBookings = async () => {
    setLoading(true);
    try {
      const res = await api.get('/bookings/me');
      setBookings(res.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBookings();
  }, []);

  const handleCancel = async (bookingId) => {
    if (!window.confirm('Are you sure you want to cancel this booking?')) return;
    setMessage({ type: '', text: '' });
    try {
      await api.post(`/bookings/${bookingId}/cancel`);
      setMessage({ type: 'success', text: 'Booking cancelled and seats restored!' });
      fetchBookings();
    } catch (err) {
      setMessage({
        type: 'error',
        text: err.response?.data?.message || 'Unable to cancel booking',
      });
    }
  };

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <h1 className="text-3xl font-extrabold text-slate-900">My Bookings</h1>
      <p className="text-slate-500 mt-1">Manage your confirmed and past event tickets</p>

      {message.text && (
        <div
          className={`mt-5 p-4 rounded-xl text-sm ${
            message.type === 'success'
              ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
              : 'bg-rose-50 text-rose-700 border border-rose-200'
          }`}
        >
          {message.text}
        </div>
      )}

      {loading ? (
        <div className="text-center py-16 text-slate-500">Loading your bookings...</div>
      ) : bookings.length === 0 ? (
        <div className="mt-8 text-center py-16 bg-white rounded-2xl border border-slate-200 text-slate-500">
          You haven&apos;t booked any tickets yet.
        </div>
      ) : (
        <div className="mt-6 space-y-4">
          {bookings.map((b) => {
            const eventStarted = new Date(b.event.dateTime) <= new Date();
            const canCancel = b.status === 'CONFIRMED' && !eventStarted;

            return (
              <div
                key={b.id}
                className="bg-white p-6 rounded-2xl shadow-sm border border-slate-200 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
              >
                <div>
                  <div className="flex items-center gap-3">
                    <span
                      className={`text-xs font-bold px-2.5 py-0.5 rounded-full ${
                        b.status === 'CONFIRMED'
                          ? 'bg-emerald-100 text-emerald-800'
                          : 'bg-rose-100 text-rose-800'
                      }`}
                    >
                      {b.status}
                    </span>
                    <span className="text-xs font-mono text-slate-400">{b.event.eventCode}</span>
                  </div>

                  <h3 className="text-lg font-bold text-slate-900 mt-2">{b.event.name}</h3>
                  <p className="text-sm text-slate-600 mt-1">
                    📍 {b.event.venue} • 🗓️ {new Date(b.event.dateTime).toLocaleString()}
                  </p>
                  <p className="text-xs text-slate-400 mt-1">
                    Booked on: {new Date(b.bookedAt).toLocaleString()}
                  </p>
                </div>

                <div className="flex sm:flex-col items-end justify-between gap-3">
                  <div className="text-right">
                    <p className="text-sm font-semibold text-slate-700">
                      {b.tickets} {b.tickets === 1 ? 'Ticket' : 'Tickets'}
                    </p>
                    <p className="text-lg font-extrabold text-indigo-700">₹{b.totalPrice}</p>
                  </div>

                  {canCancel && (
                    <button
                      onClick={() => handleCancel(b.id)}
                      className="px-4 py-2 rounded-xl bg-rose-600 hover:bg-rose-700 text-white text-xs font-semibold transition cursor-pointer"
                    >
                      Cancel Booking
                    </button>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
