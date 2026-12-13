import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="bg-indigo-950 text-white shadow-lg sticky top-0 z-40">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
        <Link
          to={isAdmin ? '/admin' : '/'}
          className="flex items-center gap-2 font-bold text-xl tracking-tight text-indigo-200 hover:text-white transition"
        >
          <span className="text-amber-400 text-2xl">🎟️</span>
          <span>EventPass</span>
        </Link>

        {user ? (
          <div className="flex items-center gap-5 text-sm font-medium">
            {isAdmin ? (
              <Link
                to="/admin"
                className="bg-amber-500/20 text-amber-300 border border-amber-400/40 px-3.5 py-1 rounded-full hover:bg-amber-500/30 transition"
              >
                Admin Dashboard
              </Link>
            ) : (
              <>
                <Link to="/" className="hover:text-amber-300 transition">
                  Events
                </Link>
                <Link to="/my-bookings" className="hover:text-amber-300 transition">
                  My Bookings
                </Link>
              </>
            )}

            <div className="flex items-center gap-3 pl-3 border-l border-indigo-800">
              <span className="text-xs px-2 py-0.5 rounded bg-indigo-900 text-indigo-200">
                {user.role}
              </span>
              <span className="hidden sm:inline text-xs text-indigo-300">{user.email}</span>
              <button
                onClick={handleLogout}
                className="bg-rose-600 hover:bg-rose-700 px-3 py-1.5 rounded-lg text-xs font-semibold transition cursor-pointer"
              >
                Logout
              </button>
            </div>
          </div>
        ) : (
          <div className="flex items-center gap-3 text-sm">
            <Link to="/login" className="px-4 py-1.5 rounded-lg hover:bg-indigo-900 transition">
              Login
            </Link>
            <Link to="/register" className="px-4 py-1.5 rounded-lg bg-amber-500 text-indigo-950 font-semibold hover:bg-amber-400 transition">
              Register
            </Link>
          </div>
        )}
      </div>
    </nav>
  );
}
