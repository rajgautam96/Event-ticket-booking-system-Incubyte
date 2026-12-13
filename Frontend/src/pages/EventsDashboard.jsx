import { useEffect, useState } from 'react';
import api from '../api/axiosClient.jsx';

export default function EventsDashboard() {
  const [events, setEvents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filters, setFilters] = useState({
    name: '',
    venue: '',
    category: '',
    startDate: '',
    endDate: '',
    minPrice: '',
    maxPrice: '',
  });

  const [selectedEvent, setSelectedEvent] = useState(null);
  const [tickets, setTickets] = useState(1);
  const [bookingMsg, setBookingMsg] = useState({ type: '', text: '' });
  const [bookingLoading, setBookingLoading] = useState(false);

  const fetchUpcoming = async () => {
    setLoading(true);
    try {
      const res = await api.get('/events');
      setEvents(res.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUpcoming();
  }, []);

  const handleSearch = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const params = {};
      if (filters.name) params.name = filters.name;
      if (filters.venue) params.venue = filters.venue;
      if (filters.category) params.category = filters.category;
      if (filters.startDate) params.startDate = `${filters.startDate}T00:00:00`;
      if (filters.endDate) params.endDate = `${filters.endDate}T23:59:59`;
      if (filters.minPrice) params.minPrice = filters.minPrice;
      if (filters.maxPrice) params.maxPrice = filters.maxPrice;

      const hasFilters = Object.keys(params).length > 0;
      const res = hasFilters
        ? await api.get('/events/search', { params })
        : await api.get('/events');
      setEvents(res.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const resetFilters = () => {
    setFilters({
      name: '',
      venue: '',
      category: '',
      startDate: '',
      endDate: '',
      minPrice: '',
      maxPrice: '',
    });
    fetchUpcoming();
  };

  const openBookModal = (event) => {
    setSelectedEvent(event);
    setTickets(1);
    setBookingMsg({ type: '', text: '' });
  };

  const handleBookSubmit = async (e) => {
    e.preventDefault();
    setBookingLoading(true);
    setBookingMsg({ type: '', text: '' });
    try {
      await api.post(`/events/${selectedEvent.id}/book`, { tickets: Number(tickets) });
      setBookingMsg({ type: 'success', text: 'Tickets booked successfully!' });
      fetchUpcoming();
      setTimeout(() => setSelectedEvent(null), 1000);
    } catch (err) {
      setBookingMsg({
        type: 'error',
        text: err.response?.data?.message || 'Booking failed',
      });
    } finally {
      setBookingLoading(false);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="mb-8">
        <h1 className="text-3xl font-extrabold text-slate-900">Upcoming Events</h1>
        <p className="text-slate-500 mt-1">Discover concerts, conferences, sports, and theatre near you</p>
      </div>

      {/* Search & Filter Bar */}
      <form onSubmit={handleSearch} className="bg-white p-5 rounded-2xl shadow-sm border border-slate-200 mb-8 space-y-3">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
          <input
            type="text"
            placeholder="Event name..."
            value={filters.name}
            onChange={(e) => setFilters({ ...filters, name: e.target.value })}
            className="px-3.5 py-2 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
          />
          <input
            type="text"
            placeholder="Venue..."
            value={filters.venue}
            onChange={(e) => setFilters({ ...filters, venue: e.target.value })}
            className="px-3.5 py-2 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
          />
          <select
            value={filters.category}
            onChange={(e) => setFilters({ ...filters, category: e.target.value })}
            className="px-3.5 py-2 rounded-xl border border-slate-300 text-sm bg-white focus:ring-2 focus:ring-indigo-500 outline-none"
          >
            <option value="">All Categories</option>
            <option value="Concert">Concert</option>
            <option value="Conference">Conference</option>
            <option value="Sports">Sports</option>
            <option value="Theatre">Theatre</option>
          </select>
          <div className="flex gap-2">
            <input
              type="number"
              placeholder="Min Price"
              value={filters.minPrice}
              onChange={(e) => setFilters({ ...filters, minPrice: e.target.value })}
              className="w-1/2 px-3 py-2 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
            />
            <input
              type="number"
              placeholder="Max Price"
              value={filters.maxPrice}
              onChange={(e) => setFilters({ ...filters, maxPrice: e.target.value })}
              className="w-1/2 px-3 py-2 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
            />
          </div>
        </div>

        <div className="flex flex-col sm:flex-row items-center justify-between gap-3 pt-1">
          <div className="flex flex-wrap items-center gap-3 w-full sm:w-auto text-sm text-slate-600">
            <label className="flex items-center gap-2">
              <span>From:</span>
              <input
                type="date"
                value={filters.startDate}
                onChange={(e) => setFilters({ ...filters, startDate: e.target.value })}
                className="px-3 py-1.5 rounded-xl border border-slate-300 text-sm outline-none"
              />
            </label>
            <label className="flex items-center gap-2">
              <span>To:</span>
              <input
                type="date"
                value={filters.endDate}
                onChange={(e) => setFilters({ ...filters, endDate: e.target.value })}
                className="px-3 py-1.5 rounded-xl border border-slate-300 text-sm outline-none"
              />
            </label>
          </div>

          <div className="flex gap-2 w-full sm:w-auto">
            <button
              type="submit"
              className="flex-1 sm:flex-initial bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold py-2 px-5 rounded-xl transition cursor-pointer"
            >
              Search
            </button>
            <button
              type="button"
              onClick={resetFilters}
              className="bg-slate-100 hover:bg-slate-200 text-slate-700 text-sm font-medium py-2 px-4 rounded-xl transition cursor-pointer"
            >
              Reset
            </button>
          </div>
        </div>
      </form>

      {/* Events Grid */}
      {loading ? (
        <div className="text-center py-16 text-slate-500">Loading events...</div>
      ) : events.length === 0 ? (
        <div className="text-center py-16 bg-white rounded-2xl border border-slate-200 text-slate-500">
          No events found matching your criteria.
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {events.map((event) => {
            const isPast = new Date(event.dateTime) <= new Date();
            const isSoldOut = event.seatsAvailable <= 0;
            const isDisabled = isPast || isSoldOut;

            return (
              <div
                key={event.id}
                className="bg-white rounded-2xl shadow-sm hover:shadow-md transition border border-slate-200 flex flex-col justify-between overflow-hidden"
              >
                <div className="p-6">
                  <div className="flex items-center justify-between gap-2 mb-3">
                    <span className="text-xs font-semibold uppercase tracking-wider px-2.5 py-1 rounded-full bg-indigo-50 text-indigo-700">
                      {event.category}
                    </span>
                    <span className="text-xs font-mono text-slate-400">{event.eventCode}</span>
                  </div>

                  <h3 className="text-xl font-bold text-slate-900">{event.name}</h3>
                  <p className="text-sm text-slate-600 mt-2">📍 {event.venue}</p>
                  <p className="text-sm text-slate-600 mt-1">
                    🗓️ {new Date(event.dateTime).toLocaleString()}
                  </p>

                  <div className="mt-5 pt-4 border-t border-slate-100 flex items-center justify-between">
                    <div>
                      <p className="text-xs text-slate-400">Ticket Price</p>
                      <p className="text-lg font-extrabold text-slate-900">₹{event.ticketPrice}</p>
                    </div>
                    <div className="text-right">
                      <p className="text-xs text-slate-400">Seats Left</p>
                      <p className={`text-sm font-bold ${isSoldOut ? 'text-rose-600' : 'text-emerald-600'}`}>
                        {isSoldOut ? 'Sold Out' : `${event.seatsAvailable} available`}
                      </p>
                    </div>
                  </div>
                </div>

                <div className="px-6 pb-6">
                  <button
                    disabled={isDisabled}
                    onClick={() => openBookModal(event)}
                    className={`w-full py-2.5 rounded-xl font-semibold text-sm transition ${
                      isDisabled
                        ? 'bg-slate-200 text-slate-500 cursor-not-allowed'
                        : 'bg-indigo-600 hover:bg-indigo-700 text-white shadow-sm cursor-pointer'
                    }`}
                  >
                    {isPast ? 'Event Started' : isSoldOut ? 'Sold Out' : 'Book Tickets'}
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Booking Modal */}
      {selectedEvent && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-2xl">
            <h3 className="text-xl font-bold text-slate-900">Book Tickets</h3>
            <p className="text-sm text-slate-500 mt-1">{selectedEvent.name}</p>

            {bookingMsg.text && (
              <div
                className={`mt-4 p-3 rounded-lg text-sm ${
                  bookingMsg.type === 'success'
                    ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                    : 'bg-rose-50 text-rose-700 border border-rose-200'
                }`}
              >
                {bookingMsg.text}
              </div>
            )}

            <form onSubmit={handleBookSubmit} className="mt-5 space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Number of Tickets (Max: {selectedEvent.seatsAvailable})
                </label>
                <input
                  type="number"
                  min={1}
                  max={selectedEvent.seatsAvailable}
                  required
                  value={tickets}
                  onChange={(e) => setTickets(e.target.value)}
                  className="w-full px-4 py-2.5 rounded-xl border border-slate-300 focus:ring-2 focus:ring-indigo-500 outline-none"
                />
              </div>

              <div className="p-3.5 rounded-xl bg-slate-50 flex items-center justify-between text-sm">
                <span className="text-slate-600">Total Price</span>
                <span className="text-lg font-extrabold text-indigo-700">
                  ₹{(Number(selectedEvent.ticketPrice) * Number(tickets || 0)).toFixed(2)}
                </span>
              </div>

              <div className="flex gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setSelectedEvent(null)}
                  className="flex-1 py-2.5 rounded-xl border border-slate-300 text-slate-700 font-semibold hover:bg-slate-50 cursor-pointer"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={bookingLoading}
                  className="flex-1 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white font-semibold shadow-sm transition disabled:opacity-50 cursor-pointer"
                >
                  {bookingLoading ? 'Booking...' : 'Confirm Booking'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
